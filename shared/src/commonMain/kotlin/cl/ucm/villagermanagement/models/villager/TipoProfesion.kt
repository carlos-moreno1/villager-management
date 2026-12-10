package cl.ucm.villagermanagement.models.villager

/**
 * Representa las profesiones oficiales que puede adquirir un [Aldeano].
 *
 * @property nombreVisible Nombre formateado de la profesión en español.
 */
enum class TipoProfesion(val nombreVisible: String) {
    /** Aldeano sin profesión asignada y sin intercambios. */
    NONE("Sin profesión"),
    ARMORER("Armero"),
    BUTCHER("Carnicero"),
    CARTOGRAPHER("Cartógrafo"),
    CLERIC("Clérigo"),
    FARMER("Granjero"),
    FISHERMAN("Pescador"),
    FLETCHER("Flechero"),
    LEATHERWORKER("Peletero"),
    LIBRARIAN("Bibliotecario"),
    MASON("Cantero"),
    /** Aldeano incapaz de adquirir profesión ni comerciar. */
    NITWIT("Nitwit"),
    SHEPHERD("Pastor"),
    TOOLSMITH("Herramentero"),
    WEAPONSMITH("Herrero de armas");

    override fun toString(): String = nombreVisible

    companion object {
        /**
         * Busca una profesión por su nombre técnico del enum o por su nombre visible
         * en español, sin distinguir mayúsculas ni espacios externos.
         *
         * @param texto Nombre técnico o visible de la profesión.
         * @return La [TipoProfesion] encontrada, o `null` si no coincide con ninguna.
         */
        fun buscarPorNombre(texto: String): TipoProfesion? {
            val textoLimpio = texto.trim()
            return entries.find {
                it.name.equals(textoLimpio, ignoreCase = true) ||
                        it.nombreVisible.equals(textoLimpio, ignoreCase = true)
            }
        }
    }
}