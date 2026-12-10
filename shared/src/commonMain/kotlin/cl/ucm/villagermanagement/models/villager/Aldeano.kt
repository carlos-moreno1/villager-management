package cl.ucm.villagermanagement.models.villager

/** Entidad que representa un aldeano administrado dentro de un mundo. */
class Aldeano() {
    /**
     * Constructor secundario para crear aldeanos con datos iniciales.
     *
     * @param nombre Nombre visible del aldeano.
     * @param profesion Profesión inicial.
     * @param posicion Coordenadas X, Y y Z.
     */
    constructor(nombre: String, profesion: TipoProfesion, posicion: IntArray) : this() {
        require(nombre.isNotBlank()) { "El nombre no puede estar vacío." }
        require(posicion.size == 3) { "La posición debe contener X, Y y Z." }
        cambiarNombre(nombre)
        cambiarProfesion(profesion)
        cambiarPosicion(posicion)
    }

    private val tradeos: MutableList<Trade> = mutableListOf()

    /** Identificador autoincremental asignado al crear el aldeano; es local al proceso. */
    val id: Int = ++contadorId

    companion object {
        private var contadorId = 0
    }

    /** Nombre visible del aldeano; solo se modifica mediante [cambiarNombre]. */
    var nombre: String = "Unnamed"
        private set

    private var posicionInterna: IntArray = intArrayOf(0, 0, 0)

    /** Copia de solo lectura de las coordenadas del aldeano. */
    val posicion: IntArray
        get() = posicionInterna.copyOf()

    /**
     * Profesión actual del aldeano. Al cambiarla se eliminan todos sus tradeos,
     * porque los intercambios dependen de la profesión.
     */
    var profesion: TipoProfesion = TipoProfesion.NONE
        private set(value) {
            if (field != value) {
                field = value
                tradeos.clear()
            }
        }

    /**
     * Actualiza el nombre visible del aldeano.
     *
     * @param newName Nuevo nombre a asignar.
     * @return `true` si el nombre no está en blanco y fue actualizado; `false` en caso contrario.
     */
    fun cambiarNombre(newName: String): Boolean {
        if (newName.isBlank()) return false
        this.nombre = newName.trim()
        return true
    }

    /**
     * Actualiza las coordenadas del aldeano.
     *
     * @param newPosition Arreglo de tres enteros con X, Y y Z.
     * @return `true` si el arreglo tiene exactamente tres elementos; `false` en caso contrario.
     */
    fun cambiarPosicion(newPosition: IntArray): Boolean {
        if (newPosition.size != 3) return false
        this.posicionInterna = newPosition.copyOf()
        return true
    }

    /**
     * Cambia la profesión del aldeano. Un [TipoProfesion.NITWIT] queda bloqueado
     * permanentemente en esa profesión.
     *
     * @param newProfession Nueva profesión a asignar.
     * @return `true` si la profesión pudo asignarse; `false` si el aldeano es Nitwit.
     */
    fun cambiarProfesion(newProfession: TipoProfesion): Boolean {
        if (profesion == TipoProfesion.NITWIT) return false
        this.profesion = newProfession
        return true
    }

    // Gestión de tradeos

    /**
     * Agrega un tradeo si el aldeano tiene una profesión que puede comerciar.
     *
     * @param trade Intercambio a registrar.
     * @return `true` si se agregó; `false` si el aldeano no puede comerciar o el tradeo ya existe.
     */
    fun agregarTradeo(trade: Trade): Boolean {
        if (this.profesion == TipoProfesion.NONE || this.profesion == TipoProfesion.NITWIT) {
            return false
        }
        if (tradeos.contains(trade)) return false
        return tradeos.add(trade)
    }

    /**
     * Elimina un tradeo por su posición dentro de la lista.
     *
     * @param index Índice base cero del tradeo.
     * @return `true` si el índice era válido y el tradeo fue eliminado; `false` en caso contrario.
     */
    fun eliminarTradeoPorIndice(index: Int): Boolean {
        if (index !in tradeos.indices) return false
        tradeos.removeAt(index)
        return true
    }

    /** Indica si el aldeano ya tiene registrado el tradeo indicado. */
    fun tieneTradeo(trade: Trade): Boolean {
        return tradeos.contains(trade)
    }

    /** Devuelve una copia de solo lectura de los tradeos del aldeano. */
    fun obtenerTradeos(): List<Trade> {
        return tradeos.toList()
    }

    override fun toString(): String {
        return "#$id - $nombre [$profesion] (X:${posicion[0]}, Y:${posicion[1]}, Z:${posicion[2]})"
    }
}