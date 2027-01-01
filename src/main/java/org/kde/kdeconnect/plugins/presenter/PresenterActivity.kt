/*
 * SPDX-FileCopyrightText: 2023 Dmitry Yudin <dgyudin@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.presenter

import org.kde.kdeconnect.ui.compose.KdeMenuItem
import android.content.SharedPreferences
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.text.format.DateUtils
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.media.VolumeProviderCompat
import kotlinx.coroutines.delay
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.ui.compose.KdeOverflowMenu
import org.kde.kdeconnect.ui.compose.KdeTheme
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect_tp.R
import kotlin.time.Duration.Companion.milliseconds
import org.kde.kdeconnect.ui.compose.icons.AppIcons

private const val VOLUME_UP = 1
private const val VOLUME_DOWN = -1

class PresenterActivity : ComposeActivity(), SensorEventListener, OnSharedPreferenceChangeListener {

    private val offScreenControlsSupported = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA
    private val mediaSession by lazy {
        if (offScreenControlsSupported) MediaSessionCompat(this, "kdeconnect") else null
    }
    private lateinit var plugin : PresenterPlugin
    private var prefsApplied = false
    private var volumeKeys = false
    private lateinit var prefs: SharedPreferences
    private var sensitivity = 0.03f
    private var zoomControlsVisible by mutableStateOf(false)
    private var timerVisible by mutableStateOf(false)

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_GYROSCOPE) {
            val xPos = -event.values[2] * sensitivity
            val yPos = -event.values[0] * sensitivity

            plugin.sendPointer(xPos, yPos)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // ignored
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        plugin = KdeConnect.getInstance().getDevicePlugin<PresenterPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))
            ?: return finish()

        prefs = plugin.preferences
        prefs.registerOnSharedPreferenceChangeListener(this)
        applyPrefs()

        setContent {
            val deviceName by plugin.device.nameFlow.collectAsStateWithLifecycle()
            val isReachable by plugin.device.isReachableFlow.collectAsStateWithLifecycle()
            PresenterScreen(deviceName, isReachable)
        }
        createMediaSession()
    }

    override fun onDestroy() {
        if (::prefs.isInitialized) {
            prefs.unregisterOnSharedPreferenceChangeListener(this)
        }
        mediaSession?.release()
        super.onDestroy()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // Only override dispatchKeyEvent if offScreenControls is not supported
        if (offScreenControlsSupported){
            return super.dispatchKeyEvent(event)
        }

        val keyCode = event.keyCode
        val action = event.action
        if (volumeKeys) {
            if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && action == KeyEvent.ACTION_UP) {
                plugin.sendPrevious()
            } else if (keyCode == KeyEvent.KEYCODE_VOLUME_UP && action == KeyEvent.ACTION_UP) {
                plugin.sendNext()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun createMediaSession() {
        if (volumeKeys){
            mediaSession?.setPlaybackState(
                PlaybackStateCompat.Builder().setState(PlaybackStateCompat.STATE_PLAYING, 0, 0f).build()
            )
            mediaSession?.setPlaybackToRemote(volumeProvider)
            mediaSession?.setActive(true)
        }
    }

    private val volumeProvider = object : VolumeProviderCompat(VOLUME_CONTROL_RELATIVE, 0, 0) {
        override fun onAdjustVolume(direction: Int) {
            if (direction == VOLUME_UP) {
                plugin.sendNext()
            } else if (direction == VOLUME_DOWN) {
                plugin.sendPrevious()
            }
        }
    }

    override fun onSharedPreferenceChanged(
        sharedPreferences: SharedPreferences?,
        key: String?
    ) {
        if (prefsApplied) prefsApplied = false
    }

    private fun applyPrefs() {
        if (prefsApplied) return

        var scrollSensitivity = prefs.getInt(getString(R.string.pref_presenter_sensitivity), 50)
        scrollSensitivity += 10 // Do not allow near-zero sensitivity
        sensitivity = ((scrollSensitivity / 100f)/10f)*(6f/10f)

        volumeKeys = prefs.getBoolean(getString(R.string.pref_presenter_enable_volume_keys), true)

        prefsApplied = true
    }

    @Preview
    @Composable
    private fun PresenterScreenPreview() {
        PresenterScreen("TestDevice", isReachable = true)
    }

    @Composable
    private fun PresenterScreen(deviceName: String, isReachable: Boolean) {

        val sensorManager = LocalContext.current.getSystemService<SensorManager>()
        val haptics = LocalHapticFeedback.current

        KdeTheme(this) {
            Scaffold(
                topBar = {
                    PresenterAppBar(
                        subTitle = if (volumeKeys) stringResource(R.string.presenter_volume_keys_subtitle) else deviceName
                    )
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (timerVisible) PresentationTimer(onClose = { timerVisible = false })
                    if (zoomControlsVisible) ZoomControls(onClose = { zoomControlsVisible = false })
                    // Huge primary "Next slide" button: 320dp tall, 64dp corners.
                    Button(
                        onClick = {
                            plugin.sendNext()
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        shape = RoundedCornerShape(64.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = AppIcons.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.size(72.dp),
                            )
                            Text(
                                text = stringResource(R.string.presenter_next_slide),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                plugin.sendPrevious()
                                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp),
                            shape = RoundedCornerShape(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                        ) {
                            Icon(
                                imageVector = AppIcons.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.presenter_back),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        if (sensorManager != null) Button(
                            onClick = {},
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp)
                                .pointerInteropFilter { event ->
                                    when (event.action) {
                                        MotionEvent.ACTION_DOWN -> {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            sensorManager.registerListener(
                                                this@PresenterActivity,
                                                sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE),
                                                SensorManager.SENSOR_DELAY_GAME
                                            )
                                        }

                                        MotionEvent.ACTION_UP -> {
                                            haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                            sensorManager.unregisterListener(this@PresenterActivity)
                                            plugin.stopPointer()
                                            false
                                        }
                                        else -> false
                                    }
                                },
                            shape = RoundedCornerShape(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            ),
                        ) {
                            Icon(
                                imageVector = AppIcons.Mouse,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.presenter_hold_to_point),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }

                DeviceDisconnectedOverlay(isReachable, Modifier.padding(it))
            }
        }
    }

    @Composable
    private fun PresenterAppBar(subTitle: String) {
        KdeTopAppBar(
            title = stringResource(R.string.presenter_title),
            subTitle = subTitle,
            navIconOnClick = { onBackPressedDispatcher.onBackPressed() },
            navIconDescription = getString(R.string.navigate_up),
            actions = {
                KdeOverflowMenu(
                    items = listOf(
                        KdeMenuItem(stringResource(R.string.presenter_fullscreen)) { plugin.sendFullscreen() },
                        KdeMenuItem(stringResource(R.string.presenter_exit)) { plugin.sendEsc() },
                        KdeMenuItem(stringResource(R.string.presenter_show_timer)) { timerVisible = true },
                        KdeMenuItem(stringResource(R.string.presenter_change_zoom)) { zoomControlsVisible = true },
                    ),
                )
            }
        )
    }

    @Composable
    private fun PresentationTimer(onClose: () -> Unit) {
        var elapsedMillis by rememberSaveable { mutableLongStateOf(0L) }
        var running by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(running) {
            // Count from the clock instead of adding up delays, so the time doesn't drift
            val startedAt = SystemClock.elapsedRealtime() - elapsedMillis
            while (running) {
                elapsedMillis = SystemClock.elapsedRealtime() - startedAt
                delay(200.milliseconds)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = DateUtils.formatElapsedTime(elapsedMillis / 1000),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.displaySmall,
            )
            IconButton(onClick = { running = !running }) {
                if (running) {
                    Icon(AppIcons.Pause, stringResource(R.string.mpris_pause))
                } else {
                    Icon(AppIcons.PlayArrow, stringResource(R.string.mpris_play))
                }
            }
            IconButton(onClick = {
                running = false
                elapsedMillis = 0
            }) {
                Icon(AppIcons.Refresh, stringResource(R.string.presenter_reset_timer))
            }
            IconButton(onClick = onClose) {
                Icon(AppIcons.Close, stringResource(R.string.close))
            }
        }
    }

    @Composable
    private fun ZoomControls(onClose: () -> Unit) {
        val haptics = LocalHapticFeedback.current
        val zoomOutDescription = stringResource(R.string.presenter_zoom_out)
        val zoomInDescription = stringResource(R.string.presenter_zoom_in)

        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.presenter_zoom),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
                IconButton(onClick = onClose) {
                    Icon(AppIcons.Close, stringResource(R.string.close))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Button(
                    onClick = {
                        plugin.sendZoomOut()
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .semantics { contentDescription = zoomOutDescription },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(),
                ) {
                    Text("−", style = MaterialTheme.typography.displaySmall)
                }
                Button(
                    onClick = {
                        plugin.sendZoomIn()
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .semantics { contentDescription = zoomInDescription },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(),
                ) {
                    Text("+", style = MaterialTheme.typography.displaySmall)
                }
            }
        }
    }

    companion object {
        const val EXTRA_DEVICE_ID = "deviceId"
    }
}
