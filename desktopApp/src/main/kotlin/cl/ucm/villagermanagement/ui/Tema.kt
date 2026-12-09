package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.models.villager.TipoProfesion
import java.io.File

/**
 * Escala de formas compartida por la interfaz. Mantiene esquinas apenas redondeadas
 * para conservar una apariencia de rectángulo suavizado.
 */
internal val formasApp = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

/** Traduce una profesión del dominio a una etiqueta legible para la interfaz. */
internal fun etiquetaProfesion(tipo: TipoProfesion): String = when (tipo) {
    TipoProfesion.NONE -> "Sin profesión (Cesante)"
    TipoProfesion.NITWIT -> "Nitwit (no comercia)"
    else -> tipo.nombreVisible
}

/** Archivo local donde se conserva la preferencia visual del usuario. */
private fun archivoTema(): File =
    File(File(System.getProperty("user.home"), ".villager-management"), "tema.txt")

/** Lee la preferencia de tema oscuro; ante cualquier error conserva el tema claro. */
internal fun leerTemaOscuro(): Boolean = runCatching {
    archivoTema().readText().trim().equals("oscuro", ignoreCase = true)
}.getOrDefault(false)

/** Persiste la preferencia de tema sin interrumpir la interfaz si el disco falla. */
internal fun guardarTemaOscuro(oscuro: Boolean) {
    runCatching {
        val archivo = archivoTema()
        archivo.parentFile?.mkdirs()
        archivo.writeText(if (oscuro) "oscuro" else "claro")
    }
}
