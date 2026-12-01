package com.avialert.data.repository

import com.avialert.data.local.SessionManager
import com.avialert.data.local.dao.UsuarioDao
import com.avialert.data.local.entity.UsuarioEntity
import com.avialert.domain.model.Rol
import com.avialert.util.Datos
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Almacenamiento local: usuarios en Room y sesion en SharedPreferences (ambos mockeados). */
class AuthRepositoryImplTest {

    private val dao = mockk<UsuarioDao>()
    private val session = mockk<SessionManager>(relaxed = true)
    private val repo = AuthRepositoryImpl(dao, session)

    @Test
    fun `registrar guarda hash (no la contraseña) y abre sesion`() = runTest {
        val guardado = slot<UsuarioEntity>()
        coEvery { dao.buscarPorEmail("ana@avialert.cl") } returns null
        coEvery { dao.insertar(capture(guardado)) } returns 1L

        val usuario = repo.registrar("Ana", " Ana@AviAlert.cl ", "Clave1234", Rol.SUPERVISOR).getOrThrow()

        assertEquals("ana@avialert.cl", usuario.email)
        assertNotEquals("Clave1234", guardado.captured.passwordHash)
        assertEquals(64, guardado.captured.passwordHash.length) // SHA-256 en hexadecimal
        verify { session.guardarSesion(usuario) }
    }

    @Test
    fun `registrar con correo repetido falla`() = runTest {
        coEvery { dao.buscarPorEmail(any()) } returns UsuarioEntity(1, "Ana", "ana@avialert.cl", "h", "s", "OPERARIO")
        assertTrue(repo.registrar("Ana", "ana@avialert.cl", "Clave1234", Rol.OPERARIO).isFailure)
    }

    @Test
    fun `iniciar sesion con la contraseña correcta y luego incorrecta`() = runTest {
        val guardado = slot<UsuarioEntity>()
        coEvery { dao.buscarPorEmail(any()) } returns null
        coEvery { dao.insertar(capture(guardado)) } returns 1L
        repo.registrar("Ana", "ana@avialert.cl", "Clave1234", Rol.SUPERVISOR)
        coEvery { dao.buscarPorEmail("ana@avialert.cl") } returns guardado.captured.copy(id = 1)

        assertTrue(repo.iniciarSesion("ana@avialert.cl", "Clave1234").isSuccess)
        assertTrue(repo.iniciarSesion("ana@avialert.cl", "otraClave").isFailure)
    }

    @Test
    fun `iniciar sesion con correo inexistente falla`() = runTest {
        coEvery { dao.buscarPorEmail(any()) } returns null
        assertTrue(repo.iniciarSesion("nadie@avialert.cl", "x").isFailure)
    }

    @Test
    fun `sesion actual y cerrar sesion delegan en SessionManager`() {
        every { session.obtenerSesion() } returns Datos.supervisor
        assertEquals(Datos.supervisor, repo.sesionActual())
        repo.cerrarSesion()
        verify { session.cerrarSesion() }
    }
}
