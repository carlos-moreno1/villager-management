package cl.ucm.villagermanagement.models.user

/** Registro de una sanción aplicada a un usuario de un servidor. */
data class RegistroBaneo(
    val usuarioBaneado: String,
    val responsable: String,
    val motivo: String
) {
    /** Constructor secundario que registra el motivo genérico de una sanción. */
    constructor(usuarioBaneado: String, responsable: String) : this(usuarioBaneado, responsable, "Sin motivo especificado")

    init {
        require(usuarioBaneado.isNotBlank()) { "Banned user nickname cannot be blank" }
        require(responsable.isNotBlank()) { "Responsible nickname cannot be blank" }
        require(motivo.isNotBlank()) { "Ban reason cannot be blank" }
    }

    override fun toString(): String {
        return "$usuarioBaneado fue baneado por $responsable. Motivo: $motivo"
    }
}