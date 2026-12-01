package com.avialert.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- ms-galpones ----------
data class GalponDto(
    val id: Long,
    val nombre: String,
    val granja: String,
    val temperatura: Double,
    val humedad: Double,
    val estado: String,
    val fotoUri: String?,
    val latitud: Double?,
    val longitud: Double?,
    val ultimaActualizacion: Long,
    val direccion: String? = null
)

data class GalponRequestDto(
    val nombre: String,
    val granja: String,
    val temperatura: Double?,
    val humedad: Double?,
    val fotoUri: String?,
    val latitud: Double?,
    val longitud: Double?,
    val direccion: String? = null
)

data class MedicionDto(
    val id: Long,
    val galponId: Long,
    val temperatura: Double,
    val humedad: Double,
    val fechaHora: Long
)

data class MedicionRequestDto(val temperatura: Double, val humedad: Double)

// ---------- ms-alertas ----------
data class AlertaDto(
    val id: Long,
    val galponId: Long,
    val galponNombre: String,
    val severidad: String,
    val mensaje: String,
    val fechaHora: Long,
    val atendida: Boolean,
    val observacion: String?
)

data class AtenderRequestDto(val observacion: String)

// ---------- API externa: Open-Meteo ----------
data class ClimaResponseDto(
    val current: ClimaActualDto?
)

data class ClimaActualDto(
    val time: String,
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("relative_humidity_2m") val humedad: Double,
    @SerializedName("wind_speed_10m") val viento: Double,
    @SerializedName("weather_code") val codigo: Int
)
