package com.univalle.organizadorplantas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.univalle.organizadorplantas.domain.PlantaRules
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.ui.navigation.Rutas
import com.univalle.organizadorplantas.viewmodels.PlantaViewModel
import com.univalle.organizadorplantas.viewmodels.state.PlantasUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: PlantaViewModel,
    modifier: Modifier = Modifier
) {
    // 1. Observación reactiva del estado del ViewModel
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val ocupado by viewModel.ocupado.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    // Estados locales para búsqueda, edición y eliminación
    var filtroBusqueda by rememberSaveable { mutableStateOf("") }
    var idEditar by rememberSaveable { mutableStateOf<Int?>(null) }
    var idEliminar by rememberSaveable { mutableStateOf<Int?>(null) }
    val plantasActuales = (uiState as? PlantasUiState.Success)?.plantas.orEmpty()
    val plantaAEditar = plantasActuales.firstOrNull { it.id == idEditar }
    val plantaAEliminar = plantasActuales.firstOrNull { it.id == idEliminar }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mi Jardín", fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Rutas.AnadirPlanta.ruta) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Añadir Planta") }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is PlantasUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is PlantasUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error al cargar las plantas",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is PlantasUiState.Success -> {
                    val todasLasPlantas = state.plantas

                    if (todasLasPlantas.isEmpty()) {
                        EmptyPlantasView(
                            onAnadirClick = { navController.navigate(Rutas.AnadirPlanta.ruta) },
                            onCargarEjemplosClick = { viewModel.cargarPlantasDeEjemplo() },
                            ocupado = ocupado
                        )
                    } else {
                        // Filtrado por buscador
                        val plantasFiltradas = remember(todasLasPlantas, filtroBusqueda) {
                            PlantaRules.buscar(todasLasPlantas, filtroBusqueda)
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Cabecera con Resumen del Jardín
                            item {
                                ResumenJardinCard(
                                    totalPlantas = todasLasPlantas.size
                                )
                            }

                            // Barra de búsqueda reactiva
                            item {
                                OutlinedTextField(
                                    value = filtroBusqueda,
                                    onValueChange = { filtroBusqueda = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    label = { Text("Buscar por nombre o especie") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (filtroBusqueda.isNotEmpty()) {
                                            IconButton(onClick = { filtroBusqueda = "" }) {
                                                Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }

                            // Título de la lista
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (filtroBusqueda.isBlank()) {
                                            "Mis Plantas (${plantasFiltradas.size})"
                                        } else {
                                            "Resultados (${plantasFiltradas.size})"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = "Toca para ver detalles",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (plantasFiltradas.isEmpty()) {
                                item { Text("No se encontraron plantas. Prueba con otro nombre o especie.") }
                            }
                            // Lista de tarjetas visuales de plantas
                            items(
                                items = plantasFiltradas,
                                key = { it.id }
                            ) { planta ->
                                PlantaVisualCard(
                                    planta = planta,
                                    onClick = {
                                        navController.navigate(Rutas.DetallePlanta.crearRuta(planta.id))
                                    },
                                    onEdit = { viewModel.limpiarError(); idEditar = planta.id },
                                    onDelete = { viewModel.limpiarError(); idEliminar = planta.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo para Editar Planta (Update)
    plantaAEditar?.let { planta ->
        EditarPlantaDialog(
            planta = planta,
            ocupado = ocupado, error = error,
            onDismiss = { idEditar = null },
            onConfirm = { plantaActualizada ->
                viewModel.actualizarPlanta(plantaActualizada) { idEditar = null }
            }
        )
    }

    // Diálogo para Confirmar Eliminación (Delete)
    plantaAEliminar?.let { planta ->
        AlertDialog(
            onDismissRequest = { if (!ocupado) idEliminar = null },
            title = { Text("Eliminar planta") },
            text = { Column { Text("¿Deseas eliminar \"${planta.nombre}\" de tu jardín? Esta acción no se puede deshacer."); MensajeError(error) } },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarPlanta(planta) { idEliminar = null }
                    },
                    enabled = !ocupado,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { idEliminar = null }, enabled = !ocupado) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/**
 * Tarjeta de Resumen con Métricas del Jardín
 */
@Composable
fun ResumenJardinCard(
    totalPlantas: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Estado del Jardín",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (totalPlantas == 1) "1 planta registrada" else "$totalPlantas plantas registradas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = totalPlantas.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

/**
 * Tarjeta visual interactiva para mostrar los datos de una planta en la lista
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlantaVisualCard(
    planta: PlantaEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Ver detalles de ${planta.nombre}", onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar inicial de la planta
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clearAndSetSemantics {}
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = planta.nombre.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Nombre y especie
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = planta.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = planta.especie.ifBlank { "Sin especie especificada" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Acciones rápidas
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar ${planta.nombre}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar ${planta.nombre}",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Riego cada ${planta.diasRiego} días", style = MaterialTheme.typography.bodyMedium)
                Text("Luz ${planta.nivelLuz.ifBlank { "Media" }}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/**
 * Pantalla amigable que se muestra cuando la lista de plantas está vacía
 */
@Composable
fun EmptyPlantasView(
    onAnadirClick: () -> Unit,
    onCargarEjemplosClick: () -> Unit,
    modifier: Modifier = Modifier,
    ocupado: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Tu jardín está vacío",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Añade tus plantas para hacer seguimiento a sus riegos, cuidados y salud botánica.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onAnadirClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Añadir mi primera planta")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onCargarEjemplosClick,
            enabled = !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cargar plantas de ejemplo")
        }
    }
}

/**
 * Diálogo interactivo para editar una planta existente (Update)
 */
@Composable
fun EditarPlantaDialog(
    planta: PlantaEntity,
    onDismiss: () -> Unit,
    onConfirm: (PlantaEntity) -> Unit,
    ocupado: Boolean = false,
    error: String? = null
) {
    var nombre by rememberSaveable(planta.id) { mutableStateOf(planta.nombre) }
    var especie by rememberSaveable(planta.id) { mutableStateOf(planta.especie) }
    var diasRiego by rememberSaveable(planta.id) { mutableStateOf(planta.diasRiego.toString()) }
    var nivelLuz by rememberSaveable(planta.id) { mutableStateOf(planta.nivelLuz) }
    var intento by rememberSaveable(planta.id) { mutableStateOf(false) }
    val errorNombre = if (intento) PlantaRules.errorNombre(nombre) else null
    val errorRiego = if (intento) PlantaRules.errorRiego(diasRiego) else null
    val errorLuz = if (intento) PlantaRules.errorLuz(nivelLuz) else null
    AlertDialog(
        onDismissRequest = { if (!ocupado) onDismiss() },
        title = { Text("Editar Planta") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre (obligatorio)") },
                    enabled = !ocupado, isError = errorNombre != null, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("editar_nombre"))
                MensajeError(errorNombre)
                OutlinedTextField(value = especie, onValueChange = { especie = it }, label = { Text("Especie (opcional)") },
                    enabled = !ocupado, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = diasRiego, onValueChange = { diasRiego = it }, label = { Text("Días de riego (obligatorio)") },
                    enabled = !ocupado, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), isError = errorRiego != null,
                    singleLine = true, modifier = Modifier.fillMaxWidth().testTag("editar_dias"))
                MensajeError(errorRiego)
                OutlinedTextField(value = nivelLuz, onValueChange = { nivelLuz = it }, label = { Text("Nivel de luz (Alta, Media, Baja)") },
                    enabled = !ocupado, isError = errorLuz != null, singleLine = true, modifier = Modifier.fillMaxWidth())
                MensajeError(errorLuz)
                MensajeError(error)
            }
        },
        confirmButton = { Button(enabled = !ocupado, onClick = {
            intento = true
            val dias = diasRiego.trim().toIntOrNull()
            val luz = PlantaRules.normalizarLuz(nivelLuz)
            if (PlantaRules.errorNombre(nombre) == null && dias != null && dias > 0 && luz != null) {
                onConfirm(planta.copy(nombre = nombre.trim(), especie = especie.trim(), diasRiego = dias, nivelLuz = luz))
            }
        }) { Text(if (ocupado) "Guardando…" else "Guardar cambios") } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !ocupado) { Text("Cancelar") } }
    )
}
