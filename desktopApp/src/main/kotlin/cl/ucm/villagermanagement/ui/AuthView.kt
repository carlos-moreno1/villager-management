package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.data.GestorDatos
import cl.ucm.villagermanagement.data.ResultadoLogin
import cl.ucm.villagermanagement.data.UsuarioRegistro

/**
 * Pantalla de autenticación. Permite iniciar sesión o registrar una cuenta,
 * alternar el tema y mostrar u ocultar la contraseña sin salir de la vista.
 *
 * @param gestor Repositorio de datos y autenticación.
 * @param modoOscuro Indica si el tema oscuro está activo.
 * @param onToggleTema Callback para alternar el tema.
 * @param onLogin Callback invocado con la cuenta autenticada.
 */
@Composable
internal fun AuthView(
    gestor: GestorDatos,
    modoOscuro: Boolean,
    onToggleTema: () -> Unit,
    onLogin: (UsuarioRegistro) -> Unit
) {
    var registro by remember { mutableStateOf(false) }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mostrarPassword by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf(gestor.errorCarga.orEmpty()) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        IconButton(
            onClick = onToggleTema,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
        ) {
            Icon(
                imageVector = if (modoOscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (modoOscuro) "Cambiar a tema claro" else "Cambiar a tema oscuro"
            )
        }
        Card(Modifier.width(420.dp)) {
            Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Villager Management", style = MaterialTheme.typography.headlineMedium)
                Text(if (registro) "Crear cuenta" else "Iniciar sesión", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    nickname,
                    { nickname = it },
                    label = { Text("Nombre de usuario") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { mostrarPassword = !mostrarPassword }, shape = MaterialTheme.shapes.small) {
                            Icon(
                                imageVector = if (mostrarPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (mostrarPassword) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (mensajeError.isNotBlank()) Text(mensajeError, color = MaterialTheme.colorScheme.error)
                Button(
                    onClick = {
                        try {
                            val user = if (registro) {
                                gestor.registrar(nickname, password)
                            } else {
                                when (val resultado = gestor.autenticar(nickname, password)) {
                                    is ResultadoLogin.Exito -> resultado.usuario
                                    is ResultadoLogin.Baneado -> throw IllegalArgumentException(
                                        buildString {
                                            append("Tu cuenta está baneada. ")
                                            if (!resultado.motivo.isNullOrBlank()) append("Motivo: ${resultado.motivo}.")
                                            else append("No hay un motivo registrado para este baneo.")
                                        }
                                    )
                                    ResultadoLogin.CredencialesInvalidas ->
                                        throw IllegalArgumentException("Usuario o contraseña incorrectos.")
                                }
                            }
                            onLogin(user)
                            mensajeError = ""
                        } catch (e: Exception) {
                            mensajeError = e.message ?: "No fue posible autenticar."
                        }
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (registro) "Registrarse" else "Ingresar") }
                TextButton(
                    shape = MaterialTheme.shapes.small,
                    onClick = { registro = !registro; mensajeError = "" },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(if (registro) "Ya tengo una cuenta" else "Crear una cuenta")
                }
                Text(
                    "Las cuentas nuevas se crean con rango Noob. El rango local se asigna por mundo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
