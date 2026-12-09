package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.data.GestorDatos
import cl.ucm.villagermanagement.data.UsuarioRegistro

/**
 * Vista de configuración de la cuenta. Expone la ruta de persistencia y, para
 * administradores, la gestión global de rangos y baneos de usuarios.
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
    var nickname by remember { mutableStateOf("") }
    var rango by remember { mutableStateOf("PRO") }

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
        Text("Cuenta: ${cuenta.nickname}")
        Text("Persistencia local: ~/.villager-management/datos.tsv")
        if (cuenta.rango == "ADMIN") {
            HorizontalDivider()
            Text("Administración de usuarios", style = MaterialTheme.typography.titleLarge)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    nickname,
                    { nickname = it },
                    label = { Text("Usuario") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    rango,
                    { rango = it },
                    label = { Text("NOOB / PRO / ADMIN") },
                    modifier = Modifier.width(160.dp)
                )
                Button(
                    onClick = {
                        try {
                            gestor.cambiarRango(nickname, rango.uppercase())
                            nickname = ""
                            onError("")
                        } catch (e: Exception) {
                            onError(e.message ?: "Error")
                        }
                    },
                    shape = MaterialTheme.shapes.small
                ) { Text("Cambiar rango") }
            }
            usuarios.forEach { usuario ->
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${usuario.nickname} · ${usuario.rango}${if (usuario.baneado) " · BANEADO" else ""}")
                    TextButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = {
                            try {
                                if (usuario.baneado) gestor.desbanear(usuario.nickname) else gestor.banear(usuario.nickname)
                                onError("")
                            } catch (e: Exception) {
                                onError(e.message ?: "Error")
                            }
                        }
                    ) { Text(if (usuario.baneado) "Desbanear" else "Banear") }
                }
            }
        } else {
            Text("La administración de usuarios está disponible para cuentas ADMIN.")
        }
    }
}
