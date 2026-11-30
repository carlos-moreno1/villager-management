package cl.ucm.villagermanagement

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.ucm.villagermanagement.models.Mundo
import cl.ucm.villagermanagement.models.Singleplayer
import cl.ucm.villagermanagement.models.users.Usuario
import cl.ucm.villagermanagement.screens.*

@Composable
fun App() {
    val navController = rememberNavController()

    // Datos de ejemplo basados en tus modelos para visualizar el esqueleto
    val usuarioActual by remember { mutableStateOf(Usuario("Steve", "1234")) }
    val mundoActual by remember { mutableStateOf<Mundo?>(Singleplayer(owner = usuarioActual)) }

    NavHost(
        navController = navController,
        startDestination = "auth"
    ) {
        composable("auth") {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate("main")
                }
            )
        }

        composable("main") {
            MainNavigationLayout(
                usuario = usuarioActual,
                mundoActual = mundoActual
            )
        }
    }
}

@Composable
fun MainNavigationLayout(
    usuario: Usuario,
    mundoActual: Mundo?
) {
    val innerNavController = rememberNavController()
    var rutaActual by remember { mutableStateOf("home") }

    // Obtiene el rango del usuario en el mundo actual usando el método de Mundo
    val rangoTexto = mundoActual?.obtenerRangoUsuario(usuario)?.nombreVisible ?: "Sin rango"

    Scaffold { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. BARRA LATERAL IZQUIERDA
            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                NavigationRailItem(
                    selected = rutaActual == "home",
                    onClick = {
                        rutaActual = "home"
                        innerNavController.navigate("home")
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationRailItem(
                    selected = rutaActual == "worlds",
                    onClick = {
                        rutaActual = "worlds"
                        innerNavController.navigate("worlds")
                    },
                    icon = { Icon(Icons.Default.Public, contentDescription = "Worlds") },
                    label = { Text("Worlds") }
                )
                NavigationRailItem(
                    selected = rutaActual == "villagers",
                    onClick = {
                        rutaActual = "villagers"
                        innerNavController.navigate("villagers")
                    },
                    icon = { Icon(Icons.Default.Face, contentDescription = "Villagers") },
                    label = { Text("Villagers") }
                )
                NavigationRailItem(
                    selected = rutaActual == "settings",
                    onClick = {
                        rutaActual = "settings"
                        innerNavController.navigate("settings")
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }

            VerticalDivider()

            // 2. COLUMNA DERECHA: BARRA HORIZONTAL SUPERIOR + CONTENIDO DE PANTALLA
            Column(modifier = Modifier.fillMaxSize()) {
                // Barra superior separada en dos secciones
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sección izquierda (mayor longitud): Foto perfil + Nickname (Rango)
                    Row(
                        modifier = Modifier
                            .weight(0.7f)
                            .fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Foto de perfil"
                            )
                        }

                        Text(
                            text = "${usuario.nickname} ($rangoTexto)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    VerticalDivider(modifier = Modifier.height(36.dp))

                    // Sección derecha (proporción horizontal menor): Foto mundo + IP
                    Row(
                        modifier = Modifier
                            .weight(0.3f)
                            .fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = "Foto del mundo"
                            )
                        }

                        Text(
                            text = mundoActual?.ip ?: "Sin mundo",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                HorizontalDivider()

                // Área principal donde se cargan Home, Worlds, Villagers o Settings
                NavHost(
                    navController = innerNavController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("home") { HomeScreen() }
                    composable("worlds") { WorldsScreen() }
                    composable("villagers") { VillagersScreen() }
                    composable("settings") { SettingsScreen() }
                }
            }
        }
    }
}