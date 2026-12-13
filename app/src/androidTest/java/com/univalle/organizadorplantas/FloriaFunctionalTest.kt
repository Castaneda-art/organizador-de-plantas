package com.univalle.organizadorplantas

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.univalle.organizadorplantas.data.local.datastore.UserPreferencesRepository
import com.univalle.organizadorplantas.data.local.room.AppDatabase
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.data.repository.PlantaRepository
import com.univalle.organizadorplantas.ui.navigation.MainScreen
import com.univalle.organizadorplantas.viewmodels.ThemeViewModel
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FloriaFunctionalTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var prefsFile: File
    private lateinit var scope: CoroutineScope
    private lateinit var prefs: UserPreferencesRepository
    private lateinit var repository: PlantaRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        prefsFile = File(context.cacheDir, "func_${System.nanoTime()}.preferences_pb")
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        prefs = UserPreferencesRepository(
            PreferenceDataStoreFactory.create(scope = scope, produceFile = { prefsFile })
        )
        repository = PlantaRepository(db.plantaDao())
    }

    @After
    fun tearDown() {
        db.close()
        runBlocking { scope.coroutineContext[Job]!!.cancelAndJoin() }
        prefsFile.delete()
    }

    private fun iniciarApp(plantaInicial: PlantaEntity? = null) {
        if (plantaInicial != null) {
            runBlocking { db.plantaDao().insertarPlanta(plantaInicial) }
        }
        compose.setContent {
            MaterialTheme {
                val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModel.Factory(prefs))
                MainScreen(themeViewModel = themeViewModel, plantaRepository = repository)
            }
        }
        val textoEsperado = plantaInicial?.nombre ?: "Cargar plantas de ejemplo"
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText(textoEsperado).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun rf01_cargarPlantasDeEjemploPueblaJardinYBaseDeDatos() {
        iniciarApp()

        compose.onNodeWithText("Cargar plantas de ejemplo").performClick()

        compose.waitUntil(15_000) {
            runBlocking { db.plantaDao().obtenerTodasLasPlantas().first().isNotEmpty() }
        }
        val plantas = runBlocking { db.plantaDao().obtenerTodasLasPlantas().first() }
        assertTrue("Se esperaba al menos una planta de ejemplo", plantas.isNotEmpty())
        compose.onNodeWithText(plantas.first().nombre).assertExists()
    }

    @Test
    fun rf02_registrarPlantaYMarcarRiegoEnAlertasPersisteFecha() {
        iniciarApp()

        compose.onAllNodesWithText("A\u00F1adir", substring = false).onFirst().performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("nombre_planta").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("nombre_planta").performTextInput("Potus Dorado")
        compose.onNodeWithTag("dias_riego").performScrollTo().performTextInput("5")
        compose.onNodeWithTag("guardar_planta").performScrollTo().performClick()

        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Potus Dorado").fetchSemanticsNodes().isNotEmpty()
        }

        compose.onNodeWithText("Alertas").performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Regar hoy").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Regar hoy").performClick()

        compose.waitUntil(15_000) {
            runBlocking {
                db.plantaDao().obtenerTodasLasPlantas().first().firstOrNull()?.ultimoRiego != null
            }
        }
        val actualizada = runBlocking { db.plantaDao().obtenerTodasLasPlantas().first().single() }
        assertEquals("Potus Dorado", actualizada.nombre)
        assertNotNull(actualizada.ultimoRiego)
    }

    @Test
    fun rf03_navegarASaludYConsultarDiagnosticoBotanico() {
        iniciarApp()

        compose.onNodeWithText("Salud").performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Hojas amarillas y blandas").fetchSemanticsNodes().isNotEmpty()
        }

        compose.onNodeWithText("Hojas amarillas y blandas").performClick()
        compose.onNodeWithText("Causa probable:").assertExists()
    }

    @Test
    fun rf04_activarModoOscuroYConsejosClimaEnAjustesPersistePreferencias() {
        iniciarApp()

        compose.onNodeWithText("Ajustes").performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Modo Oscuro").fetchSemanticsNodes().isNotEmpty()
        }

        compose.onNodeWithText("Modo Oscuro").performClick()
        compose.waitUntil(15_000) {
            runBlocking { prefs.isDarkTheme.first() }
        }
        compose.onNodeWithText("Consejos de clima").performScrollTo()
        compose.onAllNodes(isToggleable()).onLast().performClick()

        compose.waitUntil(15_000) {
            runBlocking { prefs.areSeasonalTipsEnabled.first() }
        }
        assertTrue(runBlocking { prefs.isDarkTheme.first() })
        assertTrue(runBlocking { prefs.areSeasonalTipsEnabled.first() })
    }

    @Test
    fun rf05_eliminarPlantaDesdeDetalleRegresaAJardinVacio() {
        iniciarApp(PlantaEntity(1, "Helecho Boston", "", 4, "Media"))

        compose.onNodeWithText("Helecho Boston").performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithContentDescription("Eliminar").fetchSemanticsNodes().isNotEmpty()
        }

        compose.onNodeWithContentDescription("Eliminar").performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Eliminar").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithText("Eliminar").onLast().performClick()

        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Cargar plantas de ejemplo").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(runBlocking { db.plantaDao().obtenerTodasLasPlantas().first().isEmpty() })
    }
}