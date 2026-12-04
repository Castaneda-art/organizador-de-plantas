package com.univalle.organizadorplantas

import com.univalle.organizadorplantas.data.local.room.PlantaDao
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.data.repository.PlantaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

class PlantaRepositoryTest {
    private lateinit var dao: PlantaDao
    private lateinit var repository: PlantaRepository
    private val planta = PlantaEntity(1, "Monstera", "", 7, "Media")

    @Before fun preparar() {
        dao = mock(PlantaDao::class.java)
        `when`(dao.obtenerTodasLasPlantas()).thenReturn(flowOf(emptyList()))
        repository = PlantaRepository(dao)
    }

    @Test fun insertarDelegaAlDao() = runTest {
        repository.insertarPlanta(planta)
        verify(dao).insertarPlanta(planta)
    }

    @Test fun actualizarDatosDelegaAlDao() = runTest {
        `when`(dao.actualizarDatos(1, "Monstera", "", 7, "Media")).thenReturn(1)
        repository.actualizarPlanta(planta)
        verify(dao).actualizarDatos(1, "Monstera", "", 7, "Media")
    }

    @Test fun actualizarInexistenteFalla() = runTest {
        `when`(dao.actualizarDatos(1, "Monstera", "", 7, "Media")).thenReturn(0)
        assertTrue(runCatching { repository.actualizarPlanta(planta) }.exceptionOrNull() is IllegalStateException)
    }

    @Test fun eliminarExistente() = runTest {
        `when`(dao.eliminarPlanta(planta)).thenReturn(1)
        repository.eliminarPlanta(planta)
        verify(dao).eliminarPlanta(planta)
    }

    @Test fun eliminarInexistenteFalla() = runTest {
        `when`(dao.eliminarPlanta(planta)).thenReturn(0)
        assertTrue(runCatching { repository.eliminarPlanta(planta) }.exceptionOrNull() is IllegalStateException)
    }

    @Test fun eliminarPropagaError() = runTest {
        `when`(dao.eliminarPlanta(planta)).thenThrow(IllegalStateException("DB"))
        assertTrue(runCatching { repository.eliminarPlanta(planta) }.isFailure)
    }

    @Test fun registraRiegoEnDao() = runTest {
        `when`(dao.registrarRiego(1, "2026-12-01")).thenReturn(1)
        repository.registrarRiego(1, "2026-12-01")
        verify(dao).registrarRiego(1, "2026-12-01")
    }

    @Test fun riegoDePlantaInexistenteFalla() = runTest {
        `when`(dao.registrarRiego(1, "2026-12-01")).thenReturn(0)
        assertTrue(runCatching { repository.registrarRiego(1, "2026-12-01") }.isFailure)
    }

    @Test fun insercionPorLote() = runTest {
        val plantas = listOf(planta, planta.copy(id = 2))
        repository.insertarPlantas(plantas)
        verify(dao).insertarPlantas(plantas)
    }

    @Test fun insertarPropagaErrorDeBaseDeDatos() = runTest {
        `when`(dao.insertarPlanta(planta)).thenThrow(RuntimeException("Error de escritura"))
        assertTrue(runCatching { repository.insertarPlanta(planta) }.isFailure)
    }

    @Test fun flujoPlantasEmiteListaDelDao() = runTest {
        val listaEsperada = listOf(planta, planta.copy(id = 2, nombre = "Sábila"))
        `when`(dao.obtenerTodasLasPlantas()).thenReturn(flowOf(listaEsperada))
        val repoConDatos = PlantaRepository(dao)
        assertEquals(listaEsperada, repoConDatos.todasLasPlantas.first())
    }

    @Test fun obtenerPlantaPorIdRetornaFlujoDelDao() = runTest {
        `when`(dao.obtenerPlantaPorId(1)).thenReturn(flowOf(planta))
        assertEquals(planta, repository.obtenerPlantaPorId(1).first())
    }
}