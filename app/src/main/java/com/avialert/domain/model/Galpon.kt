package com.avialert.domain.model

/** Modelo de dominio: no depende de Room ni de Android. */
data class Galpon(
    val id: Long = 0,
    val nombre: String,
    val granja: String,
    val temperatura: Double,
    val humedad: Double,
    val estado: EstadoGalpon,
    val fotoUri: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val ultimaActualizacion: Long = 0,
    /** Direccion legible obtenida con Geocoder a partir de latitud/longitud. */
    val direccion: String? = null
)

enum class EstadoGalpon(val etiqueta: String) {
    NORMAL("Normal"),
    ADVERTENCIA("Advertencia"),
    CRITICO("Crítico");

    companion object {
        const val UMBRAL_ADVERTENCIA = 28.0
        const val UMBRAL_CRITICO = 32.0

        /** Regla de negocio: el estado se deriva de la temperatura. */
        fun desdeTemperatura(temperatura: Double): EstadoGalpon = when {
            temperatura >= UMBRAL_CRITICO -> CRITICO
            temperatura >= UMBRAL_ADVERTENCIA -> ADVERTENCIA
            else -> NORMAL
        }
    }
}
