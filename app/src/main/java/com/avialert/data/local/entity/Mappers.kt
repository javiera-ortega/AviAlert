package com.avialert.data.local.entity

import com.avialert.domain.model.Alerta
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Medicion
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario

fun UsuarioEntity.toDomain() = Usuario(id = id, nombre = nombre, email = email, rol = Rol.valueOf(rol))

fun GalponEntity.toDomain() = Galpon(
    id = id, nombre = nombre, granja = granja, temperatura = temperatura, humedad = humedad,
    estado = EstadoGalpon.valueOf(estado), fotoUri = fotoUri, latitud = latitud, longitud = longitud,
    ultimaActualizacion = ultimaActualizacion, direccion = direccion
)

fun Galpon.toEntity() = GalponEntity(
    id = id, nombre = nombre, granja = granja, temperatura = temperatura, humedad = humedad,
    estado = estado.name, fotoUri = fotoUri, latitud = latitud, longitud = longitud,
    ultimaActualizacion = ultimaActualizacion, direccion = direccion
)

fun MedicionEntity.toDomain() = Medicion(id, galponId, temperatura, humedad, fechaHora)

fun AlertaEntity.toDomain() = Alerta(
    id = id, galponId = galponId, galponNombre = galponNombre,
    severidad = EstadoGalpon.valueOf(severidad), mensaje = mensaje, fechaHora = fechaHora,
    atendida = atendida, observacion = observacion
)
