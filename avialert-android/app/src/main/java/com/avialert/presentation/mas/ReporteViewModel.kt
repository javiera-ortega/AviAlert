package com.avialert.presentation.mas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avialert.device.ArchivoExportado
import com.avialert.device.ExportadorReporte
import com.avialert.domain.reporte.GeneradorReporte
import com.avialert.domain.reporte.ReporteGalpones
import com.avialert.domain.repository.GalponRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReporteState(
    val cargando: Boolean = true,
    val reporte: ReporteGalpones? = null,
    val sinConexion: Boolean = false,
    val exportando: Boolean = false,
    val archivoParaCompartir: ArchivoExportado? = null,
    val mensaje: String? = null
)

@HiltViewModel
class ReporteViewModel @Inject constructor(
    private val repository: GalponRepository,
    private val exportador: ExportadorReporte
) : ViewModel() {

    private val _state = MutableStateFlow(ReporteState())
    val state: StateFlow<ReporteState> = _state.asStateFlow()

    init {
        generar()
    }

    /** Descarga galpones, mediciones y alertas de los microservicios y calcula el reporte. */
    fun generar() {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true) }
            val galponesOk = repository.refrescarGalpones().isSuccess
            val alertasOk = repository.refrescarAlertas().isSuccess
            runCatching {
                val galpones = repository.observarGalpones().first()
                val mediciones = galpones.associate { it.id to repository.obtenerMediciones(it.id) }
                val alertas = repository.observarAlertasActivas().first()
                GeneradorReporte.generar(galpones, mediciones, alertas, System.currentTimeMillis())
            }.onSuccess { reporte ->
                _state.update { it.copy(cargando = false, reporte = reporte, sinConexion = !(galponesOk && alertasOk)) }
            }.onFailure {
                _state.update { it.copy(cargando = false, mensaje = "No se pudo generar el reporte") }
            }
        }
    }

    fun exportarPdf() = exportar { exportador.exportarPdf(it) }

    fun exportarCsv() = exportar { exportador.exportarCsv(it) }

    private fun exportar(accion: suspend (ReporteGalpones) -> Result<ArchivoExportado>) {
        val reporte = _state.value.reporte ?: return
        viewModelScope.launch {
            _state.update { it.copy(exportando = true) }
            accion(reporte)
                .onSuccess { archivo -> _state.update { it.copy(exportando = false, archivoParaCompartir = archivo) } }
                .onFailure { _state.update { it.copy(exportando = false, mensaje = "No se pudo crear el archivo") } }
        }
    }

    /** La pantalla ya abrio el menu de compartir. */
    fun archivoCompartido() = _state.update { it.copy(archivoParaCompartir = null) }

    fun mensajeMostrado() = _state.update { it.copy(mensaje = null) }
}
