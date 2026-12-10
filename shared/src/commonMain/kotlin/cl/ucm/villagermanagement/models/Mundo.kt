package cl.ucm.villagermanagement.models

import cl.ucm.villagermanagement.models.user.RangoUsuario
import cl.ucm.villagermanagement.models.user.RegistroBaneo
import cl.ucm.villagermanagement.models.user.Usuario
import cl.ucm.villagermanagement.models.villager.Aldeano
import cl.ucm.villagermanagement.models.villager.TipoProfesion
import cl.ucm.villagermanagement.models.villager.Trade

/**
 * Representa un mundo base dentro del sistema de gestión.
 *
 * Centraliza el almacenamiento, consultas y operaciones sobre los aldeanos
 * registrados.
 *
 * @property ip Dirección IP del mundo.
 * @throws IllegalArgumentException Si [ip] está en blanco.
 */
abstract class Mundo(nombre: String?, ip: String) {
    var nombre: String? = nombre?.trim()?.ifBlank { null }
        private set
    var ip: String = ip.trim()
        private set

    /**
     * Crea un mundo sin nombre visible a partir de su dirección IP.
     *
     * @param ip Dirección IP del mundo.
     * @throws IllegalArgumentException Si [ip] está en blanco.
     */
    constructor(ip: String) : this(null, ip)

    init { require(ip.isNotBlank()) { "IP can not be blank" } }

    /** Actualiza el nombre visible del mundo. */
    fun cambiarNombre(nuevoNombre: String?): Boolean {
        nombre = nuevoNombre?.trim()?.ifBlank { null }
        return true
    }

    /** Actualiza la dirección del mundo si no está vacía. */
    fun cambiarIp(nuevaIp: String): Boolean {
        if (nuevaIp.isBlank()) return false
        ip = nuevaIp.trim()
        return true
    }

    /** Lista interna de aldeanos pertenecientes al mundo. */
    protected val aldeanos: MutableList<Aldeano> = mutableListOf()

    // Métodos auxiliares

    /**
     * Busca un aldeano registrado por su identificador único.
     *
     * @param id Identificador numérico del [Aldeano].
     * @return El [Aldeano] encontrado, o `null` si no existe.
     */
    protected fun buscarAldeanoPorId(id: Int): Aldeano? {
        return aldeanos.find { it.id == id }
    }

    // Consultas de lectura y métricas

    /**
     * Obtiene una copia de solo lectura con todos los aldeanos del mundo.
     *
     * @return Lista inmutable de [Aldeano].
     */
    fun obtenerAldeanos(): List<Aldeano> = aldeanos.toList()

    /**
     * Devuelve la cantidad total de aldeanos registrados en el mundo.
     *
     * @return Número entero de aldeanos actuales.
     */
    fun cantidadAldeanos(): Int = aldeanos.size

    /**
     * Devuelve la cantidad total de usuarios asociados al mundo.
     *
     * @return Número entero de usuarios activos o registrados.
     */
    abstract fun cantidadUsuarios(): Int

    /**
     * Comprueba si un [cl.ucm.villagermanagement.models.user.Usuario] forma parte de este mundo.
     *
     * @param usuario Instancia de [cl.ucm.villagermanagement.models.user.Usuario] a verificar.
     * @return `true` si el usuario pertenece al mundo; `false` en caso contrario.
     */
    abstract fun tieneUsuario(usuario: Usuario): Boolean

    /**
     * Obtiene el [cl.ucm.villagermanagement.models.user.RangoUsuario] que posee un [Usuario] dentro de este mundo.
     *
     * @param usuario Instancia de [Usuario] a consultar.
     * @return El [cl.ucm.villagermanagement.models.user.RangoUsuario] asignado en este mundo, o `null` si no pertenece a él.
     */
    abstract fun obtenerRangoUsuario(usuario: Usuario): RangoUsuario?

    // Gestión lista de aldeanos

    /**
     * Agrega un nuevo aldeano al mundo evitando duplicados por identificador.
     *
     * @param aldeano Instancia de [Aldeano] a registrar.
     * @return `true` si se añadió correctamente; `false` si ya existía su ID.
     */
    fun agregarAldeano(aldeano: Aldeano): Boolean {
        return !aldeanos.any { it.id == aldeano.id } && aldeanos.add(aldeano)
    }

    /**
     * Elimina un aldeano del mundo según su identificador.
     *
     * @param id Identificador numérico del [Aldeano] a remover.
     * @return `true` si el aldeano fue encontrado y eliminado; `false` en caso contrario.
     */
    fun eliminarAldeano(id: Int): Boolean {
        return aldeanos.removeIf { it.id == id }
    }

    // Gestión datos de aldeano

    /**
     * Modifica el nombre de un aldeano existente.
     *
     * @param id Identificador del [Aldeano].
     * @param nuevoNombre Nuevo nombre a asignar.
     * @return `true` si se encontró y actualizó el nombre; `false` si no existe o el nombre es inválido.
     */
    fun editarNombreAldeano(id: Int, nuevoNombre: String): Boolean {
        val aldeano = buscarAldeanoPorId(id) ?: return false
        return aldeano.cambiarNombre(nuevoNombre)
    }

    /**
     * Actualiza las coordenadas (X, Y, Z) de un aldeano existente.
     *
     * @param id Identificador del [Aldeano].
     * @param nuevaPosicion Arreglo de 3 enteros con las coordenadas.
     * @return `true` si la posición fue actualizada; `false` si el aldeano no existe o el arreglo no tiene 3 elementos.
     */
    fun editarPosicionAldeano(id: Int, nuevaPosicion: IntArray): Boolean {
        val aldeano = buscarAldeanoPorId(id) ?: return false
        return aldeano.cambiarPosicion(nuevaPosicion)
    }

    /**
     * Cambia la profesión de un aldeano existente, limpiando sus intercambios previos.
     *
     * @param id Identificador del [Aldeano].
     * @param nuevaProfesion Nueva profesión de tipo [cl.ucm.villagermanagement.models.villager.TipoProfesion].
     * @return `true` si el aldeano fue encontrado y la profesión pudo actualizarse; `false` si no existe o es Nitwit.
     */
    fun editarProfesionAldeano(id: Int, nuevaProfesion: TipoProfesion): Boolean {
        val aldeano = buscarAldeanoPorId(id) ?: return false
        return aldeano.cambiarProfesion(nuevaProfesion)
    }

    /**
     * Añade un nuevo intercambio a un aldeano existente.
     *
     * @param id Identificador del [Aldeano].
     * @param trade Objeto [cl.ucm.villagermanagement.models.villager.Trade] a agregar.
     * @return `true` si el intercambio fue añadido; `false` si el aldeano no existe, no puede comerciar o ya posee el tradeo.
     */
    fun agregarTradeoAldeano(id: Int, trade: Trade): Boolean {
        val aldeano = buscarAldeanoPorId(id) ?: return false
        return aldeano.agregarTradeo(trade)
    }

    /**
     * Elimina un intercambio de un aldeano según su posición visible.
     *
     * @param id Identificador del [Aldeano].
     * @param index Número de lista del intercambio (comenzando en 1).
     * @return `true` si se eliminó correctamente; `false` si el aldeano o el índice no son válidos.
     */
    fun eliminarTradeoAldeano(id: Int, index: Int): Boolean {
        val aldeano = buscarAldeanoPorId(id) ?: return false
        return aldeano.eliminarTradeoPorIndice(index - 1)
    }

    // Autenticación

    /**
     * Valida las credenciales de acceso de un usuario en el mundo.
     *
     * @param nickname Nombre de usuario con el que intenta ingresar.
     * @param password Contraseña asociada a la cuenta.
     * @return `true` si la autenticación es exitosa; `false` en caso contrario.
     */
    abstract fun autenticarUsuario(nickname: String, password: String): Boolean
}

/**
 * Representa un mundo local de un solo jugador.
 *
 * Vinculado a un único [Usuario] como propietario del mundo. Las cuentas globales
 * con rango [RangoUsuario.DEV] conservan acceso efectivo sin figurar como propietarios locales.
 *
 * @property owner Único usuario propietario y jugador del mundo.
 * @param ip Dirección local del mundo (por defecto `"localhost"`).
 * @throws IllegalArgumentException Si [ip] está en blanco.
 */
class Singleplayer(
    val owner: Usuario,
    nombre: String,
    ip: String = "localhost"
) : Mundo(nombre, ip) {
    /**
     * Crea un mundo de un jugador usando `localhost` como dirección.
     *
     * @param nombre Nombre visible del mundo.
     * @param owner Usuario propietario del mundo.
     */
    constructor(nombre: String, owner: Usuario) : this(owner, nombre, "localhost")

    /**
     * Devuelve siempre `1`, ya que un mundo de un jugador solo registra a su propietario.
     *
     * @return `1`.
     */
    override fun cantidadUsuarios(): Int = 1

    /**
     * Verifica si el [usuario] corresponde al propietario del mundo o posee acceso global [RangoUsuario.DEV].
     *
     * @param usuario Instancia de [Usuario] a comprobar.
     * @return `true` si es el [owner] o tiene rango [RangoUsuario.DEV]; `false` en caso contrario.
     */
    override fun tieneUsuario(usuario: Usuario): Boolean = owner == usuario || usuario.esDev()

    /**
     * Devuelve [RangoUsuario.OWNER] si el [usuario] es el propietario o tiene rango [RangoUsuario.DEV], o `null` en caso contrario.
     *
     * @param usuario Instancia de [Usuario] a consultar.
     * @return [RangoUsuario.OWNER] o `null`.
     */
    override fun obtenerRangoUsuario(usuario: Usuario): RangoUsuario? {
        return if (owner == usuario || usuario.esDev()) RangoUsuario.OWNER else null
    }

    /**
     * Verifica que el [nickname] y [password] correspondan al propietario del mundo.
     *
     * @param nickname Nombre de usuario ingresado.
     * @param password Contraseña ingresada.
     * @return `true` si coincide con el [owner] y su contraseña; `false` en caso contrario.
     */
    override fun autenticarUsuario(nickname: String, password: String): Boolean {
        return nickname.trim().equals(owner.nickname, ignoreCase = true) && owner.verificarPassword(password)
    }
}

/**
 * Representa un servidor multijugador.
 *
 * Asocia cada [Usuario] miembro con su respectivo [RangoUsuario] específico
 * para este servidor, permitiendo que un mismo usuario tenga diferentes rangos
 * en distintos servidores.
 *
 * @param ip Dirección IP del servidor.
 * @param owner Usuario creador que recibirá el rango único [RangoUsuario.OWNER] en este servidor.
 * @throws IllegalArgumentException Si [ip] está en blanco.
 */
class Multiplayer(
    ip: String,
    owner: Usuario,
    nombre: String? = null
) : Mundo(nombre, ip) {
    /**
     * Crea un mundo multijugador recibiendo primero el nombre, luego la dirección
     * y finalmente el propietario.
     *
     * @param nombreVisible Nombre visible del mundo; puede ser `null`.
     * @param direccion Dirección IP del servidor.
     * @param propietario Usuario creador que recibe el rango [RangoUsuario.OWNER].
     * @throws IllegalArgumentException Si [direccion] está en blanco.
     */
    constructor(nombreVisible: String?, direccion: String, propietario: Usuario) : this(direccion, propietario, nombreVisible)

    private val miembros: MutableMap<Usuario, RangoUsuario> = mutableMapOf()
    private val historialBaneos: MutableList<RegistroBaneo> = mutableListOf()

    init {
        miembros[owner] = RangoUsuario.OWNER
    }

    /**
     * Añade un nuevo registro de sanción al historial interno del servidor.
     *
     * @param usuarioBaneado Nickname del usuario sancionado.
     * @param responsable Nickname del administrador o propietario que aplicó la sanción.
     * @param motivo Razón del baneo.
     */
    private fun registrarBaneo(usuarioBaneado: String, responsable: String, motivo: String) {
        historialBaneos.add(RegistroBaneo(usuarioBaneado, responsable, motivo))
    }

    // Consultas de lectura y métricas

    /**
     * Devuelve la cantidad total de usuarios registrados en el servidor.
     *
     * @return Número entero de usuarios asociados.
     */
    override fun cantidadUsuarios(): Int = miembros.size

    /**
     * Comprueba si un [Usuario] está registrado en este servidor o posee acceso global [RangoUsuario.DEV].
     *
     * @param usuario Instancia de [Usuario] a verificar.
     * @return `true` si el usuario es miembro del servidor o es [RangoUsuario.DEV]; `false` en caso contrario.
     */
    override fun tieneUsuario(usuario: Usuario): Boolean = miembros.containsKey(usuario) || usuario.esDev()

    /**
     * Obtiene el [RangoUsuario] local asignado a un [Usuario] dentro de este servidor.
     * Un usuario con rango global [RangoUsuario.DEV] mantiene acceso efectivo aunque
     * no figure como miembro, por lo que se le reconoce como [RangoUsuario.OWNER].
     *
     * @param usuario Instancia de [Usuario] a consultar.
     * @return El [RangoUsuario] dentro del servidor, o `null` si no pertenece a la lista local.
     */
    override fun obtenerRangoUsuario(usuario: Usuario): RangoUsuario? =
        miembros[usuario] ?: if (usuario.esDev()) RangoUsuario.OWNER else null

    /**
     * Obtiene una copia de solo lectura con los usuarios miembros y su rango en este servidor.
     *
     * @return Mapa inmutable de [Usuario] a [RangoUsuario].
     */
    fun obtenerMiembros(): Map<Usuario, RangoUsuario> = miembros.toMap()

    /**
     * Obtiene una copia de solo lectura de los usuarios registrados en el servidor.
     *
     * @return Lista inmutable de [Usuario].
     */
    fun obtenerUsuarios(): List<Usuario> = miembros.keys.toList()

    /**
     * Obtiene una copia de solo lectura del historial de baneos aplicados.
     *
     * @return Lista inmutable de [RegistroBaneo].
     */
    fun obtenerHistorialBaneos(): List<RegistroBaneo> = historialBaneos.toList()

    // Gestión lista de usuarios

    /**
     * Autentica a un usuario registrado verificando su contraseña y que no esté baneado en este servidor.
     *
     * @param nickname Nombre de usuario ingresado.
     * @param password Contraseña ingresada.
     * @return `true` si el usuario pertenece al servidor, no tiene rango [RangoUsuario.BANEADO] y su contraseña coincide; `false` en caso contrario.
     */
    override fun autenticarUsuario(nickname: String, password: String): Boolean {
        val nicknameLimpio = nickname.trim()
        val entrada = miembros.entries.find { (user, _) ->
            user.nickname.equals(nicknameLimpio, ignoreCase = true)
        } ?: return false

        val (usuarioRegistrado, rangoEnServidor) = entrada
        return rangoEnServidor != RangoUsuario.BANEADO &&
                usuarioRegistrado.verificarPassword(password)
    }

    /**
     * Vincula un [Usuario] existente al servidor con un rango local válido.
     *
     * @param user Instancia de [Usuario] a agregar.
     * @param rango Rango asignado en este servidor (por defecto [RangoUsuario.NOOB]). No permite [RangoUsuario.OWNER], [RangoUsuario.BANEADO] ni [RangoUsuario.DEV].
     * @return `true` si el usuario fue vinculado; `false` si el rango es inválido o el usuario ya pertenece al servidor.
     */
    fun agregarUsuario(user: Usuario, rango: RangoUsuario = RangoUsuario.NOOB): Boolean {
        if (!rango.esRangoLocal || rango == RangoUsuario.OWNER || rango == RangoUsuario.BANEADO) return false
        if (miembros.containsKey(user)) return false

        miembros[user] = rango
        return true
    }

    /**
     * Cambia el [RangoUsuario] local de un miembro dentro de este servidor.
     *
     * @param nickname Nombre del usuario a modificar.
     * @param nuevoRango Nuevo rango local a asignar (no permite [RangoUsuario.OWNER], [RangoUsuario.BANEADO] ni [RangoUsuario.DEV]).
     * @return `true` si el rango fue actualizado; `false` si el usuario no existe, es el propietario o el rango es restringido.
     */
    fun cambiarRangoUsuario(nickname: String, nuevoRango: RangoUsuario): Boolean {
        if (!nuevoRango.esRangoLocal || nuevoRango == RangoUsuario.OWNER || nuevoRango == RangoUsuario.BANEADO) return false
        val nicknameLimpio = nickname.trim()
        val user = miembros.keys.find { it.nickname.equals(nicknameLimpio, ignoreCase = true) } ?: return false
        val rangoActual = miembros[user]

        if (rangoActual == RangoUsuario.OWNER || rangoActual == RangoUsuario.BANEADO) return false

        miembros[user] = nuevoRango
        return true
    }

    /**
     * Desvincula a un usuario del servidor por su nickname, protegiendo siempre al [RangoUsuario.OWNER].
     *
     * @param nickname Nombre del usuario a eliminar.
     * @return `true` si fue removido; `false` si no existe o es el propietario del servidor.
     */
    fun eliminarUsuario(nickname: String): Boolean {
        val nicknameLimpio = nickname.trim()
        val user = miembros.keys.find { it.nickname.equals(nicknameLimpio, ignoreCase = true) } ?: return false
        if (miembros[user] == RangoUsuario.OWNER) return false

        return miembros.remove(user) != null
    }

    /**
     * Sanciona a un miembro asignándole el rango [RangoUsuario.BANEADO] en este servidor
     * y dejando constancia en el historial.
     *
     * @param nickname Nombre del usuario a sancionar.
     * @param responsable Nombre de quien ejecuta la sanción.
     * @param motivo Razón del baneo.
     * @return `true` si el baneo se aplicó; `false` si el usuario no existe, ya está baneado o es el propietario.
     */
    fun banearUsuario(nickname: String, responsable: String, motivo: String): Boolean {
        val nicknameLimpio = nickname.trim()
        val user = miembros.keys.find { it.nickname.equals(nicknameLimpio, ignoreCase = true) } ?: return false
        val rangoActual = miembros[user]

        if (rangoActual == RangoUsuario.OWNER || rangoActual == RangoUsuario.BANEADO) {
            return false
        }

        miembros[user] = RangoUsuario.BANEADO
        registrarBaneo(user.nickname, responsable.trim(), motivo.trim())
        return true
    }
}