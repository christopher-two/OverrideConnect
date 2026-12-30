/*
 * SPDX-FileCopyrightText: 2014 Ahmed I. Khalil <ahmedibrahimkhali@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.mousepad

import android.content.Intent
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.GestureDetector
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.ui.PluginSettingsActivity
import org.kde.kdeconnect.ui.compose.KdeDropdownMenuItem
import org.kde.kdeconnect.ui.compose.KdeOverflowMenu
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect_tp.R
import kotlin.math.abs
import kotlin.math.pow

class MousePadActivity :
    ComposeActivity(),
    GestureDetector.OnGestureListener,
    GestureDetector.OnDoubleTapListener,
    MousePadGestureDetector.OnGestureListener,
    SensorEventListener,
    SharedPreferences.OnSharedPreferenceChangeListener {

    private lateinit var plugin: MousePadPlugin

    private var mPrevX: Float = 0f
    private var mPrevY: Float = 0f
    private var dragging: Boolean = false
    private var maybeDragging: Boolean = false
    private var accumulatedDragDistance2: Float = 0.0f
    private var mCurrentSensitivity: Float = 1.0f
    private var displayDpiMultiplier: Float = 1.0f
    private var scrollDirection: Int = 1
    private var scrollCoefficient: Double = 1.0
    private var allowGyro: Boolean = false
    private var gyroEnabled: Boolean = false
    private var doubleTapDragEnabled: Boolean = false
    private var gyroscopeSensitivity: Int = 100
    private var fingerDown: Boolean = false
    private var isScrolling: Boolean = false
    private var accumulatedDistanceX: Double = 0.0
    private var accumulatedDistanceY: Double = 0.0
    private var pendingShowKeyboard: Boolean = false
    private var keyboardShown: Boolean = false
    private var focusRequester: FocusRequester? = null
    private var softwareKeyboardController: androidx.compose.ui.platform.SoftwareKeyboardController? = null

    private var mouseButtonsEnabled by mutableStateOf(true)
    private var infoTextRes by mutableIntStateOf(R.string.mousepad_info)

    private lateinit var mDetector: GestureDetector
    private var mSensorManager: SensorManager? = null
    private lateinit var mMousePadGestureDetector: MousePadGestureDetector
    private lateinit var mPointerAccelerationProfile: PointerAccelerationProfile

    private val mouseDelta = PointerAccelerationProfile.MouseDelta() // to be reused on every touch move event

    private var prefsApplied: Boolean = false

    private enum class ClickType {
        LEFT,
        RIGHT,
        MIDDLE,
        NONE;

        companion object {
            fun fromString(s: String?): ClickType {
                return when (s) {
                    "left" -> LEFT
                    "right" -> RIGHT
                    "middle" -> MIDDLE
                    else -> NONE
                }
            }
        }
    }

    private var singleTapAction: ClickType = ClickType.NONE
    private var doubleTapAction: ClickType = ClickType.NONE
    private var tripleTapAction: ClickType = ClickType.NONE

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onSensorChanged(event: SensorEvent) {
        if (fingerDown && !dragging) return

        val values = event.values

        var x = -values[2] * 70 * (gyroscopeSensitivity / 100.0f)
        var y = -values[0] * 70 * (gyroscopeSensitivity / 100.0f)

        if (x < 0.25 && x > -0.25) {
            x = 0f
        } else {
            x *= (gyroscopeSensitivity / 100.0f)
        }

        if (y < 0.25 && y > -0.25) {
            y = 0f
        } else {
            y *= (gyroscopeSensitivity / 100.0f)
        }

        plugin.sendMouseDelta(x, y)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        plugin = KdeConnect.getInstance().getDevicePlugin<MousePadPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))
            ?: return finish()

        window.decorView.isHapticFeedbackEnabled = true

        mDetector = GestureDetector(this, this)
        mMousePadGestureDetector = MousePadGestureDetector(this)
        mDetector.setOnDoubleTapListener(this)
        mSensorManager = getSystemService<SensorManager>()

        plugin.preferences.registerOnSharedPreferenceChangeListener(this)

        applyPrefs()

        // Technically xdpi and ydpi should be handled separately,
        // but since ydpi is usually almost equal to xdpi, only xdpi is used for the multiplier.
        displayDpiMultiplier = STANDARD_DPI / resources.displayMetrics.xdpi

        @Suppress("DEPRECATION")
        val decorView = window.decorView
        @Suppress("DEPRECATION")
        decorView.setOnSystemUiVisibilityChangeListener { visibility ->
            if ((visibility and View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                var fullscreenType = 0
                fullscreenType = fullscreenType or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                fullscreenType = fullscreenType or View.SYSTEM_UI_FLAG_FULLSCREEN
                fullscreenType = fullscreenType or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                decorView.systemUiVisibility = fullscreenType
            }
        }

        setComposeContent {
            val deviceName by plugin.device.nameFlow.collectAsStateWithLifecycle()
            val isReachable by plugin.device.isReachableFlow.collectAsStateWithLifecycle()
            val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
            val context = androidx.compose.ui.platform.LocalContext.current
            val focusRequester = remember { FocusRequester() }
            val keyboardController = LocalSoftwareKeyboardController.current

            DisposableEffect(focusRequester, keyboardController) {
                this@MousePadActivity.focusRequester = focusRequester
                this@MousePadActivity.softwareKeyboardController = keyboardController
                onDispose {
                    if (this@MousePadActivity.focusRequester === focusRequester) {
                        this@MousePadActivity.focusRequester = null
                    }
                    if (this@MousePadActivity.softwareKeyboardController === keyboardController) {
                        this@MousePadActivity.softwareKeyboardController = null
                    }
                }
            }

            LaunchedEffect(imeBottom) {
                keyboardShown = imeBottom > 0
            }

            Scaffold(
                topBar = {
                    KdeTopAppBar(
                        title = stringResource(R.string.pref_plugin_mousepad),
                        subTitle = deviceName,
                        navIcon = Icons.AutoMirrored.Filled.ArrowBack,
                        navIconDescription = stringResource(R.string.navigate_up),
                        navIconOnClick = {
                            hideKeyboard()
                            onBackPressedDispatcher.onBackPressed()
                        },
                        actions = {
                            IconButton(onClick = {
                                if (plugin.isKeyboardEnabled) {
                                    toggleKeyboard()
                                } else {
                                    Toast.makeText(context, R.string.mousepad_keyboard_input_not_supported, Toast.LENGTH_SHORT).show()
                                }
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_action_keyboard_24dp),
                                    contentDescription = stringResource(R.string.show_keyboard),
                                )
                            }
                            IconButton(onClick = {
                                if (plugin.isKeyboardEnabled) {
                                    showCompose()
                                } else {
                                    Toast.makeText(context, R.string.mousepad_keyboard_input_not_supported, Toast.LENGTH_SHORT).show()
                                }
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_edit_note_24dp),
                                    contentDescription = stringResource(R.string.open_compose_send),
                                )
                            }
                            IconButton(onClick = {
                                startActivity(
                                    PluginSettingsActivity.createIntent(
                                        context,
                                        plugin.device.deviceId,
                                        MousePadPlugin::class.java.simpleName,
                                    )
                                )
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_settings_24dp),
                                    contentDescription = stringResource(R.string.device_menu_plugins),
                                )
                            }
                            if (!mouseButtonsEnabled) {
                                KdeOverflowMenu { dismiss ->
                                    KdeDropdownMenuItem(
                                        text = stringResource(R.string.right_click),
                                        onClick = {
                                            dismiss()
                                            sendRightClick()
                                        },
                                    )
                                    KdeDropdownMenuItem(
                                        text = stringResource(R.string.middle_click),
                                        onClick = {
                                            dismiss()
                                            sendMiddleClick()
                                        },
                                    )
                                }
                            }
                        },
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .pointerInteropFilter { event -> handleTouchEvent(event) }
                ) {
                    Text(
                        text = stringResource(infoTextRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(12.dp),
                    )

                    KeyCaptureField(
                        deviceId = plugin.device.deviceId,
                        focusRequester = focusRequester,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(1.dp),
                    )

                    if (mouseButtonsEnabled) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(70.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Button(
                                onClick = { sendLeftClick() },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .weight(3f)
                                    .fillMaxHeight(),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.left_click_48dp),
                                    contentDescription = stringResource(R.string.left_click),
                                )
                            }
                            FilledTonalButton(
                                onClick = { sendMiddleClick() },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .semantics { contentDescription = context.getString(R.string.middle_click) },
                            ) {}
                            Button(
                                onClick = { sendRightClick() },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .weight(3f)
                                    .fillMaxHeight(),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.right_click_48dp),
                                    contentDescription = stringResource(R.string.right_click),
                                )
                            }
                        }
                    }

                    DeviceDisconnectedOverlay(isReachable = isReachable)
                }
            }
        }
    }

    override fun onResume() {
        applyPrefs()

        if (allowGyro && !gyroEnabled) {
            mSensorManager?.let {
                it.registerListener(this, it.getDefaultSensor(Sensor.TYPE_GYROSCOPE), SensorManager.SENSOR_DELAY_GAME)
            }
            gyroEnabled = true
        }

        super.onResume()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && pendingShowKeyboard) {
            showKeyboard()
            pendingShowKeyboard = false
        }
    }

    override fun onPause() {
        if (gyroEnabled) {
            mSensorManager?.unregisterListener(this)
            gyroEnabled = false
        }
        super.onPause()
    }

    override fun onStop() {
        if (gyroEnabled) {
            mSensorManager?.unregisterListener(this)
            gyroEnabled = false
        }
        super.onStop()
    }

    override fun onDestroy() {
        if (::plugin.isInitialized) {
            plugin.preferences.unregisterOnSharedPreferenceChangeListener(this)
        }
        focusRequester = null
        softwareKeyboardController = null
        super.onDestroy()
    }

    private fun handleTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> fingerDown = true
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> fingerDown = false
        }
        return onTouchEvent(event)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (mMousePadGestureDetector.onTouchEvent(event)) {
            return true
        }
        if (mDetector.onTouchEvent(event)) {
            return true
        }

        val actionType = event.action

        if (isScrolling) {
            if (actionType == MotionEvent.ACTION_UP) {
                isScrolling = false
            } else {
                return false
            }
        }

        when (actionType) {
            MotionEvent.ACTION_DOWN -> {
                mPrevX = event.x
                mPrevY = event.y
            }

            MotionEvent.ACTION_MOVE -> {
                val mCurrentX = event.x
                val mCurrentY = event.y

                val deltaX = (mCurrentX - mPrevX) * displayDpiMultiplier * mCurrentSensitivity
                val deltaY = (mCurrentY - mPrevY) * displayDpiMultiplier * mCurrentSensitivity

                if (maybeDragging) {
                    accumulatedDragDistance2 += deltaX * deltaX + deltaY * deltaY
                    if (accumulatedDragDistance2 >= MIN_DRAGGING_DISTANCE_SQUARED) {
                        maybeDragging = false
                        dragging = true
                        accumulatedDragDistance2 = 0.0f
                        plugin.sendSingleHold()
                    }
                } else {
                    // Run the mouse delta through the pointer acceleration profile
                    mPointerAccelerationProfile.touchMoved(deltaX, deltaY, event.eventTime)
                    mPointerAccelerationProfile.commitAcceleratedMouseDelta(mouseDelta)

                    plugin.sendMouseDelta(mouseDelta.x, mouseDelta.y)
                }

                mPrevX = mCurrentX
                mPrevY = mCurrentY
            }

            MotionEvent.ACTION_UP -> {
                if (doubleTapDragEnabled && maybeDragging) {
                    maybeDragging = false
                    accumulatedDragDistance2 = 0.0f
                    plugin.sendDoubleClick()
                }
            }
        }
        return true
    }

    override fun onDown(e: MotionEvent): Boolean = false

    override fun onShowPress(e: MotionEvent) {
        // From GestureDetector, left empty
    }

    override fun onSingleTapUp(e: MotionEvent): Boolean = false

    override fun onGenericMotionEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_SCROLL) {
            val distanceY = e.getAxisValue(MotionEvent.AXIS_VSCROLL)
            val distanceX = e.getAxisValue(MotionEvent.AXIS_HSCROLL)

            accumulatedDistanceX += distanceX
            accumulatedDistanceY += distanceY

            if (abs(accumulatedDistanceX) > MIN_DISTANCE_TO_SEND_SCROLL || abs(accumulatedDistanceY) > MIN_DISTANCE_TO_SEND_SCROLL) {
                sendScroll(accumulatedDistanceX, accumulatedDistanceY)
                accumulatedDistanceX = 0.0
                accumulatedDistanceY = 0.0
            }
        }

        return super.onGenericMotionEvent(e)
    }

    override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
        // If only one thumb is used then cancel the scroll gesture
        if (e2.pointerCount <= 1) {
            return false
        }

        isScrolling = true

        var filteredDistanceX = distanceX
        var filteredDistanceY = distanceY

        val absX = abs(filteredDistanceX)
        val absY = abs(filteredDistanceY)

        // Suppress minor perpendicular motion near either axis while preserving
        // deliberate diagonal scrolling.
        if (absX < absY * DIRECTION_LOCK_RATIO) {
            filteredDistanceX = 0f
        } else if (absY < absX * DIRECTION_LOCK_RATIO) {
            filteredDistanceY = 0f
        }

        accumulatedDistanceX += filteredDistanceX * scrollCoefficient
        accumulatedDistanceY += filteredDistanceY * scrollCoefficient

        if (abs(accumulatedDistanceX) > MIN_DISTANCE_TO_SEND_SCROLL || abs(accumulatedDistanceY) > MIN_DISTANCE_TO_SEND_SCROLL) {
            sendScroll(-scrollDirection * accumulatedDistanceX, scrollDirection * accumulatedDistanceY)

            accumulatedDistanceX = 0.0
            accumulatedDistanceY = 0.0
        }

        return true
    }

    override fun onLongPress(e: MotionEvent) {
        if (!doubleTapDragEnabled && !dragging) {
            window.decorView.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            plugin.sendSingleHold()
            dragging = true
        }
    }

    override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean = false

    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
        when (singleTapAction) {
            ClickType.LEFT -> sendLeftClick()
            ClickType.RIGHT -> sendRightClick()
            ClickType.MIDDLE -> sendMiddleClick()
            ClickType.NONE -> {}
        }
        return true
    }

    override fun onDoubleTap(e: MotionEvent): Boolean {
        if (!dragging) {
            if (doubleTapDragEnabled) {
                maybeDragging = true
            } else {
                plugin.sendDoubleClick()
            }
        }
        return true
    }

    override fun onDoubleTapEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_UP && maybeDragging) {
            // Make sure we pass the event on to the general motion event handler which takes
            // care of ending an eventual drag.
            return false
        }
        return true
    }

    override fun onTripleFingerTap(ev: MotionEvent): Boolean {
        when (tripleTapAction) {
            ClickType.LEFT -> sendLeftClick()
            ClickType.RIGHT -> sendRightClick()
            ClickType.MIDDLE -> sendMiddleClick()
            ClickType.NONE -> {}
        }
        return true
    }

    override fun onDoubleFingerTap(ev: MotionEvent): Boolean {
        when (doubleTapAction) {
            ClickType.LEFT -> sendLeftClick()
            ClickType.RIGHT -> sendRightClick()
            ClickType.MIDDLE -> sendMiddleClick()
            ClickType.NONE -> {}
        }
        return true
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        prefsApplied = false
        runOnUiThread { applyPrefs() }
    }

    private fun sendLeftClick() {
        if (dragging) {
            plugin.sendSingleRelease()
            dragging = false
        } else {
            plugin.sendLeftClick()
        }
    }

    private fun sendMiddleClick() {
        plugin.sendMiddleClick()
    }

    private fun sendRightClick() {
        plugin.sendRightClick()
    }

    private fun sendScroll(x: Double, y: Double) {
        plugin.sendScroll(x, y)
    }

    private fun toggleKeyboard() {
        if (keyboardShown) {
            hideKeyboard()
        } else {
            showKeyboard()
        }
    }

    private fun hideKeyboard() {
        softwareKeyboardController?.hide()
    }

    private fun showKeyboard() {
        focusRequester?.requestFocus()
        softwareKeyboardController?.show()
    }

    private fun showCompose() {
        val intent = Intent(this, ComposeSendActivity::class.java).apply {
            putExtra(ComposeSendActivity.EXTRA_DEVICE_ID, plugin.device.deviceId)
        }
        startActivity(intent)
    }

    private fun applyPrefs() {
        if (prefsApplied) return

        val p = plugin.preferences

        val reverseScroll = p.getBoolean(getString(R.string.mousepad_scroll_direction), false)
        scrollDirection = if (reverseScroll) -1 else 1

        var scrollSensitivity = p.getInt(getString(R.string.mousepad_scroll_sensitivity), 100)
        if (scrollSensitivity == 0) scrollSensitivity = 1
        scrollCoefficient = (scrollSensitivity / 100f).toDouble().pow(1.5)

        allowGyro = isGyroSensorAvailable() && p.getBoolean(getString(R.string.gyro_mouse_enabled), false)
        if (allowGyro) {
            gyroscopeSensitivity = p.getInt(getString(R.string.gyro_mouse_sensitivity), 100)
        }

        val singleTapSetting = p.getString(
            getString(R.string.mousepad_single_tap_key),
            getString(R.string.mousepad_default_single),
        )
        val doubleTapSetting = p.getString(
            getString(R.string.mousepad_double_tap_key),
            getString(R.string.mousepad_default_double),
        )
        val tripleTapSetting = p.getString(
            getString(R.string.mousepad_triple_tap_key),
            getString(R.string.mousepad_default_triple),
        )
        val sensitivitySetting = p.getString(
            getString(R.string.mousepad_sensitivity_key),
            getString(R.string.mousepad_default_sensitivity),
        )

        val accelerationProfileName = p.getString(
            getString(R.string.mousepad_acceleration_profile_key),
            getString(R.string.mousepad_default_acceleration_profile),
        ) ?: getString(R.string.mousepad_default_acceleration_profile)

        mPointerAccelerationProfile = PointerAccelerationProfileFactory.getProfileWithName(accelerationProfileName)

        singleTapAction = ClickType.fromString(singleTapSetting)
        doubleTapAction = ClickType.fromString(doubleTapSetting)
        tripleTapAction = ClickType.fromString(tripleTapSetting)

        mCurrentSensitivity = when (sensitivitySetting) {
            "slowest" -> 0.2f
            "aboveSlowest" -> 0.5f
            "default" -> 1.0f
            "aboveDefault" -> 1.5f
            "fastest" -> 2.0f
            else -> 1.0f
        }

        doubleTapDragEnabled = p.getBoolean(getString(R.string.mousepad_doubletap_drag_enabled_pref), true)
        infoTextRes = if (doubleTapDragEnabled) {
            R.string.mousepad_info_double_tap
        } else {
            R.string.mousepad_info
        }
        mouseButtonsEnabled = p.getBoolean(getString(R.string.mousepad_mouse_buttons_enabled_pref), true)

        if (p.getBoolean("pref_mousepad_show_keyboard", true)) {
            if (hasWindowFocus()) {
                showKeyboard()
            } else {
                // Defer until the window gains focus, see pendingShowKeyboard.
                pendingShowKeyboard = true
            }
        } else {
            hideKeyboard()
        }

        prefsApplied = true
    }

    private fun isGyroSensorAvailable(): Boolean {
        return mSensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null
    }

    companion object {
        const val EXTRA_DEVICE_ID = "deviceId"

        private const val MIN_DISTANCE_TO_SEND_SCROLL = 2.5f // touch gesture scroll
        private const val DIRECTION_LOCK_RATIO = 0.5f
        private const val STANDARD_DPI = 240.0f // = hdpi
        private const val MIN_DRAGGING_DISTANCE_SQUARED = 25.0f // distance squared to move after a double tap to start dragging
    }
}
