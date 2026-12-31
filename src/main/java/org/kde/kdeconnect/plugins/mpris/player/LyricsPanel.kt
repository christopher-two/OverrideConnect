/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import org.kde.kdeconnect.plugins.mpris.lyrics.BREAK_MARK
import org.kde.kdeconnect.plugins.mpris.lyrics.LrcParser
import org.kde.kdeconnect.plugins.mpris.lyrics.LyricLine
import org.kde.kdeconnect.plugins.mpris.lyrics.Lyrics
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

sealed interface LyricsUiState {
    /** The user hasn't turned lyrics on. */
    data object Off : LyricsUiState

    data object NothingPlaying : LyricsUiState

    data object Loading : LyricsUiState

    data class Loaded(val lyrics: Lyrics) : LyricsUiState
}

/** The verse being sung, or -1. Only changes when the verse does, however often the position moves. */
@Composable
private fun rememberCurrentLine(lines: List<LyricLine>, position: () -> Long): Int {
    val current by remember(lines) { derivedStateOf { LrcParser.lineAt(lines, position()) } }
    return current
}

/** The collapsed card at the bottom of the player: just the verse being sung. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LyricsPeek(state: LyricsUiState, position: () -> Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val synced = ((state as? LyricsUiState.Loaded)?.lyrics as? Lyrics.Synced)?.lines
    val verse = if (synced != null) {
        val current = rememberCurrentLine(synced, position)
        PeekLine(current, synced.getOrNull(current)?.text ?: BREAK_MARK)
    } else {
        PeekLine(-1, peekMessage(state))
    }

    val openLabel = stringResource(R.string.mpris_lyrics_open)
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClickLabel = openLabel, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        AnimatedContent(
            targetState = verse,
            transitionSpec = {
                slideInVertically(spatial) { it } + fadeIn(effects) togetherWith
                    slideOutVertically(spatial) { -it } + fadeOut(effects)
            },
            label = "peekLine",
        ) { shown ->
            if (synced != null) {
                PrompterVerse(shown.text, { LrcParser.sungFraction(synced, shown.index, position()) })
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = shown.text,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private data class PeekLine(val index: Int, val text: String)

/** What the card says when there is no verse to show. */
@Composable
private fun peekMessage(state: LyricsUiState): String = stringResource(
    when (state) {
        LyricsUiState.Off -> R.string.mpris_lyrics_peek_off
        LyricsUiState.Loading -> R.string.mpris_lyrics_searching
        LyricsUiState.NothingPlaying -> R.string.mpris_lyrics_nothing_playing
        is LyricsUiState.Loaded -> when (state.lyrics) {
            // Without timing there is no telling which verse is being sung
            is Lyrics.Synced, is Lyrics.Plain -> R.string.mpris_lyrics_view
            Lyrics.Instrumental -> R.string.mpris_lyrics_instrumental
            Lyrics.Failed -> R.string.mpris_lyrics_failed
            Lyrics.NotFound -> R.string.mpris_lyrics_none
        }
    }
)

/** A button shaped as a tab, standing on top of the collapsed card. */
@Composable
fun LyricsTab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.mpris_lyrics_open)
    Box(
        modifier = modifier
            .width(80.dp)
            .height(PEEK_TAB_HEIGHT.dp)
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            AppIcons.ChevronUp,
            null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * The open lyrics panel.
 *
 * @param large bigger verses, for the two column layout
 * @param onSeek null when the player can't jump to a position
 * @param onClose null when the panel is always on screen
 * @param onShare null when there are no words to share
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LyricsPanel(
    state: LyricsUiState,
    position: () -> Long,
    large: Boolean,
    onEnable: () -> Unit,
    onRetry: () -> Unit,
    onSeek: ((Long) -> Unit)?,
    onClose: (() -> Unit)?,
    onShare: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        // In a short window the verses shrink, so that there is room to read
        val compact = maxHeight < 240.dp
        val lyrics = (state as? LyricsUiState.Loaded)?.lyrics
        when {
            state is LyricsUiState.Off -> Message(
                title = stringResource(R.string.mpris_lyrics_show),
                text = stringResource(R.string.mpris_lyrics_consent),
            ) {
                Button(
                    onClick = onEnable,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Text(stringResource(R.string.mpris_lyrics_enable), fontWeight = FontWeight.ExtraBold)
                }
                if (onClose != null) {
                    TextButton(onClick = onClose) { Text(stringResource(R.string.mpris_lyrics_not_now)) }
                }
            }

            state is LyricsUiState.Loading ->
                LoadingIndicator(
                    Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                )

            state is LyricsUiState.NothingPlaying ->
                Message(title = stringResource(R.string.mpris_lyrics_nothing_playing), text = null)

            lyrics is Lyrics.Synced -> BelowButtons(compact) {
                key(lyrics) { SyncedLines(lyrics.lines, position, large, compact, onSeek) }
            }

            lyrics is Lyrics.Plain -> BelowButtons(compact) {
                key(lyrics) {
                    FocusList(count = lyrics.lines.size, follow = null, compact = compact) { index, distance, _ ->
                        VerseText(AnnotatedString(lyrics.lines[index]), distance, large, compact, onClick = null)
                    }
                }
            }

            lyrics is Lyrics.Instrumental ->
                Message(title = stringResource(R.string.mpris_lyrics_instrumental), text = null)

            lyrics is Lyrics.Failed -> Message(title = stringResource(R.string.mpris_lyrics_failed), text = null) {
                Button(onClick = onRetry) { Text(stringResource(R.string.mpris_lyrics_retry)) }
            }

            else -> Message(
                title = stringResource(R.string.mpris_lyrics_none),
                text = stringResource(R.string.mpris_lyrics_none_hint),
            )
        }

        val buttons = listOfNotNull(
            onShare?.takeIf { lyrics is Lyrics.Synced || lyrics is Lyrics.Plain }?.let {
                PanelAction(AppIcons.Share, stringResource(R.string.mpris_share_lyrics), it)
            },
            onClose?.let { PanelAction(AppIcons.ChevronDown, stringResource(R.string.mpris_lyrics_close), it) },
        )
        PanelButtons(
            buttons,
            Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
        )
    }
}

private class PanelAction(val icon: ImageVector, val label: String, val onClick: () -> Unit)

/** The buttons of the panel, joined as one connected group. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PanelButtons(actions: List<PanelAction>, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        actions.forEachIndexed { index, action ->
            val shapes = when {
                // A button on its own stays round
                actions.size == 1 -> IconButtonDefaults.shapes()
                index == 0 -> IconButtonDefaults.shapes(
                    shape = ButtonGroupDefaults.connectedLeadingButtonShape,
                    pressedShape = ButtonGroupDefaults.connectedLeadingButtonPressShape,
                )

                index == actions.lastIndex -> IconButtonDefaults.shapes(
                    shape = ButtonGroupDefaults.connectedTrailingButtonShape,
                    pressedShape = ButtonGroupDefaults.connectedTrailingButtonPressShape,
                )

                else -> IconButtonDefaults.shapes(
                    shape = ShapeDefaults.Small,
                    pressedShape = ButtonGroupDefaults.connectedMiddleButtonPressShape,
                )
            }
            FilledTonalIconButton(
                onClick = action.onClick,
                shapes = shapes,
                modifier = Modifier.size(width = 52.dp, height = 44.dp),
            ) {
                Icon(action.icon, action.label, Modifier.size(22.dp))
            }
        }
    }
}

/** The buttons get a strip of their own, so that they never cover a verse. */
@Composable
private fun BelowButtons(compact: Boolean, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = if (compact) 56.dp else 64.dp, bottom = if (compact) 0.dp else 12.dp)
    ) {
        content()
    }
}

@Composable
private fun SyncedLines(
    lines: List<LyricLine>,
    position: () -> Long,
    large: Boolean,
    compact: Boolean,
    onSeek: ((Long) -> Unit)?,
) {
    val current = rememberCurrentLine(lines, position)
    FocusList(count = lines.size, follow = current.coerceAtLeast(0), compact = compact) { index, distance, follow ->
        val line = lines[index]
        val active = index == current
        val words = remember(line.text) { line.text.split(' ') }
        val sung by remember(line, active) {
            derivedStateOf { if (active) LrcParser.sungWords(lines, index, position(), words.size) else 0 }
        }
        val colors = MaterialTheme.colorScheme
        val text = buildAnnotatedString {
            words.forEachIndexed { i, word ->
                val color = when {
                    !active -> if (distance == 0) colors.onSurface else colors.onSurfaceVariant
                    i < sung -> colors.primary
                    else -> colors.onSurface
                }
                withStyle(SpanStyle(color = color)) { append(word) }
                if (i < words.lastIndex) append(' ')
            }
        }
        VerseText(
            text = text,
            distance = distance,
            large = large,
            compact = compact,
            onClick = onSeek?.let { seek ->
                {
                    seek(line.timeMs)
                    follow()
                }
            },
        )
    }
}

/** How long the list stays where the user left it before going back to the song. */
private const val BROWSE_PAUSE_MS = 4_000L

/**
 * A list with one verse in focus, in the middle, and the rest blurred.
 *
 * @param follow the verse to keep in the middle, or null to leave all the scrolling to the user. While
 * the user scrolls, the focus is on whatever passes through the middle.
 * @param verse draws one verse. Its last argument goes back to following.
 */
@Composable
private fun FocusList(
    count: Int,
    follow: Int?,
    compact: Boolean,
    verse: @Composable (index: Int, distance: Int, follow: () -> Unit) -> Unit,
) {
    val listState = rememberLazyListState()
    var browsing by remember { mutableStateOf(false) }
    var placed by remember { mutableStateOf(false) }
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collectLatest { interaction ->
            when (interaction) {
                is DragInteraction.Start -> browsing = true
                is DragInteraction.Stop, is DragInteraction.Cancel -> {
                    delay(BROWSE_PAUSE_MS)
                    browsing = false
                }
            }
        }
    }
    val centered by remember { derivedStateOf { listState.centeredItem() } }
    val focus = if (follow == null || browsing) centered else follow

    LaunchedEffect(follow, browsing) {
        if (browsing) return@LaunchedEffect
        if (!placed) {
            val target = follow ?: 0
            // The first jump measures the verse, the second one centers it
            listState.scrollToItem(target)
            listState.scrollToItem(target, listState.halfOf(target))
            placed = true
        } else if (follow != null) {
            listState.animateScrollToItem(follow, listState.halfOf(follow))
            listState.animateScrollToItem(follow, listState.halfOf(follow))
        }
    }

    val mask = MaterialTheme.colorScheme.scrim
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            // Fade the verses out at the top and bottom edges
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.14f to mask,
                        0.86f to mask,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            // Half a screen at each end lets the first and last verse reach the middle
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = maxHeight * 0.5f,
                bottom = maxHeight * 0.5f,
            ),
        ) {
            items(count) { index ->
                verse(index, abs(index - focus)) { browsing = false }
            }
        }
    }
}

private fun LazyListState.centeredItem(): Int {
    val info = layoutInfo
    val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - middle) }?.index ?: 0
}

/** Half the height of a verse, guessed from another one while it is still off screen. */
private fun LazyListState.halfOf(index: Int): Int {
    val items = layoutInfo.visibleItemsInfo
    return ((items.firstOrNull { it.index == index } ?: items.firstOrNull())?.size ?: 0) / 2
}

@Composable
private fun VerseText(
    text: AnnotatedString,
    distance: Int,
    large: Boolean,
    compact: Boolean,
    onClick: (() -> Unit)?,
) {
    val focused = distance == 0
    val scale by animateFloatAsState(if (focused) 1f else 0.86f, spring(dampingRatio = 0.6f, stiffness = 300f), label = "scale")
    val blur by animateDpAsState(
        when (distance) {
            0 -> 0.dp
            1 -> 3.dp
            2 -> 4.5.dp
            else -> 6.dp
        },
        tween(350),
        label = "blur",
    )
    // Blurring needs Android 12; before that the other verses are dimmed instead
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = when {
            compact -> 20.sp
            large -> 34.sp
            else -> 24.sp
        },
        lineHeight = 1.2.em,
        fontWeight = if (focused) FontWeight.Black else FontWeight.Bold,
        textAlign = TextAlign.Start,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(
                horizontal = 8.dp,
                vertical = when {
                    compact -> 6.dp
                    large -> 16.dp
                    else -> 12.dp
                },
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0.5f)
                alpha = if (canBlur || focused) 1f else 0.5f
            }
            .then(if (blur > 0.dp) Modifier.blur(blur, BlurredEdgeTreatment.Unbounded) else Modifier),
    )
}

@Composable
private fun Message(title: String, text: String?, actions: @Composable () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        val badge = remember { OutlineShape(flowerOutline(9, 0.07f)) }
        Box(
            Modifier
                .size(96.dp)
                .clip(badge)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                AppIcons.MusicNote,
                null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(40.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (text != null) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        actions()
    }
}
