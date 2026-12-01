package com.avialert.presentation.mas

import com.avialert.data.local.PreferenciasNotificaciones
import com.avialert.device.NotificadorEstados
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificacionesViewModelTest {

    private val preferencias = mockk<PreferenciasNotificaciones>(relaxed = true)
    private val notificador = mockk<NotificadorEstados>(relaxed = true)

    @Test
    fun `carga la configuracion y permite desactivar`() {
        every { preferencias.activadas } returns true
        every { notificador.tienePermiso() } returns true
        val vm = NotificacionesViewModel(preferencias, notificador)
        assertTrue(vm.state.value.activadas)

        vm.onActivadasChange(false)

        verify { preferencias.activadas = false }
        assertFalse(vm.state.value.activadas)
    }

    @Test
    fun `enviar prueba con permiso`() {
        every { notificador.tienePermiso() } returns true
        val vm = NotificacionesViewModel(preferencias, notificador)
        vm.enviarPrueba()
        verify { notificador.enviarPrueba() }
        assertEquals("Se enviaron 3 notificaciones de prueba", vm.state.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.state.value.mensaje)
    }

    @Test
    fun `sin permiso no envia y lo informa`() {
        every { notificador.tienePermiso() } returns false
        val vm = NotificacionesViewModel(preferencias, notificador)
        vm.enviarPrueba()
        verify(exactly = 0) { notificador.enviarPrueba() }
        assertFalse(vm.state.value.permisoConcedido)

        every { notificador.tienePermiso() } returns true
        vm.actualizarPermiso()
        assertTrue(vm.state.value.permisoConcedido)
    }
}
