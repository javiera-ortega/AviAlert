package com.avialert.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios", indices = [Index(value = ["email"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val rol: String
)

@Entity(tableName = "galpones")
data class GalponEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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

@Entity(tableName = "mediciones", indices = [Index("galponId")])
data class MedicionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val galponId: Long,
    val temperatura: Double,
    val humedad: Double,
    val fechaHora: Long
)

@Entity(tableName = "alertas")
data class AlertaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val galponId: Long,
    val galponNombre: String,
    val severidad: String,
    val mensaje: String,
    val fechaHora: Long,
    val atendida: Boolean = false,
    val observacion: String? = null
)
