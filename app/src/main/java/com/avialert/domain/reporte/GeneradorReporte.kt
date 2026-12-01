package com.avialert.domain.reporte

import com.avialert.domain.model.Alerta
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Medicion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Resumen estadistico de un galpon a partir de su historial de mediciones. */
data class ResumenGalpon(
    val galpon: Galpon,
    val totalMediciones: Int,
    val temperaturaPromedio: Double?,
    val temperaturaMinima: Double?,
    val temperaturaMaxima: Double?,
    val humedadPromedio: Double?,
    val alertasActivas: Int
)

/** Reporte completo de todos los galpones en un momento dado. */
data class ReporteGalpones(
    val generadoEn: Long,
    val galpones: List<ResumenGalpon>
) {
    val totalGalpones get() = galpones.size
    val normales get() = galpones.count { it.galpon.estado == EstadoGalpon.NORMAL }
    val advertencias get() = galpones.count { it.galpon.estado == EstadoGalpon.ADVERTENCIA }
    val criticos get() = galpones.count { it.galpon.estado == EstadoGalpon.CRITICO }
    val alertasActivas get() = galpones.sumOf { it.alertasActivas }
    val totalMediciones get() = galpones.sumOf { it.totalMediciones }
    val temperaturaPromedioActual: Double? get() =
        galpones.map { it.galpon.temperatura }.takeIf { it.isNotEmpty() }?.average()
}

/**
 * Logica pura del reporte (sin Android): calcula estadisticas y arma el CSV.
 * Por eso se puede probar con pruebas unitarias normales.
 */
object GeneradorReporte {

    private val LOCALE_CL = Locale("es", "CL")

    fun generar(
        galpones: List<Galpon>,
        medicionesPorGalpon: Map<Long, List<Medicion>>,
        alertasActivas: List<Alerta>,
        generadoEn: Long
    ): ReporteGalpones {
        val resumenes = galpones
            // Primero los criticos, luego advertencia y normal; dentro de cada grupo por nombre
            .sortedWith(compareByDescending<Galpon> { it.estado.ordinal }.thenBy { it.nombre })
            .map { g ->
                val mediciones = medicionesPorGalpon[g.id].orEmpty()
                ResumenGalpon(
                    galpon = g,
                    totalMediciones = mediciones.size,
                    temperaturaPromedio = mediciones.map { it.temperatura }.promedio(),
                    temperaturaMinima = mediciones.minOfOrNull { it.temperatura },
                    temperaturaMaxima = mediciones.maxOfOrNull { it.temperatura },
                    humedadPromedio = mediciones.map { it.humedad }.promedio(),
                    alertasActivas = alertasActivas.count { it.galponId == g.id && !it.atendida }
                )
            }
        return ReporteGalpones(generadoEn, resumenes)
    }

    /**
     * CSV para Excel en espanol: separador ";" y coma decimal.
     * Empieza con BOM (﻿) para que Excel muestre bien las tildes.
     */
    fun aCsv(reporte: ReporteGalpones): String = buildString {
        append('﻿')
        append("Reporte AviAlert;").append(formatearFecha(reporte.generadoEn)).append('\n')
        append("Galpones;").append(reporte.totalGalpones)
            .append(";Normales;").append(reporte.normales)
            .append(";Advertencia;").append(reporte.advertencias)
            .append(";Criticos;").append(reporte.criticos).append('\n')
        append('\n')
        append("Galpon;Granja;Estado;Temperatura actual (C);Humedad actual (%);")
        append("Mediciones;Temp. promedio (C);Temp. minima (C);Temp. maxima (C);Humedad promedio (%);")
        append("Alertas activas;Direccion\n")
        reporte.galpones.forEach { r ->
            val g = r.galpon
            append(csv(g.nombre)).append(';')
            append(csv(g.granja)).append(';')
            append(g.estado.etiqueta).append(';')
            append(decimal(g.temperatura)).append(';')
            append(decimal(g.humedad)).append(';')
            append(r.totalMediciones).append(';')
            append(decimal(r.temperaturaPromedio)).append(';')
            append(decimal(r.temperaturaMinima)).append(';')
            append(decimal(r.temperaturaMaxima)).append(';')
            append(decimal(r.humedadPromedio)).append(';')
            append(r.alertasActivas).append(';')
            append(csv(g.direccion.orEmpty())).append('\n')
        }
    }

    fun nombreArchivo(reporte: ReporteGalpones, extension: String): String =
        "reporte_galpones_" + SimpleDateFormat("yyyyMMdd_HHmm", LOCALE_CL).format(Date(reporte.generadoEn)) + "." + extension

    fun formatearFecha(epochMillis: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", LOCALE_CL).format(Date(epochMillis))

    fun decimal(valor: Double?): String = valor?.let { String.format(LOCALE_CL, "%.1f", it) } ?: "-"

    /** Escapa un texto para CSV: si trae ; o comillas, se encierra entre comillas. */
    private fun csv(texto: String): String =
        if (texto.contains(';') || texto.contains('"') || texto.contains('\n')) "\"" + texto.replace("\"", "\"\"") + "\"" else texto

    private fun List<Double>.promedio(): Double? = if (isEmpty()) null else average()
}
