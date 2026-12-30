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
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect_tp.R
import kotlin.math.roundToInt

@Composable
fun SystemVolumeScreen(
    plugin: SystemVolumePlugin,
    modifier: Modifier = Modifier,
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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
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

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = sink.isDefault,
                    onClick = onEnableClick,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = sink.description,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                Toast.makeText(context, sink.name, Toast.LENGTH_SHORT).show()
                            },
                        ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onMuteClick) {
                    Icon(
                        painter = painterResource(
                            if (sink.mute) R.drawable.ic_volume_mute else R.drawable.ic_volume
                        ),
                        contentDescription = stringResource(R.string.mute),
                    )
                }
                Slider(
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
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
