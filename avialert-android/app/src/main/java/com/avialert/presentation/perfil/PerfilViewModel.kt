package com.avialert.presentation.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.domain.model.Usuario
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.validation.Validadores
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PerfilUiState(
    val usuario: Usuario? = null,
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val nombreError: String? = null,
    val emailError: String? = null,
    val telefonoError: String? = null,
    val fotoUri: String? = null,
    val guardando: Boolean = false,
    // Cambio de contraseña (seccion desplegable)
    val mostrarCambioPassword: Boolean = false,
    val passwordActual: String = "",
    val passwordNueva: String = "",
    val passwordConfirmacion: String = "",
    val passwordActualError: String? = null,
    val passwordNuevaError: String? = null,
    val passwordConfirmacionError: String? = null,
    val cambiandoPassword: Boolean = false,
    val mensaje: String? = null
) {
    /** El boton Guardar solo se habilita si algo cambio. */
    val hayCambios: Boolean
        get() = usuario != null && (
            nombre.trim() != usuario.nombre ||
                email.trim().lowercase() != usuario.email ||
                telefono.replace(" ", "") != (usuario.telefono ?: "")
            )
}

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PerfilUiState())
    val state: StateFlow<PerfilUiState> = _state.asStateFlow()

    init {
        auth.sesionActual()?.let { cargar(it) }
        _state.update { it.copy(fotoUri = auth.fotoPerfil()) }
        // Trae los datos frescos de ms-usuarios (el admin pudo cambiar el rol)
        viewModelScope.launch {
            auth.refrescarSesion().onSuccess { usuario ->
                if (!_state.value.hayCambios) cargar(usuario) else _state.update { it.copy(usuario = usuario) }
            }
        }
    }

    private fun cargar(usuario: Usuario) = _state.update {
        it.copy(
            usuario = usuario, nombre = usuario.nombre, email = usuario.email, telefono = usuario.telefono.orEmpty(),
            nombreError = null, emailError = null, telefonoError = null
        )
    }

    // ---------- Datos personales ----------

    fun onNombreChange(valor: String) = _state.update { it.copy(nombre = valor, nombreError = Validadores.nombrePersona(valor)) }

    fun onEmailChange(valor: String) = _state.update { it.copy(email = valor, emailError = Validadores.email(valor)) }

    fun onTelefonoChange(valor: String) = _state.update { it.copy(telefono = valor, telefonoError = Validadores.telefono(valor)) }

    fun guardarPerfil() {
        val s = _state.value
        val errorNombre = Validadores.nombrePersona(s.nombre)
        val errorEmail = Validadores.email(s.email)
        val errorTelefono = Validadores.telefono(s.telefono)
        if (errorNombre != null || errorEmail != null || errorTelefono != null) {
            _state.update { it.copy(nombreError = errorNombre, emailError = errorEmail, telefonoError = errorTelefono) }
            return
        }
        if (!s.hayCambios) return
        viewModelScope.launch {
            _state.update { it.copy(guardando = true) }
            auth.actualizarPerfil(s.nombre, s.email, s.telefono)
                .onSuccess { usuario ->
                    cargar(usuario)
                    _state.update { it.copy(guardando = false, mensaje = "Perfil actualizado") }
                }
                .onFailure { e -> _state.update { it.copy(guardando = false, mensaje = e.message ?: "No se pudo guardar el perfil") } }
        }
    }

    // ---------- Foto de perfil (camara o galeria, solo almacenamiento local) ----------

    fun onFotoSeleccionada(uri: String) {
        auth.guardarFotoPerfil(uri)
        _state.update { it.copy(fotoUri = uri, mensaje = "Foto de perfil actualizada") }
    }

    fun quitarFoto() {
        auth.guardarFotoPerfil(null)
        _state.update { it.copy(fotoUri = null) }
    }

    fun onPermisoDenegado(recurso: String) =
        _state.update { it.copy(mensaje = "Sin permiso de $recurso. Puedes habilitarlo en Ajustes.") }

    fun onErrorFoto() = _state.update { it.copy(mensaje = "No se pudo cargar la imagen") }

    // ---------- Cambio de contraseña ----------

    fun alternarCambioPassword() = _state.update {
        it.copy(
            mostrarCambioPassword = !it.mostrarCambioPassword,
            passwordActual = "", passwordNueva = "", passwordConfirmacion = "",
            passwordActualError = null, passwordNuevaError = null, passwordConfirmacionError = null
        )
    }

    fun onPasswordActualChange(valor: String) =
        _state.update { it.copy(passwordActual = valor, passwordActualError = Validadores.passwordLogin(valor)) }

    fun onPasswordNuevaChange(valor: String) = _state.update {
        val errorConfirmacion = if (it.passwordConfirmacion.isNotEmpty())
            Validadores.confirmacionPassword(valor, it.passwordConfirmacion) else it.passwordConfirmacionError
        it.copy(
            passwordNueva = valor,
            passwordNuevaError = Validadores.passwordNueva(it.passwordActual, valor),
            passwordConfirmacionError = errorConfirmacion
        )
    }

    fun onPasswordConfirmacionChange(valor: String) = _state.update {
        it.copy(passwordConfirmacion = valor, passwordConfirmacionError = Validadores.confirmacionPassword(it.passwordNueva, valor))
    }

    fun cambiarPassword() {
        val s = _state.value
        val errorActual = Validadores.passwordLogin(s.passwordActual)
        val errorNueva = Validadores.passwordNueva(s.passwordActual, s.passwordNueva)
        val errorConfirmacion = Validadores.confirmacionPassword(s.passwordNueva, s.passwordConfirmacion)
        if (errorActual != null || errorNueva != null || errorConfirmacion != null) {
            _state.update {
                it.copy(passwordActualError = errorActual, passwordNuevaError = errorNueva, passwordConfirmacionError = errorConfirmacion)
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(cambiandoPassword = true) }
            auth.cambiarPassword(s.passwordActual, s.passwordNueva)
                .onSuccess {
                    _state.update {
                        it.copy(
                            cambiandoPassword = false, mostrarCambioPassword = false,
                            passwordActual = "", passwordNueva = "", passwordConfirmacion = "",
                            mensaje = "Contraseña actualizada"
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(cambiandoPassword = false, mensaje = e.message ?: "No se pudo cambiar la contraseña") }
                }
        }
    }

    fun mensajeMostrado() = _state.update { it.copy(mensaje = null) }

    fun cerrarSesion() = auth.cerrarSesion()
}
