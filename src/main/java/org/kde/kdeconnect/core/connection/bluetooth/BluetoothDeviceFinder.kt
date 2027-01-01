/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Parcelable
import android.util.Log
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import org.kde.kdeconnect.core.common.extensions.getParcelableArrayExtraCompat
import org.kde.kdeconnect.core.common.extensions.getParcelableExtraCompat

/** Looks for the devices that have the app among those that the phone is paired with by Bluetooth. */
internal class BluetoothDeviceFinder(
    private val context: Context,
    private val adapter: BluetoothAdapter,
    private val sockets: BluetoothSockets,
    private val onDeviceFound: (BluetoothDevice) -> Unit,
) {
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == BluetoothDevice.ACTION_UUID) {
                onServicesReceived(intent)
            }
        }
    }

    /** Asks them once, and waits a while for their answers. */
    suspend fun find() {
        try {
            context.registerReceiver(receiver, IntentFilter(BluetoothDevice.ACTION_UUID))
            try {
                requestServices()
                delay(AnswerTime)
            } finally {
                context.unregisterReceiver(receiver)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Without permission to look for devices", e)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, e) // Happens sometimes in unregisterReceiver
        }
    }

    /**
     * Tell Android to use ServiceDiscoveryProtocol to update the
     * list of available UUIDs associated with Bluetooth devices
     * that are bluetooth-paired-but-not-yet-kde-paired
     */
    @SuppressLint("MissingPermission")
    private fun requestServices() {
        val pairedDevices = adapter.bondedDevices.orEmpty()
        Log.i(TAG, "Bluetooth adapter paired devices: ${pairedDevices.size}")
        for (device in pairedDevices) {
            when {
                device in sockets -> Unit // It's already connected
                canRunKdeConnect(device) -> device.fetchUuidsWithSdp()
                else -> Log.i(TAG, "Skipping device that can't run Override Connect: $device")
            }
        }
    }

    /**
     * SDP has to page the remote device, so every bonded device that is out of range
     * keeps the radio busy until the page timeout (~5 s). Skip devices that can't run
     * KDE Connect: LE-only devices (no RFCOMM) and car kits, headsets, speakers, mice,
     * watches, etc.
     */
    @SuppressLint("MissingPermission")
    private fun canRunKdeConnect(device: BluetoothDevice): Boolean {
        if (device.type == BluetoothDevice.DEVICE_TYPE_LE) {
            return false
        }
        return when (device.bluetoothClass?.majorDeviceClass) {
            BluetoothClass.Device.Major.AUDIO_VIDEO,
            BluetoothClass.Device.Major.PERIPHERAL,
            BluetoothClass.Device.Major.IMAGING,
            BluetoothClass.Device.Major.WEARABLE,
            BluetoothClass.Device.Major.TOY,
            BluetoothClass.Device.Major.HEALTH,
            -> false

            else -> true
        }
    }

    private fun onServicesReceived(intent: Intent) {
        val device = intent.getParcelableExtraCompat<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return
        val uuids = intent.getParcelableArrayExtraCompat<Parcelable>(BluetoothDevice.EXTRA_UUID).orEmpty()
        if (device !in sockets && uuids.any { BluetoothServiceId.matches(it.toString()) }) {
            onDeviceFound(device)
        }
    }

    private companion object {
        const val TAG = "BluetoothDeviceFinder"
        val AnswerTime = 15.seconds
    }
}
