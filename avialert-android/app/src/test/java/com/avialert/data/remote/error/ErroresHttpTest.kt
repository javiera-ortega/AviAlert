package com.avialert.data.remote.error

import com.avialert.domain.error.AppException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ErroresHttpTest {

    @Test
    fun `cada codigo HTTP se traduce a su subclase con el mensaje del servidor`() {
        val cuerpo = """{"error":"Mensaje del servidor"}"""
        assertTrue(ErroresHttp.traducir(401, cuerpo) is AppException.NoAutorizado)
        assertTrue(ErroresHttp.traducir(403, cuerpo) is AppException.AccesoDenegado)
        assertTrue(ErroresHttp.traducir(404, cuerpo) is AppException.NoEncontrado)
        assertTrue(ErroresHttp.traducir(409, cuerpo) is AppException.Conflicto)
        val e500 = ErroresHttp.traducir(500, cuerpo)
        assertTrue(e500 is AppException.ErrorServidor)
        assertEquals(500, (e500 as AppException.ErrorServidor).codigo)
        assertEquals("Mensaje del servidor", ErroresHttp.traducir(409, cuerpo).message)
    }

    @Test
    fun `error 400 usa el mensaje del primer campo invalido`() {
        val cuerpo = """{"error":"Datos inválidos","campos":{"email":"Correo inválido","nombre":"Muy corto"}}"""
        val e = ErroresHttp.traducir(400, cuerpo) as AppException.DatosInvalidos
        assertEquals("Correo inválido", e.message)
        assertEquals(2, e.campos.size)
    }

    @Test
    fun `cuerpo vacio o que no es JSON usa mensajes por defecto`() {
        assertEquals("No tienes permiso para esta acción", ErroresHttp.traducir(403, "<html>").message)
        assertEquals("Datos inválidos", ErroresHttp.traducir(400, null).message)
        assertEquals(null to emptyMap<String, String>(), ErroresHttp.leerCuerpo("[1,2]"))
        assertNull(ErroresHttp.leerCuerpo("""{"error":{"x":1}}""").first)
    }

    @Test
    fun `polimorfismo - cada error define su titulo y si se puede reintentar`() {
        val errores: List<AppException> = listOf(
            AppException.SinConexion(),
            AppException.NoAutorizado("x"),
            AppException.AccesoDenegado("x"),
            AppException.NoEncontrado("x"),
            AppException.Conflicto("x"),
            AppException.DatosInvalidos("x"),
            AppException.ErrorServidor(500, "x")
        )
        // Todos los titulos son distintos aunque se usen a traves de la clase base
        assertEquals(errores.size, errores.map { it.titulo }.distinct().size)
        assertTrue(AppException.SinConexion().reintentable)
        assertTrue(AppException.ErrorServidor(503, "x").reintentable)
        assertFalse(AppException.Conflicto("x").reintentable)
    }
}
