package com.avialert.domain.validation

import com.avialert.domain.model.Rol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Completa la cobertura de los validadores que no estaban en ValidadoresTest. */
class ValidadoresExtraTest {

    @Test
    fun `nombre de persona`() {
        assertNotNull(Validadores.nombrePersona(""))
        assertNotNull(Validadores.nombrePersona("Al"))
        assertNotNull(Validadores.nombrePersona("A".repeat(41)))
        assertNotNull(Validadores.nombrePersona("Ana 2"))
        assertNull(Validadores.nombrePersona("Ana Pérez"))
    }

    @Test
    fun `password de login solo exige no vacia`() {
        assertNotNull(Validadores.passwordLogin(""))
        assertNull(Validadores.passwordLogin("x"))
    }

    @Test
    fun `rol obligatorio`() {
        assertNotNull(Validadores.rol(null))
        assertNull(Validadores.rol(Rol.OPERARIO))
    }

    @Test
    fun `nombre de galpon y granja`() {
        assertNotNull(Validadores.nombreGalpon(" "))
        assertNotNull(Validadores.nombreGalpon("G1"))
        assertNotNull(Validadores.nombreGalpon("G".repeat(31)))
        assertNull(Validadores.nombreGalpon("Galpón 1"))
        assertNotNull(Validadores.granja(""))
        assertNotNull(Validadores.granja("Ab"))
        assertNull(Validadores.granja("Los Aromos"))
    }

    @Test
    fun `observacion de alerta`() {
        assertNotNull(Validadores.observacion(""))
        assertNotNull(Validadores.observacion("corto"))
        assertNotNull(Validadores.observacion("a".repeat(201)))
        assertNull(Validadores.observacion("Se encendieron los ventiladores"))
    }

    @Test
    fun `decimal acepta coma`() {
        assertEquals(25.5, Validadores.parsearDecimal("25,5")!!, 0.0)
        assertNull(Validadores.parsearDecimal("abc"))
    }
}
