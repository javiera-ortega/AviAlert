package com.avialert.domain.model

data class Medicion(
    val id: Long,
    val galponId: Long,
    val temperatura: Double,
    val humedad: Double,
    val fechaHora: Long
)
