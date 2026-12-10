package cl.ucm.villagermanagement.data

import cl.ucm.villagermanagement.models.MundoFactory
import cl.ucm.villagermanagement.models.user.RegistroBaneo
import cl.ucm.villagermanagement.models.user.Usuario
import cl.ucm.villagermanagement.models.villager.Aldeano
import cl.ucm.villagermanagement.models.villager.Trade
import cl.ucm.villagermanagement.models.villager.TipoProfesion
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cuenta global registrada en el sistema.
 *
 * @property nickname Nombre único de la cuenta.
 * @property passwordHash Hash PBKDF2 con sal, nunca la contraseña en texto plano.
 * @property rango Rango global de la cuenta (`NOOB` o `DEV`).
 * @property baneado Indica si el inicio de sesión global está bloqueado.
 */
data class UsuarioRegistro(val nickname: String, val passwordHash: String, val rango: String, val baneado: Boolean = false)

/**
 * Intercambio persistido de un aldeano.
 *
 * @property itemPago Objeto que el jugador entrega en el intercambio.
 * @property cantidadPago Cantidad del objeto entregado por el jugador.
 * @property itemVenta Objeto que el aldeano entrega al jugador.
 * @property cantidadVenta Cantidad del objeto entregado por el aldeano.
 */
data class TradeRegistro(val itemPago: String, val cantidadPago: Int, val itemVenta: String, val cantidadVenta: Int)

/**
 * Aldeano persistido dentro de un mundo.
 *
 * @property id Identificador único del aldeano dentro del mundo.
 * @property nombre Nombre visible del aldeano.
 * @property profesion Nombre técnico de la [TipoProfesion] (por ejemplo, `FARMER`).
 * @property x Coordenada X de la posición.
 * @property y Coordenada Y de la posición.
 * @property z Coordenada Z de la posición.
 * @property trades Tradeos registrados para el aldeano.
 */
data class AldeanoRegistro(
    val id: Int, val nombre: String, val profesion: String, val x: Int, val y: Int, val z: Int,
    val trades: List<TradeRegistro> = emptyList()
)

/**
 * Mundo persistido junto con todos los datos que dependen de él.
 *
 * @property id Identificador único del mundo.
 * @property nombre Nombre visible; `null` si el mundo no tiene nombre.
 * @property ip Dirección IP o `localhost`.
 * @property tipo Modalidad del mundo (`Singleplayer` o `Multiplayer`).
 * @property propietario Nickname del usuario propietario.
 * @property aldeanos Aldeanos registrados en el mundo.
 * @property miembros Nicknames y rangos locales de los miembros.
 * @property historialBaneos Baneos locales aplicados en el mundo.
 */
data class MundoRegistro(
    val id: Int, val nombre: String?, val ip: String, val tipo: String, val propietario: String,
    val aldeanos: List<AldeanoRegistro>, val miembros: Map<String, String> = emptyMap(),
    val historialBaneos: List<RegistroBaneo> = emptyList()
)

/**
 * Participación de un usuario en un mundo específico junto a su rango local.
 *
 * @property mundoId Identificador del mundo.
 * @property nombreMundo Nombre visible del mundo o su IP si no tiene nombre.
 * @property tipo Modalidad del mundo.
 * @property rango Rango local del usuario en ese mundo.
 */
data class MembresiaMundo(
    val mundoId: Int,
    val nombreMundo: String,
    val tipo: String,
    val rango: String
)

/** Resultado de un intento de autenticación, diferenciando credenciales inválidas de cuentas baneadas. */
sealed interface ResultadoLogin {
    data class Exito(val usuario: UsuarioRegistro) : ResultadoLogin
    data class Baneado(val motivo: String?) : ResultadoLogin
    data object CredencialesInvalidas : ResultadoLogin
}

/** Listener del patrón Observer para notificar cambios a la interfaz. */
fun interface CambioListener { fun alCambiar() }

/**
 * Repositorio central de la aplicación. Conserva las reglas del dominio y sincroniza
 * cada modificación con el archivo local mediante [ArchivoFacade].
 */
class GestorDatos(private val archivos: ArchivoFacade = ArchivoFacade()) {
    private val usuarios = mutableListOf<UsuarioRegistro>()
    private val mundos = mutableListOf<MundoRegistro>()
    private val historialBaneosGlobal = mutableListOf<RegistroBaneo>()
    private val listeners = mutableListOf<CambioListener>()
    private var siguienteMundoId = 1
    private var siguienteAldeanoId = 1
    /** Mensaje de la última carga fallida, o `null` si la carga fue correcta. */
    var errorCarga: String? = null
        private set

    init { cargar() }

    /**
     * Registra un observador que será notificado después de cada cambio persistido.
     *
     * @param listener Observador a agregar; se ignora si ya está registrado.
     */
    fun observar(listener: CambioListener) { if (!listeners.contains(listener)) listeners.add(listener) }
    /**
     * Elimina un observador previamente registrado.
     *
     * @param listener Observador a quitar.
     */
    fun dejarDeObservar(listener: CambioListener) { listeners.remove(listener) }
    /**
     * Devuelve una copia de los mundos registrados.
     *
     * @return Lista inmutable de [MundoRegistro].
     */
    fun listar(): List<MundoRegistro> = mundos.toList()
    /**
     * Devuelve una copia de las cuentas registradas.
     *
     * @return Lista inmutable de [UsuarioRegistro].
     */
    fun listarUsuarios(): List<UsuarioRegistro> = usuarios.toList()

    /**
     * Devuelve una copia del historial global de baneos aplicados desde `Settings`.
     *
     * @return Lista inmutable de [RegistroBaneo].
     */
    fun historialBaneosGlobal(): List<RegistroBaneo> = historialBaneosGlobal.toList()

    /**
     * Devuelve una copia del historial de baneos locales de un mundo.
     *
     * @param mundoId Identificador del mundo.
     * @return Lista de sanciones; vacía si el mundo no existe o no es `Multiplayer`.
     */
    fun historialBaneosDeMundo(mundoId: Int): List<RegistroBaneo> =
        mundos.firstOrNull { it.id == mundoId && it.tipo == "Multiplayer" }?.historialBaneos.orEmpty()

    /**
     * Limpia el historial global conservando únicamente el último registro de cada
     * cuenta que sigue baneada. No modifica el estado de baneo de las cuentas.
     *
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun limpiarHistorialBaneosGlobal() {
        val activos = usuarios.filter { it.baneado }.map { it.nickname.lowercase() }.toSet()
        val conservados = conservarUltimoPorUsuario(historialBaneosGlobal, activos)
        if (conservados == historialBaneosGlobal) return
        historialBaneosGlobal.clear()
        historialBaneosGlobal.addAll(conservados)
        guardarYNotificar()
    }

    /**
     * Limpia el historial local de un mundo conservando únicamente el último registro
     * de cada miembro que sigue baneado. No modifica las membresías.
     *
     * @param mundoId Identificador del mundo.
     * @throws IllegalArgumentException Si el mundo no existe o no es `Multiplayer`.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun limpiarHistorialBaneosDeMundo(mundoId: Int) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val mundo = mundos[i]
        require(mundo.tipo == "Multiplayer") { "Solo los mundos Multiplayer tienen historial de baneos." }
        val activos = mundo.miembros.filterValues { it == "BANEADO" }.keys.map { it.lowercase() }.toSet()
        val conservados = conservarUltimoPorUsuario(mundo.historialBaneos, activos)
        if (conservados == mundo.historialBaneos) return
        mundos[i] = mundo.copy(historialBaneos = conservados)
        guardarYNotificar()
    }

    /** Conserva el último registro de cada usuario activo, descartando el resto. */
    private fun conservarUltimoPorUsuario(
        registros: List<RegistroBaneo>,
        activos: Set<String>
    ): List<RegistroBaneo> {
        val ultimos = LinkedHashMap<String, RegistroBaneo>()
        registros.forEach { registro ->
            val clave = registro.usuarioBaneado.lowercase()
            if (clave in activos) {
                ultimos.remove(clave)
                ultimos[clave] = registro
            }
        }
        return ultimos.values.toList()
    }

    /**
     * Obtiene todos los mundos (`Singleplayer` y `Multiplayer`) donde participa un usuario
     * junto con el rango local asignado en cada uno.
     *
     * @param nickname Nickname de la cuenta a consultar.
     * @return Lista de membresías; vacía si el usuario no participa en ningún mundo.
     */
    fun obtenerMundosDeUsuario(nickname: String): List<MembresiaMundo> {
        return mundos.mapNotNull { mundo ->
            val rangoEnMundo = when {
                mundo.propietario.equals(nickname, true) -> "OWNER"
                else -> mundo.miembros.entries.firstOrNull { it.key.equals(nickname, true) }?.value
            } ?: return@mapNotNull null

            MembresiaMundo(
                mundoId = mundo.id,
                nombreMundo = mundo.nombre ?: mundo.ip,
                tipo = mundo.tipo,
                rango = rangoEnMundo
            )
        }
    }

    /**
     * Registra una cuenta nueva con estado estándar (`NOOB`).
     *
     * @param nickname Nickname único de la cuenta.
     * @param password Contraseña en texto plano; se almacena como hash PBKDF2.
     * @return La cuenta creada.
     * @throws IllegalArgumentException Si el nickname está vacío, la contraseña tiene
     *   menos de cuatro caracteres o el nickname ya existe.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun registrar(nickname: String, password: String): UsuarioRegistro {
        require(nickname.isNotBlank()) { "El usuario no puede estar vacío." }
        require(password.length >= 4) { "La contraseña debe tener al menos 4 caracteres." }
        require(usuarios.none { it.nickname.equals(nickname.trim(), true) }) { "Ese usuario ya existe." }
        val cuenta = UsuarioRegistro(nickname.trim(), hashPassword(password), "NOOB")
        usuarios.add(cuenta)
        guardarYNotificar()
        return cuenta
    }

    /**
     * Autentica una cuenta distinguiendo entre credenciales inválidas y una cuenta baneada.
     * El motivo del baneo solo se revela cuando la contraseña es correcta.
     *
     * @param nickname Nickname de la cuenta.
     * @param password Contraseña en texto plano a verificar.
     * @return [ResultadoLogin.Exito], [ResultadoLogin.Baneado] o
     *   [ResultadoLogin.CredencialesInvalidas] según corresponda.
     */
    fun autenticar(nickname: String, password: String): ResultadoLogin {
        val usuario = usuarios.firstOrNull {
            it.nickname == nickname.trim() && verificarPassword(password, it.passwordHash)
        } ?: return ResultadoLogin.CredencialesInvalidas

        if (!usuario.baneado) return ResultadoLogin.Exito(usuario)

        val ultimoBaneo = historialBaneosGlobal.lastOrNull {
            it.usuarioBaneado.equals(usuario.nickname, true)
        }
        return ResultadoLogin.Baneado(ultimoBaneo?.motivo)
    }

    /**
     * Bloquea el inicio de sesión global de una cuenta estándar y registra la sanción
     * en el historial global con el responsable y el motivo indicados.
     *
     * @param nickname Nickname de la cuenta a banear.
     * @param responsable Nickname de quien aplica la sanción.
     * @param motivo Motivo del baneo; si está vacío se usa un texto genérico.
     * @throws IllegalArgumentException Si la cuenta no existe o es `DEV`.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun banear(nickname: String, responsable: String, motivo: String = "") {
        val i = usuarios.indexOfFirst { it.nickname.equals(nickname, true) }
        require(i >= 0) { "No existe ese usuario." }
        require(usuarios[i].rango != "DEV") { "No se puede banear a una cuenta Dev." }
        if (!usuarios[i].baneado) {
            usuarios[i] = usuarios[i].copy(baneado = true)
            historialBaneosGlobal.add(RegistroBaneo(usuarios[i].nickname, normalizarResponsable(responsable), normalizarMotivo(motivo)))
        }
        guardarYNotificar()
    }

    /**
     * Restablece el acceso de una cuenta previamente baneada.
     *
     * @param nickname Nickname de la cuenta a desbanear.
     * @throws IllegalArgumentException Si la cuenta no existe.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun desbanear(nickname: String) {
        val i = usuarios.indexOfFirst { it.nickname.equals(nickname, true) }
        require(i >= 0) { "No existe ese usuario." }
        usuarios[i] = usuarios[i].copy(baneado = false)
        guardarYNotificar()
    }

    /**
     * Crea un mundo, valida su modalidad mediante [MundoFactory] y asigna el rango
     * `OWNER` al creador.
     *
     * @param nombre Nombre visible; obligatorio para `Singleplayer` y opcional para `Multiplayer`.
     * @param ip Dirección IP; para `Singleplayer` se usa `localhost` si está vacía.
     * @param tipo Modalidad del mundo: `Singleplayer` o `Multiplayer`.
     * @param propietario Nickname de la cuenta propietaria.
     * @return El mundo creado.
     * @throws IllegalArgumentException Si la modalidad o los datos del mundo no son válidos.
     * @throws IllegalStateException Si la cuenta propietaria no existe o falla el guardado.
     */
    fun crearMundo(nombre: String?, ip: String, tipo: String, propietario: String): MundoRegistro {
        val user = usuarios.firstOrNull { it.nickname.equals(propietario, true) } ?: error("Usuario no encontrado.")
        val mundoDominio = MundoFactory.crear(tipo, nombre, ip, Usuario(user.nickname, user.passwordHash))
        val mundo = MundoRegistro(siguienteMundoId++, mundoDominio.nombre, mundoDominio.ip, tipo, user.nickname, emptyList(), mapOf(user.nickname to "OWNER"))
        mundos.add(mundo)
        guardarYNotificar()
        return mundo
    }

    /**
     * Actualiza nombre, IP y modalidad de un mundo existente, validando con [MundoFactory].
     *
     * @param id Identificador del mundo.
     * @param nombre Nuevo nombre visible.
     * @param ip Nueva dirección IP.
     * @param tipo Nueva modalidad: `Singleplayer` o `Multiplayer`.
     * @throws IllegalArgumentException Si el mundo no existe o los datos no son válidos.
     * @throws IllegalStateException Si no se encuentra la cuenta propietaria o falla el guardado.
     */
    fun actualizarMundo(id: Int, nombre: String?, ip: String, tipo: String) {
        val i = mundos.indexOfFirst { it.id == id }; require(i >= 0) { "No se encontró el mundo." }
        val anterior = mundos[i]
        val cuentaPropietaria = usuarios.firstOrNull { it.nickname.equals(anterior.propietario, true) }
            ?: error("No se encontró la cuenta propietaria del mundo.")
        val mundoDominio = MundoFactory.crear(tipo, nombre, ip, Usuario(cuentaPropietaria.nickname, cuentaPropietaria.passwordHash))
        val miembros = if (tipo == "Singleplayer") mapOf(anterior.propietario to "OWNER") else anterior.miembros
        val historialBaneos = if (tipo == "Singleplayer") emptyList() else anterior.historialBaneos
        mundos[i] = anterior.copy(
            nombre = mundoDominio.nombre,
            ip = mundoDominio.ip,
            tipo = tipo,
            miembros = miembros,
            historialBaneos = historialBaneos
        )
        guardarYNotificar()
    }

    /**
     * Elimina un mundo y todos sus aldeanos, tradeos y membresías asociadas.
     *
     * @param id Identificador del mundo.
     * @throws IllegalArgumentException Si el mundo no existe.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun eliminarMundo(id: Int) { require(mundos.removeAll { it.id == id }) { "No se encontró el mundo." }; guardarYNotificar() }

    /**
     * Incorpora un usuario registrado a un mundo `Multiplayer` con un rango local.
     *
     * @param mundoId Identificador del mundo.
     * @param nickname Nickname del usuario a incorporar.
     * @param rango Rango local: `NOOB`, `PRO` o `ADMIN`.
     * @throws IllegalArgumentException Si el mundo no es `Multiplayer`, el rango no es
     *   asignable o el usuario ya pertenece al mundo.
     * @throws IllegalStateException Si el usuario no existe o falla el guardado.
     */
    fun agregarMiembro(mundoId: Int, nickname: String, rango: String) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val usuarioRegistrado = usuarios.firstOrNull { it.nickname.equals(nickname, true) }
            ?: error("El usuario no está registrado.")
        require(rango in setOf("NOOB", "PRO", "ADMIN")) { "Rango local no válido." }
        val mundo = mundos[i]; require(mundo.tipo == "Multiplayer") { "Solo los mundos Multiplayer admiten miembros." }
        require(mundo.miembros.keys.none { it.equals(usuarioRegistrado.nickname, true) }) { "El usuario ya pertenece al mundo." }
        mundos[i] = mundo.copy(miembros = mundo.miembros + (usuarioRegistrado.nickname to rango)); guardarYNotificar()
    }

    /**
     * Cambia el rango local de un miembro sin permitir modificar al propietario ni
     * asignar `DEV`.
     *
     * @param mundoId Identificador del mundo.
     * @param nickname Nickname del miembro.
     * @param rango Nuevo rango local: `NOOB`, `PRO` o `ADMIN`.
     * @throws IllegalArgumentException Si el mundo o el miembro no existen, el rango
     *   no es válido o se intenta modificar al propietario.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun cambiarRangoMiembro(mundoId: Int, nickname: String, rango: String) {
        require(rango in setOf("NOOB", "PRO", "ADMIN")) { "Rango local no válido." }
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val mundo = mundos[i]
        require(!mundo.propietario.equals(nickname, true)) { "El rango del propietario no se puede modificar." }
        require(mundo.miembros.keys.any { it.equals(nickname, true) }) { "El usuario no pertenece al mundo." }
        val clave = mundo.miembros.keys.first { it.equals(nickname, true) }
        mundos[i] = mundo.copy(miembros = mundo.miembros + (clave to rango))
        guardarYNotificar()
    }

    /**
     * Banea a un usuario únicamente dentro del mundo seleccionado y guarda la sanción
     * en el historial local de ese mundo.
     *
     * @param mundoId Identificador del mundo.
     * @param nickname Nickname del miembro a banear.
     * @param responsable Nickname de quien aplica la sanción.
     * @param motivo Motivo del baneo; si está vacío se usa un texto genérico.
     * @throws IllegalArgumentException Si el mundo no es `Multiplayer`, el usuario no
     *   pertenece al mundo, es el propietario o ya está baneado.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun banearMiembro(mundoId: Int, nickname: String, responsable: String, motivo: String = "") {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val mundo = mundos[i]
        require(mundo.tipo == "Multiplayer") { "Solo los mundos Multiplayer admiten baneos de miembros." }
        require(!mundo.propietario.equals(nickname, true)) { "No se puede banear al propietario." }
        require(mundo.miembros.keys.any { it.equals(nickname, true) }) { "El usuario no pertenece al mundo." }
        val clave = mundo.miembros.keys.first { it.equals(nickname, true) }
        require(mundo.miembros[clave] != "BANEADO") { "El usuario ya está baneado en este mundo." }
        val registro = RegistroBaneo(clave, normalizarResponsable(responsable), normalizarMotivo(motivo))
        mundos[i] = mundo.copy(
            miembros = mundo.miembros + (clave to "BANEADO"),
            historialBaneos = mundo.historialBaneos + registro
        )
        guardarYNotificar()
    }

    /**
     * Restablece el acceso de un usuario baneado en el mundo con rango `NOOB`.
     *
     * @param mundoId Identificador del mundo.
     * @param nickname Nickname del miembro a desbanear.
     * @throws IllegalArgumentException Si el mundo no existe o el usuario no está baneado.
     * @throws IllegalStateException Si el usuario no pertenece al mundo o falla el guardado.
     */
    fun desbanearMiembro(mundoId: Int, nickname: String) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val mundo = mundos[i]
        val clave = mundo.miembros.keys.firstOrNull { it.equals(nickname, true) } ?: error("El usuario no pertenece al mundo.")
        require(mundo.miembros[clave] == "BANEADO") { "El usuario no está baneado en este mundo." }
        mundos[i] = mundo.copy(miembros = mundo.miembros + (clave to "NOOB"))
        guardarYNotificar()
    }

    /**
     * Quita a un miembro sin permitir eliminar al propietario del mundo.
     *
     * @param mundoId Identificador del mundo.
     * @param nickname Nickname del miembro a quitar.
     * @throws IllegalArgumentException Si el mundo no existe, el usuario es el
     *   propietario o no pertenece al mundo.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun eliminarMiembro(mundoId: Int, nickname: String) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val mundo = mundos[i]
        require(!mundo.propietario.equals(nickname, true)) { "No se puede quitar al propietario del mundo." }
        require(mundo.miembros.keys.any { it.equals(nickname, true) }) { "El usuario no pertenece al mundo." }
        mundos[i] = mundo.copy(miembros = mundo.miembros.filterKeys { !it.equals(nickname, true) })
        guardarYNotificar()
    }

    /**
     * Registra un aldeano en el mundo indicado y asigna un identificador.
     *
     * @param mundoId Identificador del mundo.
     * @param nombre Nombre visible del aldeano.
     * @param profesion Nombre técnico o visible de la profesión.
     * @param x Coordenada X.
     * @param y Coordenada Y.
     * @param z Coordenada Z.
     * @return El aldeano creado.
     * @throws IllegalArgumentException Si el nombre está vacío, las coordenadas no son
     *   válidas o el mundo no existe.
     * @throws IllegalStateException Si la profesión no es válida o falla el guardado.
     */
    fun agregarAldeano(mundoId: Int, nombre: String, profesion: String, x: Int, y: Int, z: Int): AldeanoRegistro {
        require(nombre.isNotBlank()) { "El nombre del aldeano es obligatorio." }
        val tipoProfesion = TipoProfesion.buscarPorNombre(profesion) ?: error("Profesión no válida.")
        Aldeano(nombre, tipoProfesion, intArrayOf(x, y, z))
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "Selecciona un mundo válido." }
        val aldeano = AldeanoRegistro(siguienteAldeanoId++, nombre.trim(), tipoProfesion.name, x, y, z)
        mundos[i] = mundos[i].copy(aldeanos = mundos[i].aldeanos + aldeano); guardarYNotificar(); return aldeano
    }

    /**
     * Actualiza los atributos del aldeano y limpia sus tradeos si cambia de profesión.
     *
     * @param mundoId Identificador del mundo.
     * @param aldeanoId Identificador del aldeano.
     * @param nombre Nuevo nombre visible.
     * @param profesion Nueva profesión.
     * @param x Nueva coordenada X.
     * @param y Nueva coordenada Y.
     * @param z Nueva coordenada Z.
     * @throws IllegalArgumentException Si el nombre está vacío, las coordenadas no son
     *   válidas, el aldeano no existe o se intenta cambiar la profesión de un `NITWIT`.
     * @throws IllegalStateException Si la profesión no es válida o falla el guardado.
     */
    fun actualizarAldeano(mundoId: Int, aldeanoId: Int, nombre: String, profesion: String, x: Int, y: Int, z: Int) {
        require(nombre.isNotBlank()) { "El nombre del aldeano es obligatorio." }
        val prof = TipoProfesion.buscarPorNombre(profesion) ?: error("Profesión no válida.")
        Aldeano(nombre, prof, intArrayOf(x, y, z))
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val mundo = mundos[i]; require(mundo.aldeanos.any { it.id == aldeanoId }) { "No se encontró el aldeano." }
        val aldeanoActual = mundo.aldeanos.first { it.id == aldeanoId }
        require(aldeanoActual.profesion != "NITWIT" || prof == TipoProfesion.NITWIT) { "Un Nitwit no puede adquirir una profesión." }
        mundos[i] = mundo.copy(aldeanos = mundo.aldeanos.map { a ->
            if (a.id == aldeanoId) a.copy(nombre = nombre.trim(), profesion = prof.name, x = x, y = y, z = z,
                trades = if (a.profesion != prof.name) emptyList() else a.trades) else a
        }); guardarYNotificar()
    }

    /**
     * Elimina un aldeano junto con todos sus tradeos.
     *
     * @param mundoId Identificador del mundo.
     * @param aldeanoId Identificador del aldeano.
     * @throws IllegalArgumentException Si el mundo o el aldeano no existen.
     * @throws IllegalStateException Si falla el guardado de los cambios.
     */
    fun eliminarAldeano(mundoId: Int, aldeanoId: Int) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val m = mundos[i]; require(m.aldeanos.any { it.id == aldeanoId }) { "No se encontró el aldeano." }
        mundos[i] = m.copy(aldeanos = m.aldeanos.filterNot { it.id == aldeanoId }); guardarYNotificar()
    }

    /**
     * Agrega un tradeo válido a un aldeano que puede comerciar.
     *
     * @param mundoId Identificador del mundo.
     * @param aldeanoId Identificador del aldeano.
     * @param pago Objeto que entrega el jugador.
     * @param cantPago Cantidad del objeto entregado.
     * @param venta Objeto que entrega el aldeano.
     * @param cantVenta Cantidad del objeto ofrecido.
     * @throws IllegalArgumentException Si el mundo no existe, el aldeano no puede
     *   comerciar, los datos del tradeo no son válidos o el tradeo ya existe.
     * @throws IllegalStateException Si el aldeano no existe o falla el guardado.
     */
    fun agregarTrade(mundoId: Int, aldeanoId: Int, pago: String, cantPago: Int, venta: String, cantVenta: Int) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val m = mundos[i]; val a = m.aldeanos.firstOrNull { it.id == aldeanoId } ?: error("No se encontró el aldeano.")
        require(a.profesion != "NONE" && a.profesion != "NITWIT") { "Este aldeano no puede comerciar." }
        val modeloTrade = validarTrade(pago, cantPago, venta, cantVenta)
        require(a.trades.none { mismoTrade(it, modeloTrade) }) { "Ese tradeo ya existe." }
        val trade = TradeRegistro(modeloTrade.itemRequerido, modeloTrade.cantidadRequerida,
            modeloTrade.itemOfrecido, modeloTrade.cantidadOfrecida)
        mundos[i] = m.copy(aldeanos = m.aldeanos.map { if (it.id == aldeanoId) it.copy(trades = it.trades + trade) else it })
        guardarYNotificar()
    }

    /**
     * Actualiza un tradeo existente conservando el resto del historial del aldeano.
     *
     * @param mundoId Identificador del mundo.
     * @param aldeanoId Identificador del aldeano.
     * @param indice Índice base cero del tradeo.
     * @param pago Nuevo objeto entregado por el jugador.
     * @param cantPago Nueva cantidad entregada.
     * @param venta Nuevo objeto entregado por el aldeano.
     * @param cantVenta Nueva cantidad ofrecida.
     * @throws IllegalArgumentException Si el mundo no existe, el aldeano no puede
     *   comerciar, el índice no es válido, los datos no son válidos o el tradeo
     *   duplicaría a otro.
     * @throws IllegalStateException Si el aldeano no existe o falla el guardado.
     */
    fun actualizarTrade(mundoId: Int, aldeanoId: Int, indice: Int, pago: String, cantPago: Int, venta: String, cantVenta: Int) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val m = mundos[i]; val a = m.aldeanos.firstOrNull { it.id == aldeanoId } ?: error("No se encontró el aldeano.")
        require(a.profesion != "NONE" && a.profesion != "NITWIT") { "Este aldeano no puede comerciar." }
        require(indice in a.trades.indices) { "Tradeo no encontrado." }
        val modeloTrade = validarTrade(pago, cantPago, venta, cantVenta)
        require(a.trades.filterIndexed { posicion, _ -> posicion != indice }.none { mismoTrade(it, modeloTrade) }) {
            "Ese tradeo ya existe."
        }
        val actualizado = TradeRegistro(modeloTrade.itemRequerido, modeloTrade.cantidadRequerida,
            modeloTrade.itemOfrecido, modeloTrade.cantidadOfrecida)
        mundos[i] = m.copy(aldeanos = m.aldeanos.map { aldeano ->
            if (aldeano.id != aldeanoId) aldeano
            else aldeano.copy(trades = aldeano.trades.mapIndexed { posicion, trade ->
                if (posicion == indice) actualizado else trade
            })
        })
        guardarYNotificar()
    }

    /** Construye el modelo de dominio de un tradeo para reutilizar sus validaciones. */
    private fun validarTrade(pago: String, cantPago: Int, venta: String, cantVenta: Int): Trade {
        val nombrePago = pago.trim()
        val nombreVenta = venta.trim()
        return Trade(nombrePago, cantPago, nombreVenta, cantVenta)
    }

    /** Compara dos tradeos con la misma tolerancia de mayúsculas usada en la interfaz. */
    private fun mismoTrade(registro: TradeRegistro, modelo: Trade): Boolean =
        registro.itemPago.equals(modelo.itemRequerido, true) &&
                registro.cantidadPago == modelo.cantidadRequerida &&
                registro.itemVenta.equals(modelo.itemOfrecido, true) &&
                registro.cantidadVenta == modelo.cantidadOfrecida

    /**
     * Elimina un tradeo por su índice dentro del aldeano.
     *
     * @param mundoId Identificador del mundo.
     * @param aldeanoId Identificador del aldeano.
     * @param indice Índice base cero del tradeo.
     * @throws IllegalArgumentException Si el mundo no existe o el índice no es válido.
     * @throws IllegalStateException Si el aldeano no existe o falla el guardado.
     */
    fun eliminarTrade(mundoId: Int, aldeanoId: Int, indice: Int) {
        val i = mundos.indexOfFirst { it.id == mundoId }; require(i >= 0) { "No se encontró el mundo." }
        val m = mundos[i]; val a = m.aldeanos.firstOrNull { it.id == aldeanoId } ?: error("No se encontró el aldeano.")
        require(indice in a.trades.indices) { "Tradeo no encontrado." }
        mundos[i] = m.copy(aldeanos = m.aldeanos.map { if (it.id == aldeanoId) it.copy(trades = it.trades.filterIndexed { idx, _ -> idx != indice }) else it })
        guardarYNotificar()
    }

    /** Genera un hash PBKDF2 con sal aleatoria para no mantener contraseñas en texto plano. */
    private fun hashPassword(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        val hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash)
    }

    /** Compara una contraseña ingresada con el hash PBKDF2 almacenado. */
    private fun verificarPassword(password: String, almacenado: String): Boolean {
        return try {
            val partes = almacenado.split('$')
            if (partes.size != 2) return false
            val salt = Base64.getDecoder().decode(partes[0])
            val esperado = Base64.getDecoder().decode(partes[1])
            val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
            val calculado = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            spec.clearPassword()
            java.security.MessageDigest.isEqual(esperado, calculado)
        } catch (_: Exception) { false }
    }

    /** Normaliza el motivo de una sanción para respetar las validaciones del dominio. */
    private fun normalizarMotivo(motivo: String): String =
        motivo.trim().ifBlank { "Sin motivo especificado" }

    /** Normaliza el responsable de una sanción para respetar las validaciones del dominio. */
    private fun normalizarResponsable(responsable: String): String =
        responsable.trim().ifBlank { "Sistema" }

    /**
     * Persiste el estado actual y notifica a los observadores. Si el guardado falla,
     * recarga desde disco para descartar cambios parciales y propaga un
     * [IllegalStateException].
     */
    private fun guardarYNotificar() {
        try {
            guardar()
            listeners.toList().forEach { it.alCambiar() }
        } catch (e: Exception) {
            cargar()
            throw IllegalStateException("No se pudieron guardar los cambios: ${e.message}", e)
        }
    }

    /**
     * Serializa cuentas, historial global, mundos, miembros, baneos locales, aldeanos y
     * tradeos en filas tipadas (`U`, `BG`, `M`, `R`, `BL`, `A`, `T`) para [ArchivoFacade].
     */
    private fun guardar() {
        val filas = mutableListOf<List<String>>()
        usuarios.forEach { filas.add(listOf("U", it.nickname, it.passwordHash, it.rango, it.baneado.toString())) }
        historialBaneosGlobal.forEach { r ->
            filas.add(listOf("BG", r.usuarioBaneado, r.responsable, r.motivo))
        }
        mundos.forEach { m ->
            filas.add(listOf("M", m.id.toString(), m.nombre.orEmpty(), m.ip, m.tipo, m.propietario))
            m.miembros.forEach { (nick, rango) -> filas.add(listOf("R", m.id.toString(), nick, rango)) }
            if (m.tipo == "Multiplayer") {
                m.historialBaneos.forEach { r ->
                    filas.add(listOf("BL", m.id.toString(), r.usuarioBaneado, r.responsable, r.motivo))
                }
            }
            m.aldeanos.forEach { a ->
                filas.add(listOf("A", m.id.toString(), a.id.toString(), a.nombre, a.profesion, a.x.toString(), a.y.toString(), a.z.toString()))
                a.trades.forEach { t -> filas.add(listOf("T", m.id.toString(), a.id.toString(), t.itemPago, t.cantidadPago.toString(), t.itemVenta, t.cantidadVenta.toString())) }
            }
        }
        archivos.escribir(filas)
    }

    /** Migra las cuentas y aldeanos de los TXT de la versión de consola a un mundo Multiplayer inicial. */
    private fun cargarDatosLegados() {
        val lineasUsuarios = javaClass.getResourceAsStream("/data/usuarios-legado.txt")
            ?.bufferedReader()?.use { it.readLines() }.orEmpty()
        val lineasAldeanos = javaClass.getResourceAsStream("/data/aldeanos-legado.txt")
            ?.bufferedReader()?.use { it.readLines() }.orEmpty()

        usuarios.clear()
        historialBaneosGlobal.clear()
        // Cuenta global de desarrollador heredada con rango DEV; en los mundos usa rangos locales.
        usuarios.add(UsuarioRegistro("Notch", hashPassword("maincra"), "DEV"))
        val rangosImportados = mutableMapOf("Notch" to "ADMIN")

        lineasUsuarios.forEach { linea ->
            val partes = linea.split(',')
            if (partes.size >= 3 && usuarios.none { it.nickname.equals(partes[1].trim(), true) }) {
                val nick = partes[1].trim()
                val rangoOriginal = partes[0].trim()
                val rangoLocal = when (rangoOriginal.lowercase()) {
                    "pro" -> "PRO"
                    "admin" -> "ADMIN"
                    else -> "NOOB"
                }
                rangosImportados[nick] = rangoLocal
                usuarios.add(UsuarioRegistro(nick, hashPassword(partes[2].trim()), "NOOB",
                    rangoOriginal.equals("Baneado", true)))
            }
        }

        val propietario = usuarios.firstOrNull { rangosImportados[it.nickname] == "PRO" } ?: run {
            val fallback = UsuarioRegistro("Administrador", hashPassword("admin123"), "NOOB")
            usuarios.add(fallback)
            fallback
        }
        val aldeanosImportados = lineasAldeanos.mapIndexedNotNull { index, linea ->
            val partes = linea.split(',')
            if (partes.size < 3) return@mapIndexedNotNull null
            val estado = partes[0].trim()
            val nombre = partes[1].trim()
            val coordenadas = Regex("[xyz]=(-?\\d+)").findAll(partes[2]).map { it.groupValues[1].toInt() }.toList()
            if (coordenadas.size != 3) return@mapIndexedNotNull null
            val profesion = when {
                estado.equals("Nitwit", true) -> "NITWIT"
                estado.equals("Cesante", true) -> "NONE"
                else -> when (partes.getOrNull(3)?.trim()?.lowercase()) {
                    "librero" -> "LIBRARIAN"
                    "herrero de armas" -> "WEAPONSMITH"
                    "armero" -> "ARMORER"
                    "granjero" -> "FARMER"
                    else -> "NONE"
                }
            }
            AldeanoRegistro(index + 1, nombre, profesion, coordenadas[0], coordenadas[1], coordenadas[2])
        }
        val usuarioDominio = Usuario(propietario.nickname, propietario.passwordHash)
        MundoFactory.crear("Multiplayer", "Mundo importado", "localhost", usuarioDominio)
        val miembros = linkedMapOf(propietario.nickname to "OWNER")
        usuarios.filter { !it.nickname.equals(propietario.nickname, true) }.forEach { user ->
            miembros[user.nickname] = rangosImportados[user.nickname] ?: "NOOB"
        }
        mundos.clear()
        mundos.add(MundoRegistro(1, "Mundo importado", "localhost", "Multiplayer", propietario.nickname,
            aldeanosImportados, miembros))
        siguienteMundoId = 2
        siguienteAldeanoId = (aldeanosImportados.maxOfOrNull { it.id } ?: 0) + 1
    }

    /**
     * Carga el estado desde disco con política tolerante: omite filas con formato
     * inválido y mantiene las colecciones vacías si el archivo no existe. Solo ante un
     * error inesperado registra el mensaje en [errorCarga] y limpia las colecciones.
     */
    private fun cargar() {
        errorCarga = null
        try {
            val rows = archivos.leer()
            if (rows.isEmpty() && !archivos.existe()) {
                cargarDatosLegados()
                guardar()
                return
            }
            usuarios.clear()
            usuarios.addAll(
                rows.filter { it.firstOrNull() == "U" }.mapNotNull { fila ->
                    if (fila.size < 3) return@mapNotNull null
                    val nick = fila[1]
                    val rango = fila.getOrNull(3) ?: "NOOB"
                    val rangoNormalizado = if (nick.equals("Notch", true) && rango == "ADMIN") "DEV" else rango
                    UsuarioRegistro(nick, fila[2], rangoNormalizado, fila.getOrNull(4)?.toBoolean() ?: false)
                }
            )
            historialBaneosGlobal.clear()
            historialBaneosGlobal.addAll(
                rows.filter { it.firstOrNull() == "BG" }.mapNotNull { fila ->
                    if (fila.size < 4) return@mapNotNull null
                    RegistroBaneo(fila[1], fila[2], fila[3])
                }
            )
            val worlds = rows.filter { it.firstOrNull() == "M" }.mapNotNull { fila ->
                if (fila.size < 6) return@mapNotNull null
                val id = fila[1].toIntOrNull() ?: return@mapNotNull null
                MundoRegistro(id, fila[2].ifBlank { null }, fila[3], fila[4], fila[5], emptyList())
            }
            mundos.clear(); mundos.addAll(worlds.map { m ->
                val members = rows
                    .filter { it.firstOrNull() == "R" && it.size >= 4 && it[1].toIntOrNull() == m.id }
                    .associate { it[2] to it[3] }
                val baneos = if (m.tipo == "Multiplayer") {
                    rows.filter { it.firstOrNull() == "BL" && it.size >= 5 && it[1].toIntOrNull() == m.id }
                        .map { b -> RegistroBaneo(b[2], b[3], b[4]) }
                } else {
                    emptyList()
                }
                val villagers = rows
                    .filter { it.firstOrNull() == "A" && it.size >= 8 && it[1].toIntOrNull() == m.id }
                    .mapNotNull { a ->
                        val id = a[2].toIntOrNull() ?: return@mapNotNull null
                        val x = a[5].toIntOrNull() ?: return@mapNotNull null
                        val y = a[6].toIntOrNull() ?: return@mapNotNull null
                        val z = a[7].toIntOrNull() ?: return@mapNotNull null
                        val trades = rows
                            .filter {
                                it.firstOrNull() == "T" && it.size >= 7 &&
                                    it[1].toIntOrNull() == m.id && it[2].toIntOrNull() == id
                            }
                            .mapNotNull { t ->
                                val cantidadPago = t[4].toIntOrNull() ?: return@mapNotNull null
                                val cantidadVenta = t[6].toIntOrNull() ?: return@mapNotNull null
                                TradeRegistro(t[3], cantidadPago, t[5], cantidadVenta)
                            }
                        AldeanoRegistro(id, a[3], a[4], x, y, z, trades)
                    }
                m.copy(aldeanos = villagers, miembros = if (members.isEmpty()) mapOf(m.propietario to "OWNER") else members,
                    historialBaneos = baneos)
            })
            siguienteMundoId = (mundos.maxOfOrNull { it.id } ?: 0) + 1
            siguienteAldeanoId = (mundos.flatMap { it.aldeanos }.maxOfOrNull { it.id } ?: 0) + 1
        } catch (e: Exception) { errorCarga = "No se pudieron cargar los datos: ${e.message}"; usuarios.clear(); mundos.clear(); historialBaneosGlobal.clear() }
    }
}
