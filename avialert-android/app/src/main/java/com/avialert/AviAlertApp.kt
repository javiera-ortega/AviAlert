package com.avialert

import android.app.Application
import com.avialert.device.MonitoreoWorker
import com.avialert.device.NotificadorEstados
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Los datos de ejemplo los carga el microservicio ms-galpones (DataSeeder). */
@HiltAndroidApp
class AviAlertApp : Application() {

    @Inject lateinit var notificador: NotificadorEstados

    override fun onCreate() {
        super.onCreate()
        // Canales de notificacion (Normal / Advertencia / Critico) y monitoreo cada 15 min
        notificador.crearCanales()
        MonitoreoWorker.programar(this)
    }
}
