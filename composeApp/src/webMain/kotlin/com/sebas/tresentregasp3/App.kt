package com.sebas.tresentregasp3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sebas.tresentregasp3.ui.theme.AppTheme
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.browser.window

// Storage Keys
private const val KEY_FENCERS = "esgrima_fencers"
private const val KEY_POULES = "esgrima_poules"
private const val KEY_REFEREES = "esgrima_referees"

enum class Screen {
    LOGIN,
    FENCER_MANAGEMENT,
    REFEREE_MANAGEMENT,
    POULES,
    RESULTS
}

@Composable
fun App() {
    var currentScreen by remember { mutableStateOf(Screen.LOGIN) }
    
    // Global State
    var fencers by remember { mutableStateOf(listOf<Fencer>()) }
    var poules by remember { mutableStateOf(listOf<Poule>()) }
    var referees by remember { mutableStateOf(listOf<Referee>()) }

    // Load data on startup
    LaunchedEffect(Unit) {
        try {
            window.localStorage.getItem(KEY_FENCERS)?.let {
                fencers = Json.decodeFromString<List<Fencer>>(it)
            }
            window.localStorage.getItem(KEY_POULES)?.let {
                poules = Json.decodeFromString<List<Poule>>(it)
            }
            window.localStorage.getItem(KEY_REFEREES)?.let {
                referees = Json.decodeFromString<List<Referee>>(it)
            }
        } catch (e: Exception) {
            println("Error loading data: ${e.message}")
        }
    }

    // Save data when it changes
    LaunchedEffect(fencers) {
        window.localStorage.setItem(KEY_FENCERS, Json.encodeToString(fencers))
    }
    LaunchedEffect(poules) {
        window.localStorage.setItem(KEY_POULES, Json.encodeToString(poules))
    }
    LaunchedEffect(referees) {
        window.localStorage.setItem(KEY_REFEREES, Json.encodeToString(referees))
    }

    AppTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (currentScreen == Screen.LOGIN) {
                LoginScreen(onLoginSuccess = { currentScreen = Screen.FENCER_MANAGEMENT })
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Sidebar Navigation for Web/PC layout
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp, vertical = 16.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        header = {
                            Text(
                                "Esgrima",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 32.dp)
                            )
                        }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                NavigationRailItem(
                                    selected = currentScreen == Screen.FENCER_MANAGEMENT,
                                    onClick = { currentScreen = Screen.FENCER_MANAGEMENT },
                                    icon = { Icon(Icons.Default.Person, contentDescription = "Tiradores") },
                                    label = { Text("Tiradores") },
                                    alwaysShowLabel = false
                                )
                                NavigationRailItem(
                                    selected = currentScreen == Screen.REFEREE_MANAGEMENT,
                                    onClick = { currentScreen = Screen.REFEREE_MANAGEMENT },
                                    icon = { Icon(Icons.Default.Star, contentDescription = "Árbitros") },
                                    label = { Text("Árbitros") },
                                    alwaysShowLabel = false
                                )
                                NavigationRailItem(
                                    selected = currentScreen == Screen.POULES,
                                    onClick = { currentScreen = Screen.POULES },
                                    icon = { Icon(Icons.Default.AccountBox, contentDescription = "Poules") },
                                    label = { Text("Poules") },
                                    alwaysShowLabel = false
                                )
                                NavigationRailItem(
                                    selected = currentScreen == Screen.RESULTS,
                                    onClick = { currentScreen = Screen.RESULTS },
                                    icon = { Icon(Icons.Default.Edit, contentDescription = "Resultados") },
                                    label = { Text("Resultados") },
                                    alwaysShowLabel = false
                                )
                            }
                            
                            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                                NavigationRailItem(
                                    selected = false,
                                    onClick = { currentScreen = Screen.LOGIN },
                                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión") },
                                    label = { Text("Salir") },
                                    alwaysShowLabel = false,
                                    colors = NavigationRailItemDefaults.colors(
                                        unselectedIconColor = MaterialTheme.colorScheme.error,
                                        unselectedTextColor = MaterialTheme.colorScheme.error
                                    )
                                )
                            }
                        }
                    }

                    // Main Content Area
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = Color.Transparent,
                            tonalElevation = 2.dp
                        ) {
                            Box(modifier = Modifier.padding(24.dp)) {
                                when (currentScreen) {
                                    Screen.FENCER_MANAGEMENT -> FencerManagementScreen(
                                        fencers = fencers,
                                        onFencersChange = { fencers = it }
                                    )
                                    Screen.REFEREE_MANAGEMENT -> RefereeManagementScreen()
                                    Screen.POULES -> PouleScreen(
                                        poules = poules,
                                        onPoulesChange = { poules = it },
                                        availableFencers = fencers
                                    )
                                    Screen.RESULTS -> ResultEntryScreen(
                                        poules = poules
                                    )
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
