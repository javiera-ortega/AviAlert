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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val loginExitoso: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(valor: String) = _state.update {
        it.copy(email = valor, emailError = Validadores.email(valor), errorGeneral = null)
    }

    fun onPasswordChange(valor: String) = _state.update {
        it.copy(password = valor, passwordError = Validadores.passwordLogin(valor), errorGeneral = null)
    }

    fun iniciarSesion() {
        val actual = _state.value
        val errorEmail = Validadores.email(actual.email)
        val errorPassword = Validadores.passwordLogin(actual.password)
        if (errorEmail != null || errorPassword != null) {
            _state.update { it.copy(emailError = errorEmail, passwordError = errorPassword) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, errorGeneral = null) }
            auth.iniciarSesion(actual.email, actual.password)
                .onSuccess { _state.update { s -> s.copy(cargando = false, loginExitoso = true) } }
                .onFailure { e -> _state.update { s -> s.copy(cargando = false, errorGeneral = e.message ?: "No se pudo iniciar sesión") } }
        }
    }
}
