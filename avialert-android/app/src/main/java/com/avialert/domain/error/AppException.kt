package com.avialert.domain.error

/**
 * Jerarquia de errores de la app (HERENCIA + POLIMORFISMO).
 * La clase base es sellada (sealed): solo existen estas subclases, asi un `when` las cubre todas.
 * Cada subclase sobrescribe `titulo` y `reintentable`; la UI solo usa la clase base y cada error
 * "sabe" como presentarse.
 */
sealed class AppException(mensaje: String, causa: Throwable? = null) : Exception(mensaje, causa) {

    /** Titulo corto para dialogos o snackbars. */
    abstract val titulo: String

    /** true si tiene sentido ofrecer "Reintentar" (ej: falla de red). */
    open val reintentable: Boolean = false

    /** Sin internet, servidor apagado o timeout (IOException). */
    class SinConexion(causa: Throwable? = null) :
        AppException("No se pudo conectar con el servidor. Revisa tu conexión.", causa) {
        override val titulo = "Sin conexión"
        override val reintentable = true
    }

    /** 401: credenciales incorrectas o sesion vencida. */
    class NoAutorizado(mensaje: String) : AppException(mensaje) {
        override val titulo = "Sesión no válida"
    }

    /** 403: el rol no tiene el permiso o la cuenta esta desactivada. */
    class AccesoDenegado(mensaje: String) : AppException(mensaje) {
        override val titulo = "Acceso denegado"
    }

    /** 404 */
    class NoEncontrado(mensaje: String) : AppException(mensaje) {
        override val titulo = "No encontrado"
    }

    /** 409: dato duplicado (ej: correo ya registrado) o en uso. */
    class Conflicto(mensaje: String) : AppException(mensaje) {
        override val titulo = "Conflicto"
    }

    /** 400: el backend rechazo los datos. `campos` trae el error de cada campo si viene. */
    class DatosInvalidos(mensaje: String, val campos: Map<String, String> = emptyMap()) : AppException(mensaje) {
        override val titulo = "Datos inválidos"
    }

    /** 5xx u otro codigo inesperado. */
    class ErrorServidor(val codigo: Int, mensaje: String) : AppException(mensaje) {
        override val titulo = "Error del servidor"
        override val reintentable = true
    }
}
