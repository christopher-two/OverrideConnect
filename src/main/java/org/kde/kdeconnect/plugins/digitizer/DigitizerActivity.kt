/*
 * SPDX-FileCopyrightText: 2025 Martin Sh <hemisputnik@proton.me>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.digitizer

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.OnBackPressedCallback
import androidx.activity.addCallback
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.ui.PluginSettingsActivity
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.ui.compose.preferences.rememberBooleanPreference
import org.kde.kdeconnect.ui.compose.preferences.rememberStringPreference
import org.kde.kdeconnect_tp.R
import kotlin.math.roundToInt

class DigitizerActivity : ComposeActivity() {

    private lateinit var fullscreenBackCallback: OnBackPressedCallback
    private lateinit var plugin: DigitizerPlugin

    private var isFullscreen by mutableStateOf(false)
    private var drawButtonEnabled by mutableStateOf(false)
    private var fingerTouchEventsEnabled by mutableStateOf(false)
    private var padWidth = 0
    private var padHeight = 0
    private var isStarted = false
    private var sessionStarted = false
    private var sessionWidth = 0
    private var sessionHeight = 0

    private fun enableFullscreen() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        isFullscreen = true
        fullscreenBackCallback.isEnabled = true
    }

    private fun disableFullscreen() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
        windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
        isFullscreen = false
        fullscreenBackCallback.isEnabled = false
    }

    private fun startSessionWithSize(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        if (sessionStarted && width == sessionWidth && height == sessionHeight) return
        if (sessionStarted) {
            plugin.endSession()
            sessionStarted = false
        }
        plugin.startSession(
            width,
            height,
            (resources.displayMetrics.xdpi * INCHES_TO_MM).roundToInt(),
            (resources.displayMetrics.ydpi * INCHES_TO_MM).roundToInt(),
        )
        sessionStarted = true
        sessionWidth = width
        sessionHeight = height
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        plugin = KdeConnect.getInstance().getDevicePlugin<DigitizerPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))
            ?: return finish()

        fullscreenBackCallback = onBackPressedDispatcher.addCallback(this) {
            disableFullscreen()
        }
        fullscreenBackCallback.isEnabled = false

        setComposeContent {
            val context = LocalContext.current
            val deviceName by plugin.device.nameFlow.collectAsStateWithLifecycle()
            val isReachable by plugin.device.isReachableFlow.collectAsStateWithLifecycle()
            val prefs = plugin.preferences

            val hideDrawButton = rememberBooleanPreference(
                prefs,
                context.getString(R.string.digitizer_preference_key_hide_draw_button),
                false,
            )
            val drawButtonSide = rememberStringPreference(
                prefs,
                context.getString(R.string.digitizer_preference_key_draw_button_side),
                context.getString(R.string.digitizer_preference_value_default_draw_button_side),
            )

            val buttonAlignment = when (drawButtonSide) {
                "top_left" -> Alignment.TopStart
                "top_right" -> Alignment.TopEnd
                "bottom_right" -> Alignment.BottomEnd
                else -> Alignment.BottomStart
            }

            val padBackgroundColor = MaterialTheme.colorScheme.surfaceContainer
            val padLineColor = MaterialTheme.colorScheme.outlineVariant

            Scaffold(
                topBar = {
                    if (!isFullscreen) {
                        KdeTopAppBar(
                            title = stringResource(R.string.pref_plugin_digitizer),
                            subTitle = deviceName,
                            navIcon = Icons.AutoMirrored.Filled.ArrowBack,
                            navIconDescription = stringResource(R.string.navigate_up),
                            navIconOnClick = { onBackPressedDispatcher.onBackPressed() },
                            actions = {
                                IconButton(onClick = { enableFullscreen() }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_open_in_full_24dp),
                                        contentDescription = stringResource(R.string.enable_fullscreen),
                                    )
                                }
                                IconButton(onClick = {
                                    context.startActivity(
                                        PluginSettingsActivity.createIntent(
                                            context,
                                            plugin.device.deviceId,
                                            DigitizerPlugin::class.java.simpleName,
                                        )
                                    )
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_settings_24dp),
                                        contentDescription = stringResource(R.string.device_menu_plugins),
                                    )
                                }
                            },
                        )
                    }
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    DrawingPad(
                        backgroundColor = padBackgroundColor,
                        lineColor = padLineColor,
                        fingerTouchEventsEnabled = fingerTouchEventsEnabled,
                        onToolEvent = { event -> plugin.reportEvent(event) },
                        onFingerTouch = { touching -> onFingerTouchEvent(touching) },
                        onTouchEnded = { fingerTouchEventsEnabled = false },
                        onSizeChanged = { size: IntSize ->
                            padWidth = size.width
                            padHeight = size.height
                            if (isStarted) {
                                startSessionWithSize(size.width, size.height)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (!hideDrawButton) {
                        FloatingActionButton(
                            onClick = {},
                            modifier = Modifier
                                .align(buttonAlignment)
                                .padding(16.dp)
                                .alpha(if (drawButtonEnabled) 1f else 0.38f)
                                .pointerInteropFilter { event ->
                                    if (!drawButtonEnabled) {
                                        return@pointerInteropFilter false
                                    }
                                    when (event.action) {
                                        MotionEvent.ACTION_DOWN -> {
                                            fingerTouchEventsEnabled = true
                                            true
                                        }

                                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                            fingerTouchEventsEnabled = false
                                            true
                                        }

                                        else -> false
                                    }
                                },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_finger_24dp),
                                contentDescription = stringResource(R.string.digitizer_draw_button),
                            )
                        }
                    }

                    DeviceDisconnectedOverlay(isReachable = isReachable)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        isStarted = true
        if (padWidth > 0 && padHeight > 0) {
            startSessionWithSize(padWidth, padHeight)
        }
    }

    override fun onStop() {
        isStarted = false
        if (::plugin.isInitialized && sessionStarted) {
            plugin.endSession()
            sessionStarted = false
        }
        super.onStop()
    }

    private fun onFingerTouchEvent(touching: Boolean) {
        drawButtonEnabled = touching
    }

    companion object {
        const val EXTRA_DEVICE_ID = "deviceId"
        private const val INCHES_TO_MM = 0.0393701
    }
}
