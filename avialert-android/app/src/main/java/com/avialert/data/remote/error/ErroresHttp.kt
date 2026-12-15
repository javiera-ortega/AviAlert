package com.avialert.data.remote.error

import com.avialert.domain.error.AppException
import com.google.gson.JsonParser

/**
 * Traduce un codigo HTTP + el cuerpo JSON de error del backend ({"error": "...", "campos": {...}})
 * a la subclase de AppException que corresponde.
 */
object ErroresHttp {

    fun traducir(codigo: Int, cuerpo: String?): AppException {
        val (mensajeServidor, campos) = leerCuerpo(cuerpo)
        return when (codigo) {
            400 -> AppException.DatosInvalidos(campos.values.firstOrNull() ?: mensajeServidor ?: "Datos inválidos", campos)
            401 -> AppException.NoAutorizado(mensajeServidor ?: "Sesión expirada. Vuelve a iniciar sesión.")
            403 -> AppException.AccesoDenegado(mensajeServidor ?: "No tienes permiso para esta acción")
            404 -> AppException.NoEncontrado(mensajeServidor ?: "El recurso no existe")
            409 -> AppException.Conflicto(mensajeServidor ?: "El dato ya existe o está en uso")
            else -> AppException.ErrorServidor(codigo, mensajeServidor ?: "Error del servidor ($codigo)")
        }
    }

    /** Devuelve (mensaje, campos). Si el cuerpo no es JSON valido devuelve (null, vacio). */
    internal fun leerCuerpo(cuerpo: String?): Pair<String?, Map<String, String>> {
        if (cuerpo.isNullOrBlank()) return null to emptyMap()
        return try {
            val json = JsonParser.parseString(cuerpo).asJsonObject
            val mensaje = json.get("error")?.takeIf { it.isJsonPrimitive }?.asString
            val campos = json.getAsJsonObject("campos")?.entrySet()
                ?.associate { (campo, valor) -> campo to valor.asString }
                .orEmpty()
            mensaje to campos
        } catch (e: Exception) {
            // IllegalStateException (no es objeto), JsonSyntaxException (no es JSON), etc.
            null to emptyMap()
        }
    }
}
