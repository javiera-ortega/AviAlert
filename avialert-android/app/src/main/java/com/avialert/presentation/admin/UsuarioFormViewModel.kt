package com.avialert.presentation.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.UsuarioAdminRepository
import com.avialert.domain.validation.Validadores
import com.avialert.presentation.navigation.Rutas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UsuarioFormUiState(
    val usuarioId: Long = -1,
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val rol: Rol? = null,
    val activo: Boolean = true,
    val roles: List<Rol> = emptyList(),
    val nombreError: String? = null,
    val emailError: String? = null,
    val telefonoError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val rolError: String? = null,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val errorGeneral: String? = null
) {
    val esNuevo: Boolean get() = usuarioId == -1L
}

/** Crear (id = -1) o editar un usuario y asignarle un rol. Solo administrador. */
@HiltViewModel
class UsuarioFormViewModel @Inject constructor(
    private val repository: UsuarioAdminRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val usuarioId: Long = savedStateHandle.get<Long>(Rutas.ARG_USUARIO_ID) ?: -1L

    private val _state = MutableStateFlow(UsuarioFormUiState(usuarioId = usuarioId))
    val state: StateFlow<UsuarioFormUiState> = _state.asStateFlow()

    init {
        repository.observarRoles()
            .onEach { roles ->
                _state.update { s ->
                    // Si el rol elegido se actualizo en la cache, se reemplaza por la version nueva
                    s.copy(roles = roles, rol = s.rol?.let { elegido -> roles.firstOrNull { it.id == elegido.id } ?: elegido })
                }
            }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            repository.refrescarRoles()
            if (usuarioId != -1L) {
                repository.obtenerUsuario(usuarioId)?.let { u ->
                    _state.update {
                        it.copy(nombre = u.nombre, email = u.email, telefono = u.telefono.orEmpty(), rol = u.rol, activo = u.activo)
                    }
                }
            }
        }
    }

    fun onNombreChange(valor: String) = _state.update { it.copy(nombre = valor, nombreError = Validadores.nombrePersona(valor), errorGeneral = null) }

    fun onEmailChange(valor: String) = _state.update { it.copy(email = valor, emailError = Validadores.email(valor), errorGeneral = null) }

    fun onTelefonoChange(valor: String) = _state.update { it.copy(telefono = valor, telefonoError = Validadores.telefono(valor)) }

    fun onPasswordChange(valor: String) = _state.update {
        val errorConfirmacion = if (it.confirmacion.isNotEmpty()) Validadores.confirmacionPassword(valor, it.confirmacion) else it.confirmacionError
        it.copy(password = valor, passwordError = validarPassword(it.esNuevo, valor), confirmacionError = errorConfirmacion, errorGeneral = null)
    }

    fun onConfirmacionChange(valor: String) = _state.update {
        it.copy(confirmacion = valor, confirmacionError = Validadores.confirmacionPassword(it.password, valor))
    }

    fun onRolChange(rol: Rol) = _state.update { it.copy(rol = rol, rolError = null, errorGeneral = null) }

    fun onActivoChange(valor: Boolean) = _state.update { it.copy(activo = valor) }

    fun guardar() {
        val s = _state.value
        // Al editar, la contraseña es opcional: solo se valida la confirmacion si se escribio una
        val pideConfirmacion = s.esNuevo || s.password.isNotEmpty()
        val errores = s.copy(
            nombreError = Validadores.nombrePersona(s.nombre),
            emailError = Validadores.email(s.email),
            telefonoError = Validadores.telefono(s.telefono),
            passwordError = validarPassword(s.esNuevo, s.password),
            confirmacionError = if (pideConfirmacion) Validadores.confirmacionPassword(s.password, s.confirmacion) else null,
            rolError = if (s.rol == null) "Selecciona un rol" else null
        )
        val hayErrores = listOf(
            errores.nombreError, errores.emailError, errores.telefonoError,
            errores.passwordError, errores.confirmacionError, errores.rolError
        ).any { it != null }
        if (hayErrores) {
            _state.value = errores
            return
        }
        val rolId = s.rol!!.id
        viewModelScope.launch {
            _state.update { it.copy(guardando = true, errorGeneral = null) }
            val resultado = if (s.esNuevo) {
                repository.crearUsuario(s.nombre, s.email, s.telefono, s.password, rolId, s.activo)
            } else {
                repository.actualizarUsuario(usuarioId, s.nombre, s.email, s.telefono, s.password, rolId, s.activo)
            }
            resultado
                .onSuccess { _state.update { it.copy(guardando = false, guardado = true) } }
                .onFailure { e -> _state.update { it.copy(guardando = false, errorGeneral = e.message ?: "No se pudo guardar") } }
        }
    }

    private fun validarPassword(esNuevo: Boolean, valor: String): String? =
        if (esNuevo) Validadores.passwordRegistro(valor) else Validadores.passwordOpcional(valor)
}
