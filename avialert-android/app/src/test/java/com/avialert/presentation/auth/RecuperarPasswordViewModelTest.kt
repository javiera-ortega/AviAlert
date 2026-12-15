package com.avialert.presentation.auth

import com.avialert.domain.error.AppException
import com.avialert.domain.repository.AuthRepository
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RecuperarPasswordViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val auth = mockk<AuthRepository>()

    @Test
    fun `correo invalido no avanza ni llama al backend`() {
        val vm = RecuperarPasswordViewModel(auth)
        vm.onEmailChange("malo")
        vm.enviarCodigo()
        assertNotNull(vm.state.value.emailError)
        assertEquals(PasoRecuperacion.CORREO, vm.state.value.paso)
        coVerify(exactly = 0) { auth.solicitarRecuperacion(any()) }
    }

    @Test
    fun `flujo completo correo - codigo - listo`() {
        coEvery { auth.solicitarRecuperacion("ana@avialert.cl") } returns Result.success("123456")
        coEvery { auth.restablecerPassword("ana@avialert.cl", "123456", "Nueva1234") } returns Result.success(Unit)
        val vm = RecuperarPasswordViewModel(auth)

        vm.onEmailChange("ana@avialert.cl")
        vm.enviarCodigo()
        assertEquals(PasoRecuperacion.CODIGO, vm.state.value.paso)
        assertEquals("123456", vm.state.value.codigoDemo)

        vm.onCodigoChange("12a34-56789") // solo digitos y maximo 6
        assertEquals("123456", vm.state.value.codigo)
        vm.onPasswordChange("Nueva1234")
        vm.onConfirmacionChange("Nueva1234")
        vm.restablecer()

        assertEquals(PasoRecuperacion.LISTO, vm.state.value.paso)
    }

    @Test
    fun `codigo incompleto y contraseñas distintas muestran errores`() {
        coEvery { auth.solicitarRecuperacion(any()) } returns Result.success(null)
        val vm = RecuperarPasswordViewModel(auth)
        vm.onEmailChange("ana@avialert.cl")
        vm.enviarCodigo()
        vm.onCodigoChange("123")
        vm.onPasswordChange("Nueva1234")
        vm.onConfirmacionChange("Otra1234")
        vm.restablecer()

        with(vm.state.value) {
            assertNotNull(codigoError)
            assertEquals("Las contraseñas no coinciden", confirmacionError)
            assertNull(codigoDemo)
        }
        coVerify(exactly = 0) { auth.restablecerPassword(any(), any(), any()) }
    }

    @Test
    fun `codigo incorrecto muestra el error del backend y se puede volver al correo`() {
        coEvery { auth.solicitarRecuperacion(any()) } returns Result.success("111111")
        coEvery { auth.restablecerPassword(any(), any(), any()) } returns
            Result.failure(AppException.DatosInvalidos("Código incorrecto"))
        val vm = RecuperarPasswordViewModel(auth)
        vm.onEmailChange("ana@avialert.cl")
        vm.enviarCodigo()
        vm.onCodigoChange("999999")
        vm.onPasswordChange("Nueva1234")
        vm.onConfirmacionChange("Nueva1234")
        vm.restablecer()
        assertEquals("Código incorrecto", vm.state.value.errorGeneral)

        vm.volverACorreo()
        assertEquals(PasoRecuperacion.CORREO, vm.state.value.paso)
        assertEquals("", vm.state.value.codigo)
    }

    @Test
    fun `sin conexion al pedir el codigo`() {
        coEvery { auth.solicitarRecuperacion(any()) } returns Result.failure(AppException.SinConexion())
        val vm = RecuperarPasswordViewModel(auth)
        vm.onEmailChange("ana@avialert.cl")
        vm.enviarCodigo()
        assertEquals(PasoRecuperacion.CORREO, vm.state.value.paso)
        assertNotNull(vm.state.value.errorGeneral)
    }
}
