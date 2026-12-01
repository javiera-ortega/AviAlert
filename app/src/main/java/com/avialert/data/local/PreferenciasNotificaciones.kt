package com.avialert.data.local

import android.content.Context
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.notificacion.DetectorCambiosEstado
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Almacenamiento local (SharedPreferences) de la configuracion de notificaciones. */
@Singleton
class PreferenciasNotificaciones @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("avialert_notificaciones", Context.MODE_PRIVATE)

    var activadas: Boolean
        get() = prefs.getBoolean(CLAVE_ACTIVADAS, true)
        set(valor) = prefs.edit().putBoolean(CLAVE_ACTIVADAS, valor).apply()

    /** Ultimo estado notificado de cada galpon, para avisar solo cuando cambia. */
    fun estadosConocidos(): Map<Long, EstadoGalpon> =
        DetectorCambiosEstado.decodificar(prefs.getString(CLAVE_ESTADOS, null))

    fun guardarEstados(galpones: List<Galpon>) =
        prefs.edit().putString(CLAVE_ESTADOS, DetectorCambiosEstado.codificar(galpones)).apply()

    private companion object {
        const val CLAVE_ACTIVADAS = "activadas"
        const val CLAVE_ESTADOS = "estados"
    }
}
