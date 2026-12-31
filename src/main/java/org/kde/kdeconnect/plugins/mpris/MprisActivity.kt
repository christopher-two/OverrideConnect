/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import org.kde.kdeconnect.ui.compose.KdeMenuItem
import org.kde.kdeconnect.ui.compose.KdeDropdownMenu
import android.os.Bundle
import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.helpers.DEFAULT_MAX_VOLUME
import org.kde.kdeconnect.helpers.DEFAULT_VOLUME_STEP
import org.kde.kdeconnect.helpers.calculateNewVolume
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumeScreen
import org.kde.kdeconnect.plugins.systemvolume.getDefaultSink
import org.kde.kdeconnect.ui.PluginSettingsActivity
import org.kde.kdeconnect.ui.compose.KdeToggleGroup
import org.kde.kdeconnect.ui.compose.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

class MprisActivity : ComposeActivity() {

    private lateinit var plugin: MprisPlugin
    private var selectedTab by mutableIntStateOf(0)
    private var currentPlayer by mutableStateOf<MprisPlugin.MprisPlayer?>(null)
    private var systemVolumePlugin: SystemVolumePlugin? = null

    private fun handleVolumeKey(up: Boolean) {
        if (selectedTab == 0) {
            val player = currentPlayer ?: return
            val step = if (up) DEFAULT_VOLUME_STEP else -DEFAULT_VOLUME_STEP
            val newVolume = calculateNewVolume(player.volume, DEFAULT_MAX_VOLUME, step)
            if (player.volume != newVolume) {
                player.sendSetVolume(newVolume)
            }
        } else {
            val volumePlugin = systemVolumePlugin ?: return
            val defaultSink = getDefaultSink(volumePlugin) ?: return
            val newVolume = calculateNewVolume(defaultSink.volume, defaultSink.maxVolume, if (up) 5 else -5)
            if (defaultSink.volume != newVolume) {
                volumePlugin.sendVolume(defaultSink.name, newVolume)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                handleVolumeKey(true)
                true
            }

            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                handleVolumeKey(false)
                true
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN -> true
            else -> super.onKeyUp(keyCode, event)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        plugin = KdeConnect.getInstance().getDevicePlugin<MprisPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))
            ?: return finish()
        val initialPlayer = intent.getStringExtra(EXTRA_PLAYER) ?: ""
        intent.removeExtra(EXTRA_PLAYER)
        systemVolumePlugin = plugin.device.getPlugin<SystemVolumePlugin>()

        setComposeContent {
            val context = LocalContext.current
            val deviceName by plugin.device.nameFlow.collectAsStateWithLifecycle()
            val isReachable by plugin.device.isReachableFlow.collectAsStateWithLifecycle()
            val currentTab = selectedTab

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            // Single row: the Playing / Volume segmented toggle sits in the middle
                            KdeToggleGroup(
                                options = listOf(
                                    stringResource(R.string.mpris_tab_playing),
                                    stringResource(R.string.mpris_tab_volume),
                                ),
                                selectedIndex = currentTab,
                                onSelect = { selectedTab = it },
                            )
                        },
                        navigationIcon = {
                            FilledIconButton(
                                onClick = { finish() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Icon(AppIcons.ArrowBack, stringResource(R.string.navigate_up))
                            }
                        },
                        actions = {
                            var menuExpanded by remember { mutableStateOf(false) }
                            Box {
                                FilledIconButton(
                                    onClick = { menuExpanded = true },
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceBright,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                ) {
                                    Icon(AppIcons.MoreVert, stringResource(R.string.overflow_menu))
                                }
                                val target = currentPlayer
                                val openUrlLabel = stringResource(R.string.mpris_open_url)
                                KdeDropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    items = listOfNotNull(
                                        if (target?.getHttpUrl().isNullOrEmpty()) {
                                            null
                                        } else {
                                            KdeMenuItem(openUrlLabel) {
                                                menuExpanded = false
                                                openPlayerUrl(context, target)
                                            }
                                        },
                                        KdeMenuItem(stringResource(R.string.device_menu_plugins)) {
                                            menuExpanded = false
                                            context.startActivity(
                                                PluginSettingsActivity.createIntent(
                                                    context,
                                                    plugin.device.deviceId,
                                                    MprisPlugin::class.java.simpleName,
                                                )
                                            )
                                        },
                                    ),
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            scrolledContainerColor = MaterialTheme.colorScheme.background,
                        ),
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    if (currentTab == 0) {
                        MprisNowPlayingScreen(
                            plugin = plugin,
                            initialPlayerName = initialPlayer,
                            onTargetPlayerChanged = { currentPlayer = it },
                        )
                    } else {
                        systemVolumePlugin?.let { volumePlugin ->
                            SystemVolumeScreen(plugin = volumePlugin)
                        }
                    }
                    DeviceDisconnectedOverlay(isReachable = isReachable)
                }
            }
        }
    }

    companion object {
        const val EXTRA_DEVICE_ID: String = "deviceId"
        const val EXTRA_PLAYER: String = "player"
        const val MENU_OPEN_SETTINGS: Int = 1
        const val MENU_OPEN_URL: Int = 2
    }
}
