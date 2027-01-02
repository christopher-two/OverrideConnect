/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import org.kde.kdeconnect.core.picture.Picture

data class FakePicture(override val width: Int = 100, override val height: Int = 100) : Picture
