<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="132" alt="Override Connect logo" />
</p>

<h1 align="center">Override Connect</h1>

<p align="center">
  <strong>Un rework visual completo de KDE Connect inspirado en Material 3 Expressive.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Dise%C3%B1o-Material%203%20Expressive-111111?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material 3 Expressive" />
  <img src="https://img.shields.io/badge/Navegaci%C3%B3n-Navigation%203-0F9D58?style=for-the-badge&logo=android&logoColor=white" alt="Navigation 3" />
  <img src="https://img.shields.io/badge/Licencia-GPL%20v2%20%2F%20v3-3DA639?style=for-the-badge&logo=gnu&logoColor=white" alt="GPL v2 / v3" />
</p>

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/featureGraphic.png" width="760" alt="Override Connect banner" />
</p>

---

## ✨ Visión del proyecto

> [!IMPORTANT]
> **Override Connect** es una versión de **KDE Connect** centrada en una mejora visual profunda. El objetivo es darle a la aplicación un **rework visual completo** con una interfaz moderna, expresiva y coherente, inspirada en **Material 3 Expressive**.

No se trata solo de cambiar el tema o los iconos: la experiencia completa se está repensando con **Jetpack Compose**, movimiento, jerarquía tipográfica, formas, color y layouts adaptativos. La base funcional de KDE Connect se mantiene para conservar la compatibilidad con el protocolo, los plugins y los dispositivos ya emparejados.

## 🎨 Enfoque del rework visual

| Principio | Cómo se aplica en Override Connect |
|---|---|
| 🧩 **UI 100% Compose** | Pantallas, ajustes, plugins, diálogos y preferencias construidos con Jetpack Compose y Material 3. |
| 🎨 **Material 3 Expressive** | Tema claro, oscuro, negro y colores dinámicos; superficies redondeadas, tipografía jerárquica y transiciones con intención. |
| 🔄 **Movimiento y navegación** | AndroidX Navigation 3 con transiciones verticales suaves, **bottom navigation** (Dispositivos, Preferencias y Acerca de) y **FAB menu** contextual para acciones. |
| 🎛️ **Acciones rápidas** | Menú flotante tipo Material 3 Expressive inspirado en DanoninoApp: FAB que despliega acciones con scrim, iconos y etiquetas. |
| 🎨 **Iconografía unificada** | Todos los iconos Compose usan `com.composables:icons-material-icons-*` (la misma librería de iconos que Jukskani) a través de `AppIcons`. |
| 📱 **Layouts adaptativos** | Experiencia pensada para teléfono, tablet y pantallas grandes; la bottom bar se oculta en pantallas de detalle y el FAB se adapta al contenido. |
| 🏷️ **Identidad Override Connect** | Nuevo nombre visible, iconos de lanzador/notificación, banner, widget y pantalla Acerca de con el logo de Override. |
| 🔌 **Compatibilidad KDE Connect** | Se conservan el protocolo, la arquitectura de plugins y los identificadores internos necesarios para no romper actualizaciones ni conexiones. |

> [!NOTE]
> El rework visual es un proceso continuo: la app ya funciona sobre una base Compose + Navigation 3 y se sigue refinando la experiencia inspirada en Material 3 Expressive.

## 🚀 Funcionalidades

| | Funcionalidad | Descripción |
|---|---|---|
| 📋 | **Portapapeles compartido** | Copia y pega entre tu teléfono, tu ordenador y otros dispositivos. |
| 🔔 | **Sincronización de notificaciones** | Lee y responde notificaciones de Android desde el escritorio. |
| 📁 | **Envío de archivos y URLs** | Comparte archivos o enlaces al instante entre dispositivos. |
| 🎵 | **Control multimedia remoto** | Usa el teléfono como mando de reproductores Linux. |
| 🖱️ | **Touchpad y teclado virtual** | Controla el cursor y escribe desde la pantalla del teléfono. |
| 💬 | **SMS, contactos y telefonía** | Integración con mensajes, contactos y llamadas del dispositivo. |
| 📷 | **Funciones de dispositivo** | Encontrar el teléfono, linterna, cámara remota y más. |
| 🔐 | **Conexión local cifrada** | Todo funciona por la red Wi-Fi local con cifrado TLS de extremo a extremo. |

## 📱 Vista previa

| Panel de dispositivo | Entrada remota | Ajustes de plugins |
|:---:|:---:|:---:|
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_en-US.png" width="220" alt="Pantalla de dispositivo" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_en-US.png" width="220" alt="Entrada remota" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_en-US.png" width="220" alt="Ajustes de plugins" /> |

## 🧱 Stack y arquitectura

| Área | Implementación |
|---|---|
| **UI** | Jetpack Compose + Material 3, componentes reutilizables y previews multipantalla. |
| **Navegación** | AndroidX Navigation 3 con destinos tipados (`NavKey`), `NavBackStack` y decoradores de estado/ViewModel. |
| **Tema** | `KdeTheme` con modos claro, oscuro, negro y colores dinámicos; estilos mínimos en XML. |
| **Arquitectura** | Módulos de Gradle (`core`, `plugins` y uno por función) que conecta la app con Koin. Actividad principal única, ViewModels con `StateFlow`, callbacks de dispositivo/plugins y servicio en segundo plano. |
| **Plataforma** | Kotlin, corrutinas, Gradle 9.9.4, AGP 9.5.3, `compileSdk` 37.1, `targetSdk` 37 y `minSdk` 24. |
| **Widgets** | `RemoteViews` mínimo para el widget de comandos; el resto de la UI es Compose. |

## 📚 Documentación

La documentación técnica del proyecto está en [`docs/`](docs/README.md):

| Documento | Contenido |
|---|---|
| [Arquitectura](docs/compose-architecture.md) | Capas, navegación, estado, tema, actividades Compose y frontera XML/plataforma. |
| [Componentes Compose](docs/compose-components.md) | Catálogo de componentes reutilizables y patrones de UI. |
| [Pantallas y navegación](docs/screens-and-navigation.md) | Rutas, pantallas, ViewModels, actividades e intents. |
| [Plugins](docs/plugins.md) | Arquitectura de plugins, descubrimiento KSP, permisos y ajustes Compose. |
| [Desarrollo](docs/development.md) | Build, tests, lint, dependencias y guías de contribución. |

## 🛠️ Compilar y probar

```bash
./gradlew testDebugUnitTest
./gradlew :assembleDebug
./gradlew :assembleRelease
./gradlew :lintDebug
```

El APK de debug se genera en `build/outputs/apk/debug/override-connect-debug.apk`.

## 🤝 Contribuir

Los issues y pull requests son bienvenidos en el repositorio del proyecto:
[github.com/christopher-two/OverrideConnect](https://github.com/christopher-two/OverrideConnect).

## 📄 Licencia

[GNU GPL v2](https://www.gnu.org/licenses/gpl-2.0.html) y [GNU GPL v3](https://www.gnu.org/licenses/gpl-3.0.html). Consulta [`COPYING`](COPYING) y [`LICENSES/`](LICENSES/) para los textos completos.

Override Connect parte de KDE Connect y conserva los avisos de copyright, licencia y créditos del código original.
