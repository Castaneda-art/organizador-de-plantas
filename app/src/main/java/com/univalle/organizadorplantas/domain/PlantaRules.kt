package com.univalle.organizadorplantas.domain

import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object PlantaRules {
    val nivelesLuz = listOf("Alta", "Media", "Baja")
    fun errorNombre(nombre: String): String? = if (nombre.isBlank()) "Escribe el nombre de la planta" else null
    fun errorRiego(dias: String): String? = if (dias.trim().toIntOrNull()?.let { it > 0 } == true) null else "Introduce un número entero mayor que cero"
    fun normalizarLuz(luz: String): String? = nivelesLuz.firstOrNull { it.equals(luz.trim(), ignoreCase = true) }
    fun errorLuz(luz: String): String? = if (normalizarLuz(luz) == null) "Selecciona Alta, Media o Baja" else null
    fun buscar(plantas: List<PlantaEntity>, consulta: String): List<PlantaEntity> {
        val texto = consulta.trim()
        return if (texto.isEmpty()) plantas else plantas.filter { it.nombre.contains(texto, true) || it.especie.contains(texto, true) }
    }
    fun proximoRiego(planta: PlantaEntity): LocalDate? = planta.ultimoRiego?.let {
        runCatching { LocalDate.parse(it).plusDays(planta.diasRiego.toLong().coerceAtLeast(1)) }.getOrNull()
    }
    fun plantasPorRegar(plantas: List<PlantaEntity>, hoy: LocalDate = LocalDate.now()): List<PlantaEntity> =
        plantas
            .mapNotNull { planta -> proximoRiego(planta)?.takeIf { !it.isAfter(hoy) }?.let { planta to it } }
            .sortedBy { it.second }
            .map { it.first }
    fun estadoRiego(planta: PlantaEntity, hoy: LocalDate = LocalDate.now()): String {
        val fecha = proximoRiego(planta) ?: return "Sin riegos registrados"
        val dias = ChronoUnit.DAYS.between(hoy, fecha)
        return when {
            dias < 0 -> "Riego vencido hace ${-dias} día(s)"
            dias == 0L -> "Riego previsto para hoy"
            else -> "Próximo riego en $dias día(s)"
        }
    }
}
