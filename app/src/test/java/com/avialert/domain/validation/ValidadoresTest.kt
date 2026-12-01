package com.avialert.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadoresTest {

    @Test fun email_valido_no_tiene_error() = assertNull(Validadores.email("ana@avialert.cl"))

    @Test fun email_invalido_tiene_error() = assertNotNull(Validadores.email("ana@"))

    @Test fun password_registro_exige_mayuscula_y_numero() {
        assertNotNull(Validadores.passwordRegistro("abcdefgh"))
        assertNotNull(Validadores.passwordRegistro("Abcdefgh"))
        assertNull(Validadores.passwordRegistro("Abcdefg1"))
    }

    @Test fun confirmacion_debe_coincidir() {
        assertEquals("Las contraseñas no coinciden", Validadores.confirmacionPassword("Abcdefg1", "Abcdefg2"))
        assertNull(Validadores.confirmacionPassword("Abcdefg1", "Abcdefg1"))
    }

    @Test fun temperatura_acepta_coma_decimal_y_valida_rango() {
        assertNull(Validadores.temperatura("27,5"))
        assertNotNull(Validadores.temperatura("80"))
        assertNotNull(Validadores.temperatura("abc"))
    }

    @Test fun humedad_fuera_de_rango_tiene_error() {
        assertNotNull(Validadores.humedad("101"))
        assertNull(Validadores.humedad("65"))
    }
}
