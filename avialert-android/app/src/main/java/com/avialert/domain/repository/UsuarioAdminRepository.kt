package com.avialert.domain.repository

import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario
import kotlinx.coroutines.flow.Flow

/**
 * Administracion de usuarios y roles (solo rol con permiso GESTIONAR_USUARIOS).
 * Igual que GalponRepository: la UI observa la cache de Room y "refrescar" la actualiza
 * desde ms-usuarios. Las escrituras van primero al microservicio y luego a la cache.
 */
interface UsuarioAdminRepository {
    fun observarUsuarios(): Flow<List<Usuario>>
    suspend fun refrescarUsuarios(): Result<Unit>
    suspend fun obtenerUsuario(id: Long): Usuario?

    suspend fun crearUsuario(
        nombre: String, email: String, telefono: String?, password: String, rolId: Long, activo: Boolean
    ): Result<Usuario>

    /** password vacia = se mantiene la actual. */
    suspend fun actualizarUsuario(
        id: Long, nombre: String, email: String, telefono: String?, password: String?, rolId: Long, activo: Boolean
    ): Result<Usuario>

    suspend fun eliminarUsuario(id: Long): Result<Unit>

    fun observarRoles(): Flow<List<Rol>>
    suspend fun refrescarRoles(): Result<Unit>
    suspend fun obtenerRol(id: Long): Rol?

    /** id = 0 crea (POST); si no, actualiza (PUT). */
    suspend fun guardarRol(rol: Rol): Result<Rol>
    suspend fun eliminarRol(id: Long): Result<Unit>
}
