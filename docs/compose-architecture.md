# Arquitectura Compose — Override Connect Android

Documento técnico de la arquitectura actual de la UI basada en **Jetpack Compose** de Override Connect Android. Todas las afirmaciones se basan en la inspección directa del código fuente del repositorio (`src/main/java` y `src/main/res`). Las rutas de los enlaces son relativas a esta carpeta `docs/`.

> **Alcance**: pantallas Compose, navegación, estado, tema, actividades independientes, acceso a singletons/plugins y frontera de migración XML. No sustituye la documentación de plugins del proyecto; el inventario funcional de plugins se puede ampliar en `plugins/`.

---

## 1. Visión general

- La aplicación es un **módulo Gradle único** (`override-connect`) de tipo aplicación Android.
- La UI de pantallas está implementada con **Jetpack Compose + Material 3**. No quedan `Fragment`, `ViewBinding`, `AndroidView` ni layouts XML de pantallas.
- La aplicación es un **singleton de proceso** (`KdeConnect : Application`) que mantiene el mapa de dispositivos y plugins activos; la UI accede a él mediante un **service locator manual** (`KdeConnect.getInstance()`, `PluginFactory`, `DefaultPreferences.get(...)`, `BackgroundService`). No hay Hilt, Koin ni Dagger.
- La actividad principal es un contenedor Compose con un `NavDisplay` de AndroidX Navigation 3 y 4 destinos tipados (`MainDestination`). Las utilidades de plugins, pantallas de configuración independientes, share targets, deep links y widgets se mantienen como **activities separadas**, también con UI Compose en su mayoría.
- La frontera XML se reduce a: `RemoteViews` del widget de comandos, XML de configuración de plataforma (`res/xml/*`), layouts/estilos mínimos de ventana y el XML del teclado del IME remoto.

```mermaid
flowchart TD
    App["KdeConnect : Application"] --> Main["MainActivity"]
    Main --> Base["ComposeActivity<br/>enableEdgeToEdge + KdeTheme"]
    Base --> AppUi["KdeConnectApp"]
    AppUi --> Nav["NavDisplay (MainRoutes)"]
    Nav --> Overview["OverviewDestination<br/>PairingRoute"]
    Nav --> Device["DeviceDestination(deviceId)<br/>DeviceRoute"]
    Nav --> Settings["SettingsDestination<br/>SettingsRoute"]
    Nav --> About["AboutDestination<br/>AboutRoute"]

    Overview --> PairingVM["PairingViewModel"]
    Device --> DeviceVM["DeviceViewModel"]
    AppUi --> MainVM["MainViewModel"]
    Settings --> Prefs["DefaultPreferences / SharedPreferences"]
    Overview --> KC["KdeConnect singleton"]
    Device --> KC
    KC --> DeviceObj["Device"]
    DeviceObj --> Plugins["PluginFactory / Plugin"]
    KC --> BG["BackgroundService"]
```

### 1.1 Datos clave del proyecto

| Aspecto | Valor actual | Fuente |
|---|---|---|
| Módulo Gradle | Raíz `override-connect`, sin `include(...)` de submódulos | [settings.gradle.kts](../settings.gradle.kts) |
| Namespace / applicationId | `org.kde.kdeconnect_tp` | [build.gradle.kts](../build.gradle.kts) |
| SDK | `compileSdk = 37`, `targetSdk = 37`, `minSdk = 23` | [build.gradle.kts](../build.gradle.kts) |
| Versión | `versionCode = 13708`, `versionName = "1.37.8"` | [build.gradle.kts](../build.gradle.kts) |
| Kotlin/JVM | JVM 11, Compose Compiler plugin, KSP, kotlinx.serialization | [build.gradle.kts](../build.gradle.kts) |
| Compose | Material 3 `1.4.0`, AndroidX Navigation 3 `1.1.7` (`navigation3-runtime`, `navigation3-ui`), Activity Compose `1.13.0`, Lifecycle `2.11.1` (`lifecycle-viewmodel-navigation3`) | [libs.versions.toml](../gradle/libs.versions.toml), [build.gradle.kts](../build.gradle.kts) |
| Application class | `org.kde.kdeconnect.KdeConnect` | [AndroidManifest.xml](../src/main/AndroidManifest.xml) |
| Tema de aplicación | `@style/KdeConnectTheme.NoActionBar` | [AndroidManifest.xml](../src/main/AndroidManifest.xml), [styles.xml](../src/main/res/values/styles.xml) |

---

## 2. Estructura general del proyecto

### 2.1 Módulo único y capas

El proyecto tiene una sola fuente de código en `src/main/java/org/kde/kdeconnect/` y recursos en `src/main/res/`. La organización de paquetes es:

| Paquete | Responsabilidad | Ejemplos |
|---|---|---|
| `org.kde.kdeconnect` | Núcleo de red, ciclo de vida de dispositivo, protocolo, servicio en segundo plano | [KdeConnect.kt](../src/main/java/org/kde/kdeconnect/KdeConnect.kt), [Device.kt](../src/main/java/org/kde/kdeconnect/Device.kt), [BackgroundService.kt](../src/main/java/org/kde/kdeconnect/BackgroundService.kt), [PairingHandler.kt](../src/main/java/org/kde/kdeconnect/PairingHandler.kt), [DeviceHost.kt](../src/main/java/org/kde/kdeconnect/DeviceHost.kt) |
| `org.kde.kdeconnect.backends.*` | Transportes LAN/Bluetooth/loopback | [LanLinkProvider.kt](../src/main/java/org/kde/kdeconnect/backends/lan/LanLinkProvider.kt), [BluetoothLinkProvider.kt](../src/main/java/org/kde/kdeconnect/backends/bluetooth/BluetoothLinkProvider.kt) |
| `org.kde.kdeconnect.helpers` | Preferencias, dispositivo, notificaciones, intents, ficheros, red, seguridad | [DefaultPreferences.kt](../src/main/java/org/kde/kdeconnect/helpers/DefaultPreferences.kt), [DeviceHelper.kt](../src/main/java/org/kde/kdeconnect/helpers/DeviceHelper.kt), [IntentHelper.kt](../src/main/java/org/kde/kdeconnect/helpers/IntentHelper.kt) |
| `org.kde.kdeconnect.extensions` | Extensiones de plataforma/Compose | [Window.kt](../src/main/java/org/kde/kdeconnect/extensions/Window.kt) (`safeDrawingBottomPadding`), [Intent.kt](../src/main/java/org/kde/kdeconnect/extensions/Intent.kt) |
| `org.kde.kdeconnect.base` | Clase base de actividades Compose | [ComposeActivity.kt](../src/main/java/org/kde/kdeconnect/base/ComposeActivity.kt) |
| `org.kde.kdeconnect.ui` | Actividades principales, destinos Navigation 3, `MainViewModel`, tema/configuración y utilidades de UI | [MainActivity.kt](../src/main/java/org/kde/kdeconnect/ui/MainActivity.kt), [MainRoutes.kt](../src/main/java/org/kde/kdeconnect/ui/MainRoutes.kt), [MainViewModel.kt](../src/main/java/org/kde/kdeconnect/ui/MainViewModel.kt), [ThemeUtil.kt](../src/main/java/org/kde/kdeconnect/ui/ThemeUtil.kt) |
| `org.kde.kdeconnect.ui.compose` | Infraestructura Compose: tema, app raíz, top bar, menús, botones, campos, preferencias, componentes y pantallas | [KdeTheme.kt](../src/main/java/org/kde/kdeconnect/ui/compose/KdeTheme.kt), [KdeConnectApp.kt](../src/main/java/org/kde/kdeconnect/ui/compose/KdeConnectApp.kt), [screen/](../src/main/java/org/kde/kdeconnect/ui/compose/screen) |
| `org.kde.kdeconnect.plugins.*` | Lógica de plugins y sus pantallas/actividades específicas | [PluginFactory.kt](../src/main/java/org/kde/kdeconnect/plugins/PluginFactory.kt), [Plugin.kt](../src/main/java/org/kde/kdeconnect/plugins/Plugin.kt), [MprisActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mpris/MprisActivity.kt), [MousePadActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/MousePadActivity.kt) |
| `org.kde.kdeconnect.ui.about` | Datos estáticos "Acerca de" y actividades about/licencias/easter egg | [AboutData.kt](../src/main/java/org/kde/kdeconnect/ui/about/AboutData.kt), [ApplicationAboutData.kt](../src/main/java/org/kde/kdeconnect/ui/about/ApplicationAboutData.kt), [LicensesActivity.kt](../src/main/java/org/kde/kdeconnect/ui/about/LicensesActivity.kt), [EasterEggActivity.kt](../src/main/java/org/kde/kdeconnect/ui/about/EasterEggActivity.kt) |

### 2.2 Árbol de la capa Compose

```text
ui/
├── MainActivity.kt                 # Activity principal + intents/permisos
├── MainRoutes.kt                   # Destinos Navigation 3 y helpers de NavBackStack
├── MainViewModel.kt                # Estado local y selección persistida
├── compose/
│   ├── KdeConnectApp.kt            # NavDisplay + bottom navigation + FAB menu
│   ├── KdeTheme.kt                 # Tema Material 3 + colores dinámicos + barras
│   ├── KdeTopAppBar.kt             # TopAppBar compartida
│   ├── Buttons.kt / TextFields.kt / Menus.kt
│   ├── components/                 # Cards, textos, overlay, diálogos, previews
│   ├── preferences/                # PreferenceRow, Switch/List/Slider/EditText, estado de prefs
│   ├── model/device/               # DeviceUiModel
│   ├── extensions/device/          # Device.toUiModel()
│   └── screen/
│       ├── pairing/                # PairingRoute, PairingScreen, PairingViewModel, PairingUiState
│       ├── device/                 # DeviceRoute, DeviceViewModel, DevicePairingScreen, DeviceErrorScreen, PluginsScreen
│       ├── settings/               # SettingsRoute
│       ├── about/                  # AboutRoute, AboutScreen
│       ├── customdevices/          # CustomDevicesScreen + ViewModel
│       ├── trustednetworks/        # TrustedNetworksScreen
│       ├── pluginsettings/         # PluginSettingsRoute + pantallas por plugin
│       ├── share/                  # ShareScreen
│       ├── licenses/               # LicensesScreen + LicensesEvent
│       └── easteregg/              # EasterEggScreen
```

Las pantallas de plugins que no pertenecen a ajustes viven junto al plugin:
- [MprisNowPlayingScreen.kt](../src/main/java/org/kde/kdeconnect/plugins/mpris/MprisNowPlayingScreen.kt)
- [SystemVolumeScreen.kt](../src/main/java/org/kde/kdeconnect/plugins/systemvolume/SystemVolumeScreen.kt)
- [RunCommandScreen.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandScreen.kt)
- [KeyCaptureField.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/KeyCaptureField.kt)
- [DrawingPad.kt](../src/main/java/org/kde/kdeconnect/plugins/digitizer/DrawingPad.kt)

### 2.3 Recursos y manifest

- El manifest declara `android:name="org.kde.kdeconnect.KdeConnect"`, tema `KdeConnectTheme.NoActionBar`, `enableOnBackInvokedCallback="true"` y las actividades/servicios/receptores que se describen en la sección 7.
- Los layouts XML existentes en `src/main/res/layout/` son únicamente `widget_remotecommandplugin.xml` y `list_item_entry.xml`, usados por `RemoteViews` (sección 9).
- No existen menús XML, preferencias XML, animaciones XML ni layouts de pantallas tras la migración.

---

## 3. Punto de entrada: `MainActivity` → `ComposeActivity` → `KdeConnectApp`

### 3.1 `ComposeActivity`

[ComposeActivity.kt](../src/main/java/org/kde/kdeconnect/base/ComposeActivity.kt) es la base para las pantallas Compose:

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
- Usan `setComposeContent`: `MainActivity`, `PluginSettingsActivity`, `ShareActivity`, `MprisActivity`, `MousePadActivity`, `BigscreenActivity`, `DigitizerActivity`, `FindMyPhoneActivity`, `TrustedNetworksActivity`, `RunCommandWidgetConfigActivity`, `RunCommandUrlActivity` (en su pantalla de error) y `SendKeystrokesToHostActivity`.
- En cambio, varias actividades extienden `ComposeActivity` pero llaman directamente a `setContent` y envuelven manualmente con `KdeTheme` (`LicensesActivity`, `EasterEggActivity`, `CustomDevicesActivity`, `ComposeSendActivity`, `PresenterActivity`, `RunCommandActivity`). Es una inconsistencia de patrón a tener en cuenta al añadir pantallas (sección 10).
- `SendFileActivity` y `ClipboardFloatingActivity` extienden `ComponentActivity` y no son pantallas Compose.

### 3.2 `MainActivity`

[MainActivity.kt](../src/main/java/org/kde/kdeconnect/ui/MainActivity.kt):

1. Obtiene `MainViewModel` con `by viewModels()` y crea `permissionsVersion = MutableStateFlow(0)`.
2. Registra un `ActivityResultContracts.RequestMultiplePermissions` para permisos iniciales:
   - `ACCESS_LOCAL_NETWORK` (API `CINNAMON_BUN`): fuerza refresco de conexiones con `BackgroundService.ForceRefreshConnections(this)`.
   - `POST_NOTIFICATIONS` (API `TIRAMISU`): llama a `KdeConnect.getInstance().reloadAllDevicePlugins()`.
   - Incrementa `permissionsVersion.value`.
3. En `onCreate`:
   - Llama a `DeviceHelper.initializeDeviceId(this)`.
   - Calcula `initialDestination`:
     - Si `savedInstanceState == null`: `resolveIntentDestination(intent, saveSelection = true) ?: savedSelectionDestination()`.
     - Si hay estado guardado: `OverviewDestination` (la restauración real de la pila la realiza `rememberNavBackStack`/`rememberSerializable`).
   - Monta Compose con `setComposeContent { ... KdeConnectApp(...) }`, pasando `viewModel`, `initialDestination`, `permissionsVersion` y el callback `onBackStackAvailable: (NavBackStack<NavKey>?) -> Unit`, que guarda la pila en `backStack` y, si hay un `pendingDestination`, lo aplica con `stack.pushSingleTop(destination)`.
   - Mantiene `backStack: NavBackStack<NavKey>?` y `pendingDestination: MainDestination?` como estado de la Activity.
   - Solicita permisos iniciales si faltan y no se ha pedido antes (`requestUpfrontPermissionsIfNeeded`).
4. `savedSelectionDestination()` devuelve `MainDestination`: lee el último dispositivo seleccionado de `MainViewModel`; si existe y `KdeConnect.getInstance().getDevice(id)` lo encuentra, devuelve `DeviceDestination(savedDeviceId)`; en caso contrario limpia la selección y devuelve `OverviewDestination`.
5. `onNewIntent(intent)` actualiza `setIntent(intent)`, resuelve el destino con `resolveIntentDestination(intent, saveSelection = true)` y llama a `navigateSingleTop(destination)`; si `backStack` todavía es `null` guarda el destino en `pendingDestination`, y si no llama directamente a `stack.pushSingleTop(destination)`.

### 3.3 `KdeConnectApp`

[KdeConnectApp.kt](../src/main/java/org/kde/kdeconnect/ui/compose/KdeConnectApp.kt) es el composable raíz de la actividad principal:

- Crea la pila con `rememberNavBackStack(initialDestination)` y usa un `DisposableEffect(backStack)` para exponerla a `MainActivity` (`onBackStackAvailable(backStack)`) y limpiarla con `onDispose { onBackStackAvailable(null) }`. La pila arranca directamente con `initialDestination`, sin grafo declarativo ni navegación inicial diferida; su restauración la gestionan `rememberNavBackStack`/`rememberSerializable`.
- Calcula el destino actual con `val currentDestination = backStack.lastOrNull() as? MainDestination`.
- Declara los destinos con `NavDisplay(backStack = backStack, modifier = Modifier.fillMaxSize(), entryDecorators = [...], entryProvider = entryProvider<NavKey> { ... })`:
  - `rememberSaveableStateHolderNavEntryDecorator<NavKey>()` conserva el estado guardable de cada entrada.
  - `rememberViewModelStoreNavEntryDecorator<NavKey>()` crea y libera un `ViewModelStore` por entrada, por lo que los ViewModels de destino quedan scopeados al entry.
  - `entry<OverviewDestination> { PairingRoute(...) }`, `entry<DeviceDestination> { destination -> DeviceRoute(deviceId = destination.deviceId, ...) }`, `entry<SettingsDestination> { SettingsRoute(...) }` y `entry<AboutDestination> { AboutRoute(...) }`.
- `NavDisplay` usa su `onBack` por defecto (pop del último elemento de la `NavBackStack`); `NavigationBackHandler` desactiva el botón atrás cuando la pila está en la raíz.
- Usa `LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onStart() }` para refrescar conexiones, nombre local y lista de dispositivos al entrar en `STARTED`.
- La navegación principal usa un `Scaffold` con `contentWindowInsets = WindowInsets(0, 0, 0, 0)` y `bottomBar` animado (`AnimatedVisibility` + `expandVertically`/`shrinkVertically`) con `KdeBottomNavigationBar`: tres pestañas (`R.string.devices`, `R.string.settings`, `R.string.about`) con iconos de `AppIcons` (`MaterialIcons.Filled` de `com.composables:icons-material-icons-*`). La bottom bar se muestra en `OverviewDestination`, `SettingsDestination` y `AboutDestination`, y se oculta en `DeviceDestination`.
- El contenido del `Scaffold` aplica `padding(innerPadding)` y `consumeWindowInsets(innerPadding)` alrededor del `NavDisplay`.
- Las acciones contextuales viven en `KdeFabMenu` (`ui/compose/components/KdeFabMenu.kt`): un FAB redondeado que despliega items tipo pill con scrim, animación de entrada/salida y cierre con `BackHandler`. Se usa en `PairingRoute` (refrescar, añadir dispositivos por IP, redes confiables) y en `DeviceRoute` (entradas de plugins, ajustes de plugins, información de cifrado, desvincular, cancelar emparejamiento).
- Las pantallas de primer nivel usan `KdeTopAppBar` sin icono de navegación; `DeviceRoute` usa flecha atrás para volver a `OverviewDestination`. `KdeTopAppBar` acepta `navIconOnClick: (() -> Unit)? = null` para hacer opcional el icono.

El estado de selección del dispositivo se guarda en `MainViewModel` (ver secciones 4.4 y 5.2).

---

## 4. Navegación

### 4.1 `MainRoutes`

[MainRoutes.kt](../src/main/java/org/kde/kdeconnect/ui/MainRoutes.kt) define los destinos tipados de Navigation 3 como clases `@Serializable` que implementan `NavKey`:

```kotlin
@Serializable
sealed interface MainDestination : NavKey

@Serializable
data object OverviewDestination : MainDestination

@Serializable
data object SettingsDestination : MainDestination

@Serializable
data object AboutDestination : MainDestination

@Serializable
data class DeviceDestination(val deviceId: String) : MainDestination
```

- Al ser `@Serializable`, cada destino puede guardarse y restaurarse en la pila mediante `rememberNavBackStack`/`rememberSerializable`.
- El argumento `deviceId` es una propiedad tipada de `DeviceDestination`; no se usan cadenas de ruta ni codificación con `Uri.encode`.
- Dependencias: `androidx.navigation3:navigation3-runtime` y `androidx.navigation3:navigation3-ui` `1.1.7`, más `androidx.lifecycle:lifecycle-viewmodel-navigation3` `2.11.1` (versión `lifecycle`). Se eliminó `androidx.navigation:navigation-compose`. Se eligió Navigation 3 `1.1.7` porque `1.2.x` exige `minSdk 24` y el proyecto mantiene `minSdk 23` ([libs.versions.toml](../gradle/libs.versions.toml), [build.gradle.kts](../build.gradle.kts)).

Helpers de extensión sobre `NavBackStack<NavKey>`:

| Helper | Comportamiento |
|---|---|
| `navigateOverview()` | `clear()` y `add(OverviewDestination)`: deja la pila con `OverviewDestination` como única entrada. |
| `navigateDevice(deviceId)` | Construye `DeviceDestination(deviceId)`; si ya es el elemento superior no hace nada; en otro caso llama a `popToOverviewIfPresent()` y añade el destino. |
| `navigateSettings()` | Si `SettingsDestination` ya está arriba no hace nada; en otro caso `popToOverviewIfPresent()` y añade. |
| `navigateAbout()` | Igual que settings con `AboutDestination`. |
| `pushSingleTop(destination)` | Añade `destination` solo si no es ya el elemento superior; evita duplicar el destino en la cima al atender intents/notificaciones. |
| `popToOverviewIfPresent()` (privado) | Busca `OverviewDestination` en la pila; si existe, elimina elementos del final hasta que quede en la cima. |

### 4.2 `NavDisplay` y destinos

El `NavDisplay` de `KdeConnectApp` declara las entradas con `entryProvider<NavKey>`:

| Destino (`MainDestination`) | Pantalla / composable | Argumentos | Notas |
|---|---|---|---|
| `OverviewDestination` | `PairingRoute(onDeviceClick, permissionsVersion)` | — | Lista dispositivos y estado de emparejamiento; es el destino inicial por defecto y aquel al que se vuelve al limpiar la pila. |
| `DeviceDestination(deviceId)` | `DeviceRoute(deviceId = destination.deviceId, onNavigateToOverview)` | `deviceId: String` (propiedad tipada) | Si el dispositivo no existe, `LaunchedEffect(deviceId)` llama a `onNavigateToOverview()`. Oculta la bottom bar y muestra flecha atrás. |
| `SettingsDestination` | `SettingsRoute()` | — | Ajustes generales. |
| `AboutDestination` | `AboutRoute()` | — | Pantalla "Acerca de"; a su vez lanza activities separadas para licencias y easter egg. |

`NavDisplay` usa su `onBack` por defecto, que hace pop del último elemento de la `NavBackStack`; `NavigationBackHandler` desactiva el botón atrás cuando la pila está en la raíz. El estado se restaura con `rememberNavBackStack`/`rememberSerializable`, y los decoradores `rememberSaveableStateHolderNavEntryDecorator` y `rememberViewModelStoreNavEntryDecorator` conservan estado guardable y ViewModels por entrada.

Las transiciones de pantalla se personalizan en `transitionSpec`, `popTransitionSpec` y `predictivePopTransitionSpec` con `verticalScreenTransition()`: la pantalla entrante se desliza desde abajo hacia arriba (`slideInVertically`, `initialOffsetY = { fullHeight }`) y la saliente se desliza desde su posición hacia abajo (`slideOutVertically`, `targetOffsetY = { fullHeight }`), con `tween(300)`.

Acciones de navegación en `KdeConnectApp`:

| Acción | Efecto en selección | Navegación |
|---|---|---|
| `navigateOverview` | `viewModel.saveSelectedDevice(null)` | `backStack.navigateOverview()` (`clear()` + `add(OverviewDestination)`) |
| `navigateDevice(deviceId)` | `viewModel.saveSelectedDevice(deviceId)` | `backStack.navigateDevice(deviceId)` (single-top si ya está arriba; `popToOverviewIfPresent()`; `add(DeviceDestination(deviceId))`) |
| `navigateSettings` | No cambia | `backStack.navigateSettings()` (single-top; `popToOverviewIfPresent()`; `add(SettingsDestination)`) |
| `navigateAbout` | No cambia | `backStack.navigateAbout()` (single-top; `popToOverviewIfPresent()`; `add(AboutDestination)`) |

La bottom navigation usa los mismos helpers de `NavBackStack`; al cambiar de pestaña se actualiza la selección visual y se cierra cualquier FAB menu abierto por cambio de entrada.

### 4.3 Intents, notificaciones y deep links

#### Contrato de `MainActivity`

[MainActivity.kt](../src/main/java/org/kde/kdeconnect/ui/MainActivity.kt) declara `launchMode="singleTop"` en el manifest y estos extras/constantes:

| Constante | Valor | Uso |
|---|---|---|
| `EXTRA_DEVICE_ID` | `"deviceId"` | Abrir directamente la pantalla de un dispositivo. |
| `PAIR_REQUEST_STATUS` | `"pair_req_status"` | Acompaña a `deviceId` con el resultado de una notificación de emparejamiento. |
| `PAIRING_ACCEPTED` | `"accepted"` | Acepta el emparejamiento y abre el dispositivo. |
| `PAIRING_REJECTED` | `"rejected"` | Cancela el emparejamiento; vuelve a `OverviewDestination`. |
| `PAIRING_PENDING` | `"pending"` | Abre el dispositivo sin cambiar el estado de emparejamiento. |
| `FLAG_FORCE_OVERVIEW` | `"forceOverview"` | Fuerza `OverviewDestination` y limpia la selección (usado por el IME remoto cuando hay 0 o >1 dispositivos). |

`resolveIntentDestination(intent, saveSelection)` devuelve `MainDestination?` y aplica esta lógica:

1. Si el intent tiene `FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY`, devuelve `null` (no re-navega al recomponer desde historial).
2. Si tiene `FLAG_FORCE_OVERVIEW`, limpia la selección (si `saveSelection`) y devuelve `OverviewDestination`.
3. Si no hay `EXTRA_DEVICE_ID`, devuelve `null`.
4. Si hay `deviceId` sin `PAIR_REQUEST_STATUS`, devuelve `DeviceDestination(deviceId)` y guarda la selección.
5. Si hay `PAIR_REQUEST_STATUS`, llama a `onPairResultFromNotification`:
   - `pending`: devuelve `deviceId` (abre el dispositivo).
   - `accepted`: busca el dispositivo y llama a `device.acceptPairing()`; si existe, devuelve `deviceId`.
   - `rejected`: busca el dispositivo y llama a `device.cancelPairing()`; devuelve `null` como `targetDeviceId`, por lo que `resolveIntentDestination` limpia la selección y devuelve `OverviewDestination`.
   - Si el dispositivo ya no existe, registra warning y devuelve `null` (misma transición a `OverviewDestination`).

`onNewIntent` resuelve el destino y llama a `navigateSingleTop(destination)`: si `backStack` ya está disponible llama a `stack.pushSingleTop(destination)`; si todavía es `null`, guarda el destino en `pendingDestination` hasta que `KdeConnectApp` invoque `onBackStackAvailable(stack)`.

```mermaid
flowchart TD
    Start(["onCreate / onNewIntent"]) --> History{"FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY?"}
    History -- Sí --> None["Devuelve null<br/>(no navega)"]
    History -- No --> Force{"FLAG_FORCE_OVERVIEW?"}
    Force -- Sí --> Clear["Limpiar selección"] --> Overview["OverviewDestination"]
    Force -- No --> HasId{"EXTRA_DEVICE_ID?"}
    HasId -- No --> None
    HasId -- Sí --> Pair{"PAIR_REQUEST_STATUS?"}
    Pair -- "pending" --> Save["Guardar selección"] --> Device["DeviceDestination(deviceId)"]
    Pair -- "accepted" --> Accept["device.acceptPairing()"] --> Save
    Pair -- "rejected" --> Reject["device.cancelPairing()"] --> ClearReject["Limpiar selección"] --> Overview
    Pair -- "ninguno" --> Save
```

#### Productores de intents hacia `MainActivity`

| Origen | Acción / extras | Resultado |
|---|---|---|
| [BackgroundService.kt](../src/main/java/org/kde/kdeconnect/BackgroundService.kt) | Notificación persistente: abre `MainActivity`; si hay exactamente un dispositivo conectado añade `EXTRA_DEVICE_ID`. Usa `FLAG_ACTIVITY_CLEAR_TOP` y una acción única para evitar colisiones de `PendingIntent`. | Overview o dispositivo único conectado. |
| [Device.kt](../src/main/java/org/kde/kdeconnect/Device.kt) | Notificación de emparejamiento: `PAIRING_PENDING`, acciones `PAIRING_ACCEPTED` / `PAIRING_REJECTED` con distintas acciones por dispositivo. | Abre el dispositivo o aplica aceptar/rechazar. |
| [RemoteKeyboardService.kt](../src/main/java/org/kde/kdeconnect/plugins/remotekeyboardime/RemoteKeyboardService.kt) | `FLAG_FORCE_OVERVIEW` con `NEW_TASK | CLEAR_TOP` cuando no hay exactamente una instancia de plugin. | Fuerza `OverviewDestination`. |
| [PingPlugin.kt](../src/main/java/org/kde/kdeconnect/plugins/ping/PingPlugin.kt), [ReceiveNotificationsPlugin.kt](../src/main/java/org/kde/kdeconnect/plugins/receivenotifications/ReceiveNotificationsPlugin.kt) | `Intent(context, MainActivity::class.java)` con `CLEAR_TOP`. | Abre la actividad principal. |
| [SharePlugin.kt](../src/main/java/org/kde/kdeconnect/plugins/share/SharePlugin.kt) | `EXTRA_DEVICE_ID` para abrir el dispositivo al recibir un fichero, si el plugin decide abrir UI. | Pantalla del dispositivo. |
| [RunCommandControlsProviderService.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandControlsProviderService.kt) | Si el dispositivo está alcanzable abre `RunCommandActivity`; si no, `MainActivity` con `EXTRA_DEVICE_ID`. | Detalle de comando o dispositivo. |

#### Deep links y otros filtros de intent

- **`MainActivity` no tiene intent-filter de deep link**; su navegación desde fuera se basa en extras y en `singleTop` + `onNewIntent`.
- **Deep link real**: [RunCommandUrlActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandUrlActivity.kt) está exportada y acepta `ACTION_VIEW` y `NDEF_DISCOVERED` para `scheme="kdeconnect"`, `host="runcommand"`:
  ```text
  kdeconnect://runcommand/{deviceId}/{commandKey}
  ```
  Valida que el dispositivo exista, esté emparejado y alcanzable, que el plugin `RunCommandPlugin` esté cargado, ejecuta `plugin.runCommand(commandKey)`, vibra y llama a `finish()`. Si falla, muestra un texto de error con `setComposeContent` y `MaterialTheme.typography.bodyLarge`. Las URLs se generan en `RunCommandActivity.commandUrl(device, command)`.
- **Share targets**: [ShareActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/share/ShareActivity.kt) atiende `ACTION_SEND` y `ACTION_SEND_MULTIPLE` (`*/*`) y también el `share-target` de [shortcuts.xml](../src/main/res/xml/shortcuts.xml). Acepta un `EXTRA_DEVICE_ID` (o `Intent.EXTRA_SHORTCUT_ID` desde API Q) para compartir directamente con un dispositivo.
- **Keystrokes**: [SendKeystrokesToHostActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/SendKeystrokesToHostActivity.kt) es un share target exportado para `ACTION_SEND` con `text/x-keystrokes`; si el texto es "seguro" (solo dígitos, longitud máxima 8) y hay un único dispositivo alcanzable, lo envía y termina sin interacción.
- **Widget**: [RunCommandWidgetConfigActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandWidgetConfigActivity.kt) es la actividad de configuración del `AppWidget`.
- No se usa el deep linking de Navigation 3 en el proyecto; la navegación externa se resuelve manualmente con extras en `MainActivity`.

### 4.4 Estado de selección persistido en `MainViewModel`

- `MainViewModel` guarda la selección en un `SharedPreferences` privado:
  ```kotlin
  private val selectionPreferences =
      application.getSharedPreferences("stored_menu_selection", Context.MODE_PRIVATE)

  fun saveSelectedDevice(deviceId: String?) {
      selectionPreferences.edit { putString(STATE_SELECTED_DEVICE, deviceId) }
  }

  fun getSavedSelectedDevice(): String? =
      selectionPreferences.getString(STATE_SELECTED_DEVICE, null)
  ```
  con `STATE_SELECTED_DEVICE = "selected_device"`.
- `MainActivity.onCreate` solo consulta `savedSelectionDestination()` en arranque limpio (`savedInstanceState == null`). Si el dispositivo guardado ya no existe en `KdeConnect.devices`, limpia la selección y muestra `OverviewDestination`.
- `navigateDevice` guarda el ID; `navigateOverview` guarda `null`.
- **Matiz de comportamiento**: el botón atrás del sistema desde `DeviceDestination` vuelve a `OverviewDestination` mediante el `onBack` por defecto de `NavDisplay` (pop del último elemento de la pila), pero no ejecuta `navigateOverview`, por lo que limpia la UI pero no borra explícitamente `selected_device`. En un arranque posterior sin estado guardado, la app puede reabrir el último dispositivo seleccionado si sigue existiendo. Si se quiere que atrás "olvide" la selección, habría que sincronizar la selección con la entrada actual o con `NavigationBackHandler`/observador de pila.
- En recreación por configuración/proceso, `MainActivity` pasa `OverviewDestination` como `initialDestination`, pero la restauración real de la pila la realiza `rememberNavBackStack`/`rememberSerializable`, que conserva la lista serializada de `NavKey`.

---

## 5. Arquitectura de estado

### 5.1 Flujo general

```mermaid
flowchart LR
    KC["KdeConnect singleton<br/>devices: ConcurrentHashMap"] --> Device["Device<br/>nameFlow / isReachableFlow / pairStatus"]
    Device --> Plugins["loadedPlugins / pluginsWithout..."]
    KC --> CB["DeviceListChangedCallback"]
    Device --> PBC["PairingCallback"]
    Device --> PCL["PluginsChangedListener"]
    Plugins --> UI["Composables<br/>collectAsStateWithLifecycle / remember"]
    Flows["StateFlow de ViewModels"] --> UI
    CB --> VM["ViewModels<br/>Main / Pairing / Device / CustomDevices"]
    PBC --> UI
    PCL --> UI
    VM --> Flows
    Prefs["DefaultPreferences / SharedPreferences"] --> Theme["KdeTheme"]
    Prefs --> UI
    BG["BackgroundService<br/>LiveData connectivity"] --> UI
```

La arquitectura es un **híbrido pragmático**:
- Los `StateFlow` se usan para estado propio de pantalla o listas transformadas (`MainViewModel`, `PairingViewModel`, `DeviceViewModel`, `CustomDevicesViewModel`, `Device.nameFlow`, `Device.isReachableFlow`).
- Muchos plugins exponen estado mutable clásico (campos, callbacks, `LiveData`, `SharedPreferences`, objetos con listeners). Las pantallas Compose los observan con contadores `refreshState` y `Handler(Looper.getMainLooper())`, o mediante `DisposableEffect` que registra/quita listeners.
- No hay un patrón MVI/UDF estricto ni un contenedor único de estado; cada pantalla decide entre `ViewModel`, `remember`, `rememberSaveable` y acceso directo a singletons.

### 5.2 ViewModels existentes

Solo existen **cuatro** clases que extienden `ViewModel`/`AndroidViewModel`:

| ViewModel | Tipo | Creación / ámbito | Estado expuesto | Responsabilidad |
|---|---|---|---|---|
| [MainViewModel.kt](../src/main/java/org/kde/kdeconnect/ui/MainViewModel.kt) | `AndroidViewModel` | `MainActivity` con `by viewModels()` | `uiState: StateFlow<MainUiState>` | Nombre/icono local, lista de dispositivos alcanzables y emparejados; escucha cambios de preferencias y de `KdeConnect`. |
| [DeviceViewModel.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/device/DeviceViewModel.kt) | `ViewModel` | `DeviceRoute` con `viewModel()` (ámbito de entrada de Navigation 3 gracias a `rememberViewModelStoreNavEntryDecorator`) | `isRefreshing: StateFlow<Boolean>`, `pairingErrorMessage: StateFlow<String?>` | Estado efímero de refresco y error de emparejamiento. |
| [PairingViewModel.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/pairing/PairingViewModel.kt) | `AndroidViewModel` | `PairingRoute` con `viewModel()` (ámbito de entrada de Navigation 3) | `pairingUiState: StateFlow<PairingUiState>` | Clasifica dispositivos en `connected`/`available`/`remembered`, permisos, Wi-Fi, red confiable, nombres duplicados y refresco. |
| [CustomDevicesViewModel.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/customdevices/CustomDevicesViewModel.kt) | `AndroidViewModel` + `SavedStateHandle` | `CustomDevicesRoute` con `viewModel()` | `uiState: StateFlow<CustomDevicesUiState>`, `uiEvents: Flow<UiEvent>` | CRUD de hosts manuales, ping, diálogo persistido, undo de borrado. |

#### `MainViewModel`

- `MainUiState(localDeviceName, localDeviceIconRes, devices: List<MainDeviceItem>)`.
- `MainDeviceItem(id, name, iconRes)`.
- En `init`:
  - Registra `SharedPreferences.OnSharedPreferenceChangeListener` en `DefaultPreferences` para cambios de `DeviceHelper.KEY_DEVICE_NAME_PREFERENCE`; actualiza nombre local y llama a `BackgroundService.ForceRefreshConnections(app)`.
  - Registra `KdeConnect.DeviceListChangedCallback` con clave `"MainViewModel"`; el callback hace `mainHandler.post { refreshDevices() }`.
  - Llama a `refreshDevices()`.
- `refreshDevices()` filtra `device.isReachable && device.isPaired`, ordena por `name.lowercase()` y mapea a `MainDeviceItem`.
- `onStart()` llama a `BackgroundService.ForceRefreshConnections(app)`, `refreshLocalDeviceName()` y `refreshDevices()` (invocado desde `KdeConnectApp` con `LifecycleEventEffect(ON_START)`).
- `onCleared()` desregistra el listener de preferencias y el callback `"MainViewModel"`, y limpia los mensajes del `Handler`.
- La selección persistida (`saveSelectedDevice`/`getSavedSelectedDevice`) vive aquí aunque no forma parte de `uiState`; es un estado de solo lectura/escritura en `SharedPreferences` para el arranque y los intents.

#### `DeviceViewModel`

- No conoce `Device` ni `KdeConnect`; solo almacena `isRefreshing` y `pairingErrorMessage`.
- `DeviceRoute` lo usa para mostrar el estado de pull-to-refresh y el mensaje de error de emparejamiento. La lógica de negocio y los listeners viven en `DeviceRoute` (`DisposableEffect`) y en `Device`.

#### `PairingViewModel`

- `PairingUiState(isWifiAvailable, hasNotificationsPermission, hasLocalNetworkPermission, isTrustedNetwork, hasDuplicateNames, connected, available, remembered, isRefreshing = false)` usa `DeviceUiModel`.
- `updateConnectivity(isWifiAvailable, isTrustedNetwork)`, `updatePermissions(...)` y `updateDevices(devices: Collection<Device>)`.
- `updateDevices` lanza en `viewModelScope` con `Dispatchers.Default`; guarda la lista completa en `allDevices` (para `getDeviceById`), convierte con `Device.toUiModel()` (`DeviceExtensions.kt`) y clasifica:
  - `connected`: `isReachable && isPaired`
  - `available`: `isReachable && !isPaired`
  - `remembered`: `!isReachable && isPaired`
  - `hasDuplicateNames`: si dos dispositivos considerados comparten nombre.
- `onRefresh()` activa `isRefreshing`, llama a `BackgroundService.ForceRefreshConnections(getApplication())` y programa el fin del spinner con `delay(1500)` en `viewModelScope`.
- La sincronización con fuentes externas (callbacks de `KdeConnect`, `BackgroundService` y ciclo de vida) está en `PairingRoute`, no en el ViewModel.

#### `CustomDevicesViewModel`

- Recibe `Application` y `SavedStateHandle` (creación por defecto de `viewModel()` en `CustomDevicesRoute`).
- Clases de estado:
  - `PingState`: `InProgress`, `Success(latencyMs)`, `Failed`.
  - `DeviceHostUiModel(host: DeviceHost, id: String = UUID.randomUUID().toString(), pingState: PingState = InProgress)`.
  - `DialogState`: `Hidden`, `AddingNew`, `Editing(editId, initialText)`.
  - `UiEvent.ShowUndoSnackbar(deletedHost)`.
  - `SaveResult`: `Success`, `InvalidHost`, `Duplicate`.
- `init` carga los hosts con `CustomDevicesActivity.getCustomDeviceList(application)`, ordena por `host.toString()`, restaura el diálogo desde `SavedStateHandle` (`open_dialog_host`) y lanza ping para cada host con `host.checkReachable { ... }`.
- Persiste la lista en el `SharedPreferences` `${application.packageName}_preferences` bajo `CustomDevicesActivity.KEY_CUSTOM_DEVICE_LIST_PREFERENCE`, uniendo hosts con `CustomDevicesActivity.IP_DELIM` (`,`).
- Los eventos de UI se emiten con un `Channel<UiEvent>(Channel.BUFFERED)` convertido a `Flow` con `receiveAsFlow()`; `CustomDevicesRoute` los recoge en `LaunchedEffect(Unit)` para mostrar el snackbar de undo.
- `onDeviceDismissed` actualiza la lista, persiste y emite `ShowUndoSnackbar`; `restoreDevice` la restaura si no existe duplicado; `onDialogConfirmed` valida con `DeviceHost.toDeviceHostOrNull`, detecta duplicados y guarda.

### 5.3 `StateFlow`, `collectAsStateWithLifecycle` y estado local

La recolección lifecycle-aware se usa en:

| Consumidor | Flow / estado |
|---|---|
| `MainActivity` | `permissionsVersion` (`MutableStateFlow`) con `collectAsStateWithLifecycle()` |
| `KdeConnectApp` | `viewModel.uiState` |
| `DeviceRoute` | `device.nameFlow`, `device.isReachableFlow`, `viewModel.isRefreshing`, `viewModel.pairingErrorMessage` |
| `PairingRoute` | `viewModel.pairingUiState` |
| `PluginSettingsRoute` | `device.isReachableFlow` |
| `MprisActivity` | `plugin.device.nameFlow`, `plugin.device.isReachableFlow` |
| `MousePadActivity`, `BigscreenActivity`, `DigitizerActivity`, `PresenterActivity` | `plugin.device.nameFlow`, `plugin.device.isReachableFlow` |
| `RunCommandActivity` | `plugin.device.nameFlow`, `plugin.device.isReachableFlow` |
| `CustomDevicesRoute` | `viewModel.uiState` |

Ejemplo de patrón con `Device`:

```kotlin
val deviceName by device.nameFlow.collectAsStateWithLifecycle()
val isReachable by device.isReachableFlow.collectAsStateWithLifecycle()
```

Para estado que no es `StateFlow`, las pantallas usan:
- `remember { mutableStateOf(...) }` / `mutableIntStateOf` / `mutableFloatStateOf` para estado local de UI.
- `rememberSaveable { ... }` para estado que debe sobrevivir a cambio de configuración (p. ej. `selectedPluginKey` en `PluginSettingsRoute`, `targetPlayerName` en `MprisNowPlayingScreen`, `elapsedMillis` en `PresenterActivity`).
- `rememberPreferencesVersion(preferences)` y `rememberBooleanPreference`/`rememberIntPreference`/`rememberStringPreference` en [PreferencesState.kt](../src/main/java/org/kde/kdeconnect/ui/compose/preferences/PreferencesState.kt):
  ```kotlin
  @Composable
  fun rememberPreferencesVersion(preferences: SharedPreferences): Int {
      var version by remember(preferences) { mutableIntStateOf(0) }
      DisposableEffect(preferences) {
          val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> version++ }
          preferences.registerOnSharedPreferenceChangeListener(listener)
          onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
      }
      return version
  }
  ```
- Contadores de refresco manuales (`refreshState`) para plugins con estado mutable no observable: `DeviceRoute`, `PluginSettingsRoute`, `MprisNowPlayingScreen`, `SystemVolumeScreen`, etc.

### 5.4 Callbacks de `KdeConnect`, `Device` y plugins

#### `KdeConnect.DeviceListChangedCallback`

[KdeConnect.kt](../src/main/java/org/kde/kdeconnect/KdeConnect.kt) mantiene `deviceListChangedCallbacks: ConcurrentHashMap<String, DeviceListChangedCallback>` con API `addDeviceListChangedCallback(key, callback)` / `removeDeviceListChangedCallback(key)`. La clave debe ser única: registrar otra con la misma clave reemplaza la anterior. Se dispara en `onDeviceListChanged()` cuando cambia la lista de dispositivos, conexiones, capacidades o resultado de emparejamiento.

Usuarios actuales:
- `BackgroundService` (clave `"BackgroundService"`)
- `MainViewModel` (clave `"MainViewModel"`)
- `PairingRoute` (clave `"PairingRoute"`)
- `ShareActivity` (clave `"ShareActivity"`)
- `SendKeystrokesToHostActivity` (clave `"SendKeystrokesToHostActivity"`)
- `RunCommandWidgetProvider` (clave `"RunCommandWidget"`)

#### `Device.PairingCallback` y `Device.PluginsChangedListener`

- `Device.addPairingCallback(...)` / `removePairingCallback(...)`: métodos `incomingPairRequest()`, `pairingSuccessful()`, `pairingFailed(error)`, `unpaired(device)`.
- `Device.addPluginsChangedListener(...)` / `removePluginsChangedListener(...)`: `PluginsChangedListener.onPluginsChanged(device)`. Se invoca al final de `reloadPluginsFromSettings()`.
- `DeviceRoute` registra ambos en `DisposableEffect(device)`:
  ```kotlin
  val pluginsChangedListener = remember(device) {
      Device.PluginsChangedListener { requestRefresh() }
  }

  DisposableEffect(device) {
      device.addPairingCallback(pairingCallback)
      device.addPluginsChangedListener(pluginsChangedListener)
      onDispose {
          device.removePairingCallback(pairingCallback)
          device.removePluginsChangedListener(pluginsChangedListener)
          viewModel.setRefreshing(false)
          mainHandler.removeCallbacksAndMessages(null)
      }
  }
  ```
- `PairingRoute` y `DeviceRoute` envuelven los callbacks en `mainHandler.post { ... }`/`Handler(Looper.getMainLooper())` para asegurar ejecución en el hilo principal y fuerzan recomposición incrementando `refreshState`.
- `Device.pairStatus`, `device.loadedPlugins`, `device.pluginsWithoutPermissions` y `device.pluginsWithoutOptionalPermissions` no son `StateFlow`; su actualización se refleja mediante los callbacks + `refreshState`.
- En `MprisNowPlayingScreen` se registran handlers con clave `"activity"` en `MprisPlugin` (`setPlayerListUpdatedHandler`, `setPlayerStatusUpdatedHandler`) y se eliminan en `onDispose`.
- `SystemVolumeScreen` usa `SystemVolumePlugin.addSinkListener` y `Sink.UpdateListener`; se eliminan en `onDispose`.
- `RunCommandScreen` usa `RunCommandPlugin.addCommandsUpdatedCallback`/`removeCommandsUpdatedCallback` y expone `plugin.commandRunning` como `MutableState<Boolean>` y `plugin.output` como `SnapshotStateList`.

#### `Plugin` y UI

[Plugin.kt](../src/main/java/org/kde/kdeconnect/plugins/Plugin.kt) define:
```kotlin
data class PluginUiButton(val name: String, @get:DrawableRes val iconRes: Int, val onClick: (parentActivity: Activity) -> Unit)
data class PluginUiMenuEntry(val name: String, val onClick: (parentActivity: Activity) -> Unit)
```
`DeviceRoute` obtiene `plugin.getUiButtons()` y `plugin.getUiMenuEntries()` de los plugins cargados y los renderiza en Compose (botones en `PluginsScreen`, entradas en `KdeOverflowMenu`). El callback recibe la `Activity` contenedora para lanzar intents/actividades. Los plugins no contienen layouts ni vistas propias en estos callbacks. Para permisos, `Plugin` devuelve `PluginDialogSpec` y `PluginDialogHost` (Compose) se encarga de mostrar el diálogo y lanzar los launchers.

### 5.5 Ciclo de vida, efectos y limpieza

#### `DisposableEffect`

Se usa para registrar recursos que deben liberarse al salir de la composición o cambiar de clave:

| Archivo | Recurso registrado | Limpieza en `onDispose` |
|---|---|---|
| [KdeConnectApp.kt](../src/main/java/org/kde/kdeconnect/ui/compose/KdeConnectApp.kt) | `onBackStackAvailable(backStack)` sobre `rememberNavBackStack(initialDestination)` | `onBackStackAvailable(null)` |
| [KdeTheme.kt](../src/main/java/org/kde/kdeconnect/ui/compose/KdeTheme.kt) | Listener de `DefaultPreferences` para `KEY_APP_THEME` | `unregisterOnSharedPreferenceChangeListener` |
| [DeviceRoute.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/device/DeviceRoute.kt) | `PairingCallback` y `PluginsChangedListener` | `removePairingCallback`, `removePluginsChangedListener`, reset de refresco, `mainHandler.removeCallbacksAndMessages(null)` |
| [PairingRoute.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/pairing/PairingRoute.kt) | Callback `"PairingRoute"`, `LifecycleEventObserver`, `Observer<Boolean>` de `BackgroundService.instance?.isConnectedToNonCellularNetwork` | `removeDeviceListChangedCallback`, `removeObserver` de lifecycle y LiveData, limpieza del `Handler` |
| [PluginSettingsRoute.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/pluginsettings/PluginSettingsRoute.kt) | `PluginsChangedListener` | `removePluginsChangedListener`, limpieza del `Handler` |
| [SettingsRoute.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/settings/SettingsRoute.kt) | Listener de preferencias (nombre, tema, bluetooth) | `unregisterOnSharedPreferenceChangeListener` |
| [MprisNowPlayingScreen.kt](../src/main/java/org/kde/kdeconnect/plugins/mpris/MprisNowPlayingScreen.kt) | Handlers de `MprisPlugin` + `Handler` principal | `removePlayerListUpdatedHandler`, `removePlayerStatusUpdatedHandler`, `removeCallbacksAndMessages` |
| [SystemVolumeScreen.kt](../src/main/java/org/kde/kdeconnect/plugins/systemvolume/SystemVolumeScreen.kt) | `SinkListener`, listeners de cada `Sink` | `removeSinkListener`, `removeListener`, `removeCallbacksAndMessages` |
| [RunCommandScreen.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandScreen.kt) | `CommandsChangedCallback` | `removeCommandsUpdatedCallback` |
| [MousePadActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/MousePadActivity.kt) | Referencias a `FocusRequester` y `SoftwareKeyboardController` | Limpia referencias de la Activity si son las vigentes |
| [EasterEggScreen.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/easteregg/EasterEggScreen.kt) | Listener del acelerómetro + observer de lifecycle | `removeObserver` y `unregisterListener` |
| [PreferencesState.kt](../src/main/java/org/kde/kdeconnect/ui/compose/preferences/PreferencesState.kt) | Listener de preferencias para `rememberPreferencesVersion` | `unregisterOnSharedPreferenceChangeListener` |

Patrón recomendado en el proyecto:

```kotlin
DisposableEffect(device) {
    val callback = KdeConnect.DeviceListChangedCallback { /* ... */ }
    KdeConnect.getInstance().addDeviceListChangedCallback("MiPantalla", callback)
    onDispose {
        KdeConnect.getInstance().removeDeviceListChangedCallback("MiPantalla")
    }
}
```

#### `LaunchedEffect`

Usos representativos:
- `DeviceRoute`: `LaunchedEffect(deviceId) { onNavigateToOverview() }` si el dispositivo no existe; `LaunchedEffect(device, refreshKey) { device.hidePairingNotification() }`.
- `DeviceRoute`: `viewModel.setRefreshing(true); delay(1500); viewModel.setRefreshing(false)` se lanza con `rememberCoroutineScope().launch`, no con `LaunchedEffect`.
- `PairingRoute`: `LaunchedEffect(permissionsVersion) { updatePermissionsState(...); updateDevicesState(...) }`.
- `CustomDevicesRoute`: `LaunchedEffect(Unit) { viewModel.uiEvents.collect { ... } }` para snackbars de undo.
- `PluginSettingsRoute`: `LaunchedEffect(deviceId) { onFinish() }` si el dispositivo desaparece.
- `FindMyPhonePluginSettingsScreen`: `LaunchedEffect(Unit)` y `LifecycleEventEffect(ON_RESUME)` para desactivar linterna si falta permiso de cámara.
- `NotificationsPluginSettingsScreen`: `LaunchedEffect(Unit) { allApps = withContext(Dispatchers.IO) { loadInstalledApps(...) } }`.
- `LicensesScreen`: carga `R.raw.license` en `Dispatchers.IO` con `LaunchedEffect(resources)` y recolecta `LicensesEvent` con `LaunchedEffect(Unit)`.
- `MprisNowPlayingScreen`: `LaunchedEffect(targetPlayer)` notifica el cambio de reproductor; `LaunchedEffect(targetPlayerName, refreshState)` actualiza el tick de posición cada segundo; `LaunchedEffect(refreshKey, displayPlayer.volume)` sincroniza el slider.
- `SystemVolumeScreen`: `LaunchedEffect(unusedRefresh, dragging, sink.volume)` sincroniza el slider.
- `RunCommandScreen`: `LaunchedEffect(commandRunning)` muestra el botón de stop tras 1s y `LaunchedEffect(outputList.size)` auto-scrollea la salida.
- `EasterEggScreen`: `LaunchedEffect(Unit)` ajusta el estilo de barras con `enableEdgeToEdge` y `SystemBarStyle.dark`.
- `ComposeSendActivity`: `LaunchedEffect(Unit) { focusRequester.requestFocus() }`.

#### `LifecycleEventEffect`

- `KdeConnectApp`: `LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onStart() }`.
- `MprisNowPlayingScreen`: `LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { plugin.isControlActivityVisible = true }` y `ON_PAUSE` a `false`.
- `FindMyPhonePluginSettingsScreen`: `LifecycleEventEffect(Lifecycle.Event.ON_RESUME)` resincroniza el flag de linterna si se revocó el permiso de cámara.

`PairingRoute` y `EasterEggScreen` usan `LifecycleEventObserver` manual registrado en `DisposableEffect` porque necesitan lógica adicional por evento (observar/desobservar `LiveData` en `ON_START`/`ON_STOP` en `PairingRoute`, o registrar/desregistrar el sensor en `ON_RESUME`/`ON_PAUSE` en `EasterEggScreen`).

#### Limpieza fuera de Compose

- `MainViewModel.onCleared()` libera listener, callback y `Handler`.
- `MainActivity` no anula `backStack` explícitamente en `onDestroy`; lo hace `KdeConnectApp` en `DisposableEffect.onDispose` con `onBackStackAvailable(null)`.
- Actividades con lógica clásica mantienen su limpieza en callbacks de Activity:
  - `ShareActivity.onStart()` registra `"ShareActivity"` y `onStop()` lo elimina.
  - `SendKeystrokesToHostActivity.onStart()` registra `"SendKeystrokesToHostActivity"` y `onStop()` lo elimina.
  - `MousePadActivity` registra listeners de sensores/preferencias en `onCreate`/`onResume` y los libera en `onPause`/`onStop`/`onDestroy`.
  - `PresenterActivity.onDestroy()` desregistra preferencias y libera `MediaSessionCompat`.
  - `FindMyPhoneActivity.onStart()` inicia reproducción/flash y `onStop()` los detiene.
  - `DigitizerActivity.onStart()` inicia sesión de dibujo y `onStop()` la termina.
- `MainActivity` lanza `requestUpfrontPermissionsIfNeeded` solo si `savedInstanceState == null`, evitando relanzar el diálogo de permisos en cada recreación.

### 5.6 Estado local de pantallas sin ViewModel

`SettingsRoute`, `PluginSettingsRoute`, `TrustedNetworksScreen`, `AboutRoute`, las pantallas de ajustes de plugins y las actividades de plugins gestionan su estado con:
- `remember` / `mutableStateOf` / `rememberSaveable` (p. ej. `showRenameDialog`, `showThemeDialog`, `showBluetoothPermissionDialog`, `selectionMode` en SFTP, `query` en notificaciones).
- Listeners de `SharedPreferences` registrados en `DisposableEffect` (como `SettingsRoute`) o mediante `rememberPreferencesVersion`.
- Llamadas directas a `plugin.preferences.edit { ... }` con `androidx.core.content.edit`.

Esto implica que la fuente de verdad de los ajustes suele ser el `SharedPreferences` del plugin, no el ViewModel; `KdeTheme` y las pantallas observan cambios mediante listeners.

---

## 6. Tema

### 6.1 `KdeTheme`

[KdeTheme.kt](../src/main/java/org/kde/kdeconnect/ui/compose/KdeTheme.kt):

```kotlin
@Composable
fun KdeTheme(context: Context = LocalContext.current, content: @Composable () -> Unit) {
    val preferences = remember(context) { DefaultPreferences.get(context) }
    var themePreference by remember(preferences) {
        mutableStateOf(
            preferences.getString(ThemeUtil.KEY_APP_THEME, ThemeUtil.DEFAULT_MODE)
                ?: ThemeUtil.DEFAULT_MODE
        )
    }
    // Listener en DisposableEffect -> actualiza themePreference en vivo
    // ...
    val darkTheme = when (themePreference) {
        ThemeUtil.LIGHT_MODE -> false
        ThemeUtil.DARK_MODE, ThemeUtil.BLACK_MODE -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) darkColorScheme() else lightColorScheme()
    }.let { scheme ->
        if (themePreference == ThemeUtil.BLACK_MODE) {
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
- **Modos** definidos en [ThemeUtil.kt](../src/main/java/org/kde/kdeconnect/ui/ThemeUtil.kt):
  | Constante | Valor | Comportamiento |
  |---|---|---|
  | `KEY_APP_THEME` | `"theme_pref"` | Clave en `DefaultPreferences` |
  | `LIGHT_MODE` | `"light"` | Fuerza tema claro |
  | `DARK_MODE` | `"dark"` | Fuerza tema oscuro |
  | `DEFAULT_MODE` | `"default"` | Sigue el sistema (`isSystemInDarkTheme()`); en API < 28 la etiqueta de UI es "Set by Battery Saver", en API >= 28 "System Default" |
  | `BLACK_MODE` | `"black"` | Tema oscuro + `background` y `surface` en `Color.Black` |
- **Colores dinámicos**: en Android 12+ (`Build.VERSION_CODES.S`) usa `dynamicDarkColorScheme(context)` / `dynamicLightColorScheme(context)`; en versiones anteriores usa los esquemas Material 3 por defecto (`darkColorScheme()` / `lightColorScheme()`).
- No define tipografía ni `Shapes` personalizados: usa los valores por defecto de `MaterialTheme` de Material 3.
- **Actualización en vivo**: el listener de `DefaultPreferences` escucha `KEY_APP_THEME` (o `key == null`) y actualiza el estado; al cambiar el tema en `SettingsRoute` se recompone toda la jerarquía envuelta por `KdeTheme`.
- **Barras del sistema**: no pinta colores de barra en `KdeTheme`; solo ajusta la apariencia de los iconos (`isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars` como `!darkTheme`). Las barras transparentes vienen de `enableEdgeToEdge()` y de `styles.xml`.
- El selector de tema está en [SettingsRoute.kt](../src/main/java/org/kde/kdeconnect/ui/compose/screen/settings/SettingsRoute.kt): muestra `AlertDialog` con `RadioButton` usando `R.array.theme_list_v28` en API >= P o `R.array.theme_list` en anteriores, y valores `R.array.theme_list_values` (`default`, `light`, `dark`, `black`). Al seleccionar escribe `ThemeUtil.KEY_APP_THEME` en `DefaultPreferences`.

### 6.2 Edge-to-edge e insets

- `ComposeActivity.onCreate` llama a `enableEdgeToEdge()` antes de `super.onCreate`.
- Los composables usan `Scaffold` (que aporta padding de insets) y utilidades propias:
  - `safeDrawingBottomPadding()` en [Window.kt](../src/main/java/org/kde/kdeconnect/extensions/Window.kt), usada en `PairingScreen`, `ShareScreen`, `PluginsScreen` y `AboutScreen`.
  - `Modifier.safeDrawingPadding()` en `ComposeSendActivity`, `PresenterActivity` y `RunCommandScreen`.
  - `WindowInsets.ime.getBottom(LocalDensity.current)` en `MousePadActivity` para detectar el teclado.
- `EasterEggScreen` configura `ComponentActivity.enableEdgeToEdge(statusBarStyle = ..., navigationBarStyle = ...)` con `SystemBarStyle.dark` para su fondo oscuro.
- `DigitizerActivity` usa `WindowCompat`/`WindowInsetsControllerCompat` para ocultar y mostrar barras en modo pantalla completa.
- `MousePadActivity` usa `decorView.systemUiVisibility` (API antigua) para modo inmersivo.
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
- [consts.xml](../src/main/res/values/consts.xml) define `plugins_columns = 2` (3 en `values-land` y `values-w820dp`), consumido por `PluginsScreen` vía `LocalResources.current.getInteger(R.integer.plugins_columns)`.
- [dimens.xml](../src/main/res/values/dimens.xml) define `key_height = 48dip` para el XML del teclado IME.

### 6.4 Componentes reutilizables y previews

- `KdeTopAppBar` ([KdeTopAppBar.kt](../src/main/java/org/kde/kdeconnect/ui/compose/KdeTopAppBar.kt)): `TopAppBar` con título/subtítulo, icono de navegación y `actions`.
- `KdeOverflowMenu` y `KdeDropdownMenuItem` ([Menus.kt](../src/main/java/org/kde/kdeconnect/ui/compose/Menus.kt)): menú de tres puntos con valores visuales que imitan el antiguo menú AppCompat (ancho mínimo 196dp).
- `KdeCard`, `KdeBodySmallText`/`KdeBodyMediumText`/`KdeBodyLargeText`/`KdeTitleMediumText`, `SectionHeader`, `DeviceDisconnectedOverlay`, `PluginDialogHost`.
- Preferencias Compose en [Preferences.kt](../src/main/java/org/kde/kdeconnect/ui/compose/preferences/Preferences.kt): `PreferenceCategory`, `LongSummaryPreferenceCategory`, `PreferenceRow`, `SwitchPreferenceRow`, `ListPreferenceRow`, `SliderPreferenceRow`, `EditTextPreferenceRow`.
- Anotaciones de preview: `KdeThemePreviews` (4 modos: portrait/landscape x light/dark) y `KdePortraitThemePreviews` en [KdePreviews.kt](../src/main/java/org/kde/kdeconnect/ui/compose/components/KdePreviews.kt). Las previews suelen envolver el contenido en `KdeTheme(context = LocalContext.current)`.

---

## 7. Flujo de actividades y pantallas Compose independientes

### 7.1 Por qué hay actividades separadas

Aunque la UI sea Compose, se mantienen activities independientes para:
1. **Puntos de entrada del manifest**: share targets (`ShareActivity`, `SendKeystrokesToHostActivity`), deep links (`RunCommandUrlActivity`), configuración de widget (`RunCommandWidgetConfigActivity`), pantalla de notificación de Find My Phone (`FindMyPhoneActivity`).
2. **Requisitos de ventana/ciclo de vida**: lock screen y `setTurnScreenOn` (`FindMyPhoneActivity`), ventana translúcida/invisible (`ClipboardFloatingActivity`), selector de ficheros sin UI (`SendFileActivity`), pantalla completa/inmersiva (`DigitizerActivity`, `MousePadActivity`), teclado/IME y sensores.
3. **Herramientas de plugin lanzadas desde botones/menús del dispositivo**: `MprisActivity`, `MousePadActivity`, `BigscreenActivity`, `ComposeSendActivity`, `DigitizerActivity`, `PresenterActivity`, `RunCommandActivity`.
4. **Evitar acoplar todo al flujo principal** y permitir lanzar utilidades concretas con `Intent` y `EXTRA_DEVICE_ID` sin convertirlas en destinos de Navigation 3.
5. **Ajustes/gestión**: `PluginSettingsActivity`, `CustomDevicesActivity`, `TrustedNetworksActivity`, y las pantallas about/licencias/easter egg.

Todas las que son pantallas de usuario usan Compose; las excepciones sin UI Compose son `ClipboardFloatingActivity` y `SendFileActivity`.

### 7.2 Inventario de actividades

| Actividad | Base | UI / pantalla Compose | Contrato / comportamiento | Motivo de separación |
|---|---|---|---|---|
| [MainActivity.kt](../src/main/java/org/kde/kdeconnect/ui/MainActivity.kt) | `ComposeActivity` | `KdeConnectApp` (`NavDisplay` de Navigation 3) | Launcher; `singleTop`; extras `deviceId`, `pair_req_status`, `forceOverview`; `onNewIntent` | Contenedor principal |
| [PluginSettingsActivity.kt](../src/main/java/org/kde/kdeconnect/ui/PluginSettingsActivity.kt) | `ComposeActivity` | `PluginSettingsRoute` | Requiere `EXTRA_DEVICE_ID` (lanza `RuntimeException` si falta); `EXTRA_PLUGIN_KEY` opcional; `createIntent(context, deviceId, pluginKey)`; `onFinish = finish()` | Lanzada desde `DeviceRoute`, ajustes de plugins, IME remoto y actividades de plugin; padre `MainActivity` |
| [CustomDevicesActivity.kt](../src/main/java/org/kde/kdeconnect/ui/CustomDevicesActivity.kt) | `ComposeActivity` | `CustomDevicesRoute` (envuelto en `KdeTheme` manual) | Lista de hosts en `${packageName}_preferences` (clave `device_list_preference`, separador `,`); `getCustomDeviceList(context)`; `ViewModel` + `SavedStateHandle` | Lanzada desde settings/pairing; comparte formato de preferencias con el ViewModel |
| [TrustedNetworksActivity.kt](../src/main/java/org/kde/kdeconnect/ui/TrustedNetworksActivity.kt) | `ComposeActivity` | `TrustedNetworksScreen` | Edita `TrustedNetworkHelper` (`trustedNetworks`, `allNetworksAllowed`); solicita permiso de ubicación | Lanzada desde settings/pairing |
| [LicensesActivity.kt](../src/main/java/org/kde/kdeconnect/ui/about/LicensesActivity.kt) | `ComposeActivity` | `LicensesScreen` (envuelto en `KdeTheme` manual) | Carga `R.raw.license`; eventos `ScrollToTop`/`ScrollToBottom` mediante `MutableSharedFlow` | Enlazada desde `AboutRoute` |
| [EasterEggActivity.kt](../src/main/java/org/kde/kdeconnect/ui/about/EasterEggActivity.kt) | `ComposeActivity` | `EasterEggScreen` (envuelto en `KdeTheme` manual) | Bloquea orientación (`SCREEN_ORIENTATION_NOSENSOR`); acelerómetro; gesto long-press | Enlazada desde `AboutRoute`; comportamiento de ventana propio |
| [ShareActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/share/ShareActivity.kt) | `ComposeActivity` | `ShareScreen` | `ACTION_SEND` / `ACTION_SEND_MULTIPLE`; `EXTRA_DEVICE_ID` o `EXTRA_SHORTCUT_ID`; si no hay dispositivo muestra lista; guarda URLs no alcanzables en `DefaultPreferences` | Share target externo y chooser target |
| [SendFileActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/share/SendFileActivity.kt) | `ComponentActivity` | Ninguna (headless) | Requiere `EXTRA_DEVICE_ID`; lanza `ACTION_GET_CONTENT` con `EXTRA_ALLOW_MULTIPLE`; envía con `SharePlugin.sendFiles` | Se usa desde notificación/UI; mantiene permisos URI hasta terminar el envío |
| [ClipboardFloatingActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/clipboard/ClipboardFloatingActivity.kt) | `ComponentActivity` | Ninguna (invisible, tema `Theme.Transparent`) | En `onWindowFocusChanged` llama a `ClipboardListener.onClipboardChanged()`, muestra toast opcional y `finish()` | Acceso al portapapeles en Android 10+ desde foreground notification/QS tile |
| [MprisActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mpris/MprisActivity.kt) | `ComposeActivity` | `MprisNowPlayingScreen` + `SystemVolumeScreen` en pestañas | Requiere `EXTRA_DEVICE_ID`; `EXTRA_PLAYER` opcional; teclas de volumen; `singleTop` | Control multimedia de plugin; lanzada desde botón, notificación o media session |
| [MousePadActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/MousePadActivity.kt) | `ComposeActivity` | UI Compose propia + `KeyCaptureField` | Requiere `EXTRA_DEVICE_ID`; gestos táctiles (`GestureDetector`, `MousePadGestureDetector`), giroscopio, inmersivo, teclado; `singleTop` | Entrada de puntero/teclado de plugin y sensores |
| [BigscreenActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/BigscreenActivity.kt) | `ComposeActivity` | Rejilla `RemoteRow`/`RemoteButton` | Requiere `EXTRA_DEVICE_ID`; controles TV, reconocimiento de voz opcional, permiso micrófono; `configChanges` | Mando remoto para TV; lanzada desde `MousePadPlugin` |
| [ComposeSendActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/ComposeSendActivity.kt) | `ComposeActivity` | `ComposeSendScreen` (`KdeTheme` manual, `safeDrawingPadding`) | Requiere `EXTRA_DEVICE_ID`; caché de texto en `DefaultPreferences` en `onStop()`; `KdeTextField` | Pantalla de composición lanzada desde `MousePadActivity` |
| [SendKeystrokesToHostActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/mousepad/SendKeystrokesToHostActivity.kt) | `ComposeActivity` | UI Compose propia | Share target `ACTION_SEND` `text/x-keystrokes`; selección de dispositivo; autoenvío si texto seguro (`0-9`, <=8) y un solo dispositivo; callback en `onStart`/`onStop` | Integración con apps externas |
| [DigitizerActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/digitizer/DigitizerActivity.kt) | `ComposeActivity` | `DrawingPad` (Canvas) + controles Compose | Requiere `EXTRA_DEVICE_ID`; sesión de dibujo; pantalla completa con `WindowInsetsControllerCompat`; `OnBackPressedCallback` para salir de fullscreen; `singleTop` | Tableta digitalizadora con entrada de lápiz/dedo |
| [PresenterActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/presenter/PresenterActivity.kt) | `ComposeActivity` | `PresenterScreen` (`KdeTheme` manual, `safeDrawingPadding`) | Requiere `EXTRA_DEVICE_ID`; `MediaSessionCompat`, volumen, giroscopio, temporizador/zoom; `configChanges` | Mando de presentaciones con sensores y teclas de volumen |
| [FindMyPhoneActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/findmyphone/FindMyPhoneActivity.kt) | `ComposeActivity` | Botón gigante "encontrado" | Requiere `EXTRA_DEVICE_ID`; `singleInstance`, `excludeFromRecents`; `setShowWhenLocked`/`setTurnScreenOn`/`FLAG_KEEP_SCREEN_ON`; inicia/para sonido y flash en `onStart`/`onStop` | Debe mostrarse sobre bloqueo y sonar |
| [RunCommandActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandActivity.kt) | `ComposeActivity` | `RunCommandScreen` (`KdeTheme` manual) | Requiere `EXTRA_DEVICE_ID`; lista de comandos, salida, copiar URL, añadir a home screen con `ShortcutManagerCompat` | Ejecución de comandos remotos de plugin |
| [RunCommandUrlActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandUrlActivity.kt) | `ComposeActivity` | Solo pantalla de error con `setComposeContent` | Exportada; `ACTION_VIEW`/`NDEF_DISCOVERED` para `kdeconnect://runcommand/...`; ejecuta y termina | Deep link/shortcut/NFC |
| [RunCommandWidgetConfigActivity.kt](../src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandWidgetConfigActivity.kt) | `ComposeActivity` | Selector de dispositivo con `KdeCard` | Recibe `EXTRA_APPWIDGET_ID`; guarda deviceId en `SharedPreferences` `"org.kde.kdeconnect_tp.WidgetProvider"`; actualiza widget; `singleTask`, `noHistory`, `excludeFromRecents` | Actividad de configuración obligatoria de `AppWidget` |

### 7.3 Detalles de algunas actividades independientes

- **`PluginSettingsActivity`**: además de `EXTRA_DEVICE_ID`, acepta `EXTRA_PLUGIN_KEY` para abrir directamente un plugin. En `onCreate` intenta validar el plugin guardado con `KdeConnect.getInstance().getDevice(settingsDeviceId)?.getPluginIncludingWithoutPermissions(savedOpenPluginKey)` antes de pasar `initialPluginKey` a `PluginSettingsRoute`; `PluginSettingsRoute` muestra lista o detalle y guarda `selectedPluginKey` con `rememberSaveable`.
- **`ShareActivity`**: el estado `isRefreshing`, `uiDevices` e `intentHasUrl` son propiedades `mutableStateOf` de la Activity (no ViewModel). `onStart` decide si compartir directo (`EXTRA_DEVICE_ID`/`EXTRA_SHORTCUT_ID`) o registrar el callback de lista y refrescar. `shareStarted` se guarda en `onSaveInstanceState` para evitar doble compartido.
- **`MprisActivity`**: `MprisNowPlayingScreen` registra handlers de actualización del plugin y usa `LifecycleEventEffect` para marcar `isControlActivityVisible`; `SystemVolumeScreen` escucha `SystemVolumePlugin`. Ambos dependen de que `plugin.device` esté cargado al crear la Activity (`?: return finish()`).
- **`MousePadActivity`**: combina Compose (`Scaffold`, botones) con `pointerInteropFilter` sobre `Box`, `GestureDetector` clásico y `KeyCaptureField` invisible; los listeners de preferencias y sensores se liberan en `onDestroy`/`onPause`/`onStop`.
- **`BigscreenActivity`**: `speechResultLauncher` registrado en Activity; `rememberLauncherForActivityResult` para permiso de micrófono dentro del contenido Compose; `SpeechRecognizer.isRecognitionAvailable(context)` decide si mostrar el botón de micrófono.
- **`FindMyPhoneActivity`**: si falta `EXTRA_DEVICE_ID` termina; en `onStart`/`onStop` obtiene `FindMyPhonePlugin` y controla reproducción/flash.
- **`RunCommandActivity`**: usa `mutableStateListOf<CommandInfo>()` para la lista de comandos y `LocalClipboard` para copiar la URL; `ShortcutManagerCompat.isRequestPinShortcutSupported(this)` decide si habilita "add to home screen".
- **`RunCommandUrlActivity`**: si el intent no tiene acción no hace nada; si falla la validación, `error(@StringRes)` monta `setComposeContent` con el mensaje.

### 7.4 Activities que no son pantallas Compose

- `SendFileActivity`: no llama a `setContent`; lanza el selector de ficheros y termina. Se mantiene porque el resultado de `ACTION_GET_CONTENT` y los permisos URI están ligados a su ciclo de vida.
- `ClipboardFloatingActivity`: no llama a `setContent`; su única finalidad es recibir foco para leer el portapapeles y cerrarse. Su tema es `Theme.Transparent` y se excluye de recientes.

---

## 8. Inyección de dependencias y acceso a singletons

### 8.1 Sin framework DI

No hay dependencias de Hilt/Koin/Dagger en `build.gradle.kts` ni en el código. El patrón es **service locator manual**:
- `KdeConnect.getInstance()` → instancia de `Application`.
- `BackgroundService.instance` / `BackgroundService.ForceRefreshConnections(context)`.
- `PluginFactory` (objeto singleton inicializado en `KdeConnect.onCreate`).
- `DefaultPreferences.get(context)` para el archivo de preferencias global.
- `KdeConnect.getInstance().getDevice(id)` y `getDevicePlugin<T>(id)` para resolver dispositivos/plugins.

### 8.2 `KdeConnect : Application`

[KdeConnect.kt](../src/main/java/org/kde/kdeconnect/KdeConnect.kt):
- Guarda `_instance` y lo expone con `getInstance()`.
- `val devices: ConcurrentHashMap<String, Device>` es la fuente compartida de dispositivos activos y recordados.
- En `onCreate()`:
  - Inicializa logging SLF4J, `DeviceHelper.initializeDeviceId`, `RsaHelper.initialiseRsaKeys`, `SslHelper.initialiseCertificate`, `PluginFactory.initPluginInfo(this)`, `NotificationHelper.initializeChannels`, `LifecycleHelper.initializeObserver` y carga dispositivos recordados desde `TrustedDevices`.
  - Configura `StrictMode` en debug.
- `loadRememberedDevicesFromSettings()` crea instancias `Device(context, deviceId)` para dispositivos confiables y las añade a `devices`.
- `connectionListener: BaseLinkProvider.ConnectionReceiver` recibe conexiones/pérdidas de enlaces desde `BackgroundService`/link providers y crea/actualiza `Device` en `devices`.
- `DeviceListChangedCallback` es el mecanismo de notificación a la UI y servicios.
- `reloadAllDevicePlugins()` recorre `devices.values` en `Dispatchers.IO` y llama a `reloadPluginsFromSettings()`.
- `scheduleForDeletion(device)` elimina dispositivos no emparejados y no alcanzables tras 1 segundo en segundo plano.

### 8.3 `PluginFactory` y descubrimiento KSP

[PluginFactory.kt](../src/main/java/org/kde/kdeconnect/plugins/PluginFactory.kt):
- `annotation class LoadablePlugin`; los plugins se anotan con `@PluginFactory.LoadablePlugin`/`@LoadablePlugin`.
- KSP genera `com.albertvaka.classindexksp.LoadablePlugin` (configurado en `build.gradle.kts` con `ksp { arg("com.albertvaka.classindexksp.annotations", "org.kde.kdeconnect.plugins.PluginFactory.LoadablePlugin") }`).
- `initPluginInfo(context)` instancia una vez cada plugin de la lista generada, ejecuta `setContext(context, null)` y construye un mapa `pluginKey -> PluginInfo` con metadatos (`displayName`, `description`, `isEnabledByDefault`, `hasSettings`, `supportedPacketTypes`, `outgoingPacketTypes`, `instantiableClass`, etc.).
- `instantiatePluginForDevice(context, pluginKey, device)` crea una instancia nueva con `setContext(context, device)`.
- `pluginsForCapabilities(incoming, outgoing)` decide qué plugins son compatibles con las capacidades del dispositivo.
- `PluginFactory.getPluginInfo(key)` y `sortPluginList(...)` se usan directamente en la UI (`PluginSettingsRoute` lista plugins ordenados por `displayName`, `DeviceRoute`/`PluginsScreen` muestran metadatos).
- La UI nunca instancia plugins directamente: usa `Device.loadedPlugins` o `Device.getPlugin(...)`; las previews de Compose sí usan `Plugin().also { it.setContext(...) }` para fines de preview.

### 8.4 `Device`, `Plugin` y ámbitos de preferencias

[Device.kt](../src/main/java/org/kde/kdeconnect/Device.kt):
- Un `Device` agrupa `DeviceInfo`, enlaces (`links`), `PairingHandler`, plugins y flujos observables `nameFlow` e `isReachableFlow`.
- `supportedPlugins` se actualiza según capacidades; `loadedPlugins`, `pluginsWithoutPermissions` y `pluginsWithoutOptionalPermissions` determinan lo que la UI muestra como botones, ajustes y avisos de permisos.
- `reloadPluginsFromSettings()` (en `@WorkerThread`, `@Synchronized`) decide si un plugin se instancia según estado de emparejamiento, alcance, permisos, enabled/disabled (`TrustedDevices.getDeviceSettings(context, deviceId)`) y `keepAliveWhenUnreachable`; al final llama a `onPluginsChanged()`.
- Métodos expuestos a UI/actividades: `requestPairing()`, `acceptPairing()`, `cancelPairing()`, `unpair()`, `addPairingCallback`, `addPluginsChangedListener`, `getPlugin<T>()`, `getPluginIncludingWithoutPermissions(key)`, `setPluginEnabled`, `isPluginEnabled`, `reloadPluginsFromSettings`, `launchBackgroundReloadPluginsFromSettings`, `canSendPacketType`.

[Plugin.kt](../src/main/java/org/kde/kdeconnect/plugins/Plugin.kt):
- `pluginKey = getPluginKey(javaClass)` (nombre simple de la clase).
- `setContext(context, device)` asigna `device`, `preferences` y contexto; `preferences` se elige según `settingsScope`:
  - `APP_WIDE` (obsoleto para nuevos): `DefaultPreferences.get(context)` (`${packageName}_preferences`).
  - `PER_PLUGIN` (por defecto): `"${pluginKey}_preferences"`.
  - `PER_DEVICE`: `"${device.deviceId}_${pluginKey}_preferences"`.
- `hasSettings` indica si `PluginSettingsRoute` debe abrir detalle; `settingsScope` debe coincidir con las claves que usa la pantalla Compose del plugin.
- El ciclo de vida `onCreate`/`onDestroy` lo llama `Device` al cargar/descargar plugins, no la UI. Las pantallas no deben asumir que el constructor del plugin inicializa recursos.

### 8.5 `DefaultPreferences` y otros `SharedPreferences`

[DefaultPreferences.kt](../src/main/java/org/kde/kdeconnect/helpers/DefaultPreferences.kt):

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
| `${packageName}_preferences` (`DefaultPreferences`) | Tema (`theme_pref`), nombre de dispositivo, bluetooth, trusted networks, share destination, caché de `ComposeSend`, flags de notificación, etc. | `KdeTheme`, `SettingsRoute`, `MainViewModel`, `ShareDestination`, `TrustedNetworkHelper`, plugins `APP_WIDE` |
| `stored_menu_selection` | `selected_device` | `MainViewModel` / `MainActivity` |
| `permission_prefs` | Booleanos de permisos ya solicitados (`POST_NOTIFICATIONS`, `ACCESS_LOCAL_NETWORK`) | `PairingRoute` |
| `trusted_devices` | Lista de IDs de dispositivos confiables | `TrustedDevices` / `KdeConnect` |
| `"${deviceId}"` (por dispositivo) | Ajustes de plugins enabled/disabled y configuración de plugins `PER_DEVICE` | `TrustedDevices.getDeviceSettings`, `Device` |
| `"${pluginKey}_preferences"` / `"${deviceId}_${pluginKey}_preferences"` | Ajustes por plugin o por plugin+dispositivo | `Plugin.preferences` |
| `"org.kde.kdeconnect_tp.WidgetProvider"` | `appwidget_<id>` -> deviceId | `RunCommandWidgetConfigActivity`, `RunCommandWidgetProvider`, `RunCommandWidgetDataProvider` |

La UI observa preferencias de dos formas:
1. Listener manual en `DisposableEffect` (`KdeTheme`, `SettingsRoute`) para actualizar estado concreto.
2. `rememberPreferencesVersion` + `rememberXPreference` para recomponer al cambiar cualquier clave del archivo y leer el valor actual.

### 8.6 `BackgroundService`

[BackgroundService.kt](../src/main/java/org/kde/kdeconnect/BackgroundService.kt):
- Servicio en primer plano (`foregroundServiceType="connectedDevice"` en manifest) que mantiene la app viva, registra `LanLinkProvider` y `BluetoothLinkProvider`, escucha cambios de red y actualiza la notificación persistente.
- Mantiene `instance` estático y `isConnectedToNonCellularNetwork: LiveData<Boolean>`.
- `ForceRefreshConnections(context)` se llama desde `MainViewModel`, `MainActivity`, `PairingRoute`, `SettingsRoute` y actividades para forzar redescubrimiento.
- La notificación persistente tiene acciones que lanzan `ClipboardFloatingActivity`, `SendFileActivity` y `RunCommandActivity`, además del intent a `MainActivity`.
- `PairingRoute` observa `isConnectedToNonCellularNetwork` (LiveData antigua, no Flow) para actualizar `isWifiAvailable`.

### 8.7 Cómo se comparte estado entre pantallas y plugins

- **En memoria**: `KdeConnect.devices` y `Device.loadedPlugins` son compartidos por todas las actividades; un mismo `Device`/`Plugin` es usado por `MainActivity`, `PluginSettingsActivity`, actividades de plugins y servicios.
- **Preferencias**: la configuración de tema, dispositivo, plugin y share destination vive en `SharedPreferences`; los cambios se propagan por listeners o por relectura al recomponer.
- **Flujos**: `Device.nameFlow`/`isReachableFlow` y los `StateFlow` de ViewModels actualizan la UI activa; `KdeConnect`/`Device` notifican mediante callbacks a los componentes registrados.
- **Eventos de plugin**: cada plugin define sus propios puntos de observación (`MprisPlugin` handlers, `SystemVolumePlugin` listeners, `RunCommandPlugin` callbacks, `PluginDialogSpec` para permisos). Las pantallas Compose se suscriben en `DisposableEffect`/`LaunchedEffect`.
- **Contexto**: las pantallas usan `LocalContext.current`/`this` para lanzar intents y obtener preferencias; los callbacks de larga duración se registran con claves y se eliminan en `onDispose` para evitar fugas de Activity/Composable.

---

## 9. Frontera de migración y guardrails

### 9.1 Qué XML queda y por qué

| Recurso XML | Ubicación | Uso real | Motivo de permanencia |
|---|---|---|---|
| `widget_remotecommandplugin.xml` | [layout/widget_remotecommandplugin.xml](../src/main/res/layout/widget_remotecommandplugin.xml) | `RemoteViews(BuildConfig.APPLICATION_ID, R.layout.widget_remotecommandplugin)` en `RunCommandWidgetProvider` | Los widgets de app usan `RemoteViews`; no se puede incrustar Compose directamente en un widget |
| `list_item_entry.xml` | [layout/list_item_entry.xml](../src/main/res/layout/list_item_entry.xml) | `RemoteViews(context.packageName, R.layout.list_item_entry)` en `RunCommandWidgetDataProvider` | Fila de lista del `RemoteViewsService`/`RemoteViewsFactory` del widget |
| `remotecommandplugin_widget.xml` | [xml/remotecommandplugin_widget.xml](../src/main/res/xml/remotecommandplugin_widget.xml) | `android.appwidget.provider` metadata en manifest | Metadatos de plataforma del widget |
| `remotekeyboardplugin_keyboard.xml` | [xml/remotekeyboardplugin_keyboard.xml](../src/main/res/xml/remotekeyboardplugin_keyboard.xml) | `Keyboard(this, R.xml.remotekeyboardplugin_keyboard)` en `RemoteKeyboardService` | Layout XML del teclado del `InputMethodService` con `KeyboardView`; es un servicio de sistema, no una pantalla Compose |
| `remotekeyboardplugin_method.xml` | [xml/remotekeyboardplugin_method.xml](../src/main/res/xml/remotekeyboardplugin_method.xml) | `android.view.im` metadata del servicio IME | Configuración de plataforma del método de entrada |
| `mouse_receiver_service.xml` / `xml-v34/mouse_receiver_service.xml` | [xml/mouse_receiver_service.xml](../src/main/res/xml/mouse_receiver_service.xml), [xml-v34/mouse_receiver_service.xml](../src/main/res/xml-v34/mouse_receiver_service.xml) | Configuración de `KdeConnectAccessibilityService` | Metadatos de accesibilidad; la variante v34 añade `flagInputMethodEditor` |
| `shortcuts.xml` | [xml/shortcuts.xml](../src/main/res/xml/shortcuts.xml) | Meta-data `android.app.shortcuts` en `MainActivity` | Share target del launcher hacia `ShareActivity` |
| `network_security_config.xml` | [xml/network_security_config.xml](../src/main/res/xml/network_security_config.xml) | `android:networkSecurityConfig` | Configuración de seguridad de red |
| `fileprovider_paths.xml` | [xml/fileprovider_paths.xml](../src/main/res/xml/fileprovider_paths.xml) | `FileProvider` metadata | Rutas permitidas para compartir ficheros |
| `data_extraction_rules.xml` | [xml/data_extraction_rules.xml](../src/main/res/xml/data_extraction_rules.xml) | `android:dataExtractionRules` | Reglas de backup/transferencia |
| `styles.xml` | [values/styles.xml](../src/main/res/values/styles.xml) | Tema de ventana de la aplicación y `Theme.Transparent` | Solo configuración de ventana/ventana flotante; colores/tipografía en Compose |
| `colors.xml` | [values/colors.xml](../src/main/res/values/colors.xml) | `launcher_background` | Recurso de icono adaptive, no color de UI |
| `consts.xml`, `dimens.xml` | [values/consts.xml](../src/main/res/values/consts.xml), [values/dimens.xml](../src/main/res/values/dimens.xml) | `plugins_columns` y `key_height` | `plugins_columns` lo consume `PluginsScreen`; `key_height` lo consume el XML del IME |
| `strings.xml` y traducciones, drawables vectoriales, mipmaps | `src/main/res/values-*`, `drawable-*`, `mipmap-*` | Textos/iconos/launcher | Recursos normales de Android |
| `AndroidManifest.xml` | [AndroidManifest.xml](../src/main/AndroidManifest.xml) | Actividades, servicios, receptores, permisos | Declaración de plataforma |

No quedan layouts de pantallas, menús XML, preferencias XML (`res/xml/*_preferences.xml`), animaciones XML ni estilos AppCompat/Material Components XML.

### 9.2 Excepciones fuera de pantallas Compose

- **IME remoto**: `RemoteKeyboardService` extiende `InputMethodService` y usa `KeyboardView`/`Keyboard` con `R.xml.remotekeyboardplugin_keyboard`. Es una superficie de sistema Android; no forma parte de la jerarquía de actividades Compose.
- **Widget**: `RunCommandWidgetProvider` + `CommandsRemoteViewsService` + `RunCommandWidgetDataProvider` usan `RemoteViews` y los dos layouts XML permitidos.
- **Servicio de accesibilidad**: `KdeConnectAccessibilityService` crea un `ImageView` de cursor superpuesto con `R.drawable.mouse_pointer` como overlay de sistema (`TYPE_ACCESSIBILITY_OVERLAY`); no es una pantalla de la app.
- **Actividades sin UI**: `ClipboardFloatingActivity` y `SendFileActivity` no tienen composables; son disparadores/actividades headless con contrato de plataforma.

### 9.3 Guardrails para mantener la UI 100% Compose

1. **Pantallas nuevas**:
   - Si es una pantalla dentro del flujo principal: crear `@Composable` en `ui/compose/screen/<area>/`, añadir un destino `@Serializable` que implemente `MainDestination`/`NavKey` en `MainRoutes.kt`, registrarlo con `entry<...>` en el `entryProvider<NavKey>` de `KdeConnectApp` y añadir el helper de navegación correspondiente sobre `NavBackStack<NavKey>`.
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
   - Usar claves únicas para callbacks de `KdeConnect`/plugins (`addDeviceListChangedCallback`, handlers de MPRIS, etc.) y liberarlas siempre.
   - Evitar capturar `Activity` en callbacks de larga duración; usar `applicationContext`/`LocalContext` con cuidado.
5. **Strings y recursos**:
   - Textos visibles con `stringResource(R.string...)` (o `context.getString` cuando el API lo requiera), no literales salvo previews/tests.
   - Iconos Compose con `AppIcons` (`org.kde.kdeconnect.ui.compose.icons.AppIcons`), respaldado por `MaterialIcons.Filled` de `com.composables:icons-material-icons-cmp` + `icons-material-icons-filled-cmp` (misma librería que Jukskani). No añadir iconos vectoriales nuevos en `res/drawable` salvo recursos requeridos por plataforma (launcher, notificaciones, widget, shortcuts, overlay de accesibilidad) o el logo de marca de Override.
6. **Permisos y launchers**:
   - Usar `rememberLauncherForActivityResult` dentro de composables; centralizar diálogos de permisos de plugins en `PluginDialogHost`/`PluginDialogSpec`.
   - Si un permiso cambia el estado de plugins, llamar a `KdeConnect.getInstance().reloadAllDevicePlugins()` o al refresco correspondiente.
7. **Widgets/IME**:
   - No intentar migrar `RemoteViews` a Compose dentro de `AppWidgetProvider`: mantener los layouts XML de `res/layout/` exclusivamente para `RemoteViews`.
   - El IME y el servicio de accesibilidad son superficies de plataforma; no mezclarlos con el árbol Compose de las Activities.
8. **Navegación**:
   - Preferir destinos tipados (`NavKey`) en `MainRoutes.kt`/`KdeConnectApp` para pantallas internas; reservar Activities para entradas externas o requisitos de ventana/ciclo de vida.
   - Modelar argumentos como propiedades tipadas de un `data class ... : MainDestination` (p. ej. `DeviceDestination(deviceId)`), sin cadenas de ruta ni `Uri.encode`.
   - Mantener la lógica de intents centralizada en `MainActivity.resolveIntentDestination` y documentar cualquier extra nuevo.
9. **Preferencias**:
   - Para ajustes globales usar `DefaultPreferences.get(context)`; para plugins usar `plugin.preferences` respetando `settingsScope`.
   - Observar cambios con `DisposableEffect` o `rememberPreferencesVersion`; no mantener copias locales desincronizadas.
10. **Verificación**:
    - Antes de cerrar cambios, comprobar que no se añadieron layouts XML de pantalla:
      ```bash
      find src/main/res/layout -type f
      # Solo deben quedar widget_remotecommandplugin.xml y list_item_entry.xml
      ```
    - Ejecutar las tareas de Gradle del proyecto (`./gradlew testDebugUnitTest`, `assembleDebug`, `assembleRelease`, `lintDebug`) según el flujo de desarrollo.

### 9.4 Checklist para añadir una pantalla o plugin con UI

1. Definir si es destino del `NavDisplay` o Activity independiente.
2. Crear el composable en `ui/compose/screen/...` (o en el paquete del plugin si es UI específica de plugin), reutilizando `KdeTopAppBar`, `KdeCard`, `PreferenceRow`, etc.
3. Si es destino: añadir el tipo `@Serializable` que implemente `MainDestination`/`NavKey` en `MainRoutes.kt`, registrarlo con `entry<...>` en el `entryProvider<NavKey>` de `KdeConnectApp` y añadir su helper en `MainRoutes.kt`; si requiere `deviceId`, modelarlo como propiedad tipada, validar que el dispositivo exista y navegar a `OverviewDestination` si no.
4. Si es Activity: extender `ComposeActivity`, declararla en `AndroidManifest.xml` con el `parentActivityName`/launchMode/exported correctos, y usar `setComposeContent`.
5. Para plugins: anotar con `@LoadablePlugin`, mantener `supportedPacketTypes`/`outgoingPacketTypes`, implementar `getUiButtons()`/`getUiMenuEntries()` o registrar la pantalla en `PluginSettingsContent` de `PluginSettingsRoute.kt`, y usar `plugin.preferences` con el `settingsScope` adecuado.
6. Añadir textos a `strings.xml` y usar `AppIcons`/`MaterialIcons.Filled` para iconos nuevos; no crear layouts XML ni drawables de iconos nuevos salvo recursos de plataforma.
7. Añadir previews con `@KdeThemePreviews`/`KdeTheme` donde aplique.
8. Probar ciclo de vida: rotación, salida de pantalla, recreación y limpieza de listeners.

---

## 10. Hallazgos y observaciones de la implementación

1. **Dos formas de aplicar el tema**: la mayoría de actividades usan `ComposeActivity.setComposeContent`, pero `LicensesActivity`, `EasterEggActivity`, `CustomDevicesActivity`, `ComposeSendActivity`, `PresenterActivity` y `RunCommandActivity` usan `setContent` y envuelven `KdeTheme` manualmente (en `RunCommandScreen` es el propio composable el que lo hace). Es funcional, pero conviene unificar en `setComposeContent` para evitar olvidos al crear pantallas nuevas.
2. **Estado fuera de ViewModel en varias pantallas**: `SettingsRoute`, `PluginSettingsRoute`, `TrustedNetworksScreen`, las pantallas de ajustes de plugins y varias actividades (`ShareActivity`, `SendKeystrokesToHostActivity`) mantienen estado y listeners en la Activity/composable. Los ViewModels se reservan para las cuatro pantallas con estado más complejo. Es una decisión pragmática, no un patrón UDF estricto.
3. **Selección de dispositivo y botón atrás**: como se indicó en 4.4, `navigateDevice` persiste la selección y el botón atrás del sistema no la limpia; solo `navigateOverview` (pestaña Dispositivos / bottom bar) o un intent de rechazo/forceOverview la borran.
4. **`PluginSettingsActivity` y `STATE_OPEN_PLUGIN_KEY`**: la Activity lee `savedInstanceState?.getString(STATE_OPEN_PLUGIN_KEY)` para decidir si puede restaurar `initialPluginKey`, pero en el código actual no se encontró escritura explícita de esa clave (`PluginSettingsRoute` usa `rememberSaveable` para `selectedPluginKey`). Conviene revisar si es una ruta de restauración heredada o si debe guardarse explícitamente.
5. **Callbacks indexados por clave**: `KdeConnect.addDeviceListChangedCallback` usa un `ConcurrentHashMap` con clave; dos pantallas que registren la misma clave se pisan entre sí. Mantener claves únicas por pantalla y eliminarlas en `onDispose`/`onStop` es crítico.
6. **Estado de plugins no reactivo**: `Device.pairStatus`, mapas de plugins, `MprisPlugin`, `SystemVolumePlugin` y `RunCommandPlugin` combinan campos mutables con callbacks; las pantallas Compose resuelven la recomposición con contadores `refreshState` y `Handler`. Cualquier plugin nuevo con UI debería preferir `StateFlow` o exponer un callback claro y eliminar el listener en `onDispose`.
7. **`PairingRoute` mezcla modelos**: usa `PairingViewModel` (`StateFlow`) junto con `LifecycleEventObserver`, `Observer<Boolean>` sobre `LiveData` de `BackgroundService` y listeners de preferencias. Es el punto más denso en gestión de ciclo de vida y un candidato natural a simplificación futura.
8. **Dependencias y arquitectura**: la app no usa framework DI; el acceso global a `KdeConnect`, `BackgroundService`, `PluginFactory` y `DefaultPreferences` es intencional y debe mantenerse cuidado con el contexto (preferir `applicationContext` en callbacks de larga vida y limpiar listeners).
