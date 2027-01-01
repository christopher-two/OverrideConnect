/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.share

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.content.IntentCompat
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.helpers.IntentHelper
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.extensions.device.toUiModel
import org.kde.kdeconnect.ui.compose.model.device.DeviceUiModel
import org.kde.kdeconnect.ui.compose.screen.share.ShareScreen
import org.kde.kdeconnect.ui.compose.screen.share.SharedContent
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.helpers.DefaultPreferences
import org.kde.kdeconnect.ui.compose.icons.AppIcons

class ShareActivity : ComposeActivity() {

    private var isRefreshing by mutableStateOf(value = false)
    private var uiDevices by mutableStateOf<List<DeviceUiModel>>(value = emptyList())
    private var intentHasUrl by mutableStateOf(value = false)
    private var sharedContent by mutableStateOf<SharedContent?>(value = null)
    private var shareStarted = false

    private fun refreshDevicesAction() {
        isRefreshing = true

        BackgroundService.ForceRefreshConnections(context = this)

        lifecycleScope.launch {
            delay(1500)
            isRefreshing = false
        }
    }

    private fun updateDeviceList() {
        val intent = intent
        val action = intent.action
        if (Intent.ACTION_SEND != action && Intent.ACTION_SEND_MULTIPLE != action) {
            finish()
            return
        }
        val devices = KdeConnect.getInstance().devices.values
        this.intentHasUrl = IntentHelper.parseIntentUrls(intent).isNotEmpty()
        val sharePluginKey = Plugin.getPluginKey(SharePlugin::class.java)
        this.uiDevices = devices
            .filter { device -> device.isPaired && (intentHasUrl || device.isReachable) && device.isPluginEnabled(sharePluginKey) }
            .map { it.toUiModel() }
    }

    private fun shareToDeviceAndFinish(
        deviceId: String,
        intent: Intent
    ) {
        // Prevent sharing twice
        if (shareStarted) return
        shareStarted = true

        val device = KdeConnect.getInstance().getDevice(id = deviceId)
        if (device == null) {
            Toast.makeText(this, getString(R.string.unknown_device), Toast.LENGTH_LONG).show()
            finish()
        } else if (!device.isReachable) {
            // Store the URL to be delivered once device becomes online
            val urls = IntentHelper.parseIntentUrls(intent)
            if (urls.isNotEmpty()) {
                storeUrlForFutureDelivery(device, urls.toSet())
            } else {
                Toast.makeText(this, getString(R.string.error_not_reachable), Toast.LENGTH_LONG).show()
            }
            finish()
        } else {
            device.getPlugin<SharePlugin>()?.share(intent) {
                runOnUiThread(this::finish)
            } ?: finish()
        }
    }

    private fun storeUrlForFutureDelivery(
        device: Device,
        urls: Set<String>
    ) {
        val mSharedPrefs = DefaultPreferences.get(this)
        val key = KEY_UNREACHABLE_URL_LIST + device.deviceId
        val existingUrls = mSharedPrefs.getStringSet(key, null) ?: emptySet()
        mSharedPrefs.edit { putStringSet(key, urls + existingUrls) }
        Toast.makeText(this, getString(R.string.unreachable_share_toast), Toast.LENGTH_LONG).show()
    }

    /** Describes the incoming URL, text or files for the "what is being shared" card. */
    private fun readSharedContent(intent: Intent): SharedContent? {
        val urls = IntentHelper.parseIntentUrls(intent)
        if (urls.isNotEmpty()) {
            val first = urls.first()
            return SharedContent(
                icon = AppIcons.Language,
                title = Uri.parse(first).host ?: first,
                subtitle = urls.joinToString(" "),
            )
        }

        val uris = if (Intent.ACTION_SEND_MULTIPLE == intent.action) {
            IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
        } else {
            listOfNotNull(IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java))
        }
        if (uris.isNotEmpty()) {
            val firstName = displayName(uris.first()) ?: uris.first().lastPathSegment ?: ""
            return SharedContent(
                icon = AppIcons.Upload,
                title = firstName,
                subtitle = resources.getQuantityString(R.plurals.share_files_count, uris.size, uris.size),
            )
        }

        val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
        if (!text.isNullOrEmpty()) {
            return SharedContent(
                icon = AppIcons.EditNote,
                title = text.lineSequence().first(),
                subtitle = text.replace('\n', ' '),
            )
        }
        return null
    }

    private fun displayName(uri: Uri): String? = runCatching {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sharedContent = readSharedContent(intent)
        shareStarted = savedInstanceState?.getBoolean(KEY_SHARE_STARTED) ?: false

        setComposeContent {
            Scaffold(
                topBar = {
                    KdeTopAppBar(
                        title = stringResource(R.string.share_to),
                        navIcon = AppIcons.ArrowBack,
                        navIconDescription = stringResource(R.string.navigate_up),
                        navIconOnClick = { onBackPressedDispatcher.onBackPressed() },
                        actions = {
                            IconButton(onClick = { refreshDevicesAction() }) {
                                Icon(
                                    imageVector = AppIcons.Refresh,
                                    contentDescription = stringResource(R.string.refresh),
                                )
                            }
                        },
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    ShareScreen(
                        devices = uiDevices,
                        sharedContent = sharedContent,
                        intentHasUrl = intentHasUrl,
                        isRefreshing = isRefreshing,
                        onDeviceClick = { deviceId ->
                            shareToDeviceAndFinish(
                                deviceId = deviceId,
                                intent = intent
                            )
                        },
                        onRefresh = { refreshDevicesAction() }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()

        val intent = intent
        var deviceId = intent.getStringExtra(EXTRA_DEVICE_ID)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && deviceId == null) {
            deviceId = intent.getStringExtra(Intent.EXTRA_SHORTCUT_ID)
        }

        if (deviceId != null) {
            shareToDeviceAndFinish(deviceId, intent)
        } else {
            KdeConnect.getInstance().addDeviceListChangedCallback("ShareActivity") {
                runOnUiThread { updateDeviceList() }
            }
            BackgroundService.ForceRefreshConnections(context = this) // force a network re-discover
            updateDeviceList()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SHARE_STARTED, shareStarted)
    }

    override fun onStop() {
        KdeConnect.getInstance().removeDeviceListChangedCallback("ShareActivity")
        super.onStop()
    }

    companion object {
        const val EXTRA_DEVICE_ID = "deviceId"
        private const val KEY_UNREACHABLE_URL_LIST = "key_unreachable_url_list"
        private const val KEY_SHARE_STARTED = "share_started"
    }
}
