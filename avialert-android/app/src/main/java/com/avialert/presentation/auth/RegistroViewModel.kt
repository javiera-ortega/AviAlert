package com.avialert.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.validation.Validadores
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegistroUiState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val rol: Rol? = null,
    val nombreError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val rolError: String? = null,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val registroExitoso: Boolean = false
)

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegistroUiState())
    val state: StateFlow<RegistroUiState> = _state.asStateFlow()

    fun onNombreChange(valor: String) = _state.update {
        it.copy(nombre = valor, nombreError = Validadores.nombrePersona(valor), errorGeneral = null)
    }

    fun onEmailChange(valor: String) = _state.update {
        it.copy(email = valor, emailError = Validadores.email(valor), errorGeneral = null)
    }

    fun onPasswordChange(valor: String) = _state.update {
        // Si ya habia una confirmacion escrita, se revalida contra la nueva contraseña.
        val errorConfirmacion =
            if (it.confirmacion.isNotEmpty()) Validadores.confirmacionPassword(valor, it.confirmacion) else it.confirmacionError
        it.copy(password = valor, passwordError = Validadores.passwordRegistro(valor), confirmacionError = errorConfirmacion, errorGeneral = null)
    }

    fun onConfirmacionChange(valor: String) = _state.update {
        it.copy(confirmacion = valor, confirmacionError = Validadores.confirmacionPassword(it.password, valor), errorGeneral = null)
    }

    fun onRolChange(valor: Rol) = _state.update {
        it.copy(rol = valor, rolError = Validadores.rol(valor), errorGeneral = null)
    }

    fun registrar() {
        val s = _state.value
        val errores = RegistroUiState(
            nombreError = Validadores.nombrePersona(s.nombre),
            emailError = Validadores.email(s.email),
            passwordError = Validadores.passwordRegistro(s.password),
            confirmacionError = Validadores.confirmacionPassword(s.password, s.confirmacion),
            rolError = Validadores.rol(s.rol)
        )
        val hayErrores = listOf(errores.nombreError, errores.emailError, errores.passwordError, errores.confirmacionError, errores.rolError).any { it != null }
        if (hayErrores) {
            _state.update {
                it.copy(
                    nombreError = errores.nombreError, emailError = errores.emailError,
                    passwordError = errores.passwordError, confirmacionError = errores.confirmacionError,
                    rolError = errores.rolError
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, errorGeneral = null) }
            auth.registrar(s.nombre, s.email, s.password, s.rol!!)
                .onSuccess { _state.update { st -> st.copy(cargando = false, registroExitoso = true) } }
                .onFailure { e -> _state.update { st -> st.copy(cargando = false, errorGeneral = e.message ?: "No se pudo crear la cuenta") } }
        }
    }
}
