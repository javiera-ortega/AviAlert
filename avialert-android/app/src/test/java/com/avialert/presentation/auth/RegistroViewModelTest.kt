package com.avialert.presentation.auth

import com.avialert.domain.model.Rol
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

class RegistroViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val auth = mockk<AuthRepository>()

    private fun vmCompleto() = RegistroViewModel(auth).apply {
        onNombreChange("Ana Pérez")
        onEmailChange("ana@avialert.cl")
        onPasswordChange("Clave1234")
        onConfirmacionChange("Clave1234")
        onRolChange(Rol.SUPERVISOR)
    }

    @Test
    fun `formulario vacio marca todos los errores`() {
        val vm = RegistroViewModel(auth)
        vm.registrar()
        with(vm.state.value) {
            assertNotNull(nombreError); assertNotNull(emailError); assertNotNull(passwordError)
            assertNotNull(confirmacionError); assertNotNull(rolError)
        }
        coVerify(exactly = 0) { auth.registrar(any(), any(), any(), any()) }
    }

    @Test
    fun `cambiar la contraseña revalida la confirmacion`() {
        val vm = vmCompleto()
        assertNull(vm.state.value.confirmacionError)
        vm.onPasswordChange("OtraClave99")
        assertEquals("Las contraseñas no coinciden", vm.state.value.confirmacionError)
    }

    @Test
    fun `registro correcto`() {
        coEvery { auth.registrar(any(), any(), any(), Rol.SUPERVISOR) } returns Result.success(Datos.supervisor)
        val vm = vmCompleto()
        vm.registrar()
        assertTrue(vm.state.value.registroExitoso)
    }

    @Test
    fun `registro con correo repetido muestra error`() {
        coEvery { auth.registrar(any(), any(), any(), any()) } returns Result.failure(IllegalStateException("Ya existe una cuenta con ese correo"))
        val vm = vmCompleto()
        vm.registrar()
        assertEquals("Ya existe una cuenta con ese correo", vm.state.value.errorGeneral)
    }
}
