package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AppLanguage
import com.example.game.GameStrings
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SlateBorder
import kotlinx.coroutines.delay

private val IntroYellow = Color(0xFFF5D142)

/**
 * Pure black cinematic intro sequence played right before the daytime camper highway prologue.
 * Supports automatic fade progression, line-by-line reveal on slide 4, tap-to-advance, and skip.
 */
@Composable
fun IntroSequenceOverlay(
    language: AppLanguage,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slides = remember(language) { GameStrings.introSlides(language) }
    val strings = remember(language) { GameStrings.of(language) }

    var slideIndex by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var revealedLines by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val current = slides.getOrNull(slideIndex)

    fun finishOnce() {
        if (!finished) {
            finished = true
            onComplete()
        }
    }

    fun advanceOrFinish() {
        val slide = current ?: return finishOnce()
        if (slide.lineByLine && revealedLines < slide.paragraphs.size) {
            revealedLines = slide.paragraphs.size
            return
        }
        if (slideIndex + 1 < slides.size) {
            visible = false
            slideIndex += 1
        } else {
            finishOnce()
        }
    }

    LaunchedEffect(slideIndex) {
        val slide = slides.getOrNull(slideIndex) ?: run {
            finishOnce()
            return@LaunchedEffect
        }
        revealedLines = if (slide.lineByLine) 0 else slide.paragraphs.size
        visible = true

        if (slide.lineByLine) {
            for (i in 1..slide.paragraphs.size) {
                delay(1150L)
                revealedLines = i
            }
            delay(3600L)
        } else {
            delay(slide.durationMs)
        }

        visible = false
        delay(550L)
        if (slideIndex + 1 < slides.size) {
            slideIndex += 1
        } else {
            finishOnce()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { advanceOrFinish() }
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 32.dp, vertical = 20.dp)
            .testTag("intro_sequence_overlay")
    ) {
        if (current != null) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(durationMillis = 650)),
                exit = fadeOut(animationSpec = tween(durationMillis = 500)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (current.title != null) {
                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.displayLarge.copy(
                                color = ParchmentText,
                                fontSize = if (current.subtitle != null) 40.sp else 34.sp,
                                letterSpacing = 4.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                        if (current.subtitle != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = current.subtitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = MutedSlateText,
                                    fontSize = 20.sp,
                                    letterSpacing = 5.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        val textColor = if (current.isYellow) IntroYellow else ParchmentText
                        current.paragraphs.forEachIndexed { idx, line ->
                            if (line.isEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))
                            } else {
                                AnimatedVisibility(
                                    visible = !current.lineByLine || idx < revealedLines,
                                    enter = fadeIn(animationSpec = tween(durationMillis = 480))
                                ) {
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = textColor,
                                            fontSize = 20.sp,
                                            lineHeight = 25.sp
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Discreet bottom-center tap hint
        Text(
            text = strings.tapToContinue,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MutedSlateText.copy(alpha = 0.52f),
                fontSize = 10.sp
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Discreet top-right skip button (48dp touch target)
        Surface(
            onClick = { finishOnce() },
            shape = RoundedCornerShape(3.dp),
            color = Color(0x66121A24),
            border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.6f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .height(48.dp)
                .testTag("intro_skip_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Text(
                    text = strings.skipIntro,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MutedSlateText,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}
