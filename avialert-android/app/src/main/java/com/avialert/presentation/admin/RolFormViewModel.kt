package com.avialert.presentation.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.domain.model.Permiso
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.UsuarioAdminRepository
import com.avialert.domain.validation.Validadores
import com.avialert.presentation.navigation.Rutas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RolFormUiState(
    val rolId: Long = -1,
    val codigo: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val permisos: Set<Permiso> = emptySet(),
    val sistema: Boolean = false,
    val nombreError: String? = null,
    val descripcionError: String? = null,
    val permisosError: String? = null,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val errorGeneral: String? = null
) {
    val esNuevo: Boolean get() = rolId == -1L

    /** Vista previa del codigo que generara el backend (solo al crear). */
    val codigoVistaPrevia: String get() = if (esNuevo) Rol.codigoDesde(nombre) else codigo

    /** El Administrador nunca puede perder el permiso de administrar (evita quedar sin admin). */
    fun permisoBloqueado(permiso: Permiso): Boolean =
        codigo == Rol.ADMINISTRADOR.codigo && permiso == Permiso.GESTIONAR_USUARIOS
}

/** Crear (id = -1) o editar un rol eligiendo sus permisos. Solo administrador. */
@HiltViewModel
class RolFormViewModel @Inject constructor(
    private val repository: UsuarioAdminRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val rolId: Long = savedStateHandle.get<Long>(Rutas.ARG_ROL_ID) ?: -1L

    private val _state = MutableStateFlow(RolFormUiState(rolId = rolId))
    val state: StateFlow<RolFormUiState> = _state.asStateFlow()

    init {
        if (rolId != -1L) {
            viewModelScope.launch {
                repository.obtenerRol(rolId)?.let { rol ->
                    _state.update {
                        it.copy(
                            codigo = rol.codigo, nombre = rol.etiqueta, descripcion = rol.descripcion,
                            permisos = rol.permisos, sistema = rol.sistema
                        )
                    }
                }
            }
        }
    }

    fun onNombreChange(valor: String) = _state.update { it.copy(nombre = valor, nombreError = Validadores.nombreRol(valor), errorGeneral = null) }

    fun onDescripcionChange(valor: String) = _state.update { it.copy(descripcion = valor, descripcionError = Validadores.descripcionRol(valor)) }

    fun alternarPermiso(permiso: Permiso) = _state.update {
        if (it.permisoBloqueado(permiso)) return@update it
        val nuevos = if (permiso in it.permisos) it.permisos - permiso else it.permisos + permiso
        it.copy(permisos = nuevos, permisosError = Validadores.permisos(nuevos), errorGeneral = null)
    }

    fun guardar() {
        val s = _state.value
        val errorNombre = Validadores.nombreRol(s.nombre)
        val errorDescripcion = Validadores.descripcionRol(s.descripcion)
        val errorPermisos = Validadores.permisos(s.permisos)
        if (errorNombre != null || errorDescripcion != null || errorPermisos != null) {
            _state.update { it.copy(nombreError = errorNombre, descripcionError = errorDescripcion, permisosError = errorPermisos) }
            return
        }
        val rol = Rol(
            id = if (s.esNuevo) 0 else rolId,
            codigo = s.codigoVistaPrevia,
            etiqueta = s.nombre.trim(),
            descripcion = s.descripcion.trim(),
            permisos = s.permisos,
            sistema = s.sistema
        )
        viewModelScope.launch {
            _state.update { it.copy(guardando = true, errorGeneral = null) }
            repository.guardarRol(rol)
                .onSuccess { _state.update { it.copy(guardando = false, guardado = true) } }
                .onFailure { e -> _state.update { it.copy(guardando = false, errorGeneral = e.message ?: "No se pudo guardar el rol") } }
        }
    }
}
