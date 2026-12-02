package com.univalle.organizadorplantas

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.ui.screens.AlertaPlantaCard
import com.univalle.organizadorplantas.ui.screens.DarkThemePreferenceCard
import com.univalle.organizadorplantas.ui.screens.DiagnosticoScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccesibilidadTest {
    @get:Rule val compose = createComposeRule()

    @Test fun fechaRiegoExpuestaSeparadamente() {
        val planta = PlantaEntity(1, "Girasol", "", 4, "Media", ultimoRiego = "2026-12-01")
        compose.setContent { MaterialTheme { AlertaPlantaCard(planta, {}, {}) } }
        compose.onNodeWithText("Último riego: 2026-12-01").assertExists().assertHasNoClickAction()
        compose.onNodeWithText("Regar hoy").assertHasClickAction()
    }

    @Test fun descripcionAjusteExpuestaSeparadamente() {
        compose.setContent { MaterialTheme { DarkThemePreferenceCard(false, {}) } }
        compose.onNodeWithText("Modo Oscuro").assertHasClickAction().assertIsOff()
        compose.onNodeWithText("Activa el tema oscuro para descansar la vista")
            .assertExists().assertHasNoClickAction()
    }

    @Test fun consejoDiagnosticoExpuestoSeparadamente() {
        compose.setContent { MaterialTheme { DiagnosticoScreen(rememberNavController()) } }
        compose.onNodeWithText("Hojas amarillas y blandas").assertHasClickAction().performClick()
        compose.onNodeWithText("Causa probable:").assertExists().assertHasNoClickAction()
    }
}
