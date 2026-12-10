package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.data.AldeanoRegistro
import cl.ucm.villagermanagement.models.villager.TipoProfesion

/**
 * Formulario de creación y edición de aldeanos. La profesión se elige desde un
 * desplegable y un Nitwit queda bloqueado en esa profesión por regla de dominio.
 *
 * @param registro Aldeano a editar, o `null` para crear uno nuevo.
 * @param onDismiss Callback para cerrar el diálogo.
 * @param onSave Callback con nombre, profesión y coordenadas X, Y y Z.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AldeanoDialog(
    registro: AldeanoRegistro?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Int) -> Unit
) {
    var nombre by remember(registro) { mutableStateOf(registro?.nombre ?: "") }
    var profesion by remember(registro) {
        mutableStateOf(TipoProfesion.buscarPorNombre(registro?.profesion ?: "NONE") ?: TipoProfesion.NONE)
    }
    var profesionMenuAbierto by remember { mutableStateOf(false) }
    var x by remember(registro) { mutableStateOf((registro?.x ?: 0).toString()) }
    var y by remember(registro) { mutableStateOf((registro?.y ?: 0).toString()) }
    var z by remember(registro) { mutableStateOf((registro?.z ?: 0).toString()) }
    var error by remember { mutableStateOf("") }
    // Un Nitwit no puede cambiar de profesión; se deja fija esa opción.
    val profesionesDisponibles = if (registro?.profesion == "NITWIT") listOf(TipoProfesion.NITWIT) else TipoProfesion.entries

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (registro == null) "Crear aldeano" else "Editar aldeano") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                ExposedDropdownMenuBox(
                    expanded = profesionMenuAbierto,
                    onExpandedChange = { if (profesionesDisponibles.size > 1) profesionMenuAbierto = it }
                ) {
                    OutlinedTextField(
                        value = etiquetaProfesion(profesion),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Profesión") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = profesionMenuAbierto) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = profesionMenuAbierto,
                        onDismissRequest = { profesionMenuAbierto = false }
                    ) {
                        profesionesDisponibles.forEach { tipo ->
                            DropdownMenuItem(
                                text = { Text(etiquetaProfesion(tipo)) },
                                onClick = { profesion = tipo; profesionMenuAbierto = false }
                            )
                        }
                    }
                }
                Text(
                    "NONE = cesante · NITWIT = no puede comerciar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(x, { x = it }, label = { Text("X") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(y, { y = it }, label = { Text("Y") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(z, { z = it }, label = { Text("Z") }, modifier = Modifier.weight(1f))
                }
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(
                shape = MaterialTheme.shapes.small,
                onClick = {
                    try {
                        onSave(nombre, profesion.name, x.toInt(), y.toInt(), z.toInt())
                    } catch (e: Exception) {
                        error = e.message ?: "Revisa nombre, profesión y coordenadas."
                    }
                }
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(shape = MaterialTheme.shapes.small, onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
