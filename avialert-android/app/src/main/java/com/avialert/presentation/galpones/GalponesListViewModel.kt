package com.avialert.presentation.galpones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.device.VerificadorEstados
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.GalponRepository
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

data class GalponesListState(
    val galpones: List<Galpon> = emptyList(),
    val nombreUsuario: String = "",
    val rol: Rol = Rol.OPERARIO,
    val cargando: Boolean = true,
    val sincronizando: Boolean = false,
    val error: String? = null
) {
    val normales get() = galpones.count { it.estado == EstadoGalpon.NORMAL }
    val advertencias get() = galpones.count { it.estado == EstadoGalpon.ADVERTENCIA }
    val criticos get() = galpones.count { it.estado == EstadoGalpon.CRITICO }
}

@HiltViewModel
class GalponesListViewModel @Inject constructor(
    private val repository: GalponRepository,
    private val auth: AuthRepository,
    private val verificador: VerificadorEstados
) : ViewModel() {

    private val _state = MutableStateFlow(GalponesListState())
    val state: StateFlow<GalponesListState> = _state.asStateFlow()

    init {
        auth.sesionActual()?.let { usuario ->
            _state.update { it.copy(nombreUsuario = usuario.nombre, rol = usuario.rol) }
        }
        repository.observarGalpones()
            .onEach { lista -> _state.update { it.copy(galpones = lista, cargando = false) } }
            .launchIn(viewModelScope)
        refrescar()
    }

    /** Descarga los galpones desde ms-galpones (GET /api/galpones). */
    fun refrescar() {
        viewModelScope.launch {
            _state.update { it.copy(sincronizando = true, error = null) }
            val resultado = repository.refrescarGalpones()
            // Si algun galpon cambio de estado, llega una notificacion de su color
            if (resultado.isSuccess) runCatching { verificador.procesar(repository.observarGalpones().first()) }
            _state.update {
                it.copy(
                    sincronizando = false,
                    error = resultado.exceptionOrNull()?.let { MENSAJE_SIN_CONEXION }
                )
            }
        }
    }

    fun errorMostrado() = _state.update { it.copy(error = null) }

    fun cerrarSesion() = auth.cerrarSesion()

    companion object {
        const val MENSAJE_SIN_CONEXION = "No se pudo conectar con el servidor. Mostrando datos guardados."
    }
}
