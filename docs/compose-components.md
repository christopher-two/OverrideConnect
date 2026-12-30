# Catálogo de componentes reutilizables de Jetpack Compose

Documentación técnica de los componentes Compose reutilizables de Override Connect Android
(`org.kde.kdeconnect`). Todas las firmas corresponden al código fuente actual del
repositorio.

Ruta base del código: `src/main/java/org/kde/kdeconnect/`.

## Tabla resumen

| Componente | Archivo | Visibilidad | Propósito |
|---|---|---|---|
| `KdeTheme` | `ui/compose/KdeTheme.kt` | Público | Tema Material3 con modo claro/oscuro/negro, colores dinámicos y barras del sistema |
| `KdeTopAppBar` | `ui/compose/KdeTopAppBar.kt` | Público | Barra superior Material3 con botón de navegación opcional (`navIconOnClick: (() -> Unit)? = null`), título/subtítulo y acciones |
| `KdeOverflowMenu` | `ui/compose/Menus.kt` | Público | Botón de tres puntos con menú desplegable para la barra superior |
| `KdeDropdownMenuItem` | `ui/compose/Menus.kt` | Público | Elemento de menú desplegable con medidas compatibles con el menú XML histórico |
| `KdeTextButton` | `ui/compose/Buttons.kt` | Público | Botón de texto Material3 con padding e icono opcional a la izquierda |
| `KdeButton` | `ui/compose/Buttons.kt` | Público | Botón Material3 redondeado (24 dp) con icono y/o texto |
| `KdeTextField` | `ui/compose/TextFields.kt` | Público | Campo de texto con contorno y etiqueta, respaldado por estado guardable |
| `KdeConnectApp` | `ui/compose/KdeConnectApp.kt` | Público | Shell de la aplicación: `NavDisplay` de Navigation 3, bottom navigation animada, destinos tipados y ciclo de vida |
| `KdeBottomNavigationBar` | `ui/compose/KdeBottomBar.kt` | Público | Bottom navigation Material3 con pestañas Dispositivos, Preferencias y Acerca de |
| `KdeFabMenu` / `KdeFabMenuItem` | `ui/compose/components/KdeFabMenu.kt` | Público | FAB menu estilo Material 3 Expressive inspirado en DanoninoApp: scrim, items pill con icono y etiqueta, `BackHandler` |
| `AppIcons` | `ui/compose/icons/AppIcons.kt` | Público | Catálogo central de iconos basado en `MaterialIcons.Filled` de `com.composables:icons-material-icons-*` |
| `KdeCard` | `ui/compose/components/Cards.kt` | Público | Tarjeta Material3 clicable de ancho completo |
| `KdeText` | `ui/compose/components/Texts.kt` | Privado | Base interna de textos con estilo, color, alineación, líneas y clic |
| `KdeBodySmallText` | `ui/compose/components/Texts.kt` | Público | Texto `bodySmall` con opciones comunes |
| `KdeBodyMediumText` | `ui/compose/components/Texts.kt` | Público | Texto `bodyMedium` con opciones comunes |
| `KdeBodyLargeText` | `ui/compose/components/Texts.kt` | Público | Texto `bodyLarge` con opciones comunes |
| `KdeTitleMediumText` | `ui/compose/components/Texts.kt` | Público | Texto `titleMedium` con opciones comunes |
| `SectionHeader` | `ui/compose/components/SectionHeader.kt` | Público | Encabezado de sección estilizado con márgenes estándar |
| `DeviceDisconnectedOverlay` | `ui/compose/components/DeviceDisconnectedOverlay.kt` | Público | Superposición bloqueante de "dispositivo no disponible" |
| `PluginDialogHost` | `ui/compose/components/PluginPermissionDialog.kt` | Público | Renderiza un `PluginDialogSpec` y gestiona permisos, intents o ajustes del plugin |
| `KdePortraitThemePreviews` | `ui/compose/components/KdePreviews.kt` | Público | Anotación multipreview retrato claro/oscuro |
| `KdeThemePreviews` | `ui/compose/components/KdePreviews.kt` | Público | Anotación multipreview retrato/landscape claro/oscuro |
| `PreferenceCategory` | `ui/compose/preferences/Preferences.kt` | Público | Título de categoría de preferencias con semática de encabezado |
| `LongSummaryPreferenceCategory` | `ui/compose/preferences/Preferences.kt` | Público | Categoría con título y resumen descriptivo largo |
| `PreferenceRow` | `ui/compose/preferences/Preferences.kt` | Público | Fila genérica de preferencia con título, resumen, estado y contenido final |
| `SwitchPreferenceRow` | `ui/compose/preferences/Preferences.kt` | Público | Fila de preferencia con interruptor |
| `ListPreferenceRow` | `ui/compose/preferences/Preferences.kt` | Público | Fila de preferencia con diálogo de selección única |
| `SliderPreferenceRow` | `ui/compose/preferences/Preferences.kt` | Público | Fila de preferencia con deslizador entero y valor numérico |
| `EditTextPreferenceRow` | `ui/compose/preferences/Preferences.kt` | Público | Fila de preferencia con diálogo de edición de texto |
| `rememberPreferencesVersion` | `ui/compose/preferences/PreferencesState.kt` | Público | Contador que se incrementa al cambiar cualquier preferencia |
| `rememberBooleanPreference` | `ui/compose/preferences/PreferencesState.kt` | Público | Lee un booleano de `SharedPreferences` de forma reactiva |
| `rememberIntPreference` | `ui/compose/preferences/PreferencesState.kt` | Público | Lee un entero de `SharedPreferences` de forma reactiva |
| `rememberStringPreference` | `ui/compose/preferences/PreferencesState.kt` | Público | Lee una cadena de `SharedPreferences` de forma reactiva |
| `Device.toUiModel` | `ui/compose/extensions/device/DeviceExtensions.kt` | Público | Convierte un `Device` en `DeviceUiModel` |
| `DeviceUiModel` | `ui/compose/model/device/DeviceUiModel.kt` | Público | Modelo de UI inmutable para representar dispositivos |
| `MprisNowPlayingScreen` | `plugins/mpris/MprisNowPlayingScreen.kt` | Público | Pantalla completa "Reproduciendo ahora" para MPRIS |
| `SystemVolumeScreen` | `plugins/systemvolume/SystemVolumeScreen.kt` | Público | Pantalla de control de volumen del sistema por sumidero |
| `DrawingPad` | `plugins/digitizer/DrawingPad.kt` | Público | Lienzo táctil/pluma con rejilla y eventos de herramienta |
| `KeyCaptureField` | `plugins/mousepad/KeyCaptureField.kt` | Público | Campo de texto invisible que captura teclado hardware/IME y lo reenvía |
| `RunCommandScreen` | `plugins/runcommand/RunCommandScreen.kt` | Público | Pantalla de comandos remotos con salida y acciones |
| `RunCommandAppBar` | `plugins/runcommand/RunCommandScreen.kt` | Público | Barra superior específica de RunCommand con menú de limpiar salida |
| `OutputCard` | `plugins/runcommand/RunCommandScreen.kt` | Privado | Tarjeta de salida de comandos (interna de la pantalla) |
| `DeviceCard` | `plugins/runcommand/RunCommandWidgetConfigActivity.kt` | Privado | Tarjeta seleccionable de dispositivo para configurar el widget |
| Composable interno de `PresenterActivity` | `plugins/presenter/PresenterActivity.kt` | Privado | `PresenterScreen`, `PresenterAppBar`, `PresentationTimer`, `ZoomControls` |
| Pantallas de ajustes de plugins | `ui/compose/screen/pluginsettings/*.kt` | Público (pantallas) | Puntos de entrada de pantalla; sus auxiliares internos son privados |
| Auxiliares de emparejamiento | `ui/compose/screen/pairing/PairingScreen.kt` | Público (pantalla) | `PairingExplanationRow`, `DuplicateNamesWarning`, `EmptyPlaceholder` |

---

## 1. Núcleo (`ui/compose/`)

### 1.1 `KdeTheme`

Archivo: `ui/compose/KdeTheme.kt`

```kotlin
@Composable
fun KdeTheme(
    context: Context = LocalContext.current,
    content: @Composable () -> Unit
)
```

**Propósito y comportamiento**

- Envuelve el contenido en `MaterialTheme(colorScheme = colorScheme, content = content)`.
  No personaliza tipografía ni formas: usa los valores por defecto de Material3.
- Obtiene las preferencias con `DefaultPreferences.get(context)` y lee la clave
  `ThemeUtil.KEY_APP_THEME` (por defecto `ThemeUtil.DEFAULT_MODE`).
- Mantiene el valor del tema en estado Compose y se suscribe con
  `SharedPreferences.OnSharedPreferenceChangeListener` dentro de un `DisposableEffect`
  (con `onDispose` para desregistrar), de modo que un cambio de preferencia actualiza
  el tema en caliente.
- Mapeo de modo:
  - `ThemeUtil.LIGHT_MODE` → `darkTheme = false`.
  - `ThemeUtil.DARK_MODE` y `ThemeUtil.BLACK_MODE` → `darkTheme = true`.
  - Cualquier otro valor (incluido el modo sistema) → `isSystemInDarkTheme()`.
- Esquema de color:
  - API 31+ (`Build.VERSION_CODES.S`): `dynamicDarkColorScheme(context)` o
    `dynamicLightColorScheme(context)`.
  - Anterior a API 31: `darkColorScheme()` o `lightColorScheme()`.
  - Si el modo es `BLACK_MODE`, copia el esquema forzando
    `background = Color.Black` y `surface = Color.Black`.
- Con `SideEffect` (fuera del modo de edición del preview) obtiene la ventana desde
  `LocalView`/`LocalContext` y ajusta la apariencia de las barras de estado y navegación
  mediante `WindowCompat.getInsetsController(window, view)`:
  `isAppearanceLightStatusBars = !darkTheme` e
  `isAppearanceLightNavigationBars = !darkTheme`.

**Ejemplo**

```kotlin
KdeTheme {
    Scaffold { padding -> /* contenido */ }
}

// En previews suele pasarse explícitamente el contexto:
KdeTheme(context = LocalContext.current) { /* ... */ }
```

Relación con edge-to-edge: `ComposeActivity` (`base/ComposeActivity.kt`) llama a
`enableEdgeToEdge()` en `onCreate` y envuelve el contenido con `KdeTheme(this) { content() }`
a través de `setComposeContent`.

---

### 1.2 `KdeTopAppBar`

Archivo: `ui/compose/KdeTopAppBar.kt`

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KdeTopAppBar(
    title: String = stringResource(R.string.app_name),
    subTitle: String? = null,
    navIcon: ImageVector = AppIcons.ArrowBack,
    navIconDescription: String = "",
    navIconOnClick: () -> Unit,
    actions: @Composable (RowScope.() -> Unit) = {},
)
```

**Propósito y comportamiento**

- Envuelve el `TopAppBar` de Material3.
- Siempre muestra un `IconButton` de navegación con `Icon(navIcon, navIconDescription)`.
  `navIconOnClick` es obligatorio; el icono y la descripción tienen valores por defecto
  (flecha atrás automirrored y cadena vacía).
- Si `subTitle == null`, muestra un único `Text(title)`. Si hay `subTitle`, muestra una
  `Column` con `Text(title)` y `Text(subTitle, style = MaterialTheme.typography.titleMedium)`.
- El comentario del código indica que `Modifier.semantics { heading() }` está desactivado
  a propósito en el título porque ni MDC ni AppCompat lo aplicaban.
- `actions` es un slot `RowScope.() -> Unit` pensado para alojar `KdeTextButton`,
  iconos o `KdeOverflowMenu`.

**Ejemplo** (de `plugins/runcommand/RunCommandScreen.kt`)

```kotlin
KdeTopAppBar(
    title = stringResource(R.string.pref_plugin_runcommand),
    subTitle = subTitle,
    navIconOnClick = { onBackPressedDispatcher.onBackPressed() },
    navIconDescription = stringResource(R.string.navigate_up),
    actions = {
        if (showClearOutput) {
            KdeOverflowMenu { dismiss -> /* items */ }
        }
    },
)
```

---

### 1.3 `KdeOverflowMenu` y `KdeDropdownMenuItem`

Archivo: `ui/compose/Menus.kt`

```kotlin
@Composable
fun KdeOverflowMenu(content: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit)

@Composable
fun KdeDropdownMenuItem(text: String, onClick: () -> Unit)
```

**Propósito y comportamiento**

- `KdeOverflowMenu` dibuja un `IconButton` con `AppIcons.MoreVert` y descripción
  accesible `stringResource(R.string.overflow_menu)`. Al pulsarlo abre un `DropdownMenu`
  de Material3 y pasa a su `content` una lambda `dismiss` que cierra el menú
  (`expanded = false`). El estado `expanded` es local con `remember`.
- `KdeDropdownMenuItem` encapsula `DropdownMenuItem` con texto en
  `MaterialTheme.typography.bodyLarge`, ancho mínimo de 196 dp y padding horizontal de
  16 dp. Según el comentario del archivo, estos valores replican la apariencia del menú
  XML histórico (AppCompat + Material Components) para conservar el aspecto previo a la
  migración; hoy todas las pantallas de la app son Compose. Las constantes
  `MenuItemMinWidth` y `MenuItemHorizontalPadding` son privadas.

**Ejemplo** (de `plugins/presenter/PresenterActivity.kt`)

```kotlin
KdeOverflowMenu { dismiss ->
    KdeDropdownMenuItem(stringResource(R.string.presenter_fullscreen)) {
        dismiss()
        plugin.sendFullscreen()
    }
    KdeDropdownMenuItem(stringResource(R.string.presenter_exit)) {
        dismiss()
        plugin.sendEsc()
    }
}
```

---

### 1.4 `KdeTextButton` y `KdeButton`

Archivo: `ui/compose/Buttons.kt`

```kotlin
@Composable
fun KdeTextButton(
    onClick: () -> Unit,
    modifier: Modifier,          // obligatorio, sin valor por defecto
    text: String,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    iconLeft: ImageVector? = null,
)

@Composable
fun KdeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    text: String? = null,
    contentDescription: String? = null,
    icon: ImageVector? = null,
)
```

**Propósito y comportamiento**

- `KdeTextButton` envuelve `TextButton` de Material3. Si `iconLeft` no es nulo, muestra
  el icono con `contentDescription = null` (decorativo) seguido de un `Spacer` de 16 dp y
  el `Text(text)`. Usa `padding` de contenido por defecto de 16 dp.
- `KdeButton` envuelve `Button` con forma `RoundedCornerShape(24.dp)` fija. El código
  conserva comentado un `TODO` con una animación de tamaño de esquina al pulsar.
  - `icon` se muestra si existe, con `contentDescription = contentDescription ?: text`.
  - `text` se muestra si existe, con `maxLines = 1` y `overflow = TextOverflow.Ellipsis`.
  - Permite inyectar `colors` (por ejemplo `ButtonDefaults.filledTonalButtonColors()`).
- El archivo incluye `@Preview fun IconButtonPreview()` (público) que muestra `KdeButton`
  con colores personalizados (`ButtonDefaults.buttonColors(Color.Gray, Color.DarkGray)`)
  e icono `AppIcons.Build`.

**Ejemplos**

```kotlin
KdeTextButton(
    modifier = Modifier.padding(horizontal = 8.dp),
    onClick = { clearComposeInput() },
    text = stringResource(R.string.clear_compose),
)

KdeTextButton(
    onClick = { sendComposed() },
    modifier = Modifier.align(Alignment.BottomEnd),
    enabled = userInput.value.isNotEmpty(),
    text = stringResource(R.string.send_compose),
    iconLeft = AppIcons.Send,
)

KdeButton(
    onClick = { plugin.sendPrevious() },
    modifier = Modifier.fillMaxSize().weight(1f),
    contentDescription = getString(R.string.mpris_previous),
    icon = AppIcons.ArrowBack,
)
```

---

### 1.5 `KdeTextField`

Archivo: `ui/compose/TextFields.kt`

```kotlin
@Composable
fun KdeTextField(
    modifier: Modifier = Modifier,
    input: MutableState<String>,
    label: String
)
```

**Propósito y comportamiento**

- Envoltorio de `OutlinedTextField` de Material3 con `label = { Text(label) }`.
- El texto se mantiene en estado local con `rememberSaveable` inicializado desde `input`
  (el `MutableState<String>` que pasa el llamador) y se actualiza en `onValueChange`.
- El archivo incluye un `@Preview` `Preview()` (anotado con
  `@SuppressLint("UnrememberedMutableState")`) que pasa `mutableStateOf("John Doe")` y
  `stringResource(R.string.click_here_to_type)`.

**Ejemplo** (de `plugins/mousepad/ComposeSendActivity.kt`)

```kotlin
KdeTextField(
    modifier = Modifier
        .focusRequester(focusRequester)
        .padding(horizontal = 16.dp)
        .align(Alignment.BottomStart)
        .fillMaxWidth(),
    input = userInput, // MutableState<String>
    label = stringResource(R.string.click_here_to_type),
)
```

---

### 1.6 `KdeConnectApp`, `KdeBottomNavigationBar` y `KdeFabMenu` (shell, navegación y acciones)

Archivos:

- `ui/compose/KdeConnectApp.kt`
- `ui/compose/KdeBottomBar.kt`
- `ui/compose/components/KdeFabMenu.kt`
- `ui/compose/icons/AppIcons.kt`

```kotlin
@Composable
fun KdeConnectApp(
    viewModel: MainViewModel,
    initialDestination: MainDestination,
    permissionsVersion: Int,
    onBackStackAvailable: (NavBackStack<NavKey>?) -> Unit,
)

@Composable
fun KdeBottomNavigationBar(
    currentDestination: MainDestination?,
    onOverviewClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
)

data class KdeFabMenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val containerColor: Color? = null,
    val contentColor: Color? = null,
)

@Composable
fun BoxScope.KdeFabMenu(
    items: List<KdeFabMenuItem>,
    modifier: Modifier = Modifier,
)
```

**Propósito y comportamiento de `KdeConnectApp`**

- Crea la pila con `rememberNavBackStack(initialDestination)` y la expone a `MainActivity` mediante `DisposableEffect(backStack)`.
- Deriva `currentDestination = backStack.lastOrNull() as? MainDestination` y calcula `showBottomBar = currentDestination is OverviewDestination || currentDestination is SettingsDestination || currentDestination is AboutDestination`; la bottom bar se oculta en `DeviceDestination`.
- Usa `Scaffold(modifier = Modifier.fillMaxSize(), contentWindowInsets = WindowInsets(0, 0, 0, 0), bottomBar = { AnimatedVisibility(...) { KdeBottomNavigationBar(...) } })` con `expandVertically`/`shrinkVertically`. El contenido aplica `Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)`.
- Declara `NavDisplay` con `entryDecorators` (`rememberSaveableStateHolderNavEntryDecorator`, `rememberViewModelStoreNavEntryDecorator`), `entryProvider<NavKey>` y transiciones verticales (`verticalScreenTransition()`, `slideInVertically`/`slideOutVertically`, `tween(300)`).
- Registra `LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onStart() }`.
- Callbacks de navegación: `navigateOverview` limpia la selección guardada y ejecuta `backStack.navigateOverview()`; `navigateDevice(deviceId)` guarda la selección y ejecuta `backStack.navigateDevice(deviceId)`; `navigateSettings` y `navigateAbout` delegan en sus helpers de `MainRoutes.kt`.
- No existe navigation drawer ni layout adaptativo con panel lateral: la navegación principal es la bottom bar y las acciones contextuales se agrupan en `KdeFabMenu`.

**`KdeBottomNavigationBar`**

- `NavigationBar` con tres `NavigationBarItem`:
  - **Dispositivos** (`R.string.devices`, `AppIcons.PhoneAndroid`), seleccionado en `OverviewDestination` o `DeviceDestination`.
  - **Preferencias** (`R.string.settings`, `AppIcons.Settings`), seleccionado en `SettingsDestination`.
  - **Acerca de** (`R.string.about`, `AppIcons.Info`), seleccionado en `AboutDestination`.
- Los iconos son `ImageVector` de `AppIcons`; los labels se resuelven con `stringResource`.

**`KdeFabMenu`**

- Inspirado en el patrón de DanoninoApp: un `FloatingActionButton` redondeado (radio 18 dp) con icono `AppIcons.Add` que rota 45° al expandirse y muestra un scrim (`colorScheme.scrim` al 32 %) que cierra el menú al pulsarse.
- Los items se presentan en una `Column` alineada al final con `AnimatedVisibility` (`fadeIn`/`slideInVertically` y `fadeOut`/`slideOutVertically`), cada uno como `Surface` pill (`RoundedCornerShape(18.dp)`, `secondaryContainer`/`onSecondaryContainer` por defecto, elevación tonal y sombra) con `Row` de icono + etiqueta (`labelLarge`, `FontWeight.Medium`).
- `BackHandler(enabled = expanded)` cierra el menú con atrás; al pulsar un item se colapsa y ejecuta su `onClick`.
- Si `items` está vacío no se dibuja nada.
- Se usa en:
  - `PairingRoute`: actualizar, añadir dispositivos por IP, redes confiables.
  - `DeviceRoute`: entradas `getUiMenuEntries()` de plugins y ajustes de plugins, información de cifrado, desvincular y cancelar emparejamiento.

## 2. Componentes (`ui/compose/components/`)

### 2.1 `KdeCard`

Archivo: `ui/compose/components/Cards.kt`

```kotlin
@Composable
fun KdeCard(
    modifier: Modifier = Modifier,
    content: @Composable (ColumnScope.() -> Unit),
    onClick: () -> Unit
)
```

**Propósito y comportamiento**

- Envuelve el `Card` de Material3 con `CardDefaults.cardColors()` y
  `CardDefaults.cardElevation()`.
- Aplica al `modifier` recibido: `.fillMaxWidth().padding(4.dp).clickable(onClick = onClick)`.
  Es decir, siempre ocupa el ancho disponible, deja 4 dp de margen exterior y toda la
  tarjeta es clicable.
- `content` recibe `ColumnScope`, por lo que el contenido se dispone en columna.

**Ejemplo** (de `plugins/runcommand/RunCommandWidgetConfigActivity.kt`)

```kotlin
KdeCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick,
    content = {
        Text(
            text = device.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp),
        )
    },
)
```

---

### 2.2 Textos (`KdeText` y variantes)

Archivo: `ui/compose/components/Texts.kt`

```kotlin
@Composable
private fun KdeText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    fontSize: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    onClick: (() -> Unit)? = null,
)

@Composable
fun KdeBodySmallText(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    fontSize: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    onClick: (() -> Unit)? = null,
)

@Composable
fun KdeBodyMediumText(/* mismos parámetros que KdeBodySmallText */)

@Composable
fun KdeBodyLargeText(/* mismos parámetros que KdeBodySmallText */)

@Composable
fun KdeTitleMediumText(/* mismos parámetros que KdeBodySmallText */)
```

**Propósito y comportamiento**

- `KdeText` es el helper privado común. Las cuatro funciones públicas son envoltorios que
  fijan el estilo de `MaterialTheme.typography`:
  - `KdeBodySmallText` → `bodySmall`.
  - `KdeBodyMediumText` → `bodyMedium`.
  - `KdeBodyLargeText` → `bodyLarge`.
  - `KdeTitleMediumText` → `titleMedium`.
- Color por defecto: `MaterialTheme.colorScheme.onSurfaceVariant`.
- `modifier` se amplía siempre con `fillMaxWidth()`; si `onClick != null`, además se
  añade `clickable(onClick = onClick)`. Si es nulo, el texto no es clicable.
- `textAlign` por defecto `TextAlign.Start`; `maxLines` por defecto `Int.MAX_VALUE`;
  `fontSize` por defecto `TextUnit.Unspecified` (hereda el del estilo).
- El archivo tiene un preview privado `KdeTextsPreview` anotado con
  `@KdePortraitThemePreviews` que muestra las cuatro variantes dentro de `KdeTheme` y una
  `Column`.

**Ejemplo**

```kotlin
KdeBodyLargeText(
    text = device.name,
    fontSize = 18.sp,
)

KdeBodySmallText(
    text = stringResource(id = device.summaryRes),
    color = Color(0xFFCC2222),
    fontSize = 14.sp,
    maxLines = 1,
)
```

---

### 2.3 `SectionHeader`

Archivo: `ui/compose/components/SectionHeader.kt`

```kotlin
@Composable
fun SectionHeader(title: String)
```

**Propósito y comportamiento**

- Renderiza un `KdeTitleMediumText` con `color = MaterialTheme.colorScheme.onSurfaceVariant`
  y `Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)`.
- Preview privado `SectionHeaderPreview` con `@KdePortraitThemePreviews`.

**Ejemplo** (de `ui/compose/screen/pairing/PairingScreen.kt`)

```kotlin
SectionHeader(title = stringResource(id = R.string.category_connected_devices))
```

---

### 2.4 `DeviceDisconnectedOverlay`

Archivo: `ui/compose/components/DeviceDisconnectedOverlay.kt`

```kotlin
@Composable
fun DeviceDisconnectedOverlay(isReachable: Boolean, modifier: Modifier = Modifier)
```

**Propósito y comportamiento**

- Si `isReachable` es `true`, retorna sin dibujar nada.
- Si no es alcanzable, dibuja una `Column` a pantalla completa (`fillMaxSize`) que cubre
  el contenido subyacente:
  - Fondo `MaterialTheme.colorScheme.surface.copy(alpha = 0.97f)` translúcido para que
    los controles inferiores se vean atenuados.
  - `clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}`
    para consumir los toques y bloquear la interacción con lo que hay debajo.
  - `padding(32.dp)`, contenido centrado vertical y horizontalmente con separación de
    16 dp.
- Contenido: icono `R.drawable.ic_phonelink_off_36dp` de 96 dp con
  `contentDescription = null` y tinte `onSurfaceVariant`; texto
  `R.string.error_not_reachable` (`headlineMedium`, `onSurface`, centrado); texto
  `R.string.unreachable_description` (`bodyLarge`, `onSurfaceVariant`, centrado).
- Se usa en pantallas de plugins (MPRIS, RunCommand, Presenter, MousePad, Bigscreen,
  Digitizer) normalmente con `Modifier.padding(it)` o sin modifier.

**Ejemplo** (de `plugins/runcommand/RunCommandScreen.kt`)

```kotlin
Scaffold(...) { padding ->
    // contenido
    DeviceDisconnectedOverlay(isReachable, Modifier.padding(padding))
}
```

---

### 2.5 `PluginDialogHost`

Archivo: `ui/compose/components/PluginPermissionDialog.kt`

```kotlin
@Composable
fun PluginDialogHost(
    dialog: PluginDialogSpec,
    deviceId: String? = null,
    pluginKey: String? = null,
    onFinished: () -> Unit,
)
```

**Propósito y comportamiento**

- Renderiza un `PluginDialogSpec` como `AlertDialog` de Material3 y ejecuta la acción
  solicitada. El llamador debe mantenerlo en la composición hasta que se invoque
  `onFinished`.
- Estado local: `visible` y `finished` (ambos con `remember(dialog)`). La función
  `complete()` garantiza una sola finalización: marca `finished`, oculta el diálogo,
  invoca `dialog.onDismiss?.invoke()` y llama a `onFinished()`.
- Textos: `title`/`message` directos o desde `titleRes`/`messageRes` con
  `stringResource`; botón positivo desde `positiveButtonRes` o `R.string.ok`; botón
  negativo opcional desde `negativeButtonRes`.
- Acciones del botón positivo (en orden de prioridad):
  1. `dialog.permissions` no vacío → oculta el diálogo y lanza
     `ActivityResultContracts.RequestMultiplePermissions`. En el resultado, si
     `dialog.reloadPluginsOnResult` y algún permiso concedido, recarga todos los plugins
     de dispositivos (`KdeConnect.getInstance().reloadAllDevicePlugins()`). En Android Q+
     si se concedió `WRITE_EXTERNAL_STORAGE`, lanza `OpenDocumentTree` y guarda la
     ubicación con `ShareDestination.saveStorageLocationPreference`; si no, finaliza.
  2. `dialog.intentAction` no vacío → construye un `Intent` (con `intentUri` si existe).
     Si `reloadPluginsOnResult`, lanza con `StartActivityForResult` y recarga plugins al
     volver; si no, `context.startActivity` y finaliza. Captura
     `ActivityNotFoundException` finalizando.
  3. `dialog.openPluginSettings && deviceId != null` → lanza
     `PluginSettingsActivity.createIntent(context, deviceId, pluginKey)` y finaliza.
  4. En otro caso → invoca `dialog.onPositive?.invoke()` y finaliza.
- El botón negativo (si existe) solo llama a `complete()`.
- `onDismissRequest` también llama a `complete()`.

**Ejemplo** (de `ui/compose/screen/device/DeviceRoute.kt`)

```kotlin
if (dialogSpec != null && permissionDialogTarget != null) {
    PluginDialogHost(
        dialog = dialogSpec,
        deviceId = device.deviceId,
        pluginKey = permissionDialogTarget!!.plugin.pluginKey,
        onFinished = { permissionDialogTarget = null },
    )
}
```

---

### 2.6 Anotaciones de previews

Archivo: `ui/compose/components/KdePreviews.kt`

```kotlin
@Preview(name = "Portrait - Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Portrait - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class KdePortraitThemePreviews

@Preview(name = "Portrait - Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(
    name = "Landscape - Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    device = "spec:width=411dp,height=891dp,dpi=420,isRound=false,chinSize=0dp,orientation=landscape"
)
@Preview(name = "Portrait - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(
    name = "Landscape - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    device = "spec:width=411dp,height=891dp,dpi=420,isRound=false,chinSize=0dp,orientation=landscape"
)
annotation class KdeThemePreviews
```

**Propósito y comportamiento**

- `@KdePortraitThemePreviews`: genera dos previews (retrato claro y oscuro).
- `@KdeThemePreviews`: genera cuatro previews (retrato claro/oscuro y landscape
  claro/oscuro con un dispositivo especificado de 411×891 dp y 420 dpi).
- Se aplican a funciones `@Preview` privadas que envuelven el contenido en
  `KdeTheme(context = LocalContext.current)`. Se usan en `Texts.kt`, `SectionHeader.kt`,
  `LicensesScreen.kt`, `PairingScreen.kt`, `AboutScreen.kt`,
  `ShareScreen.kt`, `PluginsScreen.kt`, `DevicePairingScreen.kt`, `DeviceErrorScreen.kt`
  y `CustomDevicesScreen.kt`.

---

## 3. Preferencias (`ui/compose/preferences/`)

### 3.1 Componentes de preferencias

Archivo: `ui/compose/preferences/Preferences.kt`

```kotlin
@Composable
fun PreferenceCategory(title: String)

@Composable
fun LongSummaryPreferenceCategory(title: String, summary: String)

@Composable
fun PreferenceRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
)

@Composable
fun SwitchPreferenceRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
)

@Composable
fun ListPreferenceRow(
    title: String,
    entries: List<String>,
    values: List<String>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
)

@Composable
fun SliderPreferenceRow(
    title: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    summary: String? = null,
)

@Composable
fun EditTextPreferenceRow(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dialogMessage: String? = null,
    singleLine: Boolean = true,
)
```

**Comportamiento por componente**

- **`PreferenceCategory`**: `Text` con estilo `titleSmall`, color `primary`, padding
  `start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp`, ancho completo y
  `Modifier.semantics { heading() }` para accesibilidad.
- **`LongSummaryPreferenceCategory`**: `Column` a ancho completo con padding
  `start/end = 16.dp, top = 20.dp, bottom = 4.dp`. Título `titleSmall` en `primary` con
  `semantics { heading() }`. Si `summary` no está vacío, muestra debajo un texto
  `bodySmall` en `onSurfaceVariant` con padding superior de 2 dp.
- **`PreferenceRow`**: fila genérica base.
  - Colores atenuados cuando `enabled = false`: título
    `onSurface.copy(alpha = 0.38f)` y resumen `onSurfaceVariant.copy(alpha = 0.38f)`.
  - Aplica `fillMaxWidth()`, `clickable(enabled = enabled, onClick = onClick)` solo si
    `onClick != null`, y padding horizontal 16 dp / vertical 12 dp.
  - `Column` con `weight(1f)` para título (`bodyLarge`) y resumen opcional (`bodyMedium`).
  - `trailing` es un slot composable opcional al final de la fila.
- **`SwitchPreferenceRow`**: delega en `PreferenceRow` con
  `onClick = { onCheckedChange(!checked) }` (toda la fila alterna el valor) y un `Switch`
  como `trailing` con `checked`, `onCheckedChange` y `enabled`.
- **`ListPreferenceRow`**: muestra resumen = `summary` recibido, o la entrada
  correspondiente al índice de `value` en `values`, o `value` si no hay coincidencia.
  Al pulsar abre un `AlertDialog` con una lista de `RadioButton` + texto en una `Column`
  con scroll vertical. Al seleccionar una entrada llama a `onValueChange` con el valor
  asociado (si existe) y cierra el diálogo. Botón de confirmación/cierre con
  `R.string.cancel`.
- **`SliderPreferenceRow`**: `Column` con padding horizontal 16 dp / vertical 8 dp;
  título `bodyLarge`, resumen opcional `bodyMedium` en `onSurfaceVariant`; fila con
  `Slider` (peso 1) y texto numérico a la derecha (`width(40.dp)`, `TextAlign.End`).
  Mantiene un estado local `Float` inicializado/sincronizado con `value`; llama a
  `onValueChange(roundToInt())` en `onValueChangeFinished`. Rango por defecto `0f..100f`.
- **`EditTextPreferenceRow`**: resumen = `summary` o el propio `value`. Al pulsar abre un
  `AlertDialog` con un mensaje opcional (`dialogMessage`, `bodyMedium`,
  `onSurfaceVariant`), separación de 8 dp y un `OutlinedTextField` a ancho completo
  (`singleLine` configurable). Confirmar (`R.string.ok`) invoca `onValueChange(text)` y
  cierra; cancelar (`R.string.cancel`) cierra sin cambios.

**Ejemplo** (de `SimplePluginSettingsScreens.kt` y `SftpPluginSettingsScreen.kt`)

```kotlin
SwitchPreferenceRow(
    title = stringResource(R.string.clipboard_preference_title_skip_sensitive),
    summary = stringResource(R.string.clipboard_preference_summary_skip_sensitive),
    checked = checked,
    onCheckedChange = { prefs.edit { putBoolean(key, it) } },
)

ListPreferenceRow(
    title = stringResource(R.string.mpris_time_settings_title),
    summary = stringResource(R.string.mpris_time_settings_summary),
    entries = timeEntries,
    values = timeValues,
    value = timeValue,
    onValueChange = { prefs.edit { putString(timeKey, it) } },
)

SliderPreferenceRow(
    title = stringResource(R.string.pref_presenter_sensitivity_title),
    value = sensitivity,
    onValueChange = { prefs.edit { putInt(sensitivityKey, it) } },
)

PreferenceRow(
    title = stringResource(R.string.select_ringtone),
    summary = ringtoneSummary,
    onClick = { ringtonePickerLauncher.launch(intent) },
)
```

### 3.2 Estado reactivo de preferencias

Archivo: `ui/compose/preferences/PreferencesState.kt`

```kotlin
@Composable
fun rememberPreferencesVersion(preferences: SharedPreferences): Int

@Composable
fun rememberBooleanPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: Boolean,
): Boolean

@Composable
fun rememberIntPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: Int,
): Int

@Composable
fun rememberStringPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: String,
): String
```

**Propósito y comportamiento**

- `rememberPreferencesVersion` mantiene un `Int` que se incrementa con cualquier cambio en
  `preferences`. Registra un `SharedPreferences.OnSharedPreferenceChangeListener` dentro de
  un `DisposableEffect` y lo desregistra en `onDispose`. Leer el valor devuelto en un
  composable provoca recomposición al cambiar las preferencias.
- `rememberBooleanPreference`, `rememberIntPreference` y `rememberStringPreference`
  dependen de `rememberPreferencesVersion(preferences)` y recuerdan el valor leído con
  clave `(version, key, defaultValue)`. En el caso de cadena, si
  `getString` devuelve `null`, se usa `defaultValue`.
- Nota de uso: en pantallas de plugins se usan junto con `prefs.edit { ... }` para
  persistir cambios desde los componentes de `Preferences.kt`.

**Ejemplo** (de `FindMyPhonePluginSettingsScreen.kt`)

```kotlin
val ringtoneValue = rememberStringPreference(
    prefs,
    ringtoneKey,
    Settings.System.DEFAULT_RINGTONE_URI.toString(),
)
val flashlight = rememberBooleanPreference(prefs, flashlightKey, false)
```

---

## 4. Extensiones y modelo de dispositivo

### 4.1 `Device.toUiModel`

Archivo: `ui/compose/extensions/device/DeviceExtensions.kt`

```kotlin
fun Device.toUiModel(): DeviceUiModel
```

**Propósito y comportamiento**

- Extensión no composable que mapea un `Device` del dominio a `DeviceUiModel`:
  - `id = deviceId`
  - `icon = iconDrawable`
  - `name = name`
  - `summaryRes = if (compareProtocolVersion() > 0) R.string.protocol_version_newer else 0`
  - `isReachable = isReachable`
  - `isPaired = isPaired`
- Se usa en `PairingViewModel`, `ShareActivity` y otros puntos que alimentan la UI con
  modelos de dispositivo.

**Ejemplo**

```kotlin
val uiModel: DeviceUiModel = device.toUiModel()
```

### 4.2 `DeviceUiModel`

Archivo: `ui/compose/model/device/DeviceUiModel.kt`

```kotlin
data class DeviceUiModel(
    val id: String,
    val icon: Int,
    val name: String,
    val summaryRes: Int,
    val isReachable: Boolean,
    val isPaired: Boolean
)
```

**Propósito y comportamiento**

- Modelo de datos inmutable para representar dispositivos en las pantallas Compose
  (`PairingUiState`, `ShareScreen`, previews).
- `icon` es un recurso drawable; `summaryRes` es un recurso de cadena opcional (0 si no
  hay aviso, por ejemplo cuando el protocolo del escritorio es más nuevo).

---

## 5. Componentes reutilizables de plugins

### 5.1 `MprisNowPlayingScreen`

Archivo: `plugins/mpris/MprisNowPlayingScreen.kt`

```kotlin
@Composable
fun MprisNowPlayingScreen(
    plugin: MprisPlugin,
    initialPlayerName: String,
    onTargetPlayerChanged: (MprisPlayer?) -> Unit,
    modifier: Modifier = Modifier,
)

fun openPlayerUrl(context: Context, targetPlayer: MprisPlayer)
```

**Propósito y comportamiento**

- Pantalla completa (reutilizable) de reproducción MPRIS.
- Estado y efectos:
  - Registra handlers de actualización de lista y estado del reproductor con
    `plugin.setPlayerListUpdatedHandler("activity", ...)` /
    `setPlayerStatusUpdatedHandler(...)`; los actualiza en el hilo principal mediante un
    `Handler(Looper.getMainLooper())` y los elimina en `onDispose` junto con los callbacks
    pendientes.
  - Marca `plugin.isControlActivityVisible = true/false` con
    `LifecycleEventEffect(ON_RESUME/ON_PAUSE)`.
  - Notifica el reproductor objetivo con `onTargetPlayerChanged(targetPlayer)` desde
    `LaunchedEffect(targetPlayer)`.
  - Tick de 1 segundo (`LaunchedEffect` con `delay(1000)`) para refrescar la posición.
  - Lee el intervalo de búsqueda desde `plugin.preferences` usando
    `rememberPreferencesVersion(plugin.preferences)` y las claves de recurso
    `R.string.mpris_time_key` / `R.string.mpris_time_default`.
- UI: `Column` con scroll vertical y padding 16 dp, alineación centrada.
  - Portada del álbum (`Image` con `asImageBitmap()` de `targetPlayer?.getAlbumArt()`) o
    placeholder `R.drawable.ic_album_art_placeholder`, entre 120 dp y 280 dp de alto.
  - Selector de reproductor: si no hay reproductores muestra
    `R.string.no_players_connected`; si hay, fila clicable que abre un `DropdownMenu` con
    los nombres de `playerList`.
  - Título/canción (`titleMedium`, una línea con elipsis).
  - Controles de modo (loop si `isLoopStatusAllowed`, play/pause con
    `isPauseAllowed`/`isPlayAllowed`, shuffle si `isShuffleAllowed`).
  - Controles de transporte (anterior, rebobinar, stop, avance, siguiente) según los flags
    de capacidad del reproductor; iconos con `contentDescription` proveniente de strings.
  - Barra de posición (`Slider`) si `isSeekAllowed`, con tiempos formateados
    (`durationToProgress` privado) y alternancia entre restante y duración total al pulsar
    el tiempo.
  - Control de volumen (`Slider` 0..100) si `isSetVolumeAllowed`.
- `openPlayerUrl` es una función pública no composable que abre la URL HTTP del
  reproductor en el navegador (transformándola con `VideoUrlsHelper` y añadiendo la
  posición), pausa la reproducción y muestra un `Toast` si falla.
- Las funciones `remainingToProgress` y `durationToProgress` son privadas.

**Ejemplo** (de `plugins/mpris/MprisActivity.kt`)

```kotlin
MprisNowPlayingScreen(
    plugin = plugin,
    initialPlayerName = initialPlayer,
    onTargetPlayerChanged = { currentPlayer = it },
)
```

### 5.2 `SystemVolumeScreen`

Archivo: `plugins/systemvolume/SystemVolumeScreen.kt`

```kotlin
@Composable
fun SystemVolumeScreen(
    plugin: SystemVolumePlugin,
    modifier: Modifier = Modifier
)
```

**Propósito y comportamiento**

- Pantalla reutilizable de control de volumen del sistema.
- Observa los sumideros del plugin:
  - `DisposableEffect(plugin)` registra un `SystemVolumePlugin.SinkListener` que sincroniza
    la lista en el hilo principal, solicita la lista con `plugin.requestSinkList()` y
    limpia listeners y callbacks al disponerse.
  - Se registra un `Sink.UpdateListener` por cada `Sink` para refrescar la UI mediante un
    contador `refreshState`.
- Renderiza un `LazyColumn` con `contentPadding = PaddingValues(16.dp)` y separación
  vertical de 16 dp, con clave por `sink.name`.
- `SystemVolumeSinkCard` es **privado** y dibuja un `OutlinedCard` por sumidero:
  - `RadioButton` para seleccionar el sumidero predeterminado (solo envía enable si no es
    el predeterminado), descripción con `combinedClickable` (long click muestra el nombre
    del sumidero en un `Toast`), botón de silencio y `Slider` de volumen de 0 a
    `maxVolume`.

**Ejemplo** (de `plugins/mpris/MprisActivity.kt`)

```kotlin
SystemVolumeScreen(plugin = volumePlugin)
```

### 5.3 `DrawingPad`

Archivo: `plugins/digitizer/DrawingPad.kt`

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

**Propósito y comportamiento**

- `Canvas` a pantalla completa con rejilla dibujada (líneas verticales y horizontales con
  separación de 5 mm y desplazamiento inicial de 2,5 mm calculados a partir de
  `displayMetrics.xdpi`).
- Captura eventos de puntero con `pointerInput(Unit)` y `awakePointerEventScope` en
  `PointerEventPass.Main`:
  - Distingue dedo (`PointerType.Touch`) frente a lápiz/borrador (`ToolEvent.Tool.Rubber`
    para `PointerType.Eraser`, `Pen` en otro caso).
  - `Enter`, `Exit`, `Press`, `Release` y `Move` generan `ToolEvent` con coordenadas
    redondeadas, presión (1.0 si el dedo toca y está habilitado, `change.pressure` para
    lápiz) y estado `active`/`touching`.
  - Invoca `onFingerTouch(true/false)`, `onTouchEnded()` y `onSizeChanged(size)` según
    corresponda.
  - Usa `rememberUpdatedState` para no reiniciar el `pointerInput` ante cambios de
    callbacks o del flag de dedo.

**Ejemplo** (de `plugins/digitizer/DigitizerActivity.kt`)

```kotlin
DrawingPad(
    backgroundColor = backgroundColor,
    lineColor = gridColor,
    fingerTouchEventsEnabled = fingerTouchEventsEnabled,
    onToolEvent = { event -> /* enviar al dispositivo */ },
    onFingerTouch = { /* ... */ },
    onTouchEnded = { /* ... */ },
    onSizeChanged = { size -> /* ... */ },
)
```

### 5.4 `KeyCaptureField`

Archivo: `plugins/mousepad/KeyCaptureField.kt`

```kotlin
@Composable
fun KeyCaptureField(
    deviceId: String,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
)
```

**Propósito y comportamiento**

- `BasicTextField` invisible (`singleLine`, texto y cursor transparentes) usado como
  objetivo de entrada para el teclado físico y el IME.
- El texto se mantiene en un `TextFieldValue` local; el texto confirmado por el IME
  (`composition == null`) se difunde al host remoto con `KeyEventHelper.sendChars`, y las
  eliminaciones se traducen en pulsaciones `KeyEvent.KEYCODE_DEL` mediante
  `KeyEventHelper.sendSpecialKey`. Mantiene el buffer acotado (se reinicia a partir de
  2048 caracteres).
- Intercepta teclas hardware con `onPreviewKeyEvent`: en `KeyDown` consulta
  `KeyEventHelper.shouldConsumeKeyDown`; en `KeyUp` reenvía con
  `KeyEventHelper.handleKeyUp` (salvo `KEYCODE_BACK`, que no consume).
- Aplica `focusRequester(focusRequester)` para que la pantalla controle el foco.

**Ejemplo** (de `plugins/mousepad/MousePadActivity.kt`)

```kotlin
KeyCaptureField(
    deviceId = deviceId,
    focusRequester = focusRequester,
    modifier = Modifier.fillMaxSize(),
)
```

### 5.5 `RunCommandScreen` y `RunCommandAppBar`

Archivo: `plugins/runcommand/RunCommandScreen.kt`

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

@Composable
fun RunCommandAppBar(
    subTitle: String,
    onBackPressedDispatcher: OnBackPressedDispatcher,
    showClearOutput: Boolean,
    onClearOutput: () -> Unit,
)
```

**Propósito y comportamiento**

- `RunCommandScreen` es la pantalla completa de comandos remotos. Envuelve el contenido en
  `KdeTheme(context)` y un `Scaffold` con `Modifier.safeDrawingPadding()`.
- Registra un `RunCommandPlugin.CommandsChangedCallback` en `DisposableEffect(plugin)` que
  ejecuta `onUpdate()` en `Dispatchers.Main.immediate`; lo elimina al disponer.
- Barra superior: `RunCommandAppBar` con título `R.string.pref_plugin_runcommand`,
  subtítulo `subTitle` (nombre del dispositivo), navegación atrás y menú de overflow con
  "limpiar salida" cuando `showClearOutput` es verdadero.
- FAB visible si `plugin.canAddCommand() && isReachable`; al pulsar envía el paquete de
  configuración (`plugin.sendSetupPacket()`) y muestra un `AlertDialog` informativo.
- Lista con `LazyColumn`: si `showOutputCard` (`canShowOutput && commandList.isNotEmpty()`)
  muestra `OutputCard` (privado); después una fila por comando con
  `combinedClickable` (clic ejecuta `plugin.runCommand(command.key)`, pulsación larga con
  háptica abre un `DropdownMenu` con `KdeDropdownMenuItem` para copiar URL o añadir a la
  pantalla de inicio). Las filas muestran nombre y comando con elipsis, y el menú se
  posiciona con `offset` según la pulsación.
- Si la lista está vacía muestra el texto de explicación (`addcommand_explanation`, más
  `addcommand_explanation2` si el plugin no permite añadir comandos).
- Superpone `DeviceDisconnectedOverlay(isReachable, Modifier.padding(it))` y permite
  limpiar la salida mediante `plugin.clearOutput()`.
- `OutputCard` es **privado**: `Card` de 300 dp de alto con `LazyColumn` de
  `RunCommandOutput`, colores según `RunCommandStatus` (éxito verde `0xFF2E7D32`, fallo
  `colorScheme.error`), auto-scroll al final y botón de detener con
  `CircularProgressIndicator` tras 1 segundo de ejecución.

**Ejemplo** (desde `RunCommandActivity`)

```kotlin
RunCommandScreen(
    plugin = plugin,
    deviceName = deviceName,
    isReachable = isReachable,
    canShowOutput = canShowOutput,
    commandList = commandList,
    onBackPressedDispatcher = onBackPressedDispatcher,
    onCopyUrlToClipboard = { command -> /* copiar */ },
    onAddToHomeScreen = { command -> /* widget */ },
    onUpdate = { /* refrescar */ },
)
```

### 5.6 `PresenterActivity`: composables internos

Archivo: `plugins/presenter/PresenterActivity.kt`

Todos son **privados** de la actividad (no reutilizables fuera de ella):

```kotlin
@Composable private fun PresenterScreen(deviceName: String, isReachable: Boolean)

@Composable private fun PresenterAppBar(subTitle: String)

@Composable private fun PresentationTimer(onClose: () -> Unit)

@Composable private fun ZoomControls(onClose: () -> Unit)

@Preview @Composable private fun PresenterScreenPreview()
```

**Comportamiento**

- `PresenterScreen`: `KdeTheme(this)` + `Scaffold(Modifier.safeDrawingPadding())` con
  `PresenterAppBar(deviceName)`. Contenido en `Column` con separación de 20 dp:
  aviso de teclas de volumen, `PresentationTimer` y `ZoomControls` condicionales, fila de
  botones anterior/siguiente (`KdeButton` con iconos y háptica), y botón de puntero
  (si hay `SensorManager`) que registra el giroscopio con `pointerInteropFilter` en
  `ACTION_DOWN` y lo detiene en `ACTION_UP`. Superpone `DeviceDisconnectedOverlay`.
- `PresenterAppBar`: `KdeTopAppBar` con acciones en `KdeOverflowMenu` (pantalla completa,
  salir, mostrar temporizador, cambiar zoom).
- `PresentationTimer`: temporizador basado en `SystemClock.elapsedRealtime()` con
  `rememberSaveable`, botones de play/pausa, reinicio y cierre.
- `ZoomControls`: controles de zoom con dos `Button` tonales (`−` y `+`) y
  `semantics { contentDescription = ... }` usando `R.string.presenter_zoom_out` /
  `presenter_zoom_in`.

### 5.7 `RunCommandWidgetConfigActivity`: `DeviceCard`

Archivo: `plugins/runcommand/RunCommandWidgetConfigActivity.kt`

```kotlin
@Composable
private fun DeviceCard(device: Device, onClick: () -> Unit)
```

**Propósito y comportamiento**

- Composable **privado** de la actividad de configuración del widget.
- Usa `KdeCard` a ancho completo con un `Text(device.name)` (`bodyLarge`, padding 16 dp) y
  delega el clic en `onClick`.
- La actividad lo usa en una `LazyColumn` con `key = { it.deviceId }`. Al pulsar se guarda
  la preferencia del widget (`saveWidgetDeviceIdPref`), se actualiza el widget y se
  devuelve `RESULT_OK`.
- El archivo también expone helpers `internal` (`saveWidgetDeviceIdPref`,
  `loadWidgetDeviceIdPref`, `deleteWidgetDeviceIdPref`) que no son composables.

### 5.8 Pantallas de ajustes de plugins (`ui/compose/screen/pluginsettings/`)

Estos archivos exponen **pantallas públicas** (puntos de entrada), no componentes
genéricos; se apoyan en los componentes de `ui/compose/preferences/`.

| Composable | Archivo | Visibilidad | Propósito |
|---|---|---|---|
| `PluginSettingsRoute` | `PluginSettingsRoute.kt` | Público | Ruta de ajustes de plugins: lista de plugins, detalle y diálogo de estadísticas |
| `PluginSettingsListScreen` | `PluginSettingsRoute.kt` | Privado | Lista de plugins con interruptores y apertura de ajustes |
| `PluginSettingsDetailScreen` | `PluginSettingsRoute.kt` | Privado | Contenedor con `KdeTopAppBar` y contenido del plugin |
| `PluginStatsMenu` | `PluginSettingsRoute.kt` | Privado | Menú de overflow para mostrar estadísticas |
| `PluginSettingsContent` | `PluginSettingsRoute.kt` | Privado | `when` que despacha la pantalla de ajustes según el tipo de plugin |
| `ClipboardPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Ajuste de "omitir sensibles" |
| `PresenterPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Teclas de volumen y sensibilidad del puntero |
| `RemoteKeyboardIMEPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Modo "solo edición" |
| `DigitizerPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Ocultar botón de dibujar y lado del botón |
| `MousePadPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Gestos, sensibilidad, aceleración, scroll, giroscopio, teclado y Bigscreen |
| `MprisPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Intervalo de búsqueda, notificación, keep-watching y control de volumen |
| `RunCommandPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Nombre del comando como título/subtítulo |
| `SmsPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | MMS para grupos/textos largos y conversión |
| `TelephonyPluginSettingsScreen` | `SimplePluginSettingsScreens.kt` | Público | Números bloqueados (edición multilínea) |
| `FindMyPhonePluginSettingsScreen` | `FindMyPhonePluginSettingsScreen.kt` | Público | Tono de timbre y permiso de cámara/linterna |
| `NotificationsPluginSettingsScreen` | `NotificationsPluginSettingsScreen.kt` | Público | Filtro de apps y opciones de privacidad |
| `AppFilterRow` | `NotificationsPluginSettingsScreen.kt` | Privado | Fila de app con checkbox e icono |
| `SftpPluginSettingsScreen` | `SftpPluginSettingsScreen.kt` | Público | Gestión de ubicaciones de almacenamiento y modo selección |
| `SharePluginSettingsScreen` | `SharePluginSettingsScreen.kt` | Público | Carpeta de destino y notificación de compartir |

Notas:

- Todas las pantallas de `SimplePluginSettingsScreens.kt`, `FindMyPhonePluginSettingsScreen`,
  `NotificationsPluginSettingsScreen`, `SftpPluginSettingsScreen` y
  `SharePluginSettingsScreen` reciben `plugin: Plugin` (excepto
  `MousePadPluginSettingsScreen`, que recibe `plugin: MousePadPlugin`).
- Reutilizan `LazyColumn`, `SwitchPreferenceRow`, `ListPreferenceRow`,
  `SliderPreferenceRow`, `EditTextPreferenceRow`, `PreferenceRow`,
  `PreferenceCategory`, `LongSummaryPreferenceCategory` y los `remember*Preference`.
- Las pantallas con lógica más compleja contienen composables auxiliares privados
  (`AppFilterRow`; diálogos y filas internas en SFTP/Notifications) que no deben
  considerarse componentes reutilizables.

### 5.9 Otros composables públicos de pantalla

Archivo: `ui/compose/screen/pairing/PairingScreen.kt`

```kotlin
@Composable
fun PairingExplanationRow(
    text: String,
    icon: Int? = null,
    onClick: (() -> Unit)? = null
)

@Composable
fun DuplicateNamesWarning()

@Composable
fun EmptyPlaceholder()
```

- `PairingExplanationRow`: fila con icono opcional (tintado con `onSurfaceVariant`),
  texto `KdeBodyMediumText` y clic opcional.
- `DuplicateNamesWarning`: usa `PairingExplanationRow` con `R.string.pairing_duplicate_names`
  e icono `R.drawable.ic_warning`.
- `EmptyPlaceholder`: `KdeBodySmallText` centrado con `R.string.device_list_empty`.
- Son públicas, pero específicas de la pantalla de emparejamiento; el resto de auxiliares
  (`PairingScreenContent`, `CardContent`, `PairingScreenCardContent`, previews) son
  privados.
- En `plugins/mousepad/BigscreenActivity.kt` existen `RemoteRow` y `RemoteButton`, pero
  son privados de esa actividad.

---

## 6. Patrones de diseño transversales

### Modifiers

- Convención general: `modifier: Modifier = Modifier` como primer parámetro opcional en
  componentes reutilizables (`KdeCard`, `KdeTopAppBar` no lo tiene, textos, preferencias,
  pantallas de plugins).
- Excepciones a tener en cuenta:
  - `KdeTextButton` exige `modifier` sin valor por defecto.
  - `KdeCard` añade siempre `fillMaxWidth().padding(4.dp).clickable(...)` al modifier
    recibido.
  - `KdeText` y sus variantes aplican siempre `fillMaxWidth()` y añaden `clickable` solo si
    hay `onClick`.
- Los componentes compuestos aceptan `modifier` y lo propagan al contenedor raíz
  (`Column`, `Canvas`, `LazyColumn`, `OutlinedCard`, etc.).

### Material3

- Toda la UI se basa en `androidx.compose.material3`: `MaterialTheme`, `Scaffold`,
  `TopAppBar`, `NavigationBar`, `NavigationBarItem`, `Card`, `OutlinedCard`, `Button`,
  `TextButton`, `OutlinedButton`, `IconButton`, `FloatingActionButton`, `OutlinedTextField`,
  `AlertDialog`, `Switch`, `Checkbox`, `RadioButton`, `Slider`, `DropdownMenu`,
  `HorizontalDivider`. La estética y el FAB menu están inspirados en Material 3 Expressive
  (patrón similar a DanoninoApp).
- `KdeTopAppBar` requiere `@OptIn(ExperimentalMaterial3Api::class)`.
- `combinedClickable` en varias pantallas requiere `@OptIn(ExperimentalFoundationApi::class)`.
- Todos los iconos Compose se obtienen de `AppIcons` (`ui/compose/icons/AppIcons.kt`), que
  expone `ImageVector` de `MaterialIcons.Filled` de la librería
  `com.composables:icons-material-icons-cmp` + `com.composables:icons-material-icons-filled-cmp`
  (la misma librería de iconos usada en Jukskani). No se usa `androidx.compose.material.icons`.
  Solo permanecen como drawables los recursos exigidos por la plataforma (launcher,
  notificaciones, widget, shortcuts, overlay de accesibilidad) y el logo de marca de Override.

### Colores y tema

- Todos los componentes leen colores de `MaterialTheme.colorScheme` (`primary`,
  `onSurface`, `onSurfaceVariant`, `surface`, `error`, etc.), nunca colores fijos salvo
  excepciones justificadas (texto de error en `PairingScreen`, estado de salida en
  `OutputCard`, preview de `Buttons.kt`).
- `KdeTheme` es la única fuente del esquema: modo claro/oscuro/negro, colores dinámicos
  en Android 12+ y fallback estático, y sincronización de la apariencia de las barras del
  sistema.
- Los previews deben envolver el contenido en `KdeTheme(context = LocalContext.current)`
  para obtener los colores correctos.

### Previews

- Se usan `@Preview`, `@PreviewLightDark` (`KdeCard`) y las anotaciones multipreview
  `@KdePortraitThemePreviews` / `@KdeThemePreviews`.
- Los previews suelen ser funciones privadas en el mismo archivo del componente.
- En `Buttons.kt`, `TextFields.kt` y `PresenterActivity.kt` hay previews públicos o
  privados con nombre (`IconButtonPreview`, `Preview`, `PresenterScreenPreview`).

### Accesibilidad

- Iconos decorativos usan `contentDescription = null` (por ejemplo `KdeCard`/`KdeTextButton`,
  `DeviceDisconnectedOverlay`, iconos de bottom bar/FAB menu y controles de transporte en
  algunos casos).
- Los iconos accionables usan descripciones de recursos de cadena:
  `R.string.overflow_menu` en `KdeOverflowMenu`, `R.string.navigate_up` en
  `KdeTopAppBar`, y descripciones específicas en MPRIS, volumen, RunCommand y Presenter.
- `KdeButton` usa `contentDescription ?: text` para el icono.
- Semántica de encabezado: `PreferenceCategory` y `LongSummaryPreferenceCategory` aplican
  `Modifier.semantics { heading() }`. En `KdeTopAppBar` la semántica de heading está
  comentada intencionadamente.
- `ZoomControls` de Presenter aplica `semantics { contentDescription = ... }` a los
  botones `−`/`+`.
- Los elementos clicables de fila completa (`PreferenceRow`, `SwitchPreferenceRow`,
  `KdeCard`, `SystemVolumeSinkCard`, filas de listas) exponen la acción de clic sobre toda
  la superficie.

### Edge-to-edge e insets

- `ComposeActivity` habilita edge-to-edge con `enableEdgeToEdge()` y aplica `KdeTheme`.
- Las pantallas con `Scaffold` consumen los insets mediante el padding que provee el
  `Scaffold` (`Modifier.padding(padding)` / `padding(it)`) y, en pantallas de plugins
  autocontenidas (`RunCommandScreen`, `PresenterActivity`, `ComposeSendActivity`),
  mediante `Modifier.safeDrawingPadding()` en el `Scaffold`.
- `DeviceDisconnectedOverlay` se coloca dentro del `Scaffold` con `Modifier.padding(it)`
  para respetar barras y evitar cubrir la zona de sistema.
- `KdeConnectApp` usa un `Scaffold` con `bottomBar` animado y `consumeWindowInsets(padding)`
  para que las pantallas respeten la bottom navigation y los insets del sistema; el FAB menu
  se coloca dentro del contenido de cada pantalla con padding de 16 dp.

### Recursos de cadena

- Las cadenas visibles se obtienen con `stringResource(R.string...)` en contexto
  composable o `context.getString(...)` / `stringArrayResource(...)` cuando se necesita
  fuera de composición (por ejemplo para claves de preferencias o arrays de opciones).
- Los componentes reutilizables reciben textos ya resueltos como `String` (`title`,
  `text`, `label`, `summary`) para no acoplarse a recursos concretos; los componentes de
  `DeviceDisconnectedOverlay`, `KdeTopAppBar`, `KdeOverflowMenu` y `PluginDialogHost` sí
  usan recursos propios del proyecto para textos fijos.
- Los nombres de claves de preferencias suelen obtenerse con
  `context.getString(R.string....)` antes de pasarlos a `remember*Preference`.
