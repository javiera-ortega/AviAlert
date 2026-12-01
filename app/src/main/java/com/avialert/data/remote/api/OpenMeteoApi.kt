package com.avialert.data.remote.api

import com.avialert.data.remote.dto.ClimaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API EXTERNA (de terceros, publica y sin API key): https://open-meteo.com
 * Ejemplo: https://api.open-meteo.com/v1/forecast?latitude=-33.69&longitude=-71.21
 *          &current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code
 */
interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaResponseDto
}
