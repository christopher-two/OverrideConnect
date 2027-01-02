# Documentación — Override Connect Android (UI 100% Jetpack Compose)

Esta carpeta reúne la documentación técnica del proyecto tras la migración completa de la UI de XML/Views a **Jetpack Compose**.

## Índice

| Documento | Contenido |
|---|---|
| [compose-architecture.md](compose-architecture.md) | Arquitectura general, navegación, estado, tema, actividades Compose, frontera XML/plataforma y reglas de mantenimiento. |
| [compose-components.md](compose-components.md) | Catálogo de todos los componentes Compose reutilizables: tema, top bar, menús, botones, textos, cards, diálogos, preferencias, overlays y componentes de plugins. |
| [screens-and-navigation.md](screens-and-navigation.md) | Rutas, pantallas, ViewModels, actividades independientes, flujos principales e intents/deep links. |
| [plugins.md](plugins.md) | Arquitectura de plugins, descubrimiento KSP, ciclo de vida, permisos, ajustes Compose e inventario completo de plugins. |
| [development.md](development.md) | Build, Gradle/AGP/Kotlin, dependencias, tests, lint, convenciones y guías para añadir pantallas/plugins/componentes. |
| [plans/refactorizacion-arquitectura.md](plans/refactorizacion-arquitectura.md) | Diagnóstico, estructura objetivo, patrón de una feature y etapas de la refactorización. |
| [decisions/](decisions) | Decisiones de arquitectura, sus motivos y excepciones. |

## Estado de la migración

- **UI de pantallas**: 100% Jetpack Compose (`@Composable`).
- **Navegación**: AndroidX Navigation 3 con tres pestañas (`Dispositivos`, `Ajustes`, `Acerca de`): barra flotante en pantallas estrechas y panel lateral en las anchas. Las acciones contextuales van en el menú del botón.
- **Iconografía**: todos los iconos Compose provienen de `com.composables:icons-material-icons-*` a través de `AppIcons` (`MaterialIcons.Filled`), la misma librería de iconos usada en Jukskani.
- **Sin** `Fragment`, `DialogFragment`, `PreferenceFragmentCompat`, `ViewBinding`, `setContentView(...)` ni layouts XML de pantallas.
- **Sin** `AndroidView` ni `View` personalizadas en las pantallas de la app: el teclado remoto y el digitizer también son Compose puro (`KeyCaptureField`, `DrawingPad`). La única vista de sistema fuera de pantalla es el `ImageView` superpuesto que usa `KdeConnectAccessibilityService` como cursor de accesibilidad (`TYPE_ACCESSIBILITY_OVERLAY`).
- **Dependencias eliminadas**: AppCompat, Material Components XML, Preference, RecyclerView, SwipeRefreshLayout, GridLayout, ConstraintLayout Compose sin uso y ViewBinding.
- **XML restante (solo lo no migrable / plataforma)**:
  - `res/layout/widget_remotecommandplugin.xml` y `res/layout/list_item_entry.xml`: `RemoteViews` del widget de comandos (Android no permite Compose en widgets).
  - `res/xml/*` y `res/xml-v34/*`: configuración de plataforma (`data_extraction_rules`, `fileprovider_paths`, `network_security_config`, `shortcuts`, `mouse_receiver_service`, configuración del widget) y XML del teclado IME (`remotekeyboardplugin_keyboard.xml`, `remotekeyboardplugin_method.xml`).
  - Recursos XML normales de Android: `AndroidManifest.xml`, strings/traducciones, estilos mínimos, colores, iconos vectoriales, adaptive icons y mipmaps.

## Verificación rápida

```bash
./gradlew testDebugUnitTest
./gradlew :assembleDebug
./gradlew :assembleRelease
./gradlew :lintDebug
```

La última verificación deja `UnusedResources: 0` en lint y todos los tests en verde.

## Licencia

GNU GPL v2 / GNU GPL v3 (ver `LICENSE`/`COPYING` y `LICENSES/`).
