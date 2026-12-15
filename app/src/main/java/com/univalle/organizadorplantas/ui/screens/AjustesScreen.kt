// Ubicación MVVM: app/src/main/java/com/univalle/organizadorplantas/ui/screens/AjustesScreen.kt
package com.univalle.organizadorplantas.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.univalle.organizadorplantas.notifications.RiegoNotificationHelper
import com.univalle.organizadorplantas.notifications.RiegoScheduler
import com.univalle.organizadorplantas.viewmodels.AuthViewModel
import com.univalle.organizadorplantas.viewmodels.ThemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    themeViewModel: ThemeViewModel,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel? = null
) {
    // Observa el estado del tema de forma reactiva con respecto al ciclo de vida
    val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()

    val recordatoriosActivos by themeViewModel.areWateringRemindersEnabled.collectAsStateWithLifecycle()
    val alertasClima by themeViewModel.areSeasonalTipsEnabled.collectAsStateWithLifecycle()
    val guardando by themeViewModel.guardando.collectAsStateWithLifecycle()
    val error by themeViewModel.error.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var tienePermisoNotificaciones by remember {
        mutableStateOf(RiegoNotificationHelper.tienePermiso(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        tienePermisoNotificaciones = concedido
        if (concedido) {
            RiegoScheduler.verificarAhora(context)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Ajustes", fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MensajeError(error)
            // Sección: Apariencia
            Text(
                text = "Apariencia",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            DarkThemePreferenceCard(
                isDarkTheme = isDarkTheme,
                enabled = !guardando,
                onThemeChanged = { enabled ->
                    themeViewModel.toggleDarkTheme(enabled)
                }
            )

            // Sección: Notificaciones
            Text(
                text = "Recordatorios en la aplicación",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PreferenciaConDescripcion(
                        titulo = "Recordatorios de riego",
                        descripcion = "Mostrar fechas en Alertas y enviar notificaciones cuando toque regar",
                        checked = recordatoriosActivos,
                        enabled = !guardando,
                        onCheckedChange = { enabled ->
                            themeViewModel.setWateringRemindersEnabled(enabled)
                            if (enabled) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !RiegoNotificationHelper.tienePermiso(context)
                                ) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    RiegoScheduler.verificarAhora(context)
                                }
                            }
                        }
                    )

                    if (recordatoriosActivos && !tienePermisoNotificaciones &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ) {
                        TextButton(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                        ) {
                            Text("Conceder permiso de notificaciones")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    PreferenciaConDescripcion(
                        titulo = "Consejos de clima",
                        descripcion = "Mostrar consejos de cuidado según el clima en Alertas",
                        checked = alertasClima,
                        enabled = !guardando,
                        onCheckedChange = themeViewModel::setSeasonalTipsEnabled
                    )
                }
            }

            // Sección: Acerca de la Aplicación
            Text(
                text = "Acerca de la Aplicación",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DatoAplicacion("Aplicación", "Floria")
                    DatoAplicacion("Versión", "1.0.0")
                    DatoAplicacion("Persistencia", "Room SQLite + DataStore")
                    DatoAplicacion("Institución", "Universidad del Valle")
                }
            }

            if (authViewModel != null) {
                val nombreUsuario by authViewModel.userName.collectAsStateWithLifecycle()
                val correoUsuario by authViewModel.userEmail.collectAsStateWithLifecycle()
                val cerrandoSesion by authViewModel.cargando.collectAsStateWithLifecycle()
                val errorAuth by authViewModel.error.collectAsStateWithLifecycle()
                var mostrarDialogoBorrarCuenta by rememberSaveable { mutableStateOf(false) }

                Text(
                    text = "Cuenta",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MensajeError(errorAuth)
                        if (nombreUsuario.isNotBlank()) {
                            DatoAplicacion("Usuario", nombreUsuario)
                        }
                        if (correoUsuario.isNotBlank()) {
                            DatoAplicacion("Correo", correoUsuario)
                        }
                        OutlinedButton(
                            onClick = { authViewModel.cerrarSesion() },
                            enabled = !cerrandoSesion,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar sesión")
                        }
                        TextButton(
                            onClick = {
                                authViewModel.limpiarError()
                                mostrarDialogoBorrarCuenta = true
                            },
                            enabled = !cerrandoSesion,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Borrar cuenta")
                        }
                    }
                }

                if (mostrarDialogoBorrarCuenta) {
                    AlertDialog(
                        onDismissRequest = { mostrarDialogoBorrarCuenta = false },
                        title = { Text("¿Borrar cuenta?") },
                        text = {
                            Text(
                                "Se eliminarán tus datos de acceso guardados y tendrás que crear una cuenta nueva para volver a ingresar. Esta acción no se puede deshacer."
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    mostrarDialogoBorrarCuenta = false
                                    authViewModel.borrarCuenta()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            ) {
                                Text("Borrar cuenta")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarDialogoBorrarCuenta = false }) {
                                Text("Cancelar")
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Componente reutilizable para cambiar el Modo Oscuro
 */
@Composable
fun DarkThemePreferenceCard(
    isDarkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        PreferenciaConDescripcion(
            titulo = "Modo Oscuro",
            descripcion = "Activa el tema oscuro para descansar la vista",
            checked = isDarkTheme,
            enabled = enabled,
            onCheckedChange = onThemeChanged,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
internal fun PreferenciaConDescripcion(
    titulo: String,
    descripcion: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                value = checked, enabled = enabled, role = Role.Switch,
                onValueChange = onCheckedChange
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(titulo, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        Text(descripcion, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun DatoAplicacion(titulo: String, valor: String) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(titulo, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}
