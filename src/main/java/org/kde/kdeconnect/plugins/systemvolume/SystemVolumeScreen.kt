/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.systemvolume

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.ui.compose.KdeThickSlider
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R
import kotlin.math.roundToInt

@Composable
fun SystemVolumeScreen(
    plugin: SystemVolumePlugin,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var sinks by remember { mutableStateOf(plugin.sinks.toList()) }
    var refreshState by remember { mutableIntStateOf(0) }
    val sinkUpdateListener = remember {
        object : Sink.UpdateListener {
            override fun updateSink(sink: Sink) {
                mainHandler.post { refreshState++ }
            }
        }
    }

    fun syncSinks() {
        val current = plugin.sinks.toList()
        current.forEach { it.addListener(sinkUpdateListener) }
        sinks = current
    }

    DisposableEffect(plugin) {
        val listener = object : SystemVolumePlugin.SinkListener {
            override fun sinksChanged() {
                mainHandler.post { syncSinks() }
            }
        }
        plugin.addSinkListener(listener)
        mainHandler.post { syncSinks() }
        plugin.requestSinkList()
        onDispose {
            plugin.removeSinkListener(listener)
            plugin.sinks.forEach { it.removeListener(sinkUpdateListener) }
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    val refreshKey = refreshState

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = sinks, key = { it.name }) { sink ->
            SystemVolumeSinkCard(
                sink = sink,
                refreshKey = refreshKey,
                onMuteClick = { plugin.sendMute(sink.name, !sink.mute) },
                onEnableClick = { if (!sink.isDefault) plugin.sendEnable(sink.name) },
                onVolumeChange = { plugin.sendVolume(sink.name, it) },
            )
        }
    }
}

/** Device-type icon guessed from the sink's name and description (HDMI, Bluetooth headphones, speakers). */
private fun sinkIcon(sink: Sink): ImageVector {
    val text = "${sink.name} ${sink.description}".lowercase()
    return when {
        "hdmi" in text || "displayport" in text || "monitor" in text -> AppIcons.Monitor
        "headphone" in text || "headset" in text || "bluez" in text || "bluetooth" in text -> AppIcons.Headphones
        else -> AppIcons.Speaker
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SystemVolumeSinkCard(
    sink: Sink,
    refreshKey: Int,
    onMuteClick: () -> Unit,
    onEnableClick: () -> Unit,
    onVolumeChange: (Int) -> Unit,
) {
    val context = LocalContext.current
    // Read refreshKey so that this item recomposes when the mutable Sink updates.
    val unusedRefresh = refreshKey
    var sliderValue by remember(sink.name) { mutableFloatStateOf(sink.volume.toFloat()) }
    var dragging by remember(sink.name) { mutableStateOf(false) }

    LaunchedEffect(unusedRefresh, dragging, sink.volume) {
        if (!dragging) {
            sliderValue = sink.volume.toFloat()
        }
    }

    // The default output is the "in use" card, drawn in primaryContainer.
    val containerColor = if (sink.isDefault) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceBright
    }
    val contentColor = if (sink.isDefault) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(containerColor)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = sinkIcon(sink),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = sink.description,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            Toast.makeText(context, sink.name, Toast.LENGTH_SHORT).show()
                        },
                    ),
            )
            if (sink.isDefault) {
                Button(
                    onClick = onEnableClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.volume_in_use),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            } else {
                FilledTonalButton(
                    onClick = onEnableClick,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Text(text = stringResource(R.string.volume_use))
                }
            }
        }

        // Thick slider; its inner icon is the mute toggle (the tap area sits over the icon).
        Box(modifier = Modifier.fillMaxWidth()) {
            KdeThickSlider(
                value = sliderValue,
                onValueChange = { value ->
                    dragging = true
                    sliderValue = value
                    onVolumeChange(value.roundToInt())
                },
                onValueChangeFinished = {
                    dragging = false
                    onVolumeChange(sliderValue.roundToInt())
                },
                valueRange = 0f..sink.maxVolume.coerceAtLeast(1).toFloat(),
                icon = if (sink.mute) AppIcons.VolumeOff else AppIcons.VolumeUp,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(width = 56.dp, height = 44.dp)
                    .clickable(onClick = onMuteClick)
                    .semantics { contentDescription = context.getString(R.string.mute) },
            )
        }
    }
}
