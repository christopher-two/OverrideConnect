/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.mapper

import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.OutputKind
import org.kde.kdeconnect.plugins.systemvolume.Sink

internal fun Sink.toAudioOutput(): AudioOutput = AudioOutput(
    id = name,
    name = description,
    kind = outputKindOf("$name $description".lowercase()),
    volume = volume,
    maxVolume = maxVolume,
    isMuted = isMute(),
    isInUse = isDefault,
)

/** The other device doesn't tell it, but the names of the outputs do. */
private fun outputKindOf(text: String): OutputKind = when {
    "hdmi" in text || "displayport" in text || "monitor" in text -> OutputKind.Screen
    "headphone" in text || "headset" in text || "bluez" in text || "bluetooth" in text -> OutputKind.Headphones
    else -> OutputKind.Speaker
}
