package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.data.MundoRegistro

/**
 * Formulario de creación y edición de mundos. La modalidad se selecciona con
 * chips y las validaciones definitivas se aplican en [cl.ucm.villagermanagement.data.GestorDatos].
 *
 * @param registro Mundo a editar, o `null` para crear uno nuevo.
 * @param onDismiss Callback para cerrar el diálogo.
 * @param onSave Callback con nombre, IP y modalidad; las validaciones pueden lanzar excepciones.
 */
@Composable
internal fun MundoDialog(
    registro: MundoRegistro?,
    onDismiss: () -> Unit,
    onSave: (String?, String, String) -> Unit
) {
    var nombre by remember(registro) { mutableStateOf(registro?.nombre ?: "") }
    var ip by remember(registro) { mutableStateOf(registro?.ip ?: "localhost") }
    var tipo by remember(registro) { mutableStateOf(registro?.tipo ?: "Singleplayer") }
    var error by remember(registro) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (registro == null) "Crear mundo" else "Editar mundo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        tipo == "Singleplayer",
                        { tipo = "Singleplayer" },
                        label = { Text("Singleplayer") },
                        shape = MaterialTheme.shapes.small
                    )
                    FilterChip(
                        tipo == "Multiplayer",
                        { tipo = "Multiplayer" },
                        label = { Text("Multiplayer") },
                        shape = MaterialTheme.shapes.small
                    )
                }
                OutlinedTextField(
                    nombre,
                    { nombre = it },
                    label = { Text(if (tipo == "Singleplayer") "Nombre (obligatorio)" else "Nombre (opcional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    ip,
                    { ip = it },
                    label = { Text(if (tipo == "Singleplayer") "IP (opcional; localhost por defecto)" else "IP (obligatoria)") },
                    singleLine = true
                )
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(
                shape = MaterialTheme.shapes.small,
                onClick = {
                    try {
                        onSave(nombre.ifBlank { null }, if (tipo == "Singleplayer") ip.ifBlank { "localhost" } else ip, tipo)
                        error = ""
                    } catch (e: Exception) {
                        error = e.message ?: "No fue posible guardar el mundo."
                    }
                }
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(shape = MaterialTheme.shapes.small, onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
