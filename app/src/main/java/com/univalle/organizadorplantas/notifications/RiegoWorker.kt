package com.univalle.organizadorplantas.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.univalle.organizadorplantas.data.local.datastore.UserPreferencesRepository
import com.univalle.organizadorplantas.data.local.room.AppDatabase
import com.univalle.organizadorplantas.domain.PlantaRules
import kotlinx.coroutines.flow.first

/**
 * Worker periódico que revisa si existen plantas con riego pendiente o vencido
 * y dispara una notificación local cuando los recordatorios están habilitados.
 */
class RiegoWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val preferencias = UserPreferencesRepository(applicationContext)
        if (!preferencias.areWateringRemindersEnabled.first()) {
            return Result.success()
        }

        val plantas = AppDatabase.getDatabase(applicationContext)
            .plantaDao()
            .obtenerTodasLasPlantas()
            .first()

        val porRegar = PlantaRules.plantasPorRegar(plantas)
        if (porRegar.isNotEmpty()) {
            RiegoNotificationHelper.mostrarNotificacion(applicationContext, porRegar)
        }

        return Result.success()
    }
}
