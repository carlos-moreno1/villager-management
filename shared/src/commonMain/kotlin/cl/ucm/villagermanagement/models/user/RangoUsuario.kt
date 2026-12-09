package cl.ucm.villagermanagement.models.user

/**
 * Rangos de permisos que un usuario puede tener dentro de un servidor o a nivel global.
 *
 * @property nombreVisible Etiqueta legible del rango para la interfaz.
 * @property esRangoLocal Indica si el rango puede asignarse dentro de un mundo (`false` para rangos exclusivos del sistema como [DEV]).
 */
enum class RangoUsuario(
    val nombreVisible: String,
    val esRangoLocal: Boolean = true
) {
    BANEADO("Baneado", true),
    NOOB("Noob", true),
    PRO("Pro", true),
    ADMIN("Admin", true),
    OWNER("Owner", true),
    DEV("Dev", false);

    override fun toString(): String = nombreVisible

    companion object {
        /** Devuelve únicamente los rangos asignables dentro de un mundo, ocultando [DEV]. */
        fun rangosDeMundo(): List<RangoUsuario> = entries.filter { it.esRangoLocal }

        fun buscarPorNombre(texto: String): RangoUsuario? {
            val textoLimpio = texto.trim()
            return entries.find {
                it.name.equals(textoLimpio, ignoreCase = true)
                        || it.nombreVisible.equals(textoLimpio, ignoreCase = true)
            }
        }

        fun esValido(texto: String): Boolean {
            return buscarPorNombre(texto) != null
        }
    }
}