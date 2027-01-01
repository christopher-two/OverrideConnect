# 0001. Arquitectura por paquetes y Koin

Fecha: 2026-12-31. Estado: aceptada.

## Decisiones

**Un solo módulo Gradle por ahora.** Las fronteras `app`, `core` y `feature` son paquetes. Permite corregir las dependencias sin cambiar el build a la vez.

**Koin 4.2.2 para la inyección.** El código resolvía sus dependencias con singletons globales, lo que impedía sustituirlas en los tests. Koin se inicia en `KdeConnect.onCreate()`, antes que cualquier servicio. Cada feature declara su módulo y `app/di/AppModules.kt` solo los reúne.

**Términos.** `State` para el estado, `Action` para las entradas del usuario y `Event` para los efectos de un solo uso. No se usan `UiState`, `Intent` ni `Effect` en código nuevo.

**Contratos en `core` cuando los consume `core`.** `NetworkTrustPolicy` vive en `core/connection` porque la red necesita saber si la red actual es de confianza. La implementa la feature de redes de confianza. `CustomDeviceHosts` sigue el mismo criterio para los dispositivos por IP.

**Un solo repositorio de dispositivos.** `DeviceRepository` sustituye a `KdeConnect.getInstance()` y a sus callbacks con clave. Vive en `core/device` porque lo usan la red, los servicios y casi todas las features.

**Dos niveles de navegación.** `RouteApp` llena la ventana y `RouteMain` vive en el shell, con una pila por pestaña. Los navegadores son clases sin Compose y las pantallas reciben callbacks. Cada pantalla declara su barra superior con `ScreenChromeEffect`, y solo el shell la dibuja.

**La navegación se guarda en la actividad.** `NavigationStateSaver` la escribe como JSON en `onSaveInstanceState`, porque los navegadores viven fuera de la composición.

**SharedPreferences se mantiene.** Migrar a DataStore cambiaría el formato guardado de todos los usuarios y no es necesario para separar las capas. Queda detrás de los repositorios, así que se puede cambiar más adelante.

**Las features no ejecutan plugins.** La pantalla del dispositivo solo conoce el identificador de la herramienta. `app` decide si abre una ruta o si ejecuta una acción del plugin.

**Los plugins son la capa de protocolo.** `plugins/<x>` traduce paquetes y no importa features. La capa `data` de cada feature lo adapta a sus contratos de `domain`.

**Los enlaces y el dispositivo son de `core`.** `core/connection` abre las conexiones y `core/device` tiene `Device`, el emparejamiento, el protocolo y el contrato de plugin. Ninguno importa `plugins`, `feature` ni `app`: las notificaciones entran por contratos (`PairingNotifier`) que implementa `app`.

**Un dispatcher propio para las conexiones.** `AppDispatchers.connections` es una vista de `Dispatchers.IO` con su propio límite. Cada conexión espera datos bloqueando un hilo mientras dura, y en `io` dejaría sin hilos al resto de la app.

**Nada accede al servicio.** `BackgroundService` no publica su instancia. Quien quiere buscar dispositivos usa `DeviceConnections`, y la notificación sigue los cambios de los dispositivos y del ajuste.

**Los ajustes de los plugins son una sola feature.** `feature/pluginsettings` describe cada ajuste como dato (`SwitchSetting`, `NumberSetting`, `TextSetting`) y los dibuja todos igual. Solo tienen pantalla propia los que no son una lista de ajustes. Las claves guardadas no cambian.

**Alias para los nombres antiguos.** Las actividades que otras apps o los accesos directos llaman por su nombre (`MainActivity`, `SendFileActivity`, `RunCommandUrlActivity`, `SendKeystrokesToHostActivity`) conservan el anterior con un `activity-alias`.

**Las preferencias se observan en `data`.** `SharedPreferences.observeKeys` las convierte en `Flow`. Ni los ViewModels ni las pantallas registran listeners.

**Un contrato para abrir pantallas.** Los plugins y los servicios piden sus intents a `AppScreens`, de `core/navigation`. Lo implementa `app`, así que ninguno importa una actividad.

**Las reglas se comprueban con tests.** Los de `architecture` leen el código fuente con JUnit, sin añadir Detekt ni otra dependencia, y se ejecutan en la CI con los demás. Cada excepción se escribe en el test con su motivo, y uno que ya no hace falta también falla.

**Ningún objeto global guarda estado.** Las claves, el certificado, los sockets cifrados, los equipos emparejados, las estadísticas, `PluginFactory` y `AppForeground` son clases que crea Koin una vez. Un `object` solo agrupa constantes o funciones sin memoria.

**El certificado es la única fuente de la confianza.** `TlsSockets` compara en cada conexión el certificado guardado del otro equipo con el que usó la vez anterior. Así nadie tiene que avisarle al emparejar o desemparejar, y `TrustedDevices` no depende de él.

**Ktor para las peticiones a internet.** `core/network` es lo único que lo conoce: el resto usa el contrato `HttpClient`. El motor es OkHttp, que ya venía con Coil, y los tests lo cambian por `MockEngine`.

**Ktor no abre los enlaces con los equipos.** El protocolo de KDE Connect usa sockets TLS propios, con certificados que no firma ninguna autoridad, y el equipo que conecta hace de servidor TLS. Coil también conserva su cliente, porque gestiona su caché de imágenes.

## Excepciones

Las que se pueden comprobar están también en los tests de `architecture`.

| Regla | Alcance | Motivo |
|---|---|---|
| Un `Scaffold` por shell | `PlayerScreen`, `FindMyPhoneScreen`, `StandaloneShell` y `ShowcaseActivity` | El reproductor llena la ventana con su propio tema. La pantalla que suena va sola sobre el bloqueo. `StandaloneShell` es el shell de las actividades que se abren desde otras apps. `ShowcaseActivity` es el catálogo de componentes, solo en debug |
| Toda I/O en `AppDispatchers.io` | `NetworkTrustPolicy` | Contrato síncrono: la red lo consulta dentro de bloques `synchronized`. Solo lee preferencias ya cargadas en memoria y el estado del Wi-Fi |
| Todo caso de uso suspende | `GetLastDeviceUseCase`, `GetLaunchTargetUseCase`, `GetPermissionDialogUseCase` | Deciden qué se ve primero con datos que ya están en memoria. Con una espera se vería otra cosa antes |
| ViewModel por pantalla | `EasterEggScreen` | No tiene datos ni acciones, solo un adorno |
| Dependencias por constructor | `BroadcastReceiver`, servicios y plugins | Los crea Android o `PluginFactory`: usan `KoinComponent` o `by inject()` |
| Formas desde tokens | `PlayerButtonRow`, `TransportButton`, `LyricsCard` y `VideoStage` | Su radio se anima entre dos valores, así que no puede salir de un token |
| Dispatchers inyectados | `Handler` del hilo principal en algunos plugins | Android exige ese hilo para sus vistas, sesiones multimedia y avisos. No hacen E/S |
| Dependencias inyectadas | `KdeConnectAccessibilityService` y `RemoteKeyboardService` | Los crea Android y publican su instancia mientras están activos: sus plugins necesitan justo esa |
| Dependencias solo en el `Root` | `KdeConnectApp` y `PluginPermissionDialog` | El primero es el `Root` de toda la app. El segundo, el de un diálogo que no tiene pantalla |
| Un ViewModel solo recibe casos de uso | `PresenterViewModel` e `IdentifyViewModel` | El primero recibe el reloj de Kotlin para poder probarlo. El segundo, los datos con los que se abrió |
| Todo archivo en `app`, `core`, `feature` o `plugins` | `KdeConnectAccessibilityService` | Android guarda con ese nombre que está activado. Al moverlo se desactivaría |
| Un tipo por archivo | `LyricsPeek` | `PeekLine` es privado del componente |

## Coste

Los archivos movidos dejan de coincidir con los de KDE Connect, así que traer cambios de `upstream` a esas zonas requerirá adaptarlos a mano.
