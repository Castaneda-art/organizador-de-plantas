package com.univalle.organizadorplantas.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.univalle.organizadorplantas.MainActivity
import com.univalle.organizadorplantas.R
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.domain.PlantaRules
import java.time.LocalDate

/**
 * Utilidad encargada de construir y mostrar notificaciones locales de recordatorio de riego.
 */
object RiegoNotificationHelper {
    const val CHANNEL_ID = "riego_recordatorios"
    const val NOTIFICATION_ID = 1001

    /** Crea el canal de notificaciones requerido a partir de Android 8.0 (API 26). */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            CHANNEL_ID,
            "Recordatorios de riego",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos cuando alguna planta tiene riego pendiente o vencido."
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(canal)
    }

    /** Verifica si la app cuenta con permiso para publicar notificaciones. */
    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    /**
     * Genera el título y mensaje de la notificación a partir de las plantas que requieren riego.
     * Retorna null si la lista está vacía.
     */
    fun construirContenido(
        plantasPorRegar: List<PlantaEntity>,
        hoy: LocalDate = LocalDate.now()
    ): Pair<String, String>? {
        if (plantasPorRegar.isEmpty()) return null
        return if (plantasPorRegar.size == 1) {
            val planta = plantasPorRegar.first()
            "Riego pendiente: ${planta.nombre}" to PlantaRules.estadoRiego(planta, hoy)
        } else {
            val nombres = plantasPorRegar.take(3).joinToString(", ") { it.nombre }
            val extra = if (plantasPorRegar.size > 3) " y ${plantasPorRegar.size - 3} más" else ""
            "Tienes ${plantasPorRegar.size} plantas por regar" to "$nombres$extra"
        }
    }

    /** Muestra la notificación del sistema si hay plantas por regar y el permiso está concedido. */
    @SuppressLint("MissingPermission")
    fun mostrarNotificacion(
        context: Context,
        plantasPorRegar: List<PlantaEntity>,
        hoy: LocalDate = LocalDate.now()
    ) {
        val contenido = construirContenido(plantasPorRegar, hoy) ?: return
        if (!tienePermiso(context)) return

        crearCanal(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(contenido.first)
            .setContentText(contenido.second)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contenido.second))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notificacion)
    }
}
