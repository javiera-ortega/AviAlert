package com.avialert.presentation.mas

import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.util.Datos
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MasOpcionesViewModelTest {

    private val auth = mockk<AuthRepository>(relaxed = true)

    @Test
    fun `muestra el usuario conectado y cierra sesion`() {
        every { auth.sesionActual() } returns Datos.supervisor
        val vm = MasOpcionesViewModel(auth)
        assertEquals("Ana Pérez", vm.state.value.nombre)
        assertEquals(Rol.SUPERVISOR, vm.state.value.rol)

        vm.cerrarSesion()
        verify { auth.cerrarSesion() }
    }

    @Test
    fun `dialogo acerca de y sin sesion`() {
        every { auth.sesionActual() } returns null
        val vm = MasOpcionesViewModel(auth)
        assertEquals("", vm.state.value.nombre)
        vm.mostrarAcercaDe()
        assertTrue(vm.state.value.mostrandoAcercaDe)
        vm.cerrarAcercaDe()
        assertFalse(vm.state.value.mostrandoAcercaDe)
    }
}
