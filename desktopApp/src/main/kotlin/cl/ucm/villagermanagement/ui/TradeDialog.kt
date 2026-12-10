package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import cl.ucm.villagermanagement.data.AldeanoRegistro
import cl.ucm.villagermanagement.data.TradeRegistro

/**
 * Panel de tradeos de un aldeano. Permite consultar, agregar, editar y eliminar
 * intercambios; las validaciones de cantidades y objetos se delegan al repositorio.
 *
 * @param aldeano Aldeano cuyos tradeos se administran.
 * @param puedeEditar Indica si el usuario puede agregar, editar o eliminar tradeos.
 * @param onDismiss Callback para cerrar el diálogo.
 * @param onAdd Callback para agregar un tradeo con pago, cantidad, venta y cantidad.
 * @param onUpdate Callback para actualizar un tradeo por índice.
 * @param onDelete Callback para eliminar un tradeo por índice.
 */
@Composable
internal fun TradeDialog(
    aldeano: AldeanoRegistro,
    puedeEditar: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, Int, String, Int) -> Unit,
    onUpdate: (Int, String, Int, String, Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    var pago by remember(aldeano.id) { mutableStateOf("Esmeralda") }
    var venta by remember(aldeano.id) { mutableStateOf("Libro con Reparación") }
    var cantidadPago by remember(aldeano.id) { mutableStateOf("1") }
    var cantidadVenta by remember(aldeano.id) { mutableStateOf("1") }
    var indiceEditando by remember(aldeano.id) { mutableStateOf<Int?>(null) }
    var error by remember(aldeano.id) { mutableStateOf("") }
    val puedeComerciar = aldeano.profesion != "NONE" && aldeano.profesion != "NITWIT"

    fun cargarParaEditar(indice: Int, trade: TradeRegistro) {
        pago = trade.itemPago
        cantidadPago = trade.cantidadPago.toString()
        venta = trade.itemVenta
        cantidadVenta = trade.cantidadVenta.toString()
        indiceEditando = indice
        error = ""
    }

    fun limpiarFormulario() {
        pago = "Esmeralda"
        venta = "Libro con Reparación"
        cantidadPago = "1"
        cantidadVenta = "1"
        indiceEditando = null
        error = ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tradeos · ${aldeano.nombre}") },
        text = {
            Column(
                Modifier.width(500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (aldeano.trades.isEmpty()) Text("Este aldeano no tiene tradeos registrados.")
                aldeano.trades.forEachIndexed { index, trade ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${trade.cantidadPago} ${trade.itemPago}  →  ${trade.cantidadVenta} ${trade.itemVenta}",
                            modifier = Modifier.weight(1f)
                        )
                        if (puedeEditar) {
                            TextButton(
                                shape = MaterialTheme.shapes.small,
                                onClick = { cargarParaEditar(index, trade) }
                            ) { Text("Editar") }
                            TextButton(
                                shape = MaterialTheme.shapes.small,
                                onClick = { onDelete(index) }
                            ) { Text("Eliminar") }
                        }
                    }
                }
                if (puedeEditar && puedeComerciar) {
                    HorizontalDivider()
                    Text(
                        if (indiceEditando == null) "Nuevo intercambio" else "Editar intercambio",
                        style = MaterialTheme.typography.titleSmall
                    )
                    OutlinedTextField(
                        pago,
                        { pago = it },
                        label = { Text("Objeto que recibe (texto libre)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        cantidadPago,
                        { cantidadPago = it },
                        label = { Text("Cantidad recibida") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        venta,
                        { venta = it },
                        label = { Text("Objeto que ofrece (texto libre)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        cantidadVenta,
                        { cantidadVenta = it },
                        label = { Text("Cantidad ofrecida") },
                        singleLine = true
                    )
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            shape = MaterialTheme.shapes.small,
                            onClick = {
                                try {
                                    val indice = indiceEditando
                                    if (indice == null) {
                                        onAdd(pago, cantidadPago.toInt(), venta, cantidadVenta.toInt())
                                    } else {
                                        onUpdate(indice, pago, cantidadPago.toInt(), venta, cantidadVenta.toInt())
                                    }
                                    limpiarFormulario()
                                } catch (e: Exception) {
                                    error = e.message ?: "Datos de tradeo inválidos."
                                }
                            }
                        ) { Text(if (indiceEditando == null) "Agregar tradeo" else "Guardar cambios") }
                        if (indiceEditando != null) {
                            TextButton(
                                shape = MaterialTheme.shapes.small,
                                onClick = { limpiarFormulario() }
                            ) { Text("Cancelar edición") }
                        }
                    }
                } else if (!puedeComerciar) {
                    Text("Este tipo de aldeano no puede comerciar.")
                }
            }
        },
        confirmButton = {
            TextButton(shape = MaterialTheme.shapes.small, onClick = onDismiss) { Text("Cerrar") }
        }
    )
}
