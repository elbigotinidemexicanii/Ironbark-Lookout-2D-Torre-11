package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.game.PixelPortraits
import com.example.game.Speaker
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.MossGreen
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.RadioCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanel

/**
 * Compact top HUD (inventory bar, Act 1 routine icons, clock, pause button),
 * mandatory ambient subtitle strip, and RPG Maker style dialogue box with pixel portraits.
 */
@Composable
fun InGameHudAndDialogue(
    uiState: GameUiState,
    onPauseClick: () -> Unit,
    onInventoryClick: () -> Unit,
    onAdvanceDialogue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.statusBars))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // TOP LEFT: Compact inventory bar (GDD Section 3)
        Row(
            modifier = Modifier.align(Alignment.TopStart),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val invDesc = stringResource(R.string.cd_inventory)
            Surface(
                onClick = onInventoryClick,
                shape = RoundedCornerShape(4.dp),
                color = SlatePanel,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SlateBorder),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("inventory_button")
                    .semantics { contentDescription = invDesc }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Backpack,
                        contentDescription = null,
                        tint = AmberGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "EQ",
                        style = MaterialTheme.typography.labelSmall.copy(color = ParchmentText)
                    )
                    // Mini quick status pips for carried equipment
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (uiState.flashlightOn) AmberBright else Color(0xFF435061),
                                RoundedCornerShape(1.dp)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (uiState.progress.checkedInConnor) RadioCyan else Color(0xFF435061),
                                RoundedCornerShape(1.dp)
                            )
                    )
                }
            }

            // Discreet Act 1 cabin routine checklist
            Row(
                modifier = Modifier
                    .background(SlatePanel, RoundedCornerShape(4.dp))
                    .border(1.5.dp, SlateBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoutineIcon(Icons.Filled.Coffee, uiState.progress.coffeeBrewed)
                RoutineIcon(Icons.Filled.LocalFireDepartment, uiState.progress.stoveLit)
                RoutineIcon(Icons.Filled.Map, uiState.progress.mapChecked)
                RoutineIcon(Icons.Filled.Radio, uiState.progress.reportSent)
                Text(
                    text = "${uiState.progress.completedRoutineCount}/4",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (uiState.progress.completedRoutineCount == 4) AmberBright else MutedSlateText
                    )
                )
            }
        }

        // TOP RIGHT: Clock badge + Pause button
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .background(SlatePanel, RoundedCornerShape(4.dp))
                    .border(1.5.dp, SlateBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "TORRE 11",
                    style = MaterialTheme.typography.labelSmall.copy(color = AmberGlow, fontSize = 10.sp)
                )
                Text(
                    text = "${uiState.clockLabel} · ${if (uiState.progress.nightMood) "ANOCHECER" else "ATARDECER"}",
                    style = MaterialTheme.typography.labelSmall.copy(color = ParchmentText, fontSize = 9.sp)
                )
            }

            val pauseDesc = stringResource(R.string.cd_pause)
            Surface(
                onClick = onPauseClick,
                shape = RoundedCornerShape(4.dp),
                color = SlatePanel,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SlateBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("pause_button")
                    .semantics { contentDescription = pauseDesc }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = null,
                        tint = ParchmentText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Toast feedback pill (top center)
        AnimatedVisibility(
            visible = uiState.statusToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xE816202B), RoundedCornerShape(4.dp))
                    .border(1.5.dp, AmberGlow, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = uiState.statusToast.orEmpty(),
                    style = MaterialTheme.typography.labelSmall.copy(color = AmberBright)
                )
            }
        }

        // Mandatory Ambient Sound Subtitles (GDD Section 5)
        val showAmbient = uiState.settings.ambientSubtitlesEnabled &&
            !uiState.ambientSubtitle.isNullOrBlank() &&
            uiState.activeDialogue == null
        AnimatedVisibility(
            visible = showAmbient,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xCC0D131C), RoundedCornerShape(3.dp))
                    .border(1.dp, SlateBorder.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = uiState.ambientSubtitle.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedSlateText,
                        fontSize = 16.sp
                    )
                )
            }
        }

        // RPG Maker / To the Moon Style Dialogue Box
        val dialogue = uiState.activeDialogue
        if (dialogue != null) {
            val shownText = dialogue.text.take(uiState.dialogueCharsShown)
            val portraitBmp = remember(dialogue.speaker, dialogue.mood) {
                PixelPortraits.getPortrait(dialogue.speaker, dialogue.mood)?.asImageBitmap()
            }
            val speakerAccent = when (dialogue.speaker) {
                Speaker.CONNOR -> RadioCyan
                Speaker.JACK -> AmberGlow
                Speaker.NARRATOR -> MutedSlateText
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(bottom = 4.dp)
                    .background(Color(0xF0101721), RoundedCornerShape(4.dp))
                    .border(2.dp, SlateBorder, RoundedCornerShape(4.dp))
                    .border(
                        width = 1.dp,
                        color = speakerAccent.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable(onClick = onAdvanceDialogue)
                    .padding(10.dp)
                    .testTag("dialogue_box")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (portraitBmp != null) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .background(Color(0xFF0A0F16), RoundedCornerShape(2.dp))
                                .border(2.dp, speakerAccent.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                                .padding(2.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawImage(
                                    image = portraitBmp,
                                    srcOffset = IntOffset.Zero,
                                    srcSize = IntSize(portraitBmp.width, portraitBmp.height),
                                    dstOffset = IntOffset.Zero,
                                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                    filterQuality = FilterQuality.None
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dialogue.speakerName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = speakerAccent,
                                    fontSize = 13.sp
                                )
                            )
                            if (uiState.settings.ambientSubtitlesEnabled && dialogue.soundCue != null) {
                                Text(
                                    text = dialogue.soundCue,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MutedSlateText,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        Text(
                            text = shownText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = ParchmentText,
                                fontSize = 21.sp,
                                lineHeight = 23.sp
                            ),
                            minLines = 2
                        )
                    }

                    if (uiState.dialogueFullyRevealed) {
                        Text(
                            text = "▼",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = AmberBright,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.align(Alignment.Bottom)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, done: Boolean) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (done) MossGreen.copy(alpha = 0.95f) else Color(0xFF4F5E70),
        modifier = Modifier.size(16.dp)
    )
}
