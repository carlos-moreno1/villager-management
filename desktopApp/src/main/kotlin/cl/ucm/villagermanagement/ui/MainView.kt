package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.data.AldeanoRegistro
import cl.ucm.villagermanagement.data.GestorDatos
import cl.ucm.villagermanagement.data.MundoRegistro
import cl.ucm.villagermanagement.data.UsuarioRegistro
import cl.ucm.villagermanagement.models.villager.TipoProfesion

/**
 * Pantalla principal de administración. Compone la barra superior, la lista de
 * mundos, el panel de aldeanos y los diálogos de creación, edición y tradeos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainView(
    gestor: GestorDatos,
    version: Int,
    cuenta: UsuarioRegistro,
    modoOscuro: Boolean,
    onToggleTema: () -> Unit,
    onLogout: () -> Unit
) {
    val esDev = cuenta.rango == "DEV"
    val todosLosMundos = remember(version) { gestor.listar() }
    val mundos = todosLosMundos.filter { mundo ->
        esDev || mundo.propietario.equals(cuenta.nickname, true) || mundo.miembros.entries.any {
            it.key.equals(cuenta.nickname, true) && it.value != "BANEADO"
        }
    }
    var mundoId by remember { mutableStateOf<Int?>(mundos.firstOrNull()?.id) }
    var menuUsuario by remember { mutableStateOf(false) }
    var ajustes by remember { mutableStateOf(false) }
    var mundoDialog by remember { mutableStateOf(false) }
    var aldeanoDialog by remember { mutableStateOf(false) }
    var tradeDialog by remember { mutableStateOf(false) }
    var mundoEdit by remember { mutableStateOf<MundoRegistro?>(null) }
    var aldeanoEdit by remember { mutableStateOf<AldeanoRegistro?>(null) }
    var aldeanoTrade by remember { mutableStateOf<AldeanoRegistro?>(null) }
    var error by remember { mutableStateOf(gestor.errorCarga.orEmpty()) }
    var queryMundo by remember { mutableStateOf("") }
    var queryAldeano by remember { mutableStateOf("") }
    var queryTrade by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf<(() -> Unit)?>(null) }

    val mundo = mundos.firstOrNull { it.id == mundoId }
    // En cada mundo se mantiene su rango local; en la barra superior de Notch siempre se muestra "Dev".
    val rangoEnMundo = mundo?.miembros?.entries?.firstOrNull { it.key.equals(cuenta.nickname, true) }?.value
    val etiquetaRangoUsuario = rangoEnMundo ?: "Sin rango"
    val etiquetaBarraSuperior = if (esDev && cuenta.nickname.equals("Notch", ignoreCase = true)) {
        "Dev"
    } else {
        etiquetaRangoUsuario
    }
    val puedeAdministrar = esDev || rangoEnMundo == "OWNER" || rangoEnMundo == "PRO" || rangoEnMundo == "ADMIN"
    val puedeAdministrarMundo = esDev || rangoEnMundo == "OWNER" || rangoEnMundo == "ADMIN"

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Villager Management", style = MaterialTheme.typography.headlineMedium)
                Text("Administración de mundos, aldeanos y tradeos", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleTema, shape = MaterialTheme.shapes.small) {
                    Icon(
                        imageVector = if (modoOscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (modoOscuro) "Cambiar a tema claro" else "Cambiar a tema oscuro"
                    )
                }
                Box {
                    TextButton(shape = MaterialTheme.shapes.small, onClick = { menuUsuario = true }) {
                        Icon(Icons.Default.Person, contentDescription = "Cuenta")
                        Spacer(Modifier.width(8.dp))
                        Text("${cuenta.nickname} · $etiquetaBarraSuperior")
                    }
                    DropdownMenu(expanded = menuUsuario, onDismissRequest = { menuUsuario = false }) {
                        DropdownMenuItem(text = { Text("Settings") }, onClick = { ajustes = true; menuUsuario = false })
                        DropdownMenuItem(text = { Text("Cerrar sesión") }, onClick = { menuUsuario = false; onLogout() })
                    }
                }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        if (ajustes) {
            SettingsView(gestor, version, cuenta, onBack = { ajustes = false }, onError = { error = it })
        } else {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(0.38f).fillMaxHeight()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mundos", style = MaterialTheme.typography.titleLarge)
                        Button(
                            onClick = { mundoEdit = null; mundoDialog = true },
                            shape = MaterialTheme.shapes.small
                        ) { Text("+ Mundo") }
                    }
                    OutlinedTextField(
                        queryMundo,
                        { queryMundo = it },
                        label = { Text("Buscar mundo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        items(
                            mundos.filter { (it.nombre ?: "").contains(queryMundo, true) || it.ip.contains(queryMundo, true) },
                            key = { it.id }
                        ) { item ->
                            Card(
                                onClick = { mundoId = item.id },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.id == mundoId) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text(item.nombre ?: item.ip, style = MaterialTheme.typography.titleMedium)
                                    Text("${item.tipo} · ${item.ip}")
                                    Text(
                                        "${item.aldeanos.size} aldeanos · ${item.miembros.size} usuarios",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (esDev || item.propietario.equals(cuenta.nickname, true)) Row {
                                        TextButton(
                                            shape = MaterialTheme.shapes.small,
                                            onClick = { mundoEdit = item; mundoDialog = true }
                                        ) { Text("Editar") }
                                        TextButton(
                                            shape = MaterialTheme.shapes.small,
                                            onClick = {
                                                confirmar = {
                                                    gestor.eliminarMundo(item.id)
                                                    if (mundoId == item.id) mundoId = null
                                                }
                                            }
                                        ) { Text("Eliminar") }
                                    }
                                }
                            }
                        }
                    }
                }
                VerticalDivider()
                Column(Modifier.weight(0.62f).fillMaxHeight()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Aldeanos", style = MaterialTheme.typography.titleLarge)
                        if (puedeAdministrar && mundo != null) {
                            Button(
                                onClick = { aldeanoEdit = null; aldeanoDialog = true },
                                shape = MaterialTheme.shapes.small
                            ) { Text("+ Aldeano") }
                        }
                    }
                    if (mundo == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Selecciona un mundo para administrar su contenido.")
                        }
                    } else {
                        val detalleRolMundo = if (mundo.tipo == "Singleplayer") {
                            "Creado por: ${mundo.propietario}"
                        } else {
                            "Tu rango: $etiquetaRangoUsuario"
                        }
                        Text(
                            "${mundo.nombre ?: mundo.ip} · ${mundo.tipo} · $detalleRolMundo",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (mundo.tipo == "Multiplayer" && puedeAdministrarMundo) {
                            var miembroInput by remember(mundo.id) { mutableStateOf("") }
                            var rangoInput by remember(mundo.id) { mutableStateOf("NOOB") }
                            var rangoMenuAbierto by remember(mundo.id) { mutableStateOf(false) }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    miembroInput,
                                    { miembroInput = it },
                                    label = { Text("Agregar usuario") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                ExposedDropdownMenuBox(
                                    expanded = rangoMenuAbierto,
                                    onExpandedChange = { rangoMenuAbierto = it },
                                    modifier = Modifier.width(130.dp)
                                ) {
                                    OutlinedTextField(
                                        value = rangoInput,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Rango") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rangoMenuAbierto) },
                                        modifier = Modifier.fillMaxWidth()
                                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = rangoMenuAbierto,
                                        onDismissRequest = { rangoMenuAbierto = false }
                                    ) {
                                        listOf("NOOB", "PRO", "ADMIN").forEach { rango ->
                                            DropdownMenuItem(
                                                text = { Text(rango) },
                                                onClick = { rangoInput = rango; rangoMenuAbierto = false }
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        try {
                                            gestor.agregarMiembro(mundo.id, miembroInput, rangoInput.uppercase())
                                            miembroInput = ""
                                            error = ""
                                        } catch (e: Exception) {
                                            error = e.message ?: "No se pudo agregar el usuario."
                                        }
                                    },
                                    shape = MaterialTheme.shapes.small
                                ) { Text("Agregar") }
                            }
                            mundo.miembros.entries.forEach { miembro ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${miembro.key} · ${miembro.value}", style = MaterialTheme.typography.bodySmall)
                                    if (puedeAdministrarMundo && !miembro.key.equals(mundo.propietario, true)) {
                                        if (miembro.value == "BANEADO") {
                                            TextButton(
                                                shape = MaterialTheme.shapes.small,
                                                onClick = {
                                                    try {
                                                        gestor.desbanearMiembro(mundo.id, miembro.key)
                                                        error = ""
                                                    } catch (e: Exception) {
                                                        error = e.message ?: "Error"
                                                    }
                                                }
                                            ) { Text("Desbanear") }
                                        } else {
                                            TextButton(
                                                shape = MaterialTheme.shapes.small,
                                                onClick = {
                                                    try {
                                                        gestor.banearMiembro(mundo.id, miembro.key)
                                                        error = ""
                                                    } catch (e: Exception) {
                                                        error = e.message ?: "Error"
                                                    }
                                                }
                                            ) { Text("Banear") }
                                            Box {
                                                var menuRango by remember(mundo.id, miembro.key) { mutableStateOf(false) }
                                                TextButton(
                                                    shape = MaterialTheme.shapes.small,
                                                    onClick = { menuRango = true }
                                                ) { Text("Cambiar rango") }
                                                DropdownMenu(
                                                    expanded = menuRango,
                                                    onDismissRequest = { menuRango = false }
                                                ) {
                                                    listOf("NOOB", "PRO", "ADMIN").forEach { rango ->
                                                        DropdownMenuItem(
                                                            text = { Text(if (rango == miembro.value) "$rango (actual)" else rango) },
                                                            enabled = rango != miembro.value,
                                                            onClick = {
                                                                menuRango = false
                                                                try {
                                                                    gestor.cambiarRangoMiembro(mundo.id, miembro.key, rango)
                                                                    error = ""
                                                                } catch (e: Exception) {
                                                                    error = e.message ?: "Error"
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                            TextButton(
                                                shape = MaterialTheme.shapes.small,
                                                onClick = { confirmar = { gestor.eliminarMiembro(mundo.id, miembro.key) } }
                                            ) { Text("Quitar") }
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            queryAldeano,
                            { queryAldeano = it },
                            label = { Text("Buscar aldeano por nombre o profesión") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            queryTrade,
                            { queryTrade = it },
                            label = { Text("Buscar tradeo por objeto") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            items(
                                mundo.aldeanos.filter { a ->
                                    a.nombre.contains(queryAldeano, true) || a.profesion.contains(queryAldeano, true) ||
                                            (queryTrade.isNotBlank() && a.trades.any {
                                                it.itemPago.contains(queryTrade, true) || it.itemVenta.contains(queryTrade, true)
                                            })
                                },
                                key = { it.id }
                            ) { a ->
                                Card {
                                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                        val tipo = TipoProfesion.buscarPorNombre(a.profesion) ?: TipoProfesion.NONE
                                        val estado = when (tipo) {
                                            TipoProfesion.NONE -> "Cesante"
                                            TipoProfesion.NITWIT -> "Nitwit"
                                            else -> "Empleado · ${etiquetaProfesion(tipo)}"
                                        }
                                        Text("${a.nombre} · $estado", style = MaterialTheme.typography.titleMedium)
                                        Text("ID ${a.id} · X:${a.x}  Y:${a.y}  Z:${a.z}")
                                        val tradesVisibles = if (queryTrade.isBlank()) a.trades else a.trades.filter {
                                            it.itemPago.contains(queryTrade, true) || it.itemVenta.contains(queryTrade, true)
                                        }
                                        Text("${a.trades.size} tradeos", style = MaterialTheme.typography.bodySmall)
                                        tradesVisibles.forEach { t ->
                                            Text(
                                                "${t.cantidadPago} ${t.itemPago} → ${t.cantidadVenta} ${t.itemVenta}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Row {
                                            TextButton(
                                                shape = MaterialTheme.shapes.small,
                                                onClick = { aldeanoTrade = a; tradeDialog = true }
                                            ) { Text("Ver tradeos") }
                                            if (puedeAdministrar) {
                                                TextButton(
                                                    shape = MaterialTheme.shapes.small,
                                                    onClick = { aldeanoEdit = a; aldeanoDialog = true }
                                                ) { Text("Editar") }
                                                TextButton(
                                                    shape = MaterialTheme.shapes.small,
                                                    onClick = { confirmar = { gestor.eliminarAldeano(mundo.id, a.id) } }
                                                ) { Text("Eliminar") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
    }

    if (mundoDialog) MundoDialog(mundoEdit, onDismiss = { mundoDialog = false }, onSave = { nombre, ip, tipo ->
        try {
            if (mundoEdit == null) {
                val creado = gestor.crearMundo(nombre, ip, tipo, cuenta.nickname)
                mundoId = creado.id
            } else {
                gestor.actualizarMundo(mundoEdit!!.id, nombre, ip, tipo)
            }
            error = ""
            mundoDialog = false
        } catch (e: Exception) {
            error = e.message ?: "No fue posible guardar el mundo."
        }
    })
    if (aldeanoDialog && mundo != null) AldeanoDialog(aldeanoEdit, onDismiss = { aldeanoDialog = false }, onSave = { nombre, profesion, x, y, z ->
        try {
            if (aldeanoEdit == null) gestor.agregarAldeano(mundo.id, nombre, profesion, x, y, z)
            else gestor.actualizarAldeano(mundo.id, aldeanoEdit!!.id, nombre, profesion, x, y, z)
            error = ""
            aldeanoDialog = false
        } catch (e: Exception) {
            error = e.message ?: "No fue posible guardar el aldeano."
        }
    })
    val aldeanoTradeActual = mundo?.aldeanos?.firstOrNull { it.id == aldeanoTrade?.id }
    if (tradeDialog && aldeanoTradeActual != null) TradeDialog(
        aldeanoTradeActual,
        puedeAdministrar,
        onDismiss = { tradeDialog = false },
        onAdd = { pago, cp, venta, cv ->
            try {
                gestor.agregarTrade(mundo!!.id, aldeanoTradeActual.id, pago, cp, venta, cv)
                error = ""
            } catch (e: Exception) {
                error = e.message ?: "No se pudo agregar el tradeo."
            }
        },
        onUpdate = { indice, pago, cp, venta, cv ->
            try {
                gestor.actualizarTrade(mundo!!.id, aldeanoTradeActual.id, indice, pago, cp, venta, cv)
                error = ""
            } catch (e: Exception) {
                error = e.message ?: "No se pudo actualizar el tradeo."
            }
        },
        onDelete = { index -> confirmar = { gestor.eliminarTrade(mundo!!.id, aldeanoTradeActual.id, index) } }
    )
    confirmar?.let { accion ->
        AlertDialog(
            onDismissRequest = { confirmar = null },
            title = { Text("Confirmar eliminación") },
            text = { Text("Esta acción eliminará el registro seleccionado y sus datos dependientes.") },
            confirmButton = {
                TextButton(
                    shape = MaterialTheme.shapes.small,
                    onClick = {
                        try {
                            accion()
                            error = ""
                        } catch (e: Exception) {
                            error = e.message ?: "No fue posible eliminar."
                        }
                        confirmar = null
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(shape = MaterialTheme.shapes.small, onClick = { confirmar = null }) { Text("Cancelar") }
            }
        )
    }
}