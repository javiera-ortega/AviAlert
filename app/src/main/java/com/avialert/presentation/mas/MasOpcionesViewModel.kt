package com.avialert.presentation.mas

import androidx.lifecycle.ViewModel
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class MasOpcionesState(
    val nombre: String = "",
    val email: String = "",
    val rol: Rol = Rol.OPERARIO,
    val mostrandoAcercaDe: Boolean = false
)

@HiltViewModel
class MasOpcionesViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        auth.sesionActual()?.let { MasOpcionesState(nombre = it.nombre, email = it.email, rol = it.rol) } ?: MasOpcionesState()
    )
    val state: StateFlow<MasOpcionesState> = _state.asStateFlow()

    fun mostrarAcercaDe() = _state.update { it.copy(mostrandoAcercaDe = true) }
    fun cerrarAcercaDe() = _state.update { it.copy(mostrandoAcercaDe = false) }
    fun cerrarSesion() = auth.cerrarSesion()
}
