/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Test

/** The visual system and the contract of the screens. */
class ComposeRulesTest {

    @Test
    fun `colors come from the theme`() = checkRule { source ->
        if (source.isIn("core/designsystem/theme")) return@checkRule null
        source.find(Regex("""(?<!\w)Color(\(\s*(0x\w+|\d)|\.(?!Unspecified\b|Transparent\b)[A-Z]\w+)"""))
    }

    @Test
    fun `shapes come from the tokens`() = checkRule(
        listOf(
            "feature/media/presentation/lyrics/components/LyricsCard.kt",
            "feature/media/presentation/player/components/PlayerButtonRow.kt",
            "feature/media/presentation/player/components/TransportButton.kt",
            "feature/media/presentation/video/components/VideoStage.kt",
        ).associateWith { "its radius is animated between two values" },
    ) { source ->
        if (source.isIn("core/designsystem")) return@checkRule null
        source.find(Regex("""\b(Absolute)?(RoundedCorner|CutCorner|Circle)Shape\b"""))
    }

    @Test
    fun `each shell has one Scaffold and the screens have none`() = checkRule(
        mapOf(
            "core/designsystem/showcase/ShowcaseActivity.kt" to "the catalog of components, only in the debug version",
            "core/ui/shell/StandaloneShell.kt" to "the shell of the activities that other apps open",
            "feature/findmyphone/presentation/FindMyPhoneScreen.kt" to "it's alone over the lock screen",
            "feature/media/presentation/player/PlayerScreen.kt" to "it fills the window with a theme of its own",
            "feature/navigation/wrappers/MainShell.kt" to "the shell of the app",
        ),
    ) { source -> source.find(Regex("""\b\w*Scaffold\s*[({]""")) }

    @Test
    fun `text fields are filled and come from the design system`() = checkRule(
        mapOf(
            "core/designsystem/components/KdeTextField.kt" to "the one that the others use",
            "feature/remoteinput/presentation/touchpad/components/KeyCaptureField.kt" to
                "invisible: it only brings up the keyboard to send its keys",
        ),
    ) { source -> source.find(Regex("""\b(Outlined|Basic)?(Secure)?TextField(Defaults)?\b""")) }

    @Test
    fun `top bars have a single height`() = checkRule { source ->
        source.find(Regex("""\b(Large|Medium|TwoRows)\w*TopAppBar\b"""))
    }

    @Test
    fun `a screen only gets its state and what to do with the actions`() = checkRule { source ->
        source.find(Regex("""fun \w+Screen\([^)]*ViewModel"""))
    }

    @Test
    fun `a screen has a preview`() = checkRule { source ->
        val screen = Regex("""@Composable\s+(?:internal )?fun (\w+Screen)\(""").find(source.body)?.groupValues?.get(1)
        screen?.takeUnless { source.path.startsWith("feature/navigation") || Regex("Preview").containsMatchIn(source.body) }
            ?.let { "$it has none" }
    }

    @Test
    fun `dependencies come in through the Root`() = checkRule(
        mapOf(
            "app/navigation/KdeConnectApp.kt" to "the Root of the whole app",
            "app/plugins/PluginPermissionDialog.kt" to "the Root of a dialog, which has no screen",
            "feature/media/presentation/catalog/components/RememberCatalogPicture.kt" to
                "loads a picture as AsyncImage would, with what the app uses to read them",
            "feature/pluginsettings/presentation/settings/PluginSettingsPanel.kt" to
                "the Root of a panel that goes inside the screens of other features",
        ),
    ) { source ->
        source.takeUnless { it.name.endsWith("Root") }?.find(Regex("""\bkoin(Inject|ViewModel)\b"""))
    }

    @Test
    fun `what a screen remembers is only how it looks`() = checkRule(
        mapOf(
            "feature/about/presentation/easteregg/EasterEggScreen.kt" to "which icon the joke shows",
            "feature/device/presentation/DeviceRoot.kt" to "the open menu and the open dialog",
            "feature/devicelist/presentation/DeviceListRoot.kt" to "the permission whose system dialog is open",
            "feature/media/presentation/player/PlayerScreen.kt" to "how far the picker is from its place",
            "feature/media/presentation/video/CinemaScreen.kt" to "the touches that keep the controls in sight",
            "feature/pluginsettings/presentation/touchpad/TouchpadSettingsScreen.kt" to "the slider while it's dragged",
            "feature/remoteinput/presentation/digitizer/DigitizerRoot.kt" to "whether a finger is on the screen",
        ),
    ) { source ->
        if (source.layer != "presentation" || !Regex("(Root|Screen)$").containsMatchIn(source.name)) return@checkRule null
        source.find(Regex("""\bmutable(Int|Long|Float|Double)?State\w*Of\b"""))
    }
}
