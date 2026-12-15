package com.avialert.device

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Recurso nativo 1: camara. Crea el destino de la foto en almacenamiento privado via FileProvider. */
object CamaraHelper {
    fun crearUriFoto(context: Context, prefijo: String = "galpon"): Uri {
        val carpeta = File(context.filesDir, "fotos").apply { mkdirs() }
        val archivo = File(carpeta, "${prefijo}_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    }
}
