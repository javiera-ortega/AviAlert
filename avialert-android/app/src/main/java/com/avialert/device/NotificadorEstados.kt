package com.avialert.device

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.avialert.MainActivity
import com.avialert.R
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.notificacion.CambioEstado
import com.avialert.domain.notificacion.DetectorCambiosEstado
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Recurso nativo: notificaciones del sistema, con un color por estado.
 *  - Normal      -> verde,    canal de importancia baja
 *  - Advertencia -> amarillo, canal de importancia normal
 *  - Critico     -> rojo,     canal de importancia alta (suena y aparece arriba)
 */
@Singleton
class NotificadorEstados @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun crearCanales() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        listOf(
            NotificationChannel(CANAL_NORMAL, "Galpón normal", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Un galpón volvió a temperatura normal"
            },
            NotificationChannel(CANAL_ADVERTENCIA, "Advertencia de temperatura", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Un galpón superó los 28 °C"
            },
            NotificationChannel(CANAL_CRITICO, "Temperatura crítica", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Un galpón superó los 32 °C"
                enableVibration(true)
            }
        ).forEach(manager::createNotificationChannel)
    }

    /** En Android 13+ hace falta el permiso POST_NOTIFICATIONS. */
    fun tienePermiso(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // se revisa con tienePermiso()
    fun notificar(cambio: CambioEstado) {
        if (!tienePermiso()) return
        val (titulo, texto) = DetectorCambiosEstado.mensaje(cambio)
        val color = colorDe(cambio.nuevo)
        val notificacion = NotificationCompat.Builder(context, canalDe(cambio.nuevo))
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(color)
            .setLargeIcon(circulo(color))
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(
                when (cambio.nuevo) {
                    EstadoGalpon.CRITICO -> NotificationCompat.PRIORITY_HIGH
                    EstadoGalpon.ADVERTENCIA -> NotificationCompat.PRIORITY_DEFAULT
                    EstadoGalpon.NORMAL -> NotificationCompat.PRIORITY_LOW
                }
            )
            .setAutoCancel(true)
            .setContentIntent(abrirApp())
            .build()
        // Un id por galpon: si cambia de estado de nuevo, la notificacion se reemplaza
        NotificationManagerCompat.from(context).notify(cambio.galponId.toInt(), notificacion)
    }

    /** Envia las tres notificaciones de ejemplo (sirve para la demostracion). */
    fun enviarPrueba() {
        notificar(CambioEstado(ID_PRUEBA, "Galpón de prueba 1", EstadoGalpon.ADVERTENCIA, EstadoGalpon.NORMAL, 24.0))
        notificar(CambioEstado(ID_PRUEBA + 1, "Galpón de prueba 2", EstadoGalpon.NORMAL, EstadoGalpon.ADVERTENCIA, 29.5))
        notificar(CambioEstado(ID_PRUEBA + 2, "Galpón de prueba 3", EstadoGalpon.ADVERTENCIA, EstadoGalpon.CRITICO, 33.8))
    }

    private fun abrirApp(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    /** Circulo del color del estado, se muestra como icono grande de la notificacion. */
    private fun circulo(color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        Canvas(bitmap).drawCircle(48f, 48f, 48f, pincel)
        return bitmap
    }

    companion object {
        const val CANAL_NORMAL = "estado_normal"
        const val CANAL_ADVERTENCIA = "estado_advertencia"
        const val CANAL_CRITICO = "estado_critico"
        private const val ID_PRUEBA = 9001L

        val COLOR_NORMAL = 0xFF2E7D32.toInt()      // verde
        val COLOR_ADVERTENCIA = 0xFFF9A825.toInt() // amarillo
        val COLOR_CRITICO = 0xFFC62828.toInt()     // rojo

        fun colorDe(estado: EstadoGalpon): Int = when (estado) {
            EstadoGalpon.NORMAL -> COLOR_NORMAL
            EstadoGalpon.ADVERTENCIA -> COLOR_ADVERTENCIA
            EstadoGalpon.CRITICO -> COLOR_CRITICO
        }

        fun canalDe(estado: EstadoGalpon): String = when (estado) {
            EstadoGalpon.NORMAL -> CANAL_NORMAL
            EstadoGalpon.ADVERTENCIA -> CANAL_ADVERTENCIA
            EstadoGalpon.CRITICO -> CANAL_CRITICO
        }
    }
}
