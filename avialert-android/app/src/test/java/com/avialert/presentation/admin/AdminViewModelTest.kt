package com.avialert.presentation.admin

import com.avialert.domain.error.AppException
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.UsuarioAdminRepository
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AdminViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<UsuarioAdminRepository>()
    private val auth = mockk<AuthRepository>()

    private val usuarios = listOf(Datos.admin, Datos.supervisor, Datos.operario, Datos.jefatura.copy(activo = false))
    private val rolPropio = Rol(9, "VETERINARIO", "Veterinario", permisos = emptySet(), sistema = false, cantidadUsuarios = 0)

    @Before
    fun setUp() {
        every { auth.sesionActual() } returns Datos.admin
        every { repo.observarUsuarios() } returns flowOf(usuarios)
        every { repo.observarRoles() } returns flowOf(Rol.BASE + rolPropio)
        coEvery { repo.refrescarUsuarios() } returns Result.success(Unit)
        coEvery { repo.refrescarRoles() } returns Result.success(Unit)
    }

    @Test
    fun `al iniciar carga usuarios y roles y sincroniza`() {
        val vm = AdminViewModel(repo, auth)
        with(vm.state.value) {
            assertEquals(4, usuarios.size)
            assertEquals(5, roles.size)
            assertEquals(3, totalActivos)
            assertEquals(Datos.admin.id, idAdminActual)
        }
        coVerify { repo.refrescarUsuarios() }
        coVerify { repo.refrescarRoles() }
    }

    @Test
    fun `sin conexion muestra mensaje`() {
        coEvery { repo.refrescarUsuarios() } returns Result.failure(AppException.SinConexion())
        val vm = AdminViewModel(repo, auth)
        assertNotNull(vm.state.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.state.value.mensaje)
    }

    @Test
    fun `busqueda por nombre o correo y filtro por rol`() {
        val vm = AdminViewModel(repo, auth)
        vm.onBusquedaChange("LUIS")
        assertEquals(listOf(Datos.operario), vm.state.value.usuariosFiltrados)
        vm.onBusquedaChange("avialert.cl")
        vm.onFiltroRol(Rol.SUPERVISOR.id)
        assertEquals(listOf(Datos.supervisor), vm.state.value.usuariosFiltrados)
        vm.onFiltroRol(null)
        vm.onBusquedaChange("")
        assertEquals(4, vm.state.value.usuariosFiltrados.size)
        vm.cambiarPestana(PestanaAdmin.ROLES)
        assertEquals(PestanaAdmin.ROLES, vm.state.value.pestana)
    }

    @Test
    fun `activar o desactivar a otro usuario llama al backend`() {
        coEvery { repo.actualizarUsuario(any(), any(), any(), any(), any(), any(), any()) } returns Result.success(Datos.operario)
        val vm = AdminViewModel(repo, auth)
        vm.alternarActivo(Datos.operario)
        coVerify { repo.actualizarUsuario(Datos.operario.id, any(), any(), any(), null, Rol.OPERARIO.id, false) }
        assertEquals("Luis Soto desactivado", vm.state.value.mensaje)
    }

    @Test
    fun `el admin no puede desactivarse ni eliminarse a si mismo`() {
        val vm = AdminViewModel(repo, auth)
        vm.alternarActivo(Datos.admin)
        assertEquals("No puedes desactivar tu propia cuenta", vm.state.value.mensaje)
        vm.pedirEliminarUsuario(Datos.admin)
        assertNull(vm.state.value.usuarioAEliminar)
        coVerify(exactly = 0) { repo.actualizarUsuario(any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `eliminar usuario con confirmacion`() {
        coEvery { repo.eliminarUsuario(Datos.operario.id) } returns Result.success(Unit)
        val vm = AdminViewModel(repo, auth)
        vm.pedirEliminarUsuario(Datos.operario)
        assertEquals(Datos.operario, vm.state.value.usuarioAEliminar)
        vm.confirmarEliminacion()
        assertNull(vm.state.value.usuarioAEliminar)
        assertEquals("Usuario Luis Soto eliminado", vm.state.value.mensaje)
    }

    @Test
    fun `roles del sistema o con usuarios no se eliminan`() {
        val vm = AdminViewModel(repo, auth)
        vm.pedirEliminarRol(Rol.OPERARIO)
        assertNull(vm.state.value.rolAEliminar)
        vm.pedirEliminarRol(rolPropio.copy(cantidadUsuarios = 2))
        assertNull(vm.state.value.rolAEliminar)

        vm.pedirEliminarRol(rolPropio)
        assertEquals(rolPropio, vm.state.value.rolAEliminar)
        vm.cancelarEliminacion()
        assertNull(vm.state.value.rolAEliminar)
    }

    @Test
    fun `eliminar rol propio y error del backend`() {
        coEvery { repo.eliminarRol(9) } returns Result.failure(AppException.Conflicto("El rol tiene usuarios"))
        val vm = AdminViewModel(repo, auth)
        vm.pedirEliminarRol(rolPropio)
        vm.confirmarEliminacion()
        assertEquals("El rol tiene usuarios", vm.state.value.mensaje)

        coEvery { repo.eliminarRol(9) } returns Result.success(Unit)
        vm.pedirEliminarRol(rolPropio)
        vm.confirmarEliminacion()
        assertEquals("Rol Veterinario eliminado", vm.state.value.mensaje)
    }
}
