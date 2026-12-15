package com.avialert.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.UsuarioAdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

enum class PestanaAdmin(val titulo: String) { USUARIOS("Usuarios"), ROLES("Roles") }

data class AdminUiState(
    val pestana: PestanaAdmin = PestanaAdmin.USUARIOS,
    val usuarios: List<Usuario> = emptyList(),
    val roles: List<Rol> = emptyList(),
    val busqueda: String = "",
    /** null = todos los roles */
    val filtroRolId: Long? = null,
    val idAdminActual: Long = -1,
    val cargando: Boolean = true,
    val sincronizando: Boolean = false,
    val usuarioAEliminar: Usuario? = null,
    val rolAEliminar: Rol? = null,
    val mensaje: String? = null
) {
    /** Lista que se muestra: aplica la busqueda (nombre o correo) y el filtro por rol. */
    val usuariosFiltrados: List<Usuario>
        get() {
            val texto = busqueda.trim().lowercase(Locale.ROOT)
            return usuarios
                .filter { filtroRolId == null || it.rol.id == filtroRolId }
                .filter {
                    texto.isEmpty() || it.nombre.lowercase(Locale.ROOT).contains(texto) ||
                        it.email.lowercase(Locale.ROOT).contains(texto)
                }
        }

    val totalActivos: Int get() = usuarios.count { it.activo }
}

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: UsuarioAdminRepository,
    auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AdminUiState(idAdminActual = auth.sesionActual()?.id ?: -1))
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    init {
        repository.observarUsuarios()
            .onEach { lista -> _state.update { it.copy(usuarios = lista, cargando = false) } }
            .launchIn(viewModelScope)
        repository.observarRoles()
            .onEach { lista -> _state.update { it.copy(roles = lista) } }
            .launchIn(viewModelScope)
        refrescar()
    }

    /** GET /api/usuarios y GET /api/roles -> actualiza la cache local. */
    fun refrescar() {
        viewModelScope.launch {
            _state.update { it.copy(sincronizando = true) }
            val usuarios = repository.refrescarUsuarios()
            val roles = repository.refrescarRoles()
            val error = (usuarios.exceptionOrNull() ?: roles.exceptionOrNull())?.message
            _state.update { it.copy(sincronizando = false, cargando = false, mensaje = error ?: it.mensaje) }
        }
    }

    fun cambiarPestana(pestana: PestanaAdmin) = _state.update { it.copy(pestana = pestana) }

    fun onBusquedaChange(valor: String) = _state.update { it.copy(busqueda = valor) }

    fun onFiltroRol(rolId: Long?) = _state.update { it.copy(filtroRolId = rolId) }

    /** Activa o desactiva la cuenta (un usuario desactivado no puede iniciar sesion). */
    fun alternarActivo(usuario: Usuario) {
        if (usuario.id == _state.value.idAdminActual) {
            _state.update { it.copy(mensaje = "No puedes desactivar tu propia cuenta") }
            return
        }
        viewModelScope.launch {
            val nuevoEstado = !usuario.activo
            repository.actualizarUsuario(
                usuario.id, usuario.nombre, usuario.email, usuario.telefono, null, usuario.rol.id, nuevoEstado
            )
                .onSuccess {
                    _state.update { s -> s.copy(mensaje = "${usuario.nombre} ${if (nuevoEstado) "activado" else "desactivado"}") }
                }
                .onFailure { e -> _state.update { s -> s.copy(mensaje = e.message ?: "No se pudo actualizar") } }
        }
    }

    // ---------- Eliminacion con confirmacion ----------

    fun pedirEliminarUsuario(usuario: Usuario) {
        if (usuario.id == _state.value.idAdminActual) {
            _state.update { it.copy(mensaje = "No puedes eliminar tu propia cuenta") }
            return
        }
        _state.update { it.copy(usuarioAEliminar = usuario) }
    }

    fun pedirEliminarRol(rol: Rol) {
        when {
            rol.sistema -> _state.update { it.copy(mensaje = "Los roles base del sistema no se pueden eliminar") }
            rol.cantidadUsuarios > 0 -> _state.update {
                it.copy(mensaje = "El rol tiene ${rol.cantidadUsuarios} usuario(s). Reasígnalos antes de eliminarlo.")
            }
            else -> _state.update { it.copy(rolAEliminar = rol) }
        }
    }

    fun cancelarEliminacion() = _state.update { it.copy(usuarioAEliminar = null, rolAEliminar = null) }

    fun confirmarEliminacion() {
        val s = _state.value
        viewModelScope.launch {
            val usuario = s.usuarioAEliminar
            val rol = s.rolAEliminar
            val resultado = when {
                usuario != null -> repository.eliminarUsuario(usuario.id).map { "Usuario ${usuario.nombre} eliminado" }
                rol != null -> repository.eliminarRol(rol.id).map { "Rol ${rol.etiqueta} eliminado" }
                else -> return@launch
            }
            _state.update {
                it.copy(
                    usuarioAEliminar = null, rolAEliminar = null,
                    mensaje = resultado.getOrElse { e -> e.message ?: "No se pudo eliminar" }
                )
            }
            // El conteo de usuarios por rol cambia al eliminar un usuario
            if (usuario != null) repository.refrescarRoles()
        }
    }

    fun mensajeMostrado() = _state.update { it.copy(mensaje = null) }
}
