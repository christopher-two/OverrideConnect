# Pantallas, rutas y actividades

Documentación técnica de la navegación y de todas las pantallas/actividades actuales de Override Connect Android tras la migración a Jetpack Compose y AndroidX Navigation 3.

Ruta base del código: `src/main/java/org/kde/kdeconnect/`.
Manifiesto principal: `src/main/AndroidManifest.xml` (y `src/debug/AndroidManifest.xml` para `QuitActivity`).
Todos los nombres, extras, rutas y claves citados corresponden al código fuente actual.

---

## 1. Visión general de la navegación

`MainActivity` muestra dos niveles de AndroidX Navigation 3:

- **Ventana** (`RouteApp`): el shell principal, o una pantalla que lo cubre entero (reproductor y huevo de pascua).
- **Shell principal** (`RouteMain`): tres pestañas, **Dispositivos**, **Ajustes** y **Acerca de**, cada una con su propia pila. Hay un solo `Scaffold` y una sola barra superior para todas sus pantallas.

En pantallas estrechas las pestañas están en una barra flotante inferior. En las anchas, en un panel lateral. Las acciones contextuales se agrupan en `KdeFabMenu`.

Las herramientas de los plugins también son pantallas de la app. Solo son actividades aparte las que se abren desde otra app o desde el sistema (sección 5).

### 1.1 Actividades declaradas en el manifiesto

Todas las actividades de UI heredan de `ComposeActivity` (`core/ui/src/main/java/org/kde/kdeconnect/core/ui/ComposeActivity.kt`), salvo `ClipboardFloatingActivity` y `SendFilesActivity` (que heredan directamente de `ComponentActivity` y no tienen UI Compose) y `QuitActivity` (solo debug, `Activity`).

`ComposeActivity` aplica `enableEdgeToEdge()` en `onCreate` y expone `setComposeContent { ... }`, que envuelve el contenido en `KdeTheme(this)`.

| Actividad | Paquete / archivo | Atributos relevantes del manifiesto |
|---|---|---|
| `MainActivity` | `src/main/java/org/kde/kdeconnect/app/MainActivity.kt` | `exported=true`, `launchMode=singleTop`; filtro `QS_TILE_PREFERENCES`. El alias `org.kde.kdeconnect.ui.MainActivity`, su nombre anterior, tiene `MAIN`+`LAUNCHER` y la meta-data `android.app.shortcuts` → `@xml/shortcuts`, para que los iconos y accesos directos ya puestos sigan funcionando |
| `FindMyPhoneActivity` | `feature/findmyphone/presentation/` | `configChanges=orientation\|screenSize`, `excludeFromRecents=true`, `launchMode=singleInstance` |
| `ClipboardFloatingActivity` | `plugins/clipboard/` | `theme=@style/Theme.Transparent`, `excludeFromRecents=true` |
| `ShareActivity` | `feature/share/presentation/` | `exported=true`; filtros `SEND` y `SEND_MULTIPLE` (`mimeType=*/*`); meta-data `chooser_target_service` → `ShareChooserTargetService` |
| `SendFilesActivity` | `feature/share/presentation/sendfiles/` | `exported=true`; alias `plugins.share.SendFileActivity` |
| `SendKeystrokesActivity` | `feature/remoteinput/presentation/keystrokes/` | `exported=true`; filtro `SEND` con `mimeType=text/x-keystrokes`; alias `plugins.mousepad.SendKeystrokesToHostActivity` |
| `RunCommandUrlActivity` | `feature/runcommand/presentation/link/` | `exported=true`; filtros `VIEW` y `NDEF_DISCOVERED` con `kdeconnect://runcommand`; alias `plugins.runcommand.RunCommandUrlActivity` |
| `RunCommandWidgetConfigActivity` | `feature/runcommand/presentation/widget/` | `exported=false`, `launchMode=singleTask`, `noHistory=true`, `excludeFromRecents=true` |
| `QuitActivity` (solo debug) | `src/debug/java/org/kde/kdeconnect/app/QuitActivity.kt` | `exported=true`, `excludeFromRecents=true`, `noHistory=true`, `theme=@android:style/Theme.NoDisplay` |

Los alias conservan el nombre con el que otras apps y los accesos directos ya guardados llaman a esas actividades.

La aplicación usa `android:theme="@style/KdeConnectTheme.NoActionBar"` y `android:enableOnBackInvokedCallback="true"`.

---

## 2. Navegación de `MainActivity`

Paquete `feature/navigation`. Qué pantalla corresponde a cada ruta se decide en `app/navigation` (`RootEntries.kt` y `MainEntries.kt`), el único sitio que conoce todas las pantallas.

### 2.1 Rutas

| Ruta | Pantalla | Barra superior |
|---|---|---|
| `RouteApp.Main` | Shell principal | La del shell |
| `RouteApp.Player(deviceId, playerName)` | `PlayerRoot` | Propia |
| `RouteApp.EasterEgg` | `EasterEggScreen` | No |
| `RouteMain.Devices` | `DeviceListRoot` | Sí |
| `RouteMain.Device(deviceId)` | `DeviceRoot` | Sí |
| `RouteMain.PluginList(deviceId)` | `PluginListRoot` | Sí |
| `RouteMain.PluginSettings(deviceId, pluginKey)` | `PluginSettingsRoot` | Sí |
| `RouteMain.RunCommand(deviceId)` | `RunCommandRoot` | Sí |
| `RouteMain.Presenter(deviceId)` | `PresenterRoot` | Sí |
| `RouteMain.RemoteInput(deviceId)` | `TouchpadRoot` | Sí |
| `RouteMain.ComposeText(deviceId)` | `ComposeTextRoot` | Sí |
| `RouteMain.Bigscreen(deviceId)` | `BigscreenRoot` | Sí |
| `RouteMain.Digitizer(deviceId)` | `DigitizerRoot` | Sí, menos a pantalla completa |
| `RouteMain.Settings` | `SettingsRoot` | Sí |
| `RouteMain.TrustedNetworks` | `TrustedNetworksEntry` | Sí |
| `RouteMain.CustomDevices` | `CustomDevicesEntry` | Sí |
| `RouteMain.About` | `AboutRoot` | No |
| `RouteMain.Licenses` | `LicensesRoot` | Sí |

Las rutas son `@Serializable` y solo llevan identificadores. `RouteTitles.kt` declara el título, el subtítulo y si la ruta tiene barra.

### 2.2 Piezas

| Pieza | Responsabilidad |
|---|---|
| `RootNavigator` | Pila de la ventana |
| `MainNavigator` | Pestaña activa y una pila por pestaña, en `MainNavigationState` |
| `NavigationController` | Lo que pueden pedir las pantallas: `showDevice`, `showPluginList`, `selectTab`, `back`... Coordina los dos navegadores |
| `NavigationStateSaver` | Guarda y restaura ambas pilas como JSON |
| `launchTargetFor` | Traduce el intent de entrada, ya leído como `LaunchRequest`, en `LaunchTarget` |
| `RootNavigationWrapper` | `NavDisplay` de la ventana y transición compartida del reproductor |
| `MainNavigationWrapper` | `NavDisplay` de la pestaña activa dentro de `MainShell` |
| `MainShell` | El `Scaffold`, la barra superior, el menú del botón y la navegación estrecha o ancha |

Los navegadores no dependen de Compose ni de Android. Koin los crea en `activityRetainedScope`: sobreviven a un giro y no se comparten entre actividades. Las pantallas no los reciben; reciben callbacks.

### 2.3 Atrás y pestañas

| Situación | Resultado |
|---|---|
| Atrás con una pantalla que cubre el shell | La cierra |
| Atrás dentro de una pestaña | Vuelve a la pantalla anterior de esa pestaña |
| Atrás en la raíz de Ajustes o Acerca de | Va a Dispositivos, tal como estaba |
| Atrás en la raíz de Dispositivos | Sale de la app |
| Elegir otra pestaña | La muestra como se dejó, con su pila y su desplazamiento |
| Elegir la pestaña activa | Vuelve a su raíz |
| Abrir un dispositivo | Pila `[Devices, Device(id)]`: Atrás lleva siempre a la lista |
| Dispositivo que no existe, desemparejado o rechazado | `showDevices()` |

Excepciones locales:

- `MainShell` cierra primero el menú del botón si está abierto.
- `StorageLocationsRoot` usa Atrás para salir del modo selección.
- `DigitizerRoot` recoge Atrás para salir de pantalla completa.

### 2.4 Barra superior y acciones de una pantalla

Una pantalla del shell no crea `Scaffold`. Recibe `paddingValues` y declara su barra con `ScreenChromeEffect` (`core/ui/shell`):

```kotlin
ScreenChromeEffect(
    ScreenChrome(
        title = device.name,          // por defecto, el de la ruta
        subtitle = subtitle,
        actions = listOf(...),        // con icono, botón; sin él, en el menú
        fabMenuItems = listOf(...),
    )
)
```

El título y el subtítulo ocupan una línea cada uno y se recortan con puntos suspensivos, porque el contenido reserva una altura fija para la barra. Para mostrar un aviso inferior se usa `LocalSnackbarHostState`.

`StandaloneShell` ofrece lo mismo a una pantalla alojada en su propia actividad. Lo usan las actividades que se abren desde otras apps (sección 5).

### 2.5 Modo ancho

`navigationLayoutFor` decide con el tamaño de la ventana, no con el tipo de dispositivo:

| Ventana | Navegación | Menú del botón |
|---|---|---|
| Menos de 600 dp de ancho, o más alta que ancha | Barra flotante inferior, solo en la raíz de cada pestaña | Junto a la barra |
| 600 dp o más y al menos tan ancha como alta | Panel lateral de 264 dp, siempre visible | Esquina inferior |
| 1200 dp o más, con la misma condición | Panel lateral de 320 dp | Esquina inferior |

Girar el dispositivo conserva la pantalla, las pilas y el texto escrito.

### 2.6 Transiciones

Están en `ScreenTransitions.kt` y sus duraciones en `MotionTokens`:

- Abrir: la pantalla nueva sube sobre la anterior. Volver: baja y descubre la anterior.
- Cambiar de pestaña: fundido.
- Reproductor: la tarjeta «Reproduciendo» crece hasta llenar la ventana. `Modifier.sharedPlayerBounds` marca los dos extremos (`core/ui/transition`) y necesita `LocalWindowTransitionScope`, que `RootNavigationWrapper` da a todas las pantallas de la ventana.

La carátula de la tarjeta usa `isContentScaled = false`: dentro del shell, la librería deja de medir su contenido durante la vuelta y se vería cortada.

### 2.7 Arranque e intents de `MainActivity`

| Constante | Valor | Uso |
|---|---|---|
| `EXTRA_DEVICE_ID` | `"deviceId"` | Abrir un dispositivo |
| `PAIR_REQUEST_STATUS` | `"pair_req_status"` | Respuesta a una solicitud de emparejamiento desde la notificación |
| `PAIRING_ACCEPTED` | `"accepted"` | Acepta y abre el dispositivo |
| `PAIRING_REJECTED` | `"rejected"` | Rechaza y muestra la lista |
| `PAIRING_PENDING` | `"pending"` | Abre el dispositivo sin responder |
| `FLAG_FORCE_OVERVIEW` | `"forceOverview"` | Muestra la lista. Cuenta que el extra exista, no su valor |

`onCreate` decide la primera pantalla en este orden:

1. Si hay navegación guardada, la restaura.
2. Si no, abre lo que pida el intent (`openRequestedScreen`).
3. Si no pide nada, abre el último dispositivo seleccionado, si todavía existe.
4. En otro caso se queda en la lista.

`onNewIntent` también usa `openRequestedScreen`, que primero responde al emparejamiento (`answerPairing`) y después navega a donde diga `launchTargetFor`. Ignora los intents relanzados desde Recientes (`FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY`). Un dispositivo desconocido lleva a la lista.

La selección se guarda con `SetLastDeviceUseCase` (preferencias `stored_menu_selection`, clave `selected_device`) cada vez que cambia `MainNavigationState.selectedDeviceId`. Volver a la lista la borra, así que el siguiente arranque empieza en ella.

#### Permisos iniciales (`requestUpfrontPermissionsIfNeeded`)

En `onCreate` con `savedInstanceState == null`, comprueba:

- `Manifest.permission.ACCESS_LOCAL_NETWORK` si `Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN`.
- `Manifest.permission.POST_NOTIFICATIONS` si `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU`.

Añade los permisos que no estén concedidos y para los que `ActivityCompat.shouldShowRequestPermissionRationale` sea `false`, y los solicita con `ActivityResultContracts.RequestMultiplePermissions` (`upfrontPermissionsLauncher`). Los concedidos pasan a `MainViewModel.onPermissionsGranted` (sección 6.6).

### 2.8 Intents, notificaciones, atajos y deep links

`MainActivity` no declara `<data>` propio para deep links; su navegación depende de extras y del estado guardado. Las fuentes de intents son:

| Origen | Destino / extras |
|---|---|
| Launcher (`MAIN` + `LAUNCHER`) | `MainActivity`; arranque normal. |
| Ajustes del mosaico de Ajustes rápidos (`QS_TILE_PREFERENCES`) | `MainActivity`; se abre con el último dispositivo seleccionado o con la lista. |
| Notificación persistente de `BackgroundService` | `MainActivity` con acción `org.kde.kdeconnect.FOREGROUND_NOTIFICATION`, `FLAG_ACTIVITY_CLEAR_TOP` y `EXTRA_DEVICE_ID` si hay exactamente un dispositivo conectado (`isReachable && isPaired`). Si hay varios, sin extra. |
| Acción de notificación "Enviar portapapeles" | `ClipboardFloatingActivity` (solo si `!ClipboardPlugin.canSyncAutomatically(this)`), acción `org.kde.kdeconnect.FOREGROUND_NOTIFICATION_SEND_CLIPBOARD`, con `SHOW_TOAST=true`. |
| Acción de notificación "Enviar archivos" | `SendFilesActivity` con el identificador (solo con un dispositivo conectado). |
| Acción de notificación "Ejecutar comando" | `AppScreens.tool(..., ToolScreen.RunCommand)` (solo si el dispositivo tiene comandos en `RunCommandPlugin`). |
| Notificación de solicitud de emparejamiento (`PairingNotifierImpl`) | `MainActivity` con `EXTRA_DEVICE_ID` y `PAIR_REQUEST_STATUS`: contenido con acción `org.kde.kdeconnect.PAIRING_PENDING.<deviceId>` y valor `pending`; acción aceptar con `org.kde.kdeconnect.PAIRING_ACCEPTED.<deviceId>` y `accepted`; acción rechazar con `org.kde.kdeconnect.PAIRING_REJECTED.<deviceId>` y `rejected`. Flags `FLAG_ACTIVITY_CLEAR_TOP`. |
| Notificación multimedia MPRIS (`MprisMediaSession`) | `AppScreens.tool(..., ToolScreen.Player, playerName)`. Abre `RouteApp.Player`; Atrás lleva al dispositivo. |
| Notificación de Find My Phone (`FindMyPhonePlugin`) | `FindMyPhoneActivity` con `EXTRA_DEVICE_ID`; su acción de "encontrado" usa `FindMyPhoneReceiver` (`org.kde.kdeconnect.plugins.findmyphone.foundIt`) para detener sonido/luz. |
| Controles de dispositivo (`RunCommandControlsProviderService`) | Si el dispositivo está accesible: `AppScreens.tool(..., ToolScreen.RunCommand)`; si no: `MainActivity` con `EXTRA_DEVICE_ID`. |
| Teclado remoto (`RemoteKeyboardService`) tecla de ajustes | Si hay exactamente una instancia de `RemoteKeyboardIMEPlugin`: `AppScreens.pluginSettings(deviceId, pluginKey)`. Si no: `MainActivity` con `FLAG_FORCE_OVERVIEW=true` y flags `NEW_TASK \| CLEAR_TOP`. |
| Atajo dinámico de `SharePlugin` | `ShortcutInfoCompat` con id `device.deviceId`, intent `MainActivity` con acción `ACTION_VIEW` y `EXTRA_DEVICE_ID`; categoría `org.kde.kdeconnect.category.SHARE_TARGET`, `LocusId` = `device.deviceId`. |
| "Añadir a pantalla de inicio" de los comandos | Atajo fijado (`ShortcutInfoCompat` id `runcommand-<deviceId>-<command.key>`) con intent `ACTION_VIEW` a `kdeconnect://runcommand/<deviceId>/<command.key>` dirigido a `RunCommandUrlActivity`. |
| Direct Share (`ShareChooserTargetService`) | `ShareActivity` con `EXTRA_DEVICE_ID` del dispositivo seleccionado. |
| Compartir desde otras apps (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`) | `ShareActivity` con `mimeType=*/*`. Si se abre desde el selector, `ShareActivity` también acepta `Intent.EXTRA_SHORTCUT_ID` en API 29+ como id de dispositivo. |
| Compartir texto para teclado (`ACTION_SEND`, `text/x-keystrokes`) | `SendKeystrokesActivity` con `Intent.EXTRA_TEXT`. |
| Enlace `kdeconnect://runcommand/<deviceId>/<commandKey>` (`VIEW` / `NDEF_DISCOVERED`) | `RunCommandUrlActivity`. |
| Widget de comandos | `RunCommandWidgetConfigActivity` con `AppWidgetManager.EXTRA_APPWIDGET_ID`; el título del widget también abre esta actividad. El widget usa `RunCommandWidgetProvider` y `CommandsRemoteViewsService`. |

`res/xml/shortcuts.xml` contiene un único `<share-target>` para `ShareActivity` (`mimeType=*/*`, categoría `org.kde.kdeconnect.category.SHARE_TARGET`). Los atajos dinámicos se crean en código (`SharePlugin`, `CommandShortcutRepositoryImpl`).

---

## 3. Pantallas del flujo principal

Las cuatro siguen el patrón de una feature (ver el [plan](plans/refactorizacion-arquitectura.md), sección 3): `XEntry` registra la ruta, `XRoot` une el ViewModel con Android y `XScreen` solo recibe estado y `onAction`.

### 3.1 Lista de dispositivos: `feature/devicelist`

Ruta `RouteMain.Devices`. `deviceListEntry(navigationController, onSendFiles, onControlMedia)`.

`ObserveDeviceListUseCase` agrupa los dispositivos en `DeviceList`:

| Grupo | Condición |
|---|---|
| `connected` | Accesible y emparejado |
| `nearby` | Accesible y sin emparejar |
| `remembered` | Emparejado y no accesible |

Un dispositivo que no está en ningún grupo no se muestra ni cuenta para `hasDuplicateNames`. Cada `DeviceSummary` trae también la batería y lo que se puede hacer desde su tarjeta (enviar archivos, controlar multimedia). Solo se rellena si está accesible.

`deviceListWarnings(...)` decide qué avisos se ven:

- Si falta un permiso (`ACCESS_LOCAL_NETWORK`, `POST_NOTIFICATIONS`) solo se muestran los avisos de permisos.
- Si no, pueden verse nombres repetidos, falta de red y red no confiable.
- Un dispositivo accesible demuestra que hay red, así que oculta el aviso de falta de red.

`DeviceListViewModel`:

- Busca dispositivos en `ScreenStarted` y vuelve a comprobar permisos y red en `ScreenResumed`, porque el usuario puede volver de los ajustes del sistema.
- `Refresh` muestra la rueda durante 1,5 s: los dispositivos responden por su cuenta y no hay un final que esperar.
- `RequestPermissionUseCase` decide si pedir el permiso o abrir los ajustes de la app. Android no deja de preguntar hasta que se ha pedido antes y ya no permite explicarlo; por eso se guarda en `permission_prefs` si se pidió.

El botón flotante ofrece actualizar, dispositivos por IP y redes de confianza.

### 3.2 Dispositivo: `feature/device`

Ruta `RouteMain.Device(deviceId)`. `deviceEntry(navigationController, onRunTool, permissionDialog)`.

`DeviceDetailsRepository.observeDevice` entrega `DeviceDetails`, inmutable, y vuelve a emitir cuando cambia el nombre, la conexión, el emparejamiento, los plugins o lo que suena. Si el dispositivo no existe emite `null` y el ViewModel cierra la pantalla.

| Situación | Contenido |
|---|---|
| Emparejado y accesible | `ConnectedDeviceContent`: estado, lo que suena, herramientas y plugins sin permisos |
| Sin emparejar y accesible | `DevicePairingContent`: pedir, esperar o responder, con el código de verificación |
| No accesible | `UnreachableDeviceContent`, con tirar para actualizar |

- **Herramientas.** Un plugin ofrece acciones que necesitan una `Activity`. La feature solo conoce su nombre, `PluginTool(id, pluginKey, name)`; `app` las ejecuta con `PluginToolRunner`, que busca el `id` con `PluginToolId`. El orden lo decide `ObserveDeviceUseCase`. Si algo suena, la tarjeta de reproducción sustituye a la herramienta multimedia.
- **Plugins sin permisos.** `RestrictedPluginsCard` los resume y `RestrictedPluginsSheet` los enumera. El diálogo de cada uno es un hueco (`permissionDialog`) que `app` llena con `PluginPermissionDialog`, de `feature/pluginsettings`.
- **Menú** (`DeviceMenuSheet`): acciones rápidas de los plugins, lista de plugins, cifrado, desemparejar y cancelar el emparejamiento. `DeviceState` decide cuáles caben.
- **Cifrado** (`EncryptionSheet`): las huellas se leen al abrirlo y se muestran en líneas de 8 bytes.
- **Emparejamiento.** Los avisos de `PairingHandler` llegan como `PairingEvent`. La notificación de una solicitud se oculta solo mientras la pantalla está a la vista. Rechazar y desemparejar cierran la pantalla; aceptar y cancelar no.

### 3.3 Ajustes: `feature/settings`

Ruta `RouteMain.Settings`. `SettingsScreen` tiene cuatro secciones: este teléfono, apariencia, conexión y ayuda.

- **Nombre.** El diálogo es parte del estado (`RenameFormState`) y lo escrito sobrevive a que Android cierre la app. `CleanDeviceNameUseCase` quita los caracteres no válidos y limita a 32. `MainViewModel` vuelve a conectar al cambiar el nombre, para que los demás dispositivos lo reciban.
- **Apariencia.** `Appearance` reúne tema, origen del color, color base, estilo de paleta, contraste y versión de la especificación. `AppearanceRepositoryImpl` traduce cada valor a la preferencia que lee `KdeTheme` y guarda solo lo que cambió. Por debajo de Android 12 no hay colores del fondo de pantalla y el origen siempre es propio.
- **Notificación del servicio.** En Android 8 o superior abre los ajustes del sistema. Antes es un interruptor.
- **Conexión.** Redes de confianza y dispositivos por IP se siguen con `NetworkTrustPolicy` y `CustomDeviceHosts`, así que los resúmenes se actualizan solos.
- **Bluetooth.** En Android 12 o superior, si faltan permisos, primero explica para qué son y luego los pide.
- **Registros.** `LogRepositoryImpl` escribe la versión, el modelo y la salida de `logcat -d` en el archivo elegido.

### 3.4 Acerca de: `feature/about`

- **`RouteMain.About`**: `AboutRoot` / `AboutScreen`. Tocar la cabecera copia la versión; tres toques en medio segundo abren el huevo de Pascua (`TripleTapDetector`). El aviso de TMDB aparece solo si la app se compiló con su clave.
- **`RouteMain.Licenses`**: `LicensesRoot`. Lee `R.raw.license` fuera del hilo principal. La barra tiene acciones para ir al principio y al final.
- **`RouteApp.EasterEgg`**: `EasterEggScreen`, a pantalla completa. Un icono que se mantiene derecho con el acelerómetro; una pulsación larga lo cambia. `EasterEggWindow` impide que gire la pantalla e invierte las barras del sistema. Es una pantalla sin datos, así que no tiene ViewModel.

Para aparecer en la lista de autores, añade tu nombre en `feature/about/src/main/java/org/kde/kdeconnect/feature/about/data/repository/Contributors.kt`.

### 3.5 `TrustedNetworksScreen`

Feature: `feature/trustednetworks`. Es la referencia del [plan de refactorización](plans/refactorizacion-arquitectura.md).

- `TrustedNetworksEntry` la conecta al shell y avisa al cerrarse, para volver a buscar dispositivos. No avisa en un giro.
- `TrustedNetworksRoot` conecta el ViewModel y pide el permiso de ubicación cuando recibe `RequestLocationPermission`.
- `TrustedNetworksScreen` muestra `TrustedNetworksState` y emite `TrustedNetworksAction`.
- `TrustedNetworksViewModel` usa los casos de uso para leer, añadir y quitar redes y para permitir cualquiera.

Comportamiento:

- Sin permiso de ubicación no se puede identificar la red, así que todas son de confianza. Al desactivar «Permitir todas las redes» se explica el permiso antes de pedirlo.
- La lista solo se muestra si no se permite cualquier red. Tocar una red pide confirmación para eliminarla.
- El botón de añadir aparece si la red actual no está en la lista.

`TrustedNetworksRepositoryImpl` guarda en `DefaultPreferences`: `trusted_network_preference` (SSID separados por `"\u0000"`) y `trust_all_network_preference` (por defecto `true`). `TrustedNetworksPolicy` implementa `NetworkTrustPolicy`, que consultan `LanLinkProvider` y `MdnsDiscovery`.

---

### 3.6 `CustomDevicesScreen`

Feature: `feature/customdevices`, con la misma forma que `feature/trustednetworks`.

- `CustomDevicesEntry` la conecta al shell y a su `SnackbarHostState`.
- `CustomDevicesRoot` conecta el ViewModel y muestra «Deshacer» cuando recibe `DeviceDeleted`.
- `CustomDevicesScreen` muestra `CustomDevicesState` y emite `CustomDevicesAction`.
- `CustomDevicesViewModel` usa los casos de uso para leer, guardar, quitar y hacer ping. El texto de los formularios está en el estado y se conserva en `SavedStateHandle`.

Comportamiento:

- El campo inferior añade un nombre o una dirección. Si no es válido o ya está en la lista, el error aparece bajo el campo.
- Tocar un dispositivo abre el diálogo para editarlo.
- Deslizar un dispositivo o pulsar la papelera lo elimina, y se puede deshacer. Al restaurarlo recibe un `id` nuevo para que la fila no conserve el estado deslizado.
- Cada dispositivo nuevo en la lista recibe un ping con un límite de 3 segundos.

`CustomDevicesRepositoryImpl` guarda en `DefaultPreferences` la clave `device_list_preference` (hosts separados por `,` y ordenados). Implementa `CustomDeviceHosts`, que observan `LanLinkProvider` y los ajustes.

---

### 3.7 Herramientas de un dispositivo

Cada una es una ruta con `deviceId`. `src/main/java/org/kde/kdeconnect/app/navigation/OpenTool.kt` traduce un `ToolScreen` a su ruta, tanto desde la pantalla del dispositivo como desde un intent. Si el dispositivo deja de estar accesible, `DeviceDisconnectedOverlay` cubre la pantalla.

#### Comandos: `feature/runcommand`

- `RunCommandRoot` muestra los comandos en un grupo de `RemoteCommandRow`. Una pulsación ejecuta; una larga abre las opciones para copiar el enlace o añadir el comando a la pantalla de inicio.
- `CommandOutputCard` muestra lo que escriben los comandos, siempre con la última línea a la vista, y un botón para pararlos. El menú la borra.
- El botón «Añadir comando» abre la configuración en el ordenador y lo explica en `CommandSetupDialog`.

#### Presentador: `feature/presenter`

- Botón grande para avanzar, retroceder y puntero, que apunta con el giroscopio mientras se mantiene pulsado.
- `SlideVolumeKeysEffect` hace que las teclas de volumen cambien de diapositiva si el ajuste está activo.
- El menú ofrece pantalla completa, salir, temporizador y zoom.

#### Entrada remota: `feature/remoteinput`

| Pantalla | Contenido |
|---|---|
| `TouchpadRoot` | Superficie táctil, botones del ratón y teclado. `TouchpadGestures` reconoce los gestos, `PointerAccelerator` acelera el puntero y `KeyCaptureField` recoge las teclas |
| `ComposeTextRoot` | Redacta un texto y lo envía entero. Si el dispositivo no está accesible, el borrador se conserva |
| `BigscreenRoot` | Mando de TV. El micrófono pide permiso y dicta |
| `DigitizerRoot` | Tableta de dibujo. Un dedo solo dibuja mientras la otra mano mantiene pulsado `DrawButton`. Tiene modo de pantalla completa |

#### Reproductor: `feature/media`

- `PlayerRoot` llena la ventana con un tema sacado de la carátula. `PlayerScreen` tiene su propio `Scaffold`.
- `MusicPlayer` y `VideoPlayer` son los dos modos. `GetMediaRemoteUseCase` propone uno según lo que suena y la persona puede cambiarlo.
- Música: carátula, progreso, controles y letra (`presentation/lyrics`), que se busca en LRCLIB solo con permiso.
- Vídeo: tiempo que queda, gestos, modo cine y ficha de la película o serie (`presentation/catalog`), que se busca en TMDB solo con permiso. `presentation/identify` corrige una identificación equivocada.
- Los paneles son `PlayerSheet`: salidas de audio, ajustes y película. Van abajo en pantallas estrechas y a un lado en las anchas.

---

## 4. Ajustes de plugins

### 4.1 Lista de plugins: `feature/pluginlist`

Ruta `RouteMain.PluginList(deviceId)`.

- Muestra los plugins que soporta el dispositivo, agrupados por `GroupPluginsUseCase`. Uno que no está en ningún grupo va a «otros».
- Cada fila tiene un interruptor. Si el plugin está activo, tiene ajustes y el dispositivo está emparejado y accesible (`canOpenSettings`), tocar la fila abre su detalle. Si no, alterna el interruptor.
- Si el dispositivo no existe, vuelve atrás.
- Las estadísticas (Android 7 o superior) se leen al abrir su diálogo, `PluginStatsDialog`, que comparte con el detalle.

### 4.2 Ajustes de un plugin: `feature/pluginsettings`

Ruta `RouteMain.PluginSettings(deviceId, pluginKey)`. El reproductor muestra los suyos en un panel con `PluginSettingsPanel`.

- `PluginSettingsViewModel` observa los valores y guarda cada cambio. Un ajuste que no tiene sentido en este móvil o dispositivo no tiene valor, y no se muestra.
- `settingGroupsOf(pluginKey)` describe las filas de cada plugin. `SettingGroups` las dibuja todas igual: interruptor, lista, deslizador o texto.
- El menú abre las estadísticas del plugin (Android 7 o superior).

`PluginSettingsPanel` elige la pantalla:

| Plugin | Pantalla |
|---|---|
| Entrada remota | `TouchpadSettingsScreen`: toques, sensibilidad, aceleración y el resto de ajustes |
| Compartir | `ShareSettingsScreen`: carpeta de destino |
| Encontrar mi teléfono | `FindMyPhoneSettingsScreen`: tono y linterna, que pide permiso de cámara |
| Notificaciones | `NotificationAppsRoot`: buscador, apps que se envían y privacidad de cada una |
| Acceso a archivos | `StorageLocationsRoot`: carpetas que ve el ordenador. Solo en Android 10 o anterior; después se usa el permiso de todos los archivos |
| Portapapeles, presentador, teclado remoto, tableta, multimedia, comandos, SMS y teléfono | `PluginSettingsScreen`, con los grupos de `settingGroupsOf` |

### 4.3 Añadir un ajuste

1. Declarar el ajuste en `SwitchSetting`, `NumberSetting` o `TextSetting`.
2. Darle su clave en `data/preferences/SettingKeys`. La clave es la que lee el plugin y no se cambia nunca.
3. Añadir su fila en `SettingGroups.kt` (`presentation/model`).
4. Si no siempre tiene sentido, decidirlo en `PluginSettingsRepositoryImpl`.

---

## 5. Actividades independientes

Existen porque las abre otra app o el sistema. Las que tienen pantalla usan `StandaloneShell` (`core/ui/shell`), que dibuja la misma barra que el shell principal, y siguen el patrón `Root` + `ViewModel`.

### 5.1 `ShareActivity` y `SendFilesActivity`

- `SharedContentParser` convierte el intent en `SharedContent`: archivos, enlaces o texto. Si trae archivos y enlaces, se envían los archivos.
- `ShareRoot` muestra lo que se comparte y los dispositivos posibles. Con un enlace aparecen también los que no están accesibles: se les entrega cuando vuelvan.
- Si el intent ya trae el dispositivo (Direct Share o un acceso directo), se envía sin preguntar.
- `SendFilesActivity` no tiene pantalla: abre el selector de archivos y envía lo elegido. El selector se abre una sola vez aunque la actividad se recree.

### 5.2 `SendKeystrokesActivity`

Recibe texto `text/x-keystrokes` de otra app. Permite revisarlo y elegir el dispositivo. Si es un código numérico corto, hay un solo dispositivo y el ajuste lo permite, lo envía al momento, salvo que el texto ya se haya editado.

### 5.3 `RunCommandUrlActivity` y `RunCommandWidgetConfigActivity`

- La primera ejecuta el comando de un enlace `kdeconnect://runcommand/<deviceId>/<commandKey>` y se cierra. Solo muestra algo si no puede.
- La segunda elige el dispositivo de un widget de comandos.

El widget y los controles del sistema no son Compose: `RunCommandWidgetProvider`, `CommandsRemoteViewsService` y `RunCommandControlsProviderService`, en `plugins/runcommand`.

### 5.4 `FindMyPhoneActivity`

Archivo: `src/main/java/org/kde/kdeconnect/app/entry/FindMyPhoneActivity.kt` (`ComposeActivity`, `configChanges=orientation|screenSize`, `excludeFromRecents=true`, `label=@string/findmyphone_title`, `launchMode=singleInstance`).

- Extra: `EXTRA_DEVICE_ID = "deviceId"`; si falta, `finish()`.
- Ventana:
  - API >= O_MR1: `setShowWhenLocked(true)` y `setTurnScreenOn(true)`.
  - Anterior: `window.addFlags(FLAG_DISMISS_KEYGUARD or FLAG_SHOW_WHEN_LOCKED or FLAG_TURN_SCREEN_ON)`.
  - Siempre: `window.addFlags(FLAG_KEEP_SCREEN_ON)`.
- `FindMyPhoneRoot` usa `FindMyPhoneViewModel`, que solo llama a casos de uso. La pantalla muestra qué equipo busca el teléfono y el botón para detenerlo, que cierra la actividad.
- Mientras está a la vista suena el tono y parpadea la linterna; al dejar de verse se detienen. `PhoneRingerRepositoryImpl` se lo pide a `FindMyPhonePlugin`, que solo enciende la linterna si está activada en los ajustes y tiene permiso de cámara.
- El plugin no conoce la actividad: pide el intent a `AppScreens`, que implementa `AppScreensImpl`.
- También se abre desde la notificación cuando la app está en segundo plano. `FindMyPhoneReceiver` (acción `org.kde.kdeconnect.plugins.findmyphone.foundIt`, extra `deviceId`) lo detiene desde la acción «encontrado» de la notificación.

### 5.5 `ClipboardFloatingActivity`

Archivo: `plugins/src/main/java/org/kde/kdeconnect/plugins/clipboard/ClipboardFloatingActivity.kt`

- **No tiene UI Compose ni pantalla visible** (`ComponentActivity` directa; sin `setContent`). `theme=@style/Theme.Transparent`, `excludeFromRecents=true`.
- Comentario de clase: actividad para acceder al portapapeles en Android 10+ elevándose sobre otras apps; invisible, sin interacción; se dispara desde notificación persistente, mosaico de Ajustes rápidos o `ClipboardListener`; requiere permisos privilegiados opcionales (`READ_LOGS`/`SYSTEM_ALERT_WINDOW` por `adb` según el comentario).
- `onCreate`: ajusta `window.attributes` con `dimAmount = 0f` y flags `FLAG_LAYOUT_NO_LIMITS | FLAG_NOT_TOUCH_MODAL`.
- `onWindowFocusChanged(hasFocus)`: al recibir foco llama a `onClipboardChanged()` del `ClipboardListener` que entrega Koin; si `intent.getBooleanExtra(KEY_SHOW_TOAST = "SHOW_TOAST", false)` muestra toast `pref_plugin_clipboard_sent`; termina con `finish()`.
- `getIntent(context, showToast: Boolean)`: intent explícito con `EXTRA` `SHOW_TOAST` y flags `FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK`.
- No usa ViewModel, permisos de runtime ni diálogos.



### 5.6 `QuitActivity` (solo debug)

Archivo: `src/debug/java/org/kde/kdeconnect/app/QuitActivity.kt`; declarada solo en `src/debug/AndroidManifest.xml` (`exported=true`, `excludeFromRecents=true`, `noHistory=true`, `theme=@android:style/Theme.NoDisplay`).

- Hereda de `android.app.Activity` (no Compose, sin UI).
- `onCreate`: `stopService(Intent(this, BackgroundService::class.java))`, `finishAndRemoveTask()` y `Process.killProcess(Process.myPid())`.

---

## 6. Flujos principales

### 6.1 Emparejamiento

1. **Entrada**: launcher, notificación de emparejamiento, `FLAG_FORCE_OVERVIEW`, selección guardada o `EXTRA_DEVICE_ID`.
2. `MainActivity` decide la primera pantalla (sección 2.7).
3. La lista agrupa los dispositivos y muestra los avisos de permisos y red (sección 3.1).
4. Al pulsar un dispositivo, `NavigationController.showDevice(deviceId)`.
5. Si no está emparejado y es accesible, `DevicePairingContent` depende de `PairState`:
   - `NotPaired`: pedir el emparejamiento. Si el intento anterior falló, muestra el motivo.
   - `Requested`: código de verificación y espera; se cancela desde el menú.
   - `RequestedByPeer`: código de verificación, aceptar y rechazar.
6. Desde la notificación, `MainActivity.answerPairing` llama a `MainViewModel.onPairingAnswered` antes de navegar; `pending` solo abre el dispositivo.
7. **Resultado**: al pasar a `Paired` se ve el contenido del dispositivo, y el lector de pantalla lo anuncia.

### 6.2 Ver dispositivo y plugins

1. La barra superior muestra el nombre. Batería, red y estado van en el contenido.
2. Cada herramienta abre su ruta (sección 3.7). Enviar archivos abre `SendFilesActivity`. El portapapeles se envía sin abrir nada.
3. Tocar lo que suena abre `RouteApp.Player` con la carátula como elemento compartido.
4. Un plugin sin permisos abre su diálogo (`PluginDialogSpec`): permisos, ajustes del sistema, ajustes del plugin o una acción.

### 6.3 Ajustes generales

Ver la sección 3.3. Al volver de redes de confianza se refrescan las conexiones.

### 6.4 Compartir

1. **Desde otra app**: `ShareActivity` muestra los dispositivos posibles y envía al elegido (sección 5.1).
2. El resultado (`ShareResult`) se explica con un aviso: enviado, guardado para después, no accesible o dispositivo desconocido.
3. **Desde el dispositivo** o desde la notificación persistente: `SendFilesActivity`.
4. **Atajos**: `SharePlugin` publica un atajo dinámico por dispositivo que abre `MainActivity`; `res/xml/shortcuts.xml` declara `ShareActivity` como `<share-target>`.

### 6.5 Ajustes de plugin

1. Desde el menú del dispositivo se abre la lista, y desde ella el detalle de un plugin. Un diálogo de permisos con `openPluginSettings` abre el detalle directamente.
2. El botón de ajustes del touchpad y de la tableta, y la tecla de ajustes del teclado remoto, abren la misma ruta.
3. Atrás vuelve siempre a la pantalla desde la que se abrió.
4. Al completar permisos o volver de ajustes del sistema desde `PluginDialogHost` con `reloadPluginsOnResult`, se recargan los plugins de todos los dispositivos (`deviceRepository.reloadAllPlugins()`). En el acceso a archivos, además, guardar una carpeta recarga los del dispositivo.

### 6.6 Permisos y diálogos

| Permiso / acceso | Dónde se gestiona | Comportamiento |
|---|---|---|
| `ACCESS_LOCAL_NETWORK` (API `CINNAMON_BUN`+) | `MainActivity.requestUpfrontPermissionsIfNeeded`; lista de dispositivos | Se pide al arrancar. Si falta, la lista lo avisa y permite pedirlo. Al concederlo, `ApplyGrantedPermissionUseCase` busca dispositivos. |
| `POST_NOTIFICATIONS` (API 33+) | Igual que el anterior | Al concederlo se recargan los plugins de todos los dispositivos. |
| `BLUETOOTH_CONNECT` + `BLUETOOTH_SCAN` (API 31+) | `feature/settings` | Al activar Bluetooth: si faltan, `BluetoothPermissionDialog` los explica y luego se piden; al concederlos se activa y se refrescan las conexiones. |
| `ACCESS_FINE_LOCATION` | `TrustedNetworksScreen` (`locationPermissionLauncher`) | Al activar "Permitir todas las redes" sin permiso muestra diálogo y solicita permiso; al conceder desactiva `allowAll` y recarga el SSID. |
| `CAMERA` | `FindMyPhoneSettingsScreen`; `FindMyPhonePlugin.startFlashing` comprueba el permiso | Activar la linterna sin permiso lo pide. Si se niega, un aviso ofrece abrir los ajustes de la app. Si se revoca, el ajuste se apaga. |
| `RECORD_AUDIO` | `BigscreenRoot` | Sin permiso, `MicrophonePermissionDialog` lo explica y luego se pide. Al concederlo empieza el dictado. |
| Permisos de plugins (`PluginDialogSpec.permissions`) | Dispositivo → `feature/pluginsettings/presentation/permission/PluginPermissionDialog` → `PluginDialogHost` | Se muestran para `pluginsWithoutPermissions` y `pluginsWithoutOptionalPermissions`; al aceptar se piden los permisos del spec, se recargan plugins si corresponde y, si incluye `WRITE_EXTERNAL_STORAGE` concedido en API 29+, se abre `OpenDocumentTree` para Share. |
| Ajustes especiales de plugins (`intentAction`) | `PluginDialogHost` | Lanza el intent del `PluginDialogSpec`: p. ej. `Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` (SFTP con `MANAGE_EXTERNAL_STORAGE`), `Settings.ACTION_INPUT_METHOD_SETTINGS` (teclado remoto), `android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS` (notificaciones), `Settings.ACTION_ACCESSIBILITY_SETTINGS` (receptor de ratón). |
| Ajustes del plugin (`openPluginSettings`) | `PluginDialogHost` | Abre `RouteMain.PluginSettings` (usado por SFTP en modo SAF sin permiso). |
| Ajustes de la app / sistema | Lista de dispositivos, ajustes (notificaciones en Android 8 o superior), `FindMyPhoneSettingsScreen` | Abren `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` o `ACTION_NOTIFICATION_SETTINGS`/`APP_NOTIFICATION_SETTINGS`. |
| `READ_LOGS` / `SYSTEM_ALERT_WINDOW` | `ClipboardFloatingActivity` (comentario de clase), no solicitados por UI | Permisos privilegiados opcionales para lectura de portapapeles en segundo plano; se conceden vía `adb` según el comentario. |

Diálogos relevantes por pantalla:

- Lista de dispositivos: sin diálogo propio; los avisos son filas que se pueden tocar.
- Dispositivo: hojas de menú, cifrado y plugins sin permisos, y el diálogo de cada plugin.
- Ajustes: renombrar, estilo de paleta y permiso de Bluetooth.
- `TrustedNetworksScreen`: permiso de ubicación y confirmación de borrado de red.
- `CustomDevicesScreen`: `EditDeviceDialog` (edición).
- Acceso a archivos: alta o edición de una carpeta.
- Notificaciones: opciones y privacidad de cada app.
- Mando de TV: permiso de micrófono.
- Comandos: cómo añadir uno.
- Ajustes de un plugin: estadísticas.

---

## 7. Recursos XML de plataforma que siguen existiendo

La UI de pantallas está migrada a Compose: no quedan layouts XML de actividades/fragmentos ni menús/preferencias XML de pantallas. Los recursos XML que permanecen son de plataforma o configuración y **no son pantallas Compose**:

| Archivo | Uso en código | Por qué no es UI de pantalla |
|---|---|---|
| `res/layout/widget_remotecommandplugin.xml` | `RunCommandWidgetProvider.updateAppWidget` (`RemoteViews`) | Layout de widget de Android; el launcher lo infla como `RemoteViews` (sin Compose). Contiene título, `ListView` de comandos y texto de error. |
| `res/layout/list_item_entry.xml` | `RunCommandWidgetDataProvider.getViewAt` (`RemoteViews`) | Elemento de lista del widget (`RemoteViewsService`), no una pantalla de la app. |
| `res/xml/remotecommandplugin_widget.xml` | `AppWidgetProviderInfo` declarado en `AndroidManifest.xml` para `RunCommandWidgetProvider` | Metadatos del widget (`minWidth`, `minHeight`, `initialLayout`, `resizeMode`, `previewImage`). |
| `res/xml/remotekeyboardplugin_method.xml` | Metadatos del `InputMethodService` `RemoteKeyboardService` | Configuración del IME (`input-method`, `supportsSwitchingToNextInputMethod`). |
| `res/xml/remotekeyboardplugin_keyboard.xml` | `RemoteKeyboardService.onCreateInputView`: `Keyboard(this, R.xml.remotekeyboardplugin_keyboard)` | Layout de teclado del IME basado en `KeyboardView`/`Keyboard` de plataforma; es una superficie de entrada del sistema, no una pantalla de la app. Sus teclas abren `MainActivity`. |
| `res/xml/mouse_receiver_service.xml` y `res/xml-v34/mouse_receiver_service.xml` | `KdeConnectAccessibilityService` (`android:resource="@xml/mouse_receiver_service"` en manifiesto) | Configuración del `AccessibilityService` (feedback, flags, tipos de evento, `canPerformGestures`, `canRetrieveWindowContent`; la variante v34 añade `flagInputMethodEditor`). |
| `res/xml/shortcuts.xml` | Meta-data `android.app.shortcuts` de `MainActivity` | Declara el `<share-target>` de `ShareActivity` para el sistema; no es una pantalla. Los atajos dinámicos se crean en código. |
| `res/xml/fileprovider_paths.xml` | `FileProvider` (`${applicationId}.fileprovider`) | Configuración de rutas para compartir archivos. |
| `res/xml/network_security_config.xml` | `android:networkSecurityConfig` de `<application>` | Configuración de seguridad de red. |
| `res/xml/data_extraction_rules.xml` | `android:dataExtractionRules` de `<application>` | Reglas de backup/extracción. |
| `res/values/styles.xml` | Tema de aplicación `KdeConnectTheme.NoActionBar`, `KdeConnectThemeBase`, `Theme.Transparent` (usado por `ClipboardFloatingActivity`) | Solo define el marco de ventana (sin ActionBar, barras transparentes, ventana translúcida). Colores/tipografía provienen de `KdeTheme` en Compose. |
| `res/values/consts.xml` (+ `values-land`, `values-w820dp`) | `ToolGrid` lee `R.integer.plugins_columns` | Número de columnas de botones de plugins (`2` por defecto, `3` en landscape y `w820dp`). |
| Resto de recursos XML (`strings.xml`, `colors.xml`, `dimens.xml`, drawables vectoriales, adaptive icons/mipmaps) | Recursos de Android | No son layouts ni pantallas. |

Además, aunque no son recursos XML de layout, existen dos vistas de plataforma fuera de Compose:

- `RemoteKeyboardService` usa `KeyboardView` con el XML del teclado (IME, sección anterior).
- `KdeConnectAccessibilityService` crea un `ImageView` de superposición (`TYPE_ACCESSIBILITY_OVERLAY`) por código con `R.drawable.mouse_pointer` para dibujar el puntero remoto; es un overlay de servicio, no una pantalla.

---

## 8. Tabla resumen de pantallas, rutas y actividades

### 8.1 Rutas

Ver la tabla de la sección 2.1.

### 8.2 Pantallas Compose y componentes de pantalla

| Pantalla / composable | Archivo | Propósito |
|---|---|---|
| `DeviceListRoot` / `DeviceListScreen` | `feature/devicelist/src/main/java/org/kde/kdeconnect/feature/devicelist/presentation/DeviceListRoot.kt` | Lista de dispositivos, avisos y actualización |
| `DeviceRoot` / `DeviceScreen` | `feature/device/src/main/java/org/kde/kdeconnect/feature/device/presentation/DeviceRoot.kt` | Un dispositivo: conectado, por emparejar o fuera de alcance |
| `SettingsRoot` / `SettingsScreen` | `feature/settings/src/main/java/org/kde/kdeconnect/feature/settings/presentation/SettingsRoot.kt` | Ajustes generales |
| `AboutRoot` / `AboutScreen` | `feature/about/src/main/java/org/kde/kdeconnect/feature/about/presentation/about/AboutRoot.kt` | Versión, enlaces y autores |
| `LicensesRoot` / `LicensesScreen` | `feature/about/src/main/java/org/kde/kdeconnect/feature/about/presentation/licenses/LicensesRoot.kt` | Licencias |
| `EasterEggScreen` | `feature/about/src/main/java/org/kde/kdeconnect/feature/about/presentation/easteregg/EasterEggScreen.kt` | Huevo de Pascua |
| `PluginListRoot` / `PluginListScreen` | `feature/pluginlist/src/main/java/org/kde/kdeconnect/feature/pluginlist/presentation/PluginListRoot.kt` | Plugins de un dispositivo |
| `TrustedNetworksScreen` | `feature/trustednetworks/src/main/java/org/kde/kdeconnect/feature/trustednetworks/presentation/TrustedNetworksRoot.kt` | Gestión de redes WiFi de confianza |
| `CustomDevicesRoot` / `CustomDevicesScreen` | `feature/customdevices/src/main/java/org/kde/kdeconnect/feature/customdevices/presentation/CustomDevicesRoot.kt` | Lista de hosts personalizados, alta/edición, swipe y deshacer |
| `RunCommandRoot` | `feature/runcommand/presentation/commands/` | Comandos remotos y su salida |
| `PresenterRoot` | `feature/presenter/presentation/` | Mando de presentaciones |
| `TouchpadRoot` | `feature/remoteinput/presentation/touchpad/` | Ratón y teclado |
| `ComposeTextRoot` | `feature/remoteinput/presentation/composetext/` | Redactar un texto y enviarlo |
| `BigscreenRoot` | `feature/remoteinput/presentation/bigscreen/` | Mando de TV |
| `DigitizerRoot` | `feature/remoteinput/presentation/digitizer/` | Tableta de dibujo |
| `PlayerRoot` | `feature/media/presentation/player/` | Reproductor de música y vídeo |
| `PluginSettingsRoot` | `feature/pluginsettings/presentation/settings/` | Ajustes de un plugin |
| `ShareRoot` | `feature/share/presentation/` | Elegir a qué dispositivo se envía |
| `DeviceDisconnectedOverlay` | `core/ui/components/` | Cubre la herramienta si el dispositivo deja de estar accesible |
| `PluginDialogHost` | `feature/pluginsettings/presentation/permission/` | Dibuja `PluginDialogSpec` y gestiona permisos, intents y ajustes |

### 8.3 Actividades independientes

| Actividad | Archivo | UI / propósito |
|---|---|---|
| `MainActivity` | `src/main/java/org/kde/kdeconnect/app/MainActivity.kt` | Contenedor de `KdeConnectApp`; resuelve intents y permisos iniciales, y guarda la navegación |
| `ShareActivity` | `feature/share/presentation/` | Destino de `ACTION_SEND` y `SEND_MULTIPLE` |
| `SendFilesActivity` | `feature/share/presentation/sendfiles/` | **Sin UI**: abre el selector de archivos y envía |
| `SendKeystrokesActivity` | `feature/remoteinput/presentation/keystrokes/` | Recibe texto `text/x-keystrokes` y lo teclea en el dispositivo |
| `RunCommandUrlActivity` | `feature/runcommand/presentation/link/` | Enlace `kdeconnect://runcommand/...` |
| `RunCommandWidgetConfigActivity` | `feature/runcommand/presentation/widget/` | Dispositivo de un widget de comandos |
| `FindMyPhoneActivity` | `feature/findmyphone/presentation/` | Pantalla de «encontrado» sobre el bloqueo |
| `ClipboardFloatingActivity` | `plugins/clipboard/` | **Sin UI**: sincroniza el portapapeles |
| `QuitActivity` (debug) | `src/debug/java/org/kde/kdeconnect/app/QuitActivity.kt` | **Sin UI**: detiene el servicio, cierra la tarea y mata el proceso |

### 8.4 Servicios/receivers con superficies de UI o puntos de entrada (no son pantallas Compose)

| Componente | Archivo | Papel |
|---|---|---|
| `RemoteKeyboardService` | `plugins/src/main/java/org/kde/kdeconnect/plugins/remotekeyboardime/RemoteKeyboardService.kt` | IME de plataforma (`KeyboardView` + XML); teclas para ocultar, ajustes, cambiar teclado y estado; abre `MainActivity` |
| `RunCommandWidgetProvider` | `plugins/src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandWidgetProvider.kt` | AppWidget `RemoteViews`; abre `RunCommandWidgetConfigActivity` y ejecuta comandos |
| `CommandsRemoteViewsService` / `RunCommandWidgetDataProvider` | `plugins/src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandWidgetDataProvider.kt` | Adaptador `RemoteViews` de la lista de comandos del widget |
| `RunCommandControlsProviderService` | `plugins/src/main/java/org/kde/kdeconnect/plugins/runcommand/RunCommandControlsProviderService.kt` | Controles de dispositivo Android; abre `MainActivity` |
| `ClipboardTileService` | `plugins/src/main/java/org/kde/kdeconnect/plugins/clipboard/ClipboardTileService.kt` | Mosaico de Ajustes rápidos; lanza `ClipboardFloatingActivity` |
| `ShareChooserTargetService` | `src/main/java/org/kde/kdeconnect/app/entry/ShareChooserTargetService.kt` | Direct Share; lanza `ShareActivity` con `EXTRA_DEVICE_ID` |
| `KdeConnectAccessibilityService` | `KdeConnectAccessibilityService.kt` | Servicio de accesibilidad con overlay `ImageView` del puntero remoto; no es pantalla Compose |
| `MprisMediaNotificationReceiver` | `plugins/src/main/java/org/kde/kdeconnect/plugins/mpris/MprisMediaNotificationReceiver.kt` | Gestiona acciones de notificación y botones multimedia MPRIS |
| `FindMyPhoneReceiver` | `plugins/src/main/java/org/kde/kdeconnect/plugins/findmyphone/FindMyPhoneReceiver.kt` | Acción `foundIt` para detener sonido/linterna |
