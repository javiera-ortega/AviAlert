package com.avialert.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadoGalponTest {

    @Test
    fun `temperatura bajo 28 es normal`() {
        assertEquals(EstadoGalpon.NORMAL, EstadoGalpon.desdeTemperatura(27.9))
    }

    @Test
    fun `temperatura desde 28 es advertencia`() {
        assertEquals(EstadoGalpon.ADVERTENCIA, EstadoGalpon.desdeTemperatura(28.0))
        assertEquals(EstadoGalpon.ADVERTENCIA, EstadoGalpon.desdeTemperatura(31.9))
    }

    @Test
    fun `temperatura desde 32 es critico`() {
        assertEquals(EstadoGalpon.CRITICO, EstadoGalpon.desdeTemperatura(32.0))
        assertEquals("Crítico", EstadoGalpon.CRITICO.etiqueta)
    }

    @Test
    fun `operario no gestiona galpones y los demas roles base si`() {
        assertFalse(Rol.OPERARIO.puedeGestionarGalpones)
        assertTrue(Rol.SUPERVISOR.puedeGestionarGalpones)
        assertTrue(Rol.JEFATURA.puedeGestionarGalpones)
        assertTrue(Rol.ADMINISTRADOR.puedeGestionarGalpones)
    }
}
