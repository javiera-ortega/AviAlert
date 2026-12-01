package com.avialert.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DescripcionClimaTest {

    @Test
    fun `traduce los codigos WMO de Open-Meteo`() {
        assertEquals("Despejado", DescripcionClima.desdeCodigo(0))
        assertEquals("Parcialmente nublado", DescripcionClima.desdeCodigo(2))
        assertEquals("Nublado", DescripcionClima.desdeCodigo(3))
        assertEquals("Neblina", DescripcionClima.desdeCodigo(45))
        assertEquals("Llovizna", DescripcionClima.desdeCodigo(53))
        assertEquals("Lluvia", DescripcionClima.desdeCodigo(63))
        assertEquals("Lluvia", DescripcionClima.desdeCodigo(81))
        assertEquals("Nieve", DescripcionClima.desdeCodigo(73))
        assertEquals("Tormenta", DescripcionClima.desdeCodigo(95))
        assertEquals("Desconocido", DescripcionClima.desdeCodigo(999))
    }

    @Test
    fun `recomendacion segun temperatura exterior`() {
        assertTrue(DescripcionClima.recomendacion(35.0).startsWith("Calor extremo"))
        assertTrue(DescripcionClima.recomendacion(29.0).startsWith("Afuera hace calor"))
        assertTrue(DescripcionClima.recomendacion(2.0).startsWith("Afuera hace frío"))
        assertTrue(DescripcionClima.recomendacion(18.0).startsWith("Clima exterior favorable"))
    }

    @Test
    fun `el modelo Clima expone su descripcion`() {
        val clima = Clima(20.0, 50.0, 10.0, 0, "2026-11-26T12:00")
        assertEquals("Despejado", clima.descripcion)
    }
}
