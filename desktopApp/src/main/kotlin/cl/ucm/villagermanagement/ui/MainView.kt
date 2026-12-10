package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
 *
 * @param gestor Repositorio de datos y operaciones CRUD.
 * @param version Contador que fuerza la relectura del repositorio cuando cambian los datos.
 * @param cuenta Cuenta autenticada de la sesión actual.
 * @param modoOscuro Indica si el tema oscuro está activo.
 * @param onToggleTema Callback para alternar el tema.
 * @param onLogout Callback para cerrar la sesión.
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
    fun estaBaneadoEn(mundo: MundoRegistro): Boolean =
        mundo.miembros.entries.any { it.key.equals(cuenta.nickname, true) && it.value == "BANEADO" }
    val mundos = todosLosMundos.filter { mundo ->
        esDev || mundo.propietario.equals(cuenta.nickname, true) ||
            mundo.miembros.keys.any { it.equals(cuenta.nickname, true) }
    }
    var mundoId by remember {
        mutableStateOf<Int?>(mundos.firstOrNull { !estaBaneadoEn(it) }?.id ?: mundos.firstOrNull()?.id)
    }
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
    var miembroABanear by remember { mutableStateOf<String?>(null) }
    var motivoBaneoMiembro by remember { mutableStateOf("") }
    var errorBaneoMiembro by remember { mutableStateOf("") }
    var verHistorialMundo by remember { mutableStateOf(false) }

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
                                    if (estaBaneadoEn(item)) {
                                        Text(
                                            "BANEADO",
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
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
                Column(
                    Modifier.weight(0.62f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (mundo == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Selecciona un mundo para administrar su contenido.")
                        }
                    } else if (rangoEnMundo == "BANEADO") {
                        Text(
                            "${mundo.nombre ?: mundo.ip} · ${mundo.tipo} · BANEADO",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        val ultimoBaneo = mundo.historialBaneos.lastOrNull {
                            it.usuarioBaneado.equals(cuenta.nickname, true)
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Has sido baneado de este mundo", style = MaterialTheme.typography.titleLarge)
                                if (ultimoBaneo != null) {
                                    Text("Motivo: ${ultimoBaneo.motivo}")
                                    Text("Responsable: ${ultimoBaneo.responsable}")
                                } else {
                                    Text("No hay un motivo registrado para este baneo.")
                                }
                            }
                        }
                    } else {
                        val detalleRolMundo = if (mundo.tipo == "Singleplayer") {
                            "Creado por: ${mundo.propietario}"
                        } else {
                            "Tu rango: $etiquetaRangoUsuario"
                        }
                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            mundo.nombre ?: mundo.ip,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            "${mundo.tipo} · $detalleRolMundo",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (puedeAdministrar) {
                                        Button(
                                            onClick = { aldeanoEdit = null; aldeanoDialog = true },
                                            shape = MaterialTheme.shapes.small
                                        ) { Text("+ Aldeano") }
                                    }
                                }
                                Text(
                                    "${mundo.aldeanos.size} aldeanos · ${mundo.miembros.size} miembros",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (mundo.tipo == "Multiplayer" && puedeAdministrarMundo) {
                            var mostrarMiembros by remember(mundo.id) { mutableStateOf(false) }
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(
                                    shape = MaterialTheme.shapes.small,
                                    onClick = { mostrarMiembros = !mostrarMiembros }
                                ) {
                                    Text(
                                        if (mostrarMiembros) "Ocultar miembros (${mundo.miembros.size})"
                                        else "Gestionar miembros (${mundo.miembros.size})"
                                    )
                                }
                                TextButton(
                                    shape = MaterialTheme.shapes.small,
                                    onClick = { verHistorialMundo = true }
                                ) { Text("Historial de baneos (${mundo.historialBaneos.size})") }
                            }
                            if (mostrarMiembros) {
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
                                                        motivoBaneoMiembro = ""
                                                        errorBaneoMiembro = ""
                                                        miembroABanear = miembro.key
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
                        }
                        HorizontalDivider()
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                queryAldeano,
                                { queryAldeano = it },
                                label = { Text("Buscar aldeano por nombre o profesión") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                queryTrade,
                                { queryTrade = it },
                                label = { Text("Buscar tradeo por objeto") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            items(
                                mundo.aldeanos.filter { a ->
                                    val coincideTexto = queryAldeano.isBlank() ||
                                            a.nombre.contains(queryAldeano, true) ||
                                            profesionCoincide(a.profesion, queryAldeano)
                                    val coincideTrade = queryTrade.isBlank() || a.trades.any {
                                        it.itemPago.contains(queryTrade, true) || it.itemVenta.contains(queryTrade, true)
                                    }
                                    coincideTexto && coincideTrade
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
        if (mundoEdit == null) {
            val creado = gestor.crearMundo(nombre, ip, tipo, cuenta.nickname)
            mundoId = creado.id
        } else {
            gestor.actualizarMundo(mundoEdit!!.id, nombre, ip, tipo)
        }
        error = ""
        mundoDialog = false
    })
    if (aldeanoDialog && mundo != null) AldeanoDialog(aldeanoEdit, onDismiss = { aldeanoDialog = false }, onSave = { nombre, profesion, x, y, z ->
        if (aldeanoEdit == null) gestor.agregarAldeano(mundo.id, nombre, profesion, x, y, z)
        else gestor.actualizarAldeano(mundo.id, aldeanoEdit!!.id, nombre, profesion, x, y, z)
        error = ""
        aldeanoDialog = false
    })
    val aldeanoTradeActual = mundo?.aldeanos?.firstOrNull { it.id == aldeanoTrade?.id }
    if (tradeDialog && aldeanoTradeActual != null) TradeDialog(
        aldeanoTradeActual,
        puedeAdministrar,
        onDismiss = { tradeDialog = false },
        onAdd = { pago, cp, venta, cv ->
            gestor.agregarTrade(mundo.id, aldeanoTradeActual.id, pago, cp, venta, cv)
            error = ""
        },
        onUpdate = { indice, pago, cp, venta, cv ->
            gestor.actualizarTrade(mundo.id, aldeanoTradeActual.id, indice, pago, cp, venta, cv)
            error = ""
        },
        onDelete = { index -> confirmar = { gestor.eliminarTrade(mundo.id, aldeanoTradeActual.id, index) } }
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
    miembroABanear?.let { nickname ->
        AlertDialog(
            onDismissRequest = { miembroABanear = null; errorBaneoMiembro = "" },
            title = { Text("Banear a $nickname") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Esta acción bloquea al usuario únicamente en el mundo seleccionado.")
                    OutlinedTextField(
                        motivoBaneoMiembro,
                        { motivoBaneoMiembro = it },
                        label = { Text("Motivo (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (errorBaneoMiembro.isNotBlank()) {
                        Text(errorBaneoMiembro, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    shape = MaterialTheme.shapes.small,
                    onClick = {
                        val mundoActual = mundo
                        if (mundoActual == null) {
                            miembroABanear = null
                        } else {
                            try {
                                gestor.banearMiembro(mundoActual.id, nickname, cuenta.nickname, motivoBaneoMiembro)
                                error = ""
                                miembroABanear = null
                                motivoBaneoMiembro = ""
                                errorBaneoMiembro = ""
                            } catch (e: Exception) {
                                errorBaneoMiembro = e.message ?: "No fue posible banear al miembro."
                            }
                        }
                    }
                ) { Text("Banear") }
            },
            dismissButton = {
                TextButton(shape = MaterialTheme.shapes.small, onClick = { miembroABanear = null; errorBaneoMiembro = "" }) { Text("Cancelar") }
            }
        )
    }
    if (verHistorialMundo && mundo != null && mundo.tipo == "Multiplayer") {
        var filtroHistorial by remember(mundo.id) { mutableStateOf("") }
        var pasoLimpieza by remember(mundo.id) { mutableStateOf(0) }
        var errorHistorial by remember(mundo.id) { mutableStateOf("") }
        val historialFiltrado = mundo.historialBaneos
            .filter { it.usuarioBaneado.contains(filtroHistorial.trim(), true) }
            .asReversed()
        AlertDialog(
            onDismissRequest = { verHistorialMundo = false; pasoLimpieza = 0; errorHistorial = "" },
            title = {
                Text(
                    if (pasoLimpieza == 0) "Historial de baneos · ${mundo.nombre ?: mundo.ip}"
                    else "Limpiar historial local"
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
                        if (mundo.historialBaneos.isEmpty()) {
                            Text("Este mundo no tiene baneos registrados.")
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
                                            Text("Responsable: ${registro.responsable}", style = MaterialTheme.typography.bodySmall)
                                            Text("Motivo: ${registro.motivo}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        if (errorHistorial.isNotBlank()) {
                            Text(errorHistorial, color = MaterialTheme.colorScheme.error)
                        }
                        if (mundo.historialBaneos.isNotEmpty() && puedeAdministrarMundo) {
                            TextButton(
                                shape = MaterialTheme.shapes.small,
                                onClick = { pasoLimpieza = 1; errorHistorial = "" }
                            ) { Text("Limpiar historial (excepto baneos activos)") }
                        }
                    }
                    1 -> Text("Se eliminarán los registros históricos y se conservará únicamente el último registro de cada miembro baneado. ¿Deseas continuar?")
                    else -> Text("Última confirmación: se limpiará el historial local conservando solo los baneos activos. Esta acción no se puede deshacer.")
                }
            },
            confirmButton = {
                when (pasoLimpieza) {
                    0 -> TextButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = { verHistorialMundo = false }
                    ) { Text("Cerrar") }
                    1 -> TextButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = { pasoLimpieza = 2 }
                    ) { Text("Continuar") }
                    else -> TextButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = {
                            try {
                                gestor.limpiarHistorialBaneosDeMundo(mundo.id)
                                error = ""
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