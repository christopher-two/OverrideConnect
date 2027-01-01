/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import android.content.ComponentName
import android.content.IntentFilter
import android.graphics.drawable.Icon
import android.os.Bundle
import android.service.chooser.ChooserTarget
import android.service.chooser.ChooserTargetService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.kde.kdeconnect.feature.share.domain.usecase.ObserveShareTargetsUseCase
import org.kde.kdeconnect_tp.R
import org.koin.android.ext.android.inject

/** Offers each device by itself among the apps to share with, up to Android 9. Later ones use the shortcuts. */
class ShareChooserTargetService : ChooserTargetService() {

    private val observeShareTargets: ObserveShareTargetsUseCase by inject()

    override fun onGetChooserTargets(
        targetActivityName: ComponentName?,
        matchedFilter: IntentFilter?,
    ): List<ChooserTarget> {
        val icon = Icon.createWithResource(this, R.drawable.icon)
        // Android calls it out of the main thread and waits for the answer
        return runBlocking { observeShareTargets().first() }.map { target ->
            ChooserTarget(
                target.name,
                icon,
                1f,
                ComponentName(this, ShareActivity::class.java),
                Bundle().apply { putString(ShareActivity.EXTRA_DEVICE_ID, target.id) },
            )
        }
    }
}
