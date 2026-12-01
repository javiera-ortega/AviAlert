package com.avialert.domain.notificacion

import com.avialert.domain.model.EstadoGalpon
import com.avialert.util.Datos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectorCambiosEstadoTest {

    @Test
    fun `solo notifica cuando el estado cambia`() {
        val anteriores = mapOf(1L to EstadoGalpon.NORMAL, 2L to EstadoGalpon.CRITICO, 3L to EstadoGalpon.CRITICO)
        val actuales = listOf(Datos.galpon(1, 33.0), Datos.galpon(2, 33.0), Datos.galpon(3, 25.0))

        val cambios = DetectorCambiosEstado.detectar(anteriores, actuales)

        assertEquals(listOf(1L, 3L), cambios.map { it.galponId })
        assertEquals(EstadoGalpon.CRITICO, cambios[0].nuevo)
        assertEquals(EstadoGalpon.NORMAL, cambios[1].nuevo) // volvio a normal -> aviso verde
    }

    @Test
    fun `galpon nuevo solo avisa si no esta normal`() {
        val cambios = DetectorCambiosEstado.detectar(emptyMap(), listOf(Datos.galpon(1, 22.0), Datos.galpon(2, 29.0)))
        assertEquals(1, cambios.size)
        assertEquals(EstadoGalpon.ADVERTENCIA, cambios.single().nuevo)
        assertEquals(null, cambios.single().anterior)
    }

    @Test
    fun `mensajes por color de estado`() {
        val base = CambioEstado(1, "Galpón 1", null, EstadoGalpon.NORMAL, 24.0)
        assertTrue(DetectorCambiosEstado.mensaje(base).first.startsWith("🟢"))
        assertTrue(DetectorCambiosEstado.mensaje(base.copy(nuevo = EstadoGalpon.ADVERTENCIA, temperatura = 29.5)).first.startsWith("🟡"))
        val critico = DetectorCambiosEstado.mensaje(base.copy(nuevo = EstadoGalpon.CRITICO, temperatura = 33.4))
        assertTrue(critico.first.startsWith("🔴"))
        assertTrue(critico.second.contains("33,4 °C"))
    }

    @Test
    fun `codificar y decodificar estados`() {
        val texto = DetectorCambiosEstado.codificar(listOf(Datos.galpon(1, 25.0), Datos.galpon(7, 33.0)))
        assertEquals("1:NORMAL;7:CRITICO", texto)
        assertEquals(mapOf(1L to EstadoGalpon.NORMAL, 7L to EstadoGalpon.CRITICO), DetectorCambiosEstado.decodificar(texto))
    }

    @Test
    fun `decodificar ignora datos vacios o corruptos`() {
        assertTrue(DetectorCambiosEstado.decodificar(null).isEmpty())
        assertEquals(mapOf(2L to EstadoGalpon.NORMAL), DetectorCambiosEstado.decodificar("x:NORMAL;2:NORMAL;3:OTRO;4"))
    }
}
