package cl.ucm.villagermanagement.models.villager

/**
 * Representa un intercambio de un [Aldeano]. Los nombres se guardan como texto
 * libre para permitir objetos, encantamientos y variantes personalizadas.
 */
data class Trade(
    val itemRequerido: String,
    val cantidadRequerida: Int,
    val itemOfrecido: String,
    val cantidadOfrecida: Int,
) {
    init {
        require(itemRequerido.isNotBlank()) { "El objeto requerido no puede estar vacío." }
        require(itemOfrecido.isNotBlank()) { "El objeto ofrecido no puede estar vacío." }
        require(cantidadRequerida > 0) { "La cantidad requerida debe ser mayor que cero." }
        require(cantidadOfrecida > 0) { "La cantidad ofrecida debe ser mayor que cero." }
    }

    override fun toString(): String =
        "${cantidadRequerida}x$itemRequerido ➔ ${cantidadOfrecida}x$itemOfrecido"
}