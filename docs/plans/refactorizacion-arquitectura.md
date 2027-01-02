# Plan de refactorización de la arquitectura

Objetivo: que el código cumpla las guías de `RulesDevelop`. Primero en **un solo módulo Gradle**, con las fronteras marcadas por paquetes, y después en varios, con la arquitectura ya aprobada ([decisión 0002](../decisions/0002-modulos-de-gradle.md)).

## 1. Punto de partida

Medido en `src/main/java` antes de empezar:

| Regla | Estado |
|---|---|
| ViewModel por pantalla, sin repositorios | Solo 4 ViewModels; 3 dependen de `Application` y ninguno usa casos de uso |
| Dependencias inyectadas | 61 usos de `KdeConnect.getInstance()`, 17 de ellos en `ui/` |
| Un `Scaffold` por shell | 20 `Scaffold` |
| Formas desde tokens | 82 `RoundedCornerShape(...)` |
| Dispatchers inyectados | 15 usos directos de `Dispatchers` y 18 hilos creados a mano |
| Sin nombres cualificados inline | 47 |
| Un tipo por archivo | 25 archivos con varios tipos |
| Sin colores fijos ni imports wildcard | Se cumple |

El problema de fondo es la dirección de las dependencias: la red (`backends`) importa actividades de la interfaz y las pantallas leen directamente el núcleo. Por eso se corrigen primero las fronteras y después el estilo.

## 2. Estructura objetivo

Todo bajo `org.kde.kdeconnect`. `app` es el módulo raíz; `plugins` y cada carpeta de `core` y `feature` son módulos:

```text
app/                 composición: Application, toda la inyección, actividades y registro de pantallas
core/
  common/            dispatchers y utilidades transversales
  designsystem/      tema, tokens, formas, iconos y componentes base
  ui/                piezas compartidas que conocen la app
  connection/        contratos de conexión y enlaces LAN y Bluetooth
  device/            dispositivo, emparejamiento y contrato de plugin
  protocol/          paquetes, tipos de dispositivo y claves de los plugins
  network/           peticiones a internet
  picture/           imágenes
  testing/           dobles de prueba compartidos
  security/          claves y certificados
feature/
  navigation/        rutas, navegadores, controlador y wrappers
  <feature>/
    domain/          modelos, contratos y casos de uso, sin Android
    data/            implementaciones de los contratos
    presentation/    Root + Screen + Preview, ViewModel, State, Action, Event, components/
plugins/             protocolo de cada plugin, sin pantallas
```

Cada plugin con pantalla o lógica propia (multimedia, comandos, compartir, etc.) pasa a ser una feature.

Reglas de dependencia: `presentation → domain ← data`; `core` no importa `feature`; una feature no importa las capas internas de otra; solo `app` lo conoce todo. Si `core` necesita una decisión de una feature, `core` declara el contrato y la feature lo implementa.

## 3. Patrón de una feature

`feature/trustednetworks` es la referencia:

- El ViewModel recibe solo casos de uso, publica un `State` y recibe `Action`. Los efectos de un solo uso son `Event`.
- El caso de uso ejecuta su trabajo en `AppDispatchers.io`.
- La `Screen` recibe estado, `onAction` y `PaddingValues`. No crea `Scaffold`.
- Los tests usan fakes de los contratos de `domain`, no mocks estáticos.

## 4. Etapas

Cada etapa deja la app compilando, con los tests en verde y probada en un dispositivo.

| # | Etapa | Estado |
|---|---|---|
| 1 | Base (Koin, `AppDispatchers`, primeros tokens) y piloto: redes de confianza | Hecha y aprobada |
| 2 | Dispositivos por IP: misma forma que el piloto; `backends` ya no importa ninguna actividad de ajustes | Hecha y aprobada |
| 3 | Sistema visual: mover tema y componentes a `core/designsystem`, completar tokens, showcase | Hecha y aprobada |
| 4 | Núcleo: repositorio de dispositivos observable en lugar de `KdeConnect.getInstance()` y callbacks | Hecha y aprobada |
| 5 | Navegación: navegador, controlador y wrapper; pantallas secundarias como rutas; un `Scaffold` por shell; modo wide | Hecha y aprobada |
| 6 | Emparejamiento, dispositivo, lista de plugins, ajustes y acerca de | Hecha y aprobada |
| 7 | Plugins uno a uno, de menor a mayor: comandos, presentador, compartir, entrada remota, multimedia, y los ajustes de todos los plugins | Hecha y aprobada |
| 8 | Enlaces LAN y Bluetooth, SMS, SFTP: dispatchers inyectados y archivos por responsabilidad | Hecha y aprobada |
| 9 | Comprobaciones automáticas de las reglas y revisión final | Hecha y aprobada |
| 9b | Objetos globales del núcleo a Koin y peticiones a internet con Ktor | Hecha y aprobada |
| 10 | División en módulos Gradle y `build-logic`, con toda la inyección en la app | Hecha, pendiente de revisar |

La etapa 4 va antes de las pantallas grandes porque todas leen `Device` directamente.

## 5. Restos temporales

- `plugins/<x>` queda como capa de protocolo: recibe y envía paquetes y no importa ninguna feature.
- `ClipboardFloatingActivity` sigue en su plugin porque no tiene interfaz: solo lee el portapapeles y se cierra.
- `core/device` ejecuta las acciones sin pantalla de los plugins (`PluginToolRunner`), y `feature/pluginsettings` muestra los diálogos de permisos. La app los conecta con la pantalla del dispositivo.
- `DeviceRepository` entrega `Device`, que es mutable y depende de Android. Las features lo convierten en modelos inmutables en su capa `data`.

Quedan para decidir:

- `NotificationsPlugin` (unas 600 líneas) y `RemoteKeyboardPlugin` (unas 500) siguen siendo los archivos más largos.
- `KdeConnectAccessibilityService` está en el módulo `plugins`, pero fuera de su paquete, porque cambiarle el nombre lo desactivaría en los teléfonos que ya lo usan.

Fallos que ya estaban antes de la refactorización, vistos al probar en el emulador y ya corregidos:

- La pantalla de un dispositivo sin emparejar se quedaba en «fuera de alcance» si el equipo desaparecía más de un segundo y volvía. Ahora sigue al `Device` que lo sustituye (`DeviceRepository.observeDevice`), igual que la lista de plugins y sus ajustes.
- No se podía recibir un archivo si en Descargas había otro con el mismo nombre creado por otra app, porque Android no deja verlo. Ahora, si no se puede crear, se prueba con el número siguiente (`FileNames.createFile`).

Fallos que ya venían de KDE Connect, vistos al fijar el comportamiento. Solo afectan a SFTP en Android 10 o anterior y no se han corregido:

- Subir un archivo que ya existe puede crear otro con un nombre parecido en lugar de reemplazarlo, porque siempre se pide a Android uno nuevo.
- Si se comparten `DCIM` y `DCIM2`, la segunda se toma por una carpeta de dentro de la primera y no se puede abrir, porque solo se compara el principio de la dirección.
