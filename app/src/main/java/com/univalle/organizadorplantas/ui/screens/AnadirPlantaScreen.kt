package com.univalle.organizadorplantas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.domain.PlantaRules
import com.univalle.organizadorplantas.ui.navigation.Rutas
import com.univalle.organizadorplantas.viewmodels.PlantaViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnadirPlantaScreen(navController: NavController, viewModel: PlantaViewModel) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf("") }
    var diasRiego by rememberSaveable { mutableStateOf("") }
    var nivelLuz by rememberSaveable { mutableStateOf("Media") }
    var intento by rememberSaveable { mutableStateOf(false) }
    val ocupado by viewModel.ocupado.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    BackHandler(enabled = ocupado) { }
    val errorNombre = if (intento) PlantaRules.errorNombre(nombre) else null
    val errorRiego = if (intento) PlantaRules.errorRiego(diasRiego) else null
    val errorLuz = if (intento) PlantaRules.errorLuz(nivelLuz) else null

    LaunchedEffect(Unit) { viewModel.limpiarError() }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Añadir Nueva Planta", fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }) }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }, enabled = !ocupado) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
        })
    }) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Los campos marcados como obligatorios deben completarse.", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, enabled = !ocupado,
                label = { Text("Nombre común (obligatorio)") }, placeholder = { Text("Ej: Monstera Deliciosa") },
                isError = errorNombre != null, modifier = Modifier.fillMaxWidth().testTag("nombre_planta"), singleLine = true)
            MensajeError(errorNombre)
            OutlinedTextField(value = especie, onValueChange = { especie = it }, enabled = !ocupado,
                label = { Text("Especie (opcional)") }, placeholder = { Text("Ej: Monstera deliciosa") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = diasRiego, onValueChange = { diasRiego = it }, enabled = !ocupado,
                label = { Text("Días de riego (obligatorio)") }, placeholder = { Text("Ej: 7") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), isError = errorRiego != null,
                modifier = Modifier.fillMaxWidth().testTag("dias_riego"), singleLine = true)
            MensajeError(errorRiego)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("1", "3", "5", "7", "14").forEach { d ->
                    FilterChip(selected = diasRiego == d, onClick = { diasRiego = d }, enabled = !ocupado,
                        modifier = Modifier.heightIn(min = 48.dp), label = { Text("$d ${if (d == "1") "día" else "días"}") })
                }
            }
            OutlinedTextField(value = nivelLuz, onValueChange = { nivelLuz = it }, enabled = !ocupado,
                label = { Text("Nivel de luz solar") }, isError = errorLuz != null,
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            MensajeError(errorLuz)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PlantaRules.nivelesLuz.forEach { luz ->
                    FilterChip(selected = nivelLuz.equals(luz, true), onClick = { nivelLuz = luz }, enabled = !ocupado,
                        modifier = Modifier.heightIn(min = 48.dp), label = { Text("Luz $luz") })
                }
            }
            MensajeError(error)
            Button(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("guardar_planta"), enabled = !ocupado, onClick = {
                intento = true
                val dias = diasRiego.trim().toIntOrNull()
                val luz = PlantaRules.normalizarLuz(nivelLuz)
                if (PlantaRules.errorNombre(nombre) == null && dias != null && dias > 0 && luz != null) {
                    viewModel.agregarPlanta(PlantaEntity(nombre = nombre.trim(), especie = especie.trim(), diasRiego = dias, nivelLuz = luz)) {
                        nombre = ""; especie = ""; diasRiego = ""; nivelLuz = "Media"; intento = false
                        if (navController.currentDestination?.route == Rutas.AnadirPlanta.ruta) {
                            navController.navigate(Rutas.Dashboard.ruta) {
                                popUpTo(Rutas.Dashboard.ruta) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }) { Text(if (ocupado) "Guardando…" else "Guardar Planta en Mi Jardín") }
        }
    }
}
