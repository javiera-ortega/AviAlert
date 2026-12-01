package com.avialert.domain.notificacion

import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import java.util.Locale

/** Un galpon cambio de estado y hay que avisar con una notificacion de su color. */
data class CambioEstado(
    val galponId: Long,
    val galponNombre: String,
    val anterior: EstadoGalpon?,
    val nuevo: EstadoGalpon,
    val temperatura: Double
)

/**
 * Logica pura que decide QUE notificar (sin Android).
 * Compara el ultimo estado conocido de cada galpon con el actual:
 *  - solo avisa cuando el estado CAMBIA (no repite la misma notificacion cada 15 min);
 *  - un galpon nuevo que ya esta Normal no genera aviso.
 */
object DetectorCambiosEstado {

    fun detectar(anteriores: Map<Long, EstadoGalpon>, actuales: List<Galpon>): List<CambioEstado> =
        actuales.mapNotNull { g ->
            val previo = anteriores[g.id]
            when {
                previo == g.estado -> null
                previo == null && g.estado == EstadoGalpon.NORMAL -> null
                else -> CambioEstado(g.id, g.nombre, previo, g.estado, g.temperatura)
            }
        }

    /** Titulo y texto de la notificacion. El color lo pone NotificadorEstados. */
    fun mensaje(cambio: CambioEstado): Pair<String, String> {
        val temp = String.format(Locale("es", "CL"), "%.1f", cambio.temperatura)
        return when (cambio.nuevo) {
            EstadoGalpon.NORMAL -> "🟢 ${cambio.galponNombre} volvió a Normal" to
                "Temperatura $temp °C. Las condiciones del galpón son estables."
            EstadoGalpon.ADVERTENCIA -> "🟡 Advertencia en ${cambio.galponNombre}" to
                "Temperatura $temp °C (advertencia desde ${EstadoGalpon.UMBRAL_ADVERTENCIA.toInt()} °C). Refuerza la ventilación."
            EstadoGalpon.CRITICO -> "🔴 ¡Estado crítico en ${cambio.galponNombre}!" to
                "Temperatura $temp °C (crítico desde ${EstadoGalpon.UMBRAL_CRITICO.toInt()} °C). Actúa de inmediato."
        }
    }

    /** Guarda el mapa id -> estado como texto: "1:NORMAL;2:CRITICO". */
    fun codificar(galpones: List<Galpon>): String = galpones.joinToString(";") { "${it.id}:${it.estado.name}" }

    fun decodificar(texto: String?): Map<Long, EstadoGalpon> =
        texto.orEmpty().split(';').mapNotNull { par ->
            val partes = par.split(':')
            val id = partes.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
            val estado = partes.getOrNull(1)?.let { nombre -> EstadoGalpon.entries.find { it.name == nombre } }
                ?: return@mapNotNull null
            id to estado
        }.toMap()
}
