package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AppLanguage
import com.example.game.GameStrings
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NightInk
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanel

/**
 * Minimalist main menu anchored on the left over the animated 2D lookout tower backdrop,
 * with a prominent top-right 3-language switcher (ES / EN / PT).
 */
@Composable
fun MainMenuOverlay(
    hasSavedGame: Boolean,
    language: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onPlay: () -> Unit,
    onContinue: () -> Unit,
    onOptions: () -> Unit,
    onCredits: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    isTvMode: Boolean = false,
    inputHintType: String = "TOUCH"
) {
    val strings = remember(language) { GameStrings.of(language) }
    val hPad = if (isTvMode) 48.dp else 28.dp
    val vPad = if (isTvMode) 30.dp else 20.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0f to NightInk.copy(alpha = 0.86f),
                    0.52f to NightInk.copy(alpha = 0.45f),
                    1f to Color.Transparent
                )
            )
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = hPad, vertical = vPad)
    ) {
        // TOP RIGHT: 3-language selector (ES / EN / PT)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .testTag("language_selector_bar"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == language
                Surface(
                    onClick = { onLanguageSelected(lang) },
                    shape = RoundedCornerShape(3.dp),
                    color = if (selected) AmberGlow else SlatePanel,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.5.dp,
                        color = if (selected) AmberBright else SlateBorder
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusHighlight(cornerRadius = 3.dp)
                        .testTag("lang_button_${lang.code.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = "${lang.code}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) NightInk else ParchmentText,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .widthIn(max = 310.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = strings.menuSubtitleTop,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = AmberGlow,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp
                )
            )
            Text(
                text = "IRONBARK\nLOOKOUT",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = ParchmentText,
                    fontSize = 38.sp,
                    lineHeight = 36.sp
                )
            )
            Text(
                text = strings.menuSubtitleBottom,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MutedSlateText,
                    fontSize = 17.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            MenuActionButton(
                label = strings.play,
                primary = true,
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_play_button")
            )

            MenuActionButton(
                label = strings.continueGame,
                primary = false,
                enabled = hasSavedGame,
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_continue_button")
            )

            MenuActionButton(
                label = strings.options,
                primary = false,
                onClick = onOptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_options_button")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuActionButton(
                    label = strings.credits,
                    primary = false,
                    onClick = onCredits,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_credits_button")
                )
                MenuActionButton(
                    label = strings.exit,
                    primary = false,
                    onClick = onExit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_exit_button")
                )
            }
        }

        if (isTvMode || inputHintType != "TOUCH") {
            ControllerHintBar(
                inputType = if (inputHintType == "TOUCH") "GAMEPAD" else inputHintType,
                language = language,
                isTvMode = isTvMode,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }

        // Subtle prototype version badge bottom-right
        Text(
            text = strings.versionBadge,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MutedSlateText.copy(alpha = 0.72f),
                fontSize = if (isTvMode) 12.sp else 10.sp
            ),
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Composable
internal fun MenuActionButton(
    label: String,
    primary: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        !enabled -> Color(0x66121A24)
        primary -> AmberGlow
        else -> SlatePanel
    }
    val borderColor = when {
        !enabled -> SlateBorder.copy(alpha = 0.35f)
        primary -> AmberBright
        else -> SlateBorder
    }
    val textColor = when {
        !enabled -> MutedSlateText.copy(alpha = 0.45f)
        primary -> NightInk
        else -> ParchmentText
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(3.dp),
        color = bg,
        border = BorderStroke(if (primary) 2.dp else 1.5.dp, borderColor),
        modifier = modifier
            .height(48.dp)
            .tvFocusHighlight(cornerRadius = 3.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = textColor,
                    fontSize = 14.sp,
                    letterSpacing = 1.2.sp
                )
            )
        }
    }
}
