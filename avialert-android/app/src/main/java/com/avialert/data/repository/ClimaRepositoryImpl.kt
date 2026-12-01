package com.avialert.data.repository

import com.avialert.data.remote.api.OpenMeteoApi
import com.avialert.data.remote.mapper.toDomain
import com.avialert.domain.model.Clima
import com.avialert.domain.repository.ClimaRepository
import javax.inject.Inject
import javax.inject.Singleton

/** Consume la API externa Open-Meteo. No guarda nada en Room ni toca los microservicios. */
@Singleton
class ClimaRepositoryImpl @Inject constructor(
    private val api: OpenMeteoApi
) : ClimaRepository {

    override suspend fun climaActual(latitud: Double, longitud: Double): Result<Clima> = runCatching {
        val actual = api.climaActual(latitud, longitud).current
            ?: error("Open-Meteo no devolvió datos actuales")
        actual.toDomain()
    }
}
