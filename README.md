# Villager Management

Aplicación de escritorio desarrollada con Kotlin Multiplatform (KMP) y Compose Multiplatform. Permite administrar varios mundos de Minecraft y mantener separados los aldeanos, usuarios y tradeos asociados a cada mundo.

## Evolución del proyecto

La aplicación toma como punto de partida el sistema de consola de la Unidad 2. Conserva sus conceptos de usuarios y rangos (`Noob`, `Pro`, `Admin` y `Baneado`), a los que se agregan el rango local `Owner` para el propietario de cada mundo y el rango global `Dev` para supervisión del sistema, además de aldeanos empleados/sin profesión/Nitwit y tradeos. El dominio se amplía para permitir gestionar varios mundos independientes.

Al primer inicio, si todavía no existe el archivo de persistencia, se importan los archivos `usuarios-legado.txt` y `aldeanos-legado.txt` de la versión anterior. Los registros se agrupan en un mundo inicial llamado **Mundo importado**. Esta migración se ejecuta una sola vez.

## Funcionalidades

- Registro e inicio de sesión. Las contraseñas nuevas y las importadas se almacenan mediante hash PBKDF2 con sal aleatoria.
- Roles locales por mundo: `NOOB`, `PRO`, `ADMIN`, `OWNER` y `BANEADO`; además del rol global `DEV` para administración general del sistema. Las cuentas baneadas globalmente no pueden iniciar sesión: tras validar la contraseña se muestra el motivo de su último baneo (sin mostrar el responsable).
- Gestión de mundos `Singleplayer` y `Multiplayer`: crear, editar y eliminar.
  - Singleplayer exige nombre y utiliza `localhost` si no se indica IP.
  - Multiplayer permite nombre opcional y exige IP.
  - Cada mundo tiene un propietario (`OWNER`). Los mundos `Multiplayer` además admiten miembros con un rango local propio.
- Gestión de aldeanos dentro del mundo seleccionado: crear, listar, buscar, editar y eliminar.
- Búsqueda de aldeanos por nombre, profesión visible en español (o nombre técnico del enum) y por objeto de tradeo. Los filtros se combinan y ocultan los aldeanos que no tienen coincidencias.
- Profesiones del catálogo `TipoProfesion`. `NONE` representa un aldeano sin profesión y `NITWIT` representa un aldeano que no puede comerciar.
- Gestión de tradeos de aldeanos con profesión: agregar, consultar, editar y eliminar intercambios. Los nombres de los objetos son texto libre.
- Inspección global de usuarios, mundos asociados, baneos/desbaneos globales y su historial para `DEV` desde `Settings`. El historial global solo es visible para `DEV`, permite buscar por nickname y limpiarse con doble confirmación conservando el último registro de cada cuenta todavía baneada.
- Gestión de miembros en mundos `Multiplayer`: agregar, cambiar rango, banear (registrando el historial local del mundo), desbanear y eliminar. El historial local solo es visible para `OWNER`, `ADMIN` o `DEV`, permite buscar por nickname y limpiarse con doble confirmación conservando el último registro de cada miembro todavía baneado. Los mundos `Singleplayer` no tienen historial de baneos. Un miembro baneado sigue viendo el mundo en su lista, pero al seleccionarlo se muestra un aviso con el motivo y el responsable en lugar del panel del mundo.
- Confirmación antes de eliminar mundos, aldeanos, tradeos y miembros. Los tradeos se eliminan junto con su aldeano y todos los datos dependientes desaparecen al eliminar un mundo.
- Alternancia entre tema claro y oscuro, con la preferencia guardada localmente.
- Carga automática y persistencia local después de cada modificación.

## Permisos

| Rol | Acceso |
|---|---|
| `NOOB` | Consultar los mundos a los que pertenece, sus aldeanos y tradeos. |
| `PRO` | Consultar y gestionar aldeanos y tradeos de los mundos donde tiene rango `PRO`. |
| `ADMIN` | Consultar y gestionar aldeanos, tradeos y miembros en los mundos donde tiene rango `ADMIN`. |
| `OWNER` | Propietario de un mundo; administra su configuración, sus miembros y su contenido. |
| `BANEADO` | Sin acceso al mundo (si es local) o sin posibilidad de iniciar sesión (si es global). |
| `DEV` | Acceso global a todos los mundos y administración de cuentas desde `Settings`. |

La cuenta `Notch` (`maincra`) se conserva durante la migración con rango global `DEV` para mantener el acceso administrativo heredado del servidor original.

## Modelo de dominio

- **Mundo**: clase abstracta que contiene nombre opcional, IP y aldeanos.
- **Singleplayer**: mundo local asociado a un único propietario.
- **Multiplayer**: mundo con propietario, miembros y rangos por mundo.
- **Usuario**: cuenta global autenticable.
- **Aldeano**: entidad con nombre, profesión, coordenadas y tradeos.
- **Trade**: intercambio con nombres de objetos como texto libre y cantidades positivas.

## Patrones de diseño

1. **Creacional — Factory (`MundoFactory`)**: instancia y valida el subtipo `Singleplayer` o `Multiplayer` según la modalidad elegida, asignando `localhost` por defecto en partidas `Singleplayer` cuando no se indica una IP. `GestorDatos` utiliza la instancia resultante para construir el registro persistido, de modo que las reglas de creación no se duplican.
2. **Estructural — Facade (`ArchivoFacade`)**: oculta los detalles del sistema de archivos y presenta operaciones de lectura/escritura TSV a la capa de datos. La escritura usa un archivo temporal y un reemplazo atómico, con respaldo a un reemplazo simple si el sistema de archivos no admite la operación atómica.
3. **Comportamiento — Observer (`CambioListener`)**: `GestorDatos` notifica a la interfaz cuando una operación cambia los datos. `App` se suscribe con `DisposableEffect` y libera el observador al desmontarse.

## Persistencia

Los datos se guardan en `data/datos.tsv`, relativo a la carpeta desde la que se ejecuta la aplicación. Con `.\gradlew.bat :desktopApp:run`, el archivo queda en `desktopApp/data/datos.tsv`, dentro del proyecto y sin depender del usuario de Windows. El archivo usa registros tipados (`U`, `M`, `R`, `A`, `T`, `BG`, `BL`) y codificación Base64 por campo para evitar conflictos con tabulaciones y saltos de línea. Los registros `BG` conservan el historial global de baneos de cuentas (usuario, responsable y motivo) y los registros `BL` el historial local de baneos por mundo. Las contraseñas se almacenan como hash PBKDF2 con sal; no se guardan en texto plano en el archivo de persistencia. Cada escritura se realiza sobre `data/datos.tmp` y luego se reemplaza el archivo definitivo, reduciendo el riesgo de corrupción ante interrupciones. La lectura omite filas decodificables inválidas y tolera columnas antiguas opcionales, de modo que un registro defectuoso no descarta el resto de los datos. La preferencia de tema claro/oscuro se guarda aparte en `data/tema.txt`.

## Estructura

- `shared/src/commonMain/kotlin/cl/ucm/villagermanagement/models`: modelos de dominio reutilizables (`Mundo`, `Singleplayer`, `Multiplayer`, `Usuario`, `Aldeano`, `Trade`, `RangoUsuario`, `TipoProfesion`, `RegistroBaneo`).
- `desktopApp/src/main/kotlin/cl/ucm/villagermanagement/models`: fábrica `MundoFactory`, que valida y crea el subtipo de mundo solicitado.
- `desktopApp/src/main/kotlin/cl/ucm/villagermanagement/data`: repositorio (`GestorDatos`), DTOs de persistencia, fachada de archivos (`ArchivoFacade`) y preferencia de tema (`PreferenciasTema`).
- `desktopApp/src/main/kotlin/cl/ucm/villagermanagement/ui`: capa de presentación dividida en `Tema.kt`, `AuthView.kt`, `MainView.kt`, `MundoDialog.kt`, `AldeanoDialog.kt`, `TradeDialog.kt` y `SettingsView.kt`.
- `desktopApp/src/main/kotlin/cl/ucm/villagermanagement/App.kt`: punto de composición que conecta el repositorio, la sesión y el tema.
- `desktopApp/src/main/kotlin/cl/ucm/villagermanagement/main.kt`: punto de entrada que abre la ventana de escritorio.
- `desktopApp/src/main/resources/data`: archivos TXT heredados (`usuarios-legado.txt` y `aldeanos-legado.txt`) utilizados en la migración inicial.

## Diagrama UML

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
      +obtenerRangoUsuario(usuario) RangoUsuario?
      +autenticarUsuario(nickname, password) Boolean
    }
    class Singleplayer {
      +Usuario owner
      +Singleplayer(owner, nombre, ip)
      +Singleplayer(nombre, owner)
      +cantidadUsuarios() Int
      +tieneUsuario(usuario) Boolean
      +obtenerRangoUsuario(usuario) RangoUsuario?
      +autenticarUsuario(nickname, password) Boolean
    }
    class Multiplayer {
      -MutableMap~Usuario,RangoUsuario~ miembros
      -MutableList~RegistroBaneo~ historialBaneos
      +Multiplayer(ip, owner, nombre)
      +Multiplayer(nombreVisible, direccion, propietario)
      +cantidadUsuarios() Int
      +tieneUsuario(usuario) Boolean
      +obtenerRangoUsuario(usuario) RangoUsuario?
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
      +cambiarProfesion(newProfession) Boolean
      +agregarTradeo(trade) Boolean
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
      DEV
      +String nombreVisible
      +Boolean esRangoLocal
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
    }
    class RegistroBaneo {
      +String usuarioBaneado
      +String responsable
      +String motivo
      +RegistroBaneo(usuarioBaneado, responsable, motivo)
      +RegistroBaneo(usuarioBaneado, responsable)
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
      +List~RegistroBaneo~ historialBaneos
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
    class MembresiaMundo {
      <<DTO>>
      +Int mundoId
      +String nombreMundo
      +String tipo
      +String rango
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
      +historialBaneosGlobal() List~RegistroBaneo~
      +historialBaneosDeMundo(mundoId) List~RegistroBaneo~
      +limpiarHistorialBaneosGlobal() Unit
      +limpiarHistorialBaneosDeMundo(mundoId) Unit
      +obtenerMundosDeUsuario(nickname) List~MembresiaMundo~
      +registrar(nickname, password) UsuarioRegistro
      +autenticar(nickname, password) ResultadoLogin
      +banear(nickname, responsable, motivo) Unit
      +desbanear(nickname) Unit
      +crearMundo(nombre, ip, tipo, propietario) MundoRegistro
      +actualizarMundo(id, nombre, ip, tipo) Unit
      +eliminarMundo(id) Unit
      +agregarMiembro(mundoId, nickname, rango) Unit
      +cambiarRangoMiembro(mundoId, nickname, rango) Unit
      +banearMiembro(mundoId, nickname, responsable, motivo) Unit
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
    class ResultadoLogin {
      <<sealed>>
    }
    class Exito {
      <<DTO>>
      +UsuarioRegistro usuario
    }
    class Baneado {
      <<DTO>>
      +String motivo
    }
    class CredencialesInvalidas {
      <<object>>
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

    ResultadoLogin <|.. Exito
    ResultadoLogin <|.. Baneado
    ResultadoLogin <|.. CredencialesInvalidas

    GestorDatos --> ArchivoFacade : persiste
    GestorDatos --> MundoFactory : crea y valida
    GestorDatos --> CambioListener : notifica
    GestorDatos ..> ResultadoLogin : autentica
    GestorDatos o-- "0..*" MundoRegistro : administra
    GestorDatos o-- "0..*" UsuarioRegistro : administra
    GestorDatos ..> MembresiaMundo : consulta
    MundoRegistro o-- "0..*" AldeanoRegistro : contiene
    MundoRegistro ..> UsuarioRegistro : propietario y miembros
    AldeanoRegistro o-- "0..*" TradeRegistro : contiene
```

## Ejecución

Requisitos: JDK 21 y conexión inicial a internet para que Gradle descargue la distribución y dependencias necesarias.

Windows:

```powershell
.\gradlew.bat :desktopApp:run
```

Linux/macOS:

```bash
./gradlew :desktopApp:run
```

La terminal solo inicia la aplicación. La interacción de gestión se realiza en la ventana de escritorio. Los datos se guardan en `data/` dentro del directorio de ejecución; con los comandos anteriores, en `desktopApp/data/datos.tsv`.

## Cuentas heredadas de demostración

| Usuario | Contraseña | Acceso inicial |
|---|---|---|
| `Notch` | `maincra` | `DEV` global (`ADMIN` en el mundo importado) |
| `Vegetta777` | `guapisimo` | `OWNER` del mundo importado |
| `JohnFortnite` | `epic` | `NOOB`, miembro del mundo importado |
| `Corxea` | `junglaLOL` | Baneado globalmente, inicio de sesión bloqueado |

La cuenta `Notch` se mantiene para conservar el comportamiento administrativo del servidor original. Cambia sus credenciales después de la primera ejecución si se utiliza fuera de una demostración local.

## Manejo de errores

Las validaciones de dominio y persistencia generan excepciones controladas. Los formularios capturan errores de validación y formato numérico y los presentan dentro del diálogo correspondiente. Los errores de lectura/escritura se propagan al controlador de interfaz; si falla una escritura, el repositorio recarga el último estado persistido para evitar conservar cambios solo en memoria. La carga del archivo ignora filas ilegibles y acepta columnas opcionales ausentes para no invalidar el resto de la persistencia.