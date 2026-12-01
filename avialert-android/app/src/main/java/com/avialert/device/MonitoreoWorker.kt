package com.avialert.device

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.avialert.domain.repository.GalponRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Tarea en segundo plano (WorkManager): cada 15 minutos, aunque la app este cerrada,
 * descarga los galpones desde ms-galpones y notifica los que cambiaron de estado.
 * 15 minutos es el intervalo minimo que permite Android para tareas periodicas.
 */
class MonitoreoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    /** Hilt no inyecta en Workers sin configuracion extra; se piden las dependencias asi. */
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencias {
        fun galponRepository(): GalponRepository
        fun verificadorEstados(): VerificadorEstados
    }

    override suspend fun doWork(): Result {
        val dependencias = EntryPointAccessors.fromApplication(applicationContext, Dependencias::class.java)
        val repository = dependencias.galponRepository()
        if (repository.refrescarGalpones().isSuccess) {
            dependencias.verificadorEstados().procesar(repository.observarGalpones().first())
        }
        repository.refrescarAlertas()
        // Si el servidor no responde se reintenta en el siguiente ciclo de 15 minutos
        return Result.success()
    }

    companion object {
        private const val NOMBRE = "monitoreo_galpones"

        fun programar(context: Context) {
            val solicitud = PeriodicWorkRequestBuilder<MonitoreoWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(NOMBRE, ExistingPeriodicWorkPolicy.KEEP, solicitud)
        }
    }
}
