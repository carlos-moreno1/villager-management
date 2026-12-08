package cl.ucm.villagermanagement.models.user

/**
 * Resultado de una operación de cuenta (registro o inicio de sesión).
 *
 * Permite distinguir el éxito (con el [Usuario] afectado) del fallo
 * (con un [mensaje] listo para mostrar en la interfaz).
 */
sealed interface ResultadoCuenta {
    /** La operación se completó correctamente. */
    data class Exito(val usuario: Usuario) : ResultadoCuenta

    /** La operación falló; [mensaje] explica el motivo. */
    data class Error(val mensaje: String) : ResultadoCuenta
}

/**
 * Registro en memoria de las cuentas de usuario.
 *
 * Centraliza el alta de cuentas y la validación de credenciales. Las cuentas
 * viven solo durante la ejecución del programa (no hay persistencia).
 */
class GestorUsuarios {
    private val usuarios: MutableList<Usuario> = mutableListOf()

    init {
        // Cuentas de ejemplo para poder probar la aplicación desde el inicio.
        usuarios.add(Usuario("Notch", "maincra"))
        usuarios.add(Usuario("Steve", "1234"))
    }

    /**
     * Registra una cuenta nueva aplicando las validaciones de entrada.
     *
     * @param nickname Nombre de usuario; se ignoran los espacios en los extremos.
     * @param password Contraseña elegida.
     * @param confirmarPassword Repetición de la contraseña para confirmarla.
     * @return [ResultadoCuenta.Exito] con el usuario creado o [ResultadoCuenta.Error] si algo es inválido.
     */
    fun registrar(nickname: String, password: String, confirmarPassword: String): ResultadoCuenta {
        val nombreLimpio = nickname.trim()
        if (nombreLimpio.isBlank()) {
            return ResultadoCuenta.Error("El nombre de usuario no puede estar vacío.")
        }
        if (password.isBlank()) {
            return ResultadoCuenta.Error("La contraseña no puede estar vacía.")
        }
        if (password != confirmarPassword) {
            return ResultadoCuenta.Error("Las contraseñas no coinciden.")
        }
        if (buscar(nombreLimpio) != null) {
            return ResultadoCuenta.Error("El nombre de usuario '$nombreLimpio' ya está en uso.")
        }

        val usuario = Usuario(nombreLimpio, password)
        usuarios.add(usuario)
        return ResultadoCuenta.Exito(usuario)
    }

    /**
     * Valida las credenciales de una cuenta existente.
     *
     * @param nickname Nombre de usuario; se ignoran los espacios y las mayúsculas.
     * @param password Contraseña ingresada.
     * @return [ResultadoCuenta.Exito] con el usuario autenticado o [ResultadoCuenta.Error] si falla.
     */
    fun iniciarSesion(nickname: String, password: String): ResultadoCuenta {
        val nombreLimpio = nickname.trim()
        if (nombreLimpio.isBlank()) {
            return ResultadoCuenta.Error("Ingresa tu nombre de usuario.")
        }
        if (password.isBlank()) {
            return ResultadoCuenta.Error("Ingresa tu contraseña.")
        }

        val usuario = buscar(nombreLimpio)
            ?: return ResultadoCuenta.Error("El usuario '$nombreLimpio' no está registrado.")
        if (!usuario.verificarPassword(password)) {
            return ResultadoCuenta.Error("Contraseña incorrecta.")
        }
        return ResultadoCuenta.Exito(usuario)
    }

    /**
     * Busca una cuenta por nickname, sin distinguir mayúsculas de minúsculas.
     *
     * @return La cuenta encontrada o `null` si no existe.
     */
    fun buscar(nickname: String): Usuario? {
        val nombreLimpio = nickname.trim()
        return usuarios.find { it.nickname.equals(nombreLimpio, ignoreCase = true) }
    }

    /** Copia de solo lectura de las cuentas registradas. */
    fun obtenerUsuarios(): List<Usuario> = usuarios.toList()

    /** Cantidad de cuentas registradas. */
    fun cantidadUsuarios(): Int = usuarios.size
}
