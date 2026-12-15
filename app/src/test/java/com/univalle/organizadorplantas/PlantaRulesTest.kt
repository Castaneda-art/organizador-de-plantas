package com.univalle.organizadorplantas

import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.domain.PlantaRules
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PlantaRulesTest {
    private val monstera = PlantaEntity(1, "Monstera", "Monstera deliciosa", 7, "Media", ultimoRiego = "2026-12-01")
    private val aloe = PlantaEntity(2, "Sábila", "Aloe vera", 14, "Alta")
    private val plantas = listOf(monstera, aloe)

    @Test fun nombreValido() = assertNull(PlantaRules.errorNombre("Monstera"))
    @Test fun nombreVacio() = assertNotNull(PlantaRules.errorNombre(""))
    @Test fun nombreSoloEspacios() = assertNotNull(PlantaRules.errorNombre("   "))

    @Test fun frecuenciaPositiva() = assertNull(PlantaRules.errorRiego("7"))
    @Test fun frecuenciaNoPositiva() {
        assertNotNull(PlantaRules.errorRiego("0"))
        assertNotNull(PlantaRules.errorRiego("-3"))
    }
    @Test fun frecuenciaNoNumerica() {
        listOf("", "abc", "1.5", "99999999999999").forEach { assertNotNull(PlantaRules.errorRiego(it)) }
    }

    @Test fun luzValida() = assertNull(PlantaRules.errorLuz("Alta"))
    @Test fun luzNormalizada() = assertEquals("Media", PlantaRules.normalizarLuz(" media "))
    @Test fun luzInvalida() = assertNotNull(PlantaRules.errorLuz("Desconocida"))

    @Test fun buscarPorNombre() = assertEquals(listOf(monstera), PlantaRules.buscar(plantas, "monstera"))
    @Test fun buscarPorEspecie() = assertEquals(listOf(aloe), PlantaRules.buscar(plantas, "  ALOE  "))
    @Test fun buscarSinResultados() = assertTrue(PlantaRules.buscar(plantas, "orquídea").isEmpty())
    @Test fun buscarVacio() = assertEquals(plantas, PlantaRules.buscar(plantas, " "))

    @Test fun fechaProximoRiego() = assertEquals(LocalDate.of(2026, 12, 8), PlantaRules.proximoRiego(monstera))
    @Test fun riegoSinRegistro() {
        assertNull(PlantaRules.proximoRiego(aloe))
        assertEquals("Sin riegos registrados", PlantaRules.estadoRiego(aloe))
    }
    @Test fun riegoVenceHoy() = assertEquals("Riego previsto para hoy", PlantaRules.estadoRiego(monstera, LocalDate.of(2026, 12, 8)))
    @Test fun riegoVencido() = assertEquals("Riego vencido hace 2 día(s)", PlantaRules.estadoRiego(monstera, LocalDate.of(2026, 12, 10)))
    @Test fun riegoPendiente() = assertEquals("Próximo riego en 7 día(s)", PlantaRules.estadoRiego(monstera, LocalDate.of(2026, 12, 1)))
    @Test fun cambioDeFrecuenciaRecalculaFecha() = assertEquals(LocalDate.of(2026, 12, 4), PlantaRules.proximoRiego(monstera.copy(diasRiego = 3)))

    @Test fun fechaUltimoRiegoInvalidaRetornaNullYSinRegistro() {
        val plantaCorrupta = monstera.copy(ultimoRiego = "fecha-invalida")
        assertNull(PlantaRules.proximoRiego(plantaCorrupta))
        assertEquals("Sin riegos registrados", PlantaRules.estadoRiego(plantaCorrupta))
    }

    @Test fun frecuenciaConEspaciosEsValida() {
        assertNull(PlantaRules.errorRiego("  10  "))
    }

    @Test fun proximoRiegoAplicaMinimoUnDiaSiFrecuenciaEsCeroONegativa() {
        val plantaCero = monstera.copy(diasRiego = 0)
        val plantaNegativa = monstera.copy(diasRiego = -5)
        assertEquals(LocalDate.of(2026, 12, 2), PlantaRules.proximoRiego(plantaCero))
        assertEquals(LocalDate.of(2026, 12, 2), PlantaRules.proximoRiego(plantaNegativa))
    }

    @Test fun buscarEnListaVaciaYNormalizacionLuzMayusculas() {
        assertTrue(PlantaRules.buscar(emptyList(), "Monstera").isEmpty())
        assertEquals("Baja", PlantaRules.normalizarLuz("BAJA"))
        assertNull(PlantaRules.normalizarLuz("   "))
    }

    @Test fun plantasPorRegarFiltraVencidasYHoyOrdenadas() {
        val pothos = PlantaEntity(3, "Pothos", "Epipremnum", 3, "Media", ultimoRiego = "2026-12-01") // próximo 2026-12-04
        val helecho = PlantaEntity(4, "Helecho", "Nephrolepis", 5, "Baja", ultimoRiego = "2026-12-05") // próximo 2026-12-10
        val resultado = PlantaRules.plantasPorRegar(
            listOf(helecho, aloe, monstera, pothos),
            hoy = LocalDate.of(2026, 12, 8)
        )
        assertEquals(listOf(pothos, monstera), resultado)
    }
}