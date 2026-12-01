package com.avialert.data.repository

import com.avialert.data.local.dao.AlertaDao
import com.avialert.data.local.dao.GalponDao
import com.avialert.data.local.dao.MedicionDao
import com.avialert.data.local.entity.toDomain
import com.avialert.data.remote.api.AlertasApi
import com.avialert.data.remote.api.GalponesApi
import com.avialert.data.remote.dto.AtenderRequestDto
import com.avialert.data.remote.dto.MedicionRequestDto
import com.avialert.data.remote.mapper.toEntity
import com.avialert.data.remote.mapper.toRequest
import com.avialert.domain.model.Alerta
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Medicion
import com.avialert.domain.repository.GalponRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persistencia REMOTA en los microservicios + cache LOCAL en Room.
 *
 * Flujo de datos:  Pantalla -> ViewModel -> GalponRepositoryImpl -> Retrofit -> ms-galpones / ms-alertas -> Supabase
 *                                                                \-> Room (cache) -> Flow -> Pantalla
 *
 * Toda escritura va primero al microservicio; solo si responde OK se actualiza la cache.
 * Asi la app nunca muestra datos que no existan en la base de datos del servidor.
 */
@Singleton
class GalponRepositoryImpl @Inject constructor(
    private val galponesApi: GalponesApi,
    private val alertasApi: AlertasApi,
    private val galponDao: GalponDao,
    private val medicionDao: MedicionDao,
    private val alertaDao: AlertaDao
) : GalponRepository {

    // ---------------- Lectura (desde la cache) ----------------

    override fun observarGalpones(): Flow<List<Galpon>> =
        galponDao.observarTodos().map { lista -> lista.map { it.toDomain() } }

    override fun observarGalpon(id: Long): Flow<Galpon?> =
        galponDao.observarPorId(id).map { it?.toDomain() }

    override suspend fun obtenerGalpon(id: Long): Galpon? = galponDao.obtenerPorId(id)?.toDomain()

    override fun observarMediciones(galponId: Long): Flow<List<Medicion>> =
        medicionDao.observarPorGalpon(galponId).map { lista -> lista.map { it.toDomain() } }

    override suspend fun obtenerMediciones(galponId: Long): List<Medicion> {
        runCatching { galponesApi.mediciones(galponId) }
            .onSuccess { remotas ->
                medicionDao.eliminarPorGalpon(galponId)
                medicionDao.guardarTodas(remotas.map { it.toEntity() })
            }
        return medicionDao.obtenerPorGalpon(galponId).map { it.toDomain() }
    }

    override fun observarAlertasActivas(): Flow<List<Alerta>> =
        alertaDao.observarActivas().map { lista -> lista.map { it.toDomain() } }

    // ---------------- Sincronizacion (microservicio -> cache) ----------------

    override suspend fun refrescarGalpones(): Result<Unit> = runCatching {
        val remotos = galponesApi.listar()
        galponDao.guardarTodos(remotos.map { it.toEntity() })
        galponDao.eliminarExcepto(remotos.map { it.id })
    }

    override suspend fun refrescarDetalle(galponId: Long): Result<Unit> = runCatching {
        val galpon = galponesApi.obtener(galponId)
        val mediciones = galponesApi.mediciones(galponId)
        galponDao.guardar(galpon.toEntity())
        medicionDao.eliminarPorGalpon(galponId)
        medicionDao.guardarTodas(mediciones.map { it.toEntity() })
    }

    override suspend fun refrescarAlertas(): Result<Unit> = runCatching {
        val activas = alertasApi.listar(atendida = false)
        alertaDao.guardarTodas(activas.map { it.toEntity() })
        alertaDao.eliminarExcepto(activas.map { it.id })
    }

    // ---------------- Escritura (CRUD en el microservicio) ----------------

    override suspend fun guardarGalpon(galpon: Galpon): Long {
        val guardado = if (galpon.id == 0L) {
            galponesApi.crear(galpon.toRequest())
        } else {
            galponesApi.actualizar(galpon.id, galpon.toRequest())
        }
        galponDao.guardar(guardado.toEntity())
        if (galpon.id == 0L) {
            // Al crear, el servidor registra la primera medicion y puede generar una alerta.
            refrescarDetalle(guardado.id)
            refrescarAlertas()
        }
        return guardado.id
    }

    override suspend fun eliminarGalpon(id: Long) {
        val respuesta = galponesApi.eliminar(id)
        if (!respuesta.isSuccessful) error("El servidor respondió ${respuesta.code()}")
        medicionDao.eliminarPorGalpon(id)
        alertaDao.eliminarPorGalpon(id)
        galponDao.eliminar(id)
    }

    override suspend fun registrarMedicion(galponId: Long, temperatura: Double, humedad: Double) {
        galponesApi.registrarMedicion(galponId, MedicionRequestDto(temperatura, humedad))
        // El microservicio actualizo el estado del galpon y quizas creo una alerta: se sincroniza.
        refrescarDetalle(galponId).getOrThrow()
        refrescarAlertas()
    }

    override suspend fun confirmarAlerta(alertaId: Long, observacion: String) {
        val atendida = alertasApi.atender(alertaId, AtenderRequestDto(observacion.trim()))
        alertaDao.guardar(atendida.toEntity()) // atendida = true -> desaparece de "activas"
    }
}
