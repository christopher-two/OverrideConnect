/*
 * SPDX-FileCopyrightText: 2015 Aleix Pol Gonzalez <aleixpol@kde.org>
 * SPDX-FileCopyrightText: 2015 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.runcommand

import android.os.Build
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.ProtocolJson.json
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.plugins.R

@LoadablePlugin
class RunCommandPlugin : Plugin() {

    val commandListFlow: StateFlow<CommandList>
        field = MutableStateFlow(CommandList())

    val outputFlow: StateFlow<List<RunCommandOutput>>
        field = MutableStateFlow(emptyList<RunCommandOutput>())

    // Ids of the commands that are currently running on the remote device
    private val runningProcesses = MutableStateFlow<Set<Int>>(emptySet())

    val isRunningFlow: Flow<Boolean> = runningProcesses.map { it.isNotEmpty() }.distinctUntilChanged()

    val commandList: List<CommandInfo>
        get() = commandListFlow.value.commands

    fun clearOutput() {
        outputFlow.value = emptyList()
    }

    override val displayName: String
        get() = context.resources.getString(UiR.string.pref_plugin_runcommand)

    override val description: String
        get() = context.resources.getString(R.string.pref_plugin_runcommand_desc)

    override val hasSettings: Boolean = true

    override val keepAliveWhenUnreachable: Boolean = true

    override val settingsScope = SettingsScope.APP_WIDE


    override fun getUiButtons(): List<PluginUiButton> = listOf(
        PluginUiButton(
            context.getString(UiR.string.pref_plugin_runcommand),
            PluginToolTarget.Screen(ToolScreen.RunCommand),
        )
    )

    override fun onCreate() {
        requestCommandList()
    }

    override fun onDestroy() {
        // We won't get commandFinished for the commands that were running, so stop tracking them
        runningProcesses.value = emptySet()
    }

    override fun onPacketReceived(np: NetworkPacket): Boolean {
        if (np.has("commandList")) {
            val commands = parseCommands(np.getString("commandList"))
            commandListFlow.value = CommandList(
                commands = commands.orEmpty(),
                canAddCommand = np.getBoolean("canAddCommand", false),
            )
            // Used only by RunCommandControlsProviderService to display controls correctly even when device is not available
            if (commands != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val commandsJson = json.encodeToString(commands)
                preferences.edit {
                    putString(KEY_COMMANDS_PREFERENCE + device.deviceId, commandsJson)
                }
            }

            forceRefreshWidgets(context)

            // The notification of the service only has a button to run commands if there are any
            device.onPluginsChanged()

            return true
        } else if (np.has("commandStarted")) {
            val id = np.getInt("id")
            val command = np.getString("command")

            Log.i(TAG, "commandStarted $id")

            runningProcesses.update { it + id }
            outputFlow.update { it + RunCommandOutput(RunCommandStatus.COMMAND_RUNNING, "$ $command", id) }

            return true
        } else if (np.has("commandOutput")) {
            val stdOut = np.getStringList("stdout") ?: emptyList()
            val stdErr = np.getStringList("stderr") ?: emptyList()
            val id = np.getInt("id")
            outputFlow.update { output ->
                output + stdOut.map { RunCommandOutput(RunCommandStatus.STDOUT, it, id) } +
                    stdErr.map { RunCommandOutput(RunCommandStatus.STDERR, it, id) }
            }

            return true
        } else if (np.has("commandFinished")) {
            val id = np.getInt("id")
            val success = np.getBoolean("success", true)

            Log.i(TAG, "commandFinished $id")
            runningProcesses.update { it - id }

            // The command stays in the output, marked with how it went
            val status = if (success) RunCommandStatus.COMMAND_SUCCESSFUL else RunCommandStatus.COMMAND_FAILED
            outputFlow.update { output ->
                output.map { line ->
                    val isItsCommand = line.commandId == id && line.status == RunCommandStatus.COMMAND_RUNNING
                    if (isItsCommand) line.copy(status = status) else line
                }
            }

            return true
        }
        return false
    }

    /** The commands by name, or null if they can't be read. */
    private fun parseCommands(commandList: String): List<CommandInfo>? = try {
        json.decodeFromString<Map<String, JsonObject>>(commandList)
            .mapNotNull { (key, value) -> parseCommand(key, value) }
            .sortedBy { it.name.lowercase() }
    } catch (e: SerializationException) {
        Log.e(TAG, "Error parsing JSON", e)
        null
    }

    private fun parseCommand(key: String, value: JsonObject): CommandInfo? = try {
        val command = json.decodeFromJsonElement<CommandPayload>(value)
        CommandInfo(key, command.name, command.command)
    } catch (e: SerializationException) {
        Log.e(TAG, "Error parsing JSON", e)
        null
    }

    override val supportedPacketTypes: Array<String> = arrayOf(PACKET_TYPE_RUNCOMMAND, PACKET_TYPE_RUNCOMMAND_OUTPUT)

    override val outgoingPacketTypes: Array<String> = arrayOf(PACKET_TYPE_RUNCOMMAND_REQUEST)

    fun runCommand(cmdKey: String?) {
        if (cmdKey == null) return
        Log.d(TAG, "Sending $cmdKey")
        val np = NetworkPacket(PACKET_TYPE_RUNCOMMAND_REQUEST)
        np["key"] = cmdKey
        device.sendPacket(np)
    }

    private fun requestCommandList() {
        val np = NetworkPacket(PACKET_TYPE_RUNCOMMAND_REQUEST)
        np["requestCommandList"] = true
        device.sendPacket(np)
    }

    fun sendSetupPacket() {
        val np = NetworkPacket(PACKET_TYPE_RUNCOMMAND_REQUEST)
        np["setup"] = true
        device.sendPacket(np)
    }

    fun sendStop() {
        val np = NetworkPacket(PACKET_TYPE_RUNCOMMAND_REQUEST)
        np["stop"] = true
        device.sendPacket(np)
    }

    companion object {
        private const val TAG = "RunCommand"
        const val PACKET_TYPE_RUNCOMMAND = "kdeconnect.runcommand"
        const val PACKET_TYPE_RUNCOMMAND_OUTPUT = "kdeconnect.runcommand.output"
        private const val PACKET_TYPE_RUNCOMMAND_REQUEST = "kdeconnect.runcommand.request"
        const val KEY_COMMANDS_PREFERENCE = "commands_preference_"
    }
}
