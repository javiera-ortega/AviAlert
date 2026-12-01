package com.avialert.device

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.reporte.GeneradorReporte
import com.avialert.domain.reporte.ReporteGalpones
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Archivo generado listo para compartir (WhatsApp, correo, Drive...). */
data class ArchivoExportado(val uri: Uri, val mime: String, val nombre: String)

/** Genera el reporte como PDF (PdfDocument nativo de Android) o CSV, en la cache de la app. */
@Singleton
class ExportadorReporte @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun exportarCsv(reporte: ReporteGalpones): Result<ArchivoExportado> = withContext(Dispatchers.IO) {
        runCatching {
            val archivo = archivoNuevo(GeneradorReporte.nombreArchivo(reporte, "csv"))
            archivo.writeText(GeneradorReporte.aCsv(reporte), Charsets.UTF_8)
            ArchivoExportado(uriDe(archivo), "text/csv", archivo.name)
        }
    }

    suspend fun exportarPdf(reporte: ReporteGalpones): Result<ArchivoExportado> = withContext(Dispatchers.IO) {
        runCatching {
            val archivo = archivoNuevo(GeneradorReporte.nombreArchivo(reporte, "pdf"))
            val pdf = PdfDocument()
            try {
                dibujarPdf(pdf, reporte)
                archivo.outputStream().use { pdf.writeTo(it) }
            } finally {
                pdf.close()
            }
            ArchivoExportado(uriDe(archivo), "application/pdf", archivo.name)
        }
    }

    private fun dibujarPdf(pdf: PdfDocument, reporte: ReporteGalpones) {
        val ancho = 595 // A4 en puntos
        val alto = 842
        val margen = 40f
        val titulo = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD }
        val subtitulo = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 13f; typeface = Typeface.DEFAULT_BOLD }
        val texto = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10.5f }
        val gris = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f; color = 0xFF666666.toInt() }
        val linea = Paint().apply { color = 0xFFDDDDDD.toInt(); strokeWidth = 1f }
        val relleno = Paint(Paint.ANTI_ALIAS_FLAG)

        var numeroPagina = 1
        var pagina = pdf.startPage(PdfDocument.PageInfo.Builder(ancho, alto, numeroPagina).create())
        var canvas = pagina.canvas
        var y = margen + 10f

        fun nuevaPaginaSiHaceFalta(espacio: Float) {
            if (y + espacio > alto - margen) {
                pdf.finishPage(pagina)
                numeroPagina++
                pagina = pdf.startPage(PdfDocument.PageInfo.Builder(ancho, alto, numeroPagina).create())
                canvas = pagina.canvas
                y = margen + 10f
            }
        }

        // Encabezado
        canvas.drawText("Reporte de galpones · AviAlert", margen, y, titulo); y += 18f
        canvas.drawText("Generado el ${GeneradorReporte.formatearFecha(reporte.generadoEn)}", margen, y, gris); y += 26f

        // Resumen por estado (tres cuadros de color del mismo tamano)
        val cuadro = (ancho - 2 * margen - 20f) / 3f
        listOf(
            Triple("Normal", reporte.normales, EstadoGalpon.NORMAL),
            Triple("Advertencia", reporte.advertencias, EstadoGalpon.ADVERTENCIA),
            Triple("Crítico", reporte.criticos, EstadoGalpon.CRITICO)
        ).forEachIndexed { i, (nombre, cantidad, estado) ->
            val x = margen + i * (cuadro + 10f)
            relleno.color = NotificadorEstados.colorDe(estado)
            canvas.drawRoundRect(x, y, x + cuadro, y + 46f, 8f, 8f, relleno)
            val blanco = Paint(subtitulo).apply { color = 0xFFFFFFFF.toInt() }
            canvas.drawText("$cantidad", x + 12f, y + 22f, Paint(titulo).apply { color = 0xFFFFFFFF.toInt() })
            canvas.drawText(nombre, x + 12f, y + 39f, blanco)
        }
        y += 64f

        canvas.drawText("Galpones: ${reporte.totalGalpones}   ·   Mediciones: ${reporte.totalMediciones}   ·   Alertas activas: ${reporte.alertasActivas}", margen, y, texto); y += 14f
        canvas.drawText("Temperatura promedio actual: ${GeneradorReporte.decimal(reporte.temperaturaPromedioActual)} °C", margen, y, texto); y += 24f

        // Detalle por galpon
        canvas.drawText("Detalle por galpón", margen, y, subtitulo); y += 10f
        reporte.galpones.forEach { r ->
            nuevaPaginaSiHaceFalta(78f)
            canvas.drawLine(margen, y, ancho - margen, y, linea); y += 16f
            val g = r.galpon
            relleno.color = NotificadorEstados.colorDe(g.estado)
            canvas.drawCircle(margen + 5f, y - 4f, 5f, relleno)
            canvas.drawText("${g.nombre} · ${g.granja}", margen + 16f, y, subtitulo)
            canvas.drawText(g.estado.etiqueta, ancho - margen - 70f, y, Paint(subtitulo).apply { color = NotificadorEstados.colorDe(g.estado) })
            y += 16f
            canvas.drawText(
                "Actual: ${GeneradorReporte.decimal(g.temperatura)} °C, ${GeneradorReporte.decimal(g.humedad)} % humedad   ·   Alertas activas: ${r.alertasActivas}",
                margen + 16f, y, texto
            ); y += 14f
            canvas.drawText(
                "${r.totalMediciones} mediciones   ·   Temp. prom. ${GeneradorReporte.decimal(r.temperaturaPromedio)} °C" +
                    " (mín. ${GeneradorReporte.decimal(r.temperaturaMinima)} / máx. ${GeneradorReporte.decimal(r.temperaturaMaxima)})" +
                    "   ·   Humedad prom. ${GeneradorReporte.decimal(r.humedadPromedio)} %",
                margen + 16f, y, texto
            ); y += 14f
            g.direccion?.let { canvas.drawText(it.take(90), margen + 16f, y, gris); y += 14f }
            y += 4f
        }

        pdf.finishPage(pagina)
    }

    private fun archivoNuevo(nombre: String): File {
        val carpeta = File(context.cacheDir, "reportes").apply { mkdirs() }
        return File(carpeta, nombre)
    }

    private fun uriDe(archivo: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
}
