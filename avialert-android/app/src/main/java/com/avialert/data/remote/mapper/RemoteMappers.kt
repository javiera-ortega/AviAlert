package com.avialert.data.remote.mapper

import com.avialert.data.local.entity.AlertaEntity
import com.avialert.data.local.entity.GalponEntity
import com.avialert.data.local.entity.MedicionEntity
import com.avialert.data.remote.dto.AlertaDto
import com.avialert.data.remote.dto.ClimaActualDto
import com.avialert.data.remote.dto.GalponDto
import com.avialert.data.remote.dto.GalponRequestDto
import com.avialert.data.remote.dto.MedicionDto
import com.avialert.domain.model.Clima
import com.avialert.domain.model.Galpon

/** DTO (JSON del microservicio) -> Entity (cache Room). Los ids son los del servidor. */
fun GalponDto.toEntity() = GalponEntity(
    id = id, nombre = nombre, granja = granja, temperatura = temperatura, humedad = humedad,
    estado = estado, fotoUri = fotoUri, latitud = latitud, longitud = longitud,
    ultimaActualizacion = ultimaActualizacion, direccion = direccion
)

fun MedicionDto.toEntity() = MedicionEntity(
    id = id, galponId = galponId, temperatura = temperatura, humedad = humedad, fechaHora = fechaHora
)

fun AlertaDto.toEntity() = AlertaEntity(
    id = id, galponId = galponId, galponNombre = galponNombre, severidad = severidad,
    mensaje = mensaje, fechaHora = fechaHora, atendida = atendida, observacion = observacion
)

/** Dominio -> cuerpo del POST/PUT. */
fun Galpon.toRequest() = GalponRequestDto(
    nombre = nombre, granja = granja, temperatura = temperatura, humedad = humedad,
    fotoUri = fotoUri, latitud = latitud, longitud = longitud, direccion = direccion
)

fun ClimaActualDto.toDomain() = Clima(
    temperatura = temperatura, humedad = humedad, viento = viento, codigo = codigo, hora = time
)
