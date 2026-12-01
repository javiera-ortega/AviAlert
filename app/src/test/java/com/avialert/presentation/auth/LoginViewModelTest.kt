package com.avialert.presentation.auth

import com.avialert.domain.repository.AuthRepository
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val auth = mockk<AuthRepository>()

    @Test
    fun `formulario vacio muestra errores y no llama al repositorio`() {
        val vm = LoginViewModel(auth)
        vm.iniciarSesion()
        assertNotNull(vm.state.value.emailError)
        assertNotNull(vm.state.value.passwordError)
        coVerify(exactly = 0) { auth.iniciarSesion(any(), any()) }
    }

    @Test
    fun `validacion en tiempo real al escribir`() {
        val vm = LoginViewModel(auth)
        vm.onEmailChange("malo")
        assertNotNull(vm.state.value.emailError)
        vm.onEmailChange("ana@avialert.cl")
        vm.onPasswordChange("x")
        assertNull(vm.state.value.emailError)
        assertNull(vm.state.value.passwordError)
    }

    @Test
    fun `login correcto marca loginExitoso`() {
        coEvery { auth.iniciarSesion(any(), any()) } returns Result.success(Datos.supervisor)
        val vm = LoginViewModel(auth)
        vm.onEmailChange("ana@avialert.cl")
        vm.onPasswordChange("Clave1234")
        vm.iniciarSesion()
        assertTrue(vm.state.value.loginExitoso)
    }

    @Test
    fun `login incorrecto muestra el mensaje del repositorio`() {
        coEvery { auth.iniciarSesion(any(), any()) } returns Result.failure(IllegalStateException("Correo o contraseña incorrectos"))
        val vm = LoginViewModel(auth)
        vm.onEmailChange("ana@avialert.cl")
        vm.onPasswordChange("mala")
        vm.iniciarSesion()
        assertEquals("Correo o contraseña incorrectos", vm.state.value.errorGeneral)
        assertEquals(false, vm.state.value.cargando)
    }
}
