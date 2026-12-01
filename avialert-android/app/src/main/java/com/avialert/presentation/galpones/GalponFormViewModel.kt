package com.avialert.presentation.galpones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.device.UbicacionProvider
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.repository.GalponRepository
import com.avialert.domain.validation.Validadores
import com.avialert.presentation.navigation.Rutas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GalponFormState(
    val esEdicion: Boolean = false,
    val nombre: String = "",
    val granja: String = "",
    val temperatura: String = "",
    val humedad: String = "",
    val fotoUri: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val direccion: String? = null,
    val nombreError: String? = null,
    val granjaError: String? = null,
    val temperaturaError: String? = null,
    val humedadError: String? = null,
    val obteniendoUbicacion: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val guardado: Boolean = false
) {
    val tieneUbicacion get() = latitud != null && longitud != null
}

@HiltViewModel
class GalponFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: GalponRepository,
    private val ubicacion: UbicacionProvider
) : ViewModel() {

    private val galponId: Long = savedStateHandle[Rutas.ARG_GALPON_ID] ?: -1L
    private var original: Galpon? = null

    private val _state = MutableStateFlow(GalponFormState(esEdicion = galponId != -1L))
    val state: StateFlow<GalponFormState> = _state.asStateFlow()

    init {
        if (galponId != -1L) {
            viewModelScope.launch {
                repository.obtenerGalpon(galponId)?.let { g ->
                    original = g
                    _state.update {
                        it.copy(
                            nombre = g.nombre, granja = g.granja, fotoUri = g.fotoUri,
                            latitud = g.latitud, longitud = g.longitud, direccion = g.direccion
                        )
                    }
                }
            }
        }
    }

    fun onNombreChange(v: String) = _state.update { it.copy(nombre = v, nombreError = Validadores.nombreGalpon(v)) }
    fun onGranjaChange(v: String) = _state.update { it.copy(granja = v, granjaError = Validadores.granja(v)) }
    fun onTemperaturaChange(v: String) = _state.update { it.copy(temperatura = v, temperaturaError = Validadores.temperatura(v)) }
    fun onHumedadChange(v: String) = _state.update { it.copy(humedad = v, humedadError = Validadores.humedad(v)) }

    // ---- Recurso nativo: camara
    fun onFotoCapturada(uri: String) = _state.update { it.copy(fotoUri = uri, mensaje = "Foto guardada") }

    fun onPermisoDenegado(recurso: String) =
        _state.update { it.copy(mensaje = "Permiso de $recurso denegado. Puedes habilitarlo en Ajustes del dispositivo.") }

    // ---- Recurso nativo: ubicacion
    fun obtenerUbicacion() {
        viewModelScope.launch {
            _state.update { it.copy(obteniendoUbicacion = true) }
            ubicacion.obtenerActual()
                .onSuccess { (lat, lon) ->
                    _state.update { it.copy(latitud = lat, longitud = lon, direccion = null) }
                    // Geocodificacion inversa: coordenadas -> direccion legible
                    val direccion = ubicacion.obtenerDireccion(lat, lon)
                    _state.update {
                        it.copy(
                            direccion = direccion,
                            mensaje = if (direccion != null) "Ubicación registrada" else "Ubicación registrada (sin dirección disponible)"
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(mensaje = e.message ?: "No se pudo obtener la ubicación") }
                }
            _state.update { it.copy(obteniendoUbicacion = false) }
        }
    }

    fun mensajeMostrado() = _state.update { it.copy(mensaje = null) }

    fun guardar() {
        val s = _state.value
        val errorNombre = Validadores.nombreGalpon(s.nombre)
        val errorGranja = Validadores.granja(s.granja)
        // La lectura inicial solo se pide al crear; al editar se conserva la ultima medicion.
        val errorTemp = if (s.esEdicion) null else Validadores.temperatura(s.temperatura)
        val errorHum = if (s.esEdicion) null else Validadores.humedad(s.humedad)
        if (listOf(errorNombre, errorGranja, errorTemp, errorHum).any { it != null }) {
            _state.update {
                it.copy(nombreError = errorNombre, granjaError = errorGranja, temperaturaError = errorTemp, humedadError = errorHum)
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(guardando = true) }
            val base = original
            val galpon = if (base != null) {
                base.copy(
                    nombre = s.nombre.trim(), granja = s.granja.trim(),
                    fotoUri = s.fotoUri, latitud = s.latitud, longitud = s.longitud, direccion = s.direccion
                )
            } else {
                val temp = Validadores.parsearDecimal(s.temperatura) ?: 0.0
                Galpon(
                    nombre = s.nombre.trim(), granja = s.granja.trim(),
                    temperatura = temp, humedad = Validadores.parsearDecimal(s.humedad) ?: 0.0,
                    estado = EstadoGalpon.desdeTemperatura(temp),
                    fotoUri = s.fotoUri, latitud = s.latitud, longitud = s.longitud, direccion = s.direccion
                )
            }
            runCatching { repository.guardarGalpon(galpon) }
                .onSuccess { _state.update { it.copy(guardando = false, guardado = true) } }
                .onFailure { _state.update { it.copy(guardando = false, mensaje = "No se pudo guardar el galpón") } }
        }
    }
}
