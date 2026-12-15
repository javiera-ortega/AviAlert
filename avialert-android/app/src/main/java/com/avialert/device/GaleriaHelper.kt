package com.avialert.device

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

/**
 * Recurso nativo 3: galeria (Photo Picker de Android). El selector no necesita permisos de
 * almacenamiento, pero el acceso a la imagen elegida es temporal: por eso se copia a la carpeta
 * privada de la app y se guarda esa copia.
 */
object GaleriaHelper {

    fun copiarAFotosPrivadas(context: Context, origen: Uri, prefijo: String): Uri? {
        return try {
            val carpeta = File(context.filesDir, "fotos").apply { mkdirs() }
            val destino = File(carpeta, "${prefijo}_${System.currentTimeMillis()}.jpg")
            val entrada = context.contentResolver.openInputStream(origen) ?: return null
            entrada.use { input -> destino.outputStream().use { output -> input.copyTo(output) } }
            Uri.fromFile(destino)
        } catch (e: IOException) {
            null
        } catch (e: SecurityException) {
            null
        }
    }
}
