package cl.ucm.villagermanagement.data

import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Fachada estructural que concentra la lectura y escritura de los datos locales.
 * El formato TSV utiliza Base64 para evitar conflictos con separadores y saltos de línea.
 */
class ArchivoFacade {
    private val directorio = File("data")
    private val archivo = File(directorio, "datos.tsv")

    /**
     * Indica si el archivo de datos ya existe, para evitar repetir la migración inicial.
     *
     * @return `true` si el archivo está presente; `false` en caso contrario.
     */
    fun existe(): Boolean = archivo.exists()

    /**
     * Lee y decodifica los registros del archivo de datos. Si el archivo no existe,
     * devuelve una colección vacía. Las líneas con Base64 inválido se omiten para no
     * perder el resto de los datos.
     *
     * @return Filas decodificadas, cada una con sus columnas como texto.
     */
    fun leer(): List<List<String>> {
        if (!archivo.exists()) return emptyList()
        return archivo.readLines(StandardCharsets.UTF_8)
            .filter { it.isNotBlank() }
            .mapNotNull { linea ->
                runCatching { linea.split('\t').map { decodificar(it) } }.getOrNull()
            }
    }

    /**
     * Reemplaza el contenido del archivo de datos de forma consistente: escribe primero
     * un archivo temporal y luego lo mueve de forma atómica, con un reemplazo simple como
     * respaldo si el sistema de archivos no soporta el movimiento atómico.
     *
     * @param registros Filas a persistir; cada columna se codifica en Base64.
     * @throws IllegalStateException Si no se puede crear el directorio de datos o si
     *   falla la escritura definitiva del archivo.
     */
    fun escribir(registros: List<List<String>>) {
        if (!directorio.exists() && !directorio.mkdirs()) {
            throw IllegalStateException("No fue posible crear el directorio de datos.")
        }
        val temporal = File(directorio, "datos.tmp")
        temporal.writeText(
            registros.joinToString("\n") { fila -> fila.joinToString("\t") { codificar(it) } },
            StandardCharsets.UTF_8
        )
        try {
            Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: Exception) {
            try {
                Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING)
            } catch (fallback: Exception) {
                temporal.delete()
                throw IllegalStateException("No fue posible guardar los datos: ${fallback.message}", fallback)
            }
        }
    }

    private fun codificar(valor: String): String =
        Base64.getEncoder().encodeToString(valor.toByteArray(StandardCharsets.UTF_8))

    private fun decodificar(valor: String): String =
        String(Base64.getDecoder().decode(valor), StandardCharsets.UTF_8)
}
