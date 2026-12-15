package com.avialert.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.validation.Validadores
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Los 3 pasos del flujo de recuperacion. La pantalla anima el cambio entre ellos. */
enum class PasoRecuperacion { CORREO, CODIGO, LISTO }

data class RecuperarUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.CORREO,
    val email: String = "",
    val emailError: String? = null,
    val codigo: String = "",
    val codigoError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val confirmacion: String = "",
    val confirmacionError: String? = null,
    /** Solo en modo demo del backend (no hay servidor de correo). */
    val codigoDemo: String? = null,
    val cargando: Boolean = false,
    val errorGeneral: String? = null
)

@HiltViewModel
class RecuperarPasswordViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RecuperarUiState())
    val state: StateFlow<RecuperarUiState> = _state.asStateFlow()

    fun onEmailChange(valor: String) = _state.update {
        it.copy(email = valor, emailError = Validadores.email(valor), errorGeneral = null)
    }

    fun onCodigoChange(valor: String) = _state.update {
        // Solo se aceptan digitos y como maximo 6
        val limpio = valor.filter { c -> c.isDigit() }.take(6)
        it.copy(codigo = limpio, codigoError = Validadores.codigoRecuperacion(limpio), errorGeneral = null)
    }

    fun onPasswordChange(valor: String) = _state.update {
        val errorConfirmacion =
            if (it.confirmacion.isNotEmpty()) Validadores.confirmacionPassword(valor, it.confirmacion) else it.confirmacionError
        it.copy(password = valor, passwordError = Validadores.passwordRegistro(valor), confirmacionError = errorConfirmacion, errorGeneral = null)
    }

    fun onConfirmacionChange(valor: String) = _state.update {
        it.copy(confirmacion = valor, confirmacionError = Validadores.confirmacionPassword(it.password, valor), errorGeneral = null)
    }

    /** Paso 1: POST /api/auth/recuperar */
    fun enviarCodigo() {
        val s = _state.value
        val error = Validadores.email(s.email)
        if (error != null) {
            _state.update { it.copy(emailError = error) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, errorGeneral = null) }
            auth.solicitarRecuperacion(s.email)
                .onSuccess { codigo ->
                    _state.update { it.copy(cargando = false, paso = PasoRecuperacion.CODIGO, codigoDemo = codigo) }
                }
                .onFailure { e ->
                    _state.update { it.copy(cargando = false, errorGeneral = e.message ?: "No se pudo enviar el código") }
                }
        }
    }

    /** Paso 2: POST /api/auth/restablecer */
    fun restablecer() {
        val s = _state.value
        val errorCodigo = Validadores.codigoRecuperacion(s.codigo)
        val errorPassword = Validadores.passwordRegistro(s.password)
        val errorConfirmacion = Validadores.confirmacionPassword(s.password, s.confirmacion)
        if (errorCodigo != null || errorPassword != null || errorConfirmacion != null) {
            _state.update {
                it.copy(codigoError = errorCodigo, passwordError = errorPassword, confirmacionError = errorConfirmacion)
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, errorGeneral = null) }
            auth.restablecerPassword(s.email, s.codigo, s.password)
                .onSuccess { _state.update { it.copy(cargando = false, paso = PasoRecuperacion.LISTO) } }
                .onFailure { e ->
                    _state.update { it.copy(cargando = false, errorGeneral = e.message ?: "No se pudo cambiar la contraseña") }
                }
        }
    }

    /** Volver al paso 1 (ej: se equivoco de correo o el codigo vencio). */
    fun volverACorreo() = _state.update {
        it.copy(paso = PasoRecuperacion.CORREO, codigo = "", codigoError = null, codigoDemo = null, errorGeneral = null)
    }
}
