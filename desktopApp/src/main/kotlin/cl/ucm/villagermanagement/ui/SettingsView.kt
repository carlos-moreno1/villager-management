package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.data.GestorDatos
import cl.ucm.villagermanagement.data.UsuarioRegistro

/**
 * Vista de configuración de la cuenta. Expone la ruta de persistencia y, para
 * cuentas con rango global `DEV`, la inspección de mundos/rangos por usuario y baneos globales.
 */
@Composable
internal fun SettingsView(
    gestor: GestorDatos,
    version: Int,
    cuenta: UsuarioRegistro,
    onBack: () -> Unit,
    onError: (String) -> Unit
) {
    val usuarios = remember(version) { gestor.listarUsuarios() }
    var usuarioInspeccionado by remember { mutableStateOf<UsuarioRegistro?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineSmall)
            TextButton(shape = MaterialTheme.shapes.small, onClick = onBack) { Text("Volver") }
        }
        Text("Cuenta: ${cuenta.nickname}${if (cuenta.rango == "DEV") " · Dev" else ""}")
        Text("Persistencia local: ~/.villager-management/datos.tsv")

        if (cuenta.rango == "DEV") {
            HorizontalDivider()
            Text("Usuarios registrados en el sistema", style = MaterialTheme.typography.titleLarge)
            usuarios.forEach { usuario ->
                val membresias = remember(version, usuario.nickname) {
                    gestor.obtenerMundosDeUsuario(usuario.nickname)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            val etiquetaEstado = buildString {
                                append(usuario.nickname)
                                if (usuario.rango == "DEV") append(" · Dev")
                                if (usuario.baneado) append(" · BANEADO")
                            }
                            Text(etiquetaEstado, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${membresias.size} mundo(s) asociado(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                shape = MaterialTheme.shapes.small,
                                onClick = { usuarioInspeccionado = usuario }
                            ) {
                                Text("Ver mundos")
                            }
                            if (usuario.rango != "DEV") {
                                TextButton(
                                    shape = MaterialTheme.shapes.small,
                                    onClick = {
                                        try {
                                            if (usuario.baneado) gestor.desbanear(usuario.nickname)
                                            else gestor.banear(usuario.nickname)
                                            onError("")
                                        } catch (e: Exception) {
                                            onError(e.message ?: "Error")
                                        }
                                    }
                                ) {
                                    Text(if (usuario.baneado) "Desbanear" else "Banear")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    usuarioInspeccionado?.let { seleccionado ->
        val mundosUsuario = remember(version, seleccionado.nickname) {
            gestor.obtenerMundosDeUsuario(seleccionado.nickname)
        }
        AlertDialog(
            onDismissRequest = { usuarioInspeccionado = null },
            title = { Text("Mundos de ${seleccionado.nickname}") },
            text = {
                if (mundosUsuario.isEmpty()) {
                    Text("Este usuario aún no pertenece ni es propietario de ningún mundo.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Mundo", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            Text("Tipo", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.7f))
                            Text("Rango", style = MaterialTheme.typography.labelLarge)
                        }
                        HorizontalDivider()
                        mundosUsuario.forEach { m ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(m.nombreMundo, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(m.tipo, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.7f))
                                Text(m.rango, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    shape = MaterialTheme.shapes.small,
                    onClick = { usuarioInspeccionado = null }
                ) { Text("Cerrar") }
            }
        )
    }
}