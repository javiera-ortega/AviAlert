package com.avialert.presentation.admin

import androidx.lifecycle.SavedStateHandle
import com.avialert.domain.error.AppException
import com.avialert.domain.model.Permiso
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.UsuarioAdminRepository
import com.avialert.presentation.navigation.Rutas
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RolFormViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<UsuarioAdminRepository>()

    private fun vm(id: Long) = RolFormViewModel(repo, SavedStateHandle(mapOf(Rutas.ARG_ROL_ID to id)))

    @Test
    fun `rol nuevo sin nombre ni permisos no se guarda`() {
        val vm = vm(-1)
        vm.guardar()
        assertNotNull(vm.state.value.nombreError)
        assertEquals("Selecciona al menos un permiso", vm.state.value.permisosError)
        coVerify(exactly = 0) { repo.guardarRol(any()) }
    }

    @Test
    fun `crear rol con permisos y vista previa del codigo`() {
        coEvery { repo.guardarRol(any()) } answers { Result.success(firstArg<Rol>().copy(id = 9)) }
        val vm = vm(-1)
        vm.onNombreChange("Técnico veterinario")
        vm.onDescripcionChange("Revisa la salud de las aves")
        assertEquals("TECNICO_VETERINARIO", vm.state.value.codigoVistaPrevia)

        vm.alternarPermiso(Permiso.ATENDER_ALERTAS)
        vm.alternarPermiso(Permiso.REGISTRAR_MEDICIONES)
        vm.alternarPermiso(Permiso.REGISTRAR_MEDICIONES) // desmarca
        vm.guardar()

        assertTrue(vm.state.value.guardado)
        coVerify { repo.guardarRol(match { it.id == 0L && it.permisos == setOf(Permiso.ATENDER_ALERTAS) }) }
    }

    @Test
    fun `editar administrador no permite quitar el permiso de administrar`() {
        coEvery { repo.obtenerRol(4) } returns Rol.ADMINISTRADOR
        val vm = vm(4)
        assertEquals("ADMINISTRADOR", vm.state.value.codigoVistaPrevia)
        assertTrue(vm.state.value.permisoBloqueado(Permiso.GESTIONAR_USUARIOS))

        vm.alternarPermiso(Permiso.GESTIONAR_USUARIOS)
        assertTrue(Permiso.GESTIONAR_USUARIOS in vm.state.value.permisos)
    }

    @Test
    fun `nombre sin letras o descripcion larga son invalidos y error del backend`() {
        coEvery { repo.guardarRol(any()) } returns Result.failure(AppException.Conflicto("Ya existe un rol con ese nombre"))
        val vm = vm(-1)
        vm.onNombreChange("123")
        assertEquals("Debe contener letras", vm.state.value.nombreError)
        vm.onDescripcionChange("x".repeat(121))
        assertNotNull(vm.state.value.descripcionError)

        vm.onNombreChange("Supervisor")
        vm.onDescripcionChange("Duplicado")
        vm.alternarPermiso(Permiso.ATENDER_ALERTAS)
        vm.guardar()
        assertEquals("Ya existe un rol con ese nombre", vm.state.value.errorGeneral)
    }
}
