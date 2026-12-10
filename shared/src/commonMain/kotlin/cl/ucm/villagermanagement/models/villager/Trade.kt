package cl.ucm.villagermanagement.models.villager

/**
 * Representa un intercambio de un [Aldeano]. Los nombres se guardan como texto
 * libre para permitir objetos, encantamientos y variantes personalizadas.
 *
 * @property itemRequerido Objeto que el jugador entrega.
 * @property cantidadRequerida Cantidad del objeto requerido.
 * @property itemOfrecido Objeto que el aldeano entrega.
 * @property cantidadOfrecida Cantidad del objeto ofrecido.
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

    /**
     * Constructor secundario para intercambios uno a uno.
     *
     * @param itemRequerido Objeto que el jugador entrega.
     * @param itemOfrecido Objeto que el aldeano entrega.
     */
    constructor(itemRequerido: String, itemOfrecido: String) : this(itemRequerido, 1, itemOfrecido, 1)

    override fun toString(): String =
        "${cantidadRequerida}x$itemRequerido ➔ ${cantidadOfrecida}x$itemOfrecido"
}