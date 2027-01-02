/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import android.util.Log
import androidx.annotation.VisibleForTesting
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback
import org.kde.kdeconnect.core.security.DeviceCertificate
import kotlin.time.Duration.Companion.seconds

class PairingHandler(
    private val device: Device,
    private val callback: PairingCallback,
    initialState: PairState,
    dispatchers: AppDispatchers,
    private val deviceCertificate: DeviceCertificate,
) {
    /** Same as [state], but observable. It changes before the callback is told. */
    val stateFlow: StateFlow<PairState>
        field = MutableStateFlow(initialState)

    var state: PairState
        get() = stateFlow.value
        private set(value) {
            stateFlow.value = value
        }

    private val pairingJob = SupervisorJob()
    private val pairingScope = CoroutineScope(dispatchers.io + pairingJob)
    private var pairingTimestamp = 0L

    fun packetReceived(np: NetworkPacket) {
        val wantsPair = np.getBoolean("pair")
        if (wantsPair) {
            when (state) {
                PairState.Requested -> {
                    cancelTimer()
                    pairingDone()
                }
                PairState.RequestedByPeer -> {
                    Log.w(
                        "PairingHandler",
                        "Ignoring second pairing request before the first one timed out"
                    )
                }

                PairState.Paired, PairState.NotPaired -> {
                    if (state == PairState.Paired) {
                        Log.w("PairingHandler", "Received pairing request from a device we already trusted.")
                        // It would be nice to auto-accept the pairing request here, but since the pairing accept and pairing request
                        // messages are identical, this could create an infinite loop if both devices are "accepting" each other pairs.
                        // Instead, unpair and handle as if "NotPaired". Only requests have a timestamp since version 8 of the
                        // protocol, but there are older devices.
                        state = PairState.NotPaired
                        callback.unpaired(device)
                    }

                    if (device.protocolVersion >= 8) {
                        pairingTimestamp = np.getLong("timestamp", -1L)
                        if (pairingTimestamp == -1L) {
                            state = PairState.NotPaired
                            callback.unpaired(device)
                            return
                        }
                        val currentTimestamp = System.currentTimeMillis() / 1000L
                        if (pairingTimestamp < currentTimestamp - MAX_TIMESTAMP_DIFFERENCE_SECONDS
                            || pairingTimestamp > currentTimestamp + MAX_TIMESTAMP_DIFFERENCE_SECONDS) {
                            state = PairState.NotPaired
                            callback.pairingFailed(device.context.getString(R.string.error_clocks_not_match))
                            return
                        }
                    }

                    state = PairState.RequestedByPeer

                    pairingScope.launch {
                        delay(25.seconds)
                        Log.w("PairingHandler", "Unpairing (timeout after receiving pair request)")
                        this@PairingHandler.state = PairState.NotPaired
                        callback.pairingFailed(device.context.getString(R.string.error_timed_out))
                    } // Time to show notification, waiting for user to accept (peer will timeout in 30 seconds)

                    callback.incomingPairRequest()
                }
            }
        } else {
            cancelTimer()
            Log.i("PairingHandler", "Unpair request received")
            when (state) {
                PairState.NotPaired -> Log.i("PairingHandler", "Ignoring unpair request for already unpaired device")
                // Requested: We started pairing and got rejected
                // RequestedByPeer: They stared pairing, then cancelled
                PairState.Requested, PairState.RequestedByPeer -> {
                    state = PairState.NotPaired
                    callback.pairingFailed(device.context.getString(R.string.error_canceled_by_other_peer))
                }

                PairState.Paired -> {
                    state = PairState.NotPaired
                    callback.unpaired(device)
                }
            }
        }
    }

    fun verificationKey(): String? {
        return if (device.protocolVersion >= 8) {
            if (state != PairState.Requested && state != PairState.RequestedByPeer) {
                null
            } else {
                PairingVerificationKey.create(deviceCertificate.certificate, device.certificate, pairingTimestamp)
            }
        } else {
            PairingVerificationKey.createV7(deviceCertificate.certificate, device.certificate)
        }
    }

    fun requestPairing() {
        cancelTimer()

        if (state == PairState.Paired) {
            Log.w("PairingHandler", "requestPairing was called on an already paired device")
            return
        }

        if (state == PairState.RequestedByPeer) {
            Log.w("PairingHandler", "Pairing already started by the other end, accepting their request.")
            acceptPairing()
            return
        }

        if (!device.isReachable) {
            callback.pairingFailed(device.context.getString(CommonR.string.error_not_reachable))
            return
        }

        // Before the state, as whoever follows it reads the verification key, which depends on the time
        pairingTimestamp = System.currentTimeMillis() / 1000L
        state = PairState.Requested

        pairingScope.launch {
            delay(30.seconds)
            Log.w("PairingHandler", "Unpairing (timeout after we started pairing)")
            this@PairingHandler.state = PairState.NotPaired
            callback.pairingFailed(device.context.getString(R.string.error_timed_out))
        } // Time to wait for the other to accept

        val statusCallback: SendPacketStatusCallback = object : SendPacketStatusCallback() {
            override fun onSuccess() {}

            override fun onFailure(e: Throwable) {
                cancelTimer()
                Log.e("PairingHandler", "Exception sending pairing request", e)
                this@PairingHandler.state = PairState.NotPaired
                callback.pairingFailed(device.context.getString(R.string.runcommand_notreachable))
            }
        }
        val np = NetworkPacket(NetworkPacket.PACKET_TYPE_PAIR)
        np["pair"] = true
        np["timestamp"] = pairingTimestamp
        device.sendPacket(np, statusCallback)
    }

    fun acceptPairing() {
        if (state == PairState.Paired) {
            return
        }
        if (state != PairState.RequestedByPeer) {
            Log.w("PairingHandler", "Cannot accept pairing without a pairing request")
            return
        }

        cancelTimer()
        val stateCallback = object : SendPacketStatusCallback() {
            override fun onSuccess() {
                pairingDone()
            }

            override fun onFailure(e: Throwable) {
                Log.e("PairingHandler", "Exception sending accept pairing packet", e)
                this@PairingHandler.state = PairState.NotPaired
                callback.pairingFailed(device.context.getString(CommonR.string.error_not_reachable))
            }
        }
        val np = NetworkPacket(NetworkPacket.PACKET_TYPE_PAIR)
        np["pair"] = true
        device.sendPacket(np, stateCallback)
    }

    fun cancelPairing() {
        if (state != PairState.Requested && state != PairState.RequestedByPeer) {
            Log.w("PairingHandler", "Cannot cancel pairing when no pairing is in progress")
            return
        }

        cancelTimer()
        state = PairState.NotPaired
        val np = NetworkPacket(NetworkPacket.PACKET_TYPE_PAIR)
        np["pair"] = false
        device.sendPacket(np)
        callback.pairingFailed(device.context.getString(R.string.error_canceled_by_user))
    }

    @VisibleForTesting
    fun pairingDone() {
        Log.i("PairingHandler", "Pairing done")
        state = PairState.Paired
        runCatching {
            callback.pairingSuccessful()
        }.onFailure { e ->
            Log.e("PairingHandler", "Exception in pairingSuccessful callback, unpairing", e)
            state = PairState.NotPaired
        }
    }

    fun unpair() {
        cancelTimer()
        state = PairState.NotPaired
        if (device.isReachable) {
            val np = NetworkPacket(NetworkPacket.PACKET_TYPE_PAIR)
            np["pair"] = false
            device.sendPacket(np)
        }
        callback.unpaired(device)
    }

    private fun cancelTimer() {
        pairingJob.cancelChildren()
    }

    companion object {
        private const val MAX_TIMESTAMP_DIFFERENCE_SECONDS = 1_800 // 30 minutes
    }
}
