package com.avialert.data.repository

import com.avialert.data.local.SessionManager
import com.avialert.data.remote.api.UsuariosApi
import com.avialert.data.remote.dto.CambioPasswordRequestDto
import com.avialert.data.remote.dto.LoginRequestDto
import com.avialert.data.remote.dto.PerfilRequestDto
import com.avialert.data.remote.dto.RecuperarRequestDto
import com.avialert.data.remote.dto.RegistroRequestDto
import com.avialert.data.remote.dto.RestablecerRequestDto
import com.avialert.data.remote.dto.SesionDto
import com.avialert.data.remote.error.RepositorioRemoto
import com.avialert.data.remote.mapper.toDomain
import com.avialert.domain.model.Usuario
import com.avialert.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hereda de RepositorioRemoto: cada llamada pasa por su try-catch, que convierte
 * HttpException / IOException en AppException.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: UsuariosApi,
    private val session: SessionManager
) : RepositorioRemoto(), AuthRepository {

    override suspend fun registrar(nombre: String, email: String, password: String): Result<Usuario> = intentar {
        val sesion = api.registrar(RegistroRequestDto(nombre.trim(), email.trim().lowercase(), password))
        guardar(sesion)
    }

    override suspend fun iniciarSesion(email: String, password: String): Result<Usuario> = intentar {
        guardar(api.login(LoginRequestDto(email.trim().lowercase(), password)))
    }

    override suspend fun solicitarRecuperacion(email: String): Result<String?> = intentar {
        api.recuperar(RecuperarRequestDto(email.trim().lowercase())).codigoDemo
    }

    override suspend fun restablecerPassword(email: String, codigo: String, nuevaPassword: String): Result<Unit> = intentar {
        api.restablecer(RestablecerRequestDto(email.trim().lowercase(), codigo.trim(), nuevaPassword))
        Unit
    }

    override suspend fun refrescarSesion(): Result<Usuario> = intentar {
        val usuario = api.yo().toDomain()
        session.actualizarUsuario(usuario)
        usuario
    }

    override suspend fun actualizarPerfil(nombre: String, email: String, telefono: String?): Result<Usuario> = intentar {
        val dto = api.actualizarPerfil(
            PerfilRequestDto(nombre.trim(), email.trim().lowercase(), telefono?.replace(" ", "")?.replace("-", "")?.ifBlank { null })
        )
        val usuario = dto.toDomain()
        session.actualizarUsuario(usuario)
        usuario
    }

    override suspend fun cambiarPassword(actual: String, nueva: String): Result<Unit> = intentar {
        api.cambiarPassword(CambioPasswordRequestDto(actual, nueva))
        Unit
    }

    override fun sesionActual(): Usuario? = session.obtenerSesion()

    override fun cerrarSesion() = session.cerrarSesion()

    override fun fotoPerfil(): String? = session.obtenerSesion()?.let { session.fotoPerfil(it.id) }

    override fun guardarFotoPerfil(uri: String?) {
        session.obtenerSesion()?.let { session.guardarFotoPerfil(it.id, uri) }
    }

    private fun guardar(sesion: SesionDto): Usuario {
        val usuario = sesion.usuario.toDomain()
        session.guardarSesion(sesion.token, usuario)
        return usuario
    }
}
