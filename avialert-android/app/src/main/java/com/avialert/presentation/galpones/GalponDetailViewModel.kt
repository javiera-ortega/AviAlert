package com.avialert.presentation.galpones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.device.VerificadorEstados
import com.avialert.domain.model.Clima
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Medicion
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.ClimaRepository
import com.avialert.domain.repository.GalponRepository
import com.avialert.domain.validation.Validadores
import com.avialert.presentation.navigation.Rutas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GalponDetailState(
    val galpon: Galpon? = null,
    val historial: List<Medicion> = emptyList(),
    val rol: Rol = Rol.OPERARIO,
    val temperatura: String = "",
    val humedad: String = "",
    val temperaturaError: String? = null,
    val humedadError: String? = null,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val medicionRegistrada: Boolean = false,
    // API externa (Open-Meteo)
    val clima: Clima? = null,
    val cargandoClima: Boolean = false,
    val climaError: String? = null,
    val climaUbicacionPorDefecto: Boolean = false,
    // Eliminacion (DELETE en ms-galpones)
    val confirmandoEliminacion: Boolean = false,
    val eliminando: Boolean = false,
    val eliminado: Boolean = false
)

@HiltViewModel
class GalponDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: GalponRepository,
    private val climaRepository: ClimaRepository,
    auth: AuthRepository,
    private val verificador: VerificadorEstados
) : ViewModel() {

    private val galponId: Long = checkNotNull(savedStateHandle[Rutas.ARG_GALPON_ID])

    private val _state = MutableStateFlow(GalponDetailState(rol = auth.sesionActual()?.rol ?: Rol.OPERARIO))
    val state: StateFlow<GalponDetailState> = _state.asStateFlow()

    init {
        repository.observarGalpon(galponId)
            .onEach { g ->
                _state.update { it.copy(galpon = g) }
                // El clima se pide una sola vez, apenas se conoce la ubicacion del galpon.
                if (g != null && _state.value.clima == null && !_state.value.cargandoClima) cargarClima(g)
            }
            .launchIn(viewModelScope)
        repository.observarMediciones(galponId)
            .onEach { lista -> _state.update { it.copy(historial = lista) } }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            repository.refrescarDetalle(galponId)
                .onFailure { _state.update { it.copy(mensaje = "Sin conexión con ms-galpones. Mostrando datos guardados.") } }
        }
    }

    /** API externa: clima actual en la ubicacion del galpon (o una ubicacion por defecto). */
    fun cargarClima(galpon: Galpon? = _state.value.galpon) {
        if (galpon == null) return
        val lat = galpon.latitud ?: LATITUD_POR_DEFECTO
        val lon = galpon.longitud ?: LONGITUD_POR_DEFECTO
        viewModelScope.launch {
            _state.update {
                it.copy(cargandoClima = true, climaError = null, climaUbicacionPorDefecto = galpon.latitud == null || galpon.longitud == null)
            }
            climaRepository.climaActual(lat, lon)
                .onSuccess { c -> _state.update { it.copy(cargandoClima = false, clima = c) } }
                .onFailure { _state.update { it.copy(cargandoClima = false, climaError = "No se pudo obtener el clima exterior") } }
        }
    }

    fun pedirEliminacion() = _state.update { it.copy(confirmandoEliminacion = true) }
    fun cancelarEliminacion() = _state.update { it.copy(confirmandoEliminacion = false) }

    fun eliminar() {
        viewModelScope.launch {
            _state.update { it.copy(confirmandoEliminacion = false, eliminando = true) }
            runCatching { repository.eliminarGalpon(galponId) }
                .onSuccess { _state.update { it.copy(eliminando = false, eliminado = true) } }
                .onFailure { _state.update { it.copy(eliminando = false, mensaje = "No se pudo eliminar el galpón") } }
        }
    }

    fun onTemperaturaChange(v: String) = _state.update { it.copy(temperatura = v, temperaturaError = Validadores.temperatura(v)) }
    fun onHumedadChange(v: String) = _state.update { it.copy(humedad = v, humedadError = Validadores.humedad(v)) }
    fun mensajeMostrado() = _state.update { it.copy(mensaje = null) }
    fun medicionConfirmada() = _state.update { it.copy(medicionRegistrada = false) }

    fun registrarMedicion() {
        val s = _state.value
        val errorTemp = Validadores.temperatura(s.temperatura)
        val errorHum = Validadores.humedad(s.humedad)
        if (errorTemp != null || errorHum != null) {
            _state.update { it.copy(temperaturaError = errorTemp, humedadError = errorHum) }
            return
        }
        val temp = Validadores.parsearDecimal(s.temperatura) ?: return
        val hum = Validadores.parsearDecimal(s.humedad) ?: return
        viewModelScope.launch {
            _state.update { it.copy(guardando = true) }
            runCatching { repository.registrarMedicion(galponId, temp, hum) }
                .onSuccess {
                    // Notificacion de color si el galpon cambio de estado con esta medicion
                    runCatching { verificador.procesar(repository.observarGalpones().first()) }
                    val aviso = when (EstadoGalpon.desdeTemperatura(temp)) {
                        EstadoGalpon.CRITICO -> "Medición registrada. ¡Se generó una alerta crítica!"
                        EstadoGalpon.ADVERTENCIA -> "Medición registrada. Se generó una alerta de advertencia."
                        EstadoGalpon.NORMAL -> "Medición registrada correctamente."
                    }
                    _state.update {
                        it.copy(guardando = false, temperatura = "", humedad = "", mensaje = aviso, medicionRegistrada = true)
                    }
                }
                .onFailure { _state.update { it.copy(guardando = false, mensaje = "No se pudo registrar la medición") } }
        }
    }

    companion object {
        /** Melipilla, se usa si el galpon no tiene ubicacion registrada. */
        const val LATITUD_POR_DEFECTO = -33.6891
        const val LONGITUD_POR_DEFECTO = -71.2153
    }
}
