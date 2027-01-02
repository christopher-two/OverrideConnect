/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation.sendfiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.usecase.ShareContentUseCase

class SendFilesViewModel(
    private val deviceId: String,
    private val shareContent: ShareContentUseCase,
) : ViewModel() {

    private val _events = Channel<SendFilesEvent>(Channel.BUFFERED)
    val events: Flow<SendFilesEvent> = _events.receiveAsFlow()

    fun onAction(action: SendFilesAction) {
        when (action) {
            is SendFilesAction.Send -> viewModelScope.launch {
                if (action.uris.isNotEmpty()) shareContent(deviceId, SharedContent.Files(action.uris))
                _events.send(SendFilesEvent.Finished)
            }
        }
    }
}
