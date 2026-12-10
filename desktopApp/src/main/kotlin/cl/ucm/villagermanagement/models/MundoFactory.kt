package cl.ucm.villagermanagement.models

import cl.ucm.villagermanagement.models.user.Usuario

/**
 * Fábrica creacional para instanciar el subtipo de mundo solicitado.
 */
object MundoFactory {
    /**
     * Crea una instancia de dominio según la modalidad elegida.
     *
     * @param tipo Modalidad del mundo: `Singleplayer` o `Multiplayer`.
     * @param nombre Nombre visible; obligatorio para `Singleplayer` y opcional para `Multiplayer`.
     * @param ip Dirección IP; para `Singleplayer` se usa `localhost` si está vacía.
     * @param usuario Cuenta que será propietaria del mundo.
     * @return El mundo creado como [Mundo].
     * @throws IllegalArgumentException Si el tipo no es conocido o los datos no cumplen
     *   las validaciones de la modalidad.
     */
    fun crear(tipo: String, nombre: String?, ip: String, usuario: Usuario): Mundo {
        return when (tipo) {
            "Singleplayer" -> {
                require(!nombre.isNullOrBlank()) { "El nombre es obligatorio para Singleplayer." }
                val ipLocal = ip.trim().ifBlank { "localhost" }
                Singleplayer(owner = usuario, nombre = nombre, ip = ipLocal)
            }
            "Multiplayer" -> {
                require(ip.isNotBlank()) { "La IP es obligatoria para Multiplayer." }
                Multiplayer(ip = ip, owner = usuario, nombre = nombre)
            }
            else -> throw IllegalArgumentException("Tipo de mundo desconocido.")
        }
    }
}