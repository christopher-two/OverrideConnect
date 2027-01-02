# Arquitectura de plugins

Documentación técnica del sistema de plugins de Override Connect Android tras la migración de la UI a Jetpack Compose. Se basa en el código actual del módulo `plugins` (todos los plugins están escritos en Kotlin).

Puntos clave del modelo actual:

- `PluginFactory` descubre los plugins mediante **KSP** (`classindexksp`) a partir de la anotación `@LoadablePlugin`. No existe registro manual.
- `Device` decide qué plugins se cargan, los instancia, aplica permisos y notifica cambios.
- Los ajustes de todos los plugins se describen y se dibujan en `feature/pluginsettings` (sección 5).
- Los diálogos de permisos son modelos agnósticos de UI (`PluginDialogSpec`) que renderiza y ejecuta `PluginDialogHost` en Compose.
- Las actividades de plugin usan `ComposeActivity` (o `ComponentActivity` cuando sólo necesitan un contrato de selección de archivos). Quedan XML de plataforma inevitables: teclado IME, `RemoteViews` de widgets, accesibilidad y metadatos de servicios.

---

## 1. Ciclo de vida y contrato de `Plugin` (`Plugin.kt`)

`org.kde.kdeconnect.plugins.Plugin` es la clase base abstracta de todos los plugins.

### 1.1 Identidad, contexto y estado

| Miembro | Tipo / valor | Detalle |
|---|---|---|
| `device` | `lateinit var Device`, `private set` | Dispositivo asociado. Se asigna en `setContext(context, device)` cuando el dispositivo no es `null`. |
| `context` | `protected lateinit var Context` | Contexto de la aplicación/actividad recibido por `setContext`. |
| `isDeviceInitialized` | `protected val Boolean` | `true` si `device` ya fue inicializado (`::device.isInitialized`). |
| `preferences` | `lateinit var SharedPreferences`, `private set` | Se inicializa en `setContext` **sólo si** `device != null`, usando el archivo que indique `sharedPreferencesName`. |
| `pluginKey` | `val String` | Se calcula al construir la instancia con `getPluginKey(this.javaClass)`, que devuelve `javaClass.simpleName`. Es la clave única del plugin (también usada para almacenar su estado habilitado y parte de sus preferencias). |
| `sharedPreferencesName` | `val String?` | Depende de `settingsScope` y del `deviceId`. Lanza `RuntimeException` si se consulta antes de que `setContext(context, device)` haya inicializado el dispositivo. |
| `displayName` | `abstract val String` | Nombre legible; puede usar `context` para recursos traducidos. |
| `description` | `abstract val String` | Descripción legible; puede usar `context`. |
| `isEnabledByDefault` | `open val Boolean = true` | Valor por defecto cuando el usuario no ha guardado una preferencia de habilitado para este plugin en el dispositivo. |
| `hasSettings` | `open val Boolean = false` | Indica que el plugin tiene una pantalla de ajustes dedicada. No implica que exista ya una ajustes descritos en `feature/pluginsettings`. |
| `settingsScope` | `open val SettingsScope = PER_PLUGIN` | Selecciona el archivo de `SharedPreferences` de `preferences`. |
| `minSdk` | `open val Int = Build.VERSION_CODES.BASE` | API mínima requerida por el plugin. |
| `isCompatible` | `open val Boolean` (`@get:CallSuper`) | Por defecto `Build.VERSION.SDK_INT >= minSdk`. Se evalúa **después de `setContext` y antes de `onCreate`**. Las sobrescrituras deben llamar a `super.isCompatible`. Ejemplo: `PresenterPlugin` añade `device.deviceType != DeviceType.PHONE`. |
| `keepAliveWhenUnreachable` | `open val Boolean = false` | Conserva la instancia del plugin aunque el dispositivo deje de estar alcanzable (ver 1.4). |
| `listenToUnpairedDevices` | `open val Boolean = false` | Permite cargar el plugin para escuchar paquetes de dispositivos aún no emparejados. |
| `supportedPacketTypes` | `abstract val Array<String>` | Tipos de paquete que el plugin puede recibir. |
| `outgoingPacketTypes` | `abstract val Array<String>` | Tipos de paquete que el plugin puede enviar. |

`setContext` tiene la forma:

```kotlin
fun setContext(context: Context, device: Device?) {
    this.context = context

    if (device != null) {
        this.device = device
        this.preferences = sharedPreferencesName?.let {
            context.getSharedPreferences(it, Context.MODE_PRIVATE)
        } ?: DefaultPreferences.get(context)
    }
}
```

Consecuencias importantes:

- Cuando `PluginFactory` lee los metadatos se crean instancias temporales con `setContext(context, null)`: hay `context`, pero **no** hay `device` ni `preferences`. Por eso `displayName`, `description`, `hasSettings`, `isEnabledByDefault`, `listenToUnpairedDevices`, `keepAliveWhenUnreachable`, `supportedPacketTypes` y `outgoingPacketTypes` no deben depender del dispositivo ni de `preferences` (salvo que sepan tolerar su ausencia).
- El trabajo que bloquea se ejecuta con `launchInBackground { }`, que usa `device.dispatchers.io`. Un plugin no crea hilos.
- El constructor del plugin **no debe** registrar listeners, arrancar hilos ni adquirir recursos que luego necesiten liberarse. `Plugin` puede instanciarse y descartarse sin que lleguen a ejecutarse `onCreate`/`onDestroy` (por ejemplo, si faltan permisos obligatorios o para llamar a `onDeviceUnpaired`). Todo registro va en `onCreate()` y su limpieza en `onDestroy()`.
- `context` es `protected`, mientras que `device`, `preferences` y `pluginKey` son de lectura pública.

### 1.2 `settingsScope`, `DefaultPreferences` y archivos de preferencias

`SettingsScope` tiene tres valores:

| Valor | Archivo de `SharedPreferences` | Estado |
|---|---|---|
| `APP_WIDE` | `null` → `DefaultPreferences.get(context)` → archivo `${context.packageName}_preferences` | Marcado `@Deprecated` para plugins nuevos; se conserva por compatibilidad con ajustes existentes y con ajustes globales de la app. |
| `PER_PLUGIN` (por defecto) | `${pluginKey}_preferences` | Preferido para ajustes propios del plugin no dependientes del dispositivo. |
| `PER_DEVICE` | `${device.deviceId}_${pluginKey}_preferences` | Preferido cuando los ajustes son por dispositivo/emparejamiento (por ejemplo Clipboard, Contacts, SFTP). |

`org.kde.kdeconnect.core.common.preferences.DefaultPreferences` es simplemente:

```kotlin
object DefaultPreferences {
    @JvmStatic
    fun get(context: Context): SharedPreferences =
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
}
```

Este nombre coincide con el archivo que usaba anteriormente `PreferenceManager.getDefaultSharedPreferences(context)`, por lo que los ajustes `APP_WIDE` existentes no pierden sus valores tras eliminar la librería `androidx.preference`. Todos los archivos se abren en `Context.MODE_PRIVATE`.

Los plugins que eligieron `PER_PLUGIN`/`PER_DEVICE` ya usaban esa misma convención en `PluginSettingsFragment`, por lo que también conservan sus claves y archivos si no se cambia `pluginKey`, `settingsScope` ni los nombres de clave.

### 1.3 Permisos declarativos y comprobaciones personalizadas

`Plugin` ofrece:

| Miembro | Comportamiento por defecto |
|---|---|
| `protected open val requiredPermissions: Array<String>` | `emptyArray()`. Permisos de `Manifest.permission.*` sin los cuales el plugin no debe cargarse. |
| `protected open val optionalPermissions: Array<String>` | `emptyArray()`. Permisos que habilitan funcionalidad adicional sin impedir la carga. |
| `protected open val permissionExplanation: Int` | `R.string.permission_explanation`. Texto mostrado antes de pedir permisos requeridos. |
| `protected open val optionalPermissionExplanation: Int` | `R.string.optional_permission_explanation`. Texto para permisos opcionales. |
| `isPermissionGranted(permission)` | `ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED`. |
| `arePermissionsGranted(permissions)` | `permissions.all(::isPermissionGranted)`. |
| `checkRequiredPermissions(): Boolean` | `arePermissionsGranted(requiredPermissions)`. Se puede sobrescribir para permisos que no son de runtime (accesibilidad, listener de notificaciones, IME, consentimiento, almacenamiento, etc.). |
| `checkOptionalPermissions(): Boolean` | `arePermissionsGranted(optionalPermissions)`. |
| `loadPluginWhenRequiredPermissionsMissing(): Boolean` | `false`. Si es `true` (caso de `SftpPlugin`), el plugin se carga aunque falte un permiso requerido y se coloca simultáneamente en `loadedPlugins` y `pluginsWithoutPermissions`. |
| `permissionExplanationDialog: PluginDialogSpec` | Genera un diálogo con título `displayName`, mensaje `permissionExplanation`, permisos `requiredPermissions` y `reloadPluginsOnResult = true`. |
| `optionalPermissionExplanationDialog: PluginDialogSpec` | Análogo con `optionalPermissions` y `optionalPermissionExplanation`. Normalmente se sobrescribe para usar intents de ajustes del sistema o textos específicos. |

`requestPermissionDialog(...)` es privado y construye el `PluginDialogSpec` base con `title = displayName`, `messageRes = reason`, `permissions = permissions` y `reloadPluginsOnResult = true`.

Ejemplos actuales de comprobaciones personalizadas:

- `ContactsPlugin`: exige `READ_CONTACTS` y además `preferences.getBoolean("acceptedToTransferContacts", false)`. Si faltan permisos muestra el diálogo de permisos normal; si ya están concedidos pero no hay consentimiento, muestra un diálogo con `onPositive` que guarda `acceptedToTransferContacts = true` y recarga los plugins en segundo plano.
- `SftpPlugin`: en API ≥ 30 comprueba `Environment.isExternalStorageManager()` y muestra un `PluginDialogSpec` con `intentAction = Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` e `intentUri = "package:${context.packageName}"`; en API < 30 comprueba que haya ubicaciones SAF configuradas y muestra un diálogo con `openPluginSettings = true`.
- `RemoteKeyboardIMEPlugin`: comprueba que el paquete de la app aparezca en `InputMethodManager.enabledInputMethodList`; el diálogo abre `Settings.ACTION_INPUT_METHOD_SETTINGS`.
- `RemoteKeyboardPlugin`: comprueba que `KdeConnectAccessibilityService` esté habilitado en `AccessibilityManager.getEnabledAccessibilityServiceList(...)`; el diálogo abre `Settings.ACTION_ACCESSIBILITY_SETTINGS`.
- `MouseReceiverPlugin`: comprueba `KdeConnectAccessibilityService.instance != null`; el diálogo abre `Settings.ACTION_ACCESSIBILITY_SETTINGS`.
- `NotificationsPlugin` y `MprisReceiverPlugin`: usan `NotificationReceiver.hasReadNotificationsPermission(context)` (consulta `Settings.Secure` `enabled_notification_listeners`); el diálogo abre el ajuste de acceso a notificaciones mediante la acción literal `"android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"`.

### 1.4 Ciclo de vida (`onCreate`, `onDestroy`, `create`, `destroy`)

```kotlin
open fun onCreate() {}
open fun onDestroy() {}
```

- `onCreate()` se llama **sólo mientras el dispositivo está alcanzable**, después de comprobar `isCompatible` y permisos requeridos (salvo `loadPluginWhenRequiredPermissionsMissing()`).
- Puede lanzar excepciones (`@Throws(Exception::class)`). `Device.addPlugin` las captura, registra el error y elimina el plugin.
- `onDestroy()` debe liberar listeners, hilos, receptores, servidores, etc. Se llama también si `onCreate()` lanzó una excepción, por lo que el plugin debe tolerar una destrucción de un estado parcialmente inicializado.
- `create()` y `destroy()` son `internal` y los usa `Device`:
  - `create()` mantiene el flag `isCreated`; lo pone a `true` **antes** de invocar `onCreate()`, de modo que si `onCreate()` falla, `destroy()` sí llamará a `onDestroy()`. Si ya estaba creado, no repite `onCreate()`.
  - `destroy()` sólo llama a `onDestroy()` si existe un `create()` previo sin `destroy()` correspondiente.
- Un plugin puede ser instanciado sin que se llame nunca a `onCreate()`/`onDestroy()`: por ejemplo al inicializar `PluginInfo` o al llamar a `onDeviceUnpaired` en un plugin que no estaba cargado. De ahí la regla de no registrar nada en el constructor.

#### `keepAliveWhenUnreachable`

Por defecto es `false`: al perder la conectividad con el dispositivo, `reloadPluginsFromSettings()` elimina y destruye el plugin. Con `true`:

1. Si el plugin ya estaba en `loadedPlugins`, al pasar el dispositivo a no alcanzable se conserva la instancia en `loadedPlugins`, pero se llama a `onDestroy()` (el plugin queda “destruido pero conservado”).
2. Al reconectarse, `addPlugin()` reutiliza la misma instancia y vuelve a llamar a `onCreate()`.
3. Por tanto, el plugin conserva su estado entre reconexiones, pero **no** debe asumir estado limpio en `onCreate()` ni fallar si se invocan métodos tras `onDestroy()`. El estado que quiera conservar debe vivir en campos de la instancia (o en prefs).

Plugins que devuelven `true` actualmente: `DigitizerPlugin`, `MousePadPlugin`, `MprisPlugin`, `PresenterPlugin`, `RunCommandPlugin` y `SystemVolumePlugin`.

#### Dispositivos no emparejados

- `listenToUnpairedDevices` (por defecto `false`) y `onUnpairedDevicePacketReceived(np): Boolean` (por defecto `false`) permiten recibir paquetes de dispositivos no emparejados. `Device.reloadPluginsFromSettings()` sólo carga estos plugins para dispositivos no emparejados si `isReachable && pluginInfo.listenToUnpaired`.
- En la práctica, **ningún plugin actual** sobrescribe `listenToUnpairedDevices` ni `onUnpairedDevicePacketReceived`; el mecanismo existe para compatibilidad/futuro.
- `Device.onPacketReceived()` también puede llamar a `unpair()` si recibe un paquete que no es de emparejamiento de un dispositivo no emparejado.

#### `onDeviceUnpaired`

```kotlin
open fun onDeviceUnpaired(context: Context, deviceId: String) {}
```

- Se invoca desde `Device` al desemparejar un dispositivo, antes de `reloadPluginsFromSettings()`.
- `Device.notifyPluginsOfDeviceUnpaired` recorre `supportedPlugins`; si un plugin no está cargado, lo instancia temporalmente con `PluginFactory.instantiatePluginForDevice(...)` únicamente para llamar a `onDeviceUnpaired`, sin `onCreate`.
- `SharePlugin` lo usa para borrar `key_unreachable_url_list<deviceId>` de sus preferencias. El resto usa el no-op por defecto.

### 1.5 Paquetes: recepción, envío y tipos declarados

- `onPacketReceived(np: NetworkPacket): Boolean` (`@EmptySuper`) devuelve `false` por defecto. La convención es devolver `true` si el plugin hizo algo con el paquete, aunque actualmente `Device` no usa el valor de retorno.
- `Device` mantiene `pluginsByIncomingInterface: Map<String, List<String>>` construido en `reloadPluginsFromSettings()` a partir de `PluginInfo.supportedPacketTypes` de los plugins cargados. Al recibir un paquete:
  1. Cuenta estadísticas (`DeviceStats.countReceived`).
  2. Gestiona paquetes de emparejamiento (`NetworkPacket.PACKET_TYPE_PAIR`).
  3. Desempareja si procede y llama a `notifyPluginPacketReceived(np)`.
  4. Busca todos los plugins cargados para `np.type`; si no hay ninguno, registra un warning y cierra `np.payload` para no filtrar sockets.
  5. Ejecuta cada plugin dentro de `runCatching`, registrando la excepción si falla.
  6. Usa `onPacketReceived` si el dispositivo está emparejado; si no, `onUnpairedDevicePacketReceived`.

Varios plugins pueden declarar el mismo tipo de paquete (por ejemplo `kdeconnect.mousepad.request` lo reciben `InputDevicesReceiverPlugin`, `MouseReceiverPlugin`, `RemoteKeyboardIMEPlugin`, `RemoteKeyboardPlugin` y `MousePadPlugin` según el caso). Cada uno debe inspeccionar los campos del paquete y devolver `false` si no le corresponde. `onPacketReceived` se ejecuta en el hilo que llama a `Device`; el trabajo pesado debe delegarse a una corrutina en `device.dispatchers.io`.

El envío se realiza con:

- `device.sendPacket(np)` / `device.sendPacket(np, callback)` asíncronos (cola `Channel` y coroutine de envío).
- `device.sendPacketBlocking(np)` / `device.sendPacketBlocking(np, callback, sendPayloadFromSameThread)` para envíos bloqueantes fuera del hilo principal.
- `Device.sendPacketBlocking` comprueba `supportsPacketType(np.type)` antes de enviar.

### 1.6 Superficie de UI de un plugin: botones y entradas de menú

```kotlin
data class PluginUiButton(val name: String, val target: PluginToolTarget)
data class PluginUiMenuEntry(val name: String, val target: PluginToolTarget)
```

- `getUiButtons()`: herramientas que se muestran en la pantalla del dispositivo mientras está accesible.
- `getUiMenuEntries()`: acciones rápidas del menú del dispositivo, también solo mientras está accesible.
- `PluginToolTarget.Screen(ToolScreen.X)` pide una pantalla. `src/main/java/org/kde/kdeconnect/app/navigation/OpenTool.kt` la convierte en una ruta, así que el plugin no conoce la pantalla.
- `PluginToolTarget.Action { ... }` hace algo sin abrir nada, como enviar un ping. Lo ejecuta `PluginToolRunner` (`core/device`).
- El icono no lo da el plugin: está en `feature/device/src/main/java/org/kde/kdeconnect/feature/device/presentation/components/PluginToolIcon.kt`, según su clave (`core/protocol/PluginKeys`).
- Los plugins activos sin permisos se resumen en la misma pantalla. Tocar uno abre su `PluginDialogSpec` con `PluginDialogHost`.

### 1.7 Propiedades de metadatos que se cachean en `PluginInfo`

`PluginInfo` copia al leer los metadatos: `displayName`, `description`, `isEnabledByDefault`, `hasSettings`, `listenToUnpaired` (desde `listenToUnpairedDevices`), `keepAliveWhenUnreachable`, `supportedPacketTypes`, `outgoingPacketTypes` e `instantiableClass`. No cachea `settingsScope`, permisos ni `isCompatible`, que se consultan sobre la instancia asociada al dispositivo. Por eso los metadatos deben ser estables y no dependientes del dispositivo; `isCompatible` sí puede usar `device` porque se evalúa después de `setContext(context, device)`.

---

## 2. Descubrimiento y registro de plugins (KSP + `PluginFactory`)

### 2.1 Anotación y generación del índice

Cada plugin se marca con la anotación `LoadablePlugin`:

```kotlin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin

@LoadablePlugin
class MyPlugin : Plugin() { ... }
```

El procesamiento se configura en `plugins/build.gradle.kts`:

```kotlin
ksp {
    arg(
        "com.albertvaka.classindexksp.annotations",
        "org.kde.kdeconnect.core.device.plugin.LoadablePlugin",
    )
}

dependencies {
    // ...
    ksp(libs.classindexksp)
}
```

`classindexksp` (`com.github.albertvaka:classindexksp:1.2`) genera la clase `com.albertvaka.classindexksp.LoadablePlugin`, con las clases anotadas. La app se la pasa a `PluginFactory`, y crea cada plugin con su definición de `app/di/plugins/PluginsModule.kt`.

### 2.2 `PluginFactory`

`org.kde.kdeconnect.core.device.plugin.PluginFactory` es una clase que Koin crea una vez. Lee los metadatos la primera vez que alguien los pide.

```kotlin
private val pluginInfo: Map<String, PluginInfo> by lazy(::findPlugins)

private fun findPlugins(): Map<String, PluginInfo> = pluginClasses
    .map(create)
    .onEach { it.setContext(context, null) }
    .associate { it.pluginKey to PluginInfo(it) }
```

Características:

- `create` lo pone la app y usa Koin, así que un plugin recibe por su constructor lo que necesita.
- Se crea una instancia temporal con `setContext(context, null)` para leer los metadatos y se asocia por `pluginKey`.
- Si un plugin no se puede crear, la excepción llega a quien pidió los metadatos.
- Registra en log `"Loaded N plugins"`.

API principal:

| Miembro | Descripción |
|---|---|
| `availablePlugins: Set<String>` | Claves de todos los plugins descubiertos. |
| `incomingCapabilities: Set<String>` | Unión de `supportedPacketTypes` de todos los plugins. |
| `outgoingCapabilities: Set<String>` | Unión de `outgoingPacketTypes` de todos los plugins. |
| `getPluginInfo(pluginKey): PluginInfo` | Devuelve los metadatos; usa `!!`, lanza si la clave no existe. |
| `sortPluginList(plugins: Collection<String>): List<String>` | Ordena por `displayName` para la pantalla de ajustes. |
| `instantiatePluginForDevice(pluginKey, device): Plugin?` | Crea el plugin con `create`, llama a `setContext(context, device)` y devuelve la instancia; captura excepciones, registra el error y devuelve `null`. |
| `pluginsForCapabilities(incoming: Set<String>, outgoing: Set<String>): Set<String>` | Filtra plugins compatibles con las capacidades del otro dispositivo. |

`PluginInfo` expone: `displayName`, `description`, `isEnabledByDefault`, `hasSettings`, `listenToUnpaired`, `keepAliveWhenUnreachable`, `supportedPacketTypes: Set<String>`, `outgoingPacketTypes: Set<String>` e `pluginClass: KClass<out Plugin>`.

#### Filtrado por capacidades

`pluginsForCapabilities` recibe las capacidades del dispositivo remoto tal como aparecen en su paquete de identidad:

- `incoming`: paquetes que el remoto puede recibir.
- `outgoing`: paquetes que el remoto puede enviarnos.

Si `incoming` o `outgoing` están vacíos, asume que todos los plugins están soportados y devuelve `availablePlugins`. Si no, incluye un plugin cuando se cumple:

```kotlin
outgoing.any { it in info.supportedPacketTypes } ||
    incoming.any { it in info.outgoingPacketTypes }
```

Es decir: el remoto puede enviarnos algo que el plugin recibe, o puede recibir algo que el plugin envía. Los plugins no compatibles se registran en log con `"Won't load $pluginId because of unmatched capabilities"`.

Las capacidades propias que se anuncian en el paquete de identidad se construyen en `LocalDevice.info`:

```kotlin
DeviceInfo(
    id = id,
    certificate = deviceCertificate.certificate,
    name = name,
    type = type,
    protocolVersion = PROTOCOL_VERSION,
    incomingCapabilities = pluginFactory.incomingCapabilities,
    outgoingCapabilities = pluginFactory.outgoingCapabilities,
)
```

### 2.3 Crear un plugin nuevo en Kotlin/Compose: pasos

1. **Crear el directorio y la clase** en el módulo `plugins`, bajo `src/main/java/org/kde/kdeconnect/plugins/<directorio>/`. Extender `Plugin` y anotar con `@LoadablePlugin`. El nombre simple de la clase será el `pluginKey`; evita renombrarlo después sin migrar preferencias/estado guardado.
2. **Implementar los metadatos y contrato**:
   ```kotlin
   @LoadablePlugin
   class MyPlugin : Plugin() {
       override val displayName: String
           get() = context.getString(R.string.pref_plugin_myplugin)

       override val description: String
           get() = context.getString(R.string.pref_plugin_myplugin_desc)

       override val supportedPacketTypes = arrayOf("kdeconnect.myplugin.request")
       override val outgoingPacketTypes = arrayOf("kdeconnect.myplugin")

       override fun onPacketReceived(np: NetworkPacket): Boolean {
           // ...
           return true
       }
   }
   ```
   No registrar listeners ni recursos en el constructor; moverlo a `onCreate()`/`onDestroy()`.
3. **Añadir recursos** en `plugins/src/main/res/values/strings.xml`: al menos `pref_plugin_<nombre>` y `pref_plugin_<nombre>_desc`. Para claves de preferencias usa recursos con `translatable="false"` si deben conservarse.
4. **Permisos**: si usa permisos de Android, declararlos en `AndroidManifest.xml`, sobrescribir `requiredPermissions`/`optionalPermissions` y, si procede, los textos de explicación. Para permisos especiales (accesibilidad, IME, listener de notificaciones, almacenamiento, consentimiento) sobrescribir `checkRequiredPermissions()`/`checkOptionalPermissions()` y `permissionExplanationDialog` devolviendo un `PluginDialogSpec`.
5. **Ajustes opcionales (Compose)**:
   - Sobrescribir `hasSettings = true` y elegir `settingsScope` (`PER_PLUGIN` o `PER_DEVICE`; `APP_WIDE` sólo si necesitas compatibilidad con un archivo existente).
   - Describir los ajustes en `feature/pluginsettings`, como explica la sección 5.2. Solo hace falta una pantalla propia si no son una lista de ajustes.
   - Mantener las mismas claves/archivo de `SharedPreferences` si el plugin ya existía.
6. **UI propia opcional**:
   - Para acciones puntuales, implementar `getUiButtons()` y/o `getUiMenuEntries()`.
   - Para una pantalla, crear un módulo de feature (`domain`, `data`, `presentation`) cuyo repositorio adapte el plugin. Añadir un valor a `ToolScreen`, su ruta a `RouteMain` y su caso a `OpenTool.kt`.
   - Solo hace falta una actividad si la abre otra app o el sistema (sección 7.1).
7. **Declarar componentes de plataforma** en `AndroidManifest.xml` si el plugin aporta actividades, servicios, receptores o permisos. Los plugins no tienen manifiestos separados.
8. **Añadir tests** en `plugins/src/test/java/org/kde/kdeconnect/plugins/<nombre>/` si es posible (JUnit, MockK y Robolectric ya están configurados), y documentar el plugin en este archivo.

9. **Registrarlo** en `app/di/plugins/PluginsModule.kt` con `factoryOf(::MyPlugin)`. `PluginsModuleTest` avisa si falta.

No hace falta tocar `PluginFactory` ni KSP: el índice se regenera en la compilación.

---

## 3. Carga, habilitación y recarga en `Device.kt`

### 3.1 Estado de plugins en `Device`

`Device` mantiene:

| Campo | Tipo | Significado |
|---|---|---|
| `supportedPlugins` | `Set<String>`, `private set` | Claves de plugins compatibles con el dispositivo según capacidades. |
| `loadedPlugins` | `ConcurrentMap<String, Plugin>` | Plugins instanciados correctamente y cargados (`onCreate` llamado). |
| `pluginsWithoutPermissions` | `ConcurrentMap<String, Plugin>` | Plugins compatibles que no se pudieron cargar por falta de permisos requeridos (o que se cargaron con `loadPluginWhenRequiredPermissionsMissing = true`, como SFTP, y también aparecen aquí). |
| `pluginsWithoutOptionalPermissions` | `ConcurrentMap<String, Plugin>` | Subconjunto de `loadedPlugins` a los que les falta algún permiso opcional. |
| `pluginsByIncomingInterface` | `Map<String, List<String>>` | Índice temporal `tipo de paquete → claves de plugins` usado para despachar paquetes. |
| `isReachableFlow` | `StateFlow<Boolean>` | Se actualiza después de recargar plugins en `addLink`/`removeLink`; la UI la usa para refrescar. |

Inicialización de `supportedPlugins`:

- Dispositivo recordado/emparejado (`DeviceFactory.createRemembered(deviceId)`): empieza con `PluginFactory.availablePlugins` (“todos soportados hasta recibir capacidades”).
- Dispositivo descubierto no emparejado (`DeviceFactory.createDiscovered(link)`): usa `PluginFactory.pluginsForCapabilities(link.deviceInfo.incomingCapabilities.orEmpty(), link.deviceInfo.outgoingCapabilities.orEmpty())`.
- Cuando llega información actualizada con capacidades `incoming`/`outgoing` no vacías y distintas, `updateDeviceInfo` recalcula `supportedPlugins` con `pluginsForCapabilities`. Si hay cambios (o es el primer enlace), `addLink` llama a `reloadPluginsFromSettings()`.

### 3.2 Bandas y ajustes de habilitación

El estado habilitado por dispositivo se guarda en `TrustedDevices.getSettings(deviceId)` —el archivo `SharedPreferences` llamado como el `deviceId`, en `MODE_PRIVATE`— con el `pluginKey` como clave booleana:

```kotlin
fun setPluginEnabled(pluginKey: String, value: Boolean) {
    trustedDevices.getSettings(deviceId).edit { putBoolean(pluginKey, value) }
    reloadPluginsFromSettings()
}

fun isPluginEnabled(pluginKey: String): Boolean {
    val enabledByDefault = pluginFactory.getPluginInfo(pluginKey).isEnabledByDefault
    return trustedDevices.getSettings(deviceId)
        .getBoolean(pluginKey, enabledByDefault)
}
```

- `setPluginEnabled` guarda el valor y recarga inmediatamente todos los plugins del dispositivo.
- `isPluginEnabled` usa `PluginInfo.isEnabledByDefault` si no hay valor guardado.
- El mismo archivo de dispositivo (`deviceId`) también contiene los datos de `DeviceInfo` (nombre, tipo, certificado, versión de protocolo), aunque `removeTrustedDevice` lo limpia al desemparejar.

`Device` también ofrece:

- `getPlugin<T>()`, `getPlugin(pluginClass)`, `getPlugin(pluginKey)` → sólo `loadedPlugins`.
- `getPluginIncludingWithoutPermissions(pluginKey)` → primero `loadedPlugins`, luego `pluginsWithoutPermissions`.
- `launchBackgroundReloadPluginsFromSettings()` → lanza `reloadPluginsFromSettings()` en `Dispatchers.IO`.
- `DeviceRepository.getPlugin<T>(deviceId)` → atajo sobre `getDevice(deviceId)?.getPlugin(...)`.

### 3.3 `reloadPluginsFromSettings()`

Es `@Synchronized` y `@WorkerThread`. Pasos:

1. Registra `"reloading plugins"` y guarda `isReachable`.
2. Calcula el conjunto de claves existentes en `loadedPlugins`, `pluginsWithoutPermissions` y `pluginsWithoutOptionalPermissions`; elimina con `removePlugin` las que ya no estén en `supportedPlugins`.
3. Crea un mapa vacío `newPluginsByIncomingInterface`.
4. Para cada `pluginKey` en `supportedPlugins`:
   - Obtiene `PluginInfo`.
   - Calcula `canLoad`:
     - Si el dispositivo está emparejado: `isReachable || (pluginInfo.keepAliveWhenUnreachable && loadedPlugins.containsKey(pluginKey))`.
     - Si no está emparejado: `isReachable && pluginInfo.listenToUnpaired`.
   - `pluginEnabled = canLoad && isPluginEnabled(pluginKey)`.
   - Si `!pluginEnabled`: `removePlugin(pluginKey)`.
   - Si `pluginEnabled && isReachable`: llama a `addPlugin(pluginKey)`. Si devuelve `true`, añade el plugin a `newPluginsByIncomingInterface` para cada tipo de `pluginInfo.supportedPacketTypes`.
   - Si `pluginEnabled && !isReachable` (caso `keepAliveWhenUnreachable` con instancia existente): llama a `destroyPlugin(pluginKey, plugin)` pero deja la instancia en `loadedPlugins`.
5. Asigna `pluginsByIncomingInterface = newPluginsByIncomingInterface` y notifica `onPluginsChanged()`.

### 3.4 `addPlugin`, `removePlugin`, `destroyPlugin`

`addPlugin(pluginKey)`:

1. Reutiliza `loadedPlugins[pluginKey]` si existe; si no, `PluginFactory.instantiatePluginForDevice(pluginKey, device)`. Si no se puede instanciar, devuelve `false`.
2. Comprueba `plugin.isCompatible`. Si es `false`, registra log y devuelve `false` (no llama a `onCreate`).
3. Comprueba `plugin.checkRequiredPermissions()`:
   - Si falta algún permiso requerido:
     - Añade el plugin a `pluginsWithoutPermissions`.
     - Lo quita de `pluginsWithoutOptionalPermissions`.
     - Si `plugin.loadPluginWhenRequiredPermissionsMissing()` es `true`, lo añade también a `loadedPlugins` y continúa hasta `create()`.
     - Si no, lo quita de `loadedPlugins`, llama a `destroyPlugin` (por si estaba cargado antes de perder el permiso) y devuelve `false`.
   - Si los permisos requeridos están concedidos:
     - Añade el plugin a `loadedPlugins`.
     - Lo quita de `pluginsWithoutPermissions`.
     - Si `plugin.checkOptionalPermissions()` es `false`, lo añade a `pluginsWithoutOptionalPermissions`; si es `true`, lo quita de esa banda.
4. Llama a `plugin.create()` (`onCreate()` con guarda `isCreated`). Si lanza una excepción, registra `"plugin failed to load"`, llama a `removePlugin(pluginKey)` y devuelve `false`.
5. Si todo va bien, devuelve `true`.

`removePlugin(pluginKey)`:

- Saca el plugin de `loadedPlugins` (puede ser `null`), y lo elimina de `pluginsWithoutPermissions` y `pluginsWithoutOptionalPermissions`.
- Si existía en `loadedPlugins`, invoca `destroyPlugin` → `plugin.destroy()` (con captura de excepciones) y devuelve `true`; si no existía, devuelve `false`.

Consecuencias prácticas:

- Un plugin con permisos requeridos faltantes se puede mostrar en la UI a través de `pluginsWithoutPermissions` sin haber ejecutado `onCreate`.
- Un plugin que pierde un permiso requerido se destruye y se mueve a `pluginsWithoutPermissions`.
- `SftpPlugin` es el único que usa `loadPluginWhenRequiredPermissionsMissing = true`: se carga y aparece a la vez en `loadedPlugins` y `pluginsWithoutPermissions` para poder responder al paquete de inicio de sesión SFTP con un error de permisos en lugar de quedar completamente inactivo.
- Al deshabilitar un plugin o dejar de ser compatible, `removePlugin` garantiza `onDestroy` sólo si estaba cargado.

### 3.5 Callbacks de cambio de plugins

```kotlin
fun interface PluginsChangedListener {
    fun onPluginsChanged(device: Device)
}
```

- `Device` mantiene una `CopyOnWriteArrayList<PluginsChangedListener>`.
- `addPluginsChangedListener` / `removePluginsChangedListener` registran y quitan listeners.
- `onPluginsChanged()` recorre la lista y llama a `listener.onPluginsChanged(this)`.
- `reloadPluginsFromSettings()` llama siempre a `onPluginsChanged()` al final.
- Algunos plugins llaman a `device.onPluginsChanged()` cuando reciben datos nuevos para que la UI se refresque (por ejemplo `BatteryPlugin` y `ConnectivityReportPlugin` tras actualizar su estado remoto).
- Las features usan `Device.observePluginChanges()`, que convierte el callback en un `Flow` y lo quita al dejar de recogerlo.

### 3.6 Relación con `DeviceRepository` y `BackgroundService`

- **`KdeConnect` (`Application`)**: en `onCreate()` inicia Koin y prepara el certificado antes de cargar los dispositivos recordados.
- **`DeviceRepository`**:
  - Guarda los `Device` y los entrega con `getDevices()`, `getDevice(id)` y `observeDevices()`.
  - Recibe los enlaces de `BaseLinkProvider`, crea o actualiza `Device` y llama a `addLink`/`removeLink`; `Device` recarga plugins al conectar/desconectar.
  - `reloadAllPlugins()` ejecuta `reloadPluginsFromSettings()` en cada dispositivo, fuera del hilo principal. Se invoca cuando vuelven permisos (por ejemplo desde `PluginDialogHost` tras conceder permisos o desde `MainActivity` al conceder `POST_NOTIFICATIONS`).
- **`BackgroundService`**:
  - No es dueño del ciclo de vida de los plugins: mantiene los enlaces (`DeviceLinks`), la notificación persistente y escucha los cambios de red.
  - `ConnectedDevices` le dice qué dispositivos están conectados y si tienen comandos. `ServiceNotificationFactory` decide con eso las acciones: portapapeles (si no se sincroniza solo), enviar archivos y ejecutar comandos.
  - Un plugin no conoce el servicio. Si algo suyo cambia lo que se muestra, llama a `device.onPluginsChanged()`, como `RunCommandPlugin` al recibir otra lista de comandos.
  - `BackgroundService` no destruye ni recarga plugins directamente; el ciclo lo controla `Device` a partir de los enlaces y `KdeConnect`.

---

## 4. Permisos y diálogos: `PluginDialogSpec` y `PluginDialogHost`

### 4.1 `PluginDialogSpec`

`org.kde.kdeconnect.plugins.PluginDialogSpec` es un `data class` independiente de Compose/Android UI:

```kotlin
data class PluginDialogSpec(
    @StringRes val titleRes: Int? = null,
    val title: String? = null,
    @StringRes val messageRes: Int? = null,
    val message: String? = null,
    @StringRes val positiveButtonRes: Int? = R.string.ok,
    @StringRes val negativeButtonRes: Int? = R.string.cancel,
    val permissions: Array<String> = emptyArray(),
    val intentAction: String? = null,
    val intentUri: String? = null,
    val reloadPluginsOnResult: Boolean = false,
    val openPluginSettings: Boolean = false,
    val onPositive: (() -> Unit)? = null,
    val onDismiss: (() -> Unit)? = null,
)
```

| Campo | Uso |
|---|---|
| `titleRes` / `title` | Título del diálogo. `title` (texto) tiene prioridad sobre `titleRes`. |
| `messageRes` / `message` | Cuerpo del diálogo. `message` tiene prioridad sobre `messageRes`. |
| `positiveButtonRes` | Texto del botón positivo; por defecto `R.string.ok`. Si es `null`, `PluginDialogHost` usa `R.string.ok`. |
| `negativeButtonRes` | Texto del botón negativo; por defecto `R.string.cancel`. Si es `null` (o se pasa explícitamente `null`), no se muestra botón negativo. |
| `permissions` | Array de permisos de Android que se piden con `ActivityResultContracts.RequestMultiplePermissions`. Si no está vacío, tiene prioridad sobre `intentAction` y `openPluginSettings`. |
| `intentAction` / `intentUri` | Acción e URI opcional para lanzar un ajuste del sistema (por ejemplo accesibilidad, IME, acceso a notificaciones o permisos de almacenamiento). `intentAction` tiene prioridad sobre `openPluginSettings` si no hay `permissions`. |
| `reloadPluginsOnResult` | Si es `true`: en permisos, recarga todos los plugins si se concedió al menos uno; en intents, lanza con `StartActivityForResult` y recarga todos los plugins al volver. |
| `openPluginSettings` | Si no hay permisos ni intent y se proporciona `deviceId`, abre el detalle del plugin (`pluginKey`). |
| `onPositive` | Callback ejecutado al pulsar el botón positivo cuando no aplica ningún caso anterior (ni permisos, ni intent, ni `openPluginSettings`). |
| `onDismiss` | Callback invocado por `complete()` al cerrar el diálogo, tanto al cancelar/descartar como después de una acción positiva. |

### 4.2 Generación por defecto desde `Plugin`

`Plugin.requestPermissionDialog` crea:

```kotlin
PluginDialogSpec(
    title = displayName,
    messageRes = reason,
    permissions = permissions,
    reloadPluginsOnResult = true,
)
```

Por tanto, los diálogos por defecto de permisos requeridos/opcionales:

- muestran el nombre del plugin como título;
- usan `permissionExplanation` / `optionalPermissionExplanation` como mensaje;
- piden los permisos con `RequestMultiplePermissions`;
- si se concede alguno, llaman a `deviceRepository.reloadAllPlugins()`.

### 4.3 Renderizado y flujo de `PluginDialogHost`

`PluginDialogHost` (`feature/pluginsettings/presentation/permission`) lo dibuja como una hoja inferior (`PluginDialogSheet`):

```kotlin
@Composable
internal fun PluginDialogHost(
    dialog: PluginDialogSpec,
    onOpenPluginSettings: () -> Unit,
    onShareFolderPicked: (uri: String) -> Unit,
    onPermissionsChanged: () -> Unit,
    icon: ImageVector = AppIcons.Lock,
    onFinished: () -> Unit,
)
```

El llamador debe mantenerlo en la composición hasta que se invoque `onFinished()`. `feature/pluginsettings/presentation/permission/PluginPermissionDialog` obtiene el `PluginDialogSpec` (`plugin.permissionExplanationDialog` u `optionalPermissionExplanationDialog` según `optional`) y sólo elimina el target en `onFinished`.

Comportamiento:

1. **Cierre único**: `complete()` comprueba el flag `finished`, marca `finished = true`, oculta el diálogo, invoca `dialog.onDismiss?.invoke()` y llama a `onFinished()`. Tanto el descarte (`onDismissRequest`) como el botón negativo invocan `complete()`.
2. **Título/mensaje/botones**: resuelve `title`/`titleRes`, `message`/`messageRes`, `positiveButtonRes` (o `R.string.ok`) y `negativeButtonRes`.
3. **Botón positivo**, por orden:
   - **Permisos** (`dialog.permissions.isNotEmpty()`): oculta el diálogo y lanza `permissionsLauncher.launch(dialog.permissions)`. Al recibir resultados:
     - si `reloadPluginsOnResult` y algún resultado es `true`, llama a `deviceRepository.reloadAllPlugins()`;
     - si `Build.VERSION.SDK_INT >= Q` y `results[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true`, lanza el `OpenDocumentTree` launcher interno;
     - en caso contrario, `complete()`.
     - El `OpenDocumentTree` interno, si devuelve URI, llama a `onShareFolderPicked(uri)`, que guarda la carpeta de destino de Compartir; siempre acaba en `complete()`.
   - **Intent de sistema** (`!dialog.intentAction.isNullOrEmpty()`): construye `Intent(action)` o `Intent(action, dialog.intentUri!!.toUri())`.
     - Si `reloadPluginsOnResult`: oculta el diálogo y lanza con `StartActivityForResult`; al volver (cualquier resultado) llama a `deviceRepository.reloadAllPlugins()` y `complete()`.
     - Si no: `context.startActivity(intent)` y `complete()`.
     - Si se lanza `ActivityNotFoundException`, se captura y se hace `complete()`.
   - **Abrir ajustes del plugin** (`dialog.openPluginSettings`): oculta el diálogo, llama a `onOpenPluginSettings()` y a `complete()`.
   - **Callback personalizado**: ejecuta `dialog.onPositive?.invoke()` y `complete()`.

Notas de implementación:

- Los permisos tienen prioridad sobre cualquier intent; si un plugin quiere pedir permisos y después abrir ajustes, debe modelar el flujo con `onPositive`, o realizar el segundo paso en una pantalla de ajustes propia (como hace `FindMyPhoneSettingsScreen` con la cámara).
- `PluginDialogHost` también tiene un `OpenDocumentTree` propio, pero el flujo normal de selección de carpeta/destino se implementa en pantallas concretas (`ShareSettingsScreen`, `StorageLocationsRoot`) con sus propios launchers.
- `onDismiss` se ejecuta también tras el botón positivo; no debe usarse como “sólo cancelación”.

### 4.4 Dónde se muestran los diálogos

- `DeviceDetailsRepositoryImpl` calcula:
  - `pluginsNeedPermissions = device.pluginsWithoutPermissions.values.filter { device.isPluginEnabled(plugin.pluginKey) }`.
  - `pluginsNeedOptionalPermissions = device.pluginsWithoutOptionalPermissions.values.filter { device.isPluginEnabled(plugin.pluginKey) }`.
- La pantalla del dispositivo los muestra en «necesitan permiso» y «necesitan permiso opcional». Tocar uno abre `feature/pluginsettings/presentation/permission/PluginPermissionDialog`, que pide el `PluginDialogSpec` al plugin y se lo pasa a `PluginDialogHost`.
- La lista de plugins no muestra estos diálogos: abre el detalle solo si el plugin está activo y el dispositivo, accesible y emparejado.

### 4.5 Ejemplos actuales de `PluginDialogSpec` personalizados

| Plugin | Disparador / flujo |
|---|---|
| `ContactsPlugin` | Si falta `READ_CONTACTS`, usa el diálogo por defecto con `contacts_permission_explanation`. Si ya está concedido, muestra confirmación con `onPositive` que guarda `acceptedToTransferContacts` y llama a `device.launchBackgroundReloadPluginsFromSettings()`. |
| `SftpPlugin` | API ≥ 30: `intentAction = Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`, `intentUri = "package:${context.packageName}"`, `reloadPluginsOnResult = true`. API < 30: `openPluginSettings = true`, botón positivo `R.string.ok`. |
| `RemoteKeyboardIMEPlugin` | `intentAction = Settings.ACTION_INPUT_METHOD_SETTINGS`, `reloadPluginsOnResult = true`. |
| `RemoteKeyboardPlugin` | `intentAction = Settings.ACTION_ACCESSIBILITY_SETTINGS`, `reloadPluginsOnResult = true`. |
| `MouseReceiverPlugin` | `intentAction = Settings.ACTION_ACCESSIBILITY_SETTINGS`, `reloadPluginsOnResult = true`. |
| `NotificationsPlugin` | `intentAction = "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"`, `reloadPluginsOnResult = true`. |
| `MprisReceiverPlugin` | Misma acción literal de acceso a notificaciones, `reloadPluginsOnResult = true`. |
| Plugins con permisos runtime | `ContactsPlugin` (`READ_CONTACTS`), `ReceiveNotificationsPlugin` (`POST_NOTIFICATIONS` API 33+), `FindMyPhonePlugin` (`POST_NOTIFICATIONS` API 33+), `ConnectivityReportPlugin`/`TelephonyPlugin`/`SMSPlugin` (permisos de teléfono/SMS), `SharePlugin` (permisos opcionales según API), `MprisPlugin` (`POST_NOTIFICATIONS` opcional). |

---

## 5. Ajustes de plugins en Compose

### 5.1 Lista y detalle

`PluginListRoot` (`feature/pluginlist`) muestra los plugins de un dispositivo y `PluginSettingsRoot` (`feature/pluginsettings`) los ajustes de uno. El comportamiento y la pantalla de cada plugin están en [screens-and-navigation.md](screens-and-navigation.md), sección 4.

### 5.2 Cómo se describe un ajuste

```kotlin
enum class SwitchSetting { PresenterVolumeKeys, ... }   // domain/model
```

1. El ajuste se declara en `SwitchSetting`, `NumberSetting` o `TextSetting`, con su plugin.
2. `data/preferences/SettingKeys` le da la clave que lee el plugin.
3. `SettingGroups.kt` (`presentation/model`) dice en qué grupo va, con qué textos y con qué control.

`PluginSettingsRepositoryImpl` lee y guarda en `plugin.preferences`, así que cada ajuste queda en el archivo que marca `settingsScope`. Si otra parte cambia el valor, la pantalla se entera.

### 5.3 Ajustes con pantalla propia

Entrada remota, compartir, encontrar mi teléfono, notificaciones y acceso a archivos. Las dos últimas tienen su `ViewModel` (`NotificationAppsViewModel` y `StorageLocationsViewModel`), porque leen las apps instaladas y las carpetas elegidas.

### 5.4 Quién lee los ajustes

El plugin sigue leyendo sus preferencias para aplicar el protocolo. Una feature que necesita un ajuste lo pide a su propio repositorio, nunca a `feature/pluginsettings`.

### 5.5 Preservación de claves y archivos de `SharedPreferences`

La migración a Compose debe conservar datos existentes:

1. **No cambiar `pluginKey`** (nombre simple de la clase) sin migrar: afecta al archivo `PER_PLUGIN`/`PER_DEVICE`, a la clave de habilitado en el `SharedPreferences` del dispositivo y a `PluginFactory`.
2. **No cambiar `settingsScope`** de plugins ya publicados: cambiar de archivo equivale a perder las preferencias previas. `APP_WIDE` sigue apuntando a `${packageName}_preferences` gracias a `DefaultPreferences`, que replica el archivo por defecto de `PreferenceManager`.
3. **Reutilizar las mismas claves** que usaban los antiguos XML de preferencias. La mayoría están definidas como recursos `translatable="false"` en `strings.xml`; por ejemplo:
   - `clipboard_skip_sensitive_sync`
   - `remotekeyboard_editing_only`
   - `mousepad_single_tap_key`, `mousepad_double_tap_key`, `mousepad_triple_tap_key`, `mousepad_sensitivity_key`, `mousepad_acceleration_profile_key`, `mousepad_scroll_direction`, `mousepad_scroll_sensitivity`, `gyro_mouse_enabled`, `gyro_mouse_sensitivity`, `mouse_buttons_enabled`, `doubletap_drag_enabled`, `pref_sendkeystrokes_enabled`, `pref_send_safe_text_immediately`, `pref_mousepad_show_keyboard`, `bigscreen_show_back`, `bigscreen_show_home`, `bigscreen_show_close`, `bigscreen_hide_mouse_input`
   - `mpris_interval_time`, `mpris_notification_enabled`, `mpris_keepwatching_enabled`, `mpris_volume_control_enabled`
   - `digitizer_hide_draw_button`, `digitizer_draw_button_side`
   - `findmyphone_ringtone`, `findmyphone_flashlight`
   - `set_runcommand_name_as_title` (constante `CommandTitlePreference.KEY`; antes era un texto traducible y `restoreTranslated` recupera lo guardado con la clave traducida)
   - `pref_notification_screen_off`
   - `set_group_message_as_mms`, `set_long_text_as_mms`, `convert_to_mms_after`
   - `telephony_blocked_numbers`
   - `key_sftp_storage_info_list`
   - `share_destination_custom`, `share_destination_folder_uri`, `share_notification_preference`
   - `pref_presenter_enable_volume_keys`, `pref_presenter_sensitivity`
4. **Mantener los valores por defecto** usados por los helpers de Compose (coinciden con los antiguos XML): por ejemplo `clipboard_skip_sensitive_sync=false`, `remotekeyboard_editing_only=true`, sensibilidad de presentación=`50`, `mpris_interval_time="10000000"`, `set_group_message_as_mms=true`, `convert_to_mms_after="3"`, etc.
5. **Serializaciones persistidas**: `StorageInfoPreferences` (`plugins/sftp`) guarda `DisplayName`/`Uri` en JSON con esos nombres exactos; `RunCommandPlugin` guarda la lista de comandos en `commands_preference_<deviceId>` (JSON) y el widget guarda su `deviceId` en el archivo separado `"org.kde.kdeconnect_tp.WidgetProvider"` bajo `appwidget_<id>`; `SharePlugin` guarda URLs pendientes en `key_unreachable_url_list<deviceId>`; `AppDatabase` mantiene la base SQLite `Applications`/`PrivacyOpts` y el archivo `app_database`.
6. **Claves no compartidas**: aunque `APP_WIDE` comparte archivo, usar prefijos/claves existentes evita colisiones; las claves de `contacts` (`acceptedToTransferContacts`) son `PER_DEVICE`.

---

## 6. Inventario completo de plugins

Hay 24 plugins descubiertos por KSP (todos con `@LoadablePlugin`). La tabla de metadatos muestra `settingsScope` efectivo (incluido el valor por defecto) y su pantalla de ajustes; la tabla de contrato resume permisos, paquetes y UI propia.

### 6.1 Metadatos y pantalla de ajustes

| Directorio bajo `plugins/` | Clase (pluginKey) | `displayName` / `description` (`R.string.*`) | `settingsScope` | `hasSettings` | Pantalla de ajustes |
|---|---|---|---|---|---|
| `battery` | `BatteryPlugin` | `pref_plugin_battery` / `pref_plugin_battery_desc` | `PER_PLUGIN` (defecto; no usa prefs) | `false` | — |
| `clipboard` | `ClipboardPlugin` | `pref_plugin_clipboard` / `pref_plugin_clipboard_desc` | `PER_DEVICE` | `true` | `PluginSettingsScreen` |
| `connectivityreport` | `ConnectivityReportPlugin` | `pref_plugin_connectivity_report` / `pref_plugin_connectivity_report_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `contacts` | `ContactsPlugin` | `pref_plugin_contacts` / `pref_plugin_contacts_desc` | `PER_DEVICE` | `false` (guarda el consentimiento `acceptedToTransferContacts` en sus preferencias) | — (diálogo de confirmación) |
| `digitizer` | `DigitizerPlugin` | `pref_plugin_digitizer` / `pref_plugin_digitizer_desc` | `APP_WIDE` | `true` | `PluginSettingsScreen` |
| `findmyphone` | `FindMyPhonePlugin` | `findmyphone_title` (variantes `findmyphone_title_tv` y `findmyphone_title_tablet` según `LocalDeviceType.type`) / `findmyphone_description` | `APP_WIDE` | `true` | `FindMyPhoneSettingsScreen` |
| `findremotedevice` | `FindRemoteDevicePlugin` | `pref_plugin_findremotedevice` / `pref_plugin_findremotedevice_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `inputdevicesreceiver` | `InputDevicesReceiverPlugin` | `pref_plugin_inputdevicesreceiver` / `pref_plugin_inputdevicesreceiver_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `mousepad` | `MousePadPlugin` | `pref_plugin_mousepad` / `pref_plugin_mousepad_desc_nontv` | `APP_WIDE` | `true` | `TouchpadSettingsScreen` |
| `mousereceiver` | `MouseReceiverPlugin` | `mouse_receiver_plugin_name` / `mouse_receiver_plugin_description` | `PER_PLUGIN` (defecto) | `false` | — |
| `mpris` | `MprisPlugin` | `pref_plugin_mpris` / `pref_plugin_mpris_desc` | `APP_WIDE` | `true` | `PluginSettingsScreen` |
| `mprisreceiver` | `MprisReceiverPlugin` | `pref_plugin_mprisreceiver` / `pref_plugin_mprisreceiver_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `notifications` | `NotificationsPlugin` | `pref_plugin_notifications` / `pref_plugin_notifications_desc` | `PER_PLUGIN` (defecto; no lo sobrescribe) | `true` | `NotificationAppsRoot` |
| `ping` | `PingPlugin` | `pref_plugin_ping` / `pref_plugin_ping_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `presenter` | `PresenterPlugin` | `pref_plugin_presenter` / `pref_plugin_presenter_desc` | `APP_WIDE` | `true` | `PluginSettingsScreen` |
| `receivenotifications` | `ReceiveNotificationsPlugin` | `pref_plugin_receive_notifications` / `pref_plugin_receive_notifications_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `remotekeyboard` | `RemoteKeyboardPlugin` | `pref_plugin_remotekeyboard_accessibility` / `pref_plugin_remotekeyboard_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `remotekeyboardime` | `RemoteKeyboardIMEPlugin` | `pref_plugin_remotekeyboard_ime` / `pref_plugin_remotekeyboard_desc` | `APP_WIDE` | `true` | `PluginSettingsScreen` |
| `runcommand` | `RunCommandPlugin` | `pref_plugin_runcommand` / `pref_plugin_runcommand_desc` | `APP_WIDE` | `true` | `PluginSettingsScreen` |
| `sftp` | `SftpPlugin` | `pref_plugin_sftp` / `pref_plugin_sftp_desc` | `PER_DEVICE` | `!NativeStorage.isSupported` (false en API ≥ 30; true en API < 30) | `StorageLocationsRoot` (sólo cuando `hasSettings=true`) |
| `share` | `SharePlugin` | `pref_plugin_sharereceiver` / `pref_plugin_sharereceiver_desc` | `APP_WIDE` | `true` | `ShareSettingsScreen` |
| `sms` | `SMSPlugin` | `pref_plugin_telepathy` / `pref_plugin_telepathy_desc` | `APP_WIDE` | `true` | `PluginSettingsScreen` |
| `systemvolume` | `SystemVolumePlugin` | `pref_plugin_systemvolume` / `pref_plugin_systemvolume_desc` | `PER_PLUGIN` (defecto) | `false` | — (el reproductor muestra sus salidas) |
| `telephony` | `TelephonyPlugin` | `pref_plugin_telephony` / `pref_plugin_telephony_desc` | `APP_WIDE` | `true` | `PluginSettingsScreen` |

### 6.2 Permisos, tipos de paquete y UI propia

Los tipos de paquete son los declarados en `supportedPacketTypes` (entrantes) y `outgoingPacketTypes` (salientes). Todos usan el prefijo `kdeconnect.`.

| Plugin | Permisos requeridos / comprobación | Permisos opcionales / extras | `supportedPacketTypes` | `outgoingPacketTypes` | UI propia y notas |
|---|---|---|---|---|---|
| `BatteryPlugin` | — | — | `battery` | `battery` | Sin UI propia. Registra un `BroadcastReceiver` de batería en `onCreate` y lo desregistra en `onDestroy`; envía/recibe `kdeconnect.battery`; `remoteBatteryInfo` se muestra en la pantalla del dispositivo. |
| `ClipboardPlugin` | — (en API ≥ 29 `canSyncAutomatically` comprueba manualmente `READ_LOGS`; sin `requiredPermissions`) | — | `clipboard`, `clipboard.connect` | `clipboard`, `clipboard.connect` | Botón `Send clipboard` si no hay sincronización automática, o entrada de menú si la hay. `ClipboardFloatingActivity` (transparente), `ClipboardTileService` (Quick Settings), `ClipboardListener`; ajuste `skip sensitive` (`clipboard_skip_sensitive_sync`). |
| `ConnectivityReportPlugin` | `READ_PHONE_STATE` | — | `connectivity_report` | `connectivity_report` | Sin UI propia; `ConnectivityListener` en `onCreate`/`onDestroy`; datos mostrados en la pantalla del dispositivo. |
| `ContactsPlugin` | `READ_CONTACTS` + `checkRequiredPermissions` exige `acceptedToTransferContacts=true` | — | `contacts.request_all_uids_timestamps`, `contacts.request_vcards_by_uid` | `contacts.response_uids_timestamps`, `contacts.response_vcards` | Sin actividad/ajustes; diálogo custom de consentimiento por dispositivo (`PER_DEVICE`). Procesa las peticiones en `device.dispatchers.io`; divide respuestas vCard grandes en varios paquetes (límite aproximado 20 MiB de caracteres). |
| `DigitizerPlugin` | — | — | `[]` | `digitizer.session`, `digitizer` | `isEnabledByDefault = LocalDeviceType.isTablet`; `keepAliveWhenUnreachable = true`. Botón abre `ToolScreen.Digitizer`; ajustes `digitizer_hide_draw_button`, `digitizer_draw_button_side`. |
| `FindMyPhonePlugin` | `POST_NOTIFICATIONS` en API ≥ 33 (`emptyArray()` antes); `permissionExplanation = findmyphone_notifications_explanation` | `CAMERA` comprobado/usado desde ajustes y `startFlashing()` (`isPermissionGranted`) | `findmyphone.request` | `[]` | `FindMyPhoneActivity` (Compose, `setShowWhenLocked`/`FLAG_TURN_SCREEN_ON`), `FindMyPhoneReceiver`, notificación de alta prioridad/`fullScreenIntent`; `onPacketReceived` lanza activity si app en primer plano o API < Q; si no, reproduce sonido/linterna o publica notificación según estado de pantalla. Ajustes: tono (`findmyphone_ringtone`) y linterna (`findmyphone_flashlight`). |
| `FindRemoteDevicePlugin` | — | — | `[]` | `findmyphone.request` | Entrada de menú `ring` que envía `FindMyPhonePlugin.PACKET_TYPE_FINDMYPHONE_REQUEST`. Sin ajustes ni actividad. |
| `InputDevicesReceiverPlugin` | — (`minSdk = N`) | — | `mousepad.request`, `shareinputdevices.request` | `shareinputdevices` | Sin UI propia ni ajustes. Depende de `MouseReceiverPlugin`; comparte el objeto `Cursor` con `KdeConnectAccessibilityService`; `onPacketReceived` reenvía eventos al `MouseReceiverPlugin` si está disponible o libera el cursor si no. |
| `MousePadPlugin` | — | `RECORD_AUDIO`, que pide `BigscreenRoot` (no declarado en `optionalPermissions`) | `mousepad.keyboardstate` | `mousepad.request` | `keepAliveWhenUnreachable = true`. Botones: `ToolScreen.RemoteInput` y, en TV, `ToolScreen.Bigscreen` (oculta el primero según `bigscreen_hide_mouse_input`). Interfaz en `feature/remoteinput`. Ajustes: gran cantidad de claves de teclado/ratón/giroscopio/teclas de TV (ver 5.5). |
| `MouseReceiverPlugin` | `checkRequiredPermissions()` exige `KdeConnectAccessibilityService.instance != null`; diálogo abre ajustes de accesibilidad (`@RequiresApi(N)`, `minSdk = N`) | — | `mousepad.request` | `[]` | Sin UI propia ni ajustes. Convierte paquetes de ratón en gestos/teclas mediante `KdeConnectAccessibilityService` (clic, scroll, mover cursor, botones, etc.). |
| `MprisPlugin` | — | `POST_NOTIFICATIONS` en API ≥ 33; explicación `mpris_notifications_explanation` | `mpris` | `mpris.request` | `keepAliveWhenUnreachable = true`. Botón abre `ToolScreen.Player`; interfaz en `feature/media`. Usa `MprisMediaSession`, notificación de control multimedia, `MprisMediaNotificationReceiver`, `AlbumArtCache`, `SystemVolumeProvider`; ajustes `mpris_interval_time`, `mpris_notification_enabled`, `mpris_keepwatching_enabled`, `mpris_volume_control_enabled`. |
| `MprisReceiverPlugin` | `checkRequiredPermissions()` exige `NotificationReceiver.hasReadNotificationsPermission(context)`; diálogo abre acceso a notificaciones | — | `mpris.request` | `mpris` | Sin UI propia ni ajustes. `MediaSessionManager` registra listener usando `NotificationReceiver` como componente; publica lista de reproductores/metadatos/portada (`MprisReceiverPlayer`). |
| `NotificationsPlugin` | `checkRequiredPermissions()` exige `NotificationReceiver.hasReadNotificationsPermission(context)`; diálogo abre acceso a notificaciones | — | `notification.request`, `notification.reply`, `notification.action` | `notification` | `NotificationReceiver` (`NotificationListenerService`) en `onCreate`/`onDestroy`; `NotificationAppsRoot` con filtro de apps (`AppDatabase`) y `pref_notification_screen_off`; procesa acciones/replies/notificaciones. Sin `settingsScope` override → `PER_PLUGIN`. |
| `PingPlugin` | — (en API ≥ 33 comprueba manualmente `POST_NOTIFICATIONS`; si no está concedido muestra `Toast` en lugar de notificación) | — | `ping` | `ping` | Entrada de menú `send ping`; `onPacketReceived` publica notificación (o toast). Sin ajustes ni actividad propia. |
| `PresenterPlugin` | — | — | `[]` | `mousepad.request`, `presenter` | `keepAliveWhenUnreachable = true`; `isCompatible` exige `device.deviceType != DeviceType.PHONE` además de `minSdk`. Botón abre `ToolScreen.Presenter`; interfaz en `feature/presenter`. Ajustes: `pref_presenter_enable_volume_keys` (bool true), `pref_presenter_sensitivity` (int 50). |
| `ReceiveNotificationsPlugin` | `POST_NOTIFICATIONS` en API ≥ 33; `permissionExplanation = receive_notifications_permission_explanation` | — | `notification` | `notification.request` | `isEnabledByDefault = false`; `onCreate` solicita notificaciones existentes con `request=true`; `onPacketReceived` publica notificación local (`setLocalOnly(true)`, canal `receive`). Sin UI/ajustes. |
| `RemoteKeyboardPlugin` | `checkRequiredPermissions()` exige servicio de accesibilidad `KdeConnectAccessibilityService` habilitado; diálogo abre `ACTION_ACCESSIBILITY_SETTINGS`; `minSdk = O` (`@RequiresApi(O)`) | — | `mousepad.request` | `mousepad.echo`, `mousepad.keyboardstate` | Sin UI/ajustes propios. Recibe teclas por accesibilidad (`onPacketReceived` ignora si IME visible); usa `KdeConnectAccessibilityService`; `onCreate`/`onDestroy` notifican `keyboardstate` (con coordinación con `RemoteKeyboardIMEPlugin`). |
| `RemoteKeyboardIMEPlugin` | `checkRequiredPermissions()` exige que la app esté en `InputMethodManager.enabledInputMethodList`; diálogo abre `ACTION_INPUT_METHOD_SETTINGS` | — | `mousepad.request` | `mousepad.echo`, `mousepad.keyboardstate` | `RemoteKeyboardService` (`InputMethodService` con XML `remotekeyboardplugin_keyboard.xml` y metadato `remotekeyboardplugin_method.xml` en manifiesto) + `onCreate` registra `SharedPreferences` listener; `pref` `remotekeyboard_editing_only` (bool true); `APP_WIDE`; mantiene instancias estáticas para el icono de conexión del IME. |
| `RunCommandPlugin` | — | — | `runcommand`, `runcommand.output` | `runcommand.request` | `keepAliveWhenUnreachable = true`. Botón abre `ToolScreen.RunCommand`; interfaz en `feature/runcommand`, con `RunCommandUrlActivity` (deep link `kdeconnect://runcommand/<deviceId>/<key>`); widget `RunCommandWidgetProvider`/`RunCommandWidgetConfigActivity`/`CommandsRemoteViewsService`; `RunCommandControlsProviderService` (Android 11+); ajustes `set_runcommand_name_as_title`; lista de comandos en `commands_preference_<deviceId>` (`DefaultPreferences`). |
| `SftpPlugin` | `checkRequiredPermissions()`: API ≥ 30 exige `Environment.isExternalStorageManager()`; API < 30 exige lista de almacenamiento no vacía; `loadPluginWhenRequiredPermissionsMissing = true` | — | `sftp.request` | `sftp` | `settingsScope = PER_DEVICE`; `hasSettings = !NativeStorage.isSupported` (sólo API < 30); `StorageLocationsRoot` gestiona ubicaciones SAF (`key_sftp_storage_info_list`); en API ≥ 30 usa volúmenes nativos (`StorageManager`) y diálogo `ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`. `onPacketReceived` inicia `SimpleSftpServer`, uno para todos los dispositivos; si cambian las ubicaciones se reinicia en segundo plano. |
| `SharePlugin` | — | `POST_NOTIFICATIONS` en API ≥ 33; `WRITE_EXTERNAL_STORAGE` en API < 30; ninguno en API 30–32 (`optionalPermissionExplanation` según API) | `share.request`, `share.request.update` | `share.request` | Botón abre `ToolScreen.SendFiles`; interfaz en `feature/share` (`SendFilesActivity`, `ShareActivity`, `ShareChooserTargetService`). `ShareBroadcastReceiver` (cancelar transferencias), notificaciones de progreso (`ReceiveNotification`/`UploadNotification`), shortcuts dinámicos; `onDeviceUnpaired` limpia URLs pendientes; ajustes `share_destination_custom`, `share_destination_folder_uri`, `share_notification_preference`; `APP_WIDE`. |
| `SMSPlugin` | `SEND_SMS`, `READ_SMS`, `READ_PHONE_STATE`; `minSdk = O` (`@RequiresApi(O)`); `permissionExplanation = telepathy_permission_explanation` | — | `sms.request`, `sms.request_conversations`, `sms.request_conversation`, `sms.request_attachment` | `sms.messages`, `sms.attachment_file` | Sin UI propia; `ContentObserver` sobre conversaciones y receiver `Transaction.REFRESH` en `onCreate`/`onDestroy`; lee con `MessageReader` y `ConversationReader` y envía con `MessageSender` y `MmsSender` (Klinker); ajustes `set_group_message_as_mms`, `set_long_text_as_mms`, `convert_to_mms_after`; `APP_WIDE`. `MmsSentReceiver` en manifiesto. |
| `SystemVolumePlugin` | — | — | `systemvolume` | `systemvolume.request` | `keepAliveWhenUnreachable = true`; sin ajustes propios. El reproductor muestra las salidas (`feature/media/presentation/outputs`); `SystemVolumeProvider` conecta el volumen remoto con `MprisMediaSession` y teclas de volumen; `Sink`/`Sink.UpdateListener` notifican cambios. |
| `TelephonyPlugin` | `READ_PHONE_STATE`, `READ_CALL_LOG`; `permissionExplanation = telephony_permission_explanation` | `READ_CONTACTS`; `optionalPermissionExplanation = telephony_optional_permission_explanation` | `telephony.request_mute` | `telephony` | Sin pantalla propia; `BroadcastReceiver` de `ACTION_PHONE_STATE_CHANGED` con prioridad 500 en `onCreate`/`onDestroy`; envía eventos ringing/talking/missedCall; ajuste `telephony_blocked_numbers` y `muteRinger`/`unmuteRinger`; `APP_WIDE`. |

### 6.3 Notas transversales del inventario

- **Plataformas/API**: `SMSPlugin` y `RemoteKeyboardPlugin` exigen API 26 (`minSdk = O`); `MouseReceiverPlugin` e `InputDevicesReceiverPlugin` exigen API 24 (`N`); `SftpPlugin` cambia de estrategia en API 30 (`SUPPORTS_NATIVEFS`). `ClipboardPlugin` sólo sincroniza automáticamente en API < 29 o con `READ_LOGS` concedido manualmente.
- **Plugins con pantalla**: `MousePadPlugin`, `MprisPlugin` (con `SystemVolumePlugin`), `PresenterPlugin`, `RunCommandPlugin`, `SharePlugin` y `DigitizerPlugin`. Su interfaz está en una feature.
- **Plugins con actividad o servicio propio**: `ClipboardPlugin` (`ClipboardFloatingActivity` y mosaico) y `RemoteKeyboardIMEPlugin` (`RemoteKeyboardService`).
- **El resto** solo tiene acciones del menú, ajustes o nada.
- **Ajustes dedicados**: 13 plugins tienen `hasSettings = true`: Clipboard, Digitizer, FindMyPhone, MousePad, Mpris, Notifications, Presenter, RemoteKeyboardIME, RunCommand, SFTP (sólo API < 30), Share, SMS y Telephony. `ContactsPlugin` usa `PER_DEVICE` para su consentimiento pero no tiene `hasSettings`.

---

## 7. Patrón de actividades/servicios de plugin y excepciones de plataforma

### 7.1 Actividades Compose y actividades independientes

- Un plugin no tiene pantallas. Su interfaz es una feature y su repositorio lo obtiene con `deviceRepository.getPlugin<T>(deviceId)`.
- Solo hay actividades aparte para lo que abre otra app o el sistema. El inventario está en [screens-and-navigation.md](screens-and-navigation.md), sección 1.1.
- Desde un plugin o un servicio se abre una herramienta con `AppScreens.tool(deviceId, ToolScreen.X)` y sus ajustes con `AppScreens.pluginSettings(deviceId, pluginKey)`. `AppScreens` es un contrato del módulo `plugins` que el plugin recibe por su constructor: así no conoce ninguna actividad.
- `RunCommandPlugin`, `MprisPlugin` y `SystemVolumePlugin` avisan de sus cambios con callbacks. El repositorio de la feature los convierte en `Flow`.

### 7.2 Excepciones de plataforma (XML inevitable)

#### IME / teclado remoto

- `RemoteKeyboardService` extiende `InputMethodService` (no puede ser Compose) y usa `KeyboardView` con el XML `res/xml/remotekeyboardplugin_keyboard.xml`.
- El manifiesto declara el servicio con permiso `android.permission.BIND_INPUT_METHOD`, filtro `android.view.InputMethod` y metadato `android.view.im` apuntando a `res/xml/remotekeyboardplugin_method.xml`.
- La comprobación de permiso es manual (`InputMethodManager.enabledInputMethodList` comprobando `packageName`), no una lista de `requiredPermissions`; el diálogo abre `Settings.ACTION_INPUT_METHOD_SETTINGS`.
- `RemoteKeyboardIMEPlugin` comparte `kdeconnect.mousepad.request` con `RemoteKeyboardPlugin`, `MouseReceiverPlugin`, `InputDevicesReceiverPlugin` y `MousePadPlugin`; cada plugin decide si el paquete es de teclado (`key`/`specialKey`) o de ratón. `RemoteKeyboardService` mantiene el estado `visible` y muestra el icono de conexión según instancias activas de `RemoteKeyboardIMEPlugin`.
- `RemoteKeyboardPlugin` es la alternativa por accesibilidad (`KdeConnectAccessibilityService`), con `minSdk = O`.

#### Widget `RemoteViews` y controles del sistema (`RunCommand`)

- Android no permite Compose dentro de widgets; se conservan:
  - `res/layout/widget_remotecommandplugin.xml` (layout del widget),
  - `res/layout/list_item_entry.xml` (filas de la lista remota),
  - `res/xml/remotecommandplugin_widget.xml` (metadatos `appwidget-provider`).
- Componentes: `RunCommandWidgetProvider` (`AppWidgetProvider`), `CommandsRemoteViewsService` (`RemoteViewsService`) y `RunCommandWidgetDataProvider` (`RemoteViewsFactory`), más `RunCommandWidgetConfigActivity` (ésta sí es Compose) para asignar un dispositivo al widget.
- La configuración del widget se persiste en un `SharedPreferences` propio: nombre `"org.kde.kdeconnect_tp.WidgetProvider"`, clave `appwidget_<appWidgetId>` con el `deviceId`. La lista de comandos se guarda además en `DefaultPreferences` bajo `commands_preference_<deviceId>` para `RunCommandControlsProviderService`.
- `RunCommandControlsProviderService` implementa `ControlsProviderService` (Android 11+, permiso `BIND_CONTROLS`) y adapta RxJava/Flow (`ReplayProcessor`, `FlowAdapters`) para exponer los comandos como controles; requiere `@RequiresApi(R)`.
- `RunCommandUrlActivity` atiende deep links `kdeconnect://runcommand/<deviceId>/<key>` (`ACTION_VIEW`/`NDEF_DISCOVERED` en manifiesto) y ejecuta el comando si el dispositivo está emparejado, alcanzable y el plugin cargado.

#### Accesibilidad (`KdeConnectAccessibilityService`)

- El servicio está en `plugins/src/main/java/org/kde/kdeconnect/KdeConnectAccessibilityService.kt` (no bajo `plugins/`), declarado en manifiesto con `BIND_ACCESSIBILITY_SERVICE` y metadato `res/xml/mouse_receiver_service.xml`; existe variante `res/xml-v34/mouse_receiver_service.xml` que añade `flagInputMethodEditor` (el comentario del XML advierte que en Android 13 el framework falla si se activa antes de API 34).
- Lo usan `MouseReceiverPlugin` (ratón), `RemoteKeyboardPlugin` (teclado) e indirectamente `InputDevicesReceiverPlugin` (cursor compartido). `MouseReceiverPlugin` sólo comprueba `KdeConnectAccessibilityService.instance != null`; `RemoteKeyboardPlugin` comprueba además `AccessibilityManager` que el servicio concreto esté habilitado. Ambos muestran `Settings.ACTION_ACCESSIBILITY_SETTINGS` con `reloadPluginsOnResult=true`.
- La UI de accesibilidad no es Compose: el servicio crea una vista `ImageView` superpuesta (`TYPE_ACCESSIBILITY_OVERLAY`) para el cursor y usa `AccessibilityNodeInfo`, `GestureDescription`/gestos y `InputConnection` para teclado.

#### Listener de notificaciones

- `NotificationReceiver` (`NotificationListenerService`, manifiesto con `BIND_NOTIFICATION_LISTENER_SERVICE`) es un servicio de plataforma que no tiene UI; mantiene listeners (`NotificationsPlugin` y `MprisMediaSession`) y ofrece `RunCommand`/`Start` con callbacks.
- La disponibilidad se comprueba leyendo `Settings.Secure` `"enabled_notification_listeners"` (`hasReadNotificationsPermission`), no con un permiso runtime. El diálogo abre `"android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"`.

#### Quick Settings y notificación de primer plano (`Clipboard`)

- `ClipboardTileService` es un `TileService` (`BIND_QUICK_SETTINGS_TILE`) que abre `ClipboardFloatingActivity` al pulsar; `ClipboardFloatingActivity` es una actividad transparente que lee el portapapeles en `onWindowFocusChanged` y termina.
- En Android 10+ la sincronización automática sólo está activa si el usuario concedió manualmente `READ_LOGS` (y opcionalmente `SYSTEM_ALERT_WINDOW`), documentado en el propio código; si no, `ClipboardPlugin` añade botón en la pantalla del dispositivo y entrada de menú, además de la acción en la notificación persistente de `BackgroundService`.

#### Almacenamiento y SAF (`Share`, `Sftp`)

- `ShareDestination` usa `DefaultPreferences` y permisos persistentes de URI (`takePersistableUriPermission`); `ShareSettingsScreen` y `PluginDialogHost` abren `ActivityResultContracts.OpenDocumentTree`.
- `SftpPlugin` usa `SafFileSystemFactory`/`SafFileSystem` con `DocumentFile`/`SafPath` en API < 30, y `NativeStorageFileSystemFactory` con `StorageManager`/`MANAGE_EXTERNAL_STORAGE` en API ≥ 30. `StorageInfoPreferences` lee y guarda la lista en `plugin.preferences` (`PER_DEVICE`). En SAF, `SafFileOpener` crea y abre archivos, `SafFileMover` los copia y mueve, y `SafFileSystemProvider` une todo.

#### Otros componentes de plataforma

- `MprisMediaSession` usa `MediaSessionCompat`, `NotificationCompat`, `NotificationReceiver`, `SystemVolumeProvider` y notificaciones multimedia; `MprisMediaNotificationReceiver` atiende `ACTION_MEDIA_BUTTON` y acciones de la notificación. En API ≥ 33 comprueba `POST_NOTIFICATIONS` antes de publicar (permiso opcional del plugin).
- `FindMyPhonePlugin` usa `NotificationManager`/`PendingIntent` con `setFullScreenIntent`, `MediaPlayer` en `STREAM_ALARM`, `PowerManager`, `FlashlightBlinker` y `FindMyPhoneActivity`/`FindMyPhoneReceiver` (manifest `USE_FULL_SCREEN_INTENT`, `FindMyPhoneReceiver` exportado). En Android 10+ con app en segundo plano y pantalla apagada muestra notificación de actividad de pantalla completa; si la pantalla está encendida, notificación con acción de broadcast.
- `SharePlugin` usa `FileProvider` (`res/xml/fileprovider_paths.xml`), `ShortcutManagerCompat`, `ShareChooserTargetService` (`BIND_CHOOSER_TARGET_SERVICE`), `ShareBroadcastReceiver` y notificaciones de progreso.
- `SMSPlugin` lee los SMS y los MMS de los `ContentProvider` del sistema, y `MmsSentReceiver` borra el archivo temporal de cada MMS enviado; `TelephonyPlugin` usa un `BroadcastReceiver` de telefonía con prioridad 500.
- Todos los permisos y componentes de plugins se declaran en `src/main/AndroidManifest.xml` (no hay manifiestos por plugin). Las actividades destinadas a lanzarse desde fuera (Share, SendFile, RunCommand URL, etc.) están exportadas explícitamente en el manifiesto.
