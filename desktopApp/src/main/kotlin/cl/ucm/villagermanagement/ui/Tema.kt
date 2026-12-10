package cl.ucm.villagermanagement.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import cl.ucm.villagermanagement.models.villager.TipoProfesion
import java.text.Normalizer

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

/**
 * Comprueba si una profesión guardada coincide con el texto de búsqueda.
 * Acepta el nombre técnico del enum, el nombre visible en español y la etiqueta
 * completa de la interfaz. La comparación ignora mayúsculas y tildes.
 */
internal fun profesionCoincide(profesionGuardada: String, consulta: String): Boolean {
    val tipo = TipoProfesion.buscarPorNombre(profesionGuardada) ?: TipoProfesion.NONE
    val consultaNormalizada = normalizarTexto(consulta)
    if (consultaNormalizada.isEmpty()) return true
    return listOf(tipo.name, tipo.nombreVisible, etiquetaProfesion(tipo))
        .any { normalizarTexto(it).contains(consultaNormalizada) }
}

/** Normaliza mayúsculas y marcas de texto especiales para búsquedas flexibles. */
private fun normalizarTexto(valor: String): String =
    Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .lowercase()
