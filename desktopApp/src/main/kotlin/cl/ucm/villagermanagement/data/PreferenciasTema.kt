package cl.ucm.villagermanagement.data

import java.io.File

/** Archivo local donde se conserva la preferencia visual del usuario. */
private fun archivoTema(): File =
    File("data", "tema.txt")

/**
 * Lee la preferencia de tema oscuro; ante cualquier error conserva el tema claro.
 *
 * @return `true` si el tema oscuro está activo; `false` si no hay preferencia o es ilegible.
 */
fun leerTemaOscuro(): Boolean = runCatching {
    archivoTema().readText().trim().equals("oscuro", ignoreCase = true)
}.getOrDefault(false)

/**
 * Persiste la preferencia de tema sin interrumpir la interfaz si el disco falla.
 *
 * @param oscuro `true` para guardar el tema oscuro; `false` para el tema claro.
 */
fun guardarTemaOscuro(oscuro: Boolean) {
    runCatching {
        val archivo = archivoTema()
        archivo.parentFile?.mkdirs()
        archivo.writeText(if (oscuro) "oscuro" else "claro")
    }
}
