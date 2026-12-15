package com.avialert.data.repository

import com.avialert.data.local.SessionManager
import com.avialert.data.remote.api.UsuariosApi
import com.avialert.data.remote.dto.MensajeDto
import com.avialert.data.remote.dto.RecuperacionDto
import com.avialert.data.remote.dto.RolDto
import com.avialert.data.remote.dto.SesionDto
import com.avialert.data.remote.dto.UsuarioDto
import com.avialert.domain.error.AppException
import com.avialert.domain.model.Permiso
import com.avialert.util.Datos
import com.avialert.util.httpError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AuthRepositoryImplTest {

    private val api = mockk<UsuariosApi>()
    private val session = mockk<SessionManager>(relaxed = true)
    private val repo = AuthRepositoryImpl(api, session)

    private val rolDto = RolDto(2, "SUPERVISOR", "Supervisor", permisos = listOf("ATENDER_ALERTAS", "GESTIONAR_GALPONES"))
    private val usuarioDto = UsuarioDto(1, "Ana Pérez", "ana@avialert.cl", rol = rolDto)

    @Test
    fun `login correcto guarda token y usuario con sus permisos`() = runTest {
        coEvery { api.login(any()) } returns SesionDto("tok123", usuarioDto)

        val usuario = repo.iniciarSesion(" Ana@AviAlert.cl ", "Clave1234").getOrThrow()

        assertEquals("Supervisor", usuario.rol.etiqueta)
        assertTrue(usuario.rol.tiene(Permiso.ATENDER_ALERTAS))
        verify { session.guardarSesion("tok123", usuario) }
        coVerify { api.login(match { it.email == "ana@avialert.cl" }) }
    }

    @Test
    fun `login 401 devuelve NoAutorizado con el mensaje del servidor`() = runTest {
        coEvery { api.login(any()) } throws httpError(401, """{"error":"Correo o contraseña incorrectos"}""")

        val error = repo.iniciarSesion("ana@avialert.cl", "mala").exceptionOrNull()

        assertTrue(error is AppException.NoAutorizado)
        assertEquals("Correo o contraseña incorrectos", error?.message)
        verify(exactly = 0) { session.guardarSesion(any(), any()) }
    }

    @Test
    fun `sin red devuelve SinConexion`() = runTest {
        coEvery { api.registrar(any()) } throws IOException("timeout")
        assertTrue(repo.registrar("Ana", "ana@avialert.cl", "Clave1234").exceptionOrNull() is AppException.SinConexion)
    }

    @Test
    fun `registro guarda la sesion`() = runTest {
        coEvery { api.registrar(any()) } returns SesionDto("t", usuarioDto)
        assertEquals("ana@avialert.cl", repo.registrar("Ana", "ana@avialert.cl", "Clave1234").getOrThrow().email)
        verify { session.guardarSesion("t", any()) }
    }

    @Test
    fun `recuperacion devuelve el codigo demo y restablecer llama al backend`() = runTest {
        coEvery { api.recuperar(any()) } returns RecuperacionDto("ok", "123456")
        coEvery { api.restablecer(any()) } returns MensajeDto("ok")

        assertEquals("123456", repo.solicitarRecuperacion("ana@avialert.cl").getOrThrow())
        assertTrue(repo.restablecerPassword("ana@avialert.cl", " 123456 ", "Nueva1234").isSuccess)
        coVerify { api.restablecer(match { it.codigo == "123456" && it.nuevaPassword == "Nueva1234" }) }
    }

    @Test
    fun `actualizar perfil limpia el telefono y actualiza la sesion`() = runTest {
        val enviado = slot<com.avialert.data.remote.dto.PerfilRequestDto>()
        coEvery { api.actualizarPerfil(capture(enviado)) } returns usuarioDto.copy(nombre = "Ana P.")

        val usuario = repo.actualizarPerfil("Ana P.", "ana@avialert.cl", "+56 9 1234-5678").getOrThrow()

        assertEquals("+56912345678", enviado.captured.telefono)
        verify { session.actualizarUsuario(usuario) }
    }

    @Test
    fun `refrescar sesion y cambiar contraseña`() = runTest {
        coEvery { api.yo() } returns usuarioDto
        coEvery { api.cambiarPassword(any()) } returns MensajeDto("ok")
        coEvery { api.cambiarPassword(match { it.passwordActual == "mala" }) } throws
            httpError(400, """{"error":"La contraseña actual no es correcta"}""")

        assertEquals(1L, repo.refrescarSesion().getOrThrow().id)
        assertTrue(repo.cambiarPassword("Clave1234", "Nueva1234").isSuccess)
        assertEquals("La contraseña actual no es correcta", repo.cambiarPassword("mala", "Nueva1234").exceptionOrNull()?.message)
    }

    @Test
    fun `sesion local y foto de perfil`() {
        every { session.obtenerSesion() } returns Datos.supervisor
        every { session.fotoPerfil(1) } returns "file://foto.jpg"

        assertEquals(Datos.supervisor, repo.sesionActual())
        assertEquals("file://foto.jpg", repo.fotoPerfil())
        repo.guardarFotoPerfil("file://otra.jpg")
        verify { session.guardarFotoPerfil(1, "file://otra.jpg") }
        repo.cerrarSesion()
        verify { session.cerrarSesion() }

        every { session.obtenerSesion() } returns null
        assertNull(repo.fotoPerfil())
    }
}
