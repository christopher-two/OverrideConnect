/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.mapper

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.remoteinput.domain.model.MouseButton
import org.kde.kdeconnect.feature.remoteinput.domain.model.PointerAcceleration
import org.kde.kdeconnect.feature.remoteinput.domain.model.TouchpadSettings
import org.kde.kdeconnect.plugins.R

private const val DEFAULT_SENSITIVITY = 100

/** The preferences that [toTouchpadSettings] reads. */
internal fun touchpadPreferenceKeys(context: Context): Set<String> = setOf(
    R.string.mousepad_single_tap_key,
    R.string.mousepad_double_tap_key,
    R.string.mousepad_triple_tap_key,
    R.string.mousepad_sensitivity_key,
    R.string.mousepad_acceleration_profile_key,
    R.string.mousepad_scroll_direction,
    R.string.mousepad_scroll_sensitivity,
    R.string.mousepad_doubletap_drag_enabled_pref,
    R.string.mousepad_mouse_buttons_enabled_pref,
    UiR.string.pref_mousepad_show_keyboard,
    UiR.string.gyro_mouse_enabled,
    UiR.string.gyro_mouse_sensitivity,
).mapTo(mutableSetOf(), context::getString)

internal fun SharedPreferences.toTouchpadSettings(context: Context): TouchpadSettings {
    fun text(@StringRes key: Int, @StringRes default: Int): String? =
        getString(context.getString(key), context.getString(default))

    fun flag(@StringRes key: Int, default: Boolean): Boolean = getBoolean(context.getString(key), default)

    fun number(@StringRes key: Int): Int = getInt(context.getString(key), DEFAULT_SENSITIVITY)

    return TouchpadSettings(
        oneFingerTap = mouseButtonOf(text(R.string.mousepad_single_tap_key, R.string.mousepad_default_single)),
        twoFingerTap = mouseButtonOf(text(R.string.mousepad_double_tap_key, R.string.mousepad_default_double)),
        threeFingerTap = mouseButtonOf(text(R.string.mousepad_triple_tap_key, R.string.mousepad_default_triple)),
        pointerSpeed = pointerSpeedOf(
            text(R.string.mousepad_sensitivity_key, R.string.mousepad_default_sensitivity)
        ),
        acceleration = accelerationOf(
            text(R.string.mousepad_acceleration_profile_key, R.string.mousepad_default_acceleration_profile)
        ),
        isScrollReversed = flag(R.string.mousepad_scroll_direction, default = false),
        scrollSensitivity = number(R.string.mousepad_scroll_sensitivity),
        dragsWithDoubleTap = flag(R.string.mousepad_doubletap_drag_enabled_pref, default = true),
        showsMouseButtons = flag(R.string.mousepad_mouse_buttons_enabled_pref, default = true),
        showsKeyboard = flag(UiR.string.pref_mousepad_show_keyboard, default = false),
        movesWithGyroscope = flag(UiR.string.gyro_mouse_enabled, default = false),
        gyroscopeSensitivity = number(UiR.string.gyro_mouse_sensitivity),
    )
}

private fun mouseButtonOf(value: String?): MouseButton? = when (value) {
    "left" -> MouseButton.Left
    "right" -> MouseButton.Right
    "middle" -> MouseButton.Middle
    else -> null
}

private fun pointerSpeedOf(value: String?): Float = when (value) {
    "slowest" -> 0.2f
    "aboveSlowest" -> 0.5f
    "aboveDefault" -> 1.5f
    "fastest" -> 2f
    else -> 1f
}

private fun accelerationOf(value: String?): PointerAcceleration = when (value) {
    "weaker" -> PointerAcceleration.Weaker
    "weak" -> PointerAcceleration.Weak
    "medium" -> PointerAcceleration.Medium
    "strong" -> PointerAcceleration.Strong
    "stronger" -> PointerAcceleration.Stronger
    else -> PointerAcceleration.None
}
