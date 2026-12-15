package com.univalle.organizadorplantas.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Programa o cancela la verificación periódica diaria de riegos mediante WorkManager.
 */
object RiegoScheduler {
    const val WORK_NAME = "riego_diario_work"

    /**
     * Mantiene sincronizada la tarea periódica con la preferencia de recordatorios del usuario.
     */
    fun sincronizar(context: Context, habilitado: Boolean) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (habilitado) {
            val request = PeriodicWorkRequestBuilder<RiegoWorker>(24, TimeUnit.HOURS).build()
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } else {
            workManager.cancelUniqueWork(WORK_NAME)
        }
    }

    /** Ejecuta una verificación inmediata en segundo plano (útil al activar recordatorios). */
    fun verificarAhora(context: Context) {
        val request = OneTimeWorkRequestBuilder<RiegoWorker>().build()
        WorkManager.getInstance(context.applicationContext).enqueue(request)
    }
}
