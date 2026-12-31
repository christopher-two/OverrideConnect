/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose.screen.easteregg

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import kotlin.math.PI
import kotlin.math.atan2

@Composable
fun EasterEggScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sensorManager = remember { context.getSystemService<SensorManager>() }
    val accelerometer = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    var currentAngle by remember { mutableFloatStateOf(0f) }
    var currentIcon by remember { mutableStateOf(AppIcons.AutoAwesome) }

    val animatedRotation by animateFloatAsState(
        targetValue = currentAngle,
        animationSpec = tween(durationMillis = 300),
        label = "LogoRotation"
    )

    val icons = remember {
        listOf(
            AppIcons.Keyboard, AppIcons.Refresh, AppIcons.Edit, AppIcons.ArrowUpward,
            AppIcons.AttachMoney, AppIcons.BugReport, AppIcons.Code, AppIcons.Gavel,
            AppIcons.Info, AppIcons.Language, AppIcons.Send, AppIcons.Sms,
            AppIcons.Check, AppIcons.Share, AppIcons.Delete, AppIcons.Laptop,
            AppIcons.PhoneAndroid, AppIcons.Tablet, AppIcons.Tv, AppIcons.Warning,
            AppIcons.VolumeUp, AppIcons.Wifi, AppIcons.Add, AppIcons.TouchApp,
            AppIcons.Terminal, AppIcons.Phonelink, AppIcons.PhonelinkOff,
            AppIcons.ErrorOutline, AppIcons.Home, AppIcons.Settings, AppIcons.Stop,
            AppIcons.FastRewind, AppIcons.PlayArrow, AppIcons.Mic, AppIcons.Pause,
            AppIcons.VolumeOff, AppIcons.SkipNext, AppIcons.SkipPrevious,
            AppIcons.Slideshow, AppIcons.Key, AppIcons.KeyboardReturn,
            AppIcons.KeyboardHide, AppIcons.MusicNote, AppIcons.ArrowBack,
        )
    }

    DisposableEffect(lifecycleOwner, accelerometer) {
        if (accelerometer == null || sensorManager == null) return@DisposableEffect onDispose {}

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val axisX = event.values[0]
                val axisY = event.values[1]
                currentAngle = (atan2(axisX, axisY) / (PI / 180)).toFloat()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                sensorManager.registerListener(
                    listener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
                )
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                sensorManager.unregisterListener(listener)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(listener)
        }
    }

    val activity = context as? ComponentActivity
    LaunchedEffect(Unit) {
        val transparentArgb = Color.Transparent.toArgb()
        val barStyle = SystemBarStyle.dark(transparentArgb)

        activity?.enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.inverseSurface)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        currentIcon = icons.random()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = currentIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .size(396.dp)
                    .rotate(animatedRotation),
            )

            if (accelerometer != null) {
                Text(
                    text = "${currentAngle.toInt()}°",
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    fontSize = 18.sp
                )
            }
        }
    }
}
