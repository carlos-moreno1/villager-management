package cl.ucm.villagermanagement.models

import cl.ucm.villagermanagement.models.user.Usuario

/**
 * Fábrica creacional para instanciar el subtipo de mundo solicitado.
 */
object MundoFactory {
    /** Crea una instancia de dominio según la modalidad elegida. */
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