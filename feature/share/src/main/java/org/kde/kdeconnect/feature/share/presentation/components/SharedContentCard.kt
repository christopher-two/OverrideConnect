/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import org.kde.kdeconnect.core.designsystem.components.KdeRowIcon
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.share.R
import org.kde.kdeconnect.feature.share.domain.model.SharedContent

@Composable
fun SharedContentCard(content: SharedContent, fileName: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShapeTokens.prominent)
            .background(MaterialTheme.colorScheme.surfaceBright)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        KdeRowIcon(
            icon = when (content) {
                is SharedContent.Links -> AppIcons.Language
                is SharedContent.Files -> AppIcons.Upload
                is SharedContent.Text -> AppIcons.EditNote
            },
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = content.title(fileName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content.summary(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun SharedContent.title(fileName: String?): String = when (this) {
    is SharedContent.Links -> urls.first().toUri().host ?: urls.first()
    is SharedContent.Files -> fileName ?: uris.first().toUri().lastPathSegment.orEmpty()
    is SharedContent.Text -> text.trim().lineSequence().first()
}

@Composable
private fun SharedContent.summary(): String = when (this) {
    is SharedContent.Links -> urls.joinToString(" ")
    is SharedContent.Files -> pluralStringResource(R.plurals.share_files_count, uris.size, uris.size)
    is SharedContent.Text -> text.trim().replace('\n', ' ')
}

@KdeThemePreviews
@Composable
private fun SharedContentCardPreview() {
    KdeTheme {
        SharedContentCard(content = SharedContent.Files(listOf("content://1", "content://2")), fileName = "Holidays.jpg")
    }
}
