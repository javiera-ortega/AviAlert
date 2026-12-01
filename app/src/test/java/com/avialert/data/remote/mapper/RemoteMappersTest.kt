package com.avialert.data.remote.mapper

import com.avialert.data.remote.dto.AlertaDto
import com.avialert.data.remote.dto.ClimaActualDto
import com.avialert.data.remote.dto.GalponDto
import com.avialert.data.remote.dto.MedicionDto
import com.avialert.util.Datos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteMappersTest {

    @Test
    fun `GalponDto se convierte en entidad con el id del servidor`() {
        val dto = GalponDto(7, "G7", "Granja", 30.0, 70.0, "ADVERTENCIA", null, -33.0, -71.0, 123)
        val e = dto.toEntity()
        assertEquals(7L, e.id)
        assertEquals("ADVERTENCIA", e.estado)
        assertEquals(-33.0, e.latitud!!, 0.0)
        val conDireccion = dto.copy(direccion = "Melipilla").toEntity()
        assertEquals("Melipilla", conDireccion.direccion)
    }

    @Test
    fun `MedicionDto y AlertaDto se convierten en entidades`() {
        val m = MedicionDto(3, 7, 25.0, 60.0, 999).toEntity()
        assertEquals(7L, m.galponId)
        val a = AlertaDto(4, 7, "G7", "CRITICO", "msg", 999, true, "obs").toEntity()
        assertTrue(a.atendida)
        assertEquals("obs", a.observacion)
    }

    @Test
    fun `Galpon se convierte en request`() {
        val req = Datos.galpon(temp = 29.0).toRequest()
        assertEquals("Galpón 1", req.nombre)
        assertEquals(29.0, req.temperatura!!, 0.0)
    }

    @Test
    fun `respuesta de Open-Meteo se convierte en Clima`() {
        val c = ClimaActualDto("2026-11-26T12:00", 21.5, 40.0, 12.0, 3).toDomain()
        assertEquals(21.5, c.temperatura, 0.0)
        assertEquals("Nublado", c.descripcion)
    }
}
