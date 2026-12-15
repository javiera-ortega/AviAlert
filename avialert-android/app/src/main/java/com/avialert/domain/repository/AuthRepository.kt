package com.avialert.domain.repository

import com.avialert.domain.model.Usuario

/**
 * Autenticacion contra ms-usuarios. Todas las operaciones remotas devuelven Result:
 * en caso de error, la excepcion es una subclase de AppException con un mensaje listo para mostrar.
 */
interface AuthRepository {
    /** Registro publico: la cuenta se crea como Operario. */
    suspend fun registrar(nombre: String, email: String, password: String): Result<Usuario>
    suspend fun iniciarSesion(email: String, password: String): Result<Usuario>

    /** Pide el codigo de recuperacion. Devuelve el codigo solo si el backend esta en modo demo. */
    suspend fun solicitarRecuperacion(email: String): Result<String?>
    suspend fun restablecerPassword(email: String, codigo: String, nuevaPassword: String): Result<Unit>

    /** GET /api/usuarios/me: trae los datos frescos (por si el admin cambio el rol). */
    suspend fun refrescarSesion(): Result<Usuario>
    suspend fun actualizarPerfil(nombre: String, email: String, telefono: String?): Result<Usuario>
    suspend fun cambiarPassword(actual: String, nueva: String): Result<Unit>

    fun sesionActual(): Usuario?
    fun cerrarSesion()

    /** Foto de perfil: solo almacenamiento local (ruta de un archivo privado de la app). */
    fun fotoPerfil(): String?
    fun guardarFotoPerfil(uri: String?)
}
