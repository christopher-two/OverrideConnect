/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import org.kde.kdeconnect.core.designsystem.components.KdeTextField
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.feature.customdevices.R
import org.kde.kdeconnect.feature.customdevices.domain.model.HostError
import org.kde.kdeconnect.feature.customdevices.presentation.HostFormState

@Composable
fun HostTextField(
    form: HostFormState,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    KdeTextField(
        value = form.text,
        onValueChange = onTextChange,
        modifier = modifier.fillMaxWidth(),
        label = stringResource(R.string.add_device_hint),
        placeholder = stringResource(R.string.add_device_placeholder),
        errorMessage = form.error?.let { errorMessage(it) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    )
}

@Composable
private fun errorMessage(error: HostError): String = stringResource(
    when (error) {
        HostError.Invalid -> R.string.device_host_invalid
        HostError.Duplicate -> R.string.device_host_duplicate
    }
)

@KdePortraitThemePreviews
@Composable
private fun HostTextFieldPreview() {
    KdeTheme {
        HostTextField(form = HostFormState("192.168.1.1", HostError.Duplicate), onTextChange = {})
    }
}
