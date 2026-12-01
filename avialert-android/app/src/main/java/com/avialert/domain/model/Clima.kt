package com.avialert.domain.model

/** Clima exterior actual en la ubicacion del galpon (viene de la API externa Open-Meteo). */
data class Clima(
    val temperatura: Double,
    val humedad: Double,
    val viento: Double,
    val codigo: Int,
    val hora: String
) {
    val descripcion: String get() = DescripcionClima.desdeCodigo(codigo)
}
