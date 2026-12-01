package com.avialert.device

import com.avialert.data.local.PreferenciasNotificaciones
import com.avialert.domain.model.EstadoGalpon
import com.avialert.util.Datos
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class VerificadorEstadosTest {

    private val preferencias = mockk<PreferenciasNotificaciones>(relaxed = true)
    private val notificador = mockk<NotificadorEstados>(relaxed = true)
    private val verificador = VerificadorEstados(preferencias, notificador)

    @Test
    fun `notifica los cambios y guarda el estado nuevo`() {
        every { preferencias.estadosConocidos() } returns mapOf(1L to EstadoGalpon.NORMAL)
        every { preferencias.activadas } returns true
        val galpones = listOf(Datos.galpon(1, 33.0))

        val cambios = verificador.procesar(galpones)

        assertEquals(1, cambios.size)
        verify { notificador.notificar(match { it.nuevo == EstadoGalpon.CRITICO }) }
        verify { preferencias.guardarEstados(galpones) }
    }

    @Test
    fun `desactivadas no notifica pero igual guarda`() {
        every { preferencias.estadosConocidos() } returns mapOf(1L to EstadoGalpon.NORMAL)
        every { preferencias.activadas } returns false
        verificador.procesar(listOf(Datos.galpon(1, 33.0)))
        verify(exactly = 0) { notificador.notificar(any()) }
        verify { preferencias.guardarEstados(any()) }
    }

    @Test
    fun `colores y canales por estado`() {
        assertEquals(NotificadorEstados.COLOR_NORMAL, NotificadorEstados.colorDe(EstadoGalpon.NORMAL))
        assertEquals(NotificadorEstados.COLOR_ADVERTENCIA, NotificadorEstados.colorDe(EstadoGalpon.ADVERTENCIA))
        assertEquals(NotificadorEstados.COLOR_CRITICO, NotificadorEstados.colorDe(EstadoGalpon.CRITICO))
        assertEquals(NotificadorEstados.CANAL_CRITICO, NotificadorEstados.canalDe(EstadoGalpon.CRITICO))
        assertEquals(NotificadorEstados.CANAL_ADVERTENCIA, NotificadorEstados.canalDe(EstadoGalpon.ADVERTENCIA))
        assertEquals(NotificadorEstados.CANAL_NORMAL, NotificadorEstados.canalDe(EstadoGalpon.NORMAL))
    }
}
