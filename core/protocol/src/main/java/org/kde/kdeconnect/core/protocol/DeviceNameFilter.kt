/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.protocol

import android.text.SpannableStringBuilder

/** Takes out of a device name what the protocol does not admit in it. */
object DeviceNameFilter {
    private val NAME_INVALID_CHARACTERS_REGEX = "[\"',;:.!?()\\[\\]<>]".toRegex()

    const val MAX_DEVICE_NAME_LENGTH = 32

    fun filterInvalidCharactersFromDeviceNameAndLimitLength(input: String): String = filterInvalidCharactersFromDeviceName(input).trim().take(MAX_DEVICE_NAME_LENGTH)

    fun filterInvalidCharactersFromDeviceName(input: String): String = input.replace(NAME_INVALID_CHARACTERS_REGEX, "")

    /**
     * Filter implementation suitable for [android.text.InputFilter].
     * Returns null if no characters are stripped to accept the replacement as-is
     * and avoid breaking IME composing state/spans (which causes text duplication in Gboard/Samsung Keyboard).
     */
    fun filterDeviceNameInput(source: CharSequence, start: Int, end: Int): CharSequence? {
        val input = source.subSequence(start, end)
        val matches = NAME_INVALID_CHARACTERS_REGEX.findAll(input).toList()
        if (matches.isEmpty()) return null
        return SpannableStringBuilder(input).apply {
            matches.asReversed().forEach { delete(it.range.first, it.range.last + 1) }
        }
    }
}
