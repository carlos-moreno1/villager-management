package cl.ucm.villagermanagement.models.user

/**
 * Representa una cuenta de usuario global dentro de la aplicación.
 *
 * Puede participar en múltiples servidores o mundos con distintos rangos locales,
 * manteniendo un [rangoGlobal] en el sistema.
 *
 * @param password Contraseña privada con la que accede el usuario a su cuenta.
 * @property nickname Nombre único con el que se identifica la cuenta del usuario.
 * @property rangoGlobal Nivel de acceso global de la cuenta dentro del sistema.
 * @throws IllegalArgumentException Si [nickname] o [password] están en blanco.
 */
class Usuario(
    val nickname: String,
    private val password: String,
    rangoGlobal: RangoUsuario = RangoUsuario.NOOB
) {
    var rangoGlobal: RangoUsuario = rangoGlobal
        private set

    /** Constructor secundario para cuentas creadas sin contraseña inicial explícita. */
    constructor(nickname: String) : this(nickname, "cambiar-password", RangoUsuario.NOOB)

    init {
        require(nickname.isNotBlank()) { "Nickname should not be empty" }
        require(password.isNotBlank()) { "Password should not be empty" }
    }

    /** Indica si la cuenta posee privilegios globales de desarrollador ([RangoUsuario.DEV]). */
    fun esDev(): Boolean = rangoGlobal == RangoUsuario.DEV

    /** Actualiza el rango global de la cuenta dentro del sistema. */
    fun cambiarRangoGlobal(nuevoRango: RangoUsuario) {
        rangoGlobal = nuevoRango
    }

    /**
     * Verifica si la contraseña ingresada coincide con la registrada por el usuario.
     *
     * @param password Contraseña con la que se intenta iniciar sesión.
     * @return `true` si las contraseñas coinciden; `false` en caso contrario.
     */
    fun verificarPassword(password: String): Boolean {
        return password == this.password
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Usuario) return false
        return nickname.equals(other.nickname, ignoreCase = true)
    }

    override fun hashCode(): Int {
        return nickname.lowercase().hashCode()
    }

    override fun toString(): String = nickname
}