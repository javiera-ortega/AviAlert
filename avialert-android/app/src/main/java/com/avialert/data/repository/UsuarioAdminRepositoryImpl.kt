package com.avialert.data.repository

import com.avialert.data.local.dao.RolDao
import com.avialert.data.local.dao.UsuarioDao
import com.avialert.data.remote.api.UsuariosApi
import com.avialert.data.remote.dto.UsuarioAdminRequestDto
import com.avialert.data.remote.error.ErroresHttp
import com.avialert.data.remote.error.RepositorioRemoto
import com.avialert.data.remote.mapper.toDomain
import com.avialert.data.remote.mapper.toEntity
import com.avialert.data.remote.mapper.toRequest
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario
import com.avialert.domain.repository.UsuarioAdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsuarioAdminRepositoryImpl @Inject constructor(
    private val api: UsuariosApi,
    private val usuarioDao: UsuarioDao,
    private val rolDao: RolDao
) : RepositorioRemoto(), UsuarioAdminRepository {

    // ---------- Usuarios ----------

    override fun observarUsuarios(): Flow<List<Usuario>> =
        usuarioDao.observarTodos().map { lista -> lista.map { it.toDomain() } }

    override suspend fun refrescarUsuarios(): Result<Unit> = intentar {
        val remotos = api.listarUsuarios()
        usuarioDao.guardarTodos(remotos.map { it.toEntity() })
        usuarioDao.eliminarExcepto(remotos.map { it.id })
    }

    override suspend fun obtenerUsuario(id: Long): Usuario? = usuarioDao.obtenerPorId(id)?.toDomain()

    override suspend fun crearUsuario(
        nombre: String, email: String, telefono: String?, password: String, rolId: Long, activo: Boolean
    ): Result<Usuario> = intentar {
        val dto = api.crearUsuario(request(nombre, email, telefono, password, rolId, activo))
        usuarioDao.guardar(dto.toEntity())
        dto.toDomain()
    }

    override suspend fun actualizarUsuario(
        id: Long, nombre: String, email: String, telefono: String?, password: String?, rolId: Long, activo: Boolean
    ): Result<Usuario> = intentar {
        val dto = api.actualizarUsuario(id, request(nombre, email, telefono, password, rolId, activo))
        usuarioDao.guardar(dto.toEntity())
        dto.toDomain()
    }

    override suspend fun eliminarUsuario(id: Long): Result<Unit> = intentar {
        verificar(api.eliminarUsuario(id))
        usuarioDao.eliminar(id)
    }

    // ---------- Roles ----------

    override fun observarRoles(): Flow<List<Rol>> =
        rolDao.observarTodos().map { lista -> lista.map { it.toDomain() } }

    override suspend fun refrescarRoles(): Result<Unit> = intentar {
        val remotos = api.listarRoles()
        rolDao.guardarTodos(remotos.map { it.toEntity() })
        rolDao.eliminarExcepto(remotos.map { it.id })
    }

    override suspend fun obtenerRol(id: Long): Rol? = rolDao.obtenerPorId(id)?.toDomain()

    override suspend fun guardarRol(rol: Rol): Result<Rol> = intentar {
        val dto = if (rol.id == 0L) api.crearRol(rol.toRequest()) else api.actualizarRol(rol.id, rol.toRequest())
        rolDao.guardar(dto.toEntity())
        dto.toDomain()
    }

    override suspend fun eliminarRol(id: Long): Result<Unit> = intentar {
        verificar(api.eliminarRol(id))
        rolDao.eliminar(id)
    }

    // ---------- Auxiliares ----------

    private fun request(
        nombre: String, email: String, telefono: String?, password: String?, rolId: Long, activo: Boolean
    ) = UsuarioAdminRequestDto(
        nombre = nombre.trim(),
        email = email.trim().lowercase(),
        telefono = telefono?.replace(" ", "")?.replace("-", "")?.ifBlank { null },
        password = password?.ifBlank { null },
        rolId = rolId,
        activo = activo
    )

    /** Los DELETE devuelven Response<Unit> (204 sin cuerpo): si no es 2xx se lanza el error traducido. */
    private fun verificar(respuesta: Response<Unit>) {
        if (!respuesta.isSuccessful) {
            throw ErroresHttp.traducir(respuesta.code(), respuesta.errorBody()?.string())
        }
    }
}
