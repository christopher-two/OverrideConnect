# 0002. Módulos de Gradle e inyección solo en la app

Fecha: 2027-01-01. Estado: aceptada. Sustituye dos puntos de la [decisión 0001](0001-arquitectura-por-paquetes-y-koin.md): el módulo único y que cada feature declare su módulo de Koin.

## Decisiones

**Los paquetes pasan a ser módulos.** `core/*`, `plugins` y `feature/*` son bibliotecas de Android con el mismo nombre que su paquete. La app es el módulo raíz, en `src/`.

**Toda la inyección está en la app.** Koin solo es una dependencia del módulo raíz, y sus definiciones están en `src/main/java/org/kde/kdeconnect/app/di`. La app es la única que conoce todos los módulos y los conecta. Los demás reciben lo que necesitan:

| Quién | Cómo lo recibe |
|---|---|
| Clases y plugins | Por su constructor |
| Pantallas | Su ViewModel llega por parámetro desde el registro de rutas o la actividad |
| Pantallas con varios ViewModels (reproductor, acerca de, entrada remota y ajustes de plugins) | Un contrato de la feature, como `PlayerViewModels`, que implementa `app/di/viewmodels` |
| Servicios, receptores y actividades de `plugins`, que crea Android | El contrato `PluginDependencies`, que entrega la clase `Application` |

Las carpetas de `app/di` siguen las del proyecto: `core`, `plugins`, `feature` (un archivo por feature), `shell` (lo de la propia app) y `viewmodels`. `AppModules.kt` los junta.

Otra app, por ejemplo una con Kotlin Multiplatform, solo tendría que escribir su propia composición.

**Quién depende de quién.**

```text
app ──> feature/* ──> plugins ──> core/*
            └──────> feature/navigation
```

- `core` solo depende de `core`, y sin ciclos.
- `plugins` solo depende de `core`.
- Una feature no depende de otra, salvo de `feature/navigation`.

**En la app solo queda lo que une módulos o lo que Android abre.** Inyección, arranque, registro de pantallas, servicio en segundo plano y entradas desde fuera. La lógica va en el módulo al que pertenece, aunque solo la use la app: recordar el último dispositivo está en `core/device`, y los diálogos de permisos, en `feature/pluginsettings`.

**Las actividades que usan Koin están en la app.** Las que se abren desde fuera (compartir, enviar archivos, enlaces de comandos, configurar el widget, enviar teclas y encontrar mi teléfono) están en `app/entry`. Los nombres antiguos siguen funcionando con sus alias.

**Los plugins son un solo módulo.** KSP genera una única lista de plugins, y varios comparten código (multimedia, teclado, notificaciones). Separarlos obligaría a unir las listas a mano.

**La configuración común está en `build-logic`.** Cada plugin de convención hace una cosa. Las versiones, también las del SDK, están en el catálogo. Cada módulo escribe todas sus dependencias.

**Cada módulo tiene sus textos.** Un texto está en el módulo que lo usa o, si lo usan varios, en el común del que dependen. Las traducciones siguen siendo un solo catálogo: `StaticMessages.sh` lo junta y lo reparte.

**El manifiesto sigue siendo uno.** Está en la app, con todos los permisos y componentes a la vista.

**Los dobles de prueba compartidos están en `core/testing`.** Solo lo usan las pruebas.

## Excepciones

| Regla | Alcance | Motivo |
|---|---|---|
| El código está en el paquete de su módulo | `KdeConnectAccessibilityService`, en `plugins` | Android guarda con ese nombre que está activado |

## Coste

- Lo que usa otro módulo ya no puede ser `internal`.
- El código que usa un texto de otro módulo importa su `R` con un alias, como `CommonR`.
