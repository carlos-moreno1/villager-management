package cl.ucm.villagermanagement.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.models.user.GestorUsuarios
import cl.ucm.villagermanagement.models.user.ResultadoCuenta
import cl.ucm.villagermanagement.models.user.Usuario

/**
 * Pantalla de inicio de sesión y registro.
 *
 * Valida las credenciales con [GestorUsuarios] y, si la operación es exitosa,
 * entrega el [Usuario] autenticado mediante [onAuthSuccess].
 */
@Composable
fun AuthScreen(
    gestorUsuarios: GestorUsuarios,
    onAuthSuccess: (Usuario) -> Unit
) {
    var esRegistro by remember { mutableStateOf(false) }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    fun enviar() {
        val resultado = if (esRegistro) {
            gestorUsuarios.registrar(nickname, password, confirmarPassword)
        } else {
            gestorUsuarios.iniciarSesion(nickname, password)
        }

        when (resultado) {
            is ResultadoCuenta.Exito -> onAuthSuccess(resultado.usuario)
            is ResultadoCuenta.Error -> mensajeError = resultado.mensaje
        }
    }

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
                        text = if (esRegistro) "Registro" else "Iniciar sesión",
                        style = MaterialTheme.typography.titleLarge
                    )

                    OutlinedTextField(
                        value = nickname,
                        onValueChange = {
                            nickname = it
                            mensajeError = null
                        },
                        label = { Text("Nickname") },
                        singleLine = true,
                        isError = mensajeError != null,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            mensajeError = null
                        },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        isError = mensajeError != null,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (esRegistro) {
                        OutlinedTextField(
                            value = confirmarPassword,
                            onValueChange = {
                                confirmarPassword = it
                                mensajeError = null
                            },
                            label = { Text("Confirmar contraseña") },
                            singleLine = true,
                            isError = mensajeError != null,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    mensajeError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = { enviar() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (esRegistro) "Crear cuenta" else "Ingresar")
                    }

                    TextButton(
                        onClick = {
                            esRegistro = !esRegistro
                            mensajeError = null
                            password = ""
                            confirmarPassword = ""
                        }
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
