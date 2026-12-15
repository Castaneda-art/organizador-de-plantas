package com.univalle.organizadorplantas.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Snackbar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.univalle.organizadorplantas.data.local.datastore.UserPreferencesRepository
import com.univalle.organizadorplantas.data.local.room.AppDatabase
import com.univalle.organizadorplantas.data.repository.PlantaRepository
import com.univalle.organizadorplantas.notifications.RiegoScheduler
import com.univalle.organizadorplantas.ui.screens.*
import com.univalle.organizadorplantas.viewmodels.AuthViewModel
import com.univalle.organizadorplantas.viewmodels.PlantaViewModel
import com.univalle.organizadorplantas.viewmodels.ThemeViewModel

@Composable
fun MainScreen(
    themeViewModel: ThemeViewModel? = null,
    plantaRepository: PlantaRepository? = null,
    authViewModel: AuthViewModel? = null
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Inyección de dependencias
    val context = LocalContext.current
    val repository = remember(plantaRepository, context) { plantaRepository ?: PlantaRepository(AppDatabase.getDatabase(context).plantaDao()) }
    val factory = remember(repository) { PlantaViewModel.Factory(repository) }
    val plantaViewModel: PlantaViewModel = viewModel(factory = factory)

    val preferencesRepository = remember(context) { UserPreferencesRepository(context.applicationContext) }

    // Instancia de ThemeViewModel para Ajustes si no viene inyectada
    val actualThemeViewModel: ThemeViewModel = themeViewModel ?: viewModel(
        factory = ThemeViewModel.Factory(preferencesRepository)
    )
    val actualAuthViewModel: AuthViewModel = authViewModel ?: viewModel(
        factory = AuthViewModel.Factory(preferencesRepository)
    )
    val isLoggedIn by actualAuthViewModel.isLoggedIn.collectAsStateWithLifecycle()

    when (isLoggedIn) {
        null -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }
        false -> {
            LoginScreen(authViewModel = actualAuthViewModel)
            return
        }
        true -> Unit
    }

    val ocupado by plantaViewModel.ocupado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(plantaViewModel) {
        plantaViewModel.mensajes.collectLatest { snackbar.showSnackbar(it) }
    }
    val recordatorios by actualThemeViewModel.areWateringRemindersEnabled.collectAsStateWithLifecycle()
    val consejos by actualThemeViewModel.areSeasonalTipsEnabled.collectAsStateWithLifecycle()

    LaunchedEffect(recordatorios) {
        RiegoScheduler.sincronizar(context, recordatorios)
    }

    // Rutas que muestran la barra inferior de navegación
    val rutasConBottomBar = listOf(
        Rutas.Dashboard.ruta,
        Rutas.Alertas.ruta,
        Rutas.AnadirPlanta.ruta,
        Rutas.Diagnostico.ruta,
        Rutas.Ajustes.ruta
    )

    val showBottomBar = currentRoute in rutasConBottomBar

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Jardín") },
                        enabled = !ocupado,
                        selected = currentRoute == Rutas.Dashboard.ruta,
                        onClick = {
                            navController.navigate(Rutas.Dashboard.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                        label = { Text("Alertas") },
                        enabled = !ocupado,
                        selected = currentRoute == Rutas.Alertas.ruta,
                        onClick = {
                            navController.navigate(Rutas.Alertas.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        label = { Text("Añadir") },
                        enabled = !ocupado,
                        selected = currentRoute == Rutas.AnadirPlanta.ruta,
                        onClick = {
                            navController.navigate(Rutas.AnadirPlanta.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Build, contentDescription = null) },
                        label = { Text("Salud") },
                        enabled = !ocupado,
                        selected = currentRoute == Rutas.Diagnostico.ruta,
                        onClick = {
                            navController.navigate(Rutas.Diagnostico.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Ajustes") },
                        enabled = !ocupado,
                        selected = currentRoute == Rutas.Ajustes.ruta,
                        onClick = {
                            navController.navigate(Rutas.Ajustes.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.Dashboard.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Rutas.Dashboard.ruta) {
                DashboardScreen(
                    navController = navController,
                    viewModel = plantaViewModel
                )
            }

            composable(Rutas.AnadirPlanta.ruta) {
                AnadirPlantaScreen(
                    navController = navController,
                    viewModel = plantaViewModel
                )
            }

            composable(Rutas.Alertas.ruta) {
                AlertasScreen(
                    navController = navController,
                    viewModel = plantaViewModel,
                    mostrarRecordatorios = recordatorios,
                    mostrarConsejos = consejos
                )
            }

            composable(Rutas.Diagnostico.ruta) {
                DiagnosticoScreen(navController = navController)
            }

            composable(Rutas.Ajustes.ruta) {
                AjustesScreen(
                    themeViewModel = actualThemeViewModel,
                    authViewModel = actualAuthViewModel
                )
            }

            composable(
                route = Rutas.DetallePlanta.ruta,
                arguments = listOf(navArgument("plantaId") { type = NavType.IntType })
            ) { backStackEntry ->
                val plantaId = backStackEntry.arguments?.getInt("plantaId") ?: 0
                DetallePlantaScreen(
                    plantaId = plantaId,
                    navController = navController,
                    viewModel = plantaViewModel
                )
            }
        }
    }
}
