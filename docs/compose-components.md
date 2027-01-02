# Catálogo de componentes reutilizables de Jetpack Compose

Documentación técnica de los componentes Compose reutilizables de Override Connect Android
(`org.kde.kdeconnect`). Todas las firmas corresponden al código fuente actual del
repositorio.

Ruta base del código: `src/main/java/org/kde/kdeconnect/`.

## Tabla resumen

| Componente | Archivo | Visibilidad | Propósito |
|---|---|---|---|
| `KdeTheme` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/theme/KdeTheme.kt` | Público | Tema Material3 con modo claro/oscuro/negro, colores dinámicos y barras del sistema |
| `KdeTopAppBar` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTopAppBar.kt` | Público | Barra superior Material3 con botón de navegación opcional (`navIconOnClick: (() -> Unit)? = null`), título/subtítulo y acciones |
| `KdeTopBarIconButton` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTopBarIconButton.kt` | Público | Botón redondo de la barra superior: volver, menú y acciones |
| `KdeOverflowMenu` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeOverflowMenu.kt` | Público | Botón de tres puntos que abre un `KdeDropdownMenu` |
| `KdeDropdownMenu` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeDropdownMenu.kt` | Público | Menú centrado bajo su ancla |
| `KdeMenuItem` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeMenuItem.kt` | Público | Datos de una entrada de menú: texto, selección opcional y acción |
| `KdeGroup`, `KdeSwitch`, `KdeToggleGroup`, `KdeShapeBadge`, `KdeRowIcon`, `KdeRowAction`, `KdeThickSlider` | `core/designsystem/components/`, un archivo por componente | Público | Piezas expresivas de filas, grupos y controles |
| `segmentShape` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/shapes/SegmentShape.kt` | Público | Esquinas de una fila según su posición en la lista |
| `ShapeTokens`, `SpacingTokens` | `core/designsystem/theme/` | Público | Radios y espaciados de la app |
| `KdeTextField` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTextField.kt` | Público | Campo de texto relleno y redondeado de la app, sin línea inferior, con mensaje de error opcional |
| `MainShell` | `feature/navigation/src/main/java/org/kde/kdeconnect/feature/navigation/wrappers/MainShell.kt` | Interno | Shell de la aplicación: el `Scaffold`, la barra superior, las pestañas y el menú del botón |
| `CompactNavigationBar` / `SideNavigation` | `feature/navigation/wrappers/` | Interno | Pestañas del shell: barra flotante en pantallas estrechas, panel lateral en las anchas |
| `KdeFabMenu` / `KdeFabMenuItem` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeFabMenu.kt` | Público | FAB menu estilo Material 3 Expressive inspirado en DanoninoApp: scrim, items pill con icono y etiqueta, `BackHandler` |
| `AppIcons` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/icons/AppIcons.kt` | Público | Catálogo central de iconos basado en `MaterialIcons.Filled` de `com.composables:icons-material-icons-*` |
| `KdeCard` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeCard.kt` | Público | Tarjeta Material3 clicable de ancho completo |
| `KdeText` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTexts.kt` | Privado | Base interna de textos con estilo, color, alineación, líneas y clic |
| `KdeBodyMediumText` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTexts.kt` | Público | Texto `bodyMedium` con opciones comunes |
| `KdeTitleMediumText` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTexts.kt` | Público | Texto `titleMedium` con opciones comunes |
| `SectionHeader` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/SectionHeader.kt` | Público | Encabezado de sección estilizado con márgenes estándar |
| `DeviceDisconnectedOverlay` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/components/DeviceDisconnectedOverlay.kt` | Público | Superposición bloqueante de "dispositivo no disponible" |
| `PluginDialogHost` | `feature/pluginsettings/src/main/java/org/kde/kdeconnect/feature/pluginsettings/presentation/permission/PluginDialogHost.kt` | Interno | Dibuja un `PluginDialogSpec` y gestiona permisos, intents o ajustes del plugin |
| `KdePortraitThemePreviews` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/previews/KdePortraitThemePreviews.kt` | Público | Anotación multipreview retrato claro/oscuro |
| `KdeThemePreviews` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/previews/KdeThemePreviews.kt` | Público | Anotación multipreview retrato/landscape claro/oscuro |
| `PreferenceCategory` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/PreferenceCategory.kt` | Público | Título de categoría de preferencias con semática de encabezado |
| `LongSummaryPreferenceCategory` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/LongSummaryPreferenceCategory.kt` | Público | Categoría con título y resumen descriptivo largo |
| `PreferenceRow` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/PreferenceRow.kt` | Público | Fila genérica de preferencia con título, resumen, estado y contenido final |
| `SwitchPreferenceRow` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/SwitchPreferenceRow.kt` | Público | Fila de preferencia con interruptor |
| `ListPreferenceRow` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/ListPreferenceRow.kt` | Público | Fila de preferencia con diálogo de selección única |
| `SliderPreferenceRow` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/SliderPreferenceRow.kt` | Público | Fila de preferencia con deslizador entero y valor numérico |
| `EditTextPreferenceRow` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/EditTextPreferenceRow.kt` | Público | Fila de preferencia con diálogo de edición de texto |
| `ChoiceDialog` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/preferences/ChoiceDialog.kt` | Público | Diálogo para elegir una opción de una lista |
| `PluginStatsDialog` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/components/PluginStatsDialog.kt` | Público | Estadísticas de los plugins de un dispositivo |
| `DeviceType.icon` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/components/DeviceTypeIcon.kt` | Público | Icono de un tipo de dispositivo |
| `pluginIcon` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/components/PluginIcon.kt` | Público | Icono de un plugin por su clave |
| `StandaloneShell` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/shell/StandaloneShell.kt` | Público | Shell de una actividad que se abre desde otra app |
| `ScreenChromeEffect` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/shell/ScreenChromeEffect.kt` | Público | Título y acciones que una pantalla pone en la barra del shell |
| `VolumeKeyEffect` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/input/VolumeKeyEffect.kt` | Público | Recibe las teclas de volumen mientras la pantalla está a la vista |
| `KeepScreenOnEffect`, `HideSystemBarsEffect` | `core/ui/window/` | Público | Pantalla encendida y barras del sistema ocultas |
| `PictureImage` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/image/PictureImage.kt` | Público | Dibuja una `Picture`, la imagen que usan los dominios |
| `View.announceForAccessibility` | `core/ui/src/main/java/org/kde/kdeconnect/core/ui/accessibility/AccessibilityAnnouncement.kt` | Público | Anuncio para el lector de pantalla |
| `gridTileShape` | `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/shapes/GridTileShape.kt` | Público | Forma de un mosaico según su posición en la cuadrícula |
| Componentes de una feature | `feature/<x>/presentation/components/` | `internal` | Tarjetas, filas y hojas propias de su pantalla |

---

## 0. Sistema visual (`core/designsystem/`)

| Paquete | Contenido |
|---|---|
| `theme/` | `KdeTheme`, `CoverTheme`, `ThemePreferences`, `ShapeTokens`, `SpacingTokens` |
| `shapes/` | `segmentShape` |
| `icons/` | `AppIcons` |
| `previews/` | Anotaciones de preview |
| `components/` | Un componente por archivo; las filas de ajustes, en `components/preferences/` |

`core/ui/components/` guarda piezas compartidas que conocen la app, como `DeviceDisconnectedOverlay`.

### Radios

| Token | Radio | Uso |
|---|---|---|
| `ShapeTokens.compact` | 8 dp | Esquinas interiores de un grupo, miniaturas |
| `ShapeTokens.tile` | 16 dp | Iconos con fondo, carátulas pequeñas |
| `ShapeTokens.standard` | 24 dp | Tarjetas y botones normales |
| `ShapeTokens.prominent` | 28 dp | Grupos de filas, campos de texto, tarjetas destacadas |
| `ShapeTokens.expressive` | 32 dp | Reproductor y momentos de marca |
| `ShapeTokens.hero` | 36 dp | Tarjeta principal de una pantalla |
| `ShapeTokens.sheet` | 36 dp arriba | Hojas inferiores |
| `ShapeTokens.pill` | Completo | Chips, insignias y controles redondos |

`SpacingTokens`: `segment` 2, `xs` 4, `sm` 8, `md` 16, `lg` 24 y `xl` 32 dp.

### Showcase

`ShowcaseActivity` (`src/debug`, paquete `app.showcase`) muestra colores, tipografía, formas, controles, filas y campos. Solo existe en la compilación de depuración:

```bash
adb shell am start -n org.kde.kdeconnect_tp.debug/org.kde.kdeconnect.app.showcase.ShowcaseActivity
```

Un componente nuevo del sistema visual se añade a su sección.

## 1. Núcleo

### 1.1 `KdeTheme`

Archivo: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/theme/KdeTheme.kt`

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
  `ThemePreferences.KEY_APP_THEME` (por defecto `ThemePreferences.DEFAULT_MODE`).
- Mantiene el valor del tema en estado Compose y se suscribe con
  `SharedPreferences.OnSharedPreferenceChangeListener` dentro de un `DisposableEffect`
  (con `onDispose` para desregistrar), de modo que un cambio de preferencia actualiza
  el tema en caliente.
- Mapeo de modo:
  - `ThemePreferences.LIGHT_MODE` → `darkTheme = false`.
  - `ThemePreferences.DARK_MODE` y `ThemePreferences.BLACK_MODE` → `darkTheme = true`.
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

Relación con edge-to-edge: `ComposeActivity` (`core/ui/src/main/java/org/kde/kdeconnect/core/ui/ComposeActivity.kt`) llama a
`enableEdgeToEdge()` en `onCreate` y envuelve el contenido con `KdeTheme(this) { content() }`
a través de `setComposeContent`.

---

### 1.2 `KdeTopAppBar`

Archivo: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTopAppBar.kt`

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
- `actions` es un slot `RowScope.() -> Unit` pensado para alojar `TextButton`,
  iconos o `KdeOverflowMenu`.

**Ejemplo**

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

### 1.3 `KdeOverflowMenu`, `KdeDropdownMenu` y `KdeMenuItem`

Archivos: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeOverflowMenu.kt`, `KdeDropdownMenu.kt` y `KdeMenuItem.kt`

```kotlin
data class KdeMenuItem(
    val text: String,
    val selected: Boolean? = null,
    val onClick: () -> Unit,
)

@Composable
fun KdeDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, items: List<KdeMenuItem>)

@Composable
fun KdeOverflowMenu(items: List<KdeMenuItem>)
```

- `KdeOverflowMenu` dibuja el botón de tres puntos y cierra el menú antes de ejecutar la acción.
- `selected` solo se indica en menús que eligen un valor entre varios.
- `CenteredMenuPosition` coloca el menú centrado bajo su ancla y dentro de la ventana.

---

### 1.5 `KdeTextField`

Archivo: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTextField.kt`

```kotlin
@Composable
fun KdeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorMessage: String? = null,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    textStyle: TextStyle = LocalTextStyle.current,
    shape: Shape = ShapeTokens.prominent,
    containerColor: Color = Color.Unspecified,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
)
```

- Campo relleno sin línea inferior. El texto lo guarda quien lo usa.
- Un `errorMessage` no nulo marca el campo como erróneo y se muestra debajo.
- Lo usan «Dispositivos por IP», el buscador de apps de Notificaciones y la pantalla de redactar texto.

---

### 1.6 `KdeFabMenu`

Archivos: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeFabMenu.kt`, `KdeFabMenuItem.kt` y `KdeFabMenuScrim.kt`.

El shell lo coloca; una pantalla solo declara sus acciones en `ScreenChrome.fabMenuItems`. El shell y la navegación están en [screens-and-navigation.md](screens-and-navigation.md), sección 2.

```kotlin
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

- Inspirado en el patrón de DanoninoApp: un `FloatingActionButton` redondeado (radio 18 dp) con icono `AppIcons.Add` que rota 45° al expandirse y muestra un scrim (`colorScheme.scrim` al 32 %) que cierra el menú al pulsarse.
- Los items se presentan en una `Column` alineada al final con `AnimatedVisibility` (`fadeIn`/`slideInVertically` y `fadeOut`/`slideOutVertically`), cada uno como `Surface` pill (`RoundedCornerShape(18.dp)`, `secondaryContainer`/`onSecondaryContainer` por defecto, elevación tonal y sombra) con `Row` de icono + etiqueta (`labelLarge`, `FontWeight.Medium`).
- `BackHandler(enabled = expanded)` cierra el menú con atrás; al pulsar un item se colapsa y ejecuta su `onClick`.
- Si `items` está vacío no se dibuja nada.
- Se usa en:
  - `DeviceListRoot`: actualizar, añadir dispositivos por IP, redes confiables.

## 2. Componentes

### 2.1 `KdeCard`

Archivo: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeCard.kt`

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

**Ejemplo**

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

Archivo: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/KdeTexts.kt`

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
fun KdeBodyMediumText(/* mismos parámetros que KdeText */)

@Composable
fun KdeTitleMediumText(/* mismos parámetros que KdeText */)
```

**Propósito y comportamiento**

- `KdeText` es el helper privado común. Las dos funciones públicas son envoltorios que
  fijan el estilo de `MaterialTheme.typography`:
  - `KdeBodyMediumText` → `bodyMedium`.
  - `KdeTitleMediumText` → `titleMedium`.
- Color por defecto: `MaterialTheme.colorScheme.onSurfaceVariant`.
- `modifier` se amplía siempre con `fillMaxWidth()`; si `onClick != null`, además se
  añade `clickable(onClick = onClick)`. Si es nulo, el texto no es clicable.
- `textAlign` por defecto `TextAlign.Start`; `maxLines` por defecto `Int.MAX_VALUE`;
  `fontSize` por defecto `TextUnit.Unspecified` (hereda el del estilo).
- El archivo tiene un preview privado `KdeTextsPreview` anotado con
  `@KdePortraitThemePreviews` que muestra las dos variantes dentro de `KdeTheme` y una
  `Column`.

**Ejemplo**

```kotlin
KdeBodyMediumText(
    text = stringResource(R.string.pairing_description),
    textAlign = TextAlign.Center,
)
```

---

### 2.3 `SectionHeader`

Archivo: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/components/SectionHeader.kt`

```kotlin
@Composable
fun SectionHeader(title: String)
```

**Propósito y comportamiento**

- Renderiza un `KdeTitleMediumText` con `color = MaterialTheme.colorScheme.onSurfaceVariant`
  y `Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)`.
- Preview privado `SectionHeaderPreview` con `@KdePortraitThemePreviews`.

**Ejemplo** (de `feature/devicelist/src/main/java/org/kde/kdeconnect/feature/devicelist/presentation/DeviceListRoot.kt`)

```kotlin
SectionHeader(title = stringResource(id = R.string.category_connected_devices))
```

---

### 2.4 `DeviceDisconnectedOverlay`

Archivo: `core/ui/src/main/java/org/kde/kdeconnect/core/ui/components/DeviceDisconnectedOverlay.kt`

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

**Ejemplo**

```kotlin
Scaffold(...) { padding ->
    // contenido
    DeviceDisconnectedOverlay(isReachable, Modifier.padding(padding))
}
```

---

### 2.5 `PluginDialogHost`

Archivo: `feature/pluginsettings/src/main/java/org/kde/kdeconnect/feature/pluginsettings/presentation/permission/PluginDialogHost.kt`. La firma y el comportamiento están en [plugins.md](plugins.md), sección 4.3. Lo usa `PluginPermissionDialog`, y `PluginDialogSheet` es la hoja que se ve.

---

### 2.6 Anotaciones de previews

Archivos: `core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/previews/KdePortraitThemePreviews.kt` y `KdeThemePreviews.kt`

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
  `KdeTheme(context = LocalContext.current)`. Se usan en `KdeTexts.kt`, `SectionHeader.kt`
  y en los `XRoot.kt` y `components/` de las features.

---

## 3. Preferencias

### 3.1 Componentes de preferencias

Archivos: `core/designsystem/components/preferences/`, uno por componente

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
  `onSurfaceVariant`), separación de 8 dp y un `TextField` a ancho completo
  (`singleLine` configurable). Confirmar (`R.string.ok`) invoca `onValueChange(text)` y
  cierra; cancelar (`R.string.cancel`) cierra sin cambios.

**Ejemplo**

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

### 3.2 De dónde sale el valor

Estos componentes no leen `SharedPreferences`: reciben el valor y avisan del cambio. El estado viene del `ViewModel` de la pantalla.

---

## 4. Modelos de dispositivo

No hay un modelo de interfaz compartido. Cada feature convierte `Device` en el suyo dentro de su capa `data`.

---

## 5. Composables de las features

Son `internal` y viven en `feature/<x>/presentation/components/`, uno por archivo. No forman parte del catálogo: si otra pantalla necesita uno, se sube a `core/ui` o a `core/designsystem`.

---

## 6. Patrones de diseño transversales

### Modifiers

- Convención general: `modifier: Modifier = Modifier` como primer parámetro opcional en
  componentes reutilizables (`KdeCard`, `KdeTopAppBar` no lo tiene, textos, preferencias,
  pantallas de plugins).
- Excepciones a tener en cuenta:
  - `KdeCard` añade siempre `fillMaxWidth().padding(4.dp).clickable(...)` al modifier
    recibido.
  - `KdeText` y sus variantes aplican siempre `fillMaxWidth()` y añaden `clickable` solo si
    hay `onClick`.
- Los componentes compuestos aceptan `modifier` y lo propagan al contenedor raíz
  (`Column`, `Canvas`, `LazyColumn`, `OutlinedCard`, etc.).

### Material3

- Toda la UI se basa en `androidx.compose.material3`: `MaterialTheme`, `Scaffold`,
  `TopAppBar`, `NavigationBar`, `NavigationBarItem`, `Card`, `OutlinedCard`, `Button`,
  `TextButton`, `OutlinedButton`, `IconButton`, `FloatingActionButton`, `TextField`,
  `AlertDialog`, `Switch`, `Checkbox`, `RadioButton`, `Slider`, `DropdownMenu`,
  `HorizontalDivider`. La estética y el FAB menu están inspirados en Material 3 Expressive
  (patrón similar a DanoninoApp).
- `KdeTopAppBar` requiere `@OptIn(ExperimentalMaterial3Api::class)`.
- `combinedClickable` en varias pantallas requiere `@OptIn(ExperimentalFoundationApi::class)`.
- Todos los iconos Compose se obtienen de `AppIcons` (`core/designsystem/src/main/java/org/kde/kdeconnect/core/designsystem/icons/AppIcons.kt`), que
  expone `ImageVector` de `MaterialIcons.Filled` de la librería
  `com.composables:icons-material-icons-cmp` + `com.composables:icons-material-icons-filled-cmp`
  (la misma librería de iconos usada en Jukskani). No se usa `androidx.compose.material.icons`.
  Solo permanecen como drawables los recursos exigidos por la plataforma (launcher,
  notificaciones, widget, shortcuts, overlay de accesibilidad) y el logo de marca de Override.

### Colores y tema

- Todos los componentes leen colores de `MaterialTheme.colorScheme` (`primary`,
  `onSurface`, `onSurfaceVariant`, `surface`, `error`, etc.), nunca colores fijos salvo
  excepciones justificadas.
- `KdeTheme` es la única fuente del esquema: modo claro/oscuro/negro, colores dinámicos
  en Android 12+ y fallback estático, y sincronización de la apariencia de las barras del
  sistema.
- Los previews deben envolver el contenido en `KdeTheme(context = LocalContext.current)`
  para obtener los colores correctos.

### Previews

- Se usan `@Preview`, `@PreviewLightDark` (`KdeCard`) y las anotaciones multipreview
  `@KdePortraitThemePreviews` / `@KdeThemePreviews`.
- Los previews suelen ser funciones privadas en el mismo archivo del componente.

### Accesibilidad

- Iconos decorativos usan `contentDescription = null` (por ejemplo `KdeCard`,
  `DeviceDisconnectedOverlay`, iconos de las pestañas y del menú del botón y controles de transporte en
  algunos casos).
- Los iconos accionables usan descripciones de recursos de cadena:
  `R.string.overflow_menu` en `KdeOverflowMenu`, `R.string.navigate_up` en
  `KdeTopAppBar`, y descripciones específicas en MPRIS, volumen, RunCommand y Presenter.
- Semántica de encabezado: `PreferenceCategory` y `LongSummaryPreferenceCategory` aplican
  `Modifier.semantics { heading() }`. En `KdeTopAppBar` la semántica de heading está
  comentada intencionadamente.
- `ZoomControls` de Presenter aplica `semantics { contentDescription = ... }` a los
  botones `−`/`+`.
- Los elementos clicables de fila completa (`PreferenceRow`, `SwitchPreferenceRow`,
  `KdeCard`, filas de listas) exponen la acción de clic sobre toda
  la superficie.

### Edge-to-edge e insets

- `ComposeActivity` habilita edge-to-edge con `enableEdgeToEdge()` y aplica `KdeTheme`.
- Las pantallas con `Scaffold` consumen los insets mediante el padding que provee el
  `Scaffold` (`Modifier.padding(padding)` / `padding(it)`) y, en el resto, el `PaddingValues` que les da su shell.
- `DeviceDisconnectedOverlay` se coloca dentro del `Scaffold` con `Modifier.padding(it)`
  para respetar barras y evitar cubrir la zona de sistema.
- `MainShell` tiene el único `Scaffold` del flujo principal. Cada pantalla recibe `PaddingValues` con el
  espacio de la barra superior y de la navegación, y lo aplica a su contenido.

### Recursos de cadena

- Las cadenas visibles se obtienen con `stringResource(R.string...)` en contexto
  composable o `context.getString(...)` / `stringArrayResource(...)` cuando se necesita
  fuera de composición (por ejemplo para claves de preferencias o arrays de opciones).
- Los componentes reutilizables reciben textos ya resueltos como `String` (`title`,
  `text`, `label`, `summary`) para no acoplarse a recursos concretos; los componentes de
  `DeviceDisconnectedOverlay`, `KdeTopAppBar`, `KdeOverflowMenu` y `PluginDialogHost` sí
  usan recursos propios del proyecto para textos fijos.
