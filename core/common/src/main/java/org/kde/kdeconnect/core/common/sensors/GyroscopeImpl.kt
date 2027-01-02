/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.getSystemService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow

class GyroscopeImpl(private val context: Context) : Gyroscope {

    private val sensorManager: SensorManager?
        get() = context.getSystemService()

    override val isAvailable: Boolean
        get() = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null

    override fun observe(): Flow<AngularVelocity> {
        val manager = sensorManager ?: return emptyFlow()
        val sensor = manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) ?: return emptyFlow()
        return callbackFlow {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    trySend(AngularVelocity(event.values[0], event.values[1], event.values[2]))
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
            awaitClose { manager.unregisterListener(listener) }
        }
    }
}
