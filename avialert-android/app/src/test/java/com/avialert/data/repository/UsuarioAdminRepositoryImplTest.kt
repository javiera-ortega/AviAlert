package com.avialert.data.repository

import com.avialert.data.local.dao.RolDao
import com.avialert.data.local.dao.UsuarioDao
import com.avialert.data.local.entity.RolEntity
import com.avialert.data.local.entity.UsuarioEntity
import com.avialert.data.remote.api.UsuariosApi
import com.avialert.data.remote.dto.RolDto
import com.avialert.data.remote.dto.UsuarioDto
import com.avialert.domain.error.AppException
import com.avialert.domain.model.Permiso
import com.avialert.domain.model.Rol
import com.avialert.util.httpError
import com.avialert.util.respuestaError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class UsuarioAdminRepositoryImplTest {

    private val api = mockk<UsuariosApi>()
    private val usuarioDao = mockk<UsuarioDao>(relaxed = true)
    private val rolDao = mockk<RolDao>(relaxed = true)
    private val repo = UsuarioAdminRepositoryImpl(api, usuarioDao, rolDao)

    private val rolDto = RolDto(1, "OPERARIO", "Operario", "desc", listOf("REGISTRAR_MEDICIONES"), true, 3)
    private val usuarioDto = UsuarioDto(7, "Pedro Soto", "pedro@avialert.cl", "+56911112222", true, 0, rolDto)

    @Test
    fun `refrescar usuarios guarda en Room y borra los que ya no existen`() = runTest {
        coEvery { api.listarUsuarios() } returns listOf(usuarioDto)

        assertTrue(repo.refrescarUsuarios().isSuccess)

        coVerify { usuarioDao.guardarTodos(match { it.single().rolPermisos == "REGISTRAR_MEDICIONES" }) }
        coVerify { usuarioDao.eliminarExcepto(listOf(7L)) }
    }

    @Test
    fun `observar usuarios convierte la cache al modelo de dominio`() = runTest {
        every { usuarioDao.observarTodos() } returns flowOf(
            listOf(UsuarioEntity(7, "Pedro", "p@a.cl", null, false, 1, "OPERARIO", "Operario", "REGISTRAR_MEDICIONES"))
        )
        val usuario = repo.observarUsuarios().first().single()
        assertEquals("Operario", usuario.rol.etiqueta)
        assertTrue(usuario.rol.puedeRegistrarMediciones)
        assertEquals(false, usuario.activo)
    }

    @Test
    fun `crear usuario envia el rol y guarda en cache`() = runTest {
        coEvery { api.crearUsuario(any()) } returns usuarioDto

        val creado = repo.crearUsuario("Pedro Soto", " Pedro@AviAlert.cl ", "", "Clave1234", 1, true).getOrThrow()

        assertEquals(7L, creado.id)
        coVerify { api.crearUsuario(match { it.email == "pedro@avialert.cl" && it.telefono == null && it.rolId == 1L }) }
        coVerify { usuarioDao.guardar(any()) }
    }

    @Test
    fun `actualizar con password vacia no la envia y conflicto se propaga`() = runTest {
        coEvery { api.actualizarUsuario(7, any()) } returns usuarioDto
        assertTrue(repo.actualizarUsuario(7, "Pedro", "pedro@avialert.cl", null, "", 1, false).isSuccess)
        coVerify { api.actualizarUsuario(7, match { it.password == null && !it.activo }) }

        coEvery { api.actualizarUsuario(8, any()) } throws httpError(409, """{"error":"Ya existe una cuenta con ese correo"}""")
        val error = repo.actualizarUsuario(8, "X", "x@a.cl", null, null, 1, true).exceptionOrNull()
        assertTrue(error is AppException.Conflicto)
    }

    @Test
    fun `eliminar usuario borra de la cache solo si el backend respondio 2xx`() = runTest {
        coEvery { api.eliminarUsuario(7) } returns Response.success(Unit)
        assertTrue(repo.eliminarUsuario(7).isSuccess)
        coVerify { usuarioDao.eliminar(7) }

        coEvery { api.eliminarUsuario(8) } returns respuestaError(400, """{"error":"No puedes eliminar tu propia cuenta"}""")
        val error = repo.eliminarUsuario(8).exceptionOrNull()
        assertEquals("No puedes eliminar tu propia cuenta", error?.message)
        coVerify(exactly = 0) { usuarioDao.eliminar(8) }
    }

    @Test
    fun `roles - refrescar, obtener, crear, editar y eliminar`() = runTest {
        coEvery { api.listarRoles() } returns listOf(rolDto)
        assertTrue(repo.refrescarRoles().isSuccess)
        coVerify { rolDao.eliminarExcepto(listOf(1L)) }

        coEvery { rolDao.obtenerPorId(1) } returns RolEntity(1, "OPERARIO", "Operario", "", "REGISTRAR_MEDICIONES", true, 0)
        assertEquals("OPERARIO", repo.obtenerRol(1)?.codigo)
        coEvery { rolDao.obtenerPorId(99) } returns null
        assertNull(repo.obtenerRol(99))

        val nuevo = Rol(codigo = "VET", etiqueta = " Veterinario ", permisos = setOf(Permiso.ATENDER_ALERTAS))
        coEvery { api.crearRol(any()) } returns RolDto(9, "VETERINARIO", "Veterinario", permisos = listOf("ATENDER_ALERTAS"))
        assertEquals(9L, repo.guardarRol(nuevo).getOrThrow().id)
        coVerify { api.crearRol(match { it.nombre == "Veterinario" && it.descripcion == null }) }

        coEvery { api.actualizarRol(9, any()) } returns RolDto(9, "VETERINARIO", "Vet", permisos = listOf("ATENDER_ALERTAS"))
        assertEquals("Vet", repo.guardarRol(nuevo.copy(id = 9)).getOrThrow().etiqueta)

        coEvery { api.eliminarRol(9) } returns Response.success(Unit)
        assertTrue(repo.eliminarRol(9).isSuccess)
        coVerify { rolDao.eliminar(9) }
    }

    @Test
    fun `observar roles desde la cache`() = runTest {
        every { rolDao.observarTodos() } returns flowOf(listOf(RolEntity(4, "ADMINISTRADOR", "Admin", "", "GESTIONAR_USUARIOS", true, 1)))
        assertTrue(repo.observarRoles().first().single().esAdministrador)
    }
}
