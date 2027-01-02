# Arquitectura Compose — Override Connect Android

Documento técnico de la arquitectura actual de la UI basada en **Jetpack Compose** de Override Connect Android. Todas las afirmaciones se basan en la inspección directa del código fuente del repositorio (la app en `src`, y los módulos `core`, `feature` y `plugins`). Las rutas de los enlaces son relativas a esta carpeta `docs/`.

> **Alcance**: pantallas Compose, navegación, estado, tema, actividades independientes, acceso a singletons/plugins y frontera de migración XML. No sustituye la documentación de plugins del proyecto; el inventario funcional de plugins se puede ampliar en `plugins/`.

---

## 1. Visión general

- La aplicación es un **módulo Gradle único** (`override-connect`) de tipo aplicación Android.
- La UI de pantallas está implementada con **Jetpack Compose + Material 3**. No quedan `Fragment`, `ViewBinding`, `AndroidView` ni layouts XML de pantallas.
- Los dispositivos viven en `DeviceRepository` (`core/device`), que Koin entrega a quien lo necesita. `KdeConnect : Application` solo inicializa. Queda un acceso global heredado: `DefaultPreferences.get(...)` (sección 8.1).
- `MainActivity` aloja la navegación con AndroidX Navigation 3 en dos niveles: la ventana y el shell principal de tres pestañas, con un solo `Scaffold`. Las herramientas de plugins, los destinos para compartir, los enlaces y los widgets son **actividades separadas**, también con Compose en su mayoría.
- La frontera XML se reduce a: `RemoteViews` del widget de comandos, XML de configuración de plataforma (`res/xml/*`), layouts/estilos mínimos de ventana y el XML del teclado del IME remoto.

```mermaid
flowchart TD
    App["KdeConnect : Application"] --> Main["MainActivity"]
    Main --> Base["ComposeActivity<br/>enableEdgeToEdge + KdeTheme"]
    Base --> AppUi["KdeConnectApp"]
    AppUi --> Root["RootNavigationWrapper<br/>RouteApp"]
    Root --> Shell["MainShell: un Scaffold<br/>RouteMain, una pila por pestaña"]
    Root --> Player["PlayerRoot"]
    Shell --> Overview["Devices<br/>DeviceListRoot"]
    Shell --> Device["Device(deviceId)<br/>DeviceRoot"]
    Shell --> Settings["Settings<br/>SettingsRoot"]
    Shell --> About["About<br/>AboutRoot"]

    Overview --> ListVM["DeviceListViewModel"]
    Device --> DeviceVM["DeviceViewModel"]
    Main --> MainVM["MainViewModel"]
    Settings --> SettingsVM["SettingsViewModel"]
    SettingsVM -- "casos de uso" --> Prefs["DefaultPreferences / SharedPreferences"]
    ListVM -- "casos de uso" --> KC["DeviceRepository"]
    DeviceVM -- "casos de uso" --> KC
    KC --> DeviceObj["Device"]
    DeviceObj --> Plugins["PluginFactory / Plugin"]
    BG["BackgroundService"] --> KC
```

### 1.1 Datos clave del proyecto

| Aspecto | Valor actual | Fuente |
|---|---|---|
| Módulo Gradle | Raíz `override-connect`, sin `include(...)` de submódulos | [settings.gradle.kts](../settings.gradle.kts) |
| Namespace / applicationId | `org.kde.kdeconnect_tp` | [build.gradle.kts](../build.gradle.kts) |
| SDK | `compileSdk` 37.1, `targetSdk = 37`, `minSdk = 24` | [build.gradle.kts](../build.gradle.kts) |
| Versión | `versionCode = 13708`, `versionName = "1.37.8"` | [build.gradle.kts](../build.gradle.kts) |
| Kotlin/JVM | JVM 11, Compose Compiler plugin, KSP, kotlinx.serialization | [build.gradle.kts](../build.gradle.kts) |
| Compose | Material 3 `1.5.0`, AndroidX Navigation 3 `1.2.2` (`navigation3-runtime`, `navigation3-ui`), Compose UI y Foundation `1.13.1`, Activity Compose `1.13.1`, Lifecycle `2.11.1` (`lifecycle-viewmodel-navigation3`) | [libs.versions.toml](../gradle/libs.versions.toml), [build.gradle.kts](../build.gradle.kts) |
| Application class | `org.kde.kdeconnect.KdeConnect` | [AndroidManifest.xml](../src/main/AndroidManifest.xml) |
| Tema de aplicación | `@style/KdeConnectTheme.NoActionBar` | [AndroidManifest.xml](../src/main/AndroidManifest.xml), [styles.xml](../src/main/res/values/styles.xml) |

---

## 2. Estructura general del proyecto

### 2.1 Módulos y capas

La app es el módulo raíz. `plugins` y cada carpeta de `core` y `feature` son módulos de Gradle ([decisión 0002](decisions/0002-modulos-de-gradle.md)). Su contenido completo está en [development.md](development.md), sección 3.1. Los principales:

| Paquete | Responsabilidad | Ejemplos |
|---|---|---|
| `org.kde.kdeconnect.core.device` | Dispositivo, emparejamiento y contrato de plugin (`plugin`) | [Device.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/Device.kt), [PairingHandler.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/PairingHandler.kt), [Plugin.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/plugin/Plugin.kt) |
| `org.kde.kdeconnect.app` | Composición: aplicación, actividad principal, servicio en segundo plano, toda la inyección de dependencias y registro de rutas | [KdeConnect.kt](../src/main/java/org/kde/kdeconnect/app/KdeConnect.kt), [MainActivity.kt](../src/main/java/org/kde/kdeconnect/app/MainActivity.kt), [BackgroundService.kt](../src/main/java/org/kde/kdeconnect/app/connection/BackgroundService.kt), [AppModules.kt](../src/main/java/org/kde/kdeconnect/app/di/AppModules.kt) |
| `org.kde.kdeconnect.feature.*` | Features por capas. Ver la [decisión 0001](decisions/0001-arquitectura-por-paquetes-y-koin.md) | [feature/runcommand](../feature/runcommand) |
| `org.kde.kdeconnect.core.connection` | Contratos de conexión y enlaces LAN y Bluetooth | [DeviceLinks.kt](../core/connection/src/main/java/org/kde/kdeconnect/core/connection/DeviceLinks.kt), [LanLinkProvider.kt](../core/connection/src/main/java/org/kde/kdeconnect/core/connection/lan/LanLinkProvider.kt), [BluetoothLinkProvider.kt](../core/connection/src/main/java/org/kde/kdeconnect/core/connection/bluetooth/BluetoothLinkProvider.kt) |
| `org.kde.kdeconnect.core.common` | Dispatchers, preferencias, avisos, archivos, apps instaladas y extensiones de Android | [DefaultPreferences.kt](../core/common/src/main/java/org/kde/kdeconnect/core/common/preferences/DefaultPreferences.kt), [NotificationChannels.kt](../core/common/src/main/java/org/kde/kdeconnect/core/common/notifications/NotificationChannels.kt) |
| `org.kde.kdeconnect.core.security` | Clave y certificado de este equipo, y sockets cifrados | [DeviceKeys.kt](../core/security/src/main/java/org/kde/kdeconnect/core/security/DeviceKeys.kt), [DeviceCertificate.kt](../core/security/src/main/java/org/kde/kdeconnect/core/security/DeviceCertificate.kt), [TlsSockets.kt](../core/security/src/main/java/org/kde/kdeconnect/core/security/TlsSockets.kt) |
| `org.kde.kdeconnect.core.protocol` | Paquetes, datos de un dispositivo y claves de los plugins | [NetworkPacket.kt](../core/protocol/src/main/java/org/kde/kdeconnect/core/protocol/NetworkPacket.kt) |
| `org.kde.kdeconnect.core.ui` | Piezas de interfaz que conocen la app, como la base de las actividades Compose | [ComposeActivity.kt](../core/ui/src/main/java/org/kde/kdeconnect/core/ui/ComposeActivity.kt) |
| `org.kde.kdeconnect.plugins.*` | Protocolo de cada plugin. No tiene pantallas. `AppScreens` es el contrato con el que abre las de la app | [SMSPlugin.kt](../plugins/src/main/java/org/kde/kdeconnect/plugins/sms/SMSPlugin.kt), [SftpPlugin.kt](../plugins/src/main/java/org/kde/kdeconnect/plugins/sftp/SftpPlugin.kt) |

### 2.2 Dónde vive cada pantalla

```text
app/
├── entry/             # Actividades que se abren desde fuera de la app
├── navigation/        # Registro de rutas y traducción de ToolScreen a ruta
└── plugins/           # Acciones sin pantalla y permisos de los plugins
core/
├── designsystem/      # Tema, tokens, iconos y componentes
└── ui/                # Shell, efectos de ventana y de entrada
feature/
├── devicelist  device  pluginlist  pluginsettings
├── runcommand  presenter  share  remoteinput  media
├── settings  trustednetworks  customdevices  about
└── navigation         # Rutas y navegadores
```

Cada feature tiene `data`, `domain` y `presentation`. Sus clases se registran en `app/di`. Los componentes compartidos están en [compose-components.md](compose-components.md).

### 2.3 Recursos y manifest

- El manifest declara `android:name="org.kde.kdeconnect.app.KdeConnect"`, tema `KdeConnectTheme.NoActionBar`, `enableOnBackInvokedCallback="true"` y las actividades/servicios/receptores que se describen en la sección 7.
- Los layouts XML existentes, en `plugins/src/main/res/layout/`, son únicamente `widget_remotecommandplugin.xml` y `list_item_entry.xml`, usados por `RemoteViews` (sección 9).
- No existen menús XML, preferencias XML, animaciones XML ni layouts de pantallas tras la migración.

---

## 3. Punto de entrada: `MainActivity` → `ComposeActivity` → `KdeConnectApp`

### 3.1 `ComposeActivity`

[ComposeActivity.kt](../core/ui/src/main/java/org/kde/kdeconnect/core/ui/ComposeActivity.kt) es la base para las pantallas Compose:

```kotlin
abstract class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
    }

    protected fun setComposeContent(content: @Composable () -> Unit) {
        setContent {
            KdeTheme(this) {
                content()
            }
        }
    }
}
```

Consecuencias:
- Activa **edge-to-edge** antes de `super.onCreate`.
- `setComposeContent` envuelve automáticamente el contenido en `KdeTheme(this)`.
- La usan `MainActivity`, `ShareActivity`, `SendKeystrokesActivity`, `RunCommandUrlActivity`, `RunCommandWidgetConfigActivity` y `FindMyPhoneActivity`.
- `SendFilesActivity` y `ClipboardFloatingActivity` extienden `ComponentActivity` y no son pantallas Compose.

### 3.2 `MainActivity`

[MainActivity.kt](../src/main/java/org/kde/kdeconnect/app/MainActivity.kt):

1. Obtiene [MainViewModel](../src/main/java/org/kde/kdeconnect/app/presentation/MainViewModel.kt) con `by viewModel()` de Koin.
2. Pide los permisos iniciales y pasa los concedidos a `MainViewModel.onPermissionsGranted`.
3. En `onCreate` restaura la navegación guardada o decide la primera pantalla, monta `KdeConnectApp` y pide los permisos que falten.
4. Guarda la navegación en `onSaveInstanceState` y atiende los intents nuevos en `onNewIntent`.

El orden exacto y los extras están en [screens-and-navigation.md](screens-and-navigation.md), sección 2.7.

### 3.3 `KdeConnectApp`

[KdeConnectApp.kt](../src/main/java/org/kde/kdeconnect/app/navigation/KdeConnectApp.kt) une los navegadores con las pantallas. Recibe los navegadores y el `NavigationController` de `MainActivity` y se los pasa a `RootNavigationWrapper` junto con las entradas de `RootEntries.kt` y `MainEntries.kt`. También llena lo que las features dejan a la app: ejecutar una herramienta de plugin (`PluginToolRunner`) y mostrar su diálogo de permisos (`PluginPermissionDialog`).

---

## 4. Navegación

Rutas, pilas, Atrás, modo ancho, transiciones e intents están descritos en [screens-and-navigation.md](screens-and-navigation.md), sección 2. Aquí, solo las decisiones:

- **Dos niveles de rutas.** `RouteApp` llena la ventana y `RouteMain` vive dentro del shell. Así el reproductor cubre las pestañas sin que el shell tenga que esconderlas.
- **Una pila por pestaña.** Cada pestaña conserva su pantalla al cambiar a otra.
- **Navegadores sin Compose.** El estado es un `StateFlow` inmutable, por lo que se prueba sin interfaz.
- **Un solo `Scaffold`.** Cada pantalla declara su barra con `ScreenChromeEffect`; no la dibuja.

### 4.1 Cómo añadir una pantalla

1. Añade la ruta a `RouteMain` o a `RouteApp`, solo con identificadores, y su título en `RouteTitles.kt`.
2. Añade un método a `NavigationController`.
3. Registra la pantalla en `src/main/java/org/kde/kdeconnect/app/navigation/MainEntries.kt` o `RootEntries.kt` y pásale callbacks, nunca el controlador.
4. Aplica `paddingValues` a la pantalla.

### 4.2 Intents y enlaces

#### Productores de intents hacia `MainActivity`

| Origen | Acción / extras | Resultado |
|---|---|---|
| [ServiceNotificationFactory.kt](../src/main/java/org/kde/kdeconnect/app/connection/ServiceNotificationFactory.kt) | Notificación persistente: abre `MainActivity`; si hay exactamente un dispositivo conectado añade `EXTRA_DEVICE_ID`. Usa `FLAG_ACTIVITY_CLEAR_TOP` y una acción única para evitar colisiones de `PendingIntent`. | Lista o dispositivo único conectado. |
| [Device.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/Device.kt) | Notificación de emparejamiento: `PAIRING_PENDING`, acciones `PAIRING_ACCEPTED` / `PAIRING_REJECTED` con distintas acciones por dispositivo. | Abre el dispositivo o aplica aceptar/rechazar. |
| [RemoteKeyboardService.kt](../plugins/src/main/java/org/kde/kdeconnect/plugins/remotekeyboardime/RemoteKeyboardService.kt) | `FLAG_FORCE_OVERVIEW` con `NEW_TASK | CLEAR_TOP` cuando no hay exactamente una instancia de plugin. | Muestra la lista de dispositivos. |
| [PingPlugin.kt](../plugins/src/main/java/org/kde/kdeconnect/plugins/ping/PingPlugin.kt), [ReceiveNotificationsPlugin.kt](../plugins/src/main/java/org/kde/kdeconnect/plugins/receivenotifications/ReceiveNotificationsPlugin.kt) | Intent que entrega `AppScreens`, con `CLEAR_TOP`. | Abre la actividad principal. |
| [SharePlugin.kt](../plugins/src/main/java/org/kde/kdeconnect/plugins/share/SharePlugin.kt) | `EXTRA_DEVICE_ID` para abrir el dispositivo al recibir un fichero, si el plugin decide abrir UI. | Pantalla del dispositivo. |
| [RunCommandControlsProviderService.kt](../plugins/src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandControlsProviderService.kt) | Si el dispositivo está alcanzable, `createToolIntent` con `ToolScreen.RunCommand`; si no, `EXTRA_DEVICE_ID`. | Comandos o dispositivo. |

#### Deep links y otros filtros de intent

- **`MainActivity` no tiene intent-filter de deep link**; su navegación desde fuera se basa en extras y en `singleTop` + `onNewIntent`.
- **Enlaces de comandos**: [RunCommandUrlActivity.kt](../src/main/java/org/kde/kdeconnect/app/entry/RunCommandUrlActivity.kt) acepta `ACTION_VIEW` y `NDEF_DISCOVERED`:
  ```text
  kdeconnect://runcommand/{deviceId}/{commandKey}
  ```
  Ejecuta el comando, vibra y se cierra. Si no puede, explica por qué.
- **Compartir**: [ShareActivity.kt](../src/main/java/org/kde/kdeconnect/app/entry/ShareActivity.kt) atiende `ACTION_SEND`, `ACTION_SEND_MULTIPLE` y el `share-target` de [shortcuts.xml](../src/main/res/xml/shortcuts.xml). Con `EXTRA_DEVICE_ID` o `Intent.EXTRA_SHORTCUT_ID` envía sin preguntar.
- **Texto para teclear**: [SendKeystrokesActivity.kt](../src/main/java/org/kde/kdeconnect/app/entry/SendKeystrokesActivity.kt) atiende `ACTION_SEND` con `text/x-keystrokes`.
- **Widget**: [RunCommandWidgetConfigActivity.kt](../src/main/java/org/kde/kdeconnect/app/entry/RunCommandWidgetConfigActivity.kt) configura el `AppWidget`.
- No se usa el deep linking de Navigation 3 en el proyecto; la navegación externa se resuelve manualmente con extras en `MainActivity`.

### 4.3 Dispositivo recordado

`MainActivity` guarda en `MainViewModel` el dispositivo de la pila de Dispositivos cada vez que cambia. El siguiente arranque limpio lo abre si todavía existe. Volver a la lista lo borra, también con el botón Atrás.

---

## 5. Arquitectura de estado

### 5.1 Flujo general

```mermaid
flowchart LR
    Device["Device<br/>nameFlow / isReachableFlow / pairStatusFlow"] --> Repo["Repositorios de data"]
    Plugins["Plugins<br/>listeners como Flow"] --> Repo
    Prefs["SharedPreferences<br/>observeKeys"] --> Repo
    Repo -- "modelos inmutables" --> UC["Casos de uso<br/>AppDispatchers.io"]
    UC --> VM["ViewModel"]
    VM -- "State / Event" --> Root["XRoot"]
    Root -- "Action" --> VM
    Root --> Screen["XScreen"]
```

- Las features siguen ese flujo. Las pantallas no conocen `Device`, `Plugin` ni las preferencias.
- Las pantallas de plugins y sus ajustes aún leen el plugin directamente, con contadores `refreshState` y listeners. Cambian en la etapa 7.

### 5.2 ViewModels existentes

Los crea Koin en la app, que se los pasa a cada `XRoot`, y reciben solo casos de uso.

| ViewModel | Responsabilidad |
|---|---|
| [MainViewModel](../src/main/java/org/kde/kdeconnect/app/presentation/MainViewModel.kt) | De la actividad: buscar dispositivos al empezar y al cambiar el nombre, responder al emparejamiento, permisos iniciales y último dispositivo |
| [DeviceListViewModel](../feature/devicelist/src/main/java/org/kde/kdeconnect/feature/devicelist/presentation/DeviceListViewModel.kt) | Dispositivos, avisos, permisos y actualización |
| [DeviceViewModel](../feature/device/src/main/java/org/kde/kdeconnect/feature/device/presentation/DeviceViewModel.kt) | Un dispositivo y su emparejamiento. Recibe `deviceId` |
| [PluginListViewModel](../feature/pluginlist/src/main/java/org/kde/kdeconnect/feature/pluginlist/presentation/PluginListViewModel.kt) | Plugins de un dispositivo y estadísticas. Recibe `deviceId` |
| [SettingsViewModel](../feature/settings/src/main/java/org/kde/kdeconnect/feature/settings/presentation/SettingsViewModel.kt) | Ajustes generales y cambio de nombre |
| [AboutViewModel](../feature/about/src/main/java/org/kde/kdeconnect/feature/about/presentation/about/AboutViewModel.kt), [LicensesViewModel](../feature/about/src/main/java/org/kde/kdeconnect/feature/about/presentation/licenses/LicensesViewModel.kt) | Datos de la app y licencias |
| [TrustedNetworksViewModel](../feature/trustednetworks/src/main/java/org/kde/kdeconnect/feature/trustednetworks/presentation/TrustedNetworksViewModel.kt) | Redes de confianza |
| [CustomDevicesViewModel](../feature/customdevices/src/main/java/org/kde/kdeconnect/feature/customdevices/presentation/CustomDevicesViewModel.kt) | Dispositivos por IP |
| [RunCommandViewModel](../feature/runcommand/src/main/java/org/kde/kdeconnect/feature/runcommand/presentation/commands/RunCommandViewModel.kt) | Comandos y su salida. `CommandLinkViewModel` ejecuta un enlace y `WidgetDeviceViewModel` configura un widget |
| [PresenterViewModel](../feature/presenter/src/main/java/org/kde/kdeconnect/feature/presenter/presentation/PresenterViewModel.kt) | Diapositivas, puntero, zoom y temporizador |
| [TouchpadViewModel](../feature/remoteinput/src/main/java/org/kde/kdeconnect/feature/remoteinput/presentation/touchpad/TouchpadViewModel.kt) | Ratón y teclado. Junto a él, `ComposeTextViewModel`, `BigscreenViewModel`, `DigitizerViewModel` y `SendKeystrokesViewModel` |
| [ShareViewModel](../feature/share/src/main/java/org/kde/kdeconnect/feature/share/presentation/ShareViewModel.kt) | Dispositivos posibles y envío. `SendFilesViewModel` envía los archivos elegidos |
| [PlayerViewModel](../feature/media/src/main/java/org/kde/kdeconnect/feature/media/presentation/player/PlayerViewModel.kt) | Reproducción, modo y ajustes. Los paneles tienen los suyos: `LyricsViewModel`, `CatalogViewModel`, `IdentifyViewModel` y `AudioOutputsViewModel` |
| [PluginSettingsViewModel](../feature/pluginsettings/src/main/java/org/kde/kdeconnect/feature/pluginsettings/presentation/settings/PluginSettingsViewModel.kt) | Ajustes de cualquier plugin. Junto a él, `NotificationAppsViewModel` y `StorageLocationsViewModel` |

El comportamiento de cada pantalla está en [screens-and-navigation.md](screens-and-navigation.md), secciones 3 y 4.

#### `CustomDevicesViewModel`

- Lo crea Koin, y `CustomDevicesRoot` lo recibe, con `SavedStateHandle` y cuatro casos de uso.
- Publica `CustomDevicesState`, recibe `CustomDevicesAction` y emite `CustomDevicesEvent.DeviceDeleted` para ofrecer «Deshacer».
- Aplica los cambios de uno en uno y vuelve a leer la lista guardada después de cada uno. El detalle está en la sección 3.6 de [screens-and-navigation.md](screens-and-navigation.md).

### 5.3 Estado

- Cada `XRoot` recoge `viewModel.state` con `collectAsStateWithLifecycle()` y pasa el estado y `onAction` a su `XScreen`.
- `remember` y `rememberSaveable` guardan solo estado de la interfaz: menús, paneles, foco, texto que se está escribiendo o gestos en curso.
- Los repositorios convierten en `Flow` los avisos de los plugins. Ninguna pantalla lee `SharedPreferences` ni registra avisos de un plugin.

### 5.4 Cambios de dispositivos y callbacks de `Device` y plugins

#### `DeviceRepository.observeDevices()`

[DeviceRepository.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/DeviceRepository.kt) emite la lista actual y la vuelve a emitir cuando un dispositivo aparece, desaparece, cambia de nombre, se empareja, se desempareja, se conecta o se desconecta. `Device` es mutable: la lista puede traer las mismas instancias, así que no se debe filtrar con `distinctUntilChanged()`. Los cambios muy seguidos se juntan en uno.

Lo observan `BackgroundService`, los repositorios de las features y `RunCommandWidgetUpdater`. Quien solo quiere los cambios y no la lista inicial usa `drop(1)`.

#### `Device.PairingCallback` y `Device.PluginsChangedListener`

- `Device.addPairingCallback(...)` / `removePairingCallback(...)`: métodos `incomingPairRequest()`, `pairingSuccessful()`, `pairingFailed(error)`, `unpaired(device)`.
- `Device.addPluginsChangedListener(...)` / `removePluginsChangedListener(...)`: `PluginsChangedListener.onPluginsChanged(device)`. Se invoca al final de `reloadPluginsFromSettings()`.
- Las features no los registran: usan `Device.observePluginChanges()` y `Device.observePairingEvents()` ([DeviceObservers.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/DeviceObservers.kt)), que los convierten en `Flow` y los quitan al dejar de recogerlos.
- `Device.pairStatusFlow` publica el estado del emparejamiento. Cambia antes de que se muestre la notificación de una solicitud; por eso la pantalla la oculta con `PairingEvent.RequestedByPeer` y no con el estado.
- `loadedPlugins`, `pluginsWithoutPermissions` y `pluginsWithoutOptionalPermissions` no son flujos: se releen con cada aviso de `observePluginChanges()`.
- `MprisPlugin`, `SystemVolumePlugin` y `RunCommandPlugin` avisan con callbacks. Solo los registran los repositorios de `feature/media` y `feature/runcommand`, que los quitan al dejar de recoger el flujo.

#### `Plugin` y UI

[Plugin.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/plugin/Plugin.kt) define:
```kotlin
data class PluginUiButton(val name: String, val onClick: (parentActivity: Activity) -> Unit)
data class PluginUiMenuEntry(val name: String, val onClick: (parentActivity: Activity) -> Unit)
```
El repositorio de `feature/device` los convierte en `PluginTool`, que solo tiene un `id`, la clave del plugin y el nombre. `PluginToolRunner` (`core/device`) ejecuta la acción o devuelve el `ToolScreen` que hay que abrir. El icono lo elige la interfaz según la clave del plugin. Para permisos, `Plugin` devuelve `PluginDialogSpec` y `PluginDialogHost` (Compose) lo muestra.

### 5.5 Ciclo de vida, efectos y limpieza

#### `DisposableEffect`

Se usa para registrar recursos que deben liberarse al salir de la composición o cambiar de clave:

| Archivo | Recurso registrado | Limpieza en `onDispose` |
|---|---|---|
| [KdeTheme.kt](../core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/theme/KdeTheme.kt) | Listener de `DefaultPreferences` para `KEY_APP_THEME` | `unregisterOnSharedPreferenceChangeListener` |
| [VolumeKeyEffect.kt](../core/ui/src/main/java/org/kde/kdeconnect/core/ui/input/VolumeKeyEffect.kt) | Teclas de volumen del reproductor | Deja de recibirlas |
| [SlideVolumeKeysEffect.kt](../feature/presenter/src/main/java/org/kde/kdeconnect/feature/presenter/presentation/SlideVolumeKeysEffect.kt) | Teclas de volumen del presentador | Libera la sesión |
| [HideSystemBarsEffect.kt](../core/ui/src/main/java/org/kde/kdeconnect/core/ui/window/HideSystemBarsEffect.kt), [KeepScreenOnEffect.kt](../core/ui/src/main/java/org/kde/kdeconnect/core/ui/window/KeepScreenOnEffect.kt) | Barras del sistema y pantalla encendida | Las dejan como estaban |
| [ScreenChromeEffect.kt](../core/ui/src/main/java/org/kde/kdeconnect/core/ui/shell/ScreenChromeEffect.kt) | Acciones y título que una pantalla pone en la barra del shell | Los quita |
| [EasterEggWindow.kt](../feature/about/src/main/java/org/kde/kdeconnect/feature/about/presentation/easteregg/EasterEggWindow.kt) | Orientación de la pantalla y color de las barras | Los deja como estaban |

Patrón recomendado en el proyecto:

```kotlin
LaunchedEffect(deviceRepository, viewModel) {
    deviceRepository.observeDevices().collect { devices -> /* ... */ }
}
```

#### `LaunchedEffect`

Usos representativos:
- Los `XRoot` de las features: `LaunchedEffect(viewModel, ...) { viewModel.events.collect { ... } }` para los efectos de un solo uso.
- Enfocar un campo al abrir la pantalla y desplazar la salida de los comandos hasta la última línea.

#### Efectos de ciclo de vida

`LifecycleStartEffect`, `LifecycleResumeEffect` y `LifecycleEventEffect` se usan en los `XRoot` para lo que empieza y termina con la pantalla: la sesión de dibujo, el giroscopio, el aviso de que el reproductor está a la vista o releer un permiso al volver.

#### Limpieza fuera de Compose

- `FindMyPhoneRoot` inicia el sonido y la linterna cuando la actividad está a la vista, y los detiene cuando deja de estarlo.
- `MainActivity` lanza `requestUpfrontPermissionsIfNeeded` solo si `savedInstanceState == null`, evitando relanzar el diálogo de permisos en cada recreación.

---

## 6. Tema

### 6.1 `KdeTheme`

[KdeTheme.kt](../core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/theme/KdeTheme.kt):

```kotlin
@Composable
fun KdeTheme(context: Context = LocalContext.current, content: @Composable () -> Unit) {
    val preferences = remember(context) { DefaultPreferences.get(context) }
    var themePreference by remember(preferences) {
        mutableStateOf(
            preferences.getString(ThemePreferences.KEY_APP_THEME, ThemePreferences.DEFAULT_MODE)
                ?: ThemePreferences.DEFAULT_MODE
        )
    }
    // Listener en DisposableEffect -> actualiza themePreference en vivo
    // ...
    val darkTheme = when (themePreference) {
        ThemePreferences.LIGHT_MODE -> false
        ThemePreferences.DARK_MODE, ThemePreferences.BLACK_MODE -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) darkColorScheme() else lightColorScheme()
    }.let { scheme ->
        if (themePreference == ThemePreferences.BLACK_MODE) {
            scheme.copy(background = Color.Black, surface = Color.Black)
        } else {
            scheme
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}
```

Características:
- **Modos** definidos en [ThemePreferences.kt](../core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/theme/ThemePreferences.kt):
  | Constante | Valor | Comportamiento |
  |---|---|---|
  | `KEY_APP_THEME` | `"theme_pref"` | Clave en `DefaultPreferences` |
  | `LIGHT_MODE` | `"light"` | Fuerza tema claro |
  | `DARK_MODE` | `"dark"` | Fuerza tema oscuro |
  | `DEFAULT_MODE` | `"default"` | Sigue el sistema (`isSystemInDarkTheme()`); en API < 28 la etiqueta de UI es "Set by Battery Saver", en API >= 28 "System Default" |
  | `BLACK_MODE` | `"black"` | Tema oscuro + `background` y `surface` en `Color.Black` |
- **Colores dinámicos**: en Android 12+ (`Build.VERSION_CODES.S`) usa `dynamicDarkColorScheme(context)` / `dynamicLightColorScheme(context)`; en versiones anteriores usa los esquemas Material 3 por defecto (`darkColorScheme()` / `lightColorScheme()`).
- No define tipografía ni `Shapes` personalizados: usa los valores por defecto de `MaterialTheme` de Material 3.
- **Actualización en vivo**: el listener de `DefaultPreferences` escucha `KEY_APP_THEME` (o `key == null`) y actualiza el estado; al cambiar el tema en los ajustes se recompone toda la jerarquía envuelta por `KdeTheme`.
- **Barras del sistema**: no pinta colores de barra en `KdeTheme`; solo ajusta la apariencia de los iconos (`isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars` como `!darkTheme`). Las barras transparentes vienen de `enableEdgeToEdge()` y de `styles.xml`.
- El tema se cambia en los ajustes, con `SetAppearanceUseCase` (`feature/settings`).

### 6.2 Edge-to-edge e insets

- `ComposeActivity.onCreate` llama a `enableEdgeToEdge()` antes de `super.onCreate`.
- Los composables usan `Scaffold` (que aporta padding de insets) y utilidades propias:
  - `safeDrawingBottomPadding()` en [SafeDrawingBottomPadding.kt](../core/ui/src/main/java/org/kde/kdeconnect/core/ui/window/SafeDrawingBottomPadding.kt), usada en `ConnectedDeviceContent` y `DeviceListRoot`.
  - Las pantallas reciben los márgenes del `Scaffold` del shell como `PaddingValues`.
- `EasterEggScreen` configura `ComponentActivity.enableEdgeToEdge(statusBarStyle = ..., navigationBarStyle = ...)` con `SystemBarStyle.dark` para su fondo oscuro.
- `HideSystemBarsEffect` (`core/ui/window`) oculta las barras en la tableta a pantalla completa y en el modo cine.
- `FindMyPhoneActivity` usa flags de ventana (`setShowWhenLocked`, `setTurnScreenOn`, `FLAG_KEEP_SCREEN_ON`) para mostrarse sobre bloqueo.

### 6.3 Estilos XML mínimos y colores

[styles.xml](../src/main/res/values/styles.xml) contiene únicamente temas de ventana mínimos:

```xml
<style name="KdeConnectThemeBase" parent="@android:style/Theme.Material.Light.NoActionBar">
    <item name="android:windowActionBar">false</item>
    <item name="android:windowNoTitle">true</item>
    <item name="android:statusBarColor">@android:color/transparent</item>
    <item name="android:navigationBarColor">@android:color/transparent</item>
    <item name="android:windowDrawsSystemBarBackgrounds">true</item>
</style>

<style name="KdeConnectTheme" parent="KdeConnectThemeBase" />
<style name="KdeConnectTheme.NoActionBar" parent="KdeConnectThemeBase" />

<style name="Theme.Transparent" parent="@android:style/Theme.Material.NoActionBar">
    <!-- ventana translúcida/flotante sin dim -->
</style>
```

- `Theme.Transparent` se usa solo para `ClipboardFloatingActivity` en el manifest.
- [colors.xml](../src/main/res/values/colors.xml) solo contiene `launcher_background` (`#3daee9`); el resto de colores provienen de `MaterialTheme.colorScheme`.
- [consts.xml](../feature/device/src/main/res/values/consts.xml) define `plugins_columns = 2` (3 en `values-land` y `values-w820dp`), consumido por `ToolGrid` vía `LocalResources.current.getInteger(R.integer.plugins_columns)`.
- [dimens.xml](../plugins/src/main/res/values/dimens.xml) define `key_height = 48dip` para el XML del teclado IME.

### 6.4 Componentes reutilizables y previews

- `KdeTopAppBar` ([KdeTopAppBar.kt](../core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTopAppBar.kt)): `TopAppBar` con título/subtítulo, icono de navegación y `actions`.
- `KdeOverflowMenu` y `KdeDropdownMenu` ([KdeOverflowMenu.kt](../core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeOverflowMenu.kt)): menú de tres puntos a partir de una lista de `KdeMenuItem`.
- `KdeCard`, `KdeTextField`, `KdeBodyMediumText`/`KdeTitleMediumText`, `SectionHeader`, `DeviceDisconnectedOverlay`, `PluginDialogHost`.
- Preferencias Compose en [components/preferences](../core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/): `PreferenceCategory`, `LongSummaryPreferenceCategory`, `PreferenceRow`, `SwitchPreferenceRow`, `ListPreferenceRow`, `SliderPreferenceRow`, `EditTextPreferenceRow`.
- Anotaciones de preview: `KdeThemePreviews` (4 modos: portrait/landscape x light/dark) y `KdePortraitThemePreviews` en [previews](../core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/previews/). Las previews suelen envolver el contenido en `KdeTheme(context = LocalContext.current)`.

---

## 7. Flujo de actividades y pantallas Compose independientes

### 7.1 Por qué hay actividades separadas

Solo son actividades aparte las que abre otra app o el sistema, o las que necesitan una ventana especial:

| Actividad | Motivo |
|---|---|
| `MainActivity` | Contiene toda la app |
| `ShareActivity`, `SendKeystrokesActivity`, `RunCommandUrlActivity` | Las abren otras apps |
| `SendFilesActivity` | La abren la notificación persistente y la pantalla del dispositivo. No tiene interfaz |
| `RunCommandWidgetConfigActivity` | La exige Android para configurar un `AppWidget` |
| `FindMyPhoneActivity` | Se muestra sobre el bloqueo |
| `ClipboardFloatingActivity` | Necesita el foco para leer el portapapeles. Es invisible |

Las herramientas y los ajustes de los plugins son rutas. Desde fuera se abren con `MainActivity.createToolIntent` y `MainActivity.createPluginSettingsIntent`.

### 7.2 Reglas

- La actividad lee el intent, monta `setComposeContent` y cierra. El estado vive en el `ViewModel` de su `XRoot`.
- Las que tienen pantalla usan `StandaloneShell`.
- Si cambia el nombre de una actividad que se puede llamar desde fuera, el anterior se conserva con un `activity-alias`.

El detalle de cada una está en la sección 5 de [screens-and-navigation.md](screens-and-navigation.md).

---

## 8. Inyección de dependencias y acceso a singletons

### 8.1 Koin y accesos heredados

Koin se inicia en `KdeConnect.onCreate()` con los módulos de [AppModules.kt](../src/main/java/org/kde/kdeconnect/app/di/AppModules.kt). Entrega `DeviceRepository` y las dependencias de las features ([decisión 0002](decisions/0002-modulos-de-gradle.md)):
- Koin solo está en la app, con sus módulos en `app/di`. Lo comprueban los tests de `architecture`.
- Actividades y servicios de la app: `private val deviceRepository: DeviceRepository by inject()`.
- Plugins: por su constructor, definido en [PluginsModule.kt](../src/main/java/org/kde/kdeconnect/app/di/plugins/PluginsModule.kt).
- Servicios, receptores y actividades del módulo `plugins`, que crea Android: [PluginDependencies](../plugins/src/main/java/org/kde/kdeconnect/plugins/PluginDependencies.kt), que entrega la clase `Application`.
- Pantallas: el registro de rutas llama a `koinViewModel()` y se lo pasa al `XRoot`. Si una feature usa varios, los pide con un contrato propio, como `PlayerViewModels`.

[CoreModule.kt](../src/main/java/org/kde/kdeconnect/app/di/core/CoreModule.kt) crea una sola vez lo que comparte toda la app: `DeviceKeys`, `DeviceCertificate`, `TlsSockets`, `LocalDevice`, `TrustedDevices`, `DeviceStats`, `PluginFactory`, `AppForeground` y `HttpClient`.

Queda un acceso heredado: `DefaultPreferences.get(context)`, para el archivo de preferencias global. No guarda estado.

### 8.2 `KdeConnect : Application` y `DeviceRepository`

[KdeConnect.kt](../src/main/java/org/kde/kdeconnect/app/KdeConnect.kt) solo inicializa. En `onCreate()` inicia Koin, el logging SLF4J, el certificado de este equipo (`DeviceCertificate.initialize()`), los canales de avisos (`NotificationChannels`) y `AppForeground`; después carga los dispositivos recordados, pide el nombre comercial del teléfono si falta y configura `StrictMode` en debug. El certificado va antes que los dispositivos: si hay que crear otro, olvida los emparejados, que ya no lo reconocerían.

[DeviceRepositoryImpl.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/DeviceRepositoryImpl.kt) es única en el proceso:
- `getDevices()`, `getDevice(id)` y la extensión `getPlugin<T>(id)` resuelven dispositivos y plugins.
- `observeDevices()` avisa de los cambios a la interfaz y a los servicios (sección 5.4).
- La extensión `observeDevice(id)` sigue a un dispositivo aunque se borre y se vuelva a encontrar. Una pantalla debe usarla en lugar de quedarse con el `Device` de `getDevice(id)`. Compara por instancia, porque `Device.equals` solo mira el identificador.
- `loadRememberedDevices()` carga los dispositivos de confianza y olvida los que tienen un certificado no válido.
- Implementa `ConnectionReceiver`: `DeviceLinks` la registra en los link providers, y crea o actualiza cada `Device` con sus enlaces.
- `reloadAllPlugins()` recarga los plugins de todos los dispositivos en `AppDispatchers.io`.
- Borra los dispositivos no emparejados un segundo después de quedar fuera de alcance, si no han vuelto.
- `DeviceFactory` crea los `Device`, para poder sustituirlos en los tests.

### 8.3 `PluginFactory` y descubrimiento KSP

[PluginFactory.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/plugin/PluginFactory.kt):
- `annotation class LoadablePlugin`; los plugins se anotan con `@LoadablePlugin`.
- KSP genera `com.albertvaka.classindexksp.LoadablePlugin` (configurado en `plugins/build.gradle.kts` con `ksp { arg("com.albertvaka.classindexksp.annotations", "org.kde.kdeconnect.core.device.plugin.LoadablePlugin") }`).
- La primera vez que se usa, instancia cada plugin de la lista generada, ejecuta `setContext(context, null)` y construye un mapa `pluginKey -> PluginInfo` con metadatos (`displayName`, `description`, `isEnabledByDefault`, `hasSettings`, `supportedPacketTypes`, `outgoingPacketTypes`, `instantiableClass`, etc.).
- `instantiatePluginForDevice(pluginKey, device)` crea una instancia nueva con `setContext(context, device)`.
- `pluginsForCapabilities(incoming, outgoing)` decide qué plugins son compatibles con las capacidades del dispositivo.
- `getPluginInfo(key)` da los metadatos a los repositorios.
- La interfaz no conoce los plugins. Los repositorios de cada feature los obtienen con `Device.getPlugin(...)`, y las previews usan modelos de ejemplo.

### 8.4 `Device`, `Plugin` y ámbitos de preferencias

[Device.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/Device.kt):
- Un `Device` agrupa `DeviceInfo`, enlaces (`links`), `PairingHandler`, plugins y flujos observables `nameFlow` e `isReachableFlow`.
- `supportedPlugins` se actualiza según capacidades; `loadedPlugins`, `pluginsWithoutPermissions` y `pluginsWithoutOptionalPermissions` determinan lo que la UI muestra como botones, ajustes y avisos de permisos.
- `reloadPluginsFromSettings()` (en `@WorkerThread`, `@Synchronized`) decide si un plugin se instancia según estado de emparejamiento, alcance, permisos, enabled/disabled (`TrustedDevices.getSettings(deviceId)`) y `keepAliveWhenUnreachable`; al final llama a `onPluginsChanged()`.
- Métodos expuestos a UI/actividades: `requestPairing()`, `acceptPairing()`, `cancelPairing()`, `unpair()`, `addPairingCallback`, `addPluginsChangedListener`, `getPlugin<T>()`, `getPluginIncludingWithoutPermissions(key)`, `setPluginEnabled`, `isPluginEnabled`, `reloadPluginsFromSettings`, `launchBackgroundReloadPluginsFromSettings`, `canSendPacketType`.

[Plugin.kt](../core/device/src/main/java/org/kde/kdeconnect/core/device/plugin/Plugin.kt):
- `pluginKey = getPluginKey(javaClass)` (nombre simple de la clase).
- `setContext(context, device)` asigna `device`, `preferences` y contexto; `preferences` se elige según `settingsScope`:
  - `APP_WIDE` (obsoleto para nuevos): `DefaultPreferences.get(context)` (`${packageName}_preferences`).
  - `PER_PLUGIN` (por defecto): `"${pluginKey}_preferences"`.
  - `PER_DEVICE`: `"${device.deviceId}_${pluginKey}_preferences"`.
- `hasSettings` indica si el plugin tiene ajustes. `feature/pluginsettings` los lee y los guarda en las preferencias de ese plugin.
- El ciclo de vida `onCreate`/`onDestroy` lo llama `Device` al cargar/descargar plugins, no la UI. Las pantallas no deben asumir que el constructor del plugin inicializa recursos.

### 8.5 `DefaultPreferences` y otros `SharedPreferences`

[DefaultPreferences.kt](../core/common/src/main/java/org/kde/kdeconnect/core/common/preferences/DefaultPreferences.kt):

```kotlin
object DefaultPreferences {
    @JvmStatic
    fun get(context: Context): SharedPreferences =
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
}
```

Archivos de preferencias relevantes:

| Archivo | Claves / uso | Consumidores |
|---|---|---|
| `${packageName}_preferences` (`DefaultPreferences`) | Tema (`theme_pref`), nombre de dispositivo, bluetooth, trusted networks, share destination, caché de `ComposeSend`, flags de notificación, etc. | `KdeTheme`, `AppearanceRepositoryImpl`, `ServiceSettingsRepositoryImpl`, `ShareDestination`, `TrustedNetworksRepositoryImpl`, plugins `APP_WIDE` |
| `stored_menu_selection` | `selected_device` | `LastDeviceRepositoryImpl` |
| `permission_prefs` | Booleanos de permisos ya solicitados (`POST_NOTIFICATIONS`, `ACCESS_LOCAL_NETWORK`) | `AppPermissionRepositoryImpl` |
| `trusted_devices` | Lista de IDs de dispositivos confiables | `TrustedDevices` / `KdeConnect` |
| `"${deviceId}"` (por dispositivo) | Ajustes de plugins enabled/disabled y configuración de plugins `PER_DEVICE` | `TrustedDevices.getSettings`, `Device` |
| `"${pluginKey}_preferences"` / `"${deviceId}_${pluginKey}_preferences"` | Ajustes por plugin o por plugin+dispositivo | `Plugin.preferences` |
| `"org.kde.kdeconnect_tp.WidgetProvider"` | `appwidget_<id>` -> deviceId | `RunCommandWidgetConfigActivity`, `RunCommandWidgetProvider`, `RunCommandWidgetDataProvider` |

Los repositorios las observan con `SharedPreferences.observeKeys(keys)`. Las pantallas no las leen.

### 8.6 `BackgroundService`

[BackgroundService.kt](../src/main/java/org/kde/kdeconnect/app/connection/BackgroundService.kt):
- Servicio en primer plano (`foregroundServiceType="connectedDevice"` en manifest) que mantiene la app viva. Reúne tres piezas: `DeviceLinks` abre y cierra los enlaces LAN y Bluetooth, `NetworkWatcher` avisa de los cambios de red y `ServiceNotificationFactory` crea la notificación persistente.
- No tiene acceso estático a su instancia. La notificación sigue a `ConnectedDevices.observeConnectedDevices()` y al ajuste que la muestra u oculta.
- Las features buscan dispositivos con `RefreshConnectionsUseCase`, cuyo contrato `DeviceConnections` implementa `app/connection/BackgroundServiceConnections`. Si el servicio está parado, lo arranca con `BackgroundService.startAndRefresh(context)`.
- La notificación persistente tiene acciones que lanzan `ClipboardFloatingActivity`, `SendFilesActivity` y los comandos en `MainActivity`.
- Publica si hay una red que no sea la móvil en `NetworkAvailability` (`core/connection`), un `StateFlow` que observa la lista de dispositivos.

### 8.7 Cómo se comparte estado entre pantallas y plugins

- **En memoria**: `DeviceRepository` y `Device.loadedPlugins` son compartidos por todas las actividades; un mismo `Device`/`Plugin` es usado por los repositorios y los servicios.
- **Preferencias**: la configuración de tema, dispositivo, plugin y share destination vive en `SharedPreferences`; los cambios se propagan por listeners o por relectura al recomponer.
- **Flujos**: `Device.nameFlow`/`isReachableFlow` y los `StateFlow` de ViewModels actualizan la UI activa; `KdeConnect`/`Device` notifican mediante callbacks a los componentes registrados.
- **Eventos de plugin**: cada plugin define sus propios puntos de observación (`MprisPlugin` handlers, `SystemVolumePlugin` listeners, `RunCommandPlugin` callbacks, `PluginDialogSpec` para permisos). Las pantallas Compose se suscriben en `DisposableEffect`/`LaunchedEffect`.
- **Contexto**: las pantallas usan `LocalContext.current`/`this` para lanzar intents y obtener preferencias; los callbacks de larga duración se registran con claves y se eliminan en `onDispose` para evitar fugas de Activity/Composable.

---

## 9. Frontera de migración y guardrails

### 9.1 Qué XML queda y por qué

| Recurso XML | Ubicación | Uso real | Motivo de permanencia |
|---|---|---|---|
| `widget_remotecommandplugin.xml` | [layout/widget_remotecommandplugin.xml](../plugins/src/main/res/layout/widget_remotecommandplugin.xml) | `RemoteViews(context.packageName, R.layout.widget_remotecommandplugin)` en `RunCommandWidgetProvider` | Los widgets de app usan `RemoteViews`; no se puede incrustar Compose directamente en un widget |
| `list_item_entry.xml` | [layout/list_item_entry.xml](../plugins/src/main/res/layout/list_item_entry.xml) | `RemoteViews(context.packageName, R.layout.list_item_entry)` en `RunCommandWidgetDataProvider` | Fila de lista del `RemoteViewsService`/`RemoteViewsFactory` del widget |
| `remotecommandplugin_widget.xml` | [xml/remotecommandplugin_widget.xml](../src/main/res/xml/remotecommandplugin_widget.xml) | `android.appwidget.provider` metadata en manifest | Metadatos de plataforma del widget |
| `remotekeyboardplugin_keyboard.xml` | [xml/remotekeyboardplugin_keyboard.xml](../plugins/src/main/res/xml/remotekeyboardplugin_keyboard.xml) | `Keyboard(this, R.xml.remotekeyboardplugin_keyboard)` en `RemoteKeyboardService` | Layout XML del teclado del `InputMethodService` con `KeyboardView`; es un servicio de sistema, no una pantalla Compose |
| `remotekeyboardplugin_method.xml` | [xml/remotekeyboardplugin_method.xml](../src/main/res/xml/remotekeyboardplugin_method.xml) | `android.view.im` metadata del servicio IME | Configuración de plataforma del método de entrada |
| `mouse_receiver_service.xml` / `xml-v34/mouse_receiver_service.xml` | [xml/mouse_receiver_service.xml](../src/main/res/xml/mouse_receiver_service.xml), [xml-v34/mouse_receiver_service.xml](../src/main/res/xml-v34/mouse_receiver_service.xml) | Configuración de `KdeConnectAccessibilityService` | Metadatos de accesibilidad; la variante v34 añade `flagInputMethodEditor` |
| `shortcuts.xml` | [xml/shortcuts.xml](../src/main/res/xml/shortcuts.xml) | Meta-data `android.app.shortcuts` en `MainActivity` | Share target del launcher hacia `ShareActivity` |
| `network_security_config.xml` | [xml/network_security_config.xml](../src/main/res/xml/network_security_config.xml) | `android:networkSecurityConfig` | Configuración de seguridad de red |
| `fileprovider_paths.xml` | [xml/fileprovider_paths.xml](../src/main/res/xml/fileprovider_paths.xml) | `FileProvider` metadata | Rutas permitidas para compartir ficheros |
| `data_extraction_rules.xml` | [xml/data_extraction_rules.xml](../src/main/res/xml/data_extraction_rules.xml) | `android:dataExtractionRules` | Reglas de backup/transferencia |
| `styles.xml` | [values/styles.xml](../src/main/res/values/styles.xml) | Tema de ventana de la aplicación y `Theme.Transparent` | Solo configuración de ventana/ventana flotante; colores/tipografía en Compose |
| `colors.xml` | [values/colors.xml](../src/main/res/values/colors.xml) | `launcher_background` | Recurso de icono adaptive, no color de UI |
| `consts.xml`, `dimens.xml` | [values/consts.xml](../feature/device/src/main/res/values/consts.xml), [values/dimens.xml](../plugins/src/main/res/values/dimens.xml) | `plugins_columns` y `key_height` | `plugins_columns` lo consume `ToolGrid`; `key_height` lo consume el XML del IME |
| `strings.xml` y traducciones, drawables vectoriales, mipmaps | `src/main/res/values-*`, `drawable-*`, `mipmap-*` | Textos/iconos/launcher | Recursos normales de Android |
| `AndroidManifest.xml` | [AndroidManifest.xml](../src/main/AndroidManifest.xml) | Actividades, servicios, receptores, permisos | Declaración de plataforma |

No quedan layouts de pantallas, menús XML, preferencias XML (`res/xml/*_preferences.xml`), animaciones XML ni estilos AppCompat/Material Components XML.

### 9.2 Excepciones fuera de pantallas Compose

- **IME remoto**: `RemoteKeyboardService` extiende `InputMethodService` y usa `KeyboardView`/`Keyboard` con `R.xml.remotekeyboardplugin_keyboard`. Es una superficie de sistema Android; no forma parte de la jerarquía de actividades Compose.
- **Widget**: `RunCommandWidgetProvider` + `CommandsRemoteViewsService` + `RunCommandWidgetDataProvider` usan `RemoteViews` y los dos layouts XML permitidos.
- **Servicio de accesibilidad**: `KdeConnectAccessibilityService` crea un `ImageView` de cursor superpuesto con `R.drawable.mouse_pointer` como overlay de sistema (`TYPE_ACCESSIBILITY_OVERLAY`); no es una pantalla de la app.
- **Actividades sin UI**: `ClipboardFloatingActivity` y `SendFilesActivity` no tienen composables; son disparadores/actividades headless con contrato de plataforma.

### 9.3 Guardrails para mantener la UI 100% Compose

1. **Pantallas nuevas**:
   - Si es una pantalla del flujo principal: añadirla como ruta (sección 4.1). Recibe `PaddingValues` y no crea `Scaffold`.
   - Si es una pantalla independiente con entrada propia (share target, notificación, widget, lock screen, ajustes lanzados desde fuera): crear `Activity : ComposeActivity` y usar `setComposeContent { ... }` (o `setContent { KdeTheme(this) { ... } }` si se necesita control explícito).
   - Evitar `setContentView`, `Fragment`, `ViewBinding`, `AndroidView`, `RecyclerView`, `PreferenceFragmentCompat` y menús XML.
2. **Tema**:
   - Toda pantalla debe estar bajo `KdeTheme` (preferiblemente vía `setComposeContent`; si se usa `setContent`, envolver explícitamente).
   - Usar `MaterialTheme.colorScheme`, `MaterialTheme.typography` y componentes Material 3; no hardcodear colores salvo casos justificados (p. ej. colores semánticos de estado ya existentes).
   - No añadir un tema XML nuevo salvo necesidad de ventana/plataforma; el tema visual vive en `KdeTheme`.
3. **Edge-to-edge**:
   - Las Activities Compose deben extender `ComposeActivity` (que ya llama a `enableEdgeToEdge()`).
   - Usar `Scaffold`/insets (`safeDrawingPadding()`, `safeDrawingBottomPadding()`, `WindowInsets`) para no tapar contenido con barras o IME.
4. **Estado y ciclo de vida**:
   - Estado de pantalla complejo o que deba sobrevivir a configuración: `ViewModel` + `StateFlow` + `collectAsStateWithLifecycle()`.
   - Estado local efímero: `remember`/`rememberSaveable`.
   - Registrar listeners/callbacks en `DisposableEffect` y eliminarlos en `onDispose`; registrar corrutinas en `LaunchedEffect` o `viewModelScope`/`rememberCoroutineScope`; no dejar `Handler` con callbacks pendientes.
   - Usar claves únicas para los handlers de plugins (MPRIS, etc.) y liberarlas siempre. Los cambios de dispositivos se observan con `deviceRepository.observeDevices()`.
   - Evitar capturar `Activity` en callbacks de larga duración; usar `applicationContext`/`LocalContext` con cuidado.
5. **Strings y recursos**:
   - Textos visibles con `stringResource(R.string...)` (o `context.getString` cuando el API lo requiera), no literales salvo previews/tests.
   - Iconos Compose con `AppIcons` (`org.kde.kdeconnect.core.designsystem.icons.AppIcons`), respaldado por `MaterialIcons.Filled` de `com.composables:icons-material-icons-cmp` + `icons-material-icons-filled-cmp` (misma librería que Jukskani). No añadir iconos vectoriales nuevos en `res/drawable` salvo recursos requeridos por plataforma (launcher, notificaciones, widget, shortcuts, overlay de accesibilidad) o el logo de marca de Override.
6. **Permisos y launchers**:
   - Usar `rememberLauncherForActivityResult` dentro de composables; centralizar diálogos de permisos de plugins en `PluginDialogHost`/`PluginDialogSpec`.
   - Si un permiso cambia el estado de plugins, llamar a `deviceRepository.reloadAllPlugins()` o al refresco correspondiente.
7. **Widgets/IME**:
   - No intentar migrar `RemoteViews` a Compose dentro de `AppWidgetProvider`: mantener los layouts XML de `res/layout/` exclusivamente para `RemoteViews`.
   - El IME y el servicio de accesibilidad son superficies de plataforma; no mezclarlos con el árbol Compose de las Activities.
8. **Navegación**:
   - Preferir rutas (`feature/navigation`) para pantallas internas; reservar Activities para entradas externas o requisitos de ventana/ciclo de vida.
   - Una ruta solo lleva identificadores tipados, nunca objetos ni cadenas de ruta.
   - Mantener la lectura de intents en `MainActivity.openRequestedScreen` y la decisión en `launchTargetFor`, con su test. Documentar cualquier extra nuevo.
9. **Preferencias**:
   - Para ajustes globales usar `DefaultPreferences.get(context)`; para plugins usar `plugin.preferences` respetando `settingsScope`.
   - Leerlas y guardarlas en un repositorio, y observarlas con `observeKeys`.
10. **Verificación**:
    - Antes de cerrar cambios, comprobar que no se añadieron layouts XML de pantalla:
      ```bash
      find . -path '*/src/main/res/layout/*' -type f
      # Solo deben quedar widget_remotecommandplugin.xml y list_item_entry.xml
      ```
    - Ejecutar las tareas de Gradle del proyecto (`./gradlew testDebugUnitTest`, `assembleDebug`, `assembleRelease`, `lintDebug`) según el flujo de desarrollo.

### 9.4 Checklist para añadir una pantalla o plugin con UI

1. Definir si es una ruta o una Activity independiente.
2. Crearla en su feature, con `XRoot`, `XScreen`, `State`, `Action` y `ViewModel`, reutilizando los componentes de `core/designsystem`.
3. Si es ruta: seguir la sección 4.1. Si requiere `deviceId`, volver a la lista cuando el dispositivo no exista.
4. Si es Activity: crearla en `app/entry`, extender `ComposeActivity`, declararla en `AndroidManifest.xml` y usar `setComposeContent` con `StandaloneShell`.
5. Para plugins: seguir la sección 7 de [plugins.md](plugins.md). Si solo tiene ajustes, basta con describirlos en `feature/pluginsettings`.
6. Añadir textos al `strings.xml` de su módulo y usar `AppIcons`/`MaterialIcons.Filled` para iconos nuevos; no crear layouts XML ni drawables de iconos nuevos salvo recursos de plataforma.
7. Añadir previews con `@KdeThemePreviews`/`KdeTheme` donde aplique.
8. Probar ciclo de vida: rotación, salida de pantalla, recreación y limpieza de listeners.

---

## 10. Observaciones

1. **Avisos con clave**: `MprisPlugin` guarda sus avisos en un mapa. Dos registros con la misma clave se pisan, así que cada uno debe usar la suya.
2. **Plugins no reactivos**: los mapas de plugins de `Device`, `MprisPlugin`, `SystemVolumePlugin` y `RunCommandPlugin` combinan campos mutables con callbacks. Un plugin nuevo debería exponer un `StateFlow`.
3. **Acceso global**: `DefaultPreferences` sigue existiendo en el código heredado. Las features nuevas no deben usarlo fuera de `data`.
