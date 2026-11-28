package cl.ucm.villagermanagement.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    var esRegistro by remember { mutableStateOf(false) }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título centrado en la parte superior
            Text(
                text = "Minecraft Villager Manager",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )

            // Contenedor centrado para el espacio genérico de Login / Register
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(380.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (esRegistro) "Register" else "Login",
                        style = MaterialTheme.typography.titleLarge
                    )

                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { nickname = it },
                        label = { Text("Nickname") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onAuthSuccess() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (esRegistro) "Crear cuenta" else "Ingresar")
                    }

                    TextButton(
                        onClick = { esRegistro = !esRegistro }
                    ) {
                        Text(
                            if (esRegistro) "¿Ya tienes cuenta? Inicia sesión"
                            else "¿No tienes cuenta? Regístrate"
                        )
                    }
                }
            }
        }
    }
}