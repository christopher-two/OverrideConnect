/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.speech

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.remoteinput.R

@Composable
fun rememberSpeechInput(onText: (String) -> Unit): SpeechInput {
    val context = LocalContext.current
    val prompt = stringResource(R.string.bigscreen_speech_extra_prompt)
    val recognizer = rememberLauncherForActivityResult(RecognizeSpeech()) { text -> text?.let(onText) }
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) recognizer.launch(prompt)
    }
    return remember(context, prompt, recognizer, permissionRequest) {
        SpeechInput(
            isAvailable = SpeechRecognizer.isRecognitionAvailable(context),
            isAllowed = {
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
            },
            onListen = { recognizer.launch(prompt) },
            onAskPermission = { permissionRequest.launch(Manifest.permission.RECORD_AUDIO) },
        )
    }
}
