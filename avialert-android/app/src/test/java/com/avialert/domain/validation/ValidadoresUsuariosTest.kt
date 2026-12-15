package com.avialert.domain.validation

import com.avialert.domain.model.Permiso
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadoresUsuariosTest {

    @Test
    fun `telefono es opcional pero si se escribe debe ser celular chileno`() {
        assertNull(Validadores.telefono(""))
        assertNull(Validadores.telefono("+56 9 1234 5678"))
        assertNull(Validadores.telefono("912345678"))
        assertNull(Validadores.telefono("56-9-1234-5678"))
        assertNotNull(Validadores.telefono("12345"))
        assertNotNull(Validadores.telefono("+56 2 2345 6789"))
    }

    @Test
    fun `codigo de recuperacion de 6 digitos`() {
        assertNotNull(Validadores.codigoRecuperacion(""))
        assertNotNull(Validadores.codigoRecuperacion("12345"))
        assertNotNull(Validadores.codigoRecuperacion("12a456"))
        assertNull(Validadores.codigoRecuperacion("123456"))
    }

    @Test
    fun `contraseña nueva distinta y contraseña opcional`() {
        assertEquals("Debe ser distinta a la actual", Validadores.passwordNueva("Clave1234", "Clave1234"))
        assertNotNull(Validadores.passwordNueva("Clave1234", "corta"))
        assertNull(Validadores.passwordNueva("Clave1234", "Nueva1234"))
        assertNull(Validadores.passwordOpcional(""))
        assertNotNull(Validadores.passwordOpcional("abc"))
    }

    @Test
    fun `rol - nombre, descripcion y permisos`() {
        assertNotNull(Validadores.nombreRol(""))
        assertNotNull(Validadores.nombreRol("ab"))
        assertNotNull(Validadores.nombreRol("x".repeat(31)))
        assertNotNull(Validadores.nombreRol("1234"))
        assertNull(Validadores.nombreRol("Veterinario"))
        assertNull(Validadores.descripcionRol(""))
        assertNotNull(Validadores.descripcionRol("x".repeat(121)))
        assertNotNull(Validadores.permisos(emptySet()))
        assertNull(Validadores.permisos(setOf(Permiso.ATENDER_ALERTAS)))
    }
}
