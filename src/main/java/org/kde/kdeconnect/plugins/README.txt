Writing a plugin for KDE Connect
=================================

For Android (this project):
-----------------------------------------

The Android app is now implemented with Jetpack Compose. Plugin settings are
Compose screens registered in the UI layer; plugins no longer return
`PluginSettingsFragment` from `getSettingsFragment(...)`.

1. Change directory to `src/main/java/org/kde/kdeconnect/plugins`.
2. Copy the `ping` plugin directory under a new name (for example
   `findmyphone` already exists; use `myplugin` as an example) and rename
   `PingPlugin.kt` to `MyPlugin.kt`.
3. Edit the new plugin:
   - Rename the class (for example `PingPlugin` -> `MyPlugin`).
   - Keep the `@PluginFactory.LoadablePlugin` annotation. `PluginFactory` uses
     KSP (`classindexksp`) to discover plugins automatically; there is no
     manual `PluginFactory.registerPlugin(...)` call anymore.
   - Update `displayName` and `description` to use new string resources.
   - Implement `supportedPacketTypes` / `outgoingPacketTypes` and override
     `onPacketReceived(np: NetworkPacket): Boolean` as needed.
   - Add packet type constants (usually in the plugin class, or
     `NetworkPacket.kt` for shared packet types). They must match the desktop
     plugin's packet types.
   - Override `getUiButtons()` / `getUiMenuEntries()` if the plugin needs UI
     actions. Button callbacks receive the parent `Activity`.
   - If the plugin needs permissions, override `requiredPermissions` /
     `optionalPermissions` and optionally `permissionExplanationDialog`
     returning a `PluginDialogSpec`. The Compose UI layer renders it through
     `PluginDialogHost`.
   - Plugins are instantiated and discarded freely; do not register listeners,
     start threads or acquire resources in the constructor. Do that in
     `onCreate()` and clean up in `onDestroy()`.
4. Add string resources in `src/main/res/values/strings.xml` (for example
   `pref_plugin_myplugin` and `pref_plugin_myplugin_desc`).
5. Optional: add plugin settings (Jetpack Compose):
   - Set `override val hasSettings: Boolean = true`.
   - Choose `settingsScope` (`PER_DEVICE`, `PER_PLUGIN` or the legacy
     `APP_WIDE`) so `plugin.preferences` points to the right
     `SharedPreferences` file.
   - Add a Compose screen under
     `src/main/java/org/kde/kdeconnect/ui/compose/screen/pluginsettings/`.
     Reuse `ui/compose/preferences/` (`PreferenceRow`,
     `SwitchPreferenceRow`, `ListPreferenceRow`, `SliderPreferenceRow`,
     `EditTextPreferenceRow`, `rememberPreferencesVersion`,
     `rememberBooleanPreference`, etc.).
   - Register the screen in `PluginSettingsContent(...)` inside
     `PluginSettingsRoute.kt` (match the plugin class or `pluginKey`).
   - Keep existing `SharedPreferences` keys/default values compatible if the
     plugin previously had settings.
6. Add a Compose screen/activity if the plugin has its own UI. Prefer
   `ComposeActivity` + `setContent { KdeTheme { ... } }`; if the screen is
   launched externally or has special window requirements it can remain a
   separate activity, otherwise it can be a route in `MainRoutes` /
   `KdeConnectApp`.
7. Add unit tests under `src/test/java/org/kde/kdeconnect/plugins/myplugin/`
   when possible (JUnit + MockK/Robolectric are already configured).
8. Update `docs/plugins.md` with the new plugin entry.

For the desktop client (project kdeconnect-kde):
--------------------------------------

1. Enter the `plugins` directory.
2. Copy `ping` under a new name (for example `myplugin`).
3. Add `add_subdirectory(myplugin)` to `CMakeLists.txt` after the other
   `add_subdirectory` calls.
4. Enter the new plugin directory and edit `CMakeLists.txt` replacing `ping`
   with `myplugin`.
5. Rename the other files in this directory replacing `ping` with `myplugin`.
6. Write a description of your plugin into `README`.
7. Edit `mypluginplugin.cpp` and `mypluginplugin.h`:
   - Change the license header.
   - Replace `ping`/`PingPlugin`/`PING` with your plugin's names.
8. Edit `kdeconnect_myplugin.desktop`:
   - Replace `ping` with `myplugin`.
   - Change name, description, icon, author, email, version, website, license.
   - Remove all translations.
   - Set `X-KDEConnect-SupportedPacketType` and
     `X-KDEConnect-OutgoingPacketType` to the packet types your plugin receives
     and sends. They must match the constants used in the Android plugin.
9. Implement the plugin logic. Now you have a skeleton for both Android and
   desktop.
