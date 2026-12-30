# Guía de desarrollo, build, testing y mantenimiento

Esta guía documenta el estado real del proyecto **Override Connect Android** tras la migración de la UI a **Jetpack Compose** y la navegación a **AndroidX Navigation 3**, y la limpieza de recursos/dependencias XML. Todas las versiones, tareas y rutas citadas proceden de `build.gradle.kts`, `gradle/libs.versions.toml`, `settings.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties` y del código fuente del repositorio.

> Contexto de la migración: las pantallas de la app son `@Composable`; no quedan `Fragment`, `DialogFragment`, `PreferenceFragmentCompat`, `ViewBinding`, `setContentView(...)` ni layouts XML de pantallas. Los únicos layouts XML que permanecen son los de `RemoteViews` del widget de comandos. El detalle de componentes y arquitectura está en `docs/compose-components.md` y en el resto de documentos de `docs/`.

---

## 1. Requisitos y versiones

### 1.1 Toolchain, SDK y versiones del proyecto

| Elemento | Versión / valor real | Fuente |
|---|---|---|
| Gradle Wrapper | **9.9.3** (`gradle-9.9.3-bin.zip`) | `gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin (AGP) | **9.5.3** | `gradle/libs.versions.toml` (`androidGradlePlugin`) |
| Kotlin | **2.5.0** | `gradle/libs.versions.toml` (`kotlin`) |
| Plugin Compose Compiler | **2.5.0** (misma versión que Kotlin) | `gradle/libs.versions.toml` (`compose-compiler`) |
| Plugin Kotlin Serialization | **2.5.0** (misma versión que Kotlin) | `gradle/libs.versions.toml` (`kotlin-serialization`) |
| KSP | Plugin **2.3.14**; procesador `classindexksp` **1.2** | `gradle/libs.versions.toml` (`kspPlugin`, `classindexksp`) |
| JVM del daemon Gradle | Toolchain **25** (`toolchainVersion=25`) con URLs de descarga automática (Foojay) | `gradle/gradle-daemon-jvm.properties` |
| JDK en CI | OpenJDK **21** instalado en la imagen | `.gitlab-ci.yml` |
| `compileSdk` | **37** | `build.gradle.kts` |
| `targetSdk` | **37** | `build.gradle.kts` |
| `minSdk` | **23** | `build.gradle.kts` |
| Java source/target | **11** | `build.gradle.kts` (`compileOptions`) |
| Kotlin `jvmTarget` | **11** (`JvmTarget.JVM_11`) | `build.gradle.kts` |
| Core library desugaring | Activado (`isCoreLibraryDesugaringEnabled = true`) con `com.android.tools:desugar_jdk_libs_nio:2.1.5` | `build.gradle.kts`, `libs.versions.toml` |
| `namespace` / `applicationId` | `org.kde.kdeconnect_tp` | `build.gradle.kts` |
| `versionCode` / `versionName` | `13708` / `1.37.8` | `build.gradle.kts` |
| Android SDK Build Tools | Sin versión fijada explícitamente; la usada por AGP 9.5.3 | `build.gradle.kts` |
| Android SDK Tools en CI | `15859902` (command line tools) sobre Ubuntu 26.04 | `.gitlab-ci.yml` |

Notas:

- El daemon de Gradle está configurado con **toolchain 25** en `gradle/gradle-daemon-jvm.properties`. El CI instala OpenJDK 21 y ejecuta el wrapper con `--no-daemon`; el wrapper puede autoprovisionar la toolchain configurada mediante las URLs declaradas. El código fuente se compila con **Java/Kotlin 11**.
- Para compilar localmente se necesita un Android SDK que incluya la plataforma **API 37** y las herramientas de build que requiera AGP 9.5.3. No hay `buildToolsVersion` explícita.
- El desugaring de librerías del JDK (`desugar_jdk_libs_nio`) es necesario por el uso de APIs `java.nio.file` de Apache SSHD con `minSdk < 26`; hay instrumentación ASM adicional para evitar un crash conocido (ver [§3.5](#35-instrumentación-asm-de-apache-sshd)).

### 1.2 Propiedades de Gradle

Contenido real de `gradle.properties`:

| Propiedad | Valor | Efecto |
|---|---|---|
| `android.enableJetifier` | `false` | No se transforman librerías antiguas a AndroidX |
| `android.useAndroidX` | `true` | AndroidX activado |
| `org.gradle.jvmargs` | `-Xmx4096m` | Heap máximo de 4 GiB para el daemon |
| `org.gradle.caching` | `true` | Caché de build activada |
| `org.gradle.parallel` | `true` | Ejecución paralela de tareas |
| `org.gradle.configuration-cache` | Comentada | **Desactivada intencionalmente**: el comentario indica que el license report no permite habilitarla |
| `org.gradle.tooling.parallel` | `true` | Sync paralelo para Gradle 9.4+ |

### 1.3 Repositorios

`settings.gradle.kts` declara `google()`, `mavenCentral()` y `jitpack.io` tanto para `pluginManagement` como para `dependencyResolutionManagement` (`RepositoriesMode.FAIL_ON_PROJECT_REPOS`). El bloque `buildscript` añade `org.ow2.asm:asm-util:9.6` al classpath de build (necesario para el código de instrumentación ASM del build script).

### 1.4 ¿Por qué `minSdk = 23`?

El proyecto fija `minSdk = 23` en `build.gradle.kts` (con el comentario `// https://apilevels.com/`). El commit `f1928c25` (*"Bump deps to latest version and minSdk to 23"*) justifica el cambio con el mensaje **"Latest AndroidX libraries require SDK 23."**

En el stack actual, varias dependencias AndroidX declaran `minSdkVersion=23` en sus AAR (por ejemplo `activity-compose:1.13.0`, `core-ktx:1.19.1`, `media:1.8.0` y `ui-tooling-preview:1.12.1`). **AndroidX Navigation 3 1.1.7** (`navigation3-runtime`, `navigation3-ui` y `lifecycle-viewmodel-navigation3`) soporta `minSdk 23`; por eso el proyecto fija la versión `navigation3 = "1.1.7"` y no actualiza a la rama 1.2.x, que exige `minSdk 24`. El resto del stack AndroidX (Lifecycle 2.11.1, Activity Compose 1.13.0, etc.) marca el mínimo efectivo en 23. No se debe bajar `minSdk` por debajo de 23 sin revisar el manifiesto fusionado y los requisitos de todas las dependencias AndroidX; si una actualización futura (por ejemplo, adoptar Navigation 3 1.2.x) sube el mínimo, el manifest merger fallará y habrá que actualizar `minSdk` en consecuencia.

---

## 2. Dependencias actuales

Las versiones se declaran en `gradle/libs.versions.toml` y se consumen con `libs.*` en `build.gradle.kts`.

### 2.1 Compose y AndroidX

| Dependencia | Versión | Uso / notas |
|---|---|---|
| `androidx.compose.material3:material3` | **1.4.0** | Tema Material3, `Scaffold`, `AlertDialog`, preferencias, etc. |
| `com.composables:icons-material-icons-cmp` | **2.2.1** | Iconos Material para Compose Multiplatform (misma librería que Jukskani) |
| `com.composables:icons-material-icons-filled-cmp` | **2.2.1** | Variante Filled de los iconos Material; se usa a través de `AppIcons` |
| `androidx.compose.ui:ui-tooling-preview` | **1.12.1** | Soporte de `@Preview` |
| `androidx.compose.ui:ui-tooling` | **1.12.1** | Solo `debugImplementation` |
| `androidx.activity:activity-compose` | **1.13.0** | `ComponentActivity`, `setContent`, `enableEdgeToEdge`, `rememberLauncherForActivityResult` |
| `androidx.lifecycle:lifecycle-runtime-compose` | **2.11.1** | `collectAsStateWithLifecycle`, `LifecycleEventEffect` |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | **2.11.1** | `viewModel()` en composables |
| `androidx.lifecycle:lifecycle-viewmodel-ktx` | **2.11.1** | `ViewModel` / `AndroidViewModel` |
| `androidx.lifecycle:lifecycle-livedata-ktx` | **2.11.1** | Restos de LiveData existentes en el código |
| `androidx.lifecycle:lifecycle-process` | **2.11.1** | `ProcessLifecycleOwner` |
| `androidx.navigation3:navigation3-runtime` | **1.1.7** | `NavKey`, `NavBackStack`, `rememberNavBackStack`, `entryProvider`, `entry` (`MainRoutes`, `KdeConnectApp`) |
| `androidx.navigation3:navigation3-ui` | **1.1.7** | `NavDisplay` (`KdeConnectApp`) |
| `androidx.lifecycle:lifecycle-viewmodel-navigation3` | **2.11.1** (`lifecycle`) | `rememberViewModelStoreNavEntryDecorator` (ViewModel scopeado por entry en `NavDisplay`) |
| `androidx.core:core-ktx` | **1.19.1** | `ContextCompat`, `WindowCompat`, extensiones `edit {}` |
| `androidx.documentfile:documentfile` | **1.1.0** | Acceso a árboles SAF (`OpenDocumentTree`) |
| `androidx.media:media` | **1.8.0** | `MediaSessionCompat` / reproducción |

No se usa BOM de Compose: las versiones están fijadas explícitamente en el catálogo. Navigation 3 se fija en **1.1.7** porque la rama **1.2.x exige `minSdk 24`** y el proyecto mantiene `minSdk 23`. La dependencia `lifecycle-viewmodel-navigation3` comparte la versión `lifecycle` (**2.11.1**).

### 2.2 Imágenes, red, SSH, seguridad y ficheros

| Dependencia | Versión | Uso / notas |
|---|---|---|
| `io.coil-kt.coil3:coil-core` | **3.6.3** | Carga y caché de carátulas |
| `io.coil-kt.coil3:coil-network-okhttp` | **3.6.3** | Backend de red de Coil |
| `org.apache.sshd:sshd-core` | **2.20.1** | Servidor SFTP/SCP |
| `org.apache.sshd:sshd-sftp` | **2.20.1** | Subsistema SFTP |
| `org.apache.sshd:sshd-scp` | **2.20.1** | Subsistema SCP |
| `org.apache.sshd:sshd-mina` | **2.20.1** | Transporte MINA para SSHD |
| `org.apache.mina:mina-core` | **2.2.10** | Dependencia de transporte de SSHD |
| `org.bouncycastle:bcpkix-jdk18on` | **1.87** | Generación de certificados SSL |
| `org.slf4j:slf4j-api` | **2.0.20** | API de logging |
| `com.gitlab.mvysny.slf4j:slf4j-handroid` | **2.0.20** | Backend de logging para Android |
| `com.univocity:univocity-parsers` | **2.9.1** | Parseo CSV/TSV (exportaciones/contactos) |

### 2.3 SMS/MMS y utilidades

| Dependencia | Versión | Uso / notas |
|---|---|---|
| `org.kde.invent.sredman:android-smsmms` | **`kdeconnect-1-21-0`** | Dependencia externa `android-smsmms` para SMS/MMS (comentario en `build.gradle.kts`) |
| `com.klinkerapps:logger` | **1.0.3** | Logging de la librería SMS/MMS |

> ProGuard/R8 mantiene `com.google.android.mms.**` porque la librería SMS/MMS usa casts y reflexión; R8 rompe `PduPersister` y provocaría un crash en `SMSPlugin.onCreate()`.

### 2.4 Kotlin, asincronía y device controls

| Dependencia | Versión | Uso / notas |
|---|---|---|
| `org.jetbrains.kotlinx:kotlinx-coroutines-core` | **1.11.0** | Corrutinas |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | **1.11.0** | `Dispatchers.Main` en Android |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | **1.13.0** | Serialización JSON (sustituye a `org.json` en partes del proyecto) |
| `org.reactivestreams:reactive-streams` | **1.0.4** | Device controls (`ControlsProviderService`) |
| `io.reactivex.rxjava2:rxjava` | **2.2.21** | Device controls |

Plugins de Gradle activos: `android-application` (AGP 9.5.3), `ksp` (2.3.14), `dependencyLicenseReport` (3.1.6), `compose-compiler` (Kotlin 2.5.0) y `kotlin-serialization` (Kotlin 2.5.0).

### 2.5 Descubrimiento de plugins con KSP

- Se aplica el plugin `com.google.devtools.ksp` y la dependencia `ksp(libs.classindexksp)` (`classindexksp:1.2`).
- `build.gradle.kts` configura:

  ```kotlin
  ksp {
      arg("com.albertvaka.classindexksp.annotations",
          "org.kde.kdeconnect.plugins.PluginFactory.LoadablePlugin")
  }
  ```

- Los plugins se anotan con `@PluginFactory.LoadablePlugin` (o `@LoadablePlugin`) y `PluginFactory` los descubre vía la clase generada `com.albertvaka.classindexksp.LoadablePlugin`. Si añades un plugin nuevo, la anotación es obligatoria para que aparezca en `PluginFactory`.

### 2.6 Dependencias de testing

| Dependencia | Versión | Notas |
|---|---|---|
| `junit:junit` | **4.13.2** | Runner/tests unitarios |
| `io.mockk:mockk` | **1.14.13** | Mocks, `mockkStatic`, `mockkObject`, `relaxed` |
| `org.robolectric:robolectric` | **4.18.1** | Framework Android en JVM; se excluye `org.robolectric:nativeruntime-dist-compat` |
| `androidx.test.ext:junit` | **1.3.0** | `AndroidJUnit4` (usado en `RemoteKeyboardIMEPluginTest`) |
| `org.skyscreamer:jsonassert` | **1.5.3** | Declarada en `testImplementation`; actualmente no hay referencias en `src/test` |
| `org.slf4j:slf4j-simple` | **2.0.20** | Backend de logging en tests; el comentario del build indica no usar el backend Android en tests |

No hay dependencias de `androidTest` ni código de instrumentación en el repositorio (`src/androidTest` no existe).

### 2.7 Dependencias y features eliminadas en la migración

Eliminadas de `gradle/libs.versions.toml` y `build.gradle.kts`:

| Elemento eliminado | Versión anterior | Motivo |
|---|---|---|
| `androidx.appcompat:appcompat` | 1.8.0 | Sustituido por `ComponentActivity` + Compose + tema de plataforma |
| `com.google.android.material:material` | 1.14.0 | Sustituido por Material3 Compose |
| `androidx.preference:preference-ktx` | 1.2.1 | Sustituido por preferencias Compose (`ui/compose/preferences/`) y `SharedPreferences` |
| `androidx.recyclerview:recyclerview` | 1.4.0 | Sustituido por `LazyColumn`/`LazyRow` |
| `androidx.swiperefreshlayout:swiperefreshlayout` | 1.2.0 | Sustituido por estado de refresco en Compose |
| `androidx.gridlayout:gridlayout` | 1.1.0 | Sustituido por layouts Compose |
| `androidx.constraintlayout:constraintlayout-compose` | 1.1.2 | Sin uso tras la migración |
| `buildFeatures.viewBinding = true` | — | Eliminado; la UI no usa ViewBinding |
| `BaseActivity`, `BaseFragment`, `ViewBinding.kt`, fragmentos y layouts XML de pantalla | — | Eliminados del código y de `res/layout/` |

Se mantienen en cambio `androidx.media`, `androidx.core:core-ktx`, `androidx.documentfile`, `androidx.lifecycle:lifecycle-livedata-ktx` y `lifecycle-process` porque siguen usándose fuera de la capa de pantallas o en piezas existentes.

---

## 3. Estructura de build

### 3.1 Módulo y source sets

El proyecto es un único módulo Gradle (`rootProject.name = "override-connect"`), sin módulos `include(...)`.

| Source set | Ruta | Contenido / particularidades |
|---|---|---|
| `main` | `src/main` | Código y recursos de la app (205 archivos Kotlin en `src/main/java`). Además, `sourceSets["main"].res.directories += "$projectDir/build/dependency-license-res"` añade el recurso generado por el license report. |
| `debug` | `src/debug` | `AndroidManifest.xml` con `QuitActivity` (`Theme.NoDisplay`, sin UI), `QuitActivity.kt`, recursos/strings de debug (`Debug Override Connect`), iconos y shortcuts de debug |
| `test` | `src/test` | Tests unitarios JVM, mocks y stubs de Android (`android.util.Log`, `android.os.SystemClock`). No hay `src/androidTest`. |

No hay configuración adicional de `testOptions` ni de `sourceSets` para `test`/`debug`; las rutas son las convencionales de AGP.

### 3.2 `buildFeatures`, `BuildConfig` y recursos

En `build.gradle.kts`:

```kotlin
buildFeatures {
    compose = true
    buildConfig = true
}
```

- **No** está activado `viewBinding`.
- `buildConfig = true` es necesario para usos como `BuildConfig.APPLICATION_ID` en `RunCommandWidgetProvider` y `BuildConfig.VERSION_NAME` en `SettingsRoute` (exportación de logs).
- `androidResources { generateLocaleConfig = true }` genera la configuración regional de la app a partir de los recursos de idioma.
- `packaging.resources.merges` incluye `META-INF/DEPENDENCIES`, `META-INF/LICENSE`, `META-INF/LICENSE.md` y `META-INF/NOTICE` para evitar conflictos de empaquetado con SSHD/MINA y otras dependencias.

### 3.3 Firmas, build types, R8 y ProGuard

**Debug**:

- `isMinifyEnabled = false`, `isShrinkResources = false`.
- `signingConfig` usa `debug.keystore` en la raíz (`storePassword = "android"`, `keyAlias = "androiddebugkey"`, `keyPassword = "android"`). El `.gitignore` ignora `*.keystore` salvo `!debug.keystore`.
- `applicationIdSuffix = ".debug"` → el paquete instalado es `org.kde.kdeconnect_tp.debug` (importante para `DefaultPreferences`, que deriva el nombre del fichero de `context.packageName`).
- `versionNameSuffix = "-debug"`.

**Release**:

- `isMinifyEnabled = true`, `isShrinkResources = true`.
- Reglas: `proguard-android-optimize.txt` + `proguard-rules.pro`.
- **No hay `signingConfig` de release** en `build.gradle.kts`, por lo que `assembleRelease` genera un APK **unsigned**.
- `proguard-rules.pro` incluye `-dontobfuscate`, mantiene `SourceFile`/`LineNumberTable`/`Signature`/anotaciones, y keeps para:
  - `org.kde.kdeconnect.**`
  - `org.apache.sshd.**` (SSHD + MINA usan reflexión)
  - `com.google.android.mms.**` (android-smsmms usa reflexión/casts)
  - `* extends java.lang.Throwable` con `allowshrinking` (para no fusionar excepciones en crashes)

**Tarea auxiliar de firma**: `androidComponents.onVariants` registra `copySigningExtraOutputs<Variant>` (por ejemplo `copySigningExtraOutputsRelease`). Solo actúa si existe la propiedad Gradle `android.injected.apk.location` (la usa el asistente *Generate Signed APK/Bundle* de Android Studio) y copia `mapping.txt` y `native-debug-symbols.zip` junto al APK/bundle. La tarea queda enganchada con `finalizedBy` a `assemble<Variant>` y `bundle<Variant>`.

### 3.4 License report

- Plugin `com.github.jk1.dependency-license-report` versión **3.1.6**.
- Configuración:

  ```kotlin
  licenseReport {
      configurations = arrayOf("releaseRuntimeClasspath", "coreLibraryDesugaring")
      renderers = arrayOf<ReportRenderer>(TextReportRenderer())
  }
  ```

- La tarea `generateLicenseReport` se personaliza para escribir `build/dependency-license-res/raw/license` concatenando `COPYING` y `build/reports/dependency-license/THIRD-PARTY-NOTICES.txt`.
- `preBuild` depende de `generateLicenseReport`, así que cualquier build (`assemble*`, `test*`, etc.) regenera el recurso de licencias antes de compilar.
- El directorio `build/dependency-license-res` se añade a los recursos de `main`, por lo que el texto queda disponible como recurso `raw/license` para la pantalla de licencias.
- Por esta tarea, `org.gradle.configuration-cache` está intencionalmente comentada en `gradle.properties`; no asumas que la configuración admite configuration cache.

### 3.5 Instrumentación ASM de Apache SSHD

`build.gradle.kts` define dos `AsmClassVisitorFactory` y los registra para **todas las variantes** con `InstrumentationScope.ALL`:

1. **`FixPosixFilePermissionClassVisitorFactory`**
   - Instrumenta solo `org.apache.sshd.sftp.common.SftpHelper`.
   - En el método `attributesToPermissions`, sustituye el `CHECKCAST java/nio/file/attribute/PosixFilePermission` por `CHECKCAST java/lang/Enum`.
   - Motivo: con desugaring y `minSdk < 26`, Android Desugar reescribe el tipo a `j$/nio/file/attribute/PosixFilePermission` y provoca `ClassCastException`. El propio build imprime `SftpHelper Found! Instrumenting...` y `Bypass PosixFilePermission type check success.` cuando aplica el parche.
   - La dependencia `desugar_jdk_libs_nio` está declarada como `coreLibraryDesugaring` precisamente por este caso.

2. **`FixCollectionsClassVisitorFactory`**
   - Instrumenta clases cuyo nombre empieza por `org.apache.sshd`.
   - Sustituye llamadas estáticas a `java.util.Collections.unmodifiableNavigableSet`, `unmodifiableSet`, `unmodifiableNavigableMap` y `emptyNavigableMap` por las implementaciones de `org.kde.kdeconnect.helpers.CollectionsBackport`, porque esas APIs no existen por debajo de API 26.
   - El build imprime `Replace Collections.<método> call with CollectionsBackport.<método> from <clase> success.` cuando reemplaza una llamada.

No elimines ni desactives estos visitors sin revisar el comportamiento de SFTP/SSHD en API 23–25.

### 3.6 KSP classindex

La configuración de KSP se describe en [§2.5](#25-descubrimiento-de-plugins-con-ksp). El código generado se produce durante la compilación y lo consume `PluginFactory.initPluginInfo(context)`; no hay un fichero fuente versionado con la lista de plugins.

### 3.7 Lint base

```kotlin
lint {
    abortOnError = false
    checkReleaseBuilds = false
}
```

`lintDebug` genera el reporte aunque haya errores (`abortOnError = false`) y no se ejecuta automáticamente sobre release (`checkReleaseBuilds = false`). El reporte actual del árbol contiene deuda histórica (traducciones faltantes, `NewApi` en código SAF/SSHD, etc.); no equivale a “lint limpio”. La migración Compose dejó **0** incidencias `UnusedResources` en el reporte de referencia.

---

## 4. Comandos de build, test y lint

### 4.1 Comandos principales y resultados esperados

| Comando | Resultado esperado | Artefactos / reportes |
|---|---|---|
| `./gradlew testDebugUnitTest` | `BUILD SUCCESSFUL`; en el estado actual **145 tests** en **24 suites**, 0 fallos, 0 errores, 0 omitidos | HTML: `build/reports/tests/testDebugUnitTest/index.html`; XML: `build/test-results/testDebugUnitTest/*.xml` |
| `./gradlew assembleDebug` | `BUILD SUCCESSFUL`; APK debug firmado con `debug.keystore` y sufijo `.debug` | `build/outputs/apk/debug/override-connect-debug.apk` y `output-metadata.json` |
| `./gradlew assembleRelease` | `BUILD SUCCESSFUL`; APK release minificado y con recursos reducidos, **unsigned** (sin `signingConfig` release) | `build/outputs/apk/release/override-connect-release-unsigned.apk`, `output-metadata.json`, `build/outputs/apk/release/baselineProfiles/`, mapping en `build/outputs/mapping/release/mapping.txt` |
| `./gradlew lintDebug` | La tarea termina y escribe el reporte; no falla por errores de lint (`abortOnError = false`). El reporte de referencia actual muestra **462 errores, 127 warnings y 2 hints** (mayoría `MissingTranslation`: 394 y `MissingQuantity`: 48) | `build/reports/lint-results-debug.html`, `.txt`, `.xml` y `.sarif` |
| `./gradlew generateLicenseReport` | Regenera el aviso de terceros y `build/dependency-license-res/raw/license` (también se ejecuta vía `preBuild`) | `build/reports/dependency-license/THIRD-PARTY-NOTICES.txt`, `build/dependency-license-res/raw/license` |

Comandos útiles adicionales:

```bash
# Ejecutar una sola clase de test
./gradlew testDebugUnitTest --tests "org.kde.kdeconnect.DeviceTest"

# Limpiar y reconstruir
./gradlew clean assembleDebug testDebugUnitTest

# Lint de una variante concreta (por ejemplo release, aunque checkReleaseBuilds=false)
./gradlew lintRelease
```

Notas sobre los resultados:

- La salida de tests usa `TestExceptionFormat.FULL` (`tasks.withType<Test>() { testLogging { exceptionFormat = TestExceptionFormat.FULL } }`), por lo que los fallos muestran trazas completas.
- Los números de lint corresponden al último reporte generado en `build/reports/lint-results-debug.txt`; pueden variar al añadir strings o código. Lo importante es revisar el reporte y mantener `UnusedResources` en 0.
- `assembleRelease` no firma el APK. Para distribuir o instalar una build release hay que firmarla (asistente de Android Studio o configuración de firma externa); el proyecto no incluye keystore de release.

### 4.2 Tests existentes y frameworks

Frameworks declarados: **JUnit 4**, **MockK**, **Robolectric**, **AndroidX Test JUnit** (`AndroidJUnit4`) y **JSONAssert** (declarado, sin uso actual en `src/test`).

| Área | Clases de test |
|---|---|
| Núcleo | `DeviceTest`, `DeviceStatsTest`, `NetworkPacketTest`, `PairingHandlerTest` |
| Backends | `BluetoothLinkTest`, `MdnsDiscoveryTest` (Robolectric `@RunWith(RobolectricTestRunner::class)`, `@LooperMode(PAUSED)`) |
| Helpers | `BoundedLineReaderTest`, `DeviceHelperTest`, `FilesHelperTest`, `NetworkHelperTest`, `SafeTextCheckerTest`, `SslHelperTest`, `StorageHelperTest`, `TelephonyHelperTest`, `VideoUrlsHelperTest` |
| Plugins | `BatteryPluginTest`, `ClipboardPluginTest`, `ConnectivityReportPluginTest`, `FindMyPhonePluginTest`, `PingPluginTest`, `RemoteKeyboardIMEPluginTest` (`@RunWith(AndroidJUnit4::class)`), `RunCommandPluginTest`, `SmsMmsUtilsTest`, `SystemVolumePluginTest` |

Características de la infraestructura de tests:

- **Stubs de Android en el source set de test** (se compilan junto a los tests para JVM local, sin Android runtime):
  - `src/test/java/android/util/Log.java`: implementación de `Log.d/i/w/e` que escribe a stdout.
  - `src/test/java/android/os/SystemClock.java`: `elapsedRealtime()` basado en `System.currentTimeMillis()`.
- **`MockContext`** (`src/test/java/org/kde/kdeconnect/MockContext.kt`): crea un `Context` con MockK, devuelve `MockSharedPreference` para `getSharedPreferences(any(), MODE_PRIVATE)`, y define `packageName = "org.kde.kdeconnect_tp"` y `applicationContext`.
- **`MockSharedPreference`** (`src/test/java/org/kde/kdeconnect/MockSharedPreference.kt`): `SharedPreferences` en memoria; los edits son inmediatos y `registerOnSharedPreferenceChangeListener`/`unregister...` son no-op (no notifican cambios).
- **`RemoteKeyboardIMEPluginTest`** usa `mockkStatic(DefaultPreferences::class)` y `every { DefaultPreferences.get(context) } returns sharedPreferences`; además usa `AndroidJUnit4`.
- **`DeviceTest`** usa `MockSharedPreference`, `mockkStatic(DefaultPreferences::class)` y `unmockkAll()` en `tearDown()`.
- **Robolectric** se usa en `MdnsDiscoveryTest`; la dependencia excluye `org.robolectric:nativeruntime-dist-compat` en `build.gradle.kts`.

### 4.3 CI

`.gitlab-ci.yml` define un único job `buildLintAndTest` (etapa `buildLintAndTest`) que:

- Instala `openjdk-21-jdk-headless`, descarga Android command line tools `15859902`, acepta licencias y exporta `ANDROID_HOME`.
- Ejecuta:

  ```bash
  ./gradlew --no-daemon -Pci --console=plain assembleDebug lintDebug testDebugUnitTest
  ```

- Publica como artefactos `build/outputs/`.

La propiedad `-Pci` no tiene lógica específica en `build.gradle.kts`; se pasa tal cual al build.

---

## 5. Reglas y guardrails de la migración Compose

### 5.1 Reglas obligatorias

En `src/main/java` (capa de UI):

- **No** usar `Fragment`, `DialogFragment` ni `PreferenceFragmentCompat`.
- **No** usar `ViewBinding` (tampoco está activado en `buildFeatures`).
- **No** usar `setContentView(...)` en actividades de UI.
- **No** usar `R.layout.*` ni inflar layouts XML para pantallas.
- **No** usar `AndroidView`/`ComposeView` para incrustar vistas en pantallas Compose (el código actual no los usa).
- Los diálogos se implementan con `AlertDialog` de Material3 (o diálogos Compose) y los permisos con `rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions())` / `ActivityResultContracts`.
- Las preferencias se implementan con los componentes de `ui/compose/preferences/` sobre `SharedPreferences`, no con XML de preferencias.
- Las actividades de UI deben extender `ComposeActivity` (`base/ComposeActivity.kt`) o, si necesitan `ComponentActivity` directamente, encargarse explícitamente de `enableEdgeToEdge()` y de envolver el contenido en `KdeTheme`.

`ComposeActivity` ya aplica `enableEdgeToEdge()` antes de `super.onCreate()` y ofrece:

```kotlin
protected fun setComposeContent(content: @Composable () -> Unit) {
    setContent {
        KdeTheme(this) {
            content()
        }
    }
}
```

### 5.2 Excepciones permitidas

Solo se admite XML fuera de Compose en estos casos:

1. **`RemoteViews` del widget de comandos**:
   - `src/main/res/layout/widget_remotecommandplugin.xml`
   - `src/main/res/layout/list_item_entry.xml`
   - Usados por `RunCommandWidgetProvider.kt` y `RunCommandWidgetDataProvider.kt`. Android no permite `@Composable` dentro de `RemoteViews`.
2. **XML de plataforma en `res/xml/` y `res/xml-v34/`**:
   - `data_extraction_rules.xml`, `fileprovider_paths.xml`, `network_security_config.xml`, `shortcuts.xml`, `mouse_receiver_service.xml`, `remotecommandplugin_widget.xml`, `remotekeyboardplugin_method.xml`.
3. **XML del teclado IME**:
   - `src/main/res/xml/remotekeyboardplugin_keyboard.xml`, cargado con `Keyboard(this, R.xml.remotekeyboardplugin_keyboard)` en `RemoteKeyboardService`.
4. **Recursos XML normales de Android**: `AndroidManifest.xml`, `values*/strings.xml`, estilos mínimos (`values/styles.xml`), colores/iconos vectoriales, adaptive icons y mipmaps.
5. **Actividades sin UI**: `ClipboardFloatingActivity` (`ComponentActivity` invisible para portapapeles) y `SendFileActivity` (`ComponentActivity` que lanza el selector de ficheros), además de `QuitActivity` de debug (`Activity` con `Theme.NoDisplay`). No son pantallas.

No hay más archivos en `src/main/res/layout/` ni `src/main/res/menu/` ni `src/main/res/xml/*_preferences.xml`.

### 5.3 Añadir una pantalla Compose nueva

1. Crear el archivo en `src/main/java/org/kde/kdeconnect/ui/compose/screen/<feature>/` (o en el paquete del plugin si es específica de un plugin), por ejemplo `FooScreen.kt`.
2. Separar, cuando haya estado/navegación, una `XxxRoute` (conecta ViewModel, lifecycle y callbacks) de una `XxxScreen` (preferiblemente sin dependencias de Android/ViewModel para facilitar previews y tests).
3. Usar `Scaffold` + `KdeTopAppBar`, `stringResource(...)` para todo texto, `MaterialTheme.colorScheme`/`typography` y `collectAsStateWithLifecycle()` para flows.
4. Para una actividad independiente, extender `ComposeActivity` y llamar a `setComposeContent` en `onCreate`:

   ```kotlin
   class FooActivity : ComposeActivity() {
       override fun onCreate(savedInstanceState: Bundle?) {
           super.onCreate(savedInstanceState)
           setComposeContent { FooScreen() }
       }
   }
   ```

   `setComposeContent` ya aplica edge-to-edge y `KdeTheme`. Si se usa `setContent` directamente (como en algunas actividades existentes), hay que envolver el contenido en `KdeTheme(this)` y respetar los insets.
5. Registrar la actividad en `src/main/AndroidManifest.xml` si es una actividad nueva.
6. Añadir los textos a `src/main/res/values/strings.xml` y los iconos a `AppIcons` usando `MaterialIcons.Filled` de la librería `com.composables:icons-material-icons-*`; reservar `res/drawable/` para iconos de plataforma (launcher, notificaciones, widget, shortcuts, accesibilidad) y el logo de marca.

Ejemplo mínimo de pantalla:

```kotlin
@Composable
fun FooScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.foo_title),
                navIconDescription = stringResource(R.string.navigate_up),
                navIconOnClick = onBack,
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.foo_body))
        }
    }
}
```

### 5.4 Añadir una ruta de navegación

Los destinos principales viven en `src/main/java/org/kde/kdeconnect/ui/MainRoutes.kt` y se registran en el `entryProvider` del `NavDisplay` de `KdeConnectApp.kt`. La navegación se modela con destinos `@Serializable` que implementan `NavKey` y se realiza manipulando la `NavBackStack<NavKey>` con helpers de extensión, sin rutas en forma de `String`.

1. Definir el destino `@Serializable` que herede de `MainDestination` (que a su vez es `sealed interface MainDestination : NavKey`) y, si lleva datos, un `data class`; añadir el helper de extensión sobre `NavBackStack<NavKey>`:

   ```kotlin
   @Serializable
   data class FooDestination(val fooId: String) : MainDestination

   fun NavBackStack<NavKey>.navigateFoo(fooId: String) {
       val destination = FooDestination(fooId)
       if (lastOrNull() == destination) return
       popToOverviewIfPresent()
       add(destination)
   }
   ```

   Los destinos sin datos son `data object` (`OverviewDestination`, `SettingsDestination`, `AboutDestination`); `DeviceDestination` es `data class DeviceDestination(val deviceId: String) : MainDestination` y transporta el `deviceId` como propiedad tipada, sin codificación en URL ni patrones de ruta. La anotación `@Serializable` permite que `rememberNavBackStack`/`rememberSerializable` guarden y restauren la pila con `SavedState`.

2. Registrar el destino en el `entryProvider<NavKey>` dentro de `NavDisplay` en `KdeConnectApp.kt`:

   ```kotlin
   entry<FooDestination> { destination ->
       FooRoute(fooId = destination.fooId)
   }
   ```

   Los destinos actuales (`OverviewDestination`, `DeviceDestination`, `SettingsDestination` y `AboutDestination`) se registran en ese mismo `entryProvider<NavKey>`; `DeviceDestination` recibe `destination.deviceId`.

3. Navegar con los helpers de `MainRoutes.kt` sobre la `NavBackStack` (`backStack.navigateFoo(id)`, `backStack.navigateDevice(deviceId)`, etc.). Los helpers evitan duplicar el destino si ya está arriba y, salvo `navigateOverview()` (que hace `clear()` + `add(OverviewDestination)`), truncan hasta `OverviewDestination` si está en la pila mediante `popToOverviewIfPresent()` antes de añadir el nuevo destino. Para deep links, intents o notificaciones, `MainActivity` resuelve un `MainDestination` con `resolveIntentDestination(...)`, lo guarda en `pendingDestination` si la pila aún no está disponible y lo inserta con `stack.pushSingleTop(destination)` (single-top sin truncar la pila); mantener ese patrón si el destino debe abrirse desde notificación/intent.

4. Si el destino es de nivel raíz, añadir su `NavigationBarItem` en `KdeBottomNavigationBar` (`ui/compose/KdeBottomNavigationBar.kt`), que recibe `currentDestination: MainDestination?`, y comprobar el tipo (`currentDestination is FooDestination`, o comparar `deviceId` si el destino lleva datos). Las acciones contextuales de la pantalla se exponen con `KdeFabMenu`/`KdeFabMenuItem` (`ui/compose/components/KdeFabMenu.kt`). Si la ruta debe exponer estado por entry, `rememberSaveableStateHolderNavEntryDecorator()` conserva el estado `rememberSaveable` y `rememberViewModelStoreNavEntryDecorator()` scopea los `ViewModel` de `viewModel()` a cada entry.

### 5.5 Añadir una pantalla de ajustes de plugin

Las pantallas de ajustes viven en `src/main/java/org/kde/kdeconnect/ui/compose/screen/pluginsettings/`.

1. En el plugin, declarar `override val hasSettings: Boolean = true` (por defecto es `false` en `Plugin.kt`). El plugin también decide su `settingsScope`: `APP_WIDE` (usa `DefaultPreferences`), `PER_PLUGIN` (por defecto, `${pluginKey}_preferences`) o `PER_DEVICE` (`${deviceId}_${pluginKey}_preferences`). La pantalla debe usar `plugin.preferences` para respetar ese ámbito.
2. Crear la pantalla como composable en `SimplePluginSettingsScreens.kt` si es simple, o en un archivo propio `FooPluginSettingsScreen.kt` si tiene lógica específica:

   ```kotlin
   @Composable
   fun FooPluginSettingsScreen(plugin: Plugin) {
       val context = LocalContext.current
       val prefs = plugin.preferences
       val key = context.getString(R.string.foo_pref_key)
       val enabled = rememberBooleanPreference(prefs, key, false)

       LazyColumn(
           modifier = Modifier.fillMaxSize(),
           contentPadding = PaddingValues(bottom = 16.dp),
       ) {
           item {
               SwitchPreferenceRow(
                   title = stringResource(R.string.foo_pref_title),
                   summary = stringResource(R.string.foo_pref_summary),
                   checked = enabled,
                   onCheckedChange = { prefs.edit { putBoolean(key, it) } },
               )
           }
       }
   }
   ```

3. Componentes disponibles: `PreferenceCategory`, `LongSummaryPreferenceCategory`, `PreferenceRow`, `SwitchPreferenceRow`, `ListPreferenceRow`, `SliderPreferenceRow`, `EditTextPreferenceRow` (`ui/compose/preferences/Preferences.kt`) y los helpers reactivos `rememberBooleanPreference`, `rememberIntPreference`, `rememberStringPreference`, `rememberPreferencesVersion` (`PreferencesState.kt`).
4. Registrar la pantalla en el `when (plugin)` de `PluginSettingsContent(plugin)` en `PluginSettingsRoute.kt`:

   ```kotlin
   is FooPlugin -> FooPluginSettingsScreen(plugin)
   ```

   La lista de plugins solo permite abrir ajustes si `enabled && info.hasSettings && isReachable && isPaired`; si el plugin no está disponible, `PluginSettingsRoute` muestra el mensaje de fallback.
5. No crear XML en `res/xml/*_preferences.xml` ni usar `PreferenceFragmentCompat`. Los antiguos XML de preferencias de plugins fueron eliminados en la migración.

### 5.6 Añadir un diálogo de permisos

El proyecto usa **`PluginDialogSpec`** (en `plugins/PluginDialogSpec.kt`) como descripción agnóstica de UI de un diálogo de plugin, y **`PluginDialogHost`** (en `ui/compose/components/PluginPermissionDialog.kt`) para renderizarlo y ejecutar la acción solicitada.

- Para permisos obligatorios u opcionales de un plugin, sobrescribir `permissionExplanationDialog` u `optionalPermissionExplanationDialog` devolviendo un `PluginDialogSpec`:

  ```kotlin
  override val permissionExplanationDialog: PluginDialogSpec
      get() = PluginDialogSpec(
          title = displayName,
          messageRes = R.string.foo_permission_explanation,
          permissions = requiredPermissions,
          reloadPluginsOnResult = true,
      )
  ```

  `Plugin` ya ofrece `requestPermissionDialog(permissions, reason)` para el caso estándar.

- `PluginDialogHost` se muestra desde `DeviceRoute.kt` cuando `permissionDialogTarget` está presente. Soporta:
  - `title`/`titleRes` y `message`/`messageRes`;
  - `positiveButtonRes` (por defecto `R.string.ok`) y `negativeButtonRes` (por defecto `R.string.cancel`);
  - `permissions` (lanzador `RequestMultiplePermissions`);
  - `intentAction`/`intentUri` (incluido `reloadPluginsOnResult` para `StartActivityForResult`);
  - `openPluginSettings` (abre `PluginSettingsActivity.createIntent(...)`);
  - callbacks `onPositive` y `onDismiss`.
  - Al conceder `WRITE_EXTERNAL_STORAGE` en API >= Q, encadena `OpenDocumentTree` para guardar la ubicación (comportamiento de `PluginDialogHost`).

- Para permisos fuera de plugins (por ejemplo en una pantalla Compose), usar `rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions())` y mostrar un `AlertDialog` de Material3; no usar `AlertDialogFragment` ni `PermissionsAlertDialogFragment` (eliminados).
- Recordar que los permisos nuevos deben declararse en `src/main/AndroidManifest.xml` y comprobar `Build.VERSION.SDK_INT` cuando el permiso sea de API reciente.

### 5.7 Añadir un componente reutilizable

- Ubicación: `src/main/java/org/kde/kdeconnect/ui/compose/components/` para tarjetas, textos, diálogos, overlays y encabezados; `ui/compose/` para botones/campos/menús base; `ui/compose/preferences/` para filas de preferencias.
- Convenciones:
  - `@Composable` público con `modifier: Modifier = Modifier` como primer parámetro opcional.
  - Usar `MaterialTheme.colorScheme` y `MaterialTheme.typography`; no hardcodear colores salvo casos justificados.
  - Textos mediante `stringResource(...)`; content descriptions accesibles (por ejemplo `contentDescription = null` solo si es decorativo).
  - Aceptar callbacks/cadenas desde fuera en lugar de depender de `ViewModel` o `KdeConnect` cuando sea posible.
- Añadir preview con las anotaciones de `ui/compose/components/KdePreviews.kt` (`@KdePortraitThemePreviews`, `@KdeThemePreviews`) o `@PreviewLightDark`, envolviendo siempre en `KdeTheme(context = LocalContext.current)`:

  ```kotlin
  @Composable
  fun FooRow(
      title: String,
      modifier: Modifier = Modifier,
      onClick: () -> Unit,
  ) {
      Row(
          modifier = modifier
              .fillMaxWidth()
              .clickable(onClick = onClick)
              .padding(16.dp)
      ) {
          Text(text = title, style = MaterialTheme.typography.bodyLarge)
      }
  }

  @KdePortraitThemePreviews
  @Composable
  private fun FooRowPreview() {
      KdeTheme(context = LocalContext.current) {
          FooRow(title = "Foo", onClick = {})
      }
  }
  ```

- El catálogo de componentes existentes y sus firmas está en `docs/compose-components.md`.

### 5.8 Verificación con lint y grep

Antes de dar por buena una contribución UI, ejecutar:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```

Comprobaciones rápidas de guardrails:

```bash
# No debe aparecer nada de AppCompat/Preference/RecyclerView/etc. en el código:
grep -rnE 'androidx\.fragment|androidx\.preference|androidx\.appcompat|com\.google\.android\.material|androidx\.recyclerview|androidx\.swiperefreshlayout|androidx\.gridlayout|ViewBinding|setContentView|R\.layout\.' \
  src/main/java --include='*.kt'

# Resultado esperado: solo R.layout en los dos archivos de RemoteViews del widget:
#   plugins/runcommand/RunCommandWidgetProvider.kt
#   plugins/runcommand/RunCommandWidgetDataProvider.kt

# No usar AndroidView/ComposeView:
grep -rnE '\bAndroidView\b|\bComposeView\b' src/main/java --include='*.kt'

# No debe haber viewBinding en el build:
grep -n 'viewBinding' build.gradle.kts

# Solo deben quedar los dos layouts del widget:
find src/main/res/layout -type f | sort

# XML de preferencias y menús XML eliminados:
find src/main/res/menu -type f 2>/dev/null
find src/main/res/xml -name '*preferences*.xml' -type f

# R.xml solo debe aparecer para el teclado IME (y referencias de manifiesto/plataforma):
grep -rn 'R\.xml\.' src/main/java --include='*.kt'
# Esperado: RemoteKeyboardService.kt -> R.xml.remotekeyboardplugin_keyboard
```

Notas:

- `Fragment` como palabra suelta aparece en `VideoUrlsHelper.kt` por “URL fragment”; por eso el grep de guardrail busca paquetes `androidx.fragment` y no la palabra aislada.
- Revisar en `build/reports/lint-results-debug.html` que no aparezcan `UnusedResources` nuevos. Los errores/warnings históricos de lint (traducciones, `NewApi`, etc.) están fuera del alcance de una PR de UI salvo que la introduzca.

---

## 6. Convenciones del proyecto

### 6.1 Cabeceras SPDX y licencias

Los archivos nuevos deben incluir cabecera SPDX. En Kotlin el formato usado es:

```kotlin
/*
 * SPDX-FileCopyrightText: 2026 Override Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
```

En XML:

```xml
<!--
SPDX-FileCopyrightText: 2026 Override Connect contributors

SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
-->
```

Usar el año y titular correspondientes (existen archivos heredados con otros autores/años y algunos antiguos sin cabecera; no es necesario “arreglar” masivamente los existentes). La licencia del proyecto es GPL-2.0-only / GPL-3.0-only / LicenseRef-KDE-Accepted-GPL; los textos están en `COPYING` y `LICENSES/`.

### 6.2 Strings y traducciones

- Añadir los textos nuevos en `src/main/res/values/strings.xml` (inglés como idioma fuente).
- En Compose usar `stringResource(...)`, `stringArrayResource(...)`; en código no composable, `context.getString(...)`.
- **No editar manualmente** los `values-*/strings.xml` de traducciones: las traducciones se mantienen por locale y el script `StaticMessages.sh` (a2po/gettext). Las cadenas nuevas aparecerán como `MissingTranslation` en lint hasta que se integren las traducciones; es deuda esperada del proyecto.
- Evitar texto visible hardcodeado en composables nuevos. (Hay algunos restos históricos en pantallas existentes, pero las nuevas contribuciones deben usar recursos.)
- `generateLocaleConfig = true` está activado; no eliminar los recursos de idioma.

### 6.3 Tema, edge-to-edge y estilos

- El tema real de la UI es **`KdeTheme`** (`ui/compose/KdeTheme.kt`): Material3, colores dinámicos en API 31+, modo claro/oscuro/sistema/negro y actualización en caliente al cambiar la preferencia `ThemeUtil.KEY_APP_THEME` (`theme_pref`) en `DefaultPreferences`.
- `values/styles.xml` contiene solo estilos mínimos de ventana basados en el tema de plataforma `@android:style/Theme.Material.Light.NoActionBar` (`KdeConnectThemeBase`, `KdeConnectTheme`, `KdeConnectTheme.NoActionBar`) y `Theme.Transparent` para la actividad flotante del portapapeles. No reintroducir temas `Theme.AppCompat.*` ni `Theme.MaterialComponents.*`.
- `ComposeActivity` aplica **edge-to-edge** (`enableEdgeToEdge()`) y `KdeTheme`; las pantallas deben consumir el `padding` de `Scaffold` y/o usar `Modifier.safeDrawingPadding()` / insets cuando dibujen junto a barras del sistema. `KdeTheme` ajusta la apariencia de las barras de estado/navegación según el tema claro/oscuro.
- No usar atributos de tema de AppCompat/Material XML (`?attr/colorPrimary`, `?attr/colorSurface`, etc.) en recursos XML; en `RemoteViews`, usar atributos de plataforma (`?android:attr/colorBackground`, `?android:attr/colorAccent`, `?android:attr/textAppearanceMedium`, etc.) como hacen los layouts del widget.
- `values/colors.xml` solo define `launcher_background`; para colores de UI usar `MaterialTheme.colorScheme`.

### 6.4 ViewModels y StateFlow

- Patrón actual: `AndroidViewModel` con estado expuesto como `StateFlow` (`MainViewModel`, `PairingViewModel`, `DeviceViewModel`, `CustomDevicesViewModel`) y consumo desde Compose con `collectAsStateWithLifecycle()` (33 usos en el código).
- Mantener el estado de UI inmutable en `data class` (por ejemplo `MainUiState`, `PairingUiState`) y actualizar con `_flow.update { ... }`; exponer con `asStateFlow()`.
- Registrar listeners de `Device`/`KdeConnect`/`SharedPreferences` y limpiarlos en `onCleared()` o `DisposableEffect { onDispose { ... } }`. Para callbacks que llegan fuera del hilo principal, usar `Handler(Looper.getMainLooper())` y `post` como hacen `MainViewModel`, `DeviceRoute` y `PairingRoute`.
- Estado transitorio de UI (diálogos, selección) con `remember`/`rememberSaveable`; para flows de `Device` (`nameFlow`, `isReachableFlow`) usar `collectAsStateWithLifecycle()`.
- Los `ViewModel` de pantalla se obtienen con `viewModel()` de `androidx.lifecycle.viewmodel.compose`; en los destinos de `NavDisplay` quedan scopeados a cada entry gracias a `rememberViewModelStoreNavEntryDecorator()`, y `MainActivity` usa `by viewModels()`.

### 6.5 `DefaultPreferences`

- `org.kde.kdeconnect.helpers.DefaultPreferences` es un objeto Kotlin con `@JvmStatic fun get(context): SharedPreferences` que devuelve `context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)`.
- Es el almacén de preferencias **app-wide** (tema, nombre del dispositivo, Bluetooth, etc.). En debug el `packageName` termina en `.debug`, por lo que el nombre del fichero es distinto al de release.
- Los plugins usan `plugin.preferences`, que según `settingsScope` devuelve:
  - `APP_WIDE` → `DefaultPreferences.get(context)`
  - `PER_PLUGIN` → `${pluginKey}_preferences`
  - `PER_DEVICE` → `${deviceId}_${pluginKey}_preferences`
- En Compose, leer preferencias con `rememberBooleanPreference`/`rememberIntPreference`/`rememberStringPreference` o registrar un `OnSharedPreferenceChangeListener` dentro de `DisposableEffect` (como `KdeTheme` y `SettingsRoute`); escribir con `prefs.edit { ... }` de `androidx.core.content.edit`.
- No crear nombres de fichero de preferencias nuevos sin justificación; usar `DefaultPreferences` o el ámbito del plugin.

### 6.6 Pruebas

- Nuevos tests unitarios en `src/test/java` espejando el paquete de la clase bajo prueba.
- Usar JUnit 4 y MockK; `MockContext`/`MockSharedPreference` para dependencias de `Context`/`SharedPreferences`; `mockkStatic(DefaultPreferences::class)` cuando la clase bajo prueba llame a `DefaultPreferences.get(...)`.
- En tests que usan MockK estático/objetos, llamar a `unmockkAll()` en `@After` para no contaminar otros tests.
- Usar Robolectric solo si realmente se necesita comportamiento del framework Android (como `MdnsDiscoveryTest`); si no, preferir JVM puro con stubs/mocks.
- Los tests deben pasar con `./gradlew testDebugUnitTest`; revisar que no se usen APIs Android sin stub/Robolectric.

---

## 7. Troubleshooting

### 7.1 Error de `minSdk` / Navigation 3 / AndroidX

**Síntoma**: manifest merger falla con `uses-sdk:minSdkVersion 23 cannot be smaller than version X declared in library ...`, o al actualizar Navigation 3/AndroidX aparecen requisitos de API superiores (por ejemplo, intentar usar Navigation 3 1.2.x).

**Causa**: el stack AndroidX actual exige API 23 (ver [§1.4](#14-por-qué-minsdk--23)); `navigation3-runtime`/`navigation3-ui` 1.1.7, `lifecycle-viewmodel-navigation3` 2.11.1 y `lifecycle` 2.11.1 forman parte de ese stack. **Navigation 3 1.2.x exige `minSdk 24`**, por lo que el proyecto se mantiene en 1.1.7 mientras conserve `minSdk 23`. Bajar `minSdk` a 21/22 rompe la compilación o el runtime.

**Solución**:

- Mantener `minSdk = 23` mientras las dependencias actuales lo requieran; no subir a Navigation 3 1.2.x sin asumir el aumento de `minSdk` a 24.
- Si se actualiza Navigation 3 u otra librería AndroidX y sube el mínimo, actualizar `minSdk` en `build.gradle.kts` (y revisar los `Build.VERSION_CODES` guards del código).
- No cambiar versiones sueltas fuera de `gradle/libs.versions.toml`; usar el catálogo y ejecutar `./gradlew testDebugUnitTest assembleDebug`.

### 7.2 Recursos/atributos de tema no encontrados tras eliminar AppCompat/Material XML

**Síntoma**: `Android resource linking failed` por `Theme.AppCompat.*`, `Theme.MaterialComponents.*`, `?attr/colorPrimary`, `?attr/colorSurface`, `?attr/actionBarSize` u otros atributos de librería.

**Causa**: AppCompat y Material Components XML fueron eliminados; el tema de ventana es de plataforma (`@android:style/Theme.Material.Light.NoActionBar`) y los colores/tipografía reales vienen de Compose (`KdeTheme`).

**Solución**:

- En `styles.xml`, usar solo atributos `android:` de plataforma o `@android:style/...` (como el `KdeConnectThemeBase` actual).
- En layouts de `RemoteViews`, usar atributos de plataforma (`?android:attr/colorBackground`, `?android:attr/colorAccent`, `?android:attr/textAppearanceMedium`, etc.).
- En pantallas nuevas, no crear estilos XML: usar `MaterialTheme.colorScheme`/`typography` dentro de `KdeTheme`.
- Si un recurso XML heredado referencia un attr eliminado, migrarlo a Compose o sustituirlo por el equivalente de plataforma; ejecutar `./gradlew lintDebug` y revisar el reporte.

### 7.3 Tests que usan `DefaultPreferences`

**Síntoma**: `NullPointerException`/`MissingMethodInvocationException` al ejecutar tests, o preferencias que “no se guardan” entre llamadas.

**Causa**:

- `DefaultPreferences.get(context)` llama a `context.getSharedPreferences("${context.packageName}_preferences", MODE_PRIVATE)`; un `Context` mockeado sin `packageName` o sin `getSharedPreferences` devuelve `null`/falla.
- `MockSharedPreference` no notifica listeners (son no-op) y sus escrituras son inmediatas; no sirve para probar reactividad de `OnSharedPreferenceChangeListener`.
- En tests JVM no están las clases reales de Android (`android.util.Log`, `android.os.SystemClock` tienen stubs en `src/test/java/android/...`).

**Solución**:

- Mockear `DefaultPreferences` estáticamente:

  ```kotlin
  mockkStatic(DefaultPreferences::class)
  every { DefaultPreferences.get(any()) } returns MockSharedPreference()
  ```

  o devolver un `mockk<SharedPreferences>(relaxed = true)` si se necesita controlar listeners/valores.

- Usar `MockContext.create(...)` (que define `packageName` y `getSharedPreferences`) o stubbear `context.packageName`.
- En `@After`, llamar a `unmockkAll()`.
- Si el test necesita cambios reactivos de preferencias, usar un mock que invoque al listener o Robolectric; no asumir que `MockSharedPreference` dispara callbacks.
- Para `KdeTheme`/preferencias que usan `registerOnSharedPreferenceChangeListener`, el mock debe soportar `register...`/`unregister...` (un `mockk(relaxed = true)` o `MockSharedPreference` para no fallar, aunque no notifique).

### 7.4 Falla `generateLicenseReport` / `raw/license` / configuration cache

**Síntoma**: el build falla en `preBuild`/`generateLicenseReport`, falta `build/dependency-license-res/raw/license`, o al activar configuration cache aparecen errores de tareas no compatibles.

**Causa**: `preBuild` depende de `generateLicenseReport`; la tarea del plugin de licencias no es compatible con configuration cache (por eso `org.gradle.configuration-cache` está comentada en `gradle.properties`) y requiere resolver las dependencias de `releaseRuntimeClasspath` y `coreLibraryDesugaring`.

**Solución**:

- Ejecutar `./gradlew generateLicenseReport` para regenerar `build/reports/dependency-license/THIRD-PARTY-NOTICES.txt` y `build/dependency-license-res/raw/license`.
- Verificar que `build/dependency-license-res/raw/license` exista tras `clean` (se recrea en el build).
- No habilitar `--configuration-cache` sin adaptar antes la tarea de licencias; dejar la propiedad comentada como está.

### 7.5 Lint con errores/warnings

**Síntoma**: `./gradlew lintDebug` genera cientos de incidencias y se esperaba una salida limpia.

**Causa**: la configuración actual tiene `abortOnError = false` y `checkReleaseBuilds = false`; el reporte incluye deuda histórica (traducciones faltantes, `NewApi`, etc.). La tarea termina aunque haya errores.

**Solución**:

- Abrir `build/reports/lint-results-debug.html` o `.txt` y filtrar por los archivos tocados.
- Mantener `UnusedResources` en 0: si se añade un recurso/string/drawable sin uso, eliminarlo.
- Los `MissingTranslation`/`MissingQuantity` son esperados al añadir strings nuevos hasta que se actualicen las traducciones; no editar los `values-*` manualmente.
- Para comprobar un fallo concreto de lint, usar `./gradlew lintDebug` y revisar la severidad; no asumir que `abortOnError=false` significa que el reporte esté vacío.

### 7.6 APK release unsigned o falta de `mapping.txt`

**Síntoma**: `assembleRelease` produce `override-connect-release-unsigned.apk` o el asistente de Android Studio no copia `mapping.txt`.

**Causa**: no hay `signingConfig` para release en `build.gradle.kts`; la copia de extras (`copySigningExtraOutputs<Variant>`) solo se ejecuta cuando Gradle recibe `android.injected.apk.location` (asistente de APK firmado de Android Studio).

**Solución**:

- Firmar el APK fuera de Gradle o configurar una `signingConfig` de release con credenciales no versionadas.
- Para retener ofuscación/mapping, revisar `build/outputs/mapping/release/mapping.txt` directamente; no depende de la tarea de copia.
- Recordar que el APK debug usa `applicationIdSuffix = ".debug"` y por tanto no comparte datos/preferencias con release.

### 7.7 Crash de SFTP/SSHD con `PosixFilePermission` o `Collections` en API < 26

**Síntoma**: `ClassCastException` con `j$/nio/file/attribute/PosixFilePermission` o `NoSuchMethodError` al llamar a `Collections.unmodifiableNavigableSet`/`unmodifiableSet`/etc. en dispositivos API 23–25.

**Causa**: desugaring de `java.nio` en Android < 26 y APIs de `Collections` ausentes. El proyecto lo parchea con los dos visitors ASM de `build.gradle.kts`.

**Solución**:

- Comprobar que `FixPosixFilePermissionClassVisitorFactory` y `FixCollectionsClassVisitorFactory` siguen registrados en `androidComponents.onVariants { variant.instrumentation.transformClassesWith(...) }`.
- Mantener `coreLibraryDesugaring(libs.android.desugarJdkLibsNio)` y `isCoreLibraryDesugaringEnabled = true`.
- Buscar en la salida de build los mensajes `SftpHelper Found! Instrumenting...` y `Replace Collections...` para confirmar que la instrumentación se aplicó.
- No eliminar las reglas `-keep class org.apache.sshd.**` del ProGuard de release.

### 7.8 Un plugin nuevo no aparece en la app

**Síntoma**: `PluginFactory` no lista el plugin o lanza error al inicializar.

**Causa**: la anotación `@PluginFactory.LoadablePlugin` no está presente, o KSP no regeneró el índice.

**Solución**:

- Anotar la clase del plugin con `@PluginFactory.LoadablePlugin` (o `import org.kde.kdeconnect.plugins.PluginFactory.LoadablePlugin` + `@LoadablePlugin`).
- Ejecutar `./gradlew clean assembleDebug` para forzar la regeneración KSP; revisar que `ksp` siga configurado con el argumento `com.albertvaka.classindexksp.annotations`.
- Verificar que el plugin tiene constructor sin argumentos y que `PluginFactory.initPluginInfo` puede instanciarlo.

### 7.9 Problemas de JDK/Gradle o memoria

**Síntoma**: Gradle no arranca, falla la descarga de la toolchain o se queda sin memoria.

**Causa**: wrapper 9.9.3 con daemon JVM toolchain 25 configurada en `gradle/gradle-daemon-jvm.properties`; `org.gradle.jvmargs=-Xmx4096m`.

**Solución**:

- Usar el wrapper (`./gradlew`), no un Gradle instalado globalmente.
- Si no hay JDK 25 local, permitir que Gradle descargue la toolchain desde las URLs configuradas o instalar JDK 25; el CI usa OpenJDK 21 y `--no-daemon`.
- Ajustar memoria solo si el entorno lo requiere; mantener `org.gradle.parallel=true`, `caching=true` y no activar configuration cache por el license report.

### 7.10 Contenido tapado por barras del sistema / edge-to-edge

**Síntoma**: una pantalla nueva queda parcialmente detrás de la barra de estado o navegación.

**Causa**: `ComposeActivity` activa `enableEdgeToEdge()`, por lo que el contenido se dibuja bajo las barras si no se aplican los insets.

**Solución**:

- Consumir el `padding` que entrega `Scaffold` y aplicarlo al contenedor raíz.
- Para pantallas sin `Scaffold` o con contenido propio, usar `Modifier.safeDrawingPadding()` o `WindowInsets`/`systemBarsPadding()` según el caso, como hacen `ComposeSendActivity` y `PresenterActivity`.
- No desactivar `enableEdgeToEdge()` de forma global; el tema y las barras se ajustan en `KdeTheme`.

---

## Referencias rápidas

- Configuración de build: `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties`
- CI: `.gitlab-ci.yml`
- Reglas R8: `proguard-rules.pro`
- Base Compose: `src/main/java/org/kde/kdeconnect/base/ComposeActivity.kt`
- Tema: `src/main/java/org/kde/kdeconnect/ui/compose/KdeTheme.kt`, `ui/ThemeUtil.kt`
- Navegación: `ui/MainRoutes.kt`, `ui/compose/KdeConnectApp.kt`, `ui/MainActivity.kt`
- Preferencias: `helpers/DefaultPreferences.kt`, `ui/compose/preferences/Preferences.kt`, `PreferencesState.kt`
- Ajustes de plugins: `ui/compose/screen/pluginsettings/`, `ui/PluginSettingsActivity.kt`
- Diálogos de permisos: `plugins/PluginDialogSpec.kt`, `ui/compose/components/PluginPermissionDialog.kt`
- Widgets/XML permitido: `res/layout/widget_remotecommandplugin.xml`, `res/layout/list_item_entry.xml`, `res/xml/`
- Patrón de tests: `src/test/java/org/kde/kdeconnect/DeviceTest.kt`, `MockContext.kt`, `MockSharedPreference.kt`, `src/test/java/android/`
- Catálogo de componentes: `docs/compose-components.md`
