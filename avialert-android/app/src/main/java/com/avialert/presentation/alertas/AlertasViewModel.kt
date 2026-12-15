package com.avialert.presentation.alertas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.domain.model.Alerta
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.GalponRepository
import com.avialert.domain.validation.Validadores
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AlertasState(
    val alertas: List<Alerta> = emptyList(),
    val rol: Rol = Rol.OPERARIO,
    val cargando: Boolean = true,
    val alertaEnConfirmacion: Alerta? = null,
    val observacion: String = "",
    val observacionError: String? = null,
    val mensaje: String? = null,
    val sincronizando: Boolean = false,
    val enviando: Boolean = false
)

@HiltViewModel
class AlertasViewModel @Inject constructor(
    private val repository: GalponRepository,
    auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AlertasState(rol = auth.sesionActual()?.rol ?: Rol.OPERARIO))
    val state: StateFlow<AlertasState> = _state.asStateFlow()

    init {
        repository.observarAlertasActivas()
            .onEach { lista -> _state.update { it.copy(alertas = lista, cargando = false) } }
            .launchIn(viewModelScope)
        refrescar()
    }

    /** Descarga las alertas activas desde ms-alertas (GET /api/alertas?atendida=false). */
    fun refrescar() {
        viewModelScope.launch {
            _state.update { it.copy(sincronizando = true) }
            val resultado = repository.refrescarAlertas()
            _state.update {
                it.copy(
                    sincronizando = false,
                    mensaje = if (resultado.isFailure) "Sin conexión con ms-alertas. Mostrando datos guardados." else it.mensaje
                )
            }
        }
    }

    fun abrirConfirmacion(alerta: Alerta) =
        _state.update { it.copy(alertaEnConfirmacion = alerta, observacion = "", observacionError = null) }

    fun cerrarConfirmacion() = _state.update { it.copy(alertaEnConfirmacion = null, observacionError = null) }

    fun onObservacionChange(valor: String) =
        _state.update { it.copy(observacion = valor, observacionError = Validadores.observacion(valor)) }

    fun mensajeMostrado() = _state.update { it.copy(mensaje = null) }

    fun confirmarAccion() {
        val s = _state.value
        val alerta = s.alertaEnConfirmacion ?: return
        if (!s.rol.puedeAtenderAlertas) {
            _state.update { it.copy(alertaEnConfirmacion = null, mensaje = "Tu rol no puede atender alertas") }
            return
        }
        val error = Validadores.observacion(s.observacion)
        if (error != null) {
            _state.update { it.copy(observacionError = error) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(enviando = true) }
            runCatching { repository.confirmarAlerta(alerta.id, s.observacion) }
                .onSuccess {
                    _state.update {
                        it.copy(enviando = false, alertaEnConfirmacion = null, observacion = "", mensaje = "Acción confirmada en ${alerta.galponNombre}")
                    }
                }
                .onFailure {
                    _state.update { it.copy(enviando = false, mensaje = "No se pudo confirmar la alerta. Revisa la conexión.") }
                }
        }
    }
}
