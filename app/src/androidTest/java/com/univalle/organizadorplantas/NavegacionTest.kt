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
import com.univalle.organizadorplantas.data.local.room.*
import com.univalle.organizadorplantas.data.repository.PlantaRepository
import com.univalle.organizadorplantas.ui.navigation.MainScreen
import com.univalle.organizadorplantas.viewmodels.ThemeViewModel
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavegacionTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var db: AppDatabase
    private lateinit var file: File
    private lateinit var scope: CoroutineScope
    private lateinit var prefs: UserPreferencesRepository
    @Before fun preparar() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        file = File(context.cacheDir, "nav_${System.nanoTime()}.preferences_pb")
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        prefs = UserPreferencesRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
    }
    @After fun cerrar() {
        db.close()
        runBlocking { scope.coroutineContext[Job]!!.cancelAndJoin() }
        file.delete()
    }
    private fun abrir(conPlanta: Boolean = false) {
        if (conPlanta) runBlocking { db.plantaDao().insertarPlanta(PlantaEntity(1, "Monstera", "", 7, "Media")) }
        val repo = PlantaRepository(db.plantaDao())
        compose.setContent { MaterialTheme {
            val tema: ThemeViewModel = viewModel(factory = ThemeViewModel.Factory(prefs))
            MainScreen(themeViewModel = tema, plantaRepository = repo)
        } }
        compose.waitUntil(5000) { compose.onAllNodesWithText(if (conPlanta) "Monstera" else "Tu jardín está vacío").fetchSemanticsNodes().isNotEmpty() }
    }
    private fun formulario() {
        compose.onNodeWithText("Añadir", substring = false).performClick()
        compose.onNodeWithTag("nombre_planta").assertExists()
    }
    private fun guardar() { compose.onNodeWithTag("guardar_planta").performScrollTo().performClick() }
    @Test fun abrirFormulario() { abrir(); formulario(); compose.onNodeWithText("Añadir Nueva Planta").assertExists() }
    @Test fun navegarDetalle() { abrir(true); compose.onNodeWithText("Monstera").performClick(); compose.onNodeWithText("Detalle de Planta").assertExists() }
    @Test fun volverDesdeDetalle() { abrir(true); compose.onNodeWithText("Monstera").performClick(); compose.onNodeWithContentDescription("Regresar").performClick(); compose.onNodeWithText("Mi Jardín").assertExists() }
    @Test fun registroValidoPersiste() {
        abrir(); formulario()
        compose.onNodeWithTag("nombre_planta").performTextInput("Aloe")
        compose.onNodeWithTag("dias_riego").performScrollTo().performTextInput("7")
        guardar()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Mi Jardín").fetchSemanticsNodes().isNotEmpty() }
        assertEquals("Aloe", runBlocking { db.plantaDao().obtenerTodasLasPlantas().first().single().nombre })
    }
    @Test fun registroNombreVacioNoPersiste() {
        abrir(); formulario()
        compose.onNodeWithTag("dias_riego").performScrollTo().performTextInput("7")
        guardar()
        compose.onNodeWithText("Escribe el nombre de la planta").assertExists()
        assertTrue(runBlocking { db.plantaDao().obtenerTodasLasPlantas().first().isEmpty() })
    }
    @Test fun registroFrecuenciaInvalidaNoPersiste() {
        abrir(); formulario()
        compose.onNodeWithTag("nombre_planta").performTextInput("Aloe")
        compose.onNodeWithTag("dias_riego").performScrollTo().performTextInput("0")
        guardar()
        compose.onNodeWithText("Introduce un número entero mayor que cero").assertExists()
        assertTrue(runBlocking { db.plantaDao().obtenerTodasLasPlantas().first().isEmpty() })
    }
}
