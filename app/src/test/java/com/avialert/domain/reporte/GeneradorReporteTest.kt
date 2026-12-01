package com.avialert.domain.reporte

import com.avialert.domain.model.Medicion
import com.avialert.util.Datos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneradorReporteTest {

    private val galpones = listOf(
        Datos.galpon(1, 25.0),
        Datos.galpon(2, 29.0),
        Datos.galpon(3, 33.0).copy(nombre = "Galpón; con punto y coma", direccion = "Melipilla")
    )
    private val mediciones = mapOf(
        1L to listOf(Medicion(1, 1, 24.0, 60.0, 10), Medicion(2, 1, 26.0, 70.0, 20)),
        3L to listOf(Medicion(3, 3, 33.0, 80.0, 30))
    )
    private val alertas = listOf(Datos.alerta(1).copy(galponId = 3), Datos.alerta(2).copy(galponId = 3))

    @Test
    fun `calcula estadisticas por galpon y ordena criticos primero`() {
        val r = GeneradorReporte.generar(galpones, mediciones, alertas, 0)

        assertEquals(listOf(3L, 2L, 1L), r.galpones.map { it.galpon.id })
        val g1 = r.galpones.first { it.galpon.id == 1L }
        assertEquals(2, g1.totalMediciones)
        assertEquals(25.0, g1.temperaturaPromedio!!, 0.001)
        assertEquals(24.0, g1.temperaturaMinima!!, 0.0)
        assertEquals(26.0, g1.temperaturaMaxima!!, 0.0)
        assertEquals(65.0, g1.humedadPromedio!!, 0.001)
        assertEquals(2, r.galpones.first { it.galpon.id == 3L }.alertasActivas)
    }

    @Test
    fun `galpon sin mediciones queda sin promedios`() {
        val r = GeneradorReporte.generar(galpones, mediciones, alertas, 0)
        val g2 = r.galpones.first { it.galpon.id == 2L }
        assertEquals(0, g2.totalMediciones)
        assertNull(g2.temperaturaPromedio)
        assertNull(g2.temperaturaMaxima)
    }

    @Test
    fun `totales del reporte`() {
        val r = GeneradorReporte.generar(galpones, mediciones, alertas, 0)
        assertEquals(3, r.totalGalpones)
        assertEquals(1, r.normales); assertEquals(1, r.advertencias); assertEquals(1, r.criticos)
        assertEquals(2, r.alertasActivas)
        assertEquals(3, r.totalMediciones)
        assertEquals(29.0, r.temperaturaPromedioActual!!, 0.001)
    }

    @Test
    fun `reporte vacio no falla`() {
        val r = GeneradorReporte.generar(emptyList(), emptyMap(), emptyList(), 0)
        assertEquals(0, r.totalGalpones)
        assertNull(r.temperaturaPromedioActual)
    }

    @Test
    fun `csv para excel con punto y coma, coma decimal y texto escapado`() {
        val csv = GeneradorReporte.aCsv(GeneradorReporte.generar(galpones, mediciones, alertas, 0))
        assertTrue(csv.startsWith("﻿"))
        assertTrue(csv.contains("Galpon;Granja;Estado;"))
        assertTrue(csv.contains("\"Galpón; con punto y coma\";Granja Test;Crítico;33,0;"))
        assertTrue(csv.contains(";Melipilla\n"))
        assertEquals(7, csv.trimEnd('\n').split('\n').size) // titulo, resumen, linea vacia, encabezado y 3 galpones
    }

    @Test
    fun `formatos auxiliares`() {
        assertEquals("-", GeneradorReporte.decimal(null))
        assertEquals("25,5", GeneradorReporte.decimal(25.46))
        val r = GeneradorReporte.generar(galpones, mediciones, alertas, 0)
        assertTrue(GeneradorReporte.nombreArchivo(r, "pdf").matches(Regex("reporte_galpones_\\d{8}_\\d{4}\\.pdf")))
    }
}
