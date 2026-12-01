package com.avialert.data.repository

import com.avialert.data.local.SessionManager
import com.avialert.data.local.dao.UsuarioDao
import com.avialert.data.local.entity.UsuarioEntity
import com.avialert.data.local.entity.toDomain
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario
import com.avialert.domain.repository.AuthRepository
import java.security.MessageDigest
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val dao: UsuarioDao,
    private val session: SessionManager
) : AuthRepository {

    override suspend fun registrar(nombre: String, email: String, password: String, rol: Rol): Result<Usuario> =
        runCatching {
            val correo = email.trim().lowercase()
            if (dao.buscarPorEmail(correo) != null) {
                throw IllegalStateException("Ya existe una cuenta con ese correo")
            }
            val salt = generarSalt()
            val entidad = UsuarioEntity(
                nombre = nombre.trim(),
                email = correo,
                passwordHash = hash(password, salt),
                salt = salt,
                rol = rol.name
            )
            val usuario = entidad.copy(id = dao.insertar(entidad)).toDomain()
            session.guardarSesion(usuario)
            usuario
        }

    override suspend fun iniciarSesion(email: String, password: String): Result<Usuario> = runCatching {
        val entidad = dao.buscarPorEmail(email.trim().lowercase())
        val hashIngresado = entidad?.let { hash(password, it.salt) }
        val coincide = entidad != null && MessageDigest.isEqual(
            hashIngresado!!.toByteArray(), entidad.passwordHash.toByteArray()
        )
        if (!coincide) throw IllegalStateException("Correo o contraseña incorrectos")
        val usuario = entidad!!.toDomain()
        session.guardarSesion(usuario)
        usuario
    }

    override fun sesionActual(): Usuario? = session.obtenerSesion()

    override fun cerrarSesion() = session.cerrarSesion()

    // La contraseña nunca se guarda en claro: SHA-256 con salt aleatorio por usuario.
    private fun hash(password: String, salt: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((salt + password).toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun generarSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
