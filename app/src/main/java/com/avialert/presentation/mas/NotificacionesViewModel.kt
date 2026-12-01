package com.avialert.presentation.mas

import androidx.lifecycle.ViewModel
import com.avialert.data.local.PreferenciasNotificaciones
import com.avialert.device.NotificadorEstados
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class NotificacionesState(
    val activadas: Boolean = true,
    val permisoConcedido: Boolean = true,
    val mensaje: String? = null
)

@HiltViewModel
class NotificacionesViewModel @Inject constructor(
    private val preferencias: PreferenciasNotificaciones,
    private val notificador: NotificadorEstados
) : ViewModel() {

    private val _state = MutableStateFlow(
        NotificacionesState(activadas = preferencias.activadas, permisoConcedido = notificador.tienePermiso())
    )
    val state: StateFlow<NotificacionesState> = _state.asStateFlow()

    fun onActivadasChange(activadas: Boolean) {
        preferencias.activadas = activadas
        _state.update { it.copy(activadas = activadas) }
    }

    /** Se llama al volver del dialogo de permiso de Android. */
    fun actualizarPermiso() = _state.update { it.copy(permisoConcedido = notificador.tienePermiso()) }

    fun enviarPrueba() {
        if (!notificador.tienePermiso()) {
            _state.update { it.copy(permisoConcedido = false, mensaje = "Primero permite las notificaciones") }
            return
        }
        notificador.enviarPrueba()
        _state.update { it.copy(mensaje = "Se enviaron 3 notificaciones de prueba") }
    }

    fun mensajeMostrado() = _state.update { it.copy(mensaje = null) }
}
