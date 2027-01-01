/*
 * SPDX-FileCopyrightText: 2026 Saul Cintero Chocarro <scintero@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose.screen.device

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder as ImageVectorBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.extensions.safeDrawingBottomPadding
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.mpris.MprisPlugin.MprisPlayer
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.KdeRowAction
import org.kde.kdeconnect.ui.compose.KdeRowIcon
import org.kde.kdeconnect.ui.compose.KdeTheme
import org.kde.kdeconnect.ui.compose.components.KdeThemePreviews
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.playerContainerKey
import org.kde.kdeconnect.ui.compose.playerCoverKey
import org.kde.kdeconnect.ui.compose.preferences.PreferenceCategory
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect.ui.compose.sharedPlayerBounds
import org.kde.kdeconnect_tp.R

/**
 * Device hub: status chips, the now-playing card, the plugin tiles (2x2 with asymmetric corners)
 * and one "Allow more features" card that opens a sheet with every plugin needing permissions.
 * The bottom toolbar is drawn by the caller on top of this content, so [bottomContentPadding]
 * keeps the last tile clear of it.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PluginsScreen(
    connectedLabel: String,
    batteryPercent: Int?,
    isCharging: Boolean,
    nowPlaying: MprisPlayer?,
    nowPlayingArt: Bitmap? = null,
    onNowPlayingClick: () -> Unit,
    onNowPlayingPlayPause: () -> Unit,
    pluginsWithButtons: List<Plugin.PluginUiButton>,
    pluginsNeedPermissions: List<Plugin>,
    pluginsNeedOptionalPermissions: List<Plugin>,
    onButtonClick: (Plugin.PluginUiButton) -> Unit,
    actionNeedPermissions: (plugin: Plugin) -> Unit,
    actionNeedOptionalPermissions: (plugin: Plugin) -> Unit,
    bottomContentPadding: Dp = 96.dp,
    playerTransitionId: String? = null,
) {
    val bottomPadding = safeDrawingBottomPadding().calculateBottomPadding()
    val numColumns = LocalResources.current.getInteger(R.integer.plugins_columns)

    val needingPlugins = remember(pluginsNeedPermissions, pluginsNeedOptionalPermissions) {
        (pluginsNeedPermissions + pluginsNeedOptionalPermissions).distinctBy { it.pluginKey }
    }
    var showAllowSheet by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(state = rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentPadding + bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatusChips(connectedLabel = connectedLabel, batteryPercent = batteryPercent, isCharging = isCharging)

            if (nowPlaying != null) {
                NowPlayingCard(
                    player = nowPlaying,
                    albumArt = nowPlayingArt,
                    onClick = onNowPlayingClick,
                    onPlayPause = onNowPlayingPlayPause,
                    transitionId = playerTransitionId,
                )
            }

            PluginButtons(
                buttons = pluginsWithButtons,
                numColumns = numColumns,
                onButtonClick = onButtonClick,
            )

            if (needingPlugins.isNotEmpty()) {
                AllowMoreCard(
                    summary = needingPlugins.joinToString(", ") { it.displayName },
                    onClick = { showAllowSheet = true },
                )
            }
        }
    }

    if (showAllowSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllowSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.device_allow_more_features),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                if (pluginsNeedPermissions.isNotEmpty()) {
                    PluginsWithoutPermissions(
                        title = stringResource(id = R.string.plugins_need_permission),
                        plugins = pluginsNeedPermissions,
                        action = {
                            showAllowSheet = false
                            actionNeedPermissions(it)
                        },
                    )
                }
                if (pluginsNeedOptionalPermissions.isNotEmpty()) {
                    PluginsWithoutPermissions(
                        title = stringResource(id = R.string.plugins_need_optional_permission),
                        plugins = pluginsNeedOptionalPermissions,
                        action = {
                            showAllowSheet = false
                            actionNeedOptionalPermissions(it)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChips(connectedLabel: String, batteryPercent: Int?, isCharging: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusChip(icon = AppIcons.Wifi, text = connectedLabel)
        if (batteryPercent != null) {
            StatusChip(
                icon = BoltIcon,
                text = if (isCharging) {
                    stringResource(R.string.device_battery_charging, batteryPercent)
                } else {
                    stringResource(R.string.device_battery, batteryPercent)
                },
            )
        }
    }
}

@Composable
private fun StatusChip(icon: ImageVector, text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun NowPlayingCard(
    player: MprisPlayer,
    albumArt: Bitmap?,
    onClick: () -> Unit,
    onPlayPause: () -> Unit,
    transitionId: String?,
) {
    val playerLabel = player.playerName.replaceFirstChar { it.titlecase() }
    val subtitle = if (player.artist.isNotEmpty()) "${player.artist} · $playerLabel" else playerLabel
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .sharedPlayerBounds(transitionId?.let(::playerContainerKey), RoundedCornerShape(32.dp))
            .fillMaxWidth(),
    ) {
        val coverModifier = Modifier
            .sharedPlayerBounds(transitionId?.let(::playerCoverKey), RoundedCornerShape(22.dp))
            .size(64.dp)
            .clip(RoundedCornerShape(22.dp))
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The cover of the song when there is one, otherwise a music note
            if (albumArt != null) {
                Image(
                    bitmap = albumArt.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = coverModifier,
                )
            } else {
                Box(
                    modifier = coverModifier.background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // Play/pause reflects the player state; the status handler refreshes it on every change.
            FilledIconButton(
                onClick = onPlayPause,
                enabled = if (player.isPlaying) player.isPauseAllowed else player.isPlayAllowed,
                modifier = Modifier.size(56.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Icon(
                    imageVector = if (player.isPlaying) AppIcons.Pause else AppIcons.PlayArrow,
                    contentDescription = stringResource(
                        if (player.isPlaying) R.string.mpris_pause else R.string.mpris_play
                    ),
                )
            }
        }
    }
}

/**
 * Big action tiles in a grid. Corners follow a repeating 4-tile pattern (asymmetric, as in the
 * mockup); the first four tiles use tertiaryContainer, surfaceBright, surfaceBright and
 * secondaryContainer.
 */
@Composable
private fun PluginButtons(
    buttons: List<Plugin.PluginUiButton>,
    numColumns: Int,
    onButtonClick: (Plugin.PluginUiButton) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        buttons.chunked(numColumns).forEachIndexed { rowIndex, rowButtons ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowButtons.forEachIndexed { columnIndex, button ->
                    PluginButton(
                        button = button,
                        index = rowIndex * numColumns + columnIndex,
                        modifier = Modifier.weight(1f),
                        onClick = { onButtonClick(button) }
                    )
                }
                repeat(times = numColumns - rowButtons.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PluginButton(
    button: Plugin.PluginUiButton,
    index: Int,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val bigCorner = 44.dp
    val smallCorner = 24.dp
    val shape = when (index % 4) {
        0 -> RoundedCornerShape(topStart = bigCorner, topEnd = smallCorner, bottomEnd = smallCorner, bottomStart = smallCorner)
        1 -> RoundedCornerShape(topStart = smallCorner, topEnd = bigCorner, bottomEnd = smallCorner, bottomStart = smallCorner)
        2 -> RoundedCornerShape(topStart = smallCorner, topEnd = smallCorner, bottomEnd = smallCorner, bottomStart = bigCorner)
        else -> RoundedCornerShape(topStart = smallCorner, topEnd = smallCorner, bottomEnd = bigCorner, bottomStart = smallCorner)
    }
    val colors = MaterialTheme.colorScheme
    val containerColor = when (index) {
        0 -> colors.tertiaryContainer
        3 -> colors.secondaryContainer
        else -> colors.surfaceBright
    }
    Surface(
        onClick = onClick,
        shape = shape,
        color = containerColor,
        modifier = modifier
            .height(128.dp)
            .semantics { role = Role.Button }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                imageVector = button.icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = button.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AllowMoreCard(summary: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceBright,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KdeRowIcon(
                icon = AppIcons.Lock,
                containerColor = MaterialTheme.colorScheme.errorContainer,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.device_allow_more_features),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            KdeRowAction(
                icon = AppIcons.ArrowForward,
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun PluginsWithoutPermissions(
    title: String,
    plugins: Collection<Plugin>,
    action: (plugin: Plugin) -> Unit
) {
    PreferenceCategory(title = title)
    KdeGroup {
        plugins.forEach { plugin ->
            PreferenceRow(
                title = plugin.displayName,
                onClick = { action(plugin) },
            )
        }
    }
}

/** Material "bolt" glyph (filled); tinted by the chip's content colour. */
private val BoltIcon: ImageVector by lazy {
    ImageVectorBuilder(
        name = "Bolt",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color.Black)) {
        moveTo(7f, 2f)
        verticalLineTo(13f)
        horizontalLineTo(10f)
        verticalLineTo(22f)
        lineTo(17f, 10f)
        horizontalLineTo(13f)
        lineTo(17f, 2f)
        close()
    }.build()
}

@KdeThemePreviews
@Composable
private fun PluginsScreenPreview() {
    KdeTheme(context = LocalContext.current) {
        PluginsScreen(
            connectedLabel = stringResource(R.string.pairing_connected),
            batteryPercent = 78,
            isCharging = true,
            nowPlaying = null,
            onNowPlayingClick = { /* Do nothing */ },
            onNowPlayingPlayPause = { /* Do nothing */ },
            pluginsWithButtons = emptyList(),
            pluginsNeedPermissions = emptyList(),
            pluginsNeedOptionalPermissions = emptyList(),
            onButtonClick = { /* Do nothing */ },
            actionNeedPermissions = { /* Do nothing */ },
            actionNeedOptionalPermissions = { /* Do nothing */ },
        )
    }
}
