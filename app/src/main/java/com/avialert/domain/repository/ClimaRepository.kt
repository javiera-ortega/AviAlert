package com.avialert.domain.repository

import com.avialert.domain.model.Clima

interface ClimaRepository {
    suspend fun climaActual(latitud: Double, longitud: Double): Result<Clima>
}
