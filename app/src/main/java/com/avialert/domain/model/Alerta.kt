package com.avialert.domain.model

data class Alerta(
    val id: Long,
    val galponId: Long,
    val galponNombre: String,
    val severidad: EstadoGalpon,
    val mensaje: String,
    val fechaHora: Long,
    val atendida: Boolean,
    val observacion: String?
)
