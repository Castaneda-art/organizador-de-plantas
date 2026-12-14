package com.univalle.organizadorplantas

import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.notifications.RiegoNotificationHelper
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class RiegoNotificationHelperTest {
    private val hoy = LocalDate.of(2026, 12, 8)

    @Test
    fun construirContenidoVacioRetornaNull() {
        assertNull(RiegoNotificationHelper.construirContenido(emptyList(), hoy))
    }

    @Test
    fun construirContenidoUnaPlantaIncluyeNombreYEstado() {
        val monstera = PlantaEntity(1, "Monstera", "Monstera deliciosa", 7, "Media", ultimoRiego = "2026-12-01")
        val resultado = RiegoNotificationHelper.construirContenido(listOf(monstera), hoy)
        assertEquals("Riego pendiente: Monstera" to "Riego previsto para hoy", resultado)
    }

    @Test
    fun construirContenidoVariasPlantasResumeCantidadYNombres() {
        val plantas = listOf(
            PlantaEntity(1, "Monstera", "M", 7, "Media", ultimoRiego = "2026-12-01"),
            PlantaEntity(2, "Pothos", "P", 3, "Media", ultimoRiego = "2026-12-01"),
            PlantaEntity(3, "Helecho", "H", 4, "Baja", ultimoRiego = "2026-12-01"),
            PlantaEntity(4, "Cactus", "C", 14, "Alta", ultimoRiego = "2026-11-20")
        )
        val resultado = RiegoNotificationHelper.construirContenido(plantas, hoy)
        assertEquals(
            "Tienes 4 plantas por regar" to "Monstera, Pothos, Helecho y 1 más",
            resultado
        )
    }
}
