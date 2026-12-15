package com.avialert.presentation.admin

import androidx.lifecycle.SavedStateHandle
import com.avialert.domain.error.AppException
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.UsuarioAdminRepository
import com.avialert.presentation.navigation.Rutas
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class UsuarioFormViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<UsuarioAdminRepository>()

    private fun vm(id: Long) = UsuarioFormViewModel(repo, SavedStateHandle(mapOf(Rutas.ARG_USUARIO_ID to id)))

    @Before
    fun setUp() {
        every { repo.observarRoles() } returns flowOf(Rol.BASE)
        coEvery { repo.refrescarRoles() } returns Result.success(Unit)
        coEvery { repo.obtenerUsuario(2) } returns Datos.operario
    }

    @Test
    fun `nuevo usuario vacio marca errores incluido el rol`() {
        val vm = vm(-1)
        assertTrue(vm.state.value.esNuevo)
        assertEquals(4, vm.state.value.roles.size)
        vm.guardar()
        with(vm.state.value) {
            assertNotNull(nombreError); assertNotNull(emailError); assertNotNull(passwordError)
            assertNotNull(confirmacionError); assertEquals("Selecciona un rol", rolError)
        }
        coVerify(exactly = 0) { repo.crearUsuario(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `crear usuario con rol supervisor`() {
        coEvery { repo.crearUsuario(any(), any(), any(), any(), any(), any()) } returns Result.success(Datos.supervisor)
        val vm = vm(-1)
        vm.onNombreChange("Ana Pérez")
        vm.onEmailChange("ana@avialert.cl")
        vm.onTelefonoChange("+56 9 1234 5678")
        vm.onPasswordChange("Clave1234")
        vm.onConfirmacionChange("Clave1234")
        vm.onRolChange(Rol.SUPERVISOR)
        vm.onActivoChange(true)
        vm.guardar()

        assertTrue(vm.state.value.guardado)
        coVerify { repo.crearUsuario("Ana Pérez", "ana@avialert.cl", "+56 9 1234 5678", "Clave1234", Rol.SUPERVISOR.id, true) }
    }

    @Test
    fun `editar carga los datos y la contraseña es opcional`() {
        coEvery { repo.actualizarUsuario(any(), any(), any(), any(), any(), any(), any()) } returns Result.success(Datos.operario)
        val vm = vm(2)
        assertFalse(vm.state.value.esNuevo)
        assertEquals("Luis Soto", vm.state.value.nombre)
        assertEquals(Rol.OPERARIO, vm.state.value.rol)

        vm.onRolChange(Rol.JEFATURA)
        vm.onActivoChange(false)
        vm.guardar()

        assertTrue(vm.state.value.guardado)
        coVerify { repo.actualizarUsuario(2, "Luis Soto", "luis@avialert.cl", "", "", Rol.JEFATURA.id, false) }
    }

    @Test
    fun `al editar, si escribe contraseña debe ser valida y confirmada`() {
        val vm = vm(2)
        vm.onPasswordChange("corta")
        assertNotNull(vm.state.value.passwordError)
        vm.onPasswordChange("Nueva1234")
        vm.onConfirmacionChange("Otra1234")
        vm.onPasswordChange("Nueva1234") // revalida la confirmacion escrita
        vm.guardar()
        assertEquals("Las contraseñas no coinciden", vm.state.value.confirmacionError)
        assertNull(vm.state.value.passwordError)
    }

    @Test
    fun `correo repetido muestra el error del backend`() {
        coEvery { repo.crearUsuario(any(), any(), any(), any(), any(), any()) } returns
            Result.failure(AppException.Conflicto("Ya existe una cuenta con ese correo"))
        val vm = vm(-1)
        vm.onNombreChange("Ana Pérez")
        vm.onEmailChange("ana@avialert.cl")
        vm.onPasswordChange("Clave1234")
        vm.onConfirmacionChange("Clave1234")
        vm.onRolChange(Rol.OPERARIO)
        vm.guardar()
        assertEquals("Ya existe una cuenta con ese correo", vm.state.value.errorGeneral)
        assertFalse(vm.state.value.guardado)
    }
}
