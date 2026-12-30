# Pantallas, rutas y actividades

Documentación técnica de la navegación y de todas las pantallas/actividades actuales de KDE Connect Android tras la migración a Jetpack Compose y AndroidX Navigation 3.

Ruta base del código: `src/main/java/org/kde/kdeconnect/`.
Manifiesto principal: `src/main/AndroidManifest.xml` (y `src/debug/AndroidManifest.xml` para `QuitActivity`).
Todos los nombres, extras, rutas y claves citados corresponden al código fuente actual.

---

## 1. Visión general de la navegación

La aplicación tiene un único `NavDisplay` (AndroidX Navigation 3) dentro de `KdeConnectApp`, alojado por `MainActivity`. La navegación se modela con destinos `@Serializable` que implementan `NavKey` y se mantiene en una `NavBackStack<NavKey>`. Las pantallas de primer nivel son cuatro destinos:

- `OverviewDestination` → `PairingRoute` (emparejamiento y listado de dispositivos).
- `DeviceDestination(deviceId)` → `DeviceRoute` (estado del dispositivo, emparejamiento y plugins).
- `SettingsDestination` → `SettingsRoute` (ajustes generales).
- `AboutDestination` → `AboutRoute` (información de la aplicación).

El drawer lateral (`MainDrawerContent`) es la navegación principal entre estos cuatro destinos y entre dispositivos. En pantallas estrechas (`screenWidthDp < 820`) se usa `ModalNavigationDrawer`; en pantallas anchas (`screenWidthDp >= 820`) se muestra un panel fijo de `300.dp` a la izquierda y el `NavDisplay` a la derecha. En ese caso `onOpenDrawer` no hace nada (`if (!isWideLayout)`).

El resto de pantallas y flujos de plugins se abren como **actividades independientes** (`PluginSettingsActivity`, `MprisActivity`, `MousePadActivity`, etc.) o mediante intents a la actividad correspondiente.

### 1.1 Actividades declaradas en el manifiesto

Todas las actividades de UI heredan de `ComposeActivity` (`base/ComposeActivity.kt`), salvo `ClipboardFloatingActivity` y `SendFileActivity` (que heredan directamente de `ComponentActivity` y no tienen UI Compose) y `QuitActivity` (solo debug, `Activity`).

`ComposeActivity` aplica `enableEdgeToEdge()` en `onCreate` y expone `setComposeContent { ... }`, que envuelve el contenido en `KdeTheme(this)`.

| Actividad | Paquete / archivo | Atributos relevantes del manifiesto |
|---|---|---|
| `MainActivity` | `ui/MainActivity.kt` | `exported=true`, `launchMode=singleTop`; filtros `MAIN`+`LAUNCHER`, `QS_TILE_PREFERENCES`, `MAIN`; meta-data `android.app.shortcuts` → `@xml/shortcuts` |
| `PluginSettingsActivity` | `ui/PluginSettingsActivity.kt` | `exported=false`, `label=@string/device_menu_plugins`, `parentActivityName=MainActivity` |
| `CustomDevicesActivity` | `ui/CustomDevicesActivity.kt` | `exported=false`, `label=@string/custom_devices_settings`, `parentActivityName=MainActivity` |
| `TrustedNetworksActivity` | `ui/TrustedNetworksActivity.kt` | `label=@string/trusted_networks`, `parentActivityName=MainActivity` |
| `AboutKDEActivity` | `ui/about/AboutKDEActivity.kt` | `label=@string/about_kde`, `parentActivityName=MainActivity` |
| `LicensesActivity` | `ui/about/LicensesActivity.kt` | `label=@string/licenses`, `parentActivityName=MainActivity` |
| `EasterEggActivity` | `ui/about/EasterEggActivity.kt` | `label=@string/easter_egg`, `parentActivityName=MainActivity` |
| `FindMyPhoneActivity` | `plugins/findmyphone/FindMyPhoneActivity.kt` | `configChanges=orientation\|screenSize`, `excludeFromRecents=true`, `label=@string/findmyphone_title`, `launchMode=singleInstance` |
| `ClipboardFloatingActivity` | `plugins/clipboard/ClipboardFloatingActivity.kt` | `theme=@style/Theme.Transparent`, `excludeFromRecents=true` |
| `MprisActivity` | `plugins/mpris/MprisActivity.kt` | `label=@string/open_mpris_controls`, `launchMode=singleTop`, `parentActivityName=MainActivity` |
| `RunCommandActivity` | `plugins/runcommand/RunCommandActivity.kt` | `exported=false`, `label=@string/pref_plugin_runcommand`, `parentActivityName=MainActivity` |
| `RunCommandWidgetConfigActivity` | `plugins/runcommand/RunCommandWidgetConfigActivity.kt` | `excludeFromRecents=true`, `label=@string/pref_plugin_runcommand`, `launchMode=singleTask`, `noHistory=true`, `screenOrientation=user` |
| `RunCommandUrlActivity` | `plugins/runcommand/RunCommandUrlActivity.kt` | `exported=true`; filtros `VIEW` y `NDEF_DISCOVERED` con `scheme=kdeconnect`, `host=runcommand`, categorías `DEFAULT` y `BROWSABLE` |
| `BigscreenActivity` | `plugins/mousepad/BigscreenActivity.kt` | `configChanges=orientation\|keyboardHidden\|screenSize`, `exported=false`, `label=@string/pref_plugin_bigscreen`, `parentActivityName=MainActivity`, `windowSoftInputMode=stateHidden\|adjustResize` |
| `MousePadActivity` | `plugins/mousepad/MousePadActivity.kt` | `exported=false`, `label=@string/pref_plugin_mousepad`, `launchMode=singleTop`, `parentActivityName=MainActivity` |
| `ComposeSendActivity` | `plugins/mousepad/ComposeSendActivity.kt` | `exported=false`, `label=@string/compose_send_title`, `parentActivityName=MousePadActivity`, `windowSoftInputMode=adjustResize` |
| `SendKeystrokesToHostActivity` | `plugins/mousepad/SendKeystrokesToHostActivity.kt` | `exported=true`, `label=@string/pref_plugin_mousepad_send_keystrokes`, `parentActivityName=MainActivity`; filtro `SEND` con `mimeType=text/x-keystrokes` |
| `PresenterActivity` | `plugins/presenter/PresenterActivity.kt` | `configChanges=orientation\|keyboardHidden\|screenSize`, `exported=false`, `label=@string/pref_plugin_presenter`, `parentActivityName=MainActivity`, `windowSoftInputMode=stateHidden\|adjustResize` |
| `ShareActivity` | `plugins/share/ShareActivity.kt` | `exported=true`, `label=@string/manifest_label_share`; filtros `SEND` y `SEND_MULTIPLE` (`mimeType=*/*`); meta-data `chooser_target_service` → `ShareChooserTargetService` |
| `SendFileActivity` | `plugins/share/SendFileActivity.kt` | `exported=true`, `label=@string/kde_connect`, `parentActivityName=MainActivity` |
| `DigitizerActivity` | `plugins/digitizer/DigitizerActivity.kt` | `configChanges=orientation\|screenSize`, `exported=false`, `label=@string/pref_plugin_digitizer`, `launchMode=singleTop`, `parentActivityName=MainActivity` |
| `QuitActivity` (solo debug) | `src/debug/java/org/kde/kdeconnect/QuitActivity.kt` | `exported=true`, `excludeFromRecents=true`, `noHistory=true`, `theme=@android:style/Theme.NoDisplay` |

La aplicación usa `android:theme="@style/KdeConnectTheme.NoActionBar"` y `android:enableOnBackInvokedCallback="true"`.

---

## 2. Rutas de `MainActivity`, `KdeConnectApp` y `MainRoutes`

### 2.1 `MainRoutes`

Archivo: `ui/MainRoutes.kt`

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

| Destino | Datos | Composable destino | Archivo |
|---|---|---|---|
| `OverviewDestination` (`data object`) | — | `PairingRoute` | `ui/compose/screen/pairing/PairingRoute.kt` |
| `DeviceDestination` (`data class`) | `deviceId: String` | `DeviceRoute` | `ui/compose/screen/device/DeviceRoute.kt` |
| `SettingsDestination` (`data object`) | — | `SettingsRoute` | `ui/compose/screen/settings/SettingsRoute.kt` |
| `AboutDestination` (`data object`) | — | `AboutRoute` | `ui/compose/screen/about/AboutRoute.kt` |

`DeviceDestination` transporta `deviceId` como propiedad tipada del `data class`; no hay rutas en forma de `String` ni patrones de ruta con argumentos. La anotación `@Serializable` (plugin Kotlin Serialization) permite que `rememberNavBackStack`/`rememberSerializable` guarden y restauren la pila con `SavedState`.

Helpers de extensión sobre `NavBackStack<NavKey>` definidos en el mismo archivo:

| Helper | Comportamiento |
|---|---|
| `navigateOverview()` | `clear()` y `add(OverviewDestination)`; deja la pila como `[OverviewDestination]`. |
| `navigateDevice(deviceId)` | Si `lastOrNull() == DeviceDestination(deviceId)`, no hace nada; si no, ejecuta `popToOverviewIfPresent()` y añade `DeviceDestination(deviceId)`. |
| `navigateSettings()` | Si `SettingsDestination` ya está arriba, no hace nada; si no, `popToOverviewIfPresent()` y añade `SettingsDestination`. |
| `navigateAbout()` | Si `AboutDestination` ya está arriba, no hace nada; si no, `popToOverviewIfPresent()` y añade `AboutDestination`. |
| `pushSingleTop(destination: MainDestination)` | Añade `destination` solo si no es ya el último elemento; se usa para intents/notificaciones y **no** trunca la pila. |
| `popToOverviewIfPresent()` (privado) | Si `OverviewDestination` está en la pila, elimina elementos del final hasta dejarlo como último elemento; si no está, no modifica la pila. |

### 2.2 `KdeConnectApp`

Archivo: `ui/compose/KdeConnectApp.kt`

```kotlin
@Composable
fun KdeConnectApp(
    viewModel: MainViewModel,
    initialDestination: MainDestination,
    permissionsVersion: Int,
    onBackStackAvailable: (NavBackStack<NavKey>?) -> Unit,
)
```

Responsabilidades:

- Crea la pila con `val backStack = rememberNavBackStack(initialDestination)`. La pila se restaura vía `rememberNavBackStack`/`rememberSerializable`; no hay un destino inicial técnico ni efectos de navegación adicionales para aplicar el destino inicial.
- Expone/limpia la pila con `DisposableEffect(backStack)`: llama a `onBackStackAvailable(backStack)` y, en `onDispose`, a `onBackStackAvailable(null)`.
- Observa `viewModel.uiState` con `collectAsStateWithLifecycle()`.
- Obtiene el destino actual con `val currentDestination = backStack.lastOrNull() as? MainDestination`.
- Usa `LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onStart() }`.
- Provee los callbacks de navegación del drawer manipulando la `NavBackStack` con los helpers de `MainRoutes.kt`:
  - `navigateOverview`: `viewModel.saveSelectedDevice(null)`, cierra drawer y ejecuta `backStack.navigateOverview()` (`clear()` + `add(OverviewDestination)`).
  - `navigateDevice(deviceId)`: `viewModel.saveSelectedDevice(deviceId)`, cierra drawer y ejecuta `backStack.navigateDevice(deviceId)` (`popToOverviewIfPresent()` + `add(DeviceDestination(deviceId))`, salvo single-top si ya está arriba).
  - `navigateSettings`: cierra drawer y ejecuta `backStack.navigateSettings()`.
  - `navigateAbout`: cierra drawer y ejecuta `backStack.navigateAbout()`.
- Declara `NavDisplay` dentro de `appContent` con `backStack`, `Modifier.fillMaxSize()`, decoradores de entry y `entryProvider<NavKey>`:

  ```kotlin
  val entryDecorators: List<NavEntryDecorator<NavKey>> = listOf(
      rememberSaveableStateHolderNavEntryDecorator(),
      rememberViewModelStoreNavEntryDecorator(),
  )
  NavDisplay(
      backStack = backStack,
      modifier = Modifier.fillMaxSize(),
      entryDecorators = entryDecorators,
      entryProvider = entryProvider<NavKey> {
          entry<OverviewDestination> { PairingRoute(...) }
          entry<DeviceDestination> { destination ->
              DeviceRoute(deviceId = destination.deviceId, ...)
          }
          entry<SettingsDestination> { SettingsRoute(...) }
          entry<AboutDestination> { AboutRoute(...) }
      },
  )
  ```

  - `rememberSaveableStateHolderNavEntryDecorator()` conserva el estado `rememberSaveable` de cada entry.
  - `rememberViewModelStoreNavEntryDecorator()` (de `lifecycle-viewmodel-navigation3`) hace que los `ViewModel` obtenidos con `viewModel()` queden scopeados a cada entry: `PairingViewModel` al entry de `OverviewDestination`, `DeviceViewModel` al de `DeviceDestination`, etc.
  - `NavDisplay` usa su `onBack` por defecto (hace `pop` del último elemento de la `NavBackStack`) y su `NavigationBackHandler` se desactiva cuando la pila está en la raíz, por lo que Atrás sale de la actividad.
  - Las transiciones personalizadas (`transitionSpec`, `popTransitionSpec`, `predictivePopTransitionSpec`) usan `verticalScreenTransition()`: la pantalla entrante entra desde abajo hacia arriba (`slideInVertically`, `initialOffsetY = { fullHeight }`) y la saliente sale desde su posición hacia abajo (`slideOutVertically`, `targetOffsetY = { fullHeight }`), con `tween(300)`.
- `PairingRoute` recibe `onDeviceClick = { device -> navigateDevice(device.deviceId) }`, `onOpenDrawer = openDrawer`, `permissionsVersion`.
- `DeviceRoute` recibe `deviceId = destination.deviceId`, `onOpenDrawer = openDrawer`, `onNavigateToOverview = navigateOverview`.
- `SettingsRoute` y `AboutRoute` reciben `onOpenDrawer = openDrawer`.
- El drawer adaptativo y `MainDrawerContent` reciben `currentDestination: MainDestination?`. En pantallas anchas (`isWideLayout`) se muestra el panel fijo de `300.dp` y el `NavDisplay` a la derecha; en estrechas, `ModalNavigationDrawer`.

#### `MainDrawerContent`

Composable privado en `KdeConnectApp.kt`. Recibe `currentDestination: MainDestination?` y compara por tipo de destino. Contenido:

- Cabecera con icono del dispositivo local (`uiState.localDeviceIconRes` si es distinto de `0`), título `R.string.kde_connect` y nombre del dispositivo local (`uiState.localDeviceName`, máximo 1 línea con ellipsis).
- Sección `R.string.devices` con un `NavigationDrawerItem` por cada `MainDeviceItem` de `uiState.devices`; icono `device.iconRes`, etiqueta `device.name`, seleccionado si `currentDestination is DeviceDestination && currentDestination.deviceId == device.id`, `onClick = onDeviceClick(device.id)`.
- Item `R.string.pair_new_device` (icono `ic_action_content_add_circle_outline_32dp`), seleccionado si `currentDestination is OverviewDestination`, `onClick = onOverviewClick`.
- Divisor.
- Item `R.string.settings` (icono `ic_settings_24dp`), seleccionado si `currentDestination is SettingsDestination`.
- Item `R.string.about` (icono `ic_baseline_info_24`), seleccionado si `currentDestination is AboutDestination`.

`MainViewModel` (`ui/MainViewModel.kt`) mantiene:

- `MainUiState(localDeviceName: String = "", localDeviceIconRes: Int = 0, devices: List<MainDeviceItem> = emptyList())`.
- `MainDeviceItem(id: String, name: String, iconRes: Int)`.
- `uiState: StateFlow<MainUiState>`.
- El nombre/icono local se inicializan con `DeviceHelper.getDeviceName(application)` y `DeviceHelper.deviceType.toDrawableId()`.
- Escucha cambios en `DefaultPreferences` (clave `DeviceHelper.KEY_DEVICE_NAME_PREFERENCE` o `null`) y actualiza el nombre + `BackgroundService.ForceRefreshConnections(app)`.
- Registra un callback de lista de dispositivos `KdeConnect.DeviceListChangedCallback` con clave `"MainViewModel"` y refresca en el hilo principal.
- `refreshDevices()` filtra `KdeConnect.getInstance().devices.values` por `it.isReachable && it.isPaired`, ordena por `name.lowercase()` y crea `MainDeviceItem`.
- `onStart()` ejecuta `BackgroundService.ForceRefreshConnections(app)`, `refreshLocalDeviceName()` y `refreshDevices()`.
- Persiste la selección en el `SharedPreferences` `"stored_menu_selection"` (`Context.MODE_PRIVATE`) con la clave `STATE_SELECTED_DEVICE = "selected_device"` mediante `saveSelectedDevice(deviceId: String?)` y `getSavedSelectedDevice(): String?`.
- `onCleared()` desregistra el listener de preferencias, elimina el callback de dispositivos y limpia callbacks del `Handler`.

### 2.3 Comportamiento del back stack

La pila es una `NavBackStack<NavKey>` de AndroidX Navigation 3. `KdeConnectApp` la crea con `rememberNavBackStack(initialDestination)` y la manipulan los helpers de `MainRoutes.kt` (`navigateOverview`, `navigateDevice`, `navigateSettings`, `navigateAbout`, `pushSingleTop`) y `MainActivity` (`pendingDestination` + `pushSingleTop`).

| Situación | Pila resultante | Detalle |
|---|---|---|
| Arranque normal sin extras ni selección previa | `[OverviewDestination]` | `MainActivity` resuelve `initialDestination = OverviewDestination`; `KdeConnectApp` lo pasa directamente a `rememberNavBackStack(initialDestination)`. |
| Arranque con `EXTRA_DEVICE_ID`/`FLAG_FORCE_OVERVIEW`/selección previa | `[OverviewDestination]` o `[DeviceDestination(id)]` | `MainActivity` pasa el `MainDestination` resuelto como `initialDestination`; `rememberNavBackStack` crea la pila con ese único elemento. Si el destino inicial no es `OverviewDestination`, **Atrás** sale de la actividad. `resolveIntentDestination` solo devuelve `OverviewDestination` o `DeviceDestination(targetDeviceId)`. |
| Drawer: seleccionar un dispositivo | `[OverviewDestination, DeviceDestination(id)]` (si `OverviewDestination` estaba en la pila) | `navigateDevice(deviceId)` evita duplicar si `DeviceDestination(deviceId)` ya está arriba; si no, `popToOverviewIfPresent()` trunca hasta `OverviewDestination` y añade `DeviceDestination(deviceId)`. Si la pila no contiene `OverviewDestination` (por ejemplo, arranque directo en un dispositivo), se apila el nuevo destino sobre la pila actual. |
| Drawer: Ajustes o Acerca de | `[OverviewDestination, SettingsDestination]` / `[OverviewDestination, AboutDestination]` | `navigateSettings()`/`navigateAbout()` hacen single-top si el destino ya está arriba; si no, `popToOverviewIfPresent()` y añaden el destino, sustituyendo el destino de primer nivel anterior cuando `OverviewDestination` está presente. |
| Drawer: Emparejar nuevo dispositivo | `[OverviewDestination]` | `navigateOverview()` hace `clear()` + `add(OverviewDestination)` y se limpia la selección guardada (`viewModel.saveSelectedDevice(null)`). |
| `DeviceRoute` con dispositivo inexistente, desemparejado (`unpair()`) o rechazo de emparejamiento | `[OverviewDestination]` | Llama a `onNavigateToOverview`, que ejecuta `navigateOverview()` (`clear()` + `add(OverviewDestination)`). |
| `MainActivity.onNewIntent` con destino resuelto | Puede apilar destino sobre la pila actual | `navigateSingleTop(destination)` ejecuta `stack.pushSingleTop(destination)`, que añade el destino solo si no es ya el último elemento y **no trunca** la pila. Si la pila aún no está disponible, guarda `pendingDestination` y lo aplica con `pushSingleTop` en `onBackStackAvailable`. |
| Configuración recreada (`savedInstanceState != null`) | Se restaura la pila guardada por Navigation 3 | `MainActivity` pasa `initialDestination = OverviewDestination`, pero `rememberNavBackStack`/`rememberSerializable` restauran la `NavBackStack` guardada en `SavedState`. |
| Pantalla `DeviceDestination` con dispositivo inexistente | `[OverviewDestination]` | `LaunchedEffect(deviceId)` en `DeviceRoute` llama a `onNavigateToOverview()` → `navigateOverview()`. |

`NavDisplay` usa su `onBack` por defecto (hace `pop` del último elemento de la `NavBackStack`) y su `NavigationBackHandler` se desactiva en la raíz, de modo que Atrás sale de la actividad cuando la pila tiene un único elemento. Cada actividad independiente usa su `OnBackPressedDispatcher` de Compose/AndroidX. Excepciones locales:

- `SftpPluginSettingsScreen` registra `BackHandler(enabled = selectionMode)` para salir del modo selección.
- `DigitizerActivity` registra un callback de Atrás para salir de pantalla completa.
- `ComposeSendActivity` / `MousePadActivity` usan `onBackPressedDispatcher.onBackPressed()` en sus barras superiores.

### 2.4 Arranque, selección guardada e intents de `MainActivity`

Archivo: `ui/MainActivity.kt`

```kotlin
class MainActivity : ComposeActivity()
```

Constantes públicas en `MainActivity.Companion`:

| Constante | Valor | Uso |
|---|---|---|
| `EXTRA_DEVICE_ID` | `"deviceId"` | Abrir `DeviceDestination(deviceId)` |
| `PAIR_REQUEST_STATUS` | `"pair_req_status"` | Resultado/estado de emparejamiento desde notificación |
| `PAIRING_ACCEPTED` | `"accepted"` | Aceptar emparejamiento al abrir desde notificación |
| `PAIRING_REJECTED` | `"rejected"` | Rechazar/cancelar emparejamiento al abrir desde notificación |
| `PAIRING_PENDING` | `"pending"` | Emparejamiento pendiente; abrir `DeviceDestination(deviceId)` |
| `FLAG_FORCE_OVERVIEW` | `"forceOverview"` | Forzar `OverviewDestination` y limpiar selección (se comprueba con `hasExtra`, el valor no importa) |

Estado de navegación en la actividad:

- `private var backStack: NavBackStack<NavKey>? = null`.
- `private var pendingDestination: MainDestination? = null`.

Flujo de `onCreate(savedInstanceState)`:

1. `super.onCreate(savedInstanceState)` y `DeviceHelper.initializeDeviceId(this)`.
2. Calcula `initialDestination: MainDestination`:
   - Si `savedInstanceState == null`: `resolveIntentDestination(intent, saveSelection = true) ?: savedSelectionDestination()`.
   - Si hay estado guardado: `OverviewDestination`.
3. `setComposeContent` con `KdeConnectApp(viewModel, initialDestination, permissionsVersion, onBackStackAvailable)`.
   - `permissionsVersion` es un `MutableStateFlow(0)` que se incrementa tras resolver el launcher de permisos iniciales.
   - `onBackStackAvailable` guarda la pila en `backStack` (o `null` al liberarse); si la pila no es `null` y existe `pendingDestination`, lo limpia y ejecuta `stack.pushSingleTop(destination)`.
4. `requestUpfrontPermissionsIfNeeded(savedInstanceState)`.

#### `resolveIntentDestination(intent, saveSelection): MainDestination?`

Orden exacto de resolución:

1. Si `(intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0` → devuelve `null` (se ignora el intent lanzado desde el historial).
2. Si `intent.hasExtra(FLAG_FORCE_OVERVIEW)` → opcionalmente `viewModel.saveSelectedDevice(null)` y devuelve `OverviewDestination`.
3. Lee `deviceId = intent.getStringExtra(EXTRA_DEVICE_ID)`; si es `null` → devuelve `null`.
4. Lee `pairStatus = intent.getStringExtra(PAIR_REQUEST_STATUS)`:
   - Si `pairStatus == null`, `targetDeviceId = deviceId`.
   - Si existe `pairStatus`, llama a `onPairResultFromNotification(deviceId, pairStatus)`:
     - Si `pairStatus != PAIRING_PENDING`:
       - Busca `device = KdeConnect.getInstance().getDevice(deviceId)`. Si es `null`, registra warning y devuelve `null`.
       - `PAIRING_ACCEPTED` → `device.acceptPairing()`.
       - `PAIRING_REJECTED` → `device.cancelPairing()`.
       - Cualquier otro valor no hace acción sobre el dispositivo.
     - Devuelve `deviceId` solo si `pairStatus == PAIRING_ACCEPTED || pairStatus == PAIRING_PENDING`; en el resto de casos devuelve `null`.
5. Si `targetDeviceId != null`:
   - Si `saveSelection`, guarda `targetDeviceId` como selección.
   - Devuelve `DeviceDestination(targetDeviceId)`.
   - Si es `null`: si `saveSelection`, limpia la selección y devuelve `OverviewDestination`.

#### `savedSelectionDestination(): MainDestination`

Usado en arranque en frío sin destino de intent:

- Lee `savedDeviceId = viewModel.getSavedSelectedDevice()`.
- Si no es `null` y `KdeConnect.getInstance().getDevice(savedDeviceId) != null`, devuelve `DeviceDestination(savedDeviceId)`.
- En caso contrario limpia la selección (`saveSelectedDevice(null)`) y devuelve `OverviewDestination`.

#### `onNewIntent(intent)`

- Llama a `super.onNewIntent(intent)`, `setIntent(intent)`.
- Resuelve `destination = resolveIntentDestination(intent, saveSelection = true)`; si es `null` no navega.
- Llama a `navigateSingleTop(destination)`:
  - Si `backStack == null`, guarda `pendingDestination = destination` para aplicarlo cuando `KdeConnectApp` exponga la pila mediante `onBackStackAvailable`.
  - Si `backStack != null`, ejecuta `stack.pushSingleTop(destination)`.

#### Permisos iniciales (`requestUpfrontPermissionsIfNeeded`)

En `onCreate` con `savedInstanceState == null`, comprueba:

- `Manifest.permission.ACCESS_LOCAL_NETWORK` si `Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN`.
- `Manifest.permission.POST_NOTIFICATIONS` si `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU`.

Añade los permisos que no estén concedidos y para los que `ActivityCompat.shouldShowRequestPermissionRationale` sea `false`, y los solicita con `ActivityResultContracts.RequestMultiplePermissions` (`upfrontPermissionsLauncher`). En el resultado:

- Si `ACCESS_LOCAL_NETWORK` fue concedido (API `CINNAMON_BUN`+) → `BackgroundService.ForceRefreshConnections(this)`.
- Si `POST_NOTIFICATIONS` fue concedido (API `TIRAMISU`+) → `KdeConnect.getInstance().reloadAllDevicePlugins()`.
- Siempre incrementa `permissionsVersion` (lo observa `PairingRoute`).

### 2.5 Intents, notificaciones, atajos y deep links

`MainActivity` no declara `<data>` propio para deep links; su navegación depende de extras y del estado guardado. Las fuentes de intents son:

| Origen | Destino / extras |
|---|---|
| Launcher (`MAIN` + `LAUNCHER`) | `MainActivity`; arranque normal. |
| Ajustes del mosaico de Ajustes rápidos (`QS_TILE_PREFERENCES`) | `MainActivity`; se abre con la selección guardada (`DeviceDestination`) o `OverviewDestination`. |
| Notificación persistente de `BackgroundService` | `MainActivity` con acción `org.kde.kdeconnect.FOREGROUND_NOTIFICATION`, `FLAG_ACTIVITY_CLEAR_TOP` y `EXTRA_DEVICE_ID` si hay exactamente un dispositivo conectado (`isReachable && isPaired`). Si hay varios, sin extra. |
| Acción de notificación "Enviar portapapeles" | `ClipboardFloatingActivity` (solo si `!ClipboardPlugin.canSyncAutomatically(this)`), acción `org.kde.kdeconnect.FOREGROUND_NOTIFICATION_SEND_CLIPBOARD`, con `SHOW_TOAST=true`. |
| Acción de notificación "Enviar archivos" | `SendFileActivity` con `EXTRA_DEVICE_ID` (solo con un dispositivo conectado). |
| Acción de notificación "Ejecutar comando" | `RunCommandActivity` con `EXTRA_DEVICE_ID` (solo si el dispositivo tiene comandos en `RunCommandPlugin`). |
| Notificación de solicitud de emparejamiento (`Device.displayPairingNotification`) | `MainActivity` con `EXTRA_DEVICE_ID` y `PAIR_REQUEST_STATUS`: contenido con acción `org.kde.kdeconnect.PAIRING_PENDING.<deviceId>` y valor `pending`; acción aceptar con `org.kde.kdeconnect.PAIRING_ACCEPTED.<deviceId>` y `accepted`; acción rechazar con `org.kde.kdeconnect.PAIRING_REJECTED.<deviceId>` y `rejected`. Flags `FLAG_ACTIVITY_CLEAR_TOP`. |
| Notificación multimedia MPRIS (`MprisMediaSession`) | `MprisActivity` con `EXTRA_DEVICE_ID` y `EXTRA_PLAYER` (`"player"`), construida con `TaskStackBuilder` y padre `MainActivity`. |
| Notificación de Find My Phone (`FindMyPhonePlugin`) | `FindMyPhoneActivity` con `EXTRA_DEVICE_ID`; su acción de "encontrado" usa `FindMyPhoneReceiver` (`org.kde.kdeconnect.plugins.findmyphone.foundIt`) para detener sonido/luz. |
| Controles de dispositivo (`RunCommandControlsProviderService`) | Si el dispositivo está accesible: `RunCommandActivity`; si no: `MainActivity`, ambos con `EXTRA_DEVICE_ID` (y `FLAG_ACTIVITY_NEW_TASK`). |
| Teclado remoto (`RemoteKeyboardService`) tecla de ajustes | Si hay exactamente una instancia de `RemoteKeyboardIMEPlugin`: `PluginSettingsActivity` con `EXTRA_DEVICE_ID` + `EXTRA_PLUGIN_KEY` y `FLAG_ACTIVITY_NEW_TASK`. Si no: `MainActivity` con `FLAG_FORCE_OVERVIEW=true` y flags `NEW_TASK \| CLEAR_TOP`. |
| Atajo dinámico de `SharePlugin` | `ShortcutInfoCompat` con id `device.deviceId`, intent `MainActivity` con acción `ACTION_VIEW` y `EXTRA_DEVICE_ID`; categoría `org.kde.kdeconnect.category.SHARE_TARGET`, `LocusId` = `device.deviceId`. |
| "Añadir a pantalla de inicio" de `RunCommandActivity` | Atajo fijado (`ShortcutInfoCompat` id `runcommand-<deviceId>-<command.key>`) con intent `ACTION_VIEW` a `kdeconnect://runcommand/<deviceId>/<command.key>` dirigido a `RunCommandUrlActivity`. |
| Direct Share (`ShareChooserTargetService`) | `ShareActivity` con `EXTRA_DEVICE_ID` del dispositivo seleccionado. |
| Compartir desde otras apps (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`) | `ShareActivity` con `mimeType=*/*`. Si se abre desde el selector, `ShareActivity` también acepta `Intent.EXTRA_SHORTCUT_ID` en API 29+ como id de dispositivo. |
| Compartir texto para teclado (`ACTION_SEND`, `text/x-keystrokes`) | `SendKeystrokesToHostActivity` con `Intent.EXTRA_TEXT`. |
| Enlace `kdeconnect://runcommand/<deviceId>/<commandKey>` (`VIEW` / `NDEF_DISCOVERED`) | `RunCommandUrlActivity`. |
| Widget de comandos | `RunCommandWidgetConfigActivity` con `AppWidgetManager.EXTRA_APPWIDGET_ID`; el título del widget también abre esta actividad. El widget usa `RunCommandWidgetProvider` y `CommandsRemoteViewsService`. |

`res/xml/shortcuts.xml` contiene un único `<share-target>` para `ShareActivity` (`mimeType=*/*`, categoría `org.kde.kdeconnect.category.SHARE_TARGET`). Los atajos dinámicos se crean en código (`SharePlugin`, `RunCommandActivity`).

---

## 3. Pantallas del flujo principal (`NavDisplay`)

### 3.1 `PairingRoute` / `PairingScreen` / `PairingViewModel` / `PairingUiState`

Archivos:

- `ui/compose/screen/pairing/PairingRoute.kt`
- `ui/compose/screen/pairing/PairingScreen.kt`
- `ui/compose/screen/pairing/PairingViewModel.kt`
- `ui/compose/screen/pairing/PairingUiState.kt`
- Modelo: `ui/compose/model/device/DeviceUiModel.kt`, extensión `Device.toUiModel()` en `ui/compose/extensions/device/DeviceExtensions.kt`.

#### `PairingRoute`

```kotlin
@Composable
fun PairingRoute(
    onDeviceClick: (Device) -> Unit,
    onOpenDrawer: () -> Unit,
    permissionsVersion: Int = 0,
    viewModel: PairingViewModel = viewModel(),
)
```

`viewModel()` queda scopeado al entry de `OverviewDestination` gracias a `rememberViewModelStoreNavEntryDecorator`.

Estado y efectos:

- Observa `viewModel.pairingUiState` con `collectAsStateWithLifecycle()`.
- `DisposableEffect(lifecycleOwner, viewModel)`:
  - Registra un callback `KdeConnect.DeviceListChangedCallback` con clave `"PairingRoute"`: en el hilo principal actualiza dispositivos (`updateDevicesState`) y conectividad (`updateConnectivityState` usando `BackgroundService.instance?.isConnectedToNonCellularNetwork?.value`).
  - Registra un `LifecycleEventObserver`:
    - `ON_START`: `BackgroundService.ForceRefreshConnections(context)`, actualiza permisos y dispositivos; si `BackgroundService.instance != null`, observa `isConnectedToNonCellularNetwork` con un `Observer<Boolean>` y guarda la instancia en `observedService`; si no hay servicio, marca conectividad como `true`.
    - `ON_RESUME`: actualiza permisos y dispositivos.
    - `ON_STOP`: elimina el observador de conectividad.
  - Si el lifecycle ya está al menos en `STARTED`, ejecuta la lógica inicial equivalente.
  - `onDispose`: elimina el callback `"PairingRoute"`, el observador de lifecycle, el observador de conectividad y callbacks del `Handler`.
- `LaunchedEffect(permissionsVersion)`: vuelve a actualizar permisos y dispositivos cuando cambia la versión de permisos.
- `updatePermissionsState` comprueba:
  - `POST_NOTIFICATIONS` (siempre `true` por debajo de `TIRAMISU`).
  - `ACCESS_LOCAL_NETWORK` (siempre `true` por debajo de `CINNAMON_BUN`).
- `updateDevicesState` filtra `KdeConnect.getInstance().devices.values` por `it.isReachable || it.isPaired` y llama a `viewModel.updateDevices`.
- `updateConnectivityState` pasa `isWifiAvailable = connected` e `isTrustedNetwork = TrustedNetworkHelper.isTrustedNetwork(context)`.

Permisos y launchers Compose:

- `notificationPermissionLauncher` (`RequestPermission` para `POST_NOTIFICATIONS`): si se concede, actualiza permisos y `KdeConnect.getInstance().reloadAllDevicePlugins()`.
- `localNetworkPermissionLauncher` (`RequestPermission` para `ACCESS_LOCAL_NETWORK`): si se concede, actualiza permisos y `BackgroundService.ForceRefreshConnections(context)`.
- `appSettingsLauncher` (`StartActivityForResult`): al volver de ajustes de la app actualiza permisos.
- `trustedNetworksLauncher` (`StartActivityForResult`): al volver de `TrustedNetworksActivity` ejecuta `BackgroundService.ForceRefreshConnections(context)`.
- Preferencias `"permission_prefs"` (`Context.MODE_PRIVATE`) con helpers privados `hasRequestedPermission` / `markPermissionRequested` para recordar si ya se pidió cada permiso.
- `openAppDetailsSettings()` abre `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` con URI `package:<packageName>`.
- `onNotificationSettingsClick` (API 33+): si ya se pidió antes y `shouldShowRequestPermissionRationale` es `false`, abre ajustes de la app; en otro caso marca como pedido y lanza `notificationPermissionLauncher`; por debajo de API 33 abre ajustes de la app.
- `onLocalNetworkPermissionClick`: misma lógica con `ACCESS_LOCAL_NETWORK` y `localNetworkPermissionLauncher`.

Barra superior y acciones:

- `KdeTopAppBar` con título `R.string.pairing_title`, icono `Icons.Default.Menu` (`navIconDescription = R.string.open`) que llama a `onOpenDrawer`.
- Acción de refrescar: `IconButton` con `ic_action_refresh_24dp`, `onClick = viewModel.onRefresh()`.
- Menú de desbordamiento `KdeOverflowMenu` con:
  - `R.string.custom_device_list` → `context.startActivity(Intent(context, CustomDevicesActivity::class.java))`.
  - `R.string.trusted_networks` → lanza `TrustedNetworksActivity` con `trustedNetworksLauncher`.

Contenido:

- Envuelve `PairingScreen` en `Box(fillMaxSize().padding(padding))`.
- `onClick` del dispositivo: `viewModel.getDeviceById(deviceId)?.let(onDeviceClick)`.
- `onWifiSettingsClick`: abre `Settings.ACTION_WIFI_SETTINGS`.
- `onRefresh`: `viewModel.onRefresh()`.

#### `PairingScreen`

```kotlin
@Composable
fun PairingScreen(
    uiState: PairingUiState,
    onClick: (String) -> Unit,
    onWifiSettingsClick: () -> Unit = {},
    onNotificationSettingsClick: () -> Unit = {},
    onLocalNetworkPermissionClick: () -> Unit = {},
    onRefresh: () -> Unit = {}
)
```

- `PullToRefreshBox(isRefreshing = uiState.isRefreshing, onRefresh = onRefresh, state = pullRefreshState)` con `LazyColumn` y `safeDrawingBottomPadding()`.
- Elementos de la lista:
  1. `PairingExplanations`:
     - Si `!uiState.hasLocalNetworkPermission`: fila de aviso `pairing_missing_local_network_permission` clicable → `onLocalNetworkPermissionClick`.
     - Si `!uiState.hasNotificationsPermission`: fila `no_notifications` clicable → `onNotificationSettingsClick`.
     - Si falta cualquiera de los dos permisos anteriores, no muestra más explicaciones (`return`).
     - Si `uiState.hasDuplicateNames`: `DuplicateNamesWarning` (`pairing_duplicate_names`).
     - Si `uiState.available.isNotEmpty() || uiState.connected.isNotEmpty() || uiState.isWifiAvailable`:
       - Si `isTrustedNetwork`: fila `pairing_description`.
       - Si no: fila de aviso `on_non_trusted_message`.
     - En otro caso: fila `no_wifi` con icono `ic_wifi` clicable → `onWifiSettingsClick`.
  2. `SectionHeader(R.string.category_connected_devices)`: si `uiState.connected.isEmpty()` muestra `EmptyPlaceholder` (`device_list_empty`); si no, tarjetas `CardContent`.
  3. Si `uiState.available.isNotEmpty()`: `SectionHeader(R.string.category_not_paired_devices)` y tarjetas.
  4. Si `uiState.remembered.isNotEmpty()`: `SectionHeader(R.string.category_remembered_devices)` y tarjetas.
- Cada tarjeta `KdeCard` clicable llama a `onClick(device.id)` y muestra icono vectorial (`device.icon` si `> 0`), nombre (`device.name`) y, si `device.summaryRes > 0`, resumen en rojo (`Color(0xFFCC2222)`), por ejemplo `protocol_version_newer` calculado en `toUiModel()`.
- También expone `PairingExplanationRow`, `DuplicateNamesWarning` y `EmptyPlaceholder` como composables públicos.

#### `PairingViewModel`

```kotlin
class PairingViewModel(application: Application) : AndroidViewModel(application)
```

- `pairingUiState: StateFlow<PairingUiState>` inicializado con todos los booleanos en `false` y listas vacías.
- `allDevices: List<Device>` interno para `getDeviceById(deviceId: String): Device?`.
- `updateConnectivity(isWifiAvailable: Boolean, isTrustedNetwork: Boolean)`.
- `updatePermissions(hasNotificationsPermission: Boolean, hasLocalNetworkPermission: Boolean)`.
- `updateDevices(devices: Collection<Device>)`: lanza en `viewModelScope` con `Dispatchers.Default`, guarda `allDevices`, recorre cada dispositivo con `device.isReachable || device.isPaired`, llama a `device.toUiModel()` y clasifica:
  - `isReachable && isPaired` → `connected`.
  - `isReachable && !isPaired` → `available`.
  - `!isReachable && isPaired` → `remembered`.
  - Detecta nombres duplicados con un `HashSet<String>` (`hasDuplicateNames`).
  - Actualiza el estado con las tres listas y `hasDuplicateNames`.
- `onRefresh()`: pone `isRefreshing = true`, llama a `BackgroundService.ForceRefreshConnections(getApplication())`, lanza en `viewModelScope` y tras `delay(1500)` pone `isRefreshing = false`.

#### `PairingUiState`

```kotlin
data class PairingUiState(
    val isWifiAvailable: Boolean,
    val hasNotificationsPermission: Boolean,
    val hasLocalNetworkPermission: Boolean,
    val isTrustedNetwork: Boolean,
    val hasDuplicateNames: Boolean,
    val connected: List<DeviceUiModel>,
    val available: List<DeviceUiModel>,
    val remembered: List<DeviceUiModel>,
    val isRefreshing: Boolean = false
)
```

`DeviceUiModel` (`id`, `icon`, `name`, `summaryRes`, `isReachable`, `isPaired`) se construye en `Device.toUiModel()` con `summaryRes = if (compareProtocolVersion() > 0) R.string.protocol_version_newer else 0`.

---

### 3.2 `DeviceRoute` / `DeviceViewModel` / `PluginsScreen` / `DeviceErrorScreen` / `DevicePairingScreen`

Archivos:

- `ui/compose/screen/device/DeviceRoute.kt`
- `ui/compose/screen/device/DeviceViewModel.kt`
- `ui/compose/screen/device/PluginsScreen.kt`
- `ui/compose/screen/device/DeviceErrorScreen.kt`
- `ui/compose/screen/device/DevicePairingScreen.kt`
- Diálogo de permisos: `ui/compose/components/PluginPermissionDialog.kt`, `plugins/PluginDialogSpec.kt`.

#### `DeviceRoute`

```kotlin
@Composable
fun DeviceRoute(
    deviceId: String,
    onOpenDrawer: () -> Unit,
    onNavigateToOverview: () -> Unit,
    viewModel: DeviceViewModel = viewModel(),
)
```

Estado y ciclo de vida:

- `device = remember(deviceId) { KdeConnect.getInstance().getDevice(deviceId) }`. Si es `null`, ejecuta `LaunchedEffect(deviceId) { onNavigateToOverview() }` y no compone UI.
- Observa `device.nameFlow`, `device.isReachableFlow`, `viewModel.isRefreshing` y `viewModel.pairingErrorMessage` con `collectAsStateWithLifecycle()`.
- `refreshState = remember { mutableIntStateOf(0) }`; `requestRefresh()` publica un incremento en el `Handler` principal para recomponer y releer estado mutable del `Device`.
- `pairingCallback` (`PairingHandler.PairingCallback`):
  - `incomingPairRequest()` → `requestRefresh()`.
  - `pairingSuccessful()`: si `AccessibilityManager.isEnabled`, envía un `AccessibilityEvent.TYPE_ANNOUNCEMENT` con texto `R.string.pair_succeeded` (API 33+ con constructor; antes con `obtain`), y hace `requestRefresh()`.
  - `pairingFailed(error)` → en hilo principal `viewModel.setPairingErrorMessage(error)` e incrementa `refreshState`.
  - `unpaired(device)` → en hilo principal limpia el mensaje de error e incrementa `refreshState`.
- `pluginsChangedListener` (`Device.PluginsChangedListener`) llama a `requestRefresh()`.
- `DisposableEffect(device)` registra ambos listeners y al liberar los elimina, pone `viewModel.setRefreshing(false)` y limpia los callbacks del `Handler`.
- `LaunchedEffect(device, refreshKey)` llama a `device.hidePairingNotification()` en cada refresco relevante.
- `pairStatus = device.pairStatus`.
- `subtitle` (solo si `device.isPaired && isReachable`): combina:
  - Batería (`BatteryPlugin.remoteBatteryInfo`): texto de carga/carga baja/estado normal con `currentCharge`.
  - Conectividad (`ConnectivityReportPlugin.remoteConnectivityInfo`): tipos de red distintos separados por `", "`.
  - Si ambos existen: `"$batteryStatus  •  $connectivityStatus"`; si solo uno, ese texto; si ninguno, `null`.
- `refreshDevicesAction`: `BackgroundService.ForceRefreshConnections(context)`, `viewModel.setRefreshing(true)`, lanza coroutine y tras `1500 ms` `viewModel.setRefreshing(false)`.

Barra superior (`KdeTopAppBar`):

- `title = deviceName`, `subTitle = subtitle`.
- Icono `Icons.Default.Menu` → `onOpenDrawer`.
- Menú de desbordamiento (`KdeOverflowMenu`):
  1. Si `isReachable`: entradas de `device.loadedPlugins.values.flatMap { it.getUiMenuEntries() }`; cada una llama `entry.onClick(activity)`.
  2. Si `device.isPaired || isReachable`: `R.string.device_menu_plugins` → abre `PluginSettingsActivity.createIntent(context, deviceId)`.
  3. Si `isReachable`: `R.string.encryption_info_title` → muestra diálogo de cifrado.
  4. Si `device.isPaired`: `R.string.device_menu_unpair` → `device.unpair()` y `onNavigateToOverview()`.
  5. Si `pairStatus == PairingHandler.PairState.Requested`: `R.string.cancel_pairing` → `device.cancelPairing()` y `requestRefresh()`.

Cuerpo según `pairStatus`:

- `PairState.Paired`:
  - Si `isReachable`: `PluginsScreen` con:
    - `pluginsWithButtons = device.loadedPlugins.values.flatMap { it.getUiButtons() }`
    - `pluginsNeedPermissions = device.pluginsWithoutPermissions.values.filter { device.isPluginEnabled(it.pluginKey) }`
    - `pluginsNeedOptionalPermissions = device.pluginsWithoutOptionalPermissions.values.filter { device.isPluginEnabled(it.pluginKey) }`
    - `onButtonClick = { activity?.let { it.onClick } }`
    - `actionNeedPermissions` / `actionNeedOptionalPermissions` guardan un `PermissionDialogTarget(plugin, optional)`.
  - Si no es accesible: `DeviceErrorScreen(message = R.string.unreachable_description, isRefreshing, onRefresh = refreshDevicesAction)`.
- Cualquier otro estado (`NotPaired`, `Requested`, `RequestedByPeer`):
  - Si `!isReachable`: `DeviceErrorScreen(message = R.string.unreachable_unpaired_description, isRefreshing, onRefresh = refreshDevicesAction)`.
  - Si `isReachable`: `DevicePairingScreen(pairStatus, verificationKey = device.verificationKey ?: "", pairMessage = pairingErrorMessage, ...)`:
    - `onRequestPairing`: limpia error, `device.requestPairing()`, `requestRefresh()`.
    - `onAcceptPairing`: `device.acceptPairing()`, `requestRefresh()`.
    - `onRejectPairing`: `device.cancelPairing()`, `onNavigateToOverview()`.

Diálogos:

- `showEncryptionDialog`: `AlertDialog` con título `R.string.encryption_info_title`; muestra huellas `SslHelper.getCertificateHash(SslHelper.certificate)` (local) y `SslHelper.getCertificateHash(device.certificate)` (remota), rótulos `my_device_fingerprint` / `remote_device_fingerprint`, y `protocol_version` + `device.protocolVersion`.
- `permissionDialogTarget`: si no es `null`, obtiene `dialogSpec` (`optionalPermissionExplanationDialog` si `optional`, si no `permissionExplanationDialog`) y monta `PluginDialogHost(dialog, deviceId, pluginKey, onFinished = { permissionDialogTarget = null })`.
  - `PluginDialogHost` renderiza `AlertDialog` con título/mensaje del `PluginDialogSpec` y en el botón positivo ejecuta, según el spec:
    - `permissions` no vacío → `RequestMultiplePermissions`; si `reloadPluginsOnResult` y algún resultado es `true`, `KdeConnect.reloadAllDevicePlugins()`; si API >= Q y `WRITE_EXTERNAL_STORAGE` concedido, lanza `OpenDocumentTree` para elegir carpeta (guarda destino con `ShareDestination.saveStorageLocationPreference`).
    - `intentAction` no vacío → lanza `Intent(action[, uri])`; con `reloadPluginsOnResult` usa `StartActivityForResult` y recarga plugins al volver; captura `ActivityNotFoundException`.
    - `openPluginSettings` y `deviceId != null` → abre `PluginSettingsActivity.createIntent(context, deviceId, pluginKey)`.
    - En otro caso ejecuta `dialog.onPositive?.invoke()`.
    - Al completar llama `dialog.onDismiss?.invoke()` y `onFinished()`.

#### `DeviceViewModel`

Archivo: `ui/compose/screen/device/DeviceViewModel.kt`

```kotlin
class DeviceViewModel : ViewModel() {
    val isRefreshing: StateFlow<Boolean>
    val pairingErrorMessage: StateFlow<String?>
    fun setRefreshing(refreshing: Boolean)
    fun setPairingErrorMessage(message: String?)
}
```

Solo contiene dos `MutableStateFlow` expuestos como `StateFlow`: `_isRefreshing` (inicial `false`) y `_pairingErrorMessage` (inicial `null`).

#### `PluginsScreen`

```kotlin
@Composable
fun PluginsScreen(
    pluginsWithButtons: List<Plugin.PluginUiButton>,
    pluginsNeedPermissions: List<Plugin>,
    pluginsNeedOptionalPermissions: List<Plugin>,
    onButtonClick: (Plugin.PluginUiButton) -> Unit,
    actionNeedPermissions: (plugin: Plugin) -> Unit,
    actionNeedOptionalPermissions: (plugin: Plugin) -> Unit,
)
```

- `Surface` + `Column` con `verticalScroll` y padding superior/inferior (`safeDrawingBottomPadding()`).
- `PluginButtons`: lee `R.integer.plugins_columns` (`2` por defecto, `3` en `values-land` y `values-w820dp`); coloca botones en filas de `numColumns` con `Spacer(weight(1f))` para huecos; cada botón es un `Card` de Material3 clicable con icono (`button.iconRes`) y nombre (`button.name`, `maxLines/minLines = 2`, `18.sp`, ellipsis).
- Si `pluginsNeedPermissions` no está vacía: título `R.string.plugins_need_permission` y una fila clicable por plugin con `plugin.displayName`, `onClick = actionNeedPermissions(plugin)`.
- Si `pluginsNeedOptionalPermissions` no está vacía: título `R.string.plugins_need_optional_permission` y filas clicables con `actionNeedOptionalPermissions(plugin)`.

#### `DeviceErrorScreen`

```kotlin
@Composable
fun DeviceErrorScreen(
    message: String,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
)
```

`PullToRefreshBox` a pantalla completa con fila centrada y `verticalScroll`: icono `ic_error_outline_48dp` tintado y `KdeBodyLargeText(message)`.

#### `DevicePairingScreen`

```kotlin
@Composable
fun DevicePairingScreen(
    pairStatus: PairingHandler.PairState,
    verificationKey: String,
    pairMessage: String? = null,
    onRequestPairing: () -> Unit,
    onAcceptPairing: () -> Unit,
    onRejectPairing: () -> Unit
)
```

- Mensaje principal: `pairMessage ?: when (pairStatus) { NotPaired -> device_not_paired; else -> pair_requested }`.
- Explicación `R.string.pairing_explanation`.
- Si `pairStatus != NotPaired`: clave de verificación con icono `ic_key` y `KdeTitleMediumText(verificationKey)`.
- Si `pairStatus == Requested`: `CircularProgressIndicator` centrado.
- Si `pairStatus == NotPaired`: botón `R.string.request_pairing` a ancho completo → `onRequestPairing`.
- Si `pairStatus == RequestedByPeer`: fila con botones `R.string.pairing_accept` (`onAcceptPairing`) y `R.string.pairing_reject` (`onRejectPairing`).

Estados de `PairingHandler.PairState`: `NotPaired`, `Requested`, `RequestedByPeer`, `Paired`.

---

### 3.3 `SettingsRoute`

Archivo: `ui/compose/screen/settings/SettingsRoute.kt`

```kotlin
@Composable
fun SettingsRoute(onOpenDrawer: () -> Unit)
```

No usa ViewModel. Estado local con `remember { mutableStateOf(...) }`:

- `preferences = DefaultPreferences.get(context)`.
- `deviceName` inicial `DeviceHelper.getDeviceName(context)`.
- `themeValue` desde `ThemeUtil.KEY_APP_THEME` (por defecto `ThemeUtil.DEFAULT_MODE`).
- `bluetoothEnabled` desde `SettingsKeys.KEY_BLUETOOTH_ENABLED` (por defecto `false`).
- `persistentNotificationEnabled` desde `NotificationHelper.isPersistentNotificationEnabled(context)`.
- `customDevicesCount` desde `CustomDevicesActivity.getCustomDeviceList(context).size`.
- `showRenameDialog`, `showThemeDialog`, `showBluetoothPermissionDialog`.

`DisposableEffect(preferences)` registra un `OnSharedPreferenceChangeListener` que actualiza `deviceName` (claves `null` o `KEY_DEVICE_NAME_PREFERENCE`), `themeValue` (`ThemeUtil.KEY_APP_THEME`) y `bluetoothEnabled` (`SettingsKeys.KEY_BLUETOOTH_ENABLED`).

Launchers:

- `customDevicesLauncher` (`StartActivityForResult`): al volver actualiza `customDevicesCount`.
- `trustedNetworksLauncher` (`StartActivityForResult`): al volver ejecuta `BackgroundService.ForceRefreshConnections(context)`.
- `bluetoothPermissionsLauncher` (`RequestMultiplePermissions`): si API >= S y `BLUETOOTH_CONNECT` y `BLUETOOTH_SCAN` son `true`, guarda `KEY_BLUETOOTH_ENABLED = true` y llama a `BackendRefreshHelper.refresh(context)` (que ejecuta `ForceRefreshConnections`).
- `exportLogsLauncher` (`CreateFileResultContract`): al recibir URI abre `contentResolver.openOutputStream(uri)`, en `Dispatchers.IO` ejecuta `Runtime.getRuntime().exec(arrayOf("logcat", "-d"))`, escribe una cabecera `"KDE Connect ${BuildConfig.VERSION_NAME}\n"` y `"Android ${Build.VERSION.RELEASE} (${Build.MANUFACTURER} ${Build.MODEL})\n"` y copia la salida de logcat.

UI (`Scaffold` + `KdeTopAppBar` con título `R.string.settings`, icono menú → `onOpenDrawer`, `LazyColumn`):

- Categoría `R.string.settings`.
- Renombrar (`R.string.settings_rename`, resumen `deviceName`) → `showRenameDialog`.
- Tema (`R.string.theme_dialog_title`, resumen `themeLabel`) → `showThemeDialog`.
- Notificación persistente:
  - API >= O: fila `R.string.setting_persistent_notification_oreo` con resumen `setting_persistent_notification_description` que abre `Intent` con acción `"android.settings.APP_NOTIFICATION_SETTINGS"` y extra `"android.provider.extra.APP_PACKAGE" = packageName`.
  - API < O: `SwitchPreferenceRow` `setting_persistent_notification` que actualiza `persistentNotificationEnabled`, llama a `NotificationHelper.setPersistentNotificationEnabled(context, checked)` y `BackgroundService.instance?.changePersistentNotificationVisibility(checked)`.
- Redes de confianza (`R.string.trusted_networks`, resumen `trusted_networks_desc`) → lanza `TrustedNetworksActivity`.
- Lista de dispositivos personalizados (`R.string.custom_device_list`, resumen `custom_devices_settings_summary` con `customDevicesCount`) → lanza `CustomDevicesActivity`.
- Bluetooth (`R.string.enable_bluetooth`): `SwitchPreferenceRow`:
  - Si API >= S y se activa: comprueba `BLUETOOTH_CONNECT`/`BLUETOOTH_SCAN`; si faltan muestra `showBluetoothPermissionDialog`; si están concedidos guarda `KEY_BLUETOOTH_ENABLED = true` y refresca.
  - En otro caso (API < S o desactivar): guarda el booleano y refresca.
- Exportar registros (`R.string.settings_export_logs`, resumen `settings_export_logs_text`) → lanza `exportLogsLauncher.launch(CreateFileParams("text/plain", "kdeconnect-log.txt"))`; si no hay gestor de archivos captura `ActivityNotFoundException` y muestra toast `R.string.no_file_browser`.
- Categoría `R.string.settings_more_settings_title` y fila deshabilitada (`enabled = false`) con ese título y `R.string.settings_more_settings_text`.
- `HorizontalDivider` final.

Diálogos:

- **Renombrar** (`showRenameDialog`): `AlertDialog` con `OutlinedTextField` inicializado con `deviceName`; al cambiar filtra caracteres inválidos con `DeviceHelper.filterInvalidCharactersFromDeviceName(input)` y limita a `DeviceHelper.MAX_DEVICE_NAME_LENGTH`; si está vacío marca `invalid` y muestra `R.string.invalid_device_name`; confirmar llama a `DeviceHelper.setDeviceName(context, renameText)` y cierra; cancelar cierra.
- **Tema** (`showThemeDialog`): lee `theme_list_v28` (API >= P) o `theme_list`, y `theme_list_values`; lista de `Row` con `RadioButton` clicable; al seleccionar guarda `ThemeUtil.KEY_APP_THEME` y cierra. El cambio se aplica en caliente porque `KdeTheme` escucha esa preferencia.
- **Permiso Bluetooth** (`showBluetoothPermissionDialog`): título `R.string.location_permission_needed_title`, texto `R.string.bluetooth_permission_needed_desc`; confirmar lanza `bluetoothPermissionsLauncher` con `BLUETOOTH_CONNECT` y `BLUETOOTH_SCAN`; cancelar cierra.

---

### 3.4 `AboutRoute` / `AboutScreen` / `AboutKDEScreen` / `LicensesScreen` / `EasterEggScreen`

#### `AboutRoute`

Archivo: `ui/compose/screen/about/AboutRoute.kt`

```kotlin
@Composable
fun AboutRoute(onOpenDrawer: () -> Unit)
```

- Obtiene `applicationAboutData` (`ui/about/ApplicationAboutData.kt`).
- `openUrl(url)` si no es `null`: `context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))`.
- `Scaffold` con `KdeTopAppBar` título `R.string.about`, icono menú → `onOpenDrawer`.
- `AboutScreen` recibe:
  - `onEasterEggTriggered` → abre `EasterEggActivity`.
  - `onReportBugClicked` → `openUrl(aboutData.bugURL)`.
  - `onDonateClicked` → `openUrl(aboutData.donateURL)`.
  - `onSourceCodeClicked` → `openUrl(aboutData.sourceCodeURL)`.
  - `onLicensesClicked` → abre `LicensesActivity`.
  - `onAboutKdeClicked` → abre `AboutKDEActivity`.
  - `onWebsiteClicked` → `openUrl(aboutData.websiteURL)`.

`AboutData` (`ui/about/AboutData.kt`): `name`, `icon`, `versionName`, `bugURL?`, `websiteURL?`, `sourceCodeURL?`, `donateURL?`, `authorsFooterText?`, `authors: List<AboutPerson>`. `applicationAboutData` usa `BuildConfig.VERSION_NAME`, URLs de KDE y la lista de autores.

#### `AboutScreen`

Archivo: `ui/compose/screen/about/AboutScreen.kt`

```kotlin
@Composable
fun AboutScreen(
    aboutData: AboutData,
    onEasterEggTriggered: () -> Unit,
    onReportBugClicked: () -> Unit,
    onDonateClicked: () -> Unit,
    onSourceCodeClicked: () -> Unit,
    onLicensesClicked: () -> Unit,
    onAboutKdeClicked: () -> Unit,
    onWebsiteClicked: () -> Unit
)
```

`LazyColumn` con tres elementos:

1. **`AppInfoCard`**: `ElevatedCard` clicable:
   - Copia `aboutData.versionName` al portapapeles con `ClipData.newPlainText("Version", ...)` y muestra toast `R.string.clipboard_toast`.
   - Detecta triple pulsación rápida: cuenta taps con `tapCount` y `firstTapMillis`; si al tercer tap `SystemClock.elapsedRealtime() - firstTapMillis <= 500`, llama a `onEasterEggTriggered()` y reinicia contadores; si supera 500 ms, reinicia el conteo a 1 con el nuevo instante.
   - Muestra icono `aboutData.icon`, nombre `aboutData.name` y `R.string.version` con `aboutData.versionName`.
2. **`ActionButtons`**: `BoxWithConstraints` + `FlowRow` con celdas de `84.dp`; incluye botones condicionales según URLs no nulas:
   - `report_bug` (`ic_baseline_bug_report_24`) si `bugURL != null`.
   - `donate` (`ic_baseline_attach_money_24`) si `donateURL != null`.
   - `source_code` (`ic_baseline_code_24`) si `sourceCodeURL != null`.
   - `licenses` (`ic_baseline_gavel_24`) siempre.
   - `about_kde` (`ic_kde_24dp`) siempre.
   - `website` (`ic_baseline_web_24`) si `websiteURL != null`.
   - `maxItemsInEachRow` es el total si cabe en el ancho, si no `3`.
3. **`AuthorsCard`**: `ElevatedCard` con título `R.string.authors`, lista de `AboutPerson` (`name` y `task` opcional) y `authorsFooterText` opcional.

#### `AboutKDEScreen`

Archivo: `ui/compose/screen/aboutkde/AboutKDEScreen.kt`

```kotlin
@Composable
fun AboutKDEScreen(contentPadding: PaddingValues = PaddingValues(0.dp))
```

`LazyColumn` con padding horizontal de `16.dp` y vertical derivado de `contentPadding`:

- Cabecera con icono `ic_kde_48dp` tintado y texto `R.string.kde_be_free`.
- Cuatro `HtmlCard` con textos `about_kde_about`, `about_kde_report_bugs_or_wishes`, `about_kde_join_kde`, `about_kde_support_kde`; convierten HTML con `AnnotatedString.fromHtml` (añadiendo `<br>` tras `</p>` y `</h1>`), enlaces con color primario y subrayado.
- Imagen `R.drawable.konqi` de `256.dp` de alto centrada.

Se usa desde `AboutKDEActivity` (que añade un `Scaffold` con `TopAppBar` propio y `onBackPressedDispatcher`).

#### `LicensesScreen`

Archivo: `ui/compose/screen/licenses/LicensesScreen.kt` (eventos en `LicensesEvent.kt`)

```kotlin
@Composable
fun LicensesScreen(
    eventFlow: SharedFlow<LicensesEvent>,
    contentPadding: PaddingValues = PaddingValues(0.dp)
)
```

- Carga `R.raw.license` en `LaunchedEffect` con `withContext(Dispatchers.IO)`, lo parte por `"-".repeat(80)` y descarta fragmentos en blanco.
- Mientras `licenseChunks` está vacío muestra `CircularProgressIndicator` centrado.
- `LazyColumn` con `itemsIndexed`, texto de cada bloque y `HorizontalDivider` entre bloques.
- Escucha `eventFlow`:
  - `LicensesEvent.ScrollToTop` → `listState.animateScrollToItem(0)`.
  - `LicensesEvent.ScrollToBottom` → `animateScrollToItem(licenseChunks.size - 1)` si hay bloques.
- Se usa desde `LicensesActivity`, que emite los eventos desde los botones de su barra superior.

#### `EasterEggScreen`

Archivo: `ui/compose/screen/easteregg/EasterEggScreen.kt`

```kotlin
@Composable
fun EasterEggScreen()
```

- Fondo a pantalla completa (`KDE_ICON_BACKGROUND_COLOR = Color(29, 153, 243)`; `KONQI_BACKGROUND_COLOR = Color(191, 255, 0)`).
- Icono grande (`396.dp`) con rotación animada (`animateFloatAsState` con `tween(300)`) según el acelerómetro (`Sensor.TYPE_ACCELEROMETER`): `currentAngle = (atan2(axisX, axisY) / (PI / 180)).toFloat()`; registro del listener en `ON_RESUME` y baja en `ON_PAUSE` mediante `LifecycleEventObserver`; muestra el ángulo en grados si hay acelerómetro disponible.
- Long press (`detectTapGestures(onLongPress)`) elige un icono aleatorio de una lista interna de `R.drawable.*`; si el icono es `konqi`, cambia el fondo al verde `KONQI_BACKGROUND_COLOR`, si no al azul KDE.
- Ajusta el estilo de barras del sistema con `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` en `LaunchedEffect(backgroundColor)`: usa `SystemBarStyle.dark` para el fondo azul KDE y `SystemBarStyle.light` para el fondo verde (Konqi).
- Se usa desde `EasterEggActivity`, que fija orientación `SCREEN_ORIENTATION_NOSENSOR`.

---

### 3.5 `TrustedNetworksScreen`

Archivo: `ui/compose/screen/trustednetworks/TrustedNetworksScreen.kt`

```kotlin
@Composable
fun TrustedNetworksScreen(onNavigateUp: () -> Unit)
```

Estado local:

- `helper = remember(context) { TrustedNetworkHelper(context.applicationContext) }`.
- `networks = remember { mutableStateListOf<String>().apply { addAll(helper.trustedNetworks) } }`.
- `allowAll` inicial `helper.allNetworksAllowed`.
- `showLocationPermissionDialog`, `networkToDelete`, `currentSsid = runCatching { helper.getCurrentSSID() }.getOrNull()`.
- `reloadCurrentSsid()` vuelve a leer el SSID actual con `runCatching`.
- `locationPermissionLauncher` (`RequestPermission` `ACCESS_FINE_LOCATION`): si concede, desactiva `allNetworksAllowed` (`false`), actualiza `allowAll = false` y recarga SSID.

UI (`Scaffold` + `KdeTopAppBar` con título `R.string.trusted_networks`, icono `ArrowBack`, `onNavigateUp`):

- `SwitchPreferenceRow` `R.string.allow_all_networks_text`:
  - Si `helper.hasPermissions`: guarda `helper.allNetworksAllowed = checked`, actualiza `allowAll` y recarga SSID.
  - Si no hay permiso: pone `allowAll = true` y muestra `showLocationPermissionDialog`.
- `HorizontalDivider`.
- Cuerpo:
  - Si `allowAll`: no muestra redes (comentario: no se usan mientras todas están permitidas).
  - Si `networks.isEmpty()`: texto centrado `R.string.empty_trusted_networks_list_text`.
  - Si no: `LazyColumn` de redes; cada fila clicable guarda `networkToDelete = network`; `HorizontalDivider` por fila.
- Si `!allowAll && ssid != null && ssid !in networks`: botón `R.string.add_trusted_network` formateado con el SSID; al pulsar añade la red a `networks` y persiste `helper.trustedNetworks = networks.toList()`.
- Diálogo de permiso de ubicación: título `R.string.location_permission_needed_title`, texto `R.string.location_permission_needed_desc`; OK lanza `locationPermissionLauncher` con `ACCESS_FINE_LOCATION`; cancelar cierra.
- Diálogo de borrado (`networkToDelete`): texto literal en inglés `"Delete $network ?"`; botón `"Yes"` elimina de `networks`, persiste y recarga SSID; botón `"No"` cierra.

`TrustedNetworkHelper` (`helpers/TrustedNetworkHelper.kt`) persiste en `DefaultPreferences`:

- Clave `trusted_network_preference`, SSIDs separados por `"\u0000"`.
- Clave `trust_all_network_preference`, por defecto `true` (y `allNetworksAllowed` devuelve `true` automáticamente si no hay permiso de ubicación).
- `hasPermissions` comprueba `ACCESS_FINE_LOCATION`; `getCurrentSSID()` lee `WifiManager.connectionInfo` y devuelve `null` si el estado no es `COMPLETED`, si es `<unknown ssid>` o está vacío.

---

### 3.6 `CustomDevicesScreen` / `CustomDevicesViewModel`

Archivos:

- `ui/compose/screen/customdevices/CustomDevicesScreen.kt`
- `ui/compose/screen/customdevices/CustomDevicesViewModel.kt`
- Actividad contenedora: `ui/CustomDevicesActivity.kt`

#### `CustomDevicesRoute` y `CustomDevicesScreen`

```kotlin
@Composable
fun CustomDevicesRoute(
    onNavigateUp: () -> Unit,
    viewModel: CustomDevicesViewModel = viewModel()
)
```

`CustomDevicesRoute`:

- Observa `viewModel.uiState` con `collectAsStateWithLifecycle()`.
- Crea `snackbarHostState` y recolecta `viewModel.uiEvents`: para `UiEvent.ShowUndoSnackbar(deletedHost)` muestra snackbar con mensaje `R.string.custom_device_deleted`, acción `R.string.undo`, `SnackbarDuration.Long`; si el resultado es `SnackbarResult.ActionPerformed`, llama a `viewModel.restoreDevice(event.deletedHost)`.
- Llama a `CustomDevicesScreen` (composable privado) con callbacks a `openAddDialog`, `openEditDialog`, `onDeviceDismissed`, `onDialogConfirmed`, `onDialogDismissed`.

`CustomDevicesScreen` (privado):

- `Scaffold` con `KdeTopAppBar` título `R.string.custom_devices_settings`, icono de navegación por defecto (`ArrowBack`), `onNavigateUp`; `FloatingActionButton` con icono `Add` y descripción `R.string.add_device_dialog_title`; `SnackbarHost`.
- Placeholder animado (`AnimatedVisibility`) cuando `uiState.devices.isEmpty()` con `R.string.custom_device_list_help` centrado.
- `LazyColumn` de dispositivos: cada fila es `SwipeToDismissBox` con fondo `errorContainer` e icono `Delete`; al descartar llama `onDeviceDismissed(model.id)`. Contenido clicable (abre edición): `model.host.toString()` y estado de ping:
  - `PingState.InProgress` → `R.string.ping_in_progress`.
  - `PingState.Success(latencyMs)` → `R.string.ping_result` con latencia.
  - `PingState.Failed` → `R.string.ping_failed`.
- Si `uiState.dialogState !is DialogState.Hidden`: `AddEditDeviceDialog` con `AlertDialog`, título `R.string.add_device_dialog_title`, `OutlinedTextField` (etiqueta `R.string.add_device_hint`, texto inicial según `AddingNew`/`Editing`, `rememberSaveable`), errores `R.string.device_host_invalid` / `R.string.device_host_duplicate`; confirmar llama a `onConfirm(text)` que devuelve `SaveResult` (`Success`, `InvalidHost`, `Duplicate`); cancelar `onDismiss`.

#### `CustomDevicesViewModel`

```kotlin
class CustomDevicesViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application)
```

Tipos:

- `PingState`: `InProgress`, `Success(latencyMs: Long)`, `Failed`.
- `DeviceHostUiModel(host: DeviceHost, id: String = UUID.randomUUID().toString(), pingState: PingState = PingState.InProgress)`.
- `DialogState`: `Hidden`, `AddingNew`, `Editing(editId: String, initialText: String)`.
- `CustomDevicesUiState(devices: List<DeviceHostUiModel> = emptyList(), dialogState: DialogState = DialogState.Hidden)`.
- `UiEvent.ShowUndoSnackbar(deletedHost: String)`.
- `SaveResult`: `Success`, `InvalidHost`, `Duplicate`.

Comportamiento:

- Preferencias `"${application.packageName}_preferences"` (`MODE_PRIVATE`), clave `CustomDevicesActivity.KEY_CUSTOM_DEVICE_LIST_PREFERENCE = "device_list_preference"`, valores separados por `CustomDevicesActivity.IP_DELIM = ","`.
- En `init`: carga `CustomDevicesActivity.getCustomDeviceList(application)`, mapea a `DeviceHostUiModel`, ordena por `host.toString()`, restaura el diálogo desde `SavedStateHandle` y lanza un ping por cada host.
- `uiEvents`: `Channel<UiEvent>(Channel.BUFFERED)` expuesto con `receiveAsFlow()`.
- `openAddDialog()`: guarda `KEY_OPEN_DIALOG_HOST = "open_dialog_host"` como `""` en `SavedStateHandle` y pone `DialogState.AddingNew`.
- `openEditDialog(id)`: busca el modelo; guarda el host en `SavedStateHandle` y abre `DialogState.Editing(editId = id, initialText = host)`.
- `onDialogDismissed()`: elimina la clave y oculta el diálogo.
- `onDialogConfirmed(rawInput)`: hace `trim()` y valida con `DeviceHost.toDeviceHostOrNull`; `InvalidHost` si falla. En `Editing`: si no cambió el texto oculta con éxito; si hay duplicado (otro id con mismo host) devuelve `Duplicate`; si no, sustituye por `DeviceHostUiModel(host)` y reordena. En `AddingNew`: comprueba duplicado y añade. Persiste la lista y lanza `triggerPingFor(host)` cuando hay cambios; limpia la clave de `SavedStateHandle` si el diálogo quedó oculto.
- `onDeviceDismissed(id)`: elimina el modelo, persiste y emite `ShowUndoSnackbar(deletedHost)` si existía.
- `restoreDevice(deletedHost)`: valida con `DeviceHost.toDeviceHostOrNull`, evita duplicados, añade y ordena, persiste y lanza ping.
- `triggerPingFor(host)`: `host.checkReachable { ... }`; lee `host.ping?.latency` y actualiza `PingState.Success(latencyMs)` o `Failed` en los modelos con el mismo `host.toString()`.
- `restoreDialogState(devices)`: si hay host guardado vacío → `AddingNew`; si coincide con un modelo → `Editing`; si no, limpia la clave y devuelve `Hidden`.

`CustomDevicesActivity` expone además el método estático `getCustomDeviceList(context): ArrayList<DeviceHost>` que lee y ordena la lista desde las preferencias.

---

### 3.7 `ShareScreen` / `ShareActivity`

Archivo de pantalla: `ui/compose/screen/share/ShareScreen.kt`
Actividad contenedora: `plugins/share/ShareActivity.kt`

#### `ShareScreen`

```kotlin
@Composable
fun ShareScreen(
    devices: List<DeviceUiModel>,
    intentHasUrl: Boolean,
    isRefreshing: Boolean,
    onDeviceClick: (String) -> Unit,
    onRefresh: () -> Unit
)
```

- Título de sección: si `intentHasUrl`, `"${unreachable_device_url_share_text} ${share_to}"`; si no, `share_to`.
- `PullToRefreshBox(isRefreshing, onRefresh)` con `LazyColumn`, padding horizontal `8.dp`, superior `4.dp` y `safeDrawingBottomPadding()`.
- `SectionHeader(title)` y tarjetas `KdeCard` por dispositivo (`key = device.id`), con icono vectorial (`device.icon`), nombre (`device.name`) y, si `!device.isReachable`, texto rojo `R.string.runcommand_notreachable`.
- Clic en tarjeta → `onDeviceClick(device.id)`.

#### `ShareActivity`

```kotlin
class ShareActivity : ComposeActivity()
```

- Sin ViewModel; estado con `mutableStateOf`: `isRefreshing`, `uiDevices: List<DeviceUiModel>`, `intentHasUrl`, y variable no Compose `shareStarted`.
- `refreshDevicesAction()`: `isRefreshing = true`, `BackgroundService.ForceRefreshConnections(this)`, `lifecycleScope.launch { delay(1500); isRefreshing = false }`.
- `updateDeviceList()`:
  - Si `intent.action` no es `ACTION_SEND` ni `ACTION_SEND_MULTIPLE`, llama a `finish()`.
  - Lee todos los dispositivos de `KdeConnect.getInstance().devices.values`.
  - `intentHasUrl = IntentHelper.parseIntentUrls(intent).isNotEmpty()`.
  - Filtra por `device.isPaired && (intentHasUrl || device.isReachable) && device.isPluginEnabled(Plugin.getPluginKey(SharePlugin::class.java))` y mapea con `toUiModel()`.
- `shareToDeviceAndFinish(deviceId, intent)`:
  - Guard `shareStarted` para evitar compartir dos veces.
  - Busca el dispositivo; si no existe: toast `unknown_device` y `finish()`.
  - Si no es accesible: si el intent tiene URLs (`IntentHelper.parseIntentUrls`), las guarda para entrega futura con `storeUrlForFutureDelivery(device, urls.toSet())` (clave `KEY_UNREACHABLE_URL_LIST + device.deviceId` = `"key_unreachable_url_list" + deviceId` en `DefaultPreferences`, `StringSet`) y muestra toast `unreachable_share_toast`; si no hay URLs, toast `error_not_reachable`; termina con `finish()`.
  - Si es accesible: `device.getPlugin<SharePlugin>()?.share(intent) { runOnUiThread(this::finish) } ?: finish()`. `SharePlugin.share` decide entre `sendFiles` (streams), `sendUrls` (URLs) o `sendText` (`Intent.EXTRA_TEXT`).
- `onCreate` restaura `shareStarted` desde `savedInstanceState` (`KEY_SHARE_STARTED = "share_started"`), monta `setComposeContent` con `Scaffold` y `KdeTopAppBar` título `share_to`, icono `ArrowBack` → `onBackPressedDispatcher.onBackPressed()`, acción refrescar (`ic_action_refresh_24dp`) → `refreshDevicesAction()`; contenido `ShareScreen`.
- `onStart`:
  - Obtiene `deviceId = intent.getStringExtra(EXTRA_DEVICE_ID)` (`"deviceId"`); si API >= Q y es `null`, usa `intent.getStringExtra(Intent.EXTRA_SHORTCUT_ID)`.
  - Si hay `deviceId`, comparte directamente con `shareToDeviceAndFinish`.
  - Si no, registra callback de lista `"ShareActivity"`, llama a `BackgroundService.ForceRefreshConnections(this)` y `updateDeviceList()`.
- `onSaveInstanceState`: guarda `share_started`.
- `onStop`: elimina el callback `"ShareActivity"`.
- Intent filters en manifiesto: `ACTION_SEND` y `ACTION_SEND_MULTIPLE` con `mimeType=*/*` y categoría `DEFAULT`; `ShareChooserTargetService` inyecta `EXTRA_DEVICE_ID` para Direct Share.

---

## 4. `PluginSettingsActivity` y ajustes de plugins

### 4.1 `PluginSettingsActivity`

Archivo: `ui/PluginSettingsActivity.kt`

```kotlin
class PluginSettingsActivity : ComposeActivity()
```

- Extras:
  - `EXTRA_DEVICE_ID = "deviceId"` (obligatorio; si falta, lanza `RuntimeException("You must start DeviceSettingActivity using an intent that has a $EXTRA_DEVICE_ID extra")`).
  - `EXTRA_PLUGIN_KEY = "pluginKey"` (opcional; abre directamente el detalle de ese plugin).
  - `STATE_OPEN_PLUGIN_KEY = "openPluginKey"` (clave leída de `savedInstanceState` para decidir si se puede restaurar el plugin abierto).
- `createIntent(context, deviceId, pluginKey? = null)` construye el `Intent` con `deviceId` y, si existe, `pluginKey`.
- En `onCreate`:
  - Lee `settingsDeviceId = intent.getStringExtra(EXTRA_DEVICE_ID)`.
  - `savedOpenPluginKey = savedInstanceState?.getString(STATE_OPEN_PLUGIN_KEY)`.
  - `canRestore = savedOpenPluginKey == null || KdeConnect.getInstance().getDevice(settingsDeviceId)?.getPluginIncludingWithoutPermissions(savedOpenPluginKey) != null`.
  - `initialPluginKey = if (canRestore) intent.getStringExtra(EXTRA_PLUGIN_KEY) else null`.
  - `setComposeContent { PluginSettingsRoute(deviceId = settingsDeviceId, initialPluginKey = initialPluginKey, onFinish = { finish() }) }`.
- Sin ViewModel; el estado interno de lista/detalle vive en `PluginSettingsRoute` con `rememberSaveable`.

### 4.2 `PluginSettingsRoute`

Archivo: `ui/compose/screen/pluginsettings/PluginSettingsRoute.kt`

```kotlin
@Composable
fun PluginSettingsRoute(
    deviceId: String,
    initialPluginKey: String?,
    onFinish: () -> Unit,
)
```

- Obtiene `device = remember(deviceId) { KdeConnect.getInstance().getDevice(deviceId) }`; si es `null`, `LaunchedEffect(deviceId) { onFinish() }` y no compone nada.
- Estado: `selectedPluginKey = rememberSaveable { mutableStateOf(initialPluginKey) }`, `openedFromList = rememberSaveable { mutableStateOf(false) }`, `refreshState = remember { mutableIntStateOf(0) }`.
- `requestRefresh` incrementa `refreshState` en el hilo principal mediante un `Handler`.
- Observa `device.isReachableFlow` y registra un `Device.PluginsChangedListener` con `DisposableEffect(device)` que llama a `requestRefresh()`; al liberar elimina el listener y los callbacks del `Handler`.
- `showStatsDialog` (`remember { mutableStateOf(false) }`).
- Si `selectedPluginKey == null` → `PluginSettingsListScreen(...)`; si no → `PluginSettingsDetailScreen(...)`.

#### `PluginSettingsListScreen` (privado)

- Título `KdeTopAppBar`: `R.string.device_menu_plugins`, icono `ArrowBack` (`onBack = onFinish`), acción de menú `PluginStatsMenu` si `Build.VERSION.SDK_INT > Build.VERSION_CODES.N` (estrictamente mayor que N).
- Obtiene `pluginKeys = remember(refreshKey) { PluginFactory.sortPluginList(device.supportedPlugins) }`; `isPaired = device.isPaired`.
- `LazyColumn` de plugins; por cada key:
  - `info = PluginFactory.getPluginInfo(key)`.
  - `enabled = device.isPluginEnabled(key)`.
  - `canOpenSettings = enabled && info.hasSettings && isReachable && isPaired`.
  - `PreferenceRow` con título `info.displayName`, resumen `info.description`, `onClick`:
    - Si `canOpenSettings`: `onOpenPlugin(key)`.
    - Si no: `onTogglePlugin(key, !enabled)` (la fila también alterna el plugin).
  - `trailing`: `Switch(checked = enabled, onCheckedChange = { onTogglePlugin(key, it) })`.
  - `HorizontalDivider`.
- `onTogglePlugin` en la ruta ejecuta `device.setPluginEnabled(key, enabled)` y `requestRefresh()`.

#### `PluginSettingsDetailScreen` (privado)

- Título `R.string.plugin_settings_with_name` con `title = plugin?.displayName ?: PluginFactory.getPluginInfo(pluginKey).displayName`.
- `KdeTopAppBar` con `ArrowBack`:
  - `onBack`: si `openedFromList`, vuelve a poner `selectedPluginKey = null` y `openedFromList = false`; si se abrió directamente con `initialPluginKey`, llama a `onFinish()`.
- Acción de estadísticas si `Build.VERSION.SDK_INT > Build.VERSION_CODES.N`.
- Si `plugin == null`: texto centrado con `plugin_settings_with_name`.
- Si no: `PluginSettingsContent(plugin)` con el despacho por tipo.

#### `PluginSettingsContent` (privado)

Despacha por tipo de plugin:

| Plugin | Pantalla |
|---|---|
| `ClipboardPlugin` | `ClipboardPluginSettingsScreen(plugin)` |
| `PresenterPlugin` | `PresenterPluginSettingsScreen(plugin)` |
| `RemoteKeyboardIMEPlugin` | `RemoteKeyboardIMEPluginSettingsScreen(plugin)` |
| `DigitizerPlugin` | `DigitizerPluginSettingsScreen(plugin)` |
| `MousePadPlugin` | `MousePadPluginSettingsScreen(plugin)` |
| `MprisPlugin` | `MprisPluginSettingsScreen(plugin)` |
| `RunCommandPlugin` | `RunCommandPluginSettingsScreen(plugin)` |
| `NotificationsPlugin` | `NotificationsPluginSettingsScreen(plugin)` |
| `SharePlugin` | `SharePluginSettingsScreen(plugin)` |
| `FindMyPhonePlugin` | `FindMyPhonePluginSettingsScreen(plugin)` |
| `SftpPlugin` | `SftpPluginSettingsScreen(plugin)` |
| `SMSPlugin` | `SmsPluginSettingsScreen(plugin)` |
| `TelephonyPlugin` | `TelephonyPluginSettingsScreen(plugin)` |
| Otro | Texto centrado con `plugin_settings_with_name` |

#### Diálogo de estadísticas

- Si `showStatsDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N`: obtiene `DeviceStats.getStatsForDevice(deviceId)`, muestra `AlertDialog` título `R.string.plugin_stats`, texto en `SelectionContainer` y botón `R.string.ok`.
- Se abre desde `PluginStatsMenu` → `KdeOverflowMenu` con item `R.string.plugin_stats`.

### 4.3 Pantallas de ajustes por plugin

Archivos en `ui/compose/screen/pluginsettings/`:

- `SimplePluginSettingsScreens.kt`: Clipboard, Presenter, RemoteKeyboardIME, Digitizer, MousePad, MPRIS, RunCommand, SMS, Telephony.
- `NotificationsPluginSettingsScreen.kt`: Notifications.
- `SharePluginSettingsScreen.kt`: Share.
- `FindMyPhonePluginSettingsScreen.kt`: FindMyPhone.
- `SftpPluginSettingsScreen.kt`: SFTP.

Las preferencias se leen con `rememberBooleanPreference`, `rememberStringPreference`, `rememberIntPreference` (`compose/preferences/PreferencesState.kt`), que se recomponen al cambiar cualquier preferencia del `SharedPreferences` correspondiente (`Plugin.preferences`).

#### `ClipboardPluginSettingsScreen(plugin: Plugin)`

- Preferencias `PER_DEVICE` (`ClipboardPlugin.settingsScope = PER_DEVICE`).
- Interruptor `clipboard_preference_key_skip_sensitive` (por defecto `false`): `clipboard_preference_title_skip_sensitive` / resumen `clipboard_preference_summary_skip_sensitive`.
- Guarda con `prefs.edit { putBoolean(key, it) }`.

#### `PresenterPluginSettingsScreen(plugin: Plugin)`

- Interruptor `pref_presenter_enable_volume_keys` (por defecto `true`): `pref_presenter_enable_volume_keys_title` / summary.
- `SliderPreferenceRow` `pref_presenter_sensitivity` (por defecto `50`): `pref_presenter_sensitivity_title`.
- `APP_WIDE`.

#### `RemoteKeyboardIMEPluginSettingsScreen(plugin: Plugin)`

- Interruptor `remotekeyboard_editing_only` (por defecto `true`): `remotekeyboard_editing_only_title`.
- `APP_WIDE`.

#### `DigitizerPluginSettingsScreen(plugin: Plugin)`

- Interruptor `digitizer_preference_key_hide_draw_button` (por defecto `false`): `digitizer_preference_title_hide_draw_button` / summary.
- `ListPreferenceRow` `digitizer_preference_key_draw_button_side` con arrays `digitizer_preference_entries_draw_button_side` / `values_draw_button_side` y valor por defecto `digitizer_preference_value_default_draw_button_side`.
- `APP_WIDE`.

#### `MousePadPluginSettingsScreen(plugin: MousePadPlugin)`

Controles en una `LazyColumn`:

- `ListPreferenceRow` para taps de uno, dos y tres dedos: claves `mousepad_single_tap_key`, `mousepad_double_tap_key`, `mousepad_triple_tap_key`, con arrays `mousepad_tap_entries` / `mousepad_tap_values`; valores por defecto `mousepad_default_single`, `mousepad_default_double`, `mousepad_default_triple`.
- `ListPreferenceRow` sensibilidad `mousepad_sensitivity_key` (arrays `mousepad_sensitivity_entries` / `values`; defecto `mousepad_default_sensitivity`).
- `ListPreferenceRow` perfil de aceleración `mousepad_acceleration_profile_key` (arrays `mousepad_acceleration_profile_entries` / `values`; defecto `mousepad_default_acceleration_profile`).
- `SwitchPreferenceRow` dirección de scroll `mousepad_scroll_direction` (por defecto `false`).
- `SliderPreferenceRow` sensibilidad de scroll `mousepad_scroll_sensitivity` (por defecto `100`).
- `SwitchPreferenceRow` ratón por giroscopio `gyro_mouse_enabled` (por defecto `false`).
- `SliderPreferenceRow` sensibilidad giroscopio `gyro_mouse_sensitivity` (por defecto `100`).
- `SwitchPreferenceRow` botones de ratón `mousepad_mouse_buttons_enabled_pref` (por defecto `true`).
- `SwitchPreferenceRow` "Drag and drop behavior": `mousepad_doubletap_drag_enabled_pref` (por defecto `true`), resumen `double_tap_to_drag` si activo o `hold_to_drag` si desactivado.
- Categoría `LongSummaryPreferenceCategory` `sendkeystrokes_pref_category_title` / `sendkeystrokes_pref_category_summary`:
  - `SwitchPreferenceRow` `pref_sendkeystrokes_enabled` (por defecto `true`).
  - `SwitchPreferenceRow` `pref_send_safe_text_immediately` (por defecto `true`).
  - `SwitchPreferenceRow` `pref_mousepad_show_keyboard` (clave de recurso; por defecto `false` en la pantalla, `MousePadActivity` usa por defecto `true` al leer la cadena literal `"pref_mousepad_show_keyboard"`).
- Si `plugin.device.deviceType == DeviceType.TV`: categoría `pref_plugin_bigscreen` con:
  - `SwitchPreferenceRow` `pref_bigscreen_show_back` (`true`).
  - `SwitchPreferenceRow` `pref_bigscreen_show_home` (`true`).
  - `SwitchPreferenceRow` `pref_bigscreen_show_close` (`true`).
  - `SwitchPreferenceRow` `pref_bigscreen_hide_mouse_input` (`false`).
- `APP_WIDE`.

#### `MprisPluginSettingsScreen(plugin: Plugin)`

- `ListPreferenceRow` tiempo de avance/retroceso `mpris_time_key` (arrays `mpris_time_entries` / `mpris_time_entries_values`; defecto `mpris_time_default`), títulos/resúmenes `mpris_time_settings_title` / `mpris_time_settings_summary`.
- `SwitchPreferenceRow` `mpris_notification_key` (`true`).
- `SwitchPreferenceRow` `mpris_keepwatching_key` (`true`).
- `SwitchPreferenceRow` `pref_mpris_volume_control_key` (`true`).
- `APP_WIDE`.

#### `RunCommandPluginSettingsScreen(plugin: Plugin)`

- `LongSummaryPreferenceCategory` `runcommand_category_device_controls_title` / `runcommand_device_controls_summary`.
- `SwitchPreferenceRow` `set_runcommand_name_as_title` (por defecto `true`), resumen literal `"Name -> title"` si activo o `"Name -> subtitle"` si no.
- `APP_WIDE`.

#### `NotificationsPluginSettingsScreen(plugin: Plugin)`

- `SwitchPreferenceRow` `pref_notification_screen_off_key` (por defecto `false`): `show_notification_if_screen_off`.
- `HorizontalDivider`, texto `filter_apps_info`, campo `OutlinedTextField` de búsqueda (etiqueta `android.R.string.search_go`).
- Carga en `LaunchedEffect(Unit)` con `withContext(Dispatchers.IO)` la lista de apps instaladas (`loadInstalledApps`):
  - Filtra apps que pueden postear notificaciones (`canPostNotifications`: por debajo de TIRAMISU o targetSdk < TIRAMISU siempre `true`; en TIRAMISU+ comprueba que la app declare `POST_NOTIFICATIONS` en `requestedPermissions`, con fallback `true` si `NameNotFoundException`).
  - Incluye apps de perfiles de trabajo mediante `LauncherApps.getActivityList` y `UserManager.userProfiles`.
  - Ordena por nombre.
  - Cada app obtiene icono redimensionado a `48dp` (`resizeIcon`) y estado desde `AppDatabase`.
- Mientras `allApps == null`: `CircularProgressIndicator`.
- Lista `LazyColumn`:
  - Fila especial `"__all__"`: `Checkbox` + `R.string.all`; alterna `appDatabase.allEnabled` y actualiza todas las apps en memoria.
  - Filas `AppFilterRow`: `combinedClickable` (click alterna `onToggle`, long press abre `extraOptionsApp`), `Checkbox`, icono y nombre. Click/checkbox llama a `appDatabase.setEnabled(pkg, checked)`.
- Diálogos:
  - `extraOptionsApp`: `AlertDialog` `R.string.extra_options` con texto clicable `R.string.privacy_options` que cierra este diálogo y abre `privacyOptionsApp`.
  - `privacyOptionsApp`: `AlertDialog` `R.string.privacy_options`, texto `set_privacy_options`, dos filas con checkbox para `AppDatabase.PrivacyOptions.BLOCK_CONTENTS` (`block_contents`) y `BLOCK_IMAGES` (`block_images`); cada cambio persiste con `appDatabase.setPrivacy(pkg, option, value)`; botón `ok`.

#### `SharePluginSettingsScreen(plugin: Plugin)`

Usa `DefaultPreferences.get(context)` (no `plugin.preferences`). Controles:

- `SwitchPreferenceRow` `ShareDestination.PREFERENCE_CUSTOMIZE_DESTINATION` (`"share_destination_custom"`, por defecto `false`), resumen `share_destination_customize_summary_enabled` / `_disabled`.
- `PreferenceRow` `share_destination_folder_preference`, habilitado solo si `customized`; resumen:
  - Si `customized && destination.isNotEmpty()`: `destination.toUri().path ?: destination`.
  - Si no: `ShareDestination.getDefaultDestinationDirectory().absolutePath` (Descargas público).
  - Al pulsar lanza `ActivityResultContracts.OpenDocumentTree`; al recibir URI llama a `ShareDestination.saveStorageLocationPreference(context, uri)` (toma permiso persistente lectura/escritura, guarda `PREFERENCE_DESTINATION` y activa `PREFERENCE_CUSTOMIZE_DESTINATION`).
- Si API < O: `SwitchPreferenceRow` `share_notification_preference` (key literal `"share_notification_preference"`, por defecto `true`), `share_notification_preference` / `_summary`.

#### `FindMyPhonePluginSettingsScreen(plugin: Plugin)`

- `PreferenceRow` `select_ringtone`, resumen con título del tono actual (resuelto con `RingtoneManager.getRingtone(context, uri)?.getTitle(context)` o el valor URI). Al pulsar lanza `RingtoneManager.ACTION_RINGTONE_PICKER` con:
  - `EXTRA_RINGTONE_TYPE = TYPE_NOTIFICATION`
  - `EXTRA_RINGTONE_SHOW_DEFAULT = true`
  - `EXTRA_RINGTONE_SHOW_SILENT = false`
  - `EXTRA_RINGTONE_DEFAULT_URI = Settings.System.DEFAULT_NOTIFICATION_URI`
  - `EXTRA_RINGTONE_EXISTING_URI` del valor guardado o `Settings.System.DEFAULT_RINGTONE_URI`
  - Al volver con `RESULT_OK` y URI no nulo guarda `findmyphone_preference_key_ringtone`.
- `SwitchPreferenceRow` `findmyphone_preference_title_flashlight`, resumen `findmyphone_camera_explanation`, clave `findmyphone_preference_key_flashlight` (por defecto `false`):
  - Al activar: si `CAMERA` concedido guarda `true`; si no lanza `RequestPermission(CAMERA)`.
  - En resultado con permiso concedido guarda `true`; si denegado, si `activity == null` o `!shouldShowRequestPermissionRationale`, muestra toast `findmyphone_open_settings_for_camera` y abre `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`; si hay racional, toast `findmyphone_camera_explanation`.
  - `LifecycleEventEffect(ON_RESUME)` y `LaunchedEffect(Unit)` limpian la preferencia a `false` si falta permiso de cámara.
- `APP_WIDE`.

#### `SftpPluginSettingsScreen(plugin: Plugin)`

- Lista de almacenamiento desde `SftpStorageHelper.getStorageInfoList(context, plugin)` (preferencia `SftpPlugin.PREFERENCE_KEY_STORAGE_INFO_LIST`; `SftpPlugin.settingsScope = PER_DEVICE`). Ordena por `displayName` ignorando mayúsculas.
- Estado local: `storageList`, `selectionMode`, `selectedUris`, `dialogMode` (`StorageDialogMode.Add` o `Edit(original)`), `dialogUri`, `dialogLocationError`, `dialogDisplayName`, `dialogNameError`.
- Modo selección:
  - Se activa con long press sobre una fila; `BackHandler(enabled = selectionMode)` sale del modo.
  - Barra superior `Surface` con botón `Cancel` (sale), contador `selectedUris.size` e icono de borrar: libera el permiso URI persistente (`releasePersistableUriPermission` lectura/escritura) de las entradas seleccionadas, guarda la lista filtrada y sale del modo.
  - En modo selección cada fila muestra `Checkbox`; click alterna selección.
- Lista `LazyColumn`:
  - Categoría `sftp_preference_configured_storage_locations`.
  - Por cada `StorageInfo`: nombre (`displayName`) y `DocumentsContract.getTreeDocumentId(uri)` o URI string; click normal abre edición; long press entra en modo selección.
  - Fila `sftp_preference_add_storage_location_title` con icono `Add` (deshabilitada en modo selección) → abre diálogo de añadir.
- Diálogo (`AlertDialog`):
  - Título `sftp_preference_add_storage_location_title` (Add) o `sftp_preference_edit_storage_location` (Edit).
  - En Add sin URI: botón `OutlinedButton` `sftp_storage_preference_click_to_select` que lanza `OpenDocumentTree`; si el URI ya existe muestra error `sftp_storage_preference_storage_location_already_configured`; si no, rellena `dialogDisplayName = StorageHelper.getDisplayName(uri)` y valida.
  - Si ya hay URI o en Edit: `OutlinedTextField` de solo lectura/deshabilitado con `getTreeDocumentId` o URI, errores de ubicación.
  - Campo de nombre `sftp_storage_preference_display_name`: filtra caracteres no permitidos `/\\><|:&?*` sustituyéndolos por `_` (`filterStorageDisplayName`); valida no vacío (`sftp_storage_preference_display_name_cannot_be_empty`) y no duplicado (`sftp_storage_preference_display_name_already_used`, salvo el nombre original sin cambios en Edit).
  - Confirmar (habilitado si URI no nula, nombre no vacío y sin error): en Add toma permiso persistente lectura/escritura y añade `StorageInfo(name, uri)`; en Edit sustituye la entrada coincidente por URI. `saveStorageList` ordena, guarda la lista serializada en preferencias y llama a `plugin.device.launchBackgroundReloadPluginsFromSettings()`.
  - Cancelar cierra.

#### `SmsPluginSettingsScreen(plugin: Plugin)`

- Interruptor `set_group_message_as_mms` (por defecto `true`): `set_group_message_as_mms_title`.
- Interruptor `set_long_text_as_mms` (por defecto `false`): `set_long_text_as_mms_title`.
- `ListPreferenceRow` `convert_to_mms_after` (arrays `convert_to_mms_after_entries` / `values`; defecto `convert_to_mms_after_default`): `convert_to_mms_after_title`.
- `APP_WIDE`.

#### `TelephonyPluginSettingsScreen(plugin: Plugin)`

- `EditTextPreferenceRow` con clave literal `"telephony_blocked_numbers"` (por defecto `""`), título `telephony_pref_blocked_title`, `dialogMessage = telephony_pref_blocked_dialog_desc`, `singleLine = false`; guarda con `putString`.
- `APP_WIDE`.

---

## 5. Actividades independientes y pantallas asociadas

Todas las actividades de esta sección (salvo `SendFileActivity`, `ClipboardFloatingActivity` y `QuitActivity`) usan Jetpack Compose mediante `ComposeActivity` o `setContent` + `KdeTheme`. La mayoría no tiene ViewModel: el estado vive en propiedades de la actividad (`mutableStateOf`/`mutableIntStateOf`) o en `remember`/`rememberSaveable` dentro de la composición.

### 5.1 `PluginSettingsActivity`

Descrita en la sección 4.1. Actividad contenedora de `PluginSettingsRoute`; requiere `EXTRA_DEVICE_ID`; `EXTRA_PLUGIN_KEY` opcional; `exported=false`; padre `MainActivity`. Sin ViewModel.

### 5.2 `MprisActivity` (`MprisNowPlayingScreen`, `SystemVolumeScreen`)

Archivos:

- `plugins/mpris/MprisActivity.kt`
- `plugins/mpris/MprisNowPlayingScreen.kt`
- `plugins/systemvolume/SystemVolumeScreen.kt`

`MprisActivity` (`ComposeActivity`, `launchMode=singleTop`, `exported=false`, padre `MainActivity`):

- Extras: `EXTRA_DEVICE_ID = "deviceId"`, `EXTRA_PLAYER = "player"`; constantes `MENU_OPEN_SETTINGS = 1`, `MENU_OPEN_URL = 2`.
- En `onCreate`: obtiene `plugin = KdeConnect.getInstance().getDevicePlugin<MprisPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))`; si es `null`, `finish()`. Lee `initialPlayer = intent.getStringExtra(EXTRA_PLAYER) ?: ""` y elimina el extra con `intent.removeExtra(EXTRA_PLAYER)`. Obtiene `systemVolumePlugin = plugin.device.getPlugin<SystemVolumePlugin>()`.
- Estado de actividad: `selectedTab` (`mutableIntStateOf(0)`, pestaña 0 = `R.string.mpris_play`, pestaña 1 = `R.string.devices`), `currentPlayer: MprisPlugin.MprisPlayer?` (`mutableStateOf`).
- Teclas de volumen (`onKeyDown`/`onKeyUp`): intercepta `KEYCODE_VOLUME_UP` / `KEYCODE_VOLUME_DOWN`:
  - En pestaña 0: ajusta el volumen del `currentPlayer` con `DEFAULT_VOLUME_STEP` / `DEFAULT_MAX_VOLUME` y `calculateNewVolume`, enviando `sendSetVolume`.
  - En pestaña 1: ajusta el volumen del `defaultSink` con paso `±5` y `sendVolume`.
  - `onKeyUp` consume ambos códigos.
- UI: `Scaffold` con `KdeTopAppBar` título `open_mpris_controls`, subtítulo `device.nameFlow`, icono `ArrowBack` → `finish()`, menú de desbordamiento:
  - `mpris_open_url` si `currentPlayer?.getHttpUrl()` no está vacío → `openPlayerUrl(context, target)`.
  - `device_menu_plugins` → `PluginSettingsActivity.createIntent(context, plugin.device.deviceId, MprisPlugin::class.java.simpleName)`.
- `TabRow` con pestañas "play" y "devices"; contenido:
  - Pestaña 0: `MprisNowPlayingScreen(plugin, initialPlayerName = initialPlayer, onTargetPlayerChanged = { currentPlayer = it })`.
  - Pestaña 1: `systemVolumePlugin?.let { SystemVolumeScreen(plugin = it) }`.
  - En ambos casos superpone `DeviceDisconnectedOverlay(isReachable = isReachable)`.

#### `MprisNowPlayingScreen`

```kotlin
@Composable
fun MprisNowPlayingScreen(
    plugin: MprisPlugin,
    initialPlayerName: String,
    onTargetPlayerChanged: (MprisPlayer?) -> Unit,
    modifier: Modifier = Modifier,
)
```

- Estado: `refreshState`, `playerList` (de `plugin.playerList`), `targetPlayerName` (`rememberSaveable(initialPlayerName)`), `targetPlayer` (`plugin.getPlayerStatus(initialPlayerName)`), `showRemainingTime` (`rememberSaveable`), `showPlayerMenu`, `draggingPosition`, `sliderPosition`, `positionTick`.
- `DisposableEffect(plugin)` registra handlers `plugin.setPlayerListUpdatedHandler("activity", ...)` y `setPlayerStatusUpdatedHandler("activity", ...)`, que actualizan estado en el hilo principal; al liberar los elimina y limpia callbacks del `Handler`.
- `syncPlayers()`: actualiza `playerList`; si el jugador objetivo ya no está o es nulo, elige `targetPlayerName` si sigue en la lista, si no `plugin.playingPlayer`, si no el primer jugador; actualiza `targetPlayerName`.
- `selectPlayer(name)`: cambia objetivo y, si está reproduciendo, llama a `MprisMediaSession.instance.playerSelected(player)`.
- `LifecycleEventEffect(ON_RESUME)` → `plugin.isControlActivityVisible = true`; `ON_PAUSE` → `false`.
- `LaunchedEffect(targetPlayer)` notifica `onTargetPlayerChanged`.
- `LaunchedEffect(targetPlayerName, refreshState)` incrementa `positionTick` cada `1000 ms`.
- `rememberPreferencesVersion(plugin.preferences)` recalcula `intervalTime` desde `mpris_time_key` (por defecto `mpris_time_default`; si no es entero, `10000000`).
- UI en `Column` con `verticalScroll` y padding `16.dp`:
  - Carátula: `targetPlayer?.getAlbumArt()` como `ImageBitmap` o `ic_album_art_placeholder`; altura `120.dp..280.dp`.
  - Selector de jugador: si `playerList.isEmpty()` muestra `no_players_connected`; si no, fila desplegable con nombre y `DropdownMenu` de jugadores.
  - Canción: `title` o `"$title - $artist"`.
  - Controles de modo: loop si `isLoopStatusAllowed` (cicla `None` → `Track` → `Playlist` → `None` con `sendSetLoopStatus`), play/pausa si permitido (`sendPlayPause`), shuffle si `isShuffleAllowed` (`sendSetShuffle`).
  - Controles de transporte: anterior (`sendPrevious`, si `isGoPreviousAllowed || isGoNextAllowed`), retroceso `sendSeek(-intervalTime)` si `seekAllowed`, stop si `isStopAllowed`, avance `sendSeek(intervalTime)` si `seekAllowed`, siguiente (`sendNext`).
  - Si `seekAllowed`: barra `Slider` de posición (`0..length.coerceAtLeast(1)`), tiempo transcurrido, tiempo total o restante (clic alterna `showRemainingTime`) y al soltar envía `sendSetPosition`.
  - Si `isSetVolumeAllowed`: icono `ic_volume` y `Slider` `0..100` que envía `sendSetVolume` al mover.
- `openPlayerUrl(context, targetPlayer)` (función pública del archivo): obtiene `getHttpUrl`, aplica `VideoUrlsHelper.convertToAndFromYoutubeTvLinks` y `formatUriWithSeek(it, position)`, lanza `Intent.ACTION_VIEW`, pausa el reproductor (`sendPause`) y en error muestra toast `cant_open_url`.

#### `SystemVolumeScreen`

```kotlin
@Composable
fun SystemVolumeScreen(
    plugin: SystemVolumePlugin,
    modifier: Modifier = Modifier,
)
```

- Estado: `sinks` inicial `plugin.sinks.toList()`, `refreshState`; `sinkUpdateListener` (`Sink.UpdateListener`) que incrementa `refreshState` en el hilo principal.
- `DisposableEffect(plugin)`:
  - Registra `SystemVolumePlugin.SinkListener` que al cambiar los sumideros llama a `syncSinks()`.
  - `syncSinks()` copia `plugin.sinks`, añade `sinkUpdateListener` a cada `Sink` y actualiza `sinks`.
  - Llama a `plugin.requestSinkList()`.
  - Al liberar elimina el listener de plugin, elimina `sinkUpdateListener` de cada sumidero y limpia callbacks del `Handler`.
- `LazyColumn` con padding `16.dp` y `spacedBy(16.dp)`, un `OutlinedCard` por `sink` (`key = sink.name`):
  - `RadioButton` seleccionado si `sink.isDefault`; click llama a `sendEnable(sink.name)` solo si no es el predeterminado.
  - `Text(sink.description)` con long press que muestra toast con `sink.name`.
  - `IconButton` de mute/silencio (`ic_volume_mute` o `ic_volume`) que llama a `sendMute(sink.name, !sink.mute)`.
  - `Slider` `0..sink.maxVolume.coerceAtLeast(1)`; al mover y al terminar envía `sendVolume(sink.name, valor)`; estado local `sliderValue`/`dragging` sincronizado con `sink.volume` cuando no se arrastra.

### 5.3 `MousePadActivity` (`KeyCaptureField`, `KeyEventHelper`)

Archivos:

- `plugins/mousepad/MousePadActivity.kt`
- `plugins/mousepad/KeyCaptureField.kt`
- `plugins/mousepad/KeyEventHelper.kt`
- `plugins/mousepad/ComposeSendActivity.kt`
- `plugins/mousepad/BigscreenActivity.kt`
- `plugins/mousepad/MousePadGestureDetector.kt`, `PointerAccelerationProfile*.kt` (lógica de gestos/aceleración)

`MousePadActivity` (`ComposeActivity`, `launchMode=singleTop`, `exported=false`, padre `MainActivity`):

- Implementa `GestureDetector.OnGestureListener`, `GestureDetector.OnDoubleTapListener`, `MousePadGestureDetector.OnGestureListener`, `SensorEventListener`, `SharedPreferences.OnSharedPreferenceChangeListener`.
- Extra: `EXTRA_DEVICE_ID = "deviceId"`. Si `KdeConnect.getInstance().getDevicePlugin<MousePadPlugin>(...)` es `null`, `finish()`.
- Configura `window.decorView.isHapticFeedbackEnabled = true`; crea `GestureDetector` y `MousePadGestureDetector`; obtiene `SensorManager`; registra listener de preferencias del plugin; llama a `applyPrefs()`.
- Calcula `displayDpiMultiplier = 240.0 / resources.displayMetrics.xdpi`.
- Listener de `systemUiVisibility` (API obsoleta) que reactiva `SYSTEM_UI_FLAG_HIDE_NAVIGATION | SYSTEM_UI_FLAG_FULLSCREEN | SYSTEM_UI_FLAG_IMMERSIVE_STICKY` cuando se pierde pantalla completa.
- Estado/Compose:
  - `deviceName` e `isReachable` desde `plugin.device`.
  - `imeBottom = WindowInsets.ime.getBottom(...)`; `LaunchedEffect(imeBottom)` actualiza `keyboardShown = imeBottom > 0`.
  - Guarda en la actividad `focusRequester` y `softwareKeyboardController` obtenidos en composición (`DisposableEffect`), para usarlos en métodos de instancia.
  - `Scaffold` con `KdeTopAppBar`: título `pref_plugin_mousepad`, subtítulo `deviceName`, icono `ArrowBack` que oculta el teclado (`hideKeyboard()`) y llama a `onBackPressedDispatcher.onBackPressed()`.
  - Acciones de barra: teclado (`ic_action_keyboard_24dp`): si `plugin.isKeyboardEnabled` alterna teclado, si no toast `mousepad_keyboard_input_not_supported`; redactar (`ic_edit_note_24dp`): si `plugin.isKeyboardEnabled` abre `ComposeSendActivity` con `EXTRA_DEVICE_ID`, si no mismo toast; ajustes (`ic_settings_24dp`): abre `PluginSettingsActivity` con `pluginKey = MousePadPlugin::class.java.simpleName`; si `!mouseButtonsEnabled`, menú de desbordamiento con `right_click` y `middle_click`.
  - Cuerpo `Box` con `pointerInteropFilter { handleTouchEvent(it) }`:
    - Texto de ayuda centrado (`infoTextRes`: `mousepad_info` o `mousepad_info_double_tap`).
    - `KeyCaptureField(deviceId, focusRequester, Modifier.align(Center).size(1.dp))`.
    - Si `mouseButtonsEnabled`: fila inferior de `70.dp` con botón izquierdo (`weight(3f)`, icono `left_click_48dp`), botón central tonal (`weight(1f)`, vacío con `contentDescription = middle_click`) y botón derecho (`weight(3f)`, icono `right_click_48dp`).
    - `DeviceDisconnectedOverlay(isReachable)`.
- Ciclo de vida:
  - `onResume`: `applyPrefs()`; si `allowGyro && !gyroEnabled` registra listener de `Sensor.TYPE_GYROSCOPE` con `SENSOR_DELAY_GAME`.
  - `onWindowFocusChanged`: si gana foco y `pendingShowKeyboard`, muestra teclado y limpia la bandera.
  - `onPause`/`onStop`: desregistra sensor de giroscopio si estaba activo.
  - `onDestroy`: desregistra listener de preferencias, limpia referencias a `focusRequester`/`softwareKeyboardController`.
- `onSensorChanged`: mueve el puntero con el giroscopio (`sendMouseDelta(x, y)`) escalado por `gyroscopeSensitivity`, con zona muerta de `0.25`, salvo que `fingerDown && !dragging`.
- Táctil (`onTouchEvent`, `handleTouchEvent`, `onGenericMotionEvent`):
  - `handleTouchEvent` actualiza `fingerDown` en `ACTION_DOWN/UP/CANCEL`.
  - Procesa primero `mMousePadGestureDetector` y `mDetector`; luego arrastre/movimiento con `mPointerAccelerationProfile` y sensibilidad/DPI; doble tap y drag (`maybeDragging`, `MIN_DRAGGING_DISTANCE_SQUARED = 25.0`); `sendSingleHold`/`sendSingleRelease`; scroll con dos dedos con bloqueo direccional (`DIRECTION_LOCK_RATIO = 0.5`, `MIN_DISTANCE_TO_SEND_SCROLL = 2.5`); scroll de rueda externa en `ACTION_SCROLL`; long press `sendSingleHold` + haptic (`VIRTUAL_KEY`); taps de uno/dos/tres dedos según preferencias (`ClickType.LEFT/RIGHT/MIDDLE/NONE`); doble tap `sendDoubleClick` y `maybeDragging` si `doubleTapDragEnabled`.
- `applyPrefs()` lee del `plugin.preferences`:
  - `mousepad_scroll_direction` (invierte `scrollDirection`), `mousepad_scroll_sensitivity` (por defecto `100`; `scrollCoefficient = (sensibilidad / 100f)^1.5`, mínimo `1`), `gyro_mouse_enabled` y `gyro_mouse_sensitivity`, taps (`mousepad_single_tap_key`, `mousepad_double_tap_key`, `mousepad_triple_tap_key`), `mousepad_sensitivity_key` (`slowest` 0.2, `aboveSlowest` 0.5, `default` 1.0, `aboveDefault` 1.5, `fastest` 2.0), `mousepad_acceleration_profile_key`, `mousepad_doubletap_drag_enabled_pref`, `mousepad_mouse_buttons_enabled_pref`, y `"pref_mousepad_show_keyboard"` (si `true`, muestra teclado al ganar foco o marca `pendingShowKeyboard`; si `false`, lo oculta).
- Acciones: `sendLeftClick` (si `dragging` envía `sendSingleRelease`, si no `sendLeftClick`), `sendMiddleClick`, `sendRightClick`, `sendScroll`, `toggleKeyboard`, `hideKeyboard`, `showKeyboard`, `showCompose`.

#### `KeyCaptureField`

```kotlin
@Composable
fun KeyCaptureField(
    deviceId: String,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
)
```

- `BasicTextField` invisible (`singleLine = true`, `cursorBrush = Color.Transparent`, texto transparente) de `1.dp` usado como objetivo de foco del teclado software/hardware.
- Mantiene `value: TextFieldValue` y `lastCommittedLength`; al cambiar el texto:
  - Si no hay composición IME (`newValue.composition == null`):
    - Si crece la longitud: envía el texto añadido con `KeyEventHelper.sendChars(deviceId, appended)` y actualiza `lastCommittedLength`.
    - Si decrece: envía `KeyEventHelper.sendSpecialKey(deviceId, KeyEvent.KEYCODE_DEL)` una vez por carácter eliminado y actualiza `lastCommittedLength`.
  - Limita el buffer: si supera `2048` caracteres y no hay composición, lo vacía y reinicia `lastCommittedLength = 0`.
- `onPreviewKeyEvent`:
  - `KeyDown`: consume según `KeyEventHelper.shouldConsumeKeyDown(native.keyCode)` (todo menos `KEYCODE_BACK`).
  - `KeyUp`: si es `KEYCODE_BACK` devuelve `false` (no consumir); si no, llama a `KeyEventHelper.handleKeyUp(deviceId, keyCode, native)` y devuelve `true`.

#### `KeyEventHelper`

Objeto (`plugins/mousepad/KeyEventHelper.kt`):

- `SpecialKeysMap: SparseIntArray` con códigos: `DEL` (1), `TAB` (2), `ENTER` (12), `DPAD_LEFT` (4), `DPAD_UP` (5), `DPAD_RIGHT` (6), `DPAD_DOWN` (7), `PAGE_UP` (8), `PAGE_DOWN` (9), `MOVE_HOME` (10), `MOVE_END` (11), `NUMPAD_ENTER` (12), `FORWARD_DEL` (13), `ESCAPE` (14), `SYSRQ` (15), `SCROLL_LOCK` (16), `CTRL_LEFT` (17), `ALT_LEFT` (18), `SHIFT_LEFT` (19), `META_LEFT` (20), `F1`..`F12` (21..32).
- `sendChars(deviceId, chars)`: obtiene `MousePadPlugin` y llama a `sendText(chars.toString())`.
- `sendSpecialKey(deviceId, keyCode)`: crea `NetworkPacket(MousePadPlugin.PACKET_TYPE_MOUSEPAD_REQUEST)` con `"specialKey" = SpecialKeysMap.get(keyCode)` y lo envía.
- `shouldConsumeKeyDown(keyCode) = keyCode != KeyEvent.KEYCODE_BACK`.
- `handleKeyUp(deviceId, keyCode, event): Boolean`:
  - Si `KEYCODE_BACK` devuelve `false`.
  - Construye paquete `kdeconnect.mousepad.request`; añade `alt`/`ctrl`/`super` según `event.isAltPressed/isCtrlPressed/isMetaPressed`; `shift` solo si es tecla especial o hay modificador; `specialKey` si está en el mapa; si no, `displayLabel` (minúscula) cuando hay modificador, o `unicodeChar` como carácter si no es cero; si no hay nada que enviar devuelve `true`. Llama a `sendKeyPressPacket`.

### 5.4 `BigscreenActivity`

Archivo: `plugins/mousepad/BigscreenActivity.kt` (`ComposeActivity`, `configChanges=orientation|keyboardHidden|screenSize`, `exported=false`, padre `MainActivity`, `windowSoftInputMode=stateHidden|adjustResize`).

- Extra: `EXTRA_DEVICE_ID = "deviceId"`; si `MousePadPlugin` es `null`, `finish()`.
- `speechResultLauncher` (`StartActivityForResult`): si `RESULT_OK`, toma el primer resultado de `RecognizerIntent.EXTRA_RESULTS` y llama a `plugin.sendText(firstResult)`.
- UI:
  - `deviceName`, `isReachable`.
  - Preferencias con `rememberBooleanPreference`: `pref_bigscreen_show_back`, `pref_bigscreen_show_home`, `pref_bigscreen_show_close` (todas por defecto `true`); `prefs = plugin.preferences`.
  - `speechAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }`.
  - `showMicPermissionDialog`; `micPermissionLauncher` (`RequestPermission(RECORD_AUDIO)`): si concede, `activateSTT()`.
  - `KdeTopAppBar` título `pref_plugin_bigscreen`, subtítulo `deviceName`, icono `ArrowBack` → `finish()`; acción con icono `touchpad_plugin_action_24dp` que abre `MousePadActivity` con `MousePadActivity.EXTRA_DEVICE_ID`.
  - Cuadrícula de botones remotos (`RemoteRow`/`RemoteButton`, celdas `FilledTonalButton` con icono `40.dp`):
    - Fila 1: Home (`ic_home_black_24dp`, `sendHome`, visible según `showHome`), Up (`outline_arrow_drop_up_24`, `sendUp`), Close (`ic_close`, `sendClose`, visible según `showClose`).
    - Fila 2: Left (`outline_arrow_left_24`, `sendLeft`), Select (`ic_keyboard_return_black_24dp`, `sendSelect`), Right (`outline_arrow_right_24`, `sendRight`).
    - Fila 3: Back (`ic_arrow_back_black_24dp`, `sendBack`, visible según `showBack`), Down (`outline_arrow_drop_down_24`, `sendDown`), Mic (`ic_mic_black`, visible si `speechAvailable`): si `plugin.hasMicPermission()` → `activateSTT()`, si no abre diálogo de permiso.
  - `DeviceDisconnectedOverlay(isReachable)`.
- Diálogo de micrófono: título `plugin.displayName`, texto `bigscreen_optional_permission_explanation`; OK lanza `RequestPermission(RECORD_AUDIO)`; cancelar cierra.
- `activateSTT()` lanza `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` con `EXTRA_LANGUAGE_MODEL = LANGUAGE_MODEL_FREE_FORM` y `EXTRA_PROMPT = R.string.bigscreen_speech_extra_prompt`.

### 5.5 `DigitizerActivity` (`DrawingPad`)

Archivos:

- `plugins/digitizer/DigitizerActivity.kt`
- `plugins/digitizer/DrawingPad.kt`
- `plugins/digitizer/ToolEvent.kt`

`DigitizerActivity` (`ComposeActivity`, `configChanges=orientation|screenSize`, `exported=false`, `launchMode=singleTop`, padre `MainActivity`):

- Extra: `EXTRA_DEVICE_ID = "deviceId"`; si `DigitizerPlugin` es `null`, `finish()`.
- Estado: `isFullscreen`, `drawButtonEnabled`, `fingerTouchEventsEnabled`, `padWidth`, `padHeight`, `isStarted`, `sessionStarted`, `sessionWidth`, `sessionHeight`.
- `fullscreenBackCallback` (`onBackPressedDispatcher.addCallback`): al pulsar Atrás en pantalla completa llama a `disableFullscreen()`.
- `enableFullscreen()`: oculta barras del sistema con `WindowCompat.getInsetsController`, `systemBarsBehavior = BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, `hide(systemBars())`, `isFullscreen = true`, habilita callback.
- `disableFullscreen()`: muestra barras, `BEHAVIOR_DEFAULT`, `isFullscreen = false`, deshabilita callback.
- `startSessionWithSize(width, height)`: ignora tamaños <= 0 o iguales a la sesión actual; si ya había sesión llama a `plugin.endSession()`; inicia `plugin.startSession(width, height, xdpi*INCHES_TO_MM, ydpi*INCHES_TO_MM)` (redondeado; `INCHES_TO_MM = 0.0393701`).
- `onStart`: `isStarted = true`; si ya hay tamaño, inicia sesión. `onStop`: `isStarted = false`; si había sesión iniciada llama a `plugin.endSession()`.
- UI:
  - `deviceName`, `isReachable`.
  - Preferencias `digitizer_preference_key_hide_draw_button` (por defecto `false`) y `digitizer_preference_key_draw_button_side` (por defecto valor de recurso; valores usados: `top_left` → `TopStart`, `top_right` → `TopEnd`, `bottom_right` → `BottomEnd`, otro → `BottomStart`).
  - `Scaffold` con barra superior solo si `!isFullscreen`: `KdeTopAppBar` título `pref_plugin_digitizer`, subtítulo `deviceName`, icono `ArrowBack` → Atrás; acciones: pantalla completa (`ic_open_in_full_24dp`) → `enableFullscreen()`, ajustes (`ic_settings_24dp`) → `PluginSettingsActivity.createIntent(context, deviceId, DigitizerPlugin::class.java.simpleName)`.
  - `DrawingPad` a pantalla completa con colores `surfaceContainer`/`outlineVariant`, `fingerTouchEventsEnabled`, callbacks:
    - `onToolEvent = { plugin.reportEvent(it) }`.
    - `onFingerTouch = { touching -> drawButtonEnabled = touching }`.
    - `onTouchEnded = { fingerTouchEventsEnabled = false }`.
    - `onSizeChanged = { size -> padWidth = size.width; padHeight = size.height; if (isStarted) startSessionWithSize(size.width, size.height) }`.
  - Si `!hideDrawButton`: `FloatingActionButton` en la alineación configurada, padding `16.dp`, `alpha = if (drawButtonEnabled) 1f else 0.38f`; su `pointerInteropFilter` solo actúa si `drawButtonEnabled`: `ACTION_DOWN` activa `fingerTouchEventsEnabled = true`, `ACTION_UP/CANCEL` lo desactiva; icono `ic_finger_24dp`, descripción `digitizer_draw_button`.
  - `DeviceDisconnectedOverlay(isReachable)`.
- `onFingerTouchEvent(touching)` actualiza `drawButtonEnabled`.

#### `DrawingPad`

```kotlin
@Composable
fun DrawingPad(
    backgroundColor: Color,
    lineColor: Color,
    fingerTouchEventsEnabled: Boolean,
    onToolEvent: (ToolEvent) -> Unit,
    onFingerTouch: (Boolean) -> Unit,
    onTouchEnded: () -> Unit,
    onSizeChanged: (IntSize) -> Unit,
    modifier: Modifier = Modifier,
)
```

- `Canvas` a pantalla completa; calcula rejilla con `xdpi`: `gridSpacing = xdpi / 25.4f * 5f`, `gridOffset = xdpi / 25.4f * 2.5f`.
- `onSizeChanged` notifica tamaño.
- `pointerInput`: recorre `awaitPointerEvent(PointerEventPass.Main)`, toma el primer `change`:
  - `PointerType.Eraser` → `ToolEvent.Tool.Rubber`; cualquier otro (incluido `Touch`) → `ToolEvent.Tool.Pen`.
  - `Enter`: `ToolEvent(active = true, x, y)`.
  - `Exit`: `ToolEvent(active = false)`.
  - `Press`: presión `1.0` para dedo si `fingerTouchEventsEnabled`, si no `0.0`; para puntero real usa `change.pressure`; emite `ToolEvent(active = true, touching = !isFinger, tool, x, y, pressure)`; si es dedo llama `onFingerTouch(true)`.
  - `Release`: `ToolEvent(active = !isFinger, touching = false)`; si es dedo `onFingerTouch(false)`; llama `onTouchEnded()`.
  - `Move`: si `change.pressed`, calcula presión como en `Press` y emite evento con herramienta/posición; si no está pulsado emite evento sin presión.
- Dibuja fondo `backgroundColor` y líneas de rejilla `lineColor` con trazo `1f` a intervalos `gridSpacing` empezando en `gridOffset`.

### 5.6 `FindMyPhoneActivity`

Archivo: `plugins/findmyphone/FindMyPhoneActivity.kt` (`ComposeActivity`, `configChanges=orientation|screenSize`, `excludeFromRecents=true`, `label=@string/findmyphone_title`, `launchMode=singleInstance`).

- Extra: `EXTRA_DEVICE_ID = "deviceId"`; si falta, `finish()`.
- Ventana:
  - API >= O_MR1: `setShowWhenLocked(true)` y `setTurnScreenOn(true)`.
  - Anterior: `window.addFlags(FLAG_DISMISS_KEYGUARD or FLAG_SHOW_WHEN_LOCKED or FLAG_TURN_SCREEN_ON)`.
  - Siempre: `window.addFlags(FLAG_KEEP_SCREEN_ON)`.
- UI Compose: `Scaffold` con `KdeTopAppBar` título `R.string.kde_connect`, icono `ArrowBack` → `finish()`; cuerpo con un gran `Button` que ocupa toda la pantalla y muestra `R.string.findmyphone_found` a `50.sp`, centrado; al pulsar `finish()`.
- Ciclo de vida:
  - `onStart`: obtiene `FindMyPhonePlugin` por `deviceId`; llama a `plugin.startPlaying()`, `plugin.startFlashing()` y `plugin.hideNotification()`. El plugin solo activa la linterna si está habilitada en ajustes y tiene permiso `CAMERA` (`startFlashing` comprueba `isFlashlightEnabledInSettings() && isPermissionGranted(Manifest.permission.CAMERA)`).
  - `onStop`: `plugin.stopPlaying()` y `plugin.stopFlashing()`.
- Sin ViewModel. También puede lanzarse desde notificación cuando la app está en segundo plano (`FindMyPhonePlugin`); el `FindMyPhoneReceiver` (acción `org.kde.kdeconnect.plugins.findmyphone.foundIt`, extra `deviceId`) detiene sonido y linterna desde la acción "encontrado" de la notificación.

### 5.7 `RunCommandActivity`, `RunCommandUrlActivity`, `RunCommandWidgetConfigActivity`

Archivos:

- `plugins/runcommand/RunCommandActivity.kt`
- `plugins/runcommand/RunCommandScreen.kt`
- `plugins/runcommand/RunCommandUrlActivity.kt`
- `plugins/runcommand/RunCommandWidgetConfigActivity.kt`
- `plugins/runcommand/RunCommandWidgetProvider.kt`
- `plugins/runcommand/RunCommandWidgetDataProvider.kt` (incluye `CommandsRemoteViewsService`)
- `plugins/runcommand/RunCommandControlsProviderService.kt`

#### `RunCommandActivity`

- `ComposeActivity`; `exported=false`, `label=pref_plugin_runcommand`, padre `MainActivity`.
- Extra: `EXTRA_DEVICE_ID = "deviceId"`; si `RunCommandPlugin` es `null`, `finish()`.
- Estado: `commandList = mutableStateListOf<CommandInfo>()` inicializado con `plugin.commandList`; no usa ViewModel.
- `setContent` con `RunCommandScreen`:
  - `plugin`, `deviceName` y `isReachable` observados con `collectAsStateWithLifecycle`.
  - `canShowOutput = plugin.device.canSendPacketType(RunCommandPlugin.PACKET_TYPE_RUNCOMMAND_OUTPUT)`.
  - `onCopyUrlToClipboard`: construye `"kdeconnect://runcommand/${device.id}/${command.key}"`, copia al portapapeles (`Clipboard.setClipEntry` en `Dispatchers.IO`) y muestra toast `clipboard_toast`.
  - `onAddToHomeScreen`: solo si `ShortcutManagerCompat.isRequestPinShortcutSupported(this)`; si no, `null`. Crea `ShortcutInfoCompat` id `"runcommand-${device.deviceId}-${command.key}"`, intent `ACTION_VIEW` con URI `kdeconnect://runcommand/...` dirigido a `RunCommandUrlActivity`, icono `device.deviceType.toShortcutDrawableId()`, `shortLabel = command.name`, y llama a `ShortcutManagerCompat.requestPinShortcut(this, shortcut, null)`.
  - `onUpdate`: recarga `commandList` desde `plugin.commandList`.

`RunCommandScreen` (`plugins/runcommand/RunCommandScreen.kt`):

```kotlin
@Composable
fun RunCommandScreen(
    plugin: RunCommandPlugin,
    deviceName: String,
    isReachable: Boolean,
    canShowOutput: Boolean,
    commandList: SnapshotStateList<CommandInfo>,
    onBackPressedDispatcher: OnBackPressedDispatcher,
    onCopyUrlToClipboard: (CommandInfo) -> Unit,
    onAddToHomeScreen: ((CommandInfo) -> Unit)?,
    onUpdate: () -> Unit
)
```

- Envuelve en `KdeTheme(context)`; `DisposableEffect(plugin)` registra `RunCommandPlugin.CommandsChangedCallback` que llama a `onUpdate()` en `Dispatchers.Main.immediate` y lo elimina al liberar.
- `showOutputCard = canShowOutput && commandList.isNotEmpty()`.
- `Scaffold` con `safeDrawingPadding()`:
  - `RunCommandAppBar`: `KdeTopAppBar` título `pref_plugin_runcommand`, subtítulo `deviceName`, icono Atrás → `onBackPressedDispatcher.onBackPressed()`; si `showClearOutput` muestra menú `runcommand_clear_output` que llama a `plugin.clearOutput()`.
  - `FloatingActionButton` (si `plugin.canAddCommand() && isReachable`): icono `ic_action_image_edit_24dp`, descripción `add_command`; envía `plugin.sendSetupPacket()` y abre `AlertDialog` con título `add_command`, texto `add_command_description` y botón `ok` que cierra y llama a `onUpdate()` (sin botón negativo).
  - Si `commandList` no está vacía: `LazyColumn`:
    - Si `showOutputCard`: `OutputCard` (tarjeta de `300.dp` de alto): si `plugin.output` tiene elementos, `LazyColumn` con texto (negrita extra si `isCommand`, verde `Color(0xFF2E7D32)` si `COMMAND_SUCCESSFUL`, color error si `COMMAND_FAILED`); auto-scroll al último elemento (`LaunchedEffect(outputList.size)`); si `commandRunning` es `true` durante más de `1 s`, muestra `IconButton` de stop con `CircularProgressIndicator` e icono `ic_stop` → `plugin.sendStop()`; si no hay salida muestra `runcommand_output_no_output` y `runcommand_output_no_output_desc`.
    - Filas de comandos: `combinedClickable` (click → `plugin.runCommand(command.key)`; long press → feedback háptico `LongPress` y abre `DropdownMenu` posicionado en el punto de pulsación con `copy_url_to_clipboard` → `onCopyUrlToClipboard(command)` y, si `onAddToHomeScreen != null`, `add_to_home_screen` → `onAddToHomeScreen(command)`). Muestra `command.name` (titleLarge) y `command.command` (bodyMedium, gris).
  - Si `commandList` está vacía: texto centrado `addcommand_explanation`; si `!plugin.canAddCommand()`, añade `"\n" + addcommand_explanation2`.
  - `DeviceDisconnectedOverlay(isReachable, Modifier.padding(it))`.

#### `RunCommandUrlActivity`

- `ComposeActivity`; `exported=true`; filtros `VIEW` y `NDEF_DISCOVERED` con `scheme=kdeconnect`, `host=runcommand`, categorías `DEFAULT` y `BROWSABLE`.
- En `onCreate`: si `intent.action != null` intenta:
  - `uri = intent.data ?: return`.
  - `deviceId = uri.pathSegments[0]`; `device = KdeConnect.getInstance().getDevice(deviceId)`.
  - Valida en orden y llama a `error(@StringRes)` si falla:
    - dispositivo inexistente → `runcommand_nosuchdevice`.
    - `!device.isPaired` → `runcommand_notpaired`.
    - `!device.isReachable` → `runcommand_notreachable`.
    - `plugin = device.getPlugin<RunCommandPlugin>()` nulo → `runcommand_noruncommandplugin`.
  - Si todo es válido: `plugin.runCommand(uri.pathSegments[1])` (clave del comando), `finish()` y vibración de `100 ms` si hay vibrador (`Vibrator.vibrate(100)`).
  - Excepciones se capturan y se registran en log (`Log.e`).
- `error(message)`: no muestra UI de navegación; monta `setComposeContent` con un `Box` centrado y `Text(stringResource(message))` (`bodyLarge`, centrado). Esta es la única UI de la actividad, y solo aparece en caso de error.

#### `RunCommandWidgetConfigActivity`

- `ComposeActivity`; `excludeFromRecents=true`, `launchMode=singleTask`, `noHistory=true`, `screenOrientation=user`.
- Espera `EXTRA_APPWIDGET_ID` (`AppWidgetManager.EXTRA_APPWIDGET_ID`) en `intent.extras`. Inicialmente `setResult(RESULT_CANCELED)`. Si el id es inválido, `finish()`.
- UI: `Scaffold` con `KdeTopAppBar` título `pairing_title`, icono `ArrowBack` → `finish()`; si no hay dispositivos emparejados muestra `device_list_empty` centrado; si los hay, `LazyColumn` con `DeviceCard` (`KdeCard` con `device.name`) por dispositivo emparejado (ordenados por nombre en minúsculas).
- Al pulsar un dispositivo (`deviceClicked`):
  - `saveWidgetDeviceIdPref(this, appWidgetId, deviceId)` guarda en `SharedPreferences` `"org.kde.kdeconnect_tp.WidgetProvider"` con prefijo `"appwidget_"` + id.
  - Llama a `updateAppWidget(this, AppWidgetManager.getInstance(this), appWidgetId)`.
  - `setResult(RESULT_OK, Intent().putExtra(EXTRA_APPWIDGET_ID, appWidgetId))` y `finish()`.
- Funciones internas del archivo: `saveWidgetDeviceIdPref`, `loadWidgetDeviceIdPref`, `deleteWidgetDeviceIdPref`.
- No tiene ViewModel; la lista de dispositivos se calcula una vez con `remember`.

#### Widget y controles (superficies de plataforma, no pantallas Compose)

- `RunCommandWidgetProvider` (`AppWidgetProvider`): actualiza `RemoteViews` (`R.layout.widget_remotecommandplugin`), usa `RunCommandWidgetDataProvider` / `CommandsRemoteViewsService` para la lista (`R.layout.list_item_entry`), abre `RunCommandWidgetConfigActivity` al pulsar el título y ejecuta comandos mediante el broadcast `RUN_COMMAND_ACTION` con extras `TARGET_COMMAND`/`TARGET_DEVICE`. Usa preferencias de widget para asociar `appWidgetId` con `deviceId`.
- `RunCommandControlsProviderService` (`ControlsProviderService`): publica controles de dispositivos Android; al pulsar abre `RunCommandActivity` (si el dispositivo está accesible) o `MainActivity` (si no), con `EXTRA_DEVICE_ID` y `FLAG_ACTIVITY_NEW_TASK`. No tiene UI propia.

### 5.8 `ShareActivity` y `SendFileActivity`

#### `ShareActivity`

Descrita en 3.7 (`plugins/share/ShareActivity.kt`). `ComposeActivity`, `exported=true`, filtros `SEND`/`SEND_MULTIPLE` `*/*`, meta-data de `ShareChooserTargetService`. Estado local sin ViewModel. Extra directo `EXTRA_DEVICE_ID = "deviceId"` o `Intent.EXTRA_SHORTCUT_ID` (API 29+). `ShareScreen` es su UI.

#### `SendFileActivity`

Archivo: `plugins/share/SendFileActivity.kt`

- **No tiene UI propia** (`ComponentActivity` directa, sin `setContent` ni Compose). `exported=true`, `label=@string/kde_connect`, padre `MainActivity`.
- Extra: `EXTRA_DEVICE_ID = "deviceId"`; si falta, `finish()`.
- En `onCreate` lanza un selector del sistema:
  - `Intent(Intent.ACTION_GET_CONTENT)` con `type = "*/*"`, `EXTRA_ALLOW_MULTIPLE = true`, `CATEGORY_OPENABLE`.
  - `Intent.createChooser(intent, getString(R.string.send_files))` mediante `ActivityResultContracts.StartActivityForResult`.
  - Si no hay actividad para el chooser (`ActivityNotFoundException`), toast `no_file_browser` y `finish()`.
- Al recibir resultado:
  - Si `RESULT_OK` y `data != null`: recoge `data.data` (si existe) y todos los `data.clipData` items en una lista de URIs. Si está vacía, `finish()`.
  - Si hay URIs, ejecuta en `ThreadHelper.runOnNewThread`: `KdeConnect.getInstance().getDevicePlugin<SharePlugin>(deviceId)?.sendFiles(uris)` y en `finally` vuelve al hilo de UI para `finish()` (necesario para que los permisos temporales de las URIs sigan vigentes mientras `sendFiles` las abre).
  - Si resultado cancelado o sin datos, `finish()`.

### 5.9 `SendKeystrokesToHostActivity`

Archivo: `plugins/mousepad/SendKeystrokesToHostActivity.kt` (`ComposeActivity`, `exported=true`, `label=pref_plugin_mousepad_send_keystrokes`, padre `MainActivity`).

- Intent filter: `ACTION_SEND`, categoría `DEFAULT`, `mimeType="text/x-keystrokes"`.
- Estado: `contentIsOkay: Boolean`, `textToSend by mutableStateOf("")`, `devices by mutableStateOf<List<Device>>(emptyList())`; sin ViewModel.
- `onCreate`: `setComposeContent` con `Scaffold` y `KdeTopAppBar` título `pref_plugin_mousepad_send_keystrokes`, icono `ArrowBack` → `onBackPressedDispatcher.onBackPressed()`.
  - `OutlinedTextField` (etiqueta `sendkeystrokes_textbox_hint`, `singleLine = true`) enlazado a `textToSend`.
  - `SectionHeader(sendkeystrokes_send_to)`.
  - Si `devices.isEmpty()`: mensaje centrado `device_list_empty`.
  - Si no: `LazyColumn` de `KdeCard` por dispositivo (`key = deviceId`), icono `device.iconDrawable`, nombre `device.name`; clic → `deviceClicked(device)`.
- `onStart`:
  - Comprueba la preferencia `R.string.pref_sendkeystrokes_enabled` (por defecto `true`); si está desactivada muestra toast `sendkeystrokes_disabled_toast` y `finish()`.
  - Si `intent.type == "text/x-keystrokes"`:
    - `textToSend = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""`.
    - `contentIsOkay`: si `pref_send_safe_text_immediately` (por defecto `true`) y `SafeTextChecker(SAFE_CHARS, MAX_SAFE_LENGTH)` considera seguro `toSend` (`SAFE_CHARS = "1234567890"`, `MAX_SAFE_LENGTH = 8`), entonces `true`; si no, `false`.
    - Si `contentIsOkay` y hay exactamente un dispositivo accesible (`devices.values.filter { it.isReachable }`), envía el texto a ese dispositivo con `sendKeys` y `finish()`.
    - Si no, registra callback de lista `"SendKeystrokesToHostActivity"`, llama a `BackgroundService.ForceRefreshConnections(this)` y `updateDeviceList()`.
  - Si el tipo no es `text/x-keystrokes`: toast `sendkeystrokes_wrong_data` y `finish()`.
- `onStop`: elimina el callback `"SendKeystrokesToHostActivity"`.
- `updateDeviceList()`: filtra `devices.values` por `isReachable && isPaired`; si queda exactamente uno y `contentIsOkay`, envía y cierra (segunda oportunidad si el servicio arrancó tarde).
- `deviceClicked(device)`: `sendKeys(device)` y `finish()`.
- `sendKeys(device)`: `toSend = textToSend.trim()`; si no está vacío obtiene `MousePadPlugin` por `deviceId`; si es `null`, `finish()`; si no, `plugin.sendText(toSend)` y toast `sendkeystrokes_sent_text` con el texto y nombre del dispositivo.
- No hay `DeviceDisconnectedOverlay`; la lista solo muestra dispositivos accesibles+emparejados cuando llega el callback.

### 5.10 `PresenterActivity`

Archivo: `plugins/presenter/PresenterActivity.kt` (`ComposeActivity`, `configChanges=orientation|keyboardHidden|screenSize`, `exported=false`, `label=pref_plugin_presenter`, padre `MainActivity`, `windowSoftInputMode=stateHidden|adjustResize`).

- Implementa `SensorEventListener` y `SharedPreferences.OnSharedPreferenceChangeListener`.
- `offScreenControlsSupported = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA`.
- `mediaSession` lazy: si `offScreenControlsSupported`, `MediaSessionCompat(this, "kdeconnect")`; si no, `null`.
- En `onCreate`:
  - `window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)`.
  - Obtiene `PresenterPlugin` por `EXTRA_DEVICE_ID`; si es `null`, `finish()`.
  - `prefs = plugin.preferences`; registra listener; `applyPrefs()`.
  - `setContent { PresenterScreen(deviceName, isReachable) }` (dentro usa `KdeTheme(this)`).
  - `createMediaSession()`.
- `onDestroy`: desregistra preferencias y libera `mediaSession`.
- `dispatchKeyEvent`: solo si `!offScreenControlsSupported` y `volumeKeys` y `ACTION_UP`:
  - `VOLUME_DOWN` → `plugin.sendPrevious()`.
  - `VOLUME_UP` → `plugin.sendNext()`.
  - Devuelve `true` si `volumeKeys`.
- `createMediaSession`: si `volumeKeys`, configura `PlaybackStateCompat` `STATE_PLAYING`, `setPlaybackToRemote(volumeProvider)` y `setActive(true)`.
- `volumeProvider` (`VolumeProviderCompat(VOLUME_CONTROL_RELATIVE, 0, 0)`): `onAdjustVolume(direction)` → `VOLUME_UP` (+) `plugin.sendNext()`, `VOLUME_DOWN` (-) `plugin.sendPrevious()`.
- Preferencias: `pref_presenter_sensitivity` (por defecto `50`, se suma `10` para evitar sensibilidad casi nula; `sensitivity = ((scrollSensitivity / 100f) / 10f) * (6f / 10f)`) y `pref_presenter_enable_volume_keys` (por defecto `true`). El listener de cambios marca `prefsApplied = false` (la relectura efectiva ocurre en la siguiente llamada a `applyPrefs()`, que se invoca en `onCreate`).
- `onSensorChanged`: si sensor `TYPE_GYROSCOPE`, `xPos = -event.values[2] * sensitivity`, `yPos = -event.values[0] * sensitivity`, `plugin.sendPointer(xPos, yPos)`.
- `PresenterScreen` (composable privado):
  - `Scaffold` con `safeDrawingPadding()` y `topBar = PresenterAppBar(deviceName)`.
  - `Column` con `padding(16.dp)`, `spacedBy(20.dp)`:
    - Si `volumeKeys`: texto de ayuda `presenter_volume_keys_tip` (si `offScreenControlsSupported`) o `presenter_volume_keys_foreground_tip` (si no).
    - Si `timerVisible`: `PresentationTimer` con `rememberSaveable` para `elapsedMillis` y `running`; `LaunchedEffect(running)` calcula tiempo con `SystemClock.elapsedRealtime()` y actualiza cada `200 ms`; muestra `DateUtils.formatElapsedTime`, botón play/pausa, botón reset y botón cerrar.
    - Si `zoomControlsVisible`: `ZoomControls` con título `presenter_zoom`, botón cerrar, botones menos/menos (`−`) y más (`+`) que llaman a `plugin.sendZoomOut()` / `plugin.sendZoomIn()` con feedback háptico.
    - Fila de botones grandes (`weight(3f)`): `KdeButton` con `ArrowBack` → `plugin.sendPrevious()` + haptic `Confirm`; `KdeButton` con `ArrowForward` → `plugin.sendNext()` + haptic.
    - Si hay `SensorManager`: `KdeButton` tonal `"pointer"` (`presenter_pointer`) con `pointerInteropFilter`:
      - `ACTION_DOWN`: haptic `LongPress`, registra listener de `Sensor.TYPE_GYROSCOPE` con `SENSOR_DELAY_GAME`.
      - `ACTION_UP`: haptic `GestureEnd`, desregistra listener, `plugin.stopPointer()`.
    - `DeviceDisconnectedOverlay(isReachable, Modifier.padding(it))`.
  - `PresenterAppBar`: `KdeTopAppBar` título `pref_plugin_presenter`, subtítulo `deviceName`, Atrás → `onBackPressedDispatcher.onBackPressed()`; menú de desbordamiento con:
    - `presenter_fullscreen` → `plugin.sendFullscreen()`.
    - `presenter_exit` → `plugin.sendEsc()`.
    - `presenter_show_timer` → `timerVisible = true`.
    - `presenter_change_zoom` → `zoomControlsVisible = true`.

### 5.11 `ComposeSendActivity`

Archivo: `plugins/mousepad/ComposeSendActivity.kt` (`ComposeActivity`, `exported=false`, `label=compose_send_title`, padre `MousePadActivity`, `windowSoftInputMode=adjustResize`).

- Extra: `EXTRA_DEVICE_ID = "deviceId"`; si `MousePadPlugin` es `null`, `finish()`.
- Estado: `userInput = mutableStateOf(String())`; `prefs by lazy { DefaultPreferences.get(this) }`; sin ViewModel.
- `onCreate`:
  - Carga caché de borrador desde `DefaultPreferences` clave `INPUT_CACHE_KEY = "compose_send_input_cache"` si existe.
  - Obtiene el plugin por `deviceId`.
  - `setContent { ComposeSendScreen() }` (el composable envuelve en `KdeTheme(this)`).
- `onStop`: guarda `userInput.value` en `INPUT_CACHE_KEY` si no está en blanco; si está en blanco elimina la clave.
- `sendComposed()`: si `!plugin.device.isReachable`, muestra toast `error_not_reachable` y conserva el texto; si es accesible, `plugin.sendText(userInput.value)` y limpia el campo.
- `ComposeSendScreen`:
  - `FocusRequester` con `LaunchedEffect(Unit) { focusRequester.requestFocus() }`.
  - `Scaffold` con `safeDrawingPadding()`, `KdeTopAppBar` título `compose_send_title`, Atrás → `onBackPressedDispatcher.onBackPressed()`, acción `KdeTextButton` `clear_compose` → limpia texto.
  - `Box`: `KdeTextField` en `BottomStart` (label `click_here_to_type`, `focusRequester`, padding horizontal `16.dp`, inferior `80.dp`); `KdeTextButton` en `BottomEnd` con texto `send_compose`, icono `Icons.Default.Send`, habilitado si el texto no está vacío, `onClick = sendComposed()`.

### 5.12 `ClipboardFloatingActivity`

Archivo: `plugins/clipboard/ClipboardFloatingActivity.kt`

- **No tiene UI Compose ni pantalla visible** (`ComponentActivity` directa; sin `setContent`). `theme=@style/Theme.Transparent`, `excludeFromRecents=true`.
- Comentario de clase: actividad para acceder al portapapeles en Android 10+ elevándose sobre otras apps; invisible, sin interacción; se dispara desde notificación persistente, mosaico de Ajustes rápidos o `ClipboardListener`; requiere permisos privilegiados opcionales (`READ_LOGS`/`SYSTEM_ALERT_WINDOW` por `adb` según el comentario).
- `onCreate`: ajusta `window.attributes` con `dimAmount = 0f` y flags `FLAG_LAYOUT_NO_LIMITS | FLAG_NOT_TOUCH_MODAL`.
- `onWindowFocusChanged(hasFocus)`: al recibir foco llama a `ClipboardListener.instance(this).onClipboardChanged()`; si `intent.getBooleanExtra(KEY_SHOW_TOAST = "SHOW_TOAST", false)` muestra toast `pref_plugin_clipboard_sent`; termina con `finish()`.
- `getIntent(context, showToast: Boolean)`: intent explícito con `EXTRA` `SHOW_TOAST` y flags `FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK`.
- No usa ViewModel, permisos de runtime ni diálogos.

### 5.13 `TrustedNetworksActivity`

Archivo: `ui/TrustedNetworksActivity.kt` (`ComposeActivity`, `label=trusted_networks`, padre `MainActivity`).

- Sin extras. En `onCreate` llama a `setComposeContent { TrustedNetworksScreen(onNavigateUp = { onBackPressedDispatcher.onBackPressed() }) }`.
- Toda la lógica y UI están en `TrustedNetworksScreen` (sección 3.5). Sin ViewModel.

### 5.14 `CustomDevicesActivity`

Archivo: `ui/CustomDevicesActivity.kt` (`ComposeActivity`, `exported=false`, `label=custom_devices_settings`, padre `MainActivity`).

- Sin extras. En `onCreate` usa `setContent { KdeTheme(this) { CustomDevicesRoute(onNavigateUp = { onBackPressedDispatcher.onBackPressed() }) } }`.
- Expone constantes y helper estático:
  - `KEY_CUSTOM_DEVICE_LIST_PREFERENCE = "device_list_preference"`.
  - `IP_DELIM = ","`.
  - `getCustomDeviceList(context): ArrayList<DeviceHost>` lee `"<packageName>_preferences"`, parte por `,`, valida con `DeviceHost.toDeviceHostOrNull` y ordena por `host.toString()`.
- Toda la UI/estado está en `CustomDevicesRoute`/`CustomDevicesScreen`/`CustomDevicesViewModel` (sección 3.6).

### 5.15 `AboutKDEActivity`

Archivo: `ui/about/AboutKDEActivity.kt` (`ComposeActivity`, `label=about_kde`, padre `MainActivity`).

- Sin extras. `onCreate`: `setContent { KdeTheme(this) { Scaffold(topBar = { AboutKDETopBar(onNavigateBack = { onBackPressedDispatcher.onBackPressed() }) }) { padding -> AboutKDEScreen(contentPadding = padding) } } }`.
- Usa un `TopAppBar` de Material3 (no `KdeTopAppBar`) con título `R.string.about_kde` y botón de flecha atrás con icono `ic_arrow_back_black_24dp` y `contentDescription = "Back"` literal. Sin ViewModel.

### 5.16 `LicensesActivity`

Archivo: `ui/about/LicensesActivity.kt` (`ComposeActivity`, `label=licenses`, padre `MainActivity`).

- Sin extras. Mantiene `scrollEvents = MutableSharedFlow<LicensesEvent>()`.
- `onCreate`: `setContent { KdeTheme(this) { Scaffold(topBar = { LicensesTopBar(...) }) { padding -> LicensesScreen(eventFlow = scrollEvents, contentPadding = padding) } } }`.
- `LicensesTopBar` (`TopAppBar` de Material3, título `R.string.licenses`):
  - Navegación atrás → `onBackPressedDispatcher.onBackPressed()`.
  - Acciones: flecha arriba (`ic_arrow_upward_black_24dp`, descripción `"Scroll to top"`) emite `LicensesEvent.ScrollToTop` en `lifecycleScope`; flecha abajo (`ic_arrow_downward_black_24dp`, descripción `"Scroll to bottom"`) emite `LicensesEvent.ScrollToBottom`.
- Sin ViewModel.

### 5.17 `EasterEggActivity`

Archivo: `ui/about/EasterEggActivity.kt` (`ComposeActivity`, `label=easter_egg`, padre `MainActivity`).

- Sin extras. En `onCreate`: `requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_NOSENSOR`; `setContent { KdeTheme(this) { EasterEggScreen() } }`.
- La UI y lógica (acelerómetro, long press, fondos, icono Konqi) están en `EasterEggScreen` (sección 3.4). Sin ViewModel.

### 5.18 `QuitActivity` (solo debug)

Archivo: `src/debug/java/org/kde/kdeconnect/QuitActivity.kt`; declarada solo en `src/debug/AndroidManifest.xml` (`exported=true`, `excludeFromRecents=true`, `noHistory=true`, `theme=@android:style/Theme.NoDisplay`).

- Hereda de `android.app.Activity` (no Compose, sin UI).
- `onCreate`: `stopService(Intent(this, BackgroundService::class.java))`, `finishAndRemoveTask()` y `Process.killProcess(Process.myPid())`.

---

## 6. Flujos principales

### 6.1 Emparejamiento

1. **Entrada**: launcher, notificación de emparejamiento, `FLAG_FORCE_OVERVIEW`, selección guardada o `EXTRA_DEVICE_ID`.
2. `MainActivity` resuelve `initialDestination` y `KdeConnectApp` crea la `NavBackStack` con `rememberNavBackStack(initialDestination)`; la pila contiene directamente `OverviewDestination` o `DeviceDestination(id)` según el intent/selección.
3. `PairingRoute`:
   - Observa dispositivos (`KdeConnect.addDeviceListChangedCallback("PairingRoute")`), conectividad (`BackgroundService.isConnectedToNonCellularNetwork`), permisos (`POST_NOTIFICATIONS`, `ACCESS_LOCAL_NETWORK`) y red de confianza (`TrustedNetworkHelper.isTrustedNetwork`).
   - `PairingViewModel.updateDevices` clasifica en conectados (`reachable && paired`), disponibles (`reachable && !paired`) y recordados (`!reachable && paired`).
   - La UI muestra avisos de permisos/red y listas; `onRefresh` fuerza redescubrimiento y muestra spinner 1500 ms.
4. Al pulsar un dispositivo, `PairingRoute` busca el `Device` en `PairingViewModel.allDevices` y llama a `onDeviceClick`; `KdeConnectApp.navigateDevice` guarda la selección y llama a `backStack.navigateDevice(deviceId)` (pila `[OverviewDestination, DeviceDestination(deviceId)]` si venía de `OverviewDestination`).
5. `DeviceRoute`:
   - Si el dispositivo no existe: vuelve a `OverviewDestination`.
   - Si no está emparejado y es accesible: `DevicePairingScreen`:
     - `NotPaired`: botón `request_pairing` → `device.requestPairing()`.
     - `Requested`: rueda de progreso; se puede cancelar desde el menú de la barra (`cancel_pairing` → `device.cancelPairing()`).
     - `RequestedByPeer`: muestra clave de verificación y botones aceptar/rechazar; aceptar → `device.acceptPairing()`, rechazar → `device.cancelPairing()` + `onNavigateToOverview()`.
   - Los callbacks de `PairingHandler` refrescan la UI; si falla el emparejamiento se muestra `pairingErrorMessage` en `DevicePairingScreen`; si el dispositivo se desempareja se limpia el error y se refresca.
   - Si llega una notificación de emparejamiento: `MainActivity.resolveIntentDestination` aplica `acceptPairing()`/`cancelPairing()` según `PAIR_REQUEST_STATUS` antes de navegar; `pending` abre el dispositivo.
6. **Resultado**: si el dispositivo pasa a `Paired` y es accesible, `DeviceRoute` muestra `PluginsScreen`; si está emparejado pero no accesible, `DeviceErrorScreen`; si no está emparejado y no es accesible, `DeviceErrorScreen`.
7. **Alternativas desde `PairingRoute`**: menú de desbordamiento → `CustomDevicesActivity` o `TrustedNetworksActivity`; fila de aviso de ubicación/navegación → ajustes del WiFi o de la app.

### 6.2 Ver dispositivo y plugins

1. Desde el drawer (`MainDrawerContent`) o desde `PairingRoute` se navega a `DeviceDestination(deviceId)`.
2. `DeviceRoute` muestra en la barra superior el nombre del dispositivo y, si está emparejado y accesible, un subtítulo con batería y conectividad.
3. Menú de desbordamiento:
   - Entradas de `Plugin.getUiMenuEntries()` de plugins cargados (solo accesibles): p. ej. `PingPlugin` (enviar ping), `FindRemoteDevicePlugin` (hacer sonar), `ClipboardPlugin` (envío manual si la sincronización automática no está disponible).
   - `PluginSettingsActivity` (si está emparejado o accesible).
   - Información de cifrado (si accesible): diálogo con huellas locales/remotas y versión de protocolo.
   - Desemparejar (si emparejado): `device.unpair()` y vuelve a `OverviewDestination`.
   - Cancelar emparejamiento (si `PairState.Requested`).
4. Si está emparejado y accesible, `PluginsScreen` muestra:
   - Botones de plugins de `Plugin.getUiButtons()` en cuadrícula (`plugins_columns` = 2 por defecto, 3 en landscape/w820dp). Cada botón lanza la actividad correspondiente:
     - `MousePadPlugin` → `MousePadActivity` (y `BigscreenActivity` en TV si no se oculta la entrada).
     - `MprisPlugin` → `MprisActivity`.
     - `RunCommandPlugin` → `RunCommandActivity`.
     - `SharePlugin` → `SendFileActivity`.
     - `PresenterPlugin` → `PresenterActivity`.
     - `DigitizerPlugin` → `DigitizerActivity`.
     - `ClipboardPlugin` → envío manual de portapapeles (sin pantalla nueva) si no hay sincronización automática.
   - Secciones de plugins que requieren permisos obligatorios (`device.pluginsWithoutPermissions`) u opcionales (`device.pluginsWithoutOptionalPermissions`), filtrados por `isPluginEnabled`. Al pulsar uno se abre `PluginDialogHost` con `PluginDialogSpec` (permisos, ajustes del sistema, ajustes del plugin o acción positiva).
5. Si el dispositivo está desconectado, `DeviceErrorScreen` permite `PullToRefreshBox` para forzar `BackgroundService.ForceRefreshConnections` (spinner 1500 ms). `DeviceRoute` mantiene `DeviceViewModel.isRefreshing` y el mensaje de error de emparejamiento.

### 6.3 Ajustes generales

1. Drawer → `SettingsDestination` (`[OverviewDestination, SettingsDestination]`).
2. `SettingsRoute`:
   - Editar nombre del dispositivo en diálogo; se persiste con `DeviceHelper.setDeviceName` y `MainViewModel` actualiza la cabecera del drawer al escuchar la preferencia.
   - Cambiar tema (`ThemeUtil.KEY_APP_THEME`); `KdeTheme` reacciona en caliente.
   - Notificación persistente: en API 26+ abre los ajustes de notificación del sistema; antes usa interruptor y actualiza el servicio.
   - Abrir `TrustedNetworksActivity` (al volver refresca conexiones) y `CustomDevicesActivity` (al volver actualiza contador).
   - Activar/desactivar Bluetooth: en API 31+ solicita `BLUETOOTH_CONNECT`/`BLUETOOTH_SCAN` tras diálogo; al conceder guarda la preferencia y refresca conexiones.
   - Exportar registros: selector de archivo (`CreateFileResultContract`, `text/plain`, `kdeconnect-log.txt`) y volcado `logcat -d` con cabecera.
   - Fila "Más ajustes" deshabilitada como marcador.

### 6.4 Compartir

1. **Desde otra app** (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`): se abre `ShareActivity` (`exported=true`).
   - Si llega `EXTRA_DEVICE_ID` (por ejemplo `ShareChooserTargetService` o `Intent.EXTRA_SHORTCUT_ID` en API 29+), comparte directamente con ese dispositivo y termina.
   - Si no, carga dispositivos de `KdeConnect` que cumplan: `isPaired`, plugin `SharePlugin` habilitado y (`intentHasUrl` o `isReachable`). Actualiza al cambiar la lista de dispositivos y muestra `ShareScreen` con `PullToRefreshBox`.
2. Al seleccionar dispositivo:
   - Si no existe: toast `unknown_device`, cierra.
   - Si no está accesible y el intent contiene URLs: guarda las URLs en `DefaultPreferences` (`"key_unreachable_url_list" + deviceId`) para entrega posterior y muestra toast `unreachable_share_toast`; cierra.
   - Si no está accesible y no hay URLs: toast `error_not_reachable`; cierra.
   - Si está accesible: `SharePlugin.share(intent)` decide:
     - Streams de archivos (`IntentHelper.streamsFromIntent`) → `sendFiles`.
     - URLs (`IntentHelper.parseIntentUrls`) → `sendUrls`.
     - Texto (`Intent.EXTRA_TEXT`) → `sendText`.
     - Al terminar llama `finish()`.
3. **Enviar archivos desde el dispositivo**:
   - Botón de plugin `SharePlugin.getUiButtons()` → `SendFileActivity` con `deviceId` → selector `ACTION_GET_CONTENT` múltiple → `SharePlugin.sendFiles`.
   - Acción de notificación persistente "Enviar archivos" (solo con un dispositivo conectado) → mismo `SendFileActivity`.
4. **Atajos**: `SharePlugin` publica un atajo dinámico por dispositivo que abre `MainActivity` con `EXTRA_DEVICE_ID`; `res/xml/shortcuts.xml` declara `ShareActivity` como `<share-target>`.

### 6.5 Ajustes de plugin

1. Desde `DeviceRoute` (menú `device_menu_plugins`), desde `MprisActivity`/`MousePadActivity`/`DigitizerActivity` (botón de ajustes) o desde `RemoteKeyboardService` (tecla de ajustes del IME) se abre `PluginSettingsActivity` con `EXTRA_DEVICE_ID` y, opcionalmente, `EXTRA_PLUGIN_KEY`.
2. `PluginSettingsActivity` crea `PluginSettingsRoute`:
   - Si `initialPluginKey == null`: muestra `PluginSettingsListScreen` con todos los plugins soportados por el dispositivo (`PluginFactory.sortPluginList(device.supportedPlugins)`), ordenados por nombre.
   - Cada fila tiene interruptor para habilitar/deshabilitar (`device.setPluginEnabled`) y, si `enabled && info.hasSettings && isReachable && isPaired`, al pulsar la fila se abre el detalle; si no se cumple esa condición, pulsar la fila también alterna el interruptor.
   - `onTogglePlugin` refresca el estado y `PluginSettingsRoute` escucha `PluginsChangedListener`.
3. En detalle, `PluginSettingsDetailScreen` muestra `PluginSettingsContent` según el tipo de plugin y las pantallas de la sección 4.3. La flecha Atrás vuelve a la lista si se abrió desde ella; si se abrió directamente con `initialPluginKey`, cierra la actividad.
4. Menú de estadísticas (`PluginStatsMenu`) en lista y detalle si `SDK_INT > N`; diálogo con `DeviceStats.getStatsForDevice(deviceId)`.
5. Al completar permisos o volver de ajustes del sistema desde `PluginDialogHost` con `reloadPluginsOnResult`, se recargan los plugins de todos los dispositivos (`KdeConnect.reloadAllDevicePlugins()`); en SFTP, además, `saveStorageList` llama a `plugin.device.launchBackgroundReloadPluginsFromSettings()` para recargar los plugins de ese dispositivo.

### 6.6 Permisos y diálogos

| Permiso / acceso | Dónde se gestiona | Comportamiento |
|---|---|---|
| `ACCESS_LOCAL_NETWORK` (API `CINNAMON_BUN`+) | `MainActivity.requestUpfrontPermissionsIfNeeded`; `PairingRoute` (`localNetworkPermissionLauncher`) | Petición inicial múltiple en `MainActivity`; si se concede refresca conexiones e incrementa `permissionsVersion`. En `PairingRoute`, si ya se pidió y no hay rationale abre ajustes de la app; si no, lanza permiso y marca `permission_prefs`. |
| `POST_NOTIFICATIONS` (API 33+) | `MainActivity`; `PairingRoute` (`notificationPermissionLauncher`) | Igual que el anterior; al conceder recarga plugins (`reloadAllDevicePlugins`). |
| `BLUETOOTH_CONNECT` + `BLUETOOTH_SCAN` (API 31+) | `SettingsRoute` (`bluetoothPermissionsLauncher`) | Al activar Bluetooth desde ajustes: si faltan permisos muestra diálogo `showBluetoothPermissionDialog`; si se conceden guarda `bluetooth_enabled` y refresca conexiones. |
| `ACCESS_FINE_LOCATION` | `TrustedNetworksScreen` (`locationPermissionLauncher`) | Al activar "Permitir todas las redes" sin permiso muestra diálogo y solicita permiso; al conceder desactiva `allowAll` y recarga el SSID. |
| `CAMERA` | `FindMyPhonePluginSettingsScreen` (`cameraPermissionLauncher`); `FindMyPhonePlugin.startFlashing` comprueba permiso | Activar linterna sin permiso lanza solicitud; denegación con/sin rationale muestra toast y puede abrir ajustes de la app; si se revoca el permiso se limpia la preferencia. |
| `RECORD_AUDIO` | `BigscreenActivity` (`micPermissionLauncher`) | Botón de micrófono: si `plugin.hasMicPermission()` inicia reconocimiento; si no, diálogo `showMicPermissionDialog` y solicitud; si se concede lanza `RecognizerIntent`. |
| Permisos de plugins (`PluginDialogSpec.permissions`) | `DeviceRoute` → `PluginDialogHost` (`RequestMultiplePermissions`) | Se muestran para `pluginsWithoutPermissions` y `pluginsWithoutOptionalPermissions`; al aceptar se piden los permisos del spec, se recargan plugins si corresponde y, si incluye `WRITE_EXTERNAL_STORAGE` concedido en API 29+, se abre `OpenDocumentTree` para Share. |
| Ajustes especiales de plugins (`intentAction`) | `PluginDialogHost` | Lanza el intent del `PluginDialogSpec`: p. ej. `Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` (SFTP con `MANAGE_EXTERNAL_STORAGE`), `Settings.ACTION_INPUT_METHOD_SETTINGS` (teclado remoto), `android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS` (notificaciones), `Settings.ACTION_ACCESSIBILITY_SETTINGS` (receptor de ratón). |
| Ajustes del plugin (`openPluginSettings`) | `PluginDialogHost` | Abre `PluginSettingsActivity` con `deviceId` y `pluginKey` (usado por SFTP en modo SAF sin permiso). |
| Ajustes de la app / sistema | `PairingRoute` (`openAppDetailsSettings`), `SettingsRoute` (notificaciones O+, Bluetooth), `FindMyPhonePluginSettingsScreen` | Abren `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` o `ACTION_NOTIFICATION_SETTINGS`/`APP_NOTIFICATION_SETTINGS`. |
| `READ_LOGS` / `SYSTEM_ALERT_WINDOW` | `ClipboardFloatingActivity` (comentario de clase), no solicitados por UI | Permisos privilegiados opcionales para lectura de portapapeles en segundo plano; se conceden vía `adb` según el comentario. |

Diálogos relevantes por pantalla:

- `PairingRoute`: sin diálogo propio; `PairingScreen` muestra filas de aviso clicables.
- `DeviceRoute`: diálogo de cifrado (`showEncryptionDialog`) y `PluginDialogHost` para permisos de plugins.
- `SettingsRoute`: renombrar, tema, permiso Bluetooth.
- `TrustedNetworksScreen`: permiso de ubicación y confirmación de borrado de red.
- `CustomDevicesScreen`: `AddEditDeviceDialog` (alta/edición).
- `SftpPluginSettingsScreen`: diálogo de alta/edición de ubicación y modo selección.
- `NotificationsPluginSettingsScreen`: `extraOptionsApp` y `privacyOptionsApp`.
- `BigscreenActivity`: diálogo de permiso de micrófono.
- `RunCommandScreen`: diálogo informativo al añadir comando.
- `PluginSettingsRoute`: diálogo de estadísticas.

---

## 7. Recursos XML de plataforma que siguen existiendo

La UI de pantallas está migrada a Compose: no quedan layouts XML de actividades/fragmentos ni menús/preferencias XML de pantallas. Los recursos XML que permanecen son de plataforma o configuración y **no son pantallas Compose**:

| Archivo | Uso en código | Por qué no es UI de pantalla |
|---|---|---|
| `res/layout/widget_remotecommandplugin.xml` | `RunCommandWidgetProvider.updateAppWidget` (`RemoteViews`) | Layout de widget de Android; el launcher lo infla como `RemoteViews` (sin Compose). Contiene título, `ListView` de comandos y texto de error. |
| `res/layout/list_item_entry.xml` | `RunCommandWidgetDataProvider.getViewAt` (`RemoteViews`) | Elemento de lista del widget (`RemoteViewsService`), no una pantalla de la app. |
| `res/xml/remotecommandplugin_widget.xml` | `AppWidgetProviderInfo` declarado en `AndroidManifest.xml` para `RunCommandWidgetProvider` | Metadatos del widget (`minWidth`, `minHeight`, `initialLayout`, `resizeMode`, `previewImage`). |
| `res/xml/remotekeyboardplugin_method.xml` | Metadatos del `InputMethodService` `RemoteKeyboardService` | Configuración del IME (`input-method`, `supportsSwitchingToNextInputMethod`). |
| `res/xml/remotekeyboardplugin_keyboard.xml` | `RemoteKeyboardService.onCreateInputView`: `Keyboard(this, R.xml.remotekeyboardplugin_keyboard)` | Layout de teclado del IME basado en `KeyboardView`/`Keyboard` de plataforma; es una superficie de entrada del sistema, no una pantalla de la app. Sus teclas abren `PluginSettingsActivity` o `MainActivity`. |
| `res/xml/mouse_receiver_service.xml` y `res/xml-v34/mouse_receiver_service.xml` | `KdeConnectAccessibilityService` (`android:resource="@xml/mouse_receiver_service"` en manifiesto) | Configuración del `AccessibilityService` (feedback, flags, tipos de evento, `canPerformGestures`, `canRetrieveWindowContent`; la variante v34 añade `flagInputMethodEditor`). |
| `res/xml/shortcuts.xml` | Meta-data `android.app.shortcuts` de `MainActivity` | Declara el `<share-target>` de `ShareActivity` para el sistema; no es una pantalla. Los atajos dinámicos se crean en código. |
| `res/xml/fileprovider_paths.xml` | `FileProvider` (`${applicationId}.fileprovider`) | Configuración de rutas para compartir archivos. |
| `res/xml/network_security_config.xml` | `android:networkSecurityConfig` de `<application>` | Configuración de seguridad de red. |
| `res/xml/data_extraction_rules.xml` | `android:dataExtractionRules` de `<application>` | Reglas de backup/extracción. |
| `res/values/styles.xml` | Tema de aplicación `KdeConnectTheme.NoActionBar`, `KdeConnectThemeBase`, `Theme.Transparent` (usado por `ClipboardFloatingActivity`) | Solo define el marco de ventana (sin ActionBar, barras transparentes, ventana translúcida). Colores/tipografía provienen de `KdeTheme` en Compose. |
| `res/values/consts.xml` (+ `values-land`, `values-w820dp`) | `PluginsScreen` lee `R.integer.plugins_columns` | Número de columnas de botones de plugins (`2` por defecto, `3` en landscape y `w820dp`). |
| Resto de recursos XML (`strings.xml`, `colors.xml`, `dimens.xml`, drawables vectoriales, adaptive icons/mipmaps) | Recursos de Android | No son layouts ni pantallas. |

Además, aunque no son recursos XML de layout, existen dos vistas de plataforma fuera de Compose:

- `RemoteKeyboardService` usa `KeyboardView` con el XML del teclado (IME, sección anterior).
- `KdeConnectAccessibilityService` crea un `ImageView` de superposición (`TYPE_ACCESSIBILITY_OVERLAY`) por código con `R.drawable.mouse_pointer` para dibujar el puntero remoto; es un overlay de servicio, no una pantalla.

---

## 8. Tabla resumen de pantallas, rutas y actividades

### 8.1 Destinos del `NavDisplay`

| Tipo | Nombre / destino | Archivo | Propósito |
|---|---|---|---|
| Destino | `OverviewDestination` (`data object`) | `ui/compose/screen/pairing/PairingRoute.kt` | Emparejamiento y listado de dispositivos (conectados, disponibles, recordados) |
| Destino | `DeviceDestination(deviceId: String)` (`data class`) | `ui/compose/screen/device/DeviceRoute.kt` | Estado del dispositivo, emparejamiento, plugins y acciones del dispositivo |
| Destino | `SettingsDestination` (`data object`) | `ui/compose/screen/settings/SettingsRoute.kt` | Ajustes generales de la app |
| Destino | `AboutDestination` (`data object`) | `ui/compose/screen/about/AboutRoute.kt` | Información de la aplicación, autores y accesos a licencias/KDE/easter egg |
| Shell | `KdeConnectApp` | `ui/compose/KdeConnectApp.kt` | `NavDisplay`, `NavBackStack`, drawer modal/adaptativo y ciclo de vida |
| Drawer | `MainDrawerContent` | `ui/compose/KdeConnectApp.kt` | Cabecera local, lista de dispositivos, emparejar, ajustes, acerca de |

### 8.2 Pantallas Compose y componentes de pantalla

| Pantalla / composable | Archivo | Propósito |
|---|---|---|
| `PairingRoute` | `ui/compose/screen/pairing/PairingRoute.kt` | Contenedor de emparejamiento: permisos, conectividad, refresco y acciones |
| `PairingScreen` | `ui/compose/screen/pairing/PairingScreen.kt` | Lista con pull-to-refresh y avisos de emparejamiento |
| `PairingViewModel` / `PairingUiState` | `ui/compose/screen/pairing/PairingViewModel.kt`, `PairingUiState.kt` | Estado de dispositivos, permisos y refresco |
| `DeviceRoute` | `ui/compose/screen/device/DeviceRoute.kt` | Contenedor del dispositivo: barra, menú, cuerpo y diálogos |
| `DeviceViewModel` | `ui/compose/screen/device/DeviceViewModel.kt` | Estado de refresco y error de emparejamiento |
| `PluginsScreen` | `ui/compose/screen/device/PluginsScreen.kt` | Cuadrícula de botones de plugins y listas de permisos |
| `DeviceErrorScreen` | `ui/compose/screen/device/DeviceErrorScreen.kt` | Mensaje de dispositivo no disponible con pull-to-refresh |
| `DevicePairingScreen` | `ui/compose/screen/device/DevicePairingScreen.kt` | Estados de solicitud/aceptación/rechazo de emparejamiento |
| `SettingsRoute` | `ui/compose/screen/settings/SettingsRoute.kt` | Pantalla de ajustes generales y sus diálogos |
| `AboutRoute` | `ui/compose/screen/about/AboutRoute.kt` | Contenedor de "Acerca de" |
| `AboutScreen` | `ui/compose/screen/about/AboutScreen.kt` | Tarjeta de app, acciones y autores |
| `AboutKDEScreen` | `ui/compose/screen/aboutkde/AboutKDEScreen.kt` | Información de KDE con tarjetas HTML y Konqi |
| `LicensesScreen` | `ui/compose/screen/licenses/LicensesScreen.kt` | Texto de licencias cargado desde `raw/license` |
| `EasterEggScreen` | `ui/compose/screen/easteregg/EasterEggScreen.kt` | Huevo de Pascua con acelerómetro, iconos y fondos |
| `TrustedNetworksScreen` | `ui/compose/screen/trustednetworks/TrustedNetworksScreen.kt` | Gestión de redes WiFi de confianza |
| `CustomDevicesRoute` / `CustomDevicesScreen` | `ui/compose/screen/customdevices/CustomDevicesScreen.kt` | Lista de hosts personalizados, alta/edición, swipe y deshacer |
| `CustomDevicesViewModel` | `ui/compose/screen/customdevices/CustomDevicesViewModel.kt` | Estado, persistencia, ping y diálogos |
| `ShareScreen` | `ui/compose/screen/share/ShareScreen.kt` | Selector de dispositivo para compartir con pull-to-refresh |
| `PluginSettingsRoute` (`PluginSettingsListScreen`, `PluginSettingsDetailScreen`, `PluginSettingsContent`) | `ui/compose/screen/pluginsettings/PluginSettingsRoute.kt` | Lista/detalle de ajustes de plugins |
| `ClipboardPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Ajuste de portapapeles (omitir sensibles) |
| `PresenterPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Teclas de volumen y sensibilidad del presentador |
| `RemoteKeyboardIMEPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Ajuste de teclado remoto (solo edición) |
| `DigitizerPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Ocultar botón de dibujo y lado del botón |
| `MousePadPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Ajustes de mousepad, gestos, scroll, giroscopio, teclas y TV |
| `MprisPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Intervalo, notificación, keep watching y volumen MPRIS |
| `RunCommandPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Nombre como título/subtítulo en controles |
| `SmsPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | MMS para grupos/texto largo y umbral |
| `TelephonyPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SimplePluginSettingsScreens.kt` | Números bloqueados |
| `NotificationsPluginSettingsScreen` | `ui/compose/screen/pluginsettings/NotificationsPluginSettingsScreen.kt` | Filtro de apps, opciones de privacidad y pantalla apagada |
| `SharePluginSettingsScreen` | `ui/compose/screen/pluginsettings/SharePluginSettingsScreen.kt` | Carpeta de destino y notificación |
| `FindMyPhonePluginSettingsScreen` | `ui/compose/screen/pluginsettings/FindMyPhonePluginSettingsScreen.kt` | Tono y linterna para encontrar el teléfono |
| `SftpPluginSettingsScreen` | `ui/compose/screen/pluginsettings/SftpPluginSettingsScreen.kt` | Ubicaciones de almacenamiento SFTP |
| `MprisNowPlayingScreen` | `plugins/mpris/MprisNowPlayingScreen.kt` | Controles "Reproduciendo ahora" de MPRIS |
| `SystemVolumeScreen` | `plugins/systemvolume/SystemVolumeScreen.kt` | Volumen por sumidero del sistema |
| `RunCommandScreen` / `RunCommandAppBar` / `OutputCard` | `plugins/runcommand/RunCommandScreen.kt` | Pantalla de comandos remotos, salida y acciones |
| `DrawingPad` | `plugins/digitizer/DrawingPad.kt` | Lienzo de digitizer con rejilla y eventos de herramienta |
| `KeyCaptureField` | `plugins/mousepad/KeyCaptureField.kt` | Captura invisible de teclado para mousepad |
| `KeyEventHelper` | `plugins/mousepad/KeyEventHelper.kt` | Traducción de eventos de teclas a paquetes KDE Connect |
| `PresenterScreen` (privado) | `plugins/presenter/PresenterActivity.kt` | UI de presentador (botones, temporizador, zoom, puntero) |
| `ComposeSendScreen` (privado) | `plugins/mousepad/ComposeSendActivity.kt` | Redacción de texto para enviar al host |
| `DeviceDisconnectedOverlay` | `ui/compose/components/DeviceDisconnectedOverlay.kt` | Superposición bloqueante cuando el dispositivo no está accesible |
| `PluginDialogHost` | `ui/compose/components/PluginPermissionDialog.kt` | Renderiza `PluginDialogSpec` y gestiona permisos/intents/ajustes |

### 8.3 Actividades independientes

| Actividad | Archivo | UI / propósito |
|---|---|---|
| `MainActivity` | `ui/MainActivity.kt` | Contenedor de `KdeConnectApp`; resuelve intents, permisos iniciales y selección |
| `PluginSettingsActivity` | `ui/PluginSettingsActivity.kt` | Ajustes de plugins para un dispositivo (`deviceId`, `pluginKey?`) |
| `MprisActivity` | `plugins/mpris/MprisActivity.kt` | Control MPRIS y volumen del sistema; pestañas play/dispositivos; teclas de volumen |
| `MousePadActivity` | `plugins/mousepad/MousePadActivity.kt` | Touchpad/teclado remoto; gestos, giroscopio, teclas y composición |
| `BigscreenActivity` | `plugins/mousepad/BigscreenActivity.kt` | Mando remoto para TV; botones de navegación y dictado por voz |
| `ComposeSendActivity` | `plugins/mousepad/ComposeSendActivity.kt` | Redactar y enviar texto al host |
| `SendKeystrokesToHostActivity` | `plugins/mousepad/SendKeystrokesToHostActivity.kt` | Recibe texto `text/x-keystrokes` y lo envía al host (con envío automático seguro) |
| `DigitizerActivity` | `plugins/digitizer/DigitizerActivity.kt` | Tablet gráfica/digitizer con pantalla completa y `DrawingPad` |
| `FindMyPhoneActivity` | `plugins/findmyphone/FindMyPhoneActivity.kt` | Pantalla de "encontrado" sobre bloqueo; reproduce tono y linterna |
| `RunCommandActivity` | `plugins/runcommand/RunCommandActivity.kt` | Lista y ejecución de comandos, salida y atajos |
| `RunCommandUrlActivity` | `plugins/runcommand/RunCommandUrlActivity.kt` | Deep link `kdeconnect://runcommand/...`; ejecuta y cierra (UI solo en error) |
| `RunCommandWidgetConfigActivity` | `plugins/runcommand/RunCommandWidgetConfigActivity.kt` | Configuración del widget de comandos (elige dispositivo) |
| `ShareActivity` | `plugins/share/ShareActivity.kt` | Destino de `ACTION_SEND`/`SEND_MULTIPLE`; selector de dispositivo y envío |
| `SendFileActivity` | `plugins/share/SendFileActivity.kt` | **Sin UI**: abre el selector de archivos y envía al dispositivo |
| `ClipboardFloatingActivity` | `plugins/clipboard/ClipboardFloatingActivity.kt` | **Sin UI**: actividad transparente para sincronizar el portapapeles |
| `PresenterActivity` | `plugins/presenter/PresenterActivity.kt` | Control de presentación: diapositivas, pantalla completa, temporizador, zoom y puntero |
| `TrustedNetworksActivity` | `ui/TrustedNetworksActivity.kt` | Contenedor de `TrustedNetworksScreen` |
| `CustomDevicesActivity` | `ui/CustomDevicesActivity.kt` | Contenedor de `CustomDevicesRoute` |
| `AboutKDEActivity` | `ui/about/AboutKDEActivity.kt` | Contenedor de `AboutKDEScreen` con barra propia |
| `LicensesActivity` | `ui/about/LicensesActivity.kt` | Contenedor de `LicensesScreen` con acciones de scroll |
| `EasterEggActivity` | `ui/about/EasterEggActivity.kt` | Contenedor de `EasterEggScreen` en orientación sin sensor |
| `QuitActivity` (debug) | `src/debug/java/org/kde/kdeconnect/QuitActivity.kt` | **Sin UI**: detiene el servicio, cierra la tarea y mata el proceso |

### 8.4 Servicios/receivers con superficies de UI o puntos de entrada (no son pantallas Compose)

| Componente | Archivo | Papel |
|---|---|---|
| `RemoteKeyboardService` | `plugins/remotekeyboardime/RemoteKeyboardService.kt` | IME de plataforma (`KeyboardView` + XML); teclas para ocultar, ajustes, cambiar teclado y estado; abre `PluginSettingsActivity` o `MainActivity` |
| `RunCommandWidgetProvider` | `plugins/runcommand/RunCommandWidgetProvider.kt` | AppWidget `RemoteViews`; abre `RunCommandWidgetConfigActivity` y ejecuta comandos |
| `CommandsRemoteViewsService` / `RunCommandWidgetDataProvider` | `plugins/runcommand/RunCommandWidgetDataProvider.kt` | Adaptador `RemoteViews` de la lista de comandos del widget |
| `RunCommandControlsProviderService` | `plugins/runcommand/RunCommandControlsProviderService.kt` | Controles de dispositivo Android; abre `RunCommandActivity` o `MainActivity` |
| `ClipboardTileService` | `plugins/clipboard/ClipboardTileService.kt` | Mosaico de Ajustes rápidos; lanza `ClipboardFloatingActivity` |
| `ShareChooserTargetService` | `plugins/share/ShareChooserTargetService.kt` | Direct Share; lanza `ShareActivity` con `EXTRA_DEVICE_ID` |
| `KdeConnectAccessibilityService` | `KdeConnectAccessibilityService.kt` | Servicio de accesibilidad con overlay `ImageView` del puntero remoto; no es pantalla Compose |
| `MprisMediaNotificationReceiver` | `plugins/mpris/MprisMediaNotificationReceiver.kt` | Gestiona acciones de notificación y botones multimedia MPRIS |
| `FindMyPhoneReceiver` | `plugins/findmyphone/FindMyPhoneReceiver.kt` | Acción `foundIt` para detener sonido/linterna |
