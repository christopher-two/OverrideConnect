# Arquitectura de plugins

Documentación técnica del sistema de plugins de Override Connect Android tras la migración de la UI a Jetpack Compose. Se basa en el código actual de `src/main/java/org/kde/kdeconnect` (todos los plugins están escritos en Kotlin).

Puntos clave del modelo actual:

- `PluginFactory` descubre los plugins mediante **KSP** (`classindexksp`) a partir de la anotación `@PluginFactory.LoadablePlugin`. No existe registro manual.
- `Device` decide qué plugins se cargan, los instancia, aplica permisos y notifica cambios.
- La UI de ajustes está centralizada en `PluginSettingsRoute` (`PluginSettingsRoute.kt`). Ya **no existe** `Plugin.getSettingsFragment(...)` ni `PluginSettingsFragment`/`PreferenceFragmentCompat`.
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
| `hasSettings` | `open val Boolean = false` | Indica que el plugin tiene una pantalla de ajustes dedicada. No implica que exista ya una pantalla registrada en la UI: el registro real se hace en `PluginSettingsRoute.kt`. |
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

- Durante `PluginFactory.initPluginInfo(context)` se crean instancias temporales con `setContext(context, null)`: hay `context`, pero **no** hay `device` ni `preferences`. Por eso `displayName`, `description`, `hasSettings`, `isEnabledByDefault`, `listenToUnpairedDevices`, `keepAliveWhenUnreachable`, `supportedPacketTypes` y `outgoingPacketTypes` no deben depender del dispositivo ni de `preferences` (salvo que sepan tolerar su ausencia).
- El constructor del plugin **no debe** registrar listeners, arrancar hilos ni adquirir recursos que luego necesiten liberarse. `Plugin` puede instanciarse y descartarse sin que lleguen a ejecutarse `onCreate`/`onDestroy` (por ejemplo, si faltan permisos obligatorios o para llamar a `onDeviceUnpaired`). Todo registro va en `onCreate()` y su limpieza en `onDestroy()`.
- `context` es `protected`, mientras que `device`, `preferences` y `pluginKey` son de lectura pública.

### 1.2 `settingsScope`, `DefaultPreferences` y archivos de preferencias

`SettingsScope` tiene tres valores:

| Valor | Archivo de `SharedPreferences` | Estado |
|---|---|---|
| `APP_WIDE` | `null` → `DefaultPreferences.get(context)` → archivo `${context.packageName}_preferences` | Marcado `@Deprecated` para plugins nuevos; se conserva por compatibilidad con ajustes existentes y con ajustes globales de la app. |
| `PER_PLUGIN` (por defecto) | `${pluginKey}_preferences` | Preferido para ajustes propios del plugin no dependientes del dispositivo. |
| `PER_DEVICE` | `${device.deviceId}_${pluginKey}_preferences` | Preferido cuando los ajustes son por dispositivo/emparejamiento (por ejemplo Clipboard, Contacts, SFTP). |

`org.kde.kdeconnect.helpers.DefaultPreferences` es simplemente:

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
- `SftpPlugin`: en API ≥ 30 comprueba `Environment.isExternalStorageManager()` y muestra un `PluginDialogSpec` con `intentAction = Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` e `intentUri = "package:${BuildConfig.APPLICATION_ID}"`; en API < 30 comprueba que haya ubicaciones SAF configuradas y muestra un diálogo con `openPluginSettings = true`.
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

Varios plugins pueden declarar el mismo tipo de paquete (por ejemplo `kdeconnect.mousepad.request` lo reciben `InputDevicesReceiverPlugin`, `MouseReceiverPlugin`, `RemoteKeyboardIMEPlugin`, `RemoteKeyboardPlugin` y `MousePadPlugin` según el caso). Cada uno debe inspeccionar los campos del paquete y devolver `false` si no le corresponde. `onPacketReceived` se ejecuta en el hilo que llama a `Device`; el trabajo pesado debe delegarse a hilos (`ThreadHelper`, coroutines, etc.).

El envío se realiza con:

- `device.sendPacket(np)` / `device.sendPacket(np, callback)` asíncronos (cola `Channel` y coroutine de envío).
- `device.sendPacketBlocking(np)` / `device.sendPacketBlocking(np, callback, sendPayloadFromSameThread)` para envíos bloqueantes fuera del hilo principal.
- `Device.sendPacketBlocking` comprueba `supportsPacketType(np.type)` antes de enviar.

### 1.6 Superficie de UI de un plugin: botones y entradas de menú

```kotlin
data class PluginUiButton(
    val name: String,
    @get:DrawableRes val iconRes: Int,
    val onClick: (parentActivity: Activity) -> Unit,
)
data class PluginUiMenuEntry(
    val name: String,
    val onClick: (parentActivity: Activity) -> Unit,
)
```

- `getUiButtons(): List<PluginUiButton> = listOf()`: botones que se muestran en la vista principal del dispositivo (pantalla de plugins de `DeviceRoute`). Se recogen sólo si el dispositivo está emparejado y alcanzable: `device.loadedPlugins.values.flatMap { it.getUiButtons() }`.
- `getUiMenuEntries(): List<PluginUiMenuEntry> = listOf()`: entradas del menú desbordante de la barra superior (`KdeOverflowMenu`), recogidas sólo si el dispositivo está alcanzable: `device.loadedPlugins.values.flatMap { it.getUiMenuEntries() }`.
- Los callbacks reciben la `Activity` actual (`DeviceRoute` pasa `activity`), lo que permite lanzar `startActivity` con un `Intent` propio del plugin.
- `PluginsScreen` muestra los botones en una cuadrícula (`R.integer.plugins_columns`), además de las secciones de plugins a los que les faltan permisos requeridos u opcionales. Estas listas se filtran por `device.isPluginEnabled(plugin.pluginKey)` y `DeviceRoute` las conecta con `PluginDialogHost`.

### 1.7 Propiedades de metadatos que se cachean en `PluginInfo`

`PluginFactory.PluginInfo` copia en el arranque: `displayName`, `description`, `isEnabledByDefault`, `hasSettings`, `listenToUnpaired` (desde `listenToUnpairedDevices`), `keepAliveWhenUnreachable`, `supportedPacketTypes`, `outgoingPacketTypes` e `instantiableClass`. No cachea `settingsScope`, permisos ni `isCompatible`, que se consultan sobre la instancia asociada al dispositivo. Por eso los metadatos deben ser estables y no dependientes del dispositivo; `isCompatible` sí puede usar `device` porque se evalúa después de `setContext(context, device)`.

---

## 2. Descubrimiento y registro de plugins (KSP + `PluginFactory`)

### 2.1 Anotación y generación del índice

Cada plugin se marca con la anotación anidada `PluginFactory.LoadablePlugin`:

```kotlin
import org.kde.kdeconnect.plugins.PluginFactory.LoadablePlugin

@LoadablePlugin
class MyPlugin : Plugin() { ... }
```

o, equivalentemente, `@PluginFactory.LoadablePlugin`.

El procesamiento se configura en `build.gradle.kts`:

```kotlin
ksp {
    arg(
        "com.albertvaka.classindexksp.annotations",
        "org.kde.kdeconnect.plugins.PluginFactory.LoadablePlugin",
    )
}

dependencies {
    // ...
    ksp(libs.classindexksp)
}
```

`classindexksp` (`com.github.albertvaka:classindexksp:1.2`) genera la clase `com.albertvaka.classindexksp.LoadablePlugin`, que contiene las clases anotadas. `PluginFactory` la recorre directamente; no hay llamadas `registerPlugin(...)` ni listas manuales de plugins.

### 2.2 `PluginFactory`

`org.kde.kdeconnect.plugins.PluginFactory` es un `object` con estado inicializado una sola vez en el arranque de la aplicación (`KdeConnect.onCreate()` llama a `PluginFactory.initPluginInfo(this)` antes de cargar los dispositivos recordados).

```kotlin
fun initPluginInfo(context: Context) {
    pluginInfo = com.albertvaka.classindexksp.LoadablePlugin
        .asSequence()
        .map { it.java.getDeclaredConstructor().newInstance() as Plugin }
        .onEach { it.setContext(context, null) }
        .associate { Pair(it.pluginKey, PluginInfo(it)) }
}
```

Características:

- Cada clase de plugin debe tener un constructor público sin argumentos.
- Se crea una instancia temporal con `setContext(context, null)` para leer los metadatos y se asocia por `pluginKey`.
- Si falla la instanciación o algo lanza una excepción, se envuelve en `RuntimeException`.
- Registra en log `"Loaded N plugins"`.

API principal:

| Miembro | Descripción |
|---|---|
| `availablePlugins: Set<String>` | Claves de todos los plugins descubiertos. |
| `incomingCapabilities: Set<String>` | Unión de `supportedPacketTypes` de todos los plugins. |
| `outgoingCapabilities: Set<String>` | Unión de `outgoingPacketTypes` de todos los plugins. |
| `getPluginInfo(pluginKey): PluginInfo` | Devuelve los metadatos; usa `!!`, lanza si la clave no existe. |
| `sortPluginList(plugins: Collection<String>): List<String>` | Ordena por `displayName` para la pantalla de ajustes. |
| `instantiatePluginForDevice(context, pluginKey, device): Plugin?` | Obtiene `PluginInfo.instantiableClass`, invoca su constructor sin argumentos, llama a `setContext(context, device)` y devuelve la instancia; captura excepciones, registra el error y devuelve `null`. |
| `pluginsForCapabilities(incoming: Set<String>, outgoing: Set<String>): Set<String>` | Filtra plugins compatibles con las capacidades del otro dispositivo. |

`PluginInfo` expone: `displayName`, `description`, `isEnabledByDefault`, `hasSettings`, `listenToUnpaired`, `keepAliveWhenUnreachable`, `supportedPacketTypes: Set<String>`, `outgoingPacketTypes: Set<String>` e `instantiableClass: Class<out Plugin>`.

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

Las capacidades propias que se anuncian en el paquete de identidad se construyen en `DeviceHelper.getDeviceInfo(context)`:

```kotlin
DeviceInfo(
    getDeviceId(context),
    SslHelper.certificate,
    getDeviceName(context),
    deviceType,
    PROTOCOL_VERSION,
    PluginFactory.incomingCapabilities,
    PluginFactory.outgoingCapabilities,
)
```

### 2.3 Crear un plugin nuevo en Kotlin/Compose: pasos

1. **Crear el directorio y la clase** bajo `src/main/java/org/kde/kdeconnect/plugins/<directorio>/`. Extender `Plugin` y anotar con `@LoadablePlugin`. El nombre simple de la clase será el `pluginKey`; evita renombrarlo después sin migrar preferencias/estado guardado.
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
3. **Añadir recursos** en `src/main/res/values/strings.xml`: al menos `pref_plugin_<nombre>` y `pref_plugin_<nombre>_desc`. Para claves de preferencias usa recursos con `translatable="false"` si deben conservarse.
4. **Permisos**: si usa permisos de Android, declararlos en `AndroidManifest.xml`, sobrescribir `requiredPermissions`/`optionalPermissions` y, si procede, los textos de explicación. Para permisos especiales (accesibilidad, IME, listener de notificaciones, almacenamiento, consentimiento) sobrescribir `checkRequiredPermissions()`/`checkOptionalPermissions()` y `permissionExplanationDialog` devolviendo un `PluginDialogSpec`.
5. **Ajustes opcionales (Compose)**:
   - Sobrescribir `hasSettings = true` y elegir `settingsScope` (`PER_PLUGIN` o `PER_DEVICE`; `APP_WIDE` sólo si necesitas compatibilidad con un archivo existente).
   - Crear la pantalla en `src/main/java/org/kde/kdeconnect/ui/compose/screen/pluginsettings/` usando `plugin.preferences` y los componentes de `ui/compose/preferences/`.
   - **Registrar la pantalla en `PluginSettingsRoute.kt`**, dentro de `PluginSettingsContent(plugin: Plugin)`:
     ```kotlin
     is MyPlugin -> MyPluginSettingsScreen(plugin)
     ```
     Añadir el import correspondiente. No existe `getSettingsFragment`; si `hasSettings = true` pero no se añade la rama, la ruta muestra el texto de respaldo `"<nombre> settings"`.
   - Mantener las mismas claves/archivo de `SharedPreferences` si el plugin ya existía.
6. **UI propia opcional**:
   - Para acciones puntuales, implementar `getUiButtons()` y/o `getUiMenuEntries()`.
   - Para una pantalla completa, crear una actividad que extienda `ComposeActivity` y use `setComposeContent { ... }`; declararla en `AndroidManifest.xml`. Si se lanza desde fuera de la app o necesita requisitos especiales, puede mantener su propia actividad (por ejemplo `ShareActivity` con filtros `ACTION_SEND`).
   - Si es una pantalla que debe abrirse desde ajustes, usar `PluginSettingsActivity.createIntent(context, deviceId, pluginKey)`.
7. **Declarar componentes de plataforma** en `AndroidManifest.xml` si el plugin aporta actividades, servicios, receptores o permisos. Los plugins no tienen manifiestos separados.
8. **Añadir tests** en `src/test/java/org/kde/kdeconnect/plugins/<nombre>/` si es posible (JUnit, MockK y Robolectric ya están configurados), y documentar el plugin en este archivo.

No hace falta tocar `PluginFactory` ni KSP al añadir una clase anotada: el índice se regenera en la compilación.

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

- Dispositivo recordado/emparejado (`Device(context, deviceId)`): empieza con `PluginFactory.availablePlugins` (“todos soportados hasta recibir capacidades”).
- Dispositivo descubierto no emparejado (`Device(context, link)`): usa `PluginFactory.pluginsForCapabilities(link.deviceInfo.incomingCapabilities.orEmpty(), link.deviceInfo.outgoingCapabilities.orEmpty())`.
- Cuando llega información actualizada con capacidades `incoming`/`outgoing` no vacías y distintas, `updateDeviceInfo` recalcula `supportedPlugins` con `pluginsForCapabilities`. Si hay cambios (o es el primer enlace), `addLink` llama a `reloadPluginsFromSettings()`.

### 3.2 Bandas y ajustes de habilitación

El estado habilitado por dispositivo se guarda en `TrustedDevices.getDeviceSettings(context, deviceId)` —el archivo `SharedPreferences` llamado como el `deviceId`, en `MODE_PRIVATE`— con el `pluginKey` como clave booleana:

```kotlin
fun setPluginEnabled(pluginKey: String, value: Boolean) {
    TrustedDevices.getDeviceSettings(context, deviceId).edit { putBoolean(pluginKey, value) }
    reloadPluginsFromSettings()
}

fun isPluginEnabled(pluginKey: String): Boolean {
    val enabledByDefault = PluginFactory.getPluginInfo(pluginKey).isEnabledByDefault
    return TrustedDevices.getDeviceSettings(context, deviceId)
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
- `KdeConnect.getDevicePlugin<T>(deviceId)` / `getDevicePlugin(deviceId, pluginClass)` → atajo sobre `getDevice()?.getPlugin(...)`.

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

1. Reutiliza `loadedPlugins[pluginKey]` si existe; si no, `PluginFactory.instantiatePluginForDevice(context, pluginKey, this)`. Si no se puede instanciar, devuelve `false`.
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
- `DeviceRoute` y `PluginSettingsRoute` se suscriben con `DisposableEffect` para incrementar un contador `refreshState` y recomponer; `PluginSettingsRoute` además escucha para refrescar la lista y el detalle. Al salir cancelan callbacks y listeners.

### 3.6 Relación con `KdeConnect` y `BackgroundService`

- **`KdeConnect` (`Application`)**:
  - En `onCreate()` inicializa primero `PluginFactory.initPluginInfo(this)`, antes de `loadRememberedDevicesFromSettings()`.
  - Mantiene `devices: ConcurrentHashMap<String, Device>`.
  - `connectionListener` recibe enlaces de `BaseLinkProvider`, crea o actualiza `Device` y llama a `addLink`/`removeLink`; `Device` recarga plugins al conectar/desconectar.
  - `reloadAllDevicePlugins()` lanza en `Dispatchers.IO` un `reloadPluginsFromSettings()` para cada dispositivo. Se invoca cuando vuelven permisos (por ejemplo desde `PluginDialogHost` tras conceder permisos o desde `MainActivity` al conceder `POST_NOTIFICATIONS`).
  - `getDevicePlugin` delega en `device.getPlugin`.
- **`BackgroundService`**:
  - No es dueño del ciclo de vida de los plugins: mantiene los `LinkProvider` (LAN/Bluetooth), la notificación persistente en primer plano y escucha cambios de red.
  - Su notificación en primer plano consulta plugins ya cargados: `ClipboardPlugin.canSyncAutomatically`, lanza `ClipboardFloatingActivity`, `SendFileActivity`, y consulta `device.getPlugin<RunCommandPlugin>()` para añadir la acción de ejecutar comandos si `commandList` no está vacía.
  - Los plugins pueden pedir que se refresque esa notificación con `BackgroundService.instance?.updateForegroundNotification()` (por ejemplo `RunCommandPlugin.onDestroy()` y `onPacketReceived()` al cambiar la lista de comandos).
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
| `openPluginSettings` | Si no hay permisos ni intent y se proporciona `deviceId`, abre `PluginSettingsActivity` en el detalle del plugin (`pluginKey`). |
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
- si se concede alguno, llaman a `KdeConnect.getInstance().reloadAllDevicePlugins()`.

### 4.3 Renderizado y flujo de `PluginDialogHost`

`org.kde.kdeconnect.ui.compose.components.PluginDialogHost` es la implementación Compose. Firma:

```kotlin
@Composable
fun PluginDialogHost(
    dialog: PluginDialogSpec,
    deviceId: String? = null,
    pluginKey: String? = null,
    onFinished: () -> Unit,
)
```

El llamador debe mantenerlo en la composición hasta que se invoque `onFinished()`. `DeviceRoute` guarda `permissionDialogTarget: PermissionDialogTarget?`, calcula el `PluginDialogSpec` (`plugin.permissionExplanationDialog` u `optionalPermissionExplanationDialog` según `optional`) y sólo elimina el target en `onFinished`.

Comportamiento:

1. **Cierre único**: `complete()` comprueba el flag `finished`, marca `finished = true`, oculta el diálogo, invoca `dialog.onDismiss?.invoke()` y llama a `onFinished()`. Tanto el descarte (`onDismissRequest`) como el botón negativo invocan `complete()`.
2. **Título/mensaje/botones**: resuelve `title`/`titleRes`, `message`/`messageRes`, `positiveButtonRes` (o `R.string.ok`) y `negativeButtonRes`. Muestra un `AlertDialog` de Material 3.
3. **Botón positivo**, por orden:
   - **Permisos** (`dialog.permissions.isNotEmpty()`): oculta el diálogo y lanza `permissionsLauncher.launch(dialog.permissions)`. Al recibir resultados:
     - si `reloadPluginsOnResult` y algún resultado es `true`, llama a `KdeConnect.getInstance().reloadAllDevicePlugins()`;
     - si `Build.VERSION.SDK_INT >= Q` y `results[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true`, lanza el `OpenDocumentTree` launcher interno;
     - en caso contrario, `complete()`.
     - El `OpenDocumentTree` interno, si devuelve URI, llama a `ShareDestination.saveStorageLocationPreference(context, uri)` (persiste permiso de URI y guarda las claves de destino de Share); siempre acaba en `complete()`.
   - **Intent de sistema** (`!dialog.intentAction.isNullOrEmpty()`): construye `Intent(action)` o `Intent(action, dialog.intentUri!!.toUri())`.
     - Si `reloadPluginsOnResult`: oculta el diálogo y lanza con `StartActivityForResult`; al volver (cualquier resultado) llama a `KdeConnect.getInstance().reloadAllDevicePlugins()` y `complete()`.
     - Si no: `context.startActivity(intent)` y `complete()`.
     - Si se lanza `ActivityNotFoundException`, se captura y se hace `complete()`.
   - **Abrir ajustes del plugin** (`dialog.openPluginSettings && deviceId != null`): oculta el diálogo, lanza `PluginSettingsActivity.createIntent(context, deviceId, pluginKey)` y llama a `complete()`.
   - **Callback personalizado**: ejecuta `dialog.onPositive?.invoke()` y `complete()`.

Notas de implementación:

- Los permisos tienen prioridad sobre cualquier intent; si un plugin quiere pedir permisos y después abrir ajustes, debe modelar el flujo con `onPositive`, o realizar el segundo paso en una pantalla de ajustes propia (como hace `FindMyPhonePluginSettingsScreen` con cámara/tono).
- `PluginDialogHost` también tiene un `OpenDocumentTree` propio, pero el flujo normal de selección de carpeta/destino se implementa en pantallas concretas (`SharePluginSettingsScreen`, `SftpPluginSettingsScreen`) con sus propios launchers.
- `onDismiss` se ejecuta también tras el botón positivo; no debe usarse como “sólo cancelación”.

### 4.4 Dónde se muestran los diálogos

- En `DeviceRoute`, la pantalla `PluginsScreen` recibe:
  - `pluginsNeedPermissions = device.pluginsWithoutPermissions.values.filter { device.isPluginEnabled(plugin.pluginKey) }`.
  - `pluginsNeedOptionalPermissions = device.pluginsWithoutOptionalPermissions.values.filter { device.isPluginEnabled(plugin.pluginKey) }`.
  - Al pulsar un plugin de esas listas se crea un `PermissionDialogTarget` con `optional = false/true` y se muestra `PluginDialogHost` con `deviceId`, `pluginKey` y el spec correspondiente.
- Los plugins sin permisos se muestran en las secciones “necesitan permiso” / “necesitan permiso opcional” de `PluginsScreen`.
- `PluginDialogHost` no se usa en `PluginSettingsRoute`; el flujo normal de la lista abre el detalle sólo cuando el plugin está habilitado, alcanzable, emparejado y tiene `hasSettings`. La excepción es `openPluginSettings`, que puede abrir el detalle directamente desde un diálogo si se pasa `deviceId`/`pluginKey`.

### 4.5 Ejemplos actuales de `PluginDialogSpec` personalizados

| Plugin | Disparador / flujo |
|---|---|
| `ContactsPlugin` | Si falta `READ_CONTACTS`, usa el diálogo por defecto con `contacts_permission_explanation`. Si ya está concedido, muestra confirmación con `onPositive` que guarda `acceptedToTransferContacts` y llama a `device.launchBackgroundReloadPluginsFromSettings()`. |
| `SftpPlugin` | API ≥ 30: `intentAction = Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`, `intentUri = "package:${BuildConfig.APPLICATION_ID}"`, `reloadPluginsOnResult = true`. API < 30: `openPluginSettings = true`, botón positivo `R.string.ok`. |
| `RemoteKeyboardIMEPlugin` | `intentAction = Settings.ACTION_INPUT_METHOD_SETTINGS`, `reloadPluginsOnResult = true`. |
| `RemoteKeyboardPlugin` | `intentAction = Settings.ACTION_ACCESSIBILITY_SETTINGS`, `reloadPluginsOnResult = true`. |
| `MouseReceiverPlugin` | `intentAction = Settings.ACTION_ACCESSIBILITY_SETTINGS`, `reloadPluginsOnResult = true`. |
| `NotificationsPlugin` | `intentAction = "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"`, `reloadPluginsOnResult = true`. |
| `MprisReceiverPlugin` | Misma acción literal de acceso a notificaciones, `reloadPluginsOnResult = true`. |
| Plugins con permisos runtime | `ContactsPlugin` (`READ_CONTACTS`), `ReceiveNotificationsPlugin` (`POST_NOTIFICATIONS` API 33+), `FindMyPhonePlugin` (`POST_NOTIFICATIONS` API 33+), `ConnectivityReportPlugin`/`TelephonyPlugin`/`SMSPlugin` (permisos de teléfono/SMS), `SharePlugin` (permisos opcionales según API), `MprisPlugin` (`POST_NOTIFICATIONS` opcional). |

---

## 5. Ajustes de plugins en Compose

### 5.1 `PluginSettingsActivity` y `PluginSettingsRoute`

`org.kde.kdeconnect.ui.PluginSettingsActivity` extiende `ComposeActivity` y recibe:

- `EXTRA_DEVICE_ID`: obligatorio; si falta lanza `RuntimeException`.
- `EXTRA_PLUGIN_KEY`: opcional; abre directamente el detalle de ese plugin.
- Al recrear la actividad consulta `savedInstanceState?.getString(STATE_OPEN_PLUGIN_KEY)`; calcula `canRestore = savedOpenPluginKey == null || getPluginIncludingWithoutPermissions(savedOpenPluginKey) != null`. Si `canRestore` es `true`, usa `intent.getStringExtra(EXTRA_PLUGIN_KEY)` como `initialPluginKey`; si el plugin guardado ya no existe, abre la lista (`initialPluginKey = null`).
- `createIntent(context, deviceId, pluginKey = null)` es el helper usado por `DeviceRoute`, `PluginDialogHost` (cuando `openPluginSettings = true`), `MprisActivity`, `DigitizerActivity` y `RemoteKeyboardService`.

`PluginSettingsRoute`:

1. Obtiene `device = KdeConnect.getInstance().getDevice(deviceId)`. Si es `null`, llama a `onFinish()`.
2. Mantiene `selectedPluginKey` (inicialmente `initialPluginKey`), `openedFromList` y `refreshState`.
3. Se suscribe a `device.isReachableFlow` y a `PluginsChangedListener`; al recibir un cambio incrementa `refreshState` en el hilo principal.
4. **Lista** (`PluginSettingsListScreen`):
   - Obtiene `PluginFactory.sortPluginList(device.supportedPlugins)`.
   - Cada fila muestra `info.displayName`, `info.description`, `device.isPluginEnabled(key)` y un `Switch`.
   - `canOpenSettings = enabled && info.hasSettings && isReachable && isPaired`.
   - Al pulsar la fila: si `canOpenSettings`, navega al detalle; si no, alterna el estado habilitado. El switch siempre llama a `onTogglePlugin` → `device.setPluginEnabled(key, enabled)` y refresca.
   - En la barra superior, si `SDK_INT > N`, ofrece `PluginStatsMenu` que muestra `DeviceStats.getStatsForDevice(deviceId)` en un `AlertDialog`.
5. **Detalle** (`PluginSettingsDetailScreen`):
   - Recibe `plugin = device.getPluginIncludingWithoutPermissions(pluginKey)` recalculado con `remember(pluginKey, refreshKey)`.
   - Título: `plugin.displayName` o, si es `null`, `PluginFactory.getPluginInfo(pluginKey).displayName`.
   - Si `plugin == null`, muestra un texto de respaldo; si no, llama a `PluginSettingsContent(plugin)`.

`PluginSettingsContent(plugin)` es el punto de registro real de las pantallas de ajustes:

```kotlin
when (plugin) {
    is ClipboardPlugin -> ClipboardPluginSettingsScreen(plugin)
    is PresenterPlugin -> PresenterPluginSettingsScreen(plugin)
    is RemoteKeyboardIMEPlugin -> RemoteKeyboardIMEPluginSettingsScreen(plugin)
    is DigitizerPlugin -> DigitizerPluginSettingsScreen(plugin)
    is MousePadPlugin -> MousePadPluginSettingsScreen(plugin)
    is MprisPlugin -> MprisPluginSettingsScreen(plugin)
    is RunCommandPlugin -> RunCommandPluginSettingsScreen(plugin)
    is NotificationsPlugin -> NotificationsPluginSettingsScreen(plugin)
    is SharePlugin -> SharePluginSettingsScreen(plugin)
    is FindMyPhonePlugin -> FindMyPhonePluginSettingsScreen(plugin)
    is SftpPlugin -> SftpPluginSettingsScreen(plugin)
    is SMSPlugin -> SmsPluginSettingsScreen(plugin)
    is TelephonyPlugin -> TelephonyPluginSettingsScreen(plugin)
    else -> /* texto de respaldo "<displayName> settings" */
}
```

No existe `Plugin.getSettingsFragment`; el registro es esta rama `when` más `hasSettings = true` en el plugin. Todas las pantallas actuales con `hasSettings = true` tienen su rama correspondiente. `PluginSettingsRoute.kt` importa explícitamente las clases de plugin, por lo que añadir un plugin con ajustes requiere editar ese archivo.

### 5.2 Patrones de pantallas de ajustes

Pantallas simples están en `SimplePluginSettingsScreens.kt`:

- `ClipboardPluginSettingsScreen(plugin: Plugin)`
- `PresenterPluginSettingsScreen(plugin: Plugin)`
- `RemoteKeyboardIMEPluginSettingsScreen(plugin: Plugin)`
- `DigitizerPluginSettingsScreen(plugin: Plugin)`
- `MousePadPluginSettingsScreen(plugin: MousePadPlugin)`
- `MprisPluginSettingsScreen(plugin: Plugin)`
- `RunCommandPluginSettingsScreen(plugin: Plugin)`
- `SmsPluginSettingsScreen(plugin: Plugin)`
- `TelephonyPluginSettingsScreen(plugin: Plugin)`

Patrón habitual:

```kotlin
@Composable
fun ExampleSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val key = context.getString(R.string.example_key)
    val checked = rememberBooleanPreference(prefs, key, false)

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            SwitchPreferenceRow(
                title = stringResource(R.string.example_title),
                summary = stringResource(R.string.example_summary),
                checked = checked,
                onCheckedChange = { prefs.edit { putBoolean(key, it) } },
            )
        }
    }
}
```

Componentes disponibles en `org.kde.kdeconnect.ui.compose.preferences`:

- `PreferenceCategory`, `LongSummaryPreferenceCategory`
- `PreferenceRow(title, summary, enabled, onClick, trailing)`
- `SwitchPreferenceRow`
- `ListPreferenceRow` (diálogo con `RadioButton`)
- `SliderPreferenceRow` (valor `Int`, rango 0..100 por defecto, `onValueChange` al finalizar)
- `EditTextPreferenceRow` (diálogo con `OutlinedTextField`, `singleLine`)
- Helpers de lectura: `rememberPreferencesVersion`, `rememberBooleanPreference`, `rememberIntPreference`, `rememberStringPreference`.

### 5.3 `rememberPreferencesVersion` y reactividad

`org.kde.kdeconnect.ui.compose.preferences.PreferencesState.kt` implementa:

```kotlin
@Composable
fun rememberPreferencesVersion(preferences: SharedPreferences): Int {
    var version by remember(preferences) { mutableIntStateOf(0) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            version++
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }
    return version
}
```

- `rememberPreferencesVersion` registra un listener mientras el composable está en composición y lo desregistra en `onDispose`; cada cambio en cualquier clave de ese `SharedPreferences` incrementa `version`.
- `rememberBooleanPreference`, `rememberIntPreference` y `rememberStringPreference` leen `version` y cachean el valor con `remember(version, key, defaultValue)`. Así se recomponen cuando la preferencia cambia, incluso si el cambio viene de otra pantalla o de código nativo.
- Se recomienda usar `plugin.preferences` como fuente; para plugins `APP_WIDE`, eso equivale a `DefaultPreferences.get(context)`.
- Las escrituras se hacen con `prefs.edit { putBoolean(...) }` / `putString(...)` / `putInt(...)` (extensión `androidx.core.content.edit`), que aplica de forma asíncrona.
- No se debe registrar un listener manual para cada preferencia si se usan estos helpers; si se necesita lógica adicional (por ejemplo `SftpPlugin`), usar `SharedPreferences.OnSharedPreferenceChangeListener` en la pantalla o plugin y desregistrarlo en `DisposableEffect`/`onDestroy`.

### 5.4 Pantallas custom destacadas

- **`NotificationsPluginSettingsScreen`**:
  - Lee la clave `pref_notification_screen_off` (recurso `pref_notification_screen_off_key`) con `rememberBooleanPreference`.
  - Usa el singleton `AppDatabase.getInstance(context)` para el filtro por aplicación y las opciones de privacidad (`block contents` / `block images`), que se guardan en una base SQLite separada (`Applications`, `PrivacyOpts`) y en el `SharedPreferences` `app_database` (`all_enabled`).
  - Carga la lista de apps instaladas en `Dispatchers.IO` (`LaunchedEffect`), incluye perfiles de trabajo mediante `LauncherApps`/`UserManager`, filtra apps que puedan notificar (API 33+ con `POST_NOTIFICATIONS`), ofrece búsqueda y un diálogo de opciones extra al mantener pulsada una app.
- **`SftpPluginSettingsScreen`**:
  - Sólo se muestra cuando `SftpPlugin.hasSettings` es `true`, es decir, en API < 30 (`!SimpleSftpServer.SUPPORTS_NATIVEFS`). En API ≥ 30 los ajustes usan almacenamiento nativo y la pantalla no se abre desde la lista.
  - Gestiona la lista de ubicaciones `SftpPlugin.StorageInfo`: añadir/editar con `OpenDocumentTree`, nombre visible, validación de duplicados, modo selección y borrado con liberación de permisos URI persistibles.
  - Persiste la lista serializada como JSON en la clave `key_sftp_storage_info_list` del archivo `PER_DEVICE`; el modelo serializa con `@SerialName("DisplayName")` y `@SerialName("Uri")`, nombres que deben mantenerse por compatibilidad.
  - Llama a `plugin.device.launchBackgroundReloadPluginsFromSettings()` al guardar para reiniciar el servidor con la nueva configuración.
- **`SharePluginSettingsScreen`**:
  - Usa `DefaultPreferences.get(context)` mediante `remember(context)` (equivalente a `plugin.preferences` porque `SharePlugin` es `APP_WIDE`).
  - Claves: `share_destination_custom` (`PREFERENCE_CUSTOMIZE_DESTINATION`), `share_destination_folder_uri` (`PREFERENCE_DESTINATION`) y `share_notification_preference`.
  - El selector de carpeta usa `OpenDocumentTree`; al elegir URI llama a `ShareDestination.saveStorageLocationPreference(context, uri)`, que hace `takePersistableUriPermission` y guarda URI + activa la personalización.
  - La opción de notificaciones ruidosas sólo se muestra en API < 26.
- **`FindMyPhonePluginSettingsScreen`**:
  - Claves: `findmyphone_ringtone` (URI de tono) y `findmyphone_flashlight` (bool).
  - El tono se elige con `RingtoneManager.ACTION_RINGTONE_PICKER` y `StartActivityForResult`; el resumen muestra el título del tono o la URI.
  - El interruptor de linterna pide `Manifest.permission.CAMERA` con `RequestPermission` si falta; si se deniega, muestra toast y abre `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` cuando no tiene sentido mostrar rationale. También sincroniza el estado al volver a la pantalla (`LifecycleEventEffect(ON_RESUME)` y `LaunchedEffect`) apagando el flag si se revocó el permiso.
  - La linterna y el tono son preferencias de `FindMyPhonePlugin` (`APP_WIDE`), pero la lógica de permiso de cámara vive en la pantalla/plugin (`isPermissionGranted`), no en `requiredPermissions` del plugin.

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
   - `set_runcommand_name_as_title`
   - `pref_notification_screen_off`
   - `set_group_message_as_mms`, `set_long_text_as_mms`, `convert_to_mms_after`
   - `telephony_blocked_numbers`
   - `key_sftp_storage_info_list`
   - `share_destination_custom`, `share_destination_folder_uri`, `share_notification_preference`
   - `pref_presenter_enable_volume_keys`, `pref_presenter_sensitivity`
4. **Mantener los valores por defecto** usados por los helpers de Compose (coinciden con los antiguos XML): por ejemplo `clipboard_skip_sensitive_sync=false`, `remotekeyboard_editing_only=true`, sensibilidad de presentación=`50`, `mpris_interval_time="10000000"`, `set_group_message_as_mms=true`, `convert_to_mms_after="3"`, etc.
5. **Serializaciones persistidas**: `SftpPlugin.StorageInfo` guarda `DisplayName`/`Uri` en JSON con esos nombres exactos; `RunCommandPlugin` guarda la lista de comandos en `commands_preference_<deviceId>` (JSON) y el widget guarda su `deviceId` en el archivo separado `"org.kde.kdeconnect_tp.WidgetProvider"` bajo `appwidget_<id>`; `SharePlugin` guarda URLs pendientes en `key_unreachable_url_list<deviceId>`; `AppDatabase` mantiene la base SQLite `Applications`/`PrivacyOpts` y el archivo `app_database`.
6. **Claves no compartidas**: aunque `APP_WIDE` comparte archivo, usar prefijos/claves existentes evita colisiones; las claves de `contacts` (`acceptedToTransferContacts`) son `PER_DEVICE`.

---

## 6. Inventario completo de plugins

Hay 24 plugins descubiertos por KSP (todos con `@LoadablePlugin`/`@PluginFactory.LoadablePlugin`). La tabla de metadatos muestra `settingsScope` efectivo (incluido el valor por defecto) y la pantalla registrada en `PluginSettingsRoute`; la tabla de contrato resume permisos, paquetes y UI propia.

### 6.1 Metadatos y pantalla de ajustes

| Directorio bajo `plugins/` | Clase (pluginKey) | `displayName` / `description` (`R.string.*`) | `settingsScope` | `hasSettings` | Pantalla en `PluginSettingsContent` |
|---|---|---|---|---|---|
| `battery` | `BatteryPlugin` | `pref_plugin_battery` / `pref_plugin_battery_desc` | `PER_PLUGIN` (defecto; no usa prefs) | `false` | — |
| `clipboard` | `ClipboardPlugin` | `pref_plugin_clipboard` / `pref_plugin_clipboard_desc` | `PER_DEVICE` | `true` | `ClipboardPluginSettingsScreen` |
| `connectivityreport` | `ConnectivityReportPlugin` | `pref_plugin_connectivity_report` / `pref_plugin_connectivity_report_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `contacts` | `ContactsPlugin` | `pref_plugin_contacts` / `pref_plugin_contacts_desc` | `PER_DEVICE` | `false` (guarda el consentimiento `acceptedToTransferContacts` en sus preferencias) | — (diálogo de confirmación) |
| `digitizer` | `DigitizerPlugin` | `pref_plugin_digitizer` / `pref_plugin_digitizer_desc` | `APP_WIDE` | `true` | `DigitizerPluginSettingsScreen` |
| `findmyphone` | `FindMyPhonePlugin` | `findmyphone_title` (variantes `findmyphone_title_tv` y `findmyphone_title_tablet` según `DeviceHelper.deviceType`) / `findmyphone_description` | `APP_WIDE` | `true` | `FindMyPhonePluginSettingsScreen` |
| `findremotedevice` | `FindRemoteDevicePlugin` | `pref_plugin_findremotedevice` / `pref_plugin_findremotedevice_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `inputdevicesreceiver` | `InputDevicesReceiverPlugin` | `pref_plugin_inputdevicesreceiver` / `pref_plugin_inputdevicesreceiver_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `mousepad` | `MousePadPlugin` | `pref_plugin_mousepad` / `pref_plugin_mousepad_desc_nontv` | `APP_WIDE` | `true` | `MousePadPluginSettingsScreen` |
| `mousereceiver` | `MouseReceiverPlugin` | `mouse_receiver_plugin_name` / `mouse_receiver_plugin_description` | `PER_PLUGIN` (defecto) | `false` | — |
| `mpris` | `MprisPlugin` | `pref_plugin_mpris` / `pref_plugin_mpris_desc` | `APP_WIDE` | `true` | `MprisPluginSettingsScreen` |
| `mprisreceiver` | `MprisReceiverPlugin` | `pref_plugin_mprisreceiver` / `pref_plugin_mprisreceiver_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `notifications` | `NotificationsPlugin` | `pref_plugin_notifications` / `pref_plugin_notifications_desc` | `PER_PLUGIN` (defecto; no lo sobrescribe) | `true` | `NotificationsPluginSettingsScreen` |
| `ping` | `PingPlugin` | `pref_plugin_ping` / `pref_plugin_ping_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `presenter` | `PresenterPlugin` | `pref_plugin_presenter` / `pref_plugin_presenter_desc` | `APP_WIDE` | `true` | `PresenterPluginSettingsScreen` |
| `receivenotifications` | `ReceiveNotificationsPlugin` | `pref_plugin_receive_notifications` / `pref_plugin_receive_notifications_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `remotekeyboard` | `RemoteKeyboardPlugin` | `pref_plugin_remotekeyboard_accessibility` / `pref_plugin_remotekeyboard_desc` | `PER_PLUGIN` (defecto) | `false` | — |
| `remotekeyboardime` | `RemoteKeyboardIMEPlugin` | `pref_plugin_remotekeyboard_ime` / `pref_plugin_remotekeyboard_desc` | `APP_WIDE` | `true` | `RemoteKeyboardIMEPluginSettingsScreen` |
| `runcommand` | `RunCommandPlugin` | `pref_plugin_runcommand` / `pref_plugin_runcommand_desc` | `APP_WIDE` | `true` | `RunCommandPluginSettingsScreen` |
| `sftp` | `SftpPlugin` | `pref_plugin_sftp` / `pref_plugin_sftp_desc` | `PER_DEVICE` | `!SimpleSftpServer.SUPPORTS_NATIVEFS` (false en API ≥ 30; true en API < 30) | `SftpPluginSettingsScreen` (sólo cuando `hasSettings=true`) |
| `share` | `SharePlugin` | `pref_plugin_sharereceiver` / `pref_plugin_sharereceiver_desc` | `APP_WIDE` | `true` | `SharePluginSettingsScreen` |
| `sms` | `SMSPlugin` | `pref_plugin_telepathy` / `pref_plugin_telepathy_desc` | `APP_WIDE` | `true` | `SmsPluginSettingsScreen` |
| `systemvolume` | `SystemVolumePlugin` | `pref_plugin_systemvolume` / `pref_plugin_systemvolume_desc` | `PER_PLUGIN` (defecto) | `false` | — (su pantalla `SystemVolumeScreen` se usa desde `MprisActivity`) |
| `telephony` | `TelephonyPlugin` | `pref_plugin_telephony` / `pref_plugin_telephony_desc` | `APP_WIDE` | `true` | `TelephonyPluginSettingsScreen` |

### 6.2 Permisos, tipos de paquete y UI propia

Los tipos de paquete son los declarados en `supportedPacketTypes` (entrantes) y `outgoingPacketTypes` (salientes). Todos usan el prefijo `kdeconnect.`.

| Plugin | Permisos requeridos / comprobación | Permisos opcionales / extras | `supportedPacketTypes` | `outgoingPacketTypes` | UI propia y notas |
|---|---|---|---|---|---|
| `BatteryPlugin` | — | — | `battery` | `battery` | Sin UI propia. Registra un `BroadcastReceiver` de batería en `onCreate` y lo desregistra en `onDestroy`; envía/recibe `kdeconnect.battery`; `remoteBatteryInfo` se muestra en el subtítulo de `DeviceRoute`. |
| `ClipboardPlugin` | — (en API ≥ 29 `canSyncAutomatically` comprueba manualmente `READ_LOGS`; sin `requiredPermissions`) | — | `clipboard`, `clipboard.connect` | `clipboard`, `clipboard.connect` | Botón `Send clipboard` si no hay sincronización automática, o entrada de menú si la hay. `ClipboardFloatingActivity` (transparente), `ClipboardTileService` (Quick Settings), `ClipboardListener`; ajuste `skip sensitive` (`clipboard_skip_sensitive_sync`). |
| `ConnectivityReportPlugin` | `READ_PHONE_STATE` | — | `connectivity_report` | `connectivity_report` | Sin UI propia; `ConnectivityListener` en `onCreate`/`onDestroy`; datos mostrados en subtítulo de `DeviceRoute`. |
| `ContactsPlugin` | `READ_CONTACTS` + `checkRequiredPermissions` exige `acceptedToTransferContacts=true` | — | `contacts.request_all_uids_timestamps`, `contacts.request_vcards_by_uid` | `contacts.response_uids_timestamps`, `contacts.response_vcards` | Sin actividad/ajustes; diálogo custom de consentimiento por dispositivo (`PER_DEVICE`). Procesa peticiones en hilo nuevo (`ThreadHelper`); divide respuestas vCard grandes en varios paquetes (límite aproximado 20 MiB de caracteres). |
| `DigitizerPlugin` | — | — | `[]` | `digitizer.session`, `digitizer` | `isEnabledByDefault = DeviceHelper.isTablet`; `keepAliveWhenUnreachable = true`. Botón abre `DigitizerActivity` (Compose + `DrawingPad`); ajustes `digitizer_hide_draw_button`, `digitizer_draw_button_side`. |
| `FindMyPhonePlugin` | `POST_NOTIFICATIONS` en API ≥ 33 (`emptyArray()` antes); `permissionExplanation = findmyphone_notifications_explanation` | `CAMERA` comprobado/usado desde ajustes y `startFlashing()` (`isPermissionGranted`) | `findmyphone.request` | `[]` | `FindMyPhoneActivity` (Compose, `setShowWhenLocked`/`FLAG_TURN_SCREEN_ON`), `FindMyPhoneReceiver`, notificación de alta prioridad/`fullScreenIntent`; `onPacketReceived` lanza activity si app en primer plano o API < Q; si no, reproduce sonido/linterna o publica notificación según estado de pantalla. Ajustes: tono (`findmyphone_ringtone`) y linterna (`findmyphone_flashlight`). |
| `FindRemoteDevicePlugin` | — | — | `[]` | `findmyphone.request` | Entrada de menú `ring` que envía `FindMyPhonePlugin.PACKET_TYPE_FINDMYPHONE_REQUEST`. Sin ajustes ni actividad. |
| `InputDevicesReceiverPlugin` | — (`minSdk = N`) | — | `mousepad.request`, `shareinputdevices.request` | `shareinputdevices` | Sin UI propia ni ajustes. Depende de `MouseReceiverPlugin`; comparte el objeto `Cursor` con `KdeConnectAccessibilityService`; `onPacketReceived` reenvía eventos al `MouseReceiverPlugin` si está disponible o libera el cursor si no. |
| `MousePadPlugin` | — | `RECORD_AUDIO` solicitado en `BigscreenActivity` (no declarado en `optionalPermissions`; `hasMicPermission()` usa `isPermissionGranted`) | `mousepad.keyboardstate` | `mousepad.request` | `keepAliveWhenUnreachable = true`. Botones: `MousePadActivity` y, en TV, `BigscreenActivity` (oculta botón según `bigscreen_hide_mouse_input`). Otras pantallas: `ComposeSendActivity`, `SendKeystrokesToHostActivity`; teclado `KeyCaptureField`; `MousePadActivity` usa `GestureDetector`/sensores y prefs. Ajustes: gran cantidad de claves de teclado/ratón/giroscopio/teclas de TV (ver 5.5). |
| `MouseReceiverPlugin` | `checkRequiredPermissions()` exige `KdeConnectAccessibilityService.instance != null`; diálogo abre ajustes de accesibilidad (`@RequiresApi(N)`, `minSdk = N`) | — | `mousepad.request` | `[]` | Sin UI propia ni ajustes. Convierte paquetes de ratón en gestos/teclas mediante `KdeConnectAccessibilityService` (clic, scroll, mover cursor, botones, etc.). |
| `MprisPlugin` | — | `POST_NOTIFICATIONS` en API ≥ 33; explicación `mpris_notifications_explanation` | `mpris` | `mpris.request` | `keepAliveWhenUnreachable = true`. Botón abre `MprisActivity` (Compose; `MprisNowPlayingScreen` + pestaña `SystemVolumeScreen`); usa `MprisMediaSession`, notificación de control multimedia, `MprisMediaNotificationReceiver`, `AlbumArtCache`, `SystemVolumeProvider`; ajustes `mpris_interval_time`, `mpris_notification_enabled`, `mpris_keepwatching_enabled`, `mpris_volume_control_enabled`. |
| `MprisReceiverPlugin` | `checkRequiredPermissions()` exige `NotificationReceiver.hasReadNotificationsPermission(context)`; diálogo abre acceso a notificaciones | — | `mpris.request` | `mpris` | Sin UI propia ni ajustes. `MediaSessionManager` registra listener usando `NotificationReceiver` como componente; publica lista de reproductores/metadatos/portada (`MprisReceiverPlayer`). |
| `NotificationsPlugin` | `checkRequiredPermissions()` exige `NotificationReceiver.hasReadNotificationsPermission(context)`; diálogo abre acceso a notificaciones | — | `notification.request`, `notification.reply`, `notification.action` | `notification` | `NotificationReceiver` (`NotificationListenerService`) en `onCreate`/`onDestroy`; `NotificationsPluginSettingsScreen` con filtro de apps (`AppDatabase`) y `pref_notification_screen_off`; procesa acciones/replies/notificaciones. Sin `settingsScope` override → `PER_PLUGIN`. |
| `PingPlugin` | — (en API ≥ 33 comprueba manualmente `POST_NOTIFICATIONS`; si no está concedido muestra `Toast` en lugar de notificación) | — | `ping` | `ping` | Entrada de menú `send ping`; `onPacketReceived` publica notificación (o toast). Sin ajustes ni actividad propia. |
| `PresenterPlugin` | — | — | `[]` | `mousepad.request`, `presenter` | `keepAliveWhenUnreachable = true`; `isCompatible` exige `device.deviceType != DeviceType.PHONE` además de `minSdk`. Botón abre `PresenterActivity` (Compose; sensores, MediaSession/VolumeProvider para teclas de volumen, orientación fullscreen). Ajustes: `pref_presenter_enable_volume_keys` (bool true), `pref_presenter_sensitivity` (int 50). |
| `ReceiveNotificationsPlugin` | `POST_NOTIFICATIONS` en API ≥ 33; `permissionExplanation = receive_notifications_permission_explanation` | — | `notification` | `notification.request` | `isEnabledByDefault = false`; `onCreate` solicita notificaciones existentes con `request=true`; `onPacketReceived` publica notificación local (`setLocalOnly(true)`, canal `receive`). Sin UI/ajustes. |
| `RemoteKeyboardPlugin` | `checkRequiredPermissions()` exige servicio de accesibilidad `KdeConnectAccessibilityService` habilitado; diálogo abre `ACTION_ACCESSIBILITY_SETTINGS`; `minSdk = O` (`@RequiresApi(O)`) | — | `mousepad.request` | `mousepad.echo`, `mousepad.keyboardstate` | Sin UI/ajustes propios. Recibe teclas por accesibilidad (`onPacketReceived` ignora si IME visible); usa `KdeConnectAccessibilityService`; `onCreate`/`onDestroy` notifican `keyboardstate` (con coordinación con `RemoteKeyboardIMEPlugin`). |
| `RemoteKeyboardIMEPlugin` | `checkRequiredPermissions()` exige que la app esté en `InputMethodManager.enabledInputMethodList`; diálogo abre `ACTION_INPUT_METHOD_SETTINGS` | — | `mousepad.request` | `mousepad.echo`, `mousepad.keyboardstate` | `RemoteKeyboardService` (`InputMethodService` con XML `remotekeyboardplugin_keyboard.xml` y metadato `remotekeyboardplugin_method.xml` en manifiesto) + `onCreate` registra `SharedPreferences` listener; `pref` `remotekeyboard_editing_only` (bool true); `APP_WIDE`; mantiene instancias estáticas para el icono de conexión del IME. |
| `RunCommandPlugin` | — | — | `runcommand`, `runcommand.output` | `runcommand.request` | `keepAliveWhenUnreachable = true`. Botón abre `RunCommandActivity` (`RunCommandScreen`); `RunCommandUrlActivity` (deep link `kdeconnect://runcommand/<deviceId>/<key>`); widget `RunCommandWidgetProvider`/`RunCommandWidgetConfigActivity`/`CommandsRemoteViewsService`; `RunCommandControlsProviderService` (Android 11+); ajustes `set_runcommand_name_as_title`; lista de comandos en `commands_preference_<deviceId>` (`DefaultPreferences`). |
| `SftpPlugin` | `checkRequiredPermissions()`: API ≥ 30 exige `Environment.isExternalStorageManager()`; API < 30 exige lista de almacenamiento no vacía; `loadPluginWhenRequiredPermissionsMissing = true` | — | `sftp.request` | `sftp` | `settingsScope = PER_DEVICE`; `hasSettings = !SUPPORTS_NATIVEFS` (sólo API < 30); `SftpPluginSettingsScreen` gestiona ubicaciones SAF (`key_sftp_storage_info_list`); en API ≥ 30 usa volúmenes nativos (`StorageManager`) y diálogo `ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`. `onPacketReceived` inicia/para `SimpleSftpServer`; `onSharedPreferenceChanged` reinicia si cambian ubicaciones. |
| `SharePlugin` | — | `POST_NOTIFICATIONS` en API ≥ 33; `WRITE_EXTERNAL_STORAGE` en API < 30; ninguno en API 30–32 (`optionalPermissionExplanation` según API) | `share.request`, `share.request.update` | `share.request` | Botón abre `SendFileActivity`; `ShareActivity` (Compose, `ACTION_SEND`/`ACTION_SEND_MULTIPLE`), `ShareChooserTargetService`, `ShareBroadcastReceiver` (cancelar transferencias), notificaciones de progreso (`ReceiveNotification`/`UploadNotification`), shortcuts dinámicos; `onDeviceUnpaired` limpia URLs pendientes; ajustes `share_destination_custom`, `share_destination_folder_uri`, `share_notification_preference`; `APP_WIDE`. |
| `SMSPlugin` | `SEND_SMS`, `READ_SMS`, `READ_PHONE_STATE`; `minSdk = O` (`@RequiresApi(O)`); `permissionExplanation = telepathy_permission_explanation` | — | `sms.request`, `sms.request_conversations`, `sms.request_conversation`, `sms.request_attachment` | `sms.messages`, `sms.attachment_file` | Sin UI propia; `ContentObserver` sobre conversaciones y receiver `Transaction.REFRESH` en `onCreate`/`onDestroy`; usa `SMSHelper`/`SmsMmsUtils` (MMS con Klinker); ajustes `set_group_message_as_mms`, `set_long_text_as_mms`, `convert_to_mms_after`; `APP_WIDE`. `MmsSentReceiver` en manifiesto. |
| `SystemVolumePlugin` | — | — | `systemvolume` | `systemvolume.request` | `keepAliveWhenUnreachable = true`; sin ajustes propios. `SystemVolumeScreen` se muestra en la pestaña “Dispositivos” de `MprisActivity`; `SystemVolumeProvider` conecta el volumen remoto con `MprisMediaSession` y teclas de volumen; `Sink`/`Sink.UpdateListener` notifican cambios. |
| `TelephonyPlugin` | `READ_PHONE_STATE`, `READ_CALL_LOG`; `permissionExplanation = telephony_permission_explanation` | `READ_CONTACTS`; `optionalPermissionExplanation = telephony_optional_permission_explanation` | `telephony.request_mute` | `telephony` | Sin actividad/ajustes propios; `BroadcastReceiver` de `ACTION_PHONE_STATE_CHANGED` con prioridad 500 en `onCreate`/`onDestroy`; envía eventos ringing/talking/missedCall; ajuste `telephony_blocked_numbers` (`EditTextPreferenceRow` multilínea) y `muteRinger`/`unmuteRinger`; `APP_WIDE`. |

### 6.3 Notas transversales del inventario

- **Plataformas/API**: `SMSPlugin` y `RemoteKeyboardPlugin` exigen API 26 (`minSdk = O`); `MouseReceiverPlugin` e `InputDevicesReceiverPlugin` exigen API 24 (`N`); `SftpPlugin` cambia de estrategia en API 30 (`SUPPORTS_NATIVEFS`). `ClipboardPlugin` sólo sincroniza automáticamente en API < 29 o con `READ_LOGS` concedido manualmente.
- **Plugins sin UI propia** (sin actividad propia ni pantalla registrada en `PluginSettingsRoute`): `BatteryPlugin`, `ConnectivityReportPlugin`, `ContactsPlugin`, `FindRemoteDevicePlugin`, `InputDevicesReceiverPlugin`, `MouseReceiverPlugin`, `PingPlugin`, `ReceiveNotificationsPlugin`, `RemoteKeyboardPlugin`, `SMSPlugin`, `TelephonyPlugin`, `MprisReceiverPlugin`; `SystemVolumePlugin` no tiene actividad propia y su `SystemVolumeScreen` se embebe en `MprisActivity`, no en `PluginSettingsRoute`.
- **Plugins con UI de actividad/pantalla**: `ClipboardPlugin` (flotante/tile), `DigitizerPlugin` (`DigitizerActivity`), `FindMyPhonePlugin` (`FindMyPhoneActivity`/receptor), `MousePadPlugin` (`MousePadActivity`, `BigscreenActivity`, `ComposeSendActivity`, `SendKeystrokesToHostActivity`), `MprisPlugin` (`MprisActivity` + notificación multimedia), `PresenterPlugin` (`PresenterActivity`), `RunCommandPlugin` (`RunCommandActivity`, widget, URLs, controles), `SftpPlugin` (sólo ajustes de almacenamiento SAF), `SharePlugin` (`ShareActivity`, `SendFileActivity`, chooser/notificaciones), `RemoteKeyboardIMEPlugin` (`RemoteKeyboardService` IME).
- **Ajustes dedicados**: 13 plugins tienen `hasSettings = true`: Clipboard, Digitizer, FindMyPhone, MousePad, Mpris, Notifications, Presenter, RemoteKeyboardIME, RunCommand, SFTP (sólo API < 30), Share, SMS y Telephony; todos tienen rama en `PluginSettingsContent`. `ContactsPlugin` usa `PER_DEVICE` para su consentimiento pero no tiene `hasSettings`.

---

## 7. Patrón de actividades/servicios de plugin y excepciones de plataforma

### 7.1 Actividades Compose y actividades independientes

- Las pantallas de plugin con UI completa extienden `org.kde.kdeconnect.base.ComposeActivity` (que aplica `enableEdgeToEdge()` y ofrece `setComposeContent { KdeTheme(this) { ... } }`): `DigitizerActivity`, `FindMyPhoneActivity`, `MousePadActivity`, `BigscreenActivity`, `ComposeSendActivity`, `SendKeystrokesToHostActivity`, `MprisActivity`, `PresenterActivity`, `RunCommandActivity`, `RunCommandUrlActivity`, `RunCommandWidgetConfigActivity`, `ShareActivity`. `PluginSettingsActivity` también es `ComposeActivity`. `PresenterActivity`/`RunCommandActivity` usan `setContent` directamente con `KdeTheme`/`ComposeActivity`, pero el patrón general es `ComposeActivity`.
- `SendFileActivity` extiende `ComponentActivity` porque únicamente lanza el selector de archivos (`ACTION_GET_CONTENT`) y entrega las URIs a `SharePlugin.sendFiles`; no necesita Compose. `ClipboardFloatingActivity` extiende `ComponentActivity` porque es una actividad transparente que sólo provoca `onWindowFocusChanged` para leer el portapapeles y termina.
- Las actividades obtienen el plugin con `KdeConnect.getInstance().getDevicePlugin<T>(deviceId)` o `device.getPlugin<T>()`; si el plugin no está cargado/el dispositivo no existe, terminan (`finish()`). Observan `device.nameFlow` y `device.isReachableFlow` (`StateFlow`) con `collectAsStateWithLifecycle()` y suelen superponer `DeviceDisconnectedOverlay` (Compose) cuando el dispositivo deja de ser alcanzable.
- Para abrir ajustes desde una actividad de plugin se usa `PluginSettingsActivity.createIntent(context, deviceId, pluginKey)`.
- Los plugins pueden exponer estado reactivo a Compose directamente (`RunCommandPlugin.output` como `SnapshotStateList`/`mutableStateOf`, callbacks `CommandsChangedCallback`; `MprisPlugin` handlers `playerStatusUpdated`/`playerListUpdated`; `SystemVolumePlugin` `SinkListener`), o usar listeners de `SharedPreferences` cuando la pantalla depende de preferencias.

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

- El servicio está en `src/main/java/org/kde/kdeconnect/KdeConnectAccessibilityService.kt` (no bajo `plugins/`), declarado en manifiesto con `BIND_ACCESSIBILITY_SERVICE` y metadato `res/xml/mouse_receiver_service.xml`; existe variante `res/xml-v34/mouse_receiver_service.xml` que añade `flagInputMethodEditor` (el comentario del XML advierte que en Android 13 el framework falla si se activa antes de API 34).
- Lo usan `MouseReceiverPlugin` (ratón), `RemoteKeyboardPlugin` (teclado) e indirectamente `InputDevicesReceiverPlugin` (cursor compartido). `MouseReceiverPlugin` sólo comprueba `KdeConnectAccessibilityService.instance != null`; `RemoteKeyboardPlugin` comprueba además `AccessibilityManager` que el servicio concreto esté habilitado. Ambos muestran `Settings.ACTION_ACCESSIBILITY_SETTINGS` con `reloadPluginsOnResult=true`.
- La UI de accesibilidad no es Compose: el servicio crea una vista `ImageView` superpuesta (`TYPE_ACCESSIBILITY_OVERLAY`) para el cursor y usa `AccessibilityNodeInfo`, `GestureDescription`/gestos y `InputConnection` para teclado.

#### Listener de notificaciones

- `NotificationReceiver` (`NotificationListenerService`, manifiesto con `BIND_NOTIFICATION_LISTENER_SERVICE`) es un servicio de plataforma que no tiene UI; mantiene listeners (`NotificationsPlugin` y `MprisMediaSession`) y ofrece `RunCommand`/`Start` con callbacks.
- La disponibilidad se comprueba leyendo `Settings.Secure` `"enabled_notification_listeners"` (`hasReadNotificationsPermission`), no con un permiso runtime. El diálogo abre `"android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"`.

#### Quick Settings y notificación de primer plano (`Clipboard`)

- `ClipboardTileService` es un `TileService` (`BIND_QUICK_SETTINGS_TILE`) que abre `ClipboardFloatingActivity` al pulsar; `ClipboardFloatingActivity` es una actividad transparente que lee el portapapeles en `onWindowFocusChanged` y termina.
- En Android 10+ la sincronización automática sólo está activa si el usuario concedió manualmente `READ_LOGS` (y opcionalmente `SYSTEM_ALERT_WINDOW`), documentado en el propio código; si no, `ClipboardPlugin` añade botón en la pantalla del dispositivo y entrada de menú, además de la acción en la notificación persistente de `BackgroundService`.

#### Almacenamiento y SAF (`Share`, `Sftp`)

- `ShareDestination` usa `DefaultPreferences` y permisos persistentes de URI (`takePersistableUriPermission`); `SharePluginSettingsScreen` y `PluginDialogHost` abren `ActivityResultContracts.OpenDocumentTree`.
- `SftpPlugin` usa `SafFileSystemFactory`/`SafFileSystem` con `DocumentFile`/`SafPath` en API < 30, y `NativeStorageFileSystemFactory` con `StorageManager`/`MANAGE_EXTERNAL_STORAGE` en API ≥ 30. `SftpStorageHelper` lee la lista serializada de `plugin.preferences` (`PER_DEVICE`).

#### Otros componentes de plataforma

- `MprisMediaSession` usa `MediaSessionCompat`, `NotificationCompat`, `NotificationReceiver`, `SystemVolumeProvider` y notificaciones multimedia; `MprisMediaNotificationReceiver` atiende `ACTION_MEDIA_BUTTON` y acciones de la notificación. En API ≥ 33 comprueba `POST_NOTIFICATIONS` antes de publicar (permiso opcional del plugin).
- `FindMyPhonePlugin` usa `NotificationManager`/`PendingIntent` con `setFullScreenIntent`, `MediaPlayer` en `STREAM_ALARM`, `PowerManager`, `FlashlightManager` y `FindMyPhoneActivity`/`FindMyPhoneReceiver` (manifest `USE_FULL_SCREEN_INTENT`, `FindMyPhoneReceiver` exportado). En Android 10+ con app en segundo plano y pantalla apagada muestra notificación de actividad de pantalla completa; si la pantalla está encendida, notificación con acción de broadcast.
- `SharePlugin` usa `FileProvider` (`res/xml/fileprovider_paths.xml`), `ShortcutManagerCompat`, `ShareChooserTargetService` (`BIND_CHOOSER_TARGET_SERVICE`), `ShareBroadcastReceiver` y notificaciones de progreso.
- `SMSPlugin` usa `MmsSentReceiver`, `SMSHelper` y contenido MMS/telefonía; `TelephonyPlugin` usa un `BroadcastReceiver` de telefonía con prioridad 500.
- Todos los permisos y componentes de plugins se declaran en `src/main/AndroidManifest.xml` (no hay manifiestos por plugin). Las actividades destinadas a lanzarse desde fuera (Share, SendFile, RunCommand URL, etc.) están exportadas explícitamente en el manifiesto.
