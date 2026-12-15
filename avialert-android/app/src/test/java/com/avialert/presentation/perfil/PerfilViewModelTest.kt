package com.avialert.presentation.perfil

import com.avialert.domain.error.AppException
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class PerfilViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val auth = mockk<AuthRepository>(relaxUnitFun = true)

    @Before
    fun setUp() {
        every { auth.sesionActual() } returns Datos.supervisor
        every { auth.fotoPerfil() } returns null
        coEvery { auth.refrescarSesion() } returns Result.success(Datos.supervisor)
    }

    @Test
    fun `carga los datos de la sesion y sin cambios no se puede guardar`() {
        val vm = PerfilViewModel(auth)
        assertEquals("Ana Pérez", vm.state.value.nombre)
        assertFalse(vm.state.value.hayCambios)
        vm.guardarPerfil()
        coVerify(exactly = 0) { auth.actualizarPerfil(any(), any(), any()) }
    }

    @Test
    fun `si el admin cambio el rol se actualiza al refrescar`() {
        coEvery { auth.refrescarSesion() } returns Result.success(Datos.supervisor.copy(rol = Rol.JEFATURA))
        val vm = PerfilViewModel(auth)
        assertEquals(Rol.JEFATURA, vm.state.value.usuario?.rol)
    }

    @Test
    fun `telefono invalido bloquea el guardado`() {
        val vm = PerfilViewModel(auth)
        vm.onTelefonoChange("1234")
        vm.guardarPerfil()
        assertNotNull(vm.state.value.telefonoError)
        coVerify(exactly = 0) { auth.actualizarPerfil(any(), any(), any()) }
    }

    @Test
    fun `guardar perfil con cambios`() {
        val actualizado = Datos.supervisor.copy(nombre = "Ana María Pérez", telefono = "+56912345678")
        coEvery { auth.actualizarPerfil(any(), any(), any()) } returns Result.success(actualizado)
        val vm = PerfilViewModel(auth)
        vm.onNombreChange("Ana María Pérez")
        vm.onTelefonoChange("+56 9 1234 5678")
        assertTrue(vm.state.value.hayCambios)

        vm.guardarPerfil()

        assertEquals("Perfil actualizado", vm.state.value.mensaje)
        assertEquals("+56912345678", vm.state.value.telefono)
        assertFalse(vm.state.value.hayCambios)
        vm.mensajeMostrado()
        assertNull(vm.state.value.mensaje)
    }

    @Test
    fun `error al guardar muestra el mensaje del backend`() {
        coEvery { auth.actualizarPerfil(any(), any(), any()) } returns
            Result.failure(AppException.Conflicto("Ya existe una cuenta con ese correo"))
        val vm = PerfilViewModel(auth)
        vm.onEmailChange("otro@avialert.cl")
        vm.guardarPerfil()
        assertEquals("Ya existe una cuenta con ese correo", vm.state.value.mensaje)
    }

    @Test
    fun `cambiar contraseña valida que sea distinta y confirmada`() {
        coEvery { auth.cambiarPassword("Clave1234", "Nueva1234") } returns Result.success(Unit)
        val vm = PerfilViewModel(auth)
        vm.alternarCambioPassword()
        assertTrue(vm.state.value.mostrarCambioPassword)

        vm.onPasswordActualChange("Clave1234")
        vm.onPasswordNuevaChange("Clave1234")
        assertEquals("Debe ser distinta a la actual", vm.state.value.passwordNuevaError)

        vm.onPasswordNuevaChange("Nueva1234")
        vm.onPasswordConfirmacionChange("Nueva1234")
        vm.cambiarPassword()

        assertEquals("Contraseña actualizada", vm.state.value.mensaje)
        assertFalse(vm.state.value.mostrarCambioPassword)
    }

    @Test
    fun `cambiar contraseña con la actual incorrecta`() {
        coEvery { auth.cambiarPassword(any(), any()) } returns
            Result.failure(AppException.DatosInvalidos("La contraseña actual no es correcta"))
        val vm = PerfilViewModel(auth)
        vm.alternarCambioPassword()
        vm.cambiarPassword() // vacio: solo errores locales
        assertNotNull(vm.state.value.passwordActualError)

        vm.onPasswordActualChange("Mala1234")
        vm.onPasswordNuevaChange("Nueva1234")
        vm.onPasswordConfirmacionChange("Nueva1234")
        vm.cambiarPassword()
        assertEquals("La contraseña actual no es correcta", vm.state.value.mensaje)
        assertTrue(vm.state.value.mostrarCambioPassword)
    }

    @Test
    fun `foto de perfil se guarda localmente y se puede quitar`() {
        val vm = PerfilViewModel(auth)
        vm.onFotoSeleccionada("file:///data/fotos/perfil_1.jpg")
        assertEquals("file:///data/fotos/perfil_1.jpg", vm.state.value.fotoUri)
        verify { auth.guardarFotoPerfil("file:///data/fotos/perfil_1.jpg") }

        vm.quitarFoto()
        assertNull(vm.state.value.fotoUri)
        vm.onPermisoDenegado("cámara")
        assertNotNull(vm.state.value.mensaje)
        vm.onErrorFoto()
        assertEquals("No se pudo cargar la imagen", vm.state.value.mensaje)
        vm.cerrarSesion()
        verify { auth.cerrarSesion() }
    }
}
