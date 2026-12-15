package com.avialert.data.remote.mapper

import com.avialert.data.local.entity.RolEntity
import com.avialert.data.local.entity.UsuarioEntity
import com.avialert.data.remote.dto.RolDto
import com.avialert.data.remote.dto.RolRequestDto
import com.avialert.data.remote.dto.UsuarioDto
import com.avialert.domain.model.Permiso
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario

fun RolDto.toDomain(): Rol = Rol(
    id = id, codigo = codigo, etiqueta = nombre, descripcion = descripcion.orEmpty(),
    permisos = Permiso.desdeCodigos(permisos), sistema = sistema, cantidadUsuarios = cantidadUsuarios
)

fun UsuarioDto.toDomain(): Usuario = Usuario(
    id = id, nombre = nombre, email = email, rol = rol.toDomain(), telefono = telefono, activo = activo
)

fun RolDto.toEntity(): RolEntity = toDomain().toEntity()

fun UsuarioDto.toEntity(): UsuarioEntity = toDomain().toEntity()

fun Rol.toEntity(): RolEntity = RolEntity(
    id = id, codigo = codigo, nombre = etiqueta, descripcion = descripcion,
    permisos = Permiso.aTexto(permisos), sistema = sistema, cantidadUsuarios = cantidadUsuarios
)

fun RolEntity.toDomain(): Rol = Rol(
    id = id, codigo = codigo, etiqueta = nombre, descripcion = descripcion,
    permisos = Permiso.desdeTexto(permisos), sistema = sistema, cantidadUsuarios = cantidadUsuarios
)

fun Usuario.toEntity(): UsuarioEntity = UsuarioEntity(
    id = id, nombre = nombre, email = email, telefono = telefono, activo = activo,
    rolId = rol.id, rolCodigo = rol.codigo, rolNombre = rol.etiqueta, rolPermisos = Permiso.aTexto(rol.permisos)
)

fun UsuarioEntity.toDomain(): Usuario = Usuario(
    id = id, nombre = nombre, email = email, telefono = telefono, activo = activo,
    rol = Rol(id = rolId, codigo = rolCodigo, etiqueta = rolNombre, permisos = Permiso.desdeTexto(rolPermisos))
)

fun Rol.toRequest(): RolRequestDto = RolRequestDto(
    nombre = etiqueta.trim(),
    descripcion = descripcion.trim().ifBlank { null },
    permisos = permisos.map { it.name }.sorted()
)
