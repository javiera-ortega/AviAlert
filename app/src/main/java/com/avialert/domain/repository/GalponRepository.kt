package com.avialert.domain.repository

import com.avialert.domain.model.Alerta
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Medicion
import kotlinx.coroutines.flow.Flow

/**
 * Fuente de verdad: microservicios ms-galpones y ms-alertas.
 * Room actua como cache local: la UI observa Room (Flow) y los metodos "refrescar"
 * descargan los datos del microservicio y actualizan la cache.
 */
interface GalponRepository {
    fun observarGalpones(): Flow<List<Galpon>>
    fun observarGalpon(id: Long): Flow<Galpon?>
    suspend fun obtenerGalpon(id: Long): Galpon?

    /** GET /api/galpones -> actualiza la cache. */
    suspend fun refrescarGalpones(): Result<Unit>

    /** GET /api/galpones/{id} y /mediciones -> actualiza la cache. */
    suspend fun refrescarDetalle(galponId: Long): Result<Unit>

    /** Crea (id = 0, POST) o actualiza (PUT) un galpon en el microservicio. Devuelve el id. */
    suspend fun guardarGalpon(galpon: Galpon): Long

    /** DELETE /api/galpones/{id} (el microservicio elimina tambien sus mediciones y alertas). */
    suspend fun eliminarGalpon(id: Long)

    fun observarMediciones(galponId: Long): Flow<List<Medicion>>

    /** Historial completo para reportes: lo descarga de ms-galpones y, sin conexion, usa la cache. */
    suspend fun obtenerMediciones(galponId: Long): List<Medicion>

    /** POST /api/galpones/{id}/mediciones: el microservicio recalcula el estado y genera la alerta. */
    suspend fun registrarMedicion(galponId: Long, temperatura: Double, humedad: Double)

    fun observarAlertasActivas(): Flow<List<Alerta>>

    /** GET /api/alertas?atendida=false -> actualiza la cache. */
    suspend fun refrescarAlertas(): Result<Unit>

    /** PUT /api/alertas/{id}/atender */
    suspend fun confirmarAlerta(alertaId: Long, observacion: String)
}
