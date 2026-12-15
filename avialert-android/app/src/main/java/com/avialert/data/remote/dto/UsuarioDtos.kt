package com.avialert.data.remote.dto

// ---------- ms-usuarios ----------
// Campos opcionales con valor por defecto: si el backend omite alguno, Gson no deja nulls inesperados.

data class RolDto(
    val id: Long,
    val codigo: String,
    val nombre: String,
    val descripcion: String? = null,
    val permisos: List<String>? = null,
    val sistema: Boolean = false,
    val cantidadUsuarios: Int = 0
)

data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String? = null,
    val activo: Boolean = true,
    val creadoEn: Long = 0,
    val rol: RolDto
)

data class SesionDto(val token: String, val usuario: UsuarioDto)

data class LoginRequestDto(val email: String, val password: String)

data class RegistroRequestDto(val nombre: String, val email: String, val password: String)

data class RecuperarRequestDto(val email: String)

data class RecuperacionDto(val mensaje: String, val codigoDemo: String? = null)

data class RestablecerRequestDto(val email: String, val codigo: String, val nuevaPassword: String)

data class PerfilRequestDto(val nombre: String, val email: String, val telefono: String?)

data class CambioPasswordRequestDto(val passwordActual: String, val nuevaPassword: String)

data class UsuarioAdminRequestDto(
    val nombre: String,
    val email: String,
    val telefono: String?,
    val password: String?,
    val rolId: Long,
    val activo: Boolean
)

data class RolRequestDto(val nombre: String, val descripcion: String?, val permisos: List<String>)

data class MensajeDto(val mensaje: String)
