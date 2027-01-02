package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.game.StoryGuide
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.MossGreen
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.RadioCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanelSolid

/**
 * Retro RPG-style story guide dialog triggered from the HUD "GUÍA" button.
 * Shows the exact current chapter, clear next step, checklist, and control tip.
 */
@Composable
fun StoryGuideOverlay(
    uiState: GameUiState,
    onClose: () -> Unit,
    onDisableHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val info = remember(
        uiState.scene,
        uiState.drivingInLot,
        uiState.sittingAtBooth,
        uiState.showRainbowComputer,
        uiState.rainbowMode,
        uiState.progress,
        uiState.prologue
    ) { StoryGuide.build(uiState) }

    val closeDesc = stringResource(R.string.cd_close)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x9E060A10))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("story_guide_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .heightIn(max = 360.dp)
                .background(SlatePanelSolid, RoundedCornerShape(6.dp))
                .border(2.dp, AmberGlow, RoundedCornerShape(6.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { }
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = AmberBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.guide_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = AmberBright,
                                fontSize = 15.sp
                            )
                        )
                        Text(
                            text = info.chapter.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RadioCyan,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Surface(
                    onClick = onClose,
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFF1A2533),
                    border = BorderStroke(1.5.dp, SlateBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("story_guide_close")
                        .semantics { contentDescription = closeDesc }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            tint = ParchmentText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Scrollable body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Next step highlight card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1F2B38), RoundedCornerShape(4.dp))
                        .border(1.5.dp, AmberGlow.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.guide_next_step),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AmberGlow,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        text = info.nextAction,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = ParchmentText,
                            fontSize = 18.sp,
                            lineHeight = 21.sp
                        )
                    )
                }

                Text(
                    text = info.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedSlateText,
                        fontSize = 15.sp,
                        lineHeight = 18.sp
                    )
                )

                // Checklist for current sequence
                if (info.steps.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF111A24), RoundedCornerShape(4.dp))
                            .border(1.dp, SlateBorder, RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.guide_steps_title),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MutedSlateText,
                                fontSize = 10.sp
                            )
                        )
                        info.steps.forEach { st ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        st.done -> Icons.Filled.CheckCircle
                                        st.current -> Icons.Filled.RadioButtonChecked
                                        else -> Icons.Filled.RadioButtonUnchecked
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        st.done -> MossGreen
                                        st.current -> AmberBright
                                        else -> Color(0xFF4F5E70)
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = st.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = when {
                                            st.done -> MutedSlateText
                                            st.current -> AmberBright
                                            else -> ParchmentText.copy(alpha = 0.72f)
                                        },
                                        fontSize = 15.sp,
                                        lineHeight = 17.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Helpful tip row
                info.tip?.let { tipText ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF16222E), RoundedCornerShape(4.dp))
                            .border(1.dp, RadioCyan.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = RadioCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tipText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFFBFE7F0),
                                fontSize = 14.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }

            // Action buttons: Disable Help + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onDisableHelp,
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFF1A2533),
                    border = BorderStroke(1.5.dp, SlateBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("story_guide_disable_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.guide_turn_off),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MutedSlateText,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
                Surface(
                    onClick = onClose,
                    shape = RoundedCornerShape(4.dp),
                    color = AmberGlow,
                    border = BorderStroke(1.5.dp, Color(0xFFFFE59E)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("story_guide_ok_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.guide_close_ok),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color(0xFF14191F),
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact floating GUÍA toggle rendered over full-screen gameplay sub-overlays
 * (Rainbow OS, recipe prep, wind meter, thermometer, boards, binoculars) so help
 * never disappears or stops responding.
 */
@Composable
fun FloatingOverlayGuideButton(
    helpEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignBottomStart: Boolean = false
) {
    val desc = stringResource(
        if (helpEnabled) R.string.cd_story_guide else R.string.cd_story_guide_off
    )
    Box(
        modifier = modifier.padding(
            top = if (alignBottomStart) 0.dp else 10.dp,
            bottom = if (alignBottomStart) 10.dp else 0.dp,
            start = if (alignBottomStart) 12.dp else 0.dp,
            end = if (alignBottomStart) 0.dp else 12.dp
        )
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(4.dp),
            color = if (helpEnabled) Color(0xE816202B) else Color(0xCC101721),
            border = BorderStroke(
                1.5.dp,
                if (helpEnabled) AmberGlow else SlateBorder
            ),
            modifier = Modifier
                .align(if (alignBottomStart) Alignment.BottomStart else Alignment.TopEnd)
                .height(48.dp)
                .testTag("floating_story_guide_button")
                .semantics { contentDescription = desc }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = null,
                    tint = if (helpEnabled) AmberBright else MutedSlateText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(
                        if (helpEnabled) R.string.guide_button_label else R.string.guide_off_badge
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (helpEnabled) AmberBright else MutedSlateText,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}
