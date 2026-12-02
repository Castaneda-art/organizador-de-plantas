package com.univalle.organizadorplantas

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.ui.screens.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PantallasTest {
    @get:Rule val compose = createComposeRule()
    private val planta = PlantaEntity(1, "Monstera", "", 7, "Media")
    @Test fun editarValido() {
        var resultado: PlantaEntity? = null
        compose.setContent { MaterialTheme { EditarPlantaDialog(planta, {}, { resultado = it }) } }
        compose.onNodeWithTag("editar_nombre").performTextReplacement("Aloe")
        compose.onNodeWithText("Guardar cambios").performClick()
        compose.runOnIdle { assertEquals("Aloe", resultado?.nombre) }
    }
    @Test fun editarNombreVacio() {
        var guardado = false
        compose.setContent { MaterialTheme { EditarPlantaDialog(planta, {}, { guardado = true }) } }
        compose.onNodeWithTag("editar_nombre").performTextClearance()
        compose.onNodeWithText("Guardar cambios").performClick()
        compose.onNodeWithText("Escribe el nombre de la planta").assertExists()
        compose.runOnIdle { assertFalse(guardado) }
    }
    @Test fun editarFrecuenciaInvalida() {
        var guardado = false
        compose.setContent { MaterialTheme { EditarPlantaDialog(planta, {}, { guardado = true }) } }
        compose.onNodeWithTag("editar_dias").performScrollTo().performTextReplacement("0")
        compose.onNodeWithText("Guardar cambios").performClick()
        compose.onNodeWithText("Introduce un número entero mayor que cero").assertExists()
        compose.runOnIdle { assertFalse(guardado) }
    }
    @Test fun cancelarEdicion() {
        var cancelado = false
        compose.setContent { MaterialTheme { EditarPlantaDialog(planta, { cancelado = true }, {}) } }
        compose.onNodeWithText("Cancelar").performClick()
        compose.runOnIdle { assertTrue(cancelado) }
    }
    @Test fun diagnosticoExpandir() {
        compose.setContent { MaterialTheme { DiagnosticoScreen(rememberNavController()) } }
        compose.onNodeWithText("Hojas amarillas y blandas").performClick()
        compose.onNodeWithText("Causa probable:").assertExists()
    }
    @Test fun diagnosticoColapsar() {
        compose.setContent { MaterialTheme { DiagnosticoScreen(rememberNavController()) } }
        compose.onNodeWithText("Hojas amarillas y blandas").performClick()
        compose.onNodeWithText("Hojas amarillas y blandas").performClick()
        compose.onNodeWithText("Causa probable:").assertDoesNotExist()
    }
    @Test fun diagnosticoCambiarSintoma() {
        compose.setContent { MaterialTheme { DiagnosticoScreen(rememberNavController()) } }
        compose.onNodeWithText("Hojas amarillas y blandas").performClick()
        compose.onNodeWithTag("lista_sintomas").performScrollToNode(hasText("Hojas marchitas o caídas"))
        compose.onNodeWithText("Hojas marchitas o caídas").performClick()
        compose.onNodeWithText("Falta de agua o estrés por altas temperaturas.").assertExists()
    }
    @Test fun alertaRegar() {
        var registrado = false
        compose.setContent { MaterialTheme { AlertaPlantaCard(planta, { registrado = true }, {}) } }
        compose.onNodeWithText("Regar hoy").performClick()
        compose.runOnIdle { assertTrue(registrado) }
    }
    @Test fun alertaSinRecordatorios() {
        compose.setContent { MaterialTheme { AlertaPlantaCard(planta, {}, {}, mostrarRecordatorios = false) } }
        compose.onNodeWithText("Sin riegos registrados").assertDoesNotExist()
        compose.onNodeWithText("Regar hoy").assertExists()
    }
    @Test fun alertaBloqueaDobleGuardado() {
        compose.setContent { MaterialTheme { AlertaPlantaCard(planta, {}, {}, ocupado = true) } }
        compose.onNodeWithText("Regar hoy").assertIsNotEnabled()
    }
    @Test fun ajustesTemaActivar() {
        val tema = mutableStateOf(false)
        compose.setContent { MaterialTheme { DarkThemePreferenceCard(tema.value, { tema.value = it }) } }
        compose.onNodeWithText("Modo Oscuro").performClick()
        compose.runOnIdle { assertTrue(tema.value) }
    }
    @Test fun ajustesTemaDesactivar() {
        val tema = mutableStateOf(true)
        compose.setContent { MaterialTheme { DarkThemePreferenceCard(tema.value, { tema.value = it }) } }
        compose.onNodeWithText("Modo Oscuro").performClick()
        compose.runOnIdle { assertFalse(tema.value) }
    }
    @Test fun ajustesTemaBloqueado() {
        compose.setContent { MaterialTheme { DarkThemePreferenceCard(false, {}, enabled = false) } }
        compose.onNodeWithText("Modo Oscuro").assertIsNotEnabled()
    }
}
