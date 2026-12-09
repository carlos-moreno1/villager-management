package cl.ucm.villagermanagement.models.villager

/** Entidad que representa un aldeano administrado dentro de un mundo. */
class Aldeano() {
    /** Constructor secundario para crear aldeanos con datos iniciales. */
    constructor(nombre: String, profesion: TipoProfesion, posicion: IntArray) : this() {
        require(nombre.isNotBlank()) { "El nombre no puede estar vacío." }
        require(posicion.size == 3) { "La posición debe contener X, Y y Z." }
        cambiarNombre(nombre)
        cambiarProfesion(profesion)
        cambiarPosicion(posicion)
    }
    private val tradeos: MutableList<Trade> = mutableListOf()

    val id: Int = ++contadorId
    companion object {
        private var contadorId = 0
    }

    var nombre: String = "Unnamed"
        private set

    var posicion: IntArray = intArrayOf(0, 0, 0)
        private set

    var profesion: TipoProfesion = TipoProfesion.NONE
        private set(value) {
            if (field != value) {
                field = value
                tradeos.clear()
            }
        }

    fun cambiarNombre(newName: String): Boolean {
        if (newName.isBlank()) return false
        this.nombre = newName.trim()
        return true
    }

    fun cambiarPosicion(newPosition: IntArray): Boolean {
        if (newPosition.size != 3) return false
        this.posicion = newPosition.copyOf()
        return true
    }

    /** Cambia la profesión; un Nitwit conserva permanentemente ese estado. */
    fun cambiarProfesion(newProfession: TipoProfesion) {
        if (profesion == TipoProfesion.NITWIT) return
        this.profesion = newProfession
    }

    // --- GESTIÓN DE TRADEOS ---

    fun agregarTradeo(trade: Trade): Boolean {
        if (this.profesion == TipoProfesion.NONE || this.profesion == TipoProfesion.NITWIT) {
            return false
        }
        if (tradeos.contains(trade)) return false
        return tradeos.add(trade)
    }

    //==========================================================================
    // Ver cuál de los 2 dejar en base a como se implementa lógica en interfaz
    fun eliminarTradeo(trade: Trade): Boolean {
        if (this.profesion == TipoProfesion.NONE || this.profesion == TipoProfesion.NITWIT) {
            return false
        }
        return tradeos.remove(trade)
    }
    fun eliminarTradeoPorIndice(index: Int): Boolean {
        if (index !in tradeos.indices) return false
        tradeos.removeAt(index)
        return true
    }
    //==========================================================================


    fun tieneTradeo(trade: Trade): Boolean {
        return tradeos.contains(trade)
    }

    fun obtenerTradeos(): List<Trade> {
        return tradeos.toList()
    }

    override fun toString(): String {
        return "#$id - $nombre [$profesion] (X:${posicion[0]}, Y:${posicion[1]}, Z:${posicion[2]})"
    }
}