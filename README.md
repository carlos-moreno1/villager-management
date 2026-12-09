```mermaid
classDiagram
    direction LR

    class App {
      <<Composable>>
      +App() Unit
    }
    class AuthView {
      <<Composable>>
      +AuthView(gestor, modoOscuro, onToggleTema, onLogin) Unit
    }
    class MainView {
      <<Composable>>
      +MainView(gestor, version, cuenta, modoOscuro, onToggleTema, onLogout) Unit
    }
    class MundoDialog {
      <<Composable>>
      +MundoDialog(registro, onDismiss, onSave) Unit
    }
    class AldeanoDialog {
      <<Composable>>
      +AldeanoDialog(registro, onDismiss, onSave) Unit
    }
    class TradeDialog {
      <<Composable>>
      +TradeDialog(aldeano, puedeEditar, onDismiss, onAdd, onUpdate, onDelete) Unit
    }
    class SettingsView {
      <<Composable>>
      +SettingsView(gestor, version, cuenta, onBack, onError) Unit
    }

    class Mundo {
      <<abstract>>
      -String nombre
      -String ip
      #MutableList~Aldeano~ aldeanos
      +Mundo(nombre, ip)
      +Mundo(ip)
      +cambiarNombre(nuevoNombre) Boolean
      +cambiarIp(nuevaIp) Boolean
      +obtenerAldeanos() List~Aldeano~
      +cantidadAldeanos() Int
      +agregarAldeano(aldeano) Boolean
      +eliminarAldeano(id) Boolean
      +editarNombreAldeano(id, nuevoNombre) Boolean
      +editarPosicionAldeano(id, nuevaPosicion) Boolean
      +editarProfesionAldeano(id, nuevaProfesion) Boolean
      +agregarTradeoAldeano(id, trade) Boolean
      +eliminarTradeoAldeano(id, index) Boolean
      +cantidadUsuarios() Int
      +tieneUsuario(usuario) Boolean
      +obtenerRangoUsuario(usuario) RangoUsuario
      +autenticarUsuario(nickname, password) Boolean
    }
    class Singleplayer {
      +Usuario owner
      +Singleplayer(owner, nombre, ip)
      +Singleplayer(nombre, owner)
      +cantidadUsuarios() Int
      +tieneUsuario(usuario) Boolean
      +obtenerRangoUsuario(usuario) RangoUsuario
      +autenticarUsuario(nickname, password) Boolean
    }
    class Multiplayer {
      -MutableMap~Usuario,RangoUsuario~ miembros
      -MutableList~RegistroBaneo~ historialBaneos
      +Multiplayer(ip, owner, nombre)
      +Multiplayer(nombreVisible, direccion, propietario)
      +cantidadUsuarios() Int
      +tieneUsuario(usuario) Boolean
      +obtenerRangoUsuario(usuario) RangoUsuario
      +obtenerMiembros() Map~Usuario,RangoUsuario~
      +obtenerUsuarios() List~Usuario~
      +obtenerHistorialBaneos() List~RegistroBaneo~
      +autenticarUsuario(nickname, password) Boolean
      +agregarUsuario(user, rango) Boolean
      +cambiarRangoUsuario(nickname, nuevoRango) Boolean
      +eliminarUsuario(nickname) Boolean
      +banearUsuario(nickname, responsable, motivo) Boolean
    }

    class Usuario {
      -String nickname
      -String password
      +Usuario(nickname, password)
      +Usuario(nickname)
      +verificarPassword(password) Boolean
      +equals(other) Boolean
      +hashCode() Int
    }
    class Aldeano {
      -Int id
      -String nombre
      -IntArray posicion
      -TipoProfesion profesion
      -MutableList~Trade~ tradeos
      +Aldeano()
      +Aldeano(nombre, profesion, posicion)
      +cambiarNombre(newName) Boolean
      +cambiarPosicion(newPosition) Boolean
      +cambiarProfesion(newProfession) Unit
      +agregarTradeo(trade) Boolean
      +eliminarTradeo(trade) Boolean
      +eliminarTradeoPorIndice(index) Boolean
      +tieneTradeo(trade) Boolean
      +obtenerTradeos() List~Trade~
    }
    class Trade {
      +String itemRequerido
      +Int cantidadRequerida
      +String itemOfrecido
      +Int cantidadOfrecida
      +Trade(itemRequerido, cantidadRequerida, itemOfrecido, cantidadOfrecida)
      +Trade(itemRequerido, itemOfrecido)
    }

    class RangoUsuario {
      <<enumeration>>
      BANEADO
      NOOB
      PRO
      ADMIN
      OWNER
      +String nombreVisible
      +buscarPorNombre(texto) RangoUsuario
      +esValido(texto) Boolean
    }
    class TipoProfesion {
      <<enumeration>>
      NONE
      ARMORER
      BUTCHER
      CARTOGRAPHER
      CLERIC
      FARMER
      FISHERMAN
      FLETCHER
      LEATHERWORKER
      LIBRARIAN
      MASON
      NITWIT
      SHEPHERD
      TOOLSMITH
      WEAPONSMITH
      +String nombreVisible
      +buscarPorNombre(texto) TipoProfesion
      +esValido(texto) Boolean
    }
    class RegistroBaneo {
      +String usuarioBaneado
      +String responsable
      +String motivo
      +RegistroBaneo(usuarioBaneado, responsable, motivo)
      +RegistroBaneo(usuarioBaneado, responsable)
    }
    class ItemCategory {
      <<enumeration>>
      FARMING_AND_FOOD
      MINERALS_AND_CURRENCY
      LUMBER_AND_WOOD
      BOOKS_AND_PAPER
      WEAPONS_AND_TOOLS
      ARMOR_AND_APPAREL
      BLOCKS_AND_DECORATION
      FISH_AND_OCEAN
      MISCELLANEOUS_TRADES
    }
    class Item {
      <<enumeration>>
      +String minecraftId
      +String displayName
      +ItemCategory category
    }

    class UsuarioRegistro {
      <<DTO>>
      +String nickname
      +String passwordHash
      +String rango
      +Boolean baneado
    }
    class MundoRegistro {
      <<DTO>>
      +Int id
      +String nombre
      +String ip
      +String tipo
      +String propietario
      +List~AldeanoRegistro~ aldeanos
      +Map~String,String~ miembros
    }
    class AldeanoRegistro {
      <<DTO>>
      +Int id
      +String nombre
      +String profesion
      +Int x
      +Int y
      +Int z
      +List~TradeRegistro~ trades
    }
    class TradeRegistro {
      <<DTO>>
      +String itemPago
      +Int cantidadPago
      +String itemVenta
      +Int cantidadVenta
    }

    class GestorDatos {
      -MutableList~UsuarioRegistro~ usuarios
      -MutableList~MundoRegistro~ mundos
      -MutableList~CambioListener~ listeners
      -Int siguienteMundoId
      -Int siguienteAldeanoId
      +String errorCarga
      +GestorDatos(archivos)
      +observar(listener) Unit
      +dejarDeObservar(listener) Unit
      +listar() List~MundoRegistro~
      +listarUsuarios() List~UsuarioRegistro~
      +registrar(nickname, password) UsuarioRegistro
      +login(nickname, password) UsuarioRegistro
      +cambiarRango(nickname, rango) Unit
      +banear(nickname) Unit
      +desbanear(nickname) Unit
      +crearMundo(nombre, ip, tipo, propietario) MundoRegistro
      +actualizarMundo(id, nombre, ip, tipo) Unit
      +eliminarMundo(id) Unit
      +agregarMiembro(mundoId, nickname, rango) Unit
      +cambiarRangoMiembro(mundoId, nickname, rango) Unit
      +banearMiembro(mundoId, nickname) Unit
      +desbanearMiembro(mundoId, nickname) Unit
      +eliminarMiembro(mundoId, nickname) Unit
      +agregarAldeano(mundoId, nombre, profesion, x, y, z) AldeanoRegistro
      +actualizarAldeano(mundoId, aldeanoId, nombre, profesion, x, y, z) Unit
      +eliminarAldeano(mundoId, aldeanoId) Unit
      +agregarTrade(mundoId, aldeanoId, pago, cantPago, venta, cantVenta) Unit
      +actualizarTrade(mundoId, aldeanoId, indice, pago, cantPago, venta, cantVenta) Unit
      +eliminarTrade(mundoId, aldeanoId, indice) Unit
    }
    class ArchivoFacade {
      -File directorio
      -File archivo
      +existe() Boolean
      +leer() List
      +escribir(registros) Unit
    }
    class MundoFactory {
      <<object>>
      +crear(tipo, nombre, ip, usuario) Mundo
    }
    class CambioListener {
      <<interface>>
      +alCambiar() Unit
    }

    App --> GestorDatos : crea y observa
    AuthView --> GestorDatos : autentica
    MainView --> GestorDatos : consulta y modifica
    SettingsView --> GestorDatos : administra usuarios
    MundoDialog ..> MundoRegistro : edita
    AldeanoDialog ..> AldeanoRegistro : edita
    TradeDialog ..> AldeanoRegistro : consulta
    TradeDialog ..> TradeRegistro : agrega/edita

    Mundo <|-- Singleplayer
    Mundo <|-- Multiplayer
    Mundo "1" o-- "0..*" Aldeano : contiene
    Aldeano "1" o-- "0..*" Trade : ofrece
    Singleplayer --> "1" Usuario : owner
    Multiplayer --> "1" Usuario : owner
    Multiplayer o-- "0..*" Usuario : miembros
    Multiplayer o-- "0..*" RangoUsuario : rangos
    Multiplayer o-- "0..*" RegistroBaneo : historial
    Trade ..> Item : constructor legado
    Item --> ItemCategory : clasifica

    GestorDatos --> ArchivoFacade : persiste
    GestorDatos --> MundoFactory : crea y valida
    GestorDatos --> CambioListener : notifica
    GestorDatos o-- "0..*" MundoRegistro : administra
    GestorDatos o-- "0..*" UsuarioRegistro : administra
    MundoRegistro o-- "0..*" AldeanoRegistro : contiene
    MundoRegistro ..> UsuarioRegistro : propietario y miembros
    AldeanoRegistro o-- "0..*" TradeRegistro : contiene
```
