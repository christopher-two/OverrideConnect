package org.kde.kdeconnect.plugins.runcommand

import org.kde.kdeconnect.ui.compose.KdeMenuItem
import org.kde.kdeconnect.ui.compose.KdeDropdownMenu
import androidx.activity.OnBackPressedDispatcher
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.KdeRowIcon
import org.kde.kdeconnect.ui.compose.KdeOverflowMenu
import org.kde.kdeconnect.ui.compose.KdeTheme
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect.ui.compose.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect_tp.R
import kotlin.time.Duration.Companion.seconds
import org.kde.kdeconnect.ui.compose.icons.AppIcons

@Composable
fun RunCommandScreen(
    plugin: RunCommandPlugin,
    deviceName: String,
    isReachable: Boolean,
    canShowOutput: Boolean,
    commandList: SnapshotStateList<CommandInfo>,
    onBackPressedDispatcher: OnBackPressedDispatcher,
    onCopyUrlToClipboard: (CommandInfo) -> Unit,
    onAddToHomeScreen: ((CommandInfo) -> Unit)?,
    onUpdate: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val outputList = remember { plugin.output }

    DisposableEffect(plugin) {
        val callback = RunCommandPlugin.CommandsChangedCallback {
            scope.launch(Dispatchers.Main.immediate) {
                onUpdate()
            }
        }
        plugin.addCommandsUpdatedCallback(callback)

        onDispose {
            plugin.removeCommandsUpdatedCallback(callback)
        }
    }

    val hasOutput = canShowOutput && outputList.isNotEmpty()

    KdeTheme(context) {
        Scaffold(
            topBar = {
                RunCommandAppBar(
                    subTitle = deviceName,
                    onBackPressedDispatcher = onBackPressedDispatcher,
                    showClearOutput = hasOutput,
                    onClearOutput = { plugin.clearOutput() },
                )
            },
            floatingActionButton = {
                if (plugin.canAddCommand() && isReachable) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            plugin.sendSetupPacket()
                            showDialog = true
                        },
                        text = { Text(stringResource(R.string.runcommand_add_command_fab)) },
                        icon = { Icon(AppIcons.Add, contentDescription = null) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.height(68.dp),
                    )
                }
            },
        ) {
            if (showDialog) {
                AlertDialog(
                    title = {
                        Text(
                            stringResource(R.string.add_command),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    text = {
                        Text(stringResource(R.string.add_command_description))
                    },
                    onDismissRequest = {
                        showDialog = false
                        onUpdate()
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showDialog = false
                            onUpdate()
                        }) {
                            Text(stringResource(R.string.ok))
                        }
                    },
                    dismissButton = {},
                )
            }

            if (!commandList.isEmpty()) {
                Column(
                    modifier = Modifier
                        .padding(it)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KdeGroup {
                        commandList.forEachIndexed { index, command ->
                            var menuExpanded by remember { mutableStateOf(false) }
                            var pressOffset by remember { mutableStateOf(IntOffset.Zero) }
                            Box {
                                Row(
                                    modifier = Modifier
                                        .clip(segmentShape(index, commandList.size))
                                        .background(MaterialTheme.colorScheme.surfaceBright)
                                        .pointerInput(command.key) {
                                            awaitEachGesture {
                                                val down = awaitFirstDown(
                                                    requireUnconsumed = false,
                                                    pass = PointerEventPass.Initial,
                                                )
                                                pressOffset = IntOffset(
                                                    down.position.x.toInt(),
                                                    down.position.y.toInt(),
                                                )
                                            }
                                        }
                                        .combinedClickable(
                                            indication = ripple(),
                                            interactionSource = remember { MutableInteractionSource() },
                                            onClick = { plugin.runCommand(command.key) },
                                            onLongClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                menuExpanded = true
                                            }
                                        )
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    KdeRowIcon(icon = iconFor(command))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = command.name,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = command.command,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    FilledTonalIconButton(
                                        onClick = { plugin.runCommand(command.key) },
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        ),
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.PlayArrow,
                                            contentDescription = stringResource(R.string.runcommand_run_named, command.name),
                                        )
                                    }
                                }
                                Box(modifier = Modifier.offset { pressOffset }) {
                                    KdeDropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false },
                                        items = listOfNotNull(
                                            KdeMenuItem(stringResource(R.string.copy_url_to_clipboard)) {
                                                menuExpanded = false
                                                onCopyUrlToClipboard(command)
                                            },
                                            onAddToHomeScreen?.let { addToHomeScreen ->
                                                KdeMenuItem(stringResource(R.string.add_to_home_screen)) {
                                                    menuExpanded = false
                                                    addToHomeScreen(command)
                                                }
                                            },
                                        ),
                                    )
                                }
                            }
                        }
                    }
                    if (hasOutput) {
                        OutputCard(outputList, plugin)
                    } else {
                        Text(
                            text = stringResource(R.string.runcommand_output_hint),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    // Clearance so the extended FAB never covers the last content.
                    Spacer(Modifier.height(88.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .padding(it)
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    var text = stringResource(R.string.addcommand_explanation)
                    if (!plugin.canAddCommand()) {
                        text += "\n" + stringResource(R.string.addcommand_explanation2)
                    }
                    Text(
                        text,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            DeviceDisconnectedOverlay(isReachable, Modifier.padding(it))
        }
    }
}

@Composable
private fun OutputCard(
    outputList: SnapshotStateList<RunCommandOutput>,
    plugin: RunCommandPlugin
) {
    val state = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val commandRunning by plugin.commandRunning
    var showStopButton by remember { mutableStateOf(false) }

    LaunchedEffect(commandRunning) {
        if (commandRunning) {
            delay(1.seconds)
            showStopButton = true
        } else {
            showStopButton = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (outputList.isEmpty()) 132.dp else 300.dp)
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
    ) {
        if (outputList.isNotEmpty()) {
            Box {
                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 15.dp, vertical = 5.dp)
                        .fillMaxWidth(),
                    state = state
                ) {
                    items(outputList) { text ->
                        Text(
                            modifier = Modifier
                                .fillMaxWidth(),
                            text = text.string,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (text.isCommand) FontWeight.ExtraBold else FontWeight.Normal,
                            color = when (text.commandStatus) {
                                RunCommandStatus.COMMAND_SUCCESSFUL -> MaterialTheme.colorScheme.primary
                                RunCommandStatus.COMMAND_FAILED -> MaterialTheme.colorScheme.error
                                else -> Color.Unspecified
                            }
                        )
                    }
                }
                if (showStopButton) {
                    Column(
                        modifier = Modifier.padding(5.dp).fillMaxSize(),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        IconButton(onClick = { plugin.sendStop() }) {
                            CircularProgressIndicator()
                            Icon(
                                AppIcons.Stop,
                                stringResource(R.string.runcommand_stop)
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.runcommand_output_no_output),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = stringResource(R.string.runcommand_output_no_output_desc),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }

    LaunchedEffect(outputList.size) {
        if (outputList.isNotEmpty()) {
            coroutineScope.launch {
                state.animateScrollToItem(outputList.size - 1)
            }
        }
    }
}

/** Picks a row icon from the command's name and text; falls back to a terminal. */
private fun iconFor(command: CommandInfo): ImageVector {
    val text = "${command.name} ${command.command}".lowercase()
    val keywords = listOf(
        listOf("lock") to AppIcons.Lock,
        listOf("screenshot", "spectacle", "screen") to AppIcons.Monitor,
        listOf("backup", "rsync", "sync") to AppIcons.Upload,
        listOf("code", "project", "editor") to AppIcons.Code,
        listOf("volume", "mute", "audio") to AppIcons.VolumeUp,
        listOf("music", "media", "song") to AppIcons.MusicNote,
        listOf("http", "web", "browser") to AppIcons.Language,
        listOf("keyboard", "type") to AppIcons.Keyboard,
    )
    return keywords.firstOrNull { (words, _) -> words.any { text.contains(it) } }?.second ?: AppIcons.Terminal
}

@Composable
fun RunCommandAppBar(
    subTitle: String,
    onBackPressedDispatcher: OnBackPressedDispatcher,
    showClearOutput: Boolean,
    onClearOutput: () -> Unit,
) {
    KdeTopAppBar(
        title = stringResource(R.string.pref_plugin_runcommand),
        subTitle = subTitle,
        navIconOnClick = { onBackPressedDispatcher.onBackPressed() },
        navIconDescription = stringResource(R.string.navigate_up),
        actions = {
            if (showClearOutput) {
                KdeOverflowMenu(
                    items = listOf(
                        KdeMenuItem(stringResource(R.string.runcommand_clear_output), onClick = onClearOutput),
                    ),
                )
            }
        },
    )
}
