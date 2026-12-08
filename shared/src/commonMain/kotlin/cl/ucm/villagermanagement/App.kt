package cl.ucm.villagermanagement

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import cl.ucm.villagermanagement.models.user.GestorUsuarios
import cl.ucm.villagermanagement.models.user.Usuario
import cl.ucm.villagermanagement.screens.*

@Composable
fun App() {
    val navController = rememberNavController()
    val gestorUsuarios = remember { GestorUsuarios() }

    // Usuario autenticado y mundo activo. Ambos son null hasta que se inicia sesión.
    var usuarioActual by remember { mutableStateOf<Usuario?>(null) }
    var mundoActual by remember { mutableStateOf<Mundo?>(null) }

    NavHost(
        navController = navController,
        startDestination = "auth"
    ) {
        composable("auth") {
            AuthScreen(
                gestorUsuarios = gestorUsuarios,
                onAuthSuccess = { usuario ->
                    usuarioActual = usuario
                    mundoActual = Singleplayer(owner = usuario)
                    navController.navigate("main") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            val usuario = usuarioActual
            val mundo = mundoActual
            if (usuario != null && mundo != null) {
                MainNavigationLayout(
                    usuario = usuario,
                    mundoActual = mundo,
                    onLogout = {
                        navController.navigate("auth") {
                            popUpTo("main") { inclusive = true }
                        }
                        usuarioActual = null
                        mundoActual = null
                    }
                )
            }
        }
    }
}

@Composable
fun MainNavigationLayout(
    usuario: Usuario,
    mundoActual: Mundo?,
    onLogout: () -> Unit
) {
    val innerNavController = rememberNavController()
    var rutaActual by remember { mutableStateOf("home") }

    // Obtiene el rango del usuario en el mundo actual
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
                    selected = rutaActual == "villager",
                    onClick = {
                        rutaActual = "villager"
                        innerNavController.navigate("villager")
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

            // BARRA HORIZONTAL SUPERIOR + CONTENIDO DE PANTALLA
            Column(modifier = Modifier.fillMaxSize()) {
                // Barra superior
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sección izquierda: Foto perfil + Nickname (Rango)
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

                    // Sección derecha: Foto mundo + IP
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

                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }

                HorizontalDivider()

                NavHost(
                    navController = innerNavController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("home") { HomeScreen() }
                    composable("worlds") { WorldsScreen() }
                    composable("villager") { VillagersScreen() }
                    composable("settings") { SettingsScreen() }
                }
            }
        }
    }
}