package com.avialert.device

import com.avialert.data.local.PreferenciasNotificaciones
import com.avialert.domain.model.Galpon
import com.avialert.domain.notificacion.CambioEstado
import com.avialert.domain.notificacion.DetectorCambiosEstado
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Une las piezas: compara los galpones con el ultimo estado conocido,
 * notifica los cambios (si el usuario no las desactivo) y guarda el estado nuevo.
 * Lo usan la lista de galpones, el detalle (al registrar medicion) y el MonitoreoWorker.
 */
@Singleton
class VerificadorEstados @Inject constructor(
    private val preferencias: PreferenciasNotificaciones,
    private val notificador: NotificadorEstados
) {
    fun procesar(galpones: List<Galpon>): List<CambioEstado> {
        val cambios = DetectorCambiosEstado.detectar(preferencias.estadosConocidos(), galpones)
        if (preferencias.activadas) cambios.forEach(notificador::notificar)
        preferencias.guardarEstados(galpones)
        return cambios
    }
}
