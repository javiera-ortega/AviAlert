package com.avialert.domain.model

/** Traduce el codigo de clima WMO que entrega Open-Meteo a un texto en español. */
object DescripcionClima {
    fun desdeCodigo(codigo: Int): String = when (codigo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Neblina"
        in 51..57 -> "Llovizna"
        in 61..67, in 80..82 -> "Lluvia"
        in 71..77, 85, 86 -> "Nieve"
        in 95..99 -> "Tormenta"
        else -> "Desconocido"
    }

    /**
     * Regla de negocio: si afuera hace mas calor que el umbral de advertencia,
     * la ventilacion natural no basta y se recomienda reforzar el enfriamiento.
     */
    fun recomendacion(climaExterior: Double): String = when {
        climaExterior >= EstadoGalpon.UMBRAL_CRITICO -> "Calor extremo afuera: activa nebulizadores y ventilación máxima."
        climaExterior >= EstadoGalpon.UMBRAL_ADVERTENCIA -> "Afuera hace calor: refuerza la ventilación del galpón."
        climaExterior <= 5.0 -> "Afuera hace frío: revisa la calefacción y cierra cortinas."
        else -> "Clima exterior favorable para ventilación natural."
    }
}
