/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.model

data class Appearance(
    val themeMode: ThemeMode,
    /** Always [ColorSource.Custom] if the colors of the wallpaper can't be used. */
    val colorSource: ColorSource,
    val canUseWallpaper: Boolean,
    /** In ARGB. */
    val seedColor: Int,
    val paletteStyle: PaletteStyle,
    val contrast: ContrastLevel,
    val colorSpec: ColorSpecVersion,
)
