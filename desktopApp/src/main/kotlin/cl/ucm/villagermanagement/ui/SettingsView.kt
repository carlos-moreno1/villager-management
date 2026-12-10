package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
 * cuentas con rango global `DEV`, la inspección de mundos/rangos por usuario y baneos globales.
 *
 * @param gestor Repositorio de datos y operaciones administrativas.
 * @param version Contador que fuerza la relectura del repositorio cuando cambian los datos.
 * @param cuenta Cuenta autenticada que consulta la configuración.
 * @param onBack Callback para volver a la pantalla principal.
 * @param onError Callback para propagar mensajes de error a la pantalla principal.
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
    var usuarioABanear by remember { mutableStateOf<UsuarioRegistro?>(null) }
    var motivoBaneo by remember { mutableStateOf("") }
    var errorBaneo by remember { mutableStateOf("") }
    var verHistorialGlobal by remember { mutableStateOf(false) }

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
        Text("Persistencia local: data/datos.tsv (relativo a la carpeta de ejecución)")

        if (cuenta.rango == "DEV") {
            HorizontalDivider()
            OutlinedButton(
                shape = MaterialTheme.shapes.small,
                onClick = { verHistorialGlobal = true }
            ) { Text("Ver historial global de baneos") }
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
                                        if (usuario.baneado) {
                                            try {
                                                gestor.desbanear(usuario.nickname)
                                                onError("")
                                            } catch (e: Exception) {
                                                onError(e.message ?: "Error")
                                            }
                                        } else {
                                            motivoBaneo = ""
                                            errorBaneo = ""
                                            usuarioABanear = usuario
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

    usuarioABanear?.let { objetivo ->
        AlertDialog(
            onDismissRequest = { usuarioABanear = null; errorBaneo = "" },
            title = { Text("Banear a ${objetivo.nickname}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Esta acción bloquea el inicio de sesión global de la cuenta.")
                    OutlinedTextField(
                        motivoBaneo,
                        { motivoBaneo = it },
                        label = { Text("Motivo (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (errorBaneo.isNotBlank()) Text(errorBaneo, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(
                    shape = MaterialTheme.shapes.small,
                    onClick = {
                        try {
                            gestor.banear(objetivo.nickname, cuenta.nickname, motivoBaneo)
                            onError("")
                            usuarioABanear = null
                            motivoBaneo = ""
                            errorBaneo = ""
                        } catch (e: Exception) {
                            errorBaneo = e.message ?: "No fue posible banear la cuenta."
                        }
                    }
                ) { Text("Banear") }
            },
            dismissButton = {
                TextButton(shape = MaterialTheme.shapes.small, onClick = { usuarioABanear = null; errorBaneo = "" }) { Text("Cancelar") }
            }
        )
    }

    if (verHistorialGlobal) {
        var filtroHistorial by remember { mutableStateOf("") }
        var pasoLimpieza by remember { mutableStateOf(0) }
        var errorHistorial by remember { mutableStateOf("") }
        val historial = remember(version) { gestor.historialBaneosGlobal() }
        val historialFiltrado = historial
            .filter { it.usuarioBaneado.contains(filtroHistorial.trim(), true) }
            .asReversed()
        AlertDialog(
            onDismissRequest = { verHistorialGlobal = false; pasoLimpieza = 0; errorHistorial = "" },
            title = {
                Text(
                    if (pasoLimpieza == 0) "Historial global de baneos"
                    else "Limpiar historial global"
                )
            },
            text = {
                when (pasoLimpieza) {
                    0 -> Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            filtroHistorial,
                            { filtroHistorial = it },
                            label = { Text("Buscar por nickname") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        if (historial.isEmpty()) {
                            Text("Todavía no se ha registrado ningún baneo global.")
                        } else if (historialFiltrado.isEmpty()) {
                            Text("No hay coincidencias con \"$filtroHistorial\".")
                        } else {
                            Column(
                                Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                historialFiltrado.forEach { registro ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                            Text(registro.usuarioBaneado, style = MaterialTheme.typography.titleSmall)
                                            Text("Motivo: ${registro.motivo}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        if (errorHistorial.isNotBlank()) {
                            Text(errorHistorial, color = MaterialTheme.colorScheme.error)
                        }
                        if (historial.isNotEmpty()) {
                            TextButton(
                                shape = MaterialTheme.shapes.small,
                                onClick = { pasoLimpieza = 1; errorHistorial = "" }
                            ) { Text("Limpiar historial (excepto baneos activos)") }
                        }
                    }
                    1 -> Text("Se eliminarán los registros históricos y se conservará únicamente el último registro de cada cuenta baneada. ¿Deseas continuar?")
                    else -> Text("Última confirmación: se limpiará el historial global conservando solo los baneos activos. Esta acción no se puede deshacer.")
                }
            },
            confirmButton = {
                when (pasoLimpieza) {
                    0 -> TextButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = { verHistorialGlobal = false }
                    ) { Text("Cerrar") }
                    1 -> TextButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = { pasoLimpieza = 2 }
                    ) { Text("Continuar") }
                    else -> TextButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = {
                            try {
                                gestor.limpiarHistorialBaneosGlobal()
                                onError("")
                                errorHistorial = ""
                            } catch (e: Exception) {
                                errorHistorial = e.message ?: "No fue posible limpiar el historial."
                            }
                            pasoLimpieza = 0
                            filtroHistorial = ""
                        }
                    ) { Text("Sí, eliminar") }
                }
            },
            dismissButton = {
                if (pasoLimpieza != 0) {
                    TextButton(shape = MaterialTheme.shapes.small, onClick = { pasoLimpieza = 0 }) { Text("Cancelar") }
                }
            }
        )
    }
}