package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.game.AppScreen
import com.example.game.AspectRatioMode
import com.example.game.CabinMap
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.game.NightShiftStage
import com.example.game.PixelRenderer
import com.example.game.resolveSkyWeather
import com.example.ui.theme.NightInk
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Hosts the 480x270 pixel-perfect software framebuffer and drives a stable 60fps loop.
 * Adapts to any phone, tablet, or Android TV screen with selectable 16:9, 4:3, or AUTO aspect
 * ratios and applies the Ironbark atmospheric shader pipeline.
 */
@Composable
fun GameCanvasView(
    uiState: GameUiState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val renderer = remember { PixelRenderer() }
    var frameCounter by remember { mutableIntStateOf(0) }
    var shaderTime by remember { mutableFloatStateOf(0f) }
    val latestState = rememberUpdatedState(uiState)

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        var menuTime = 0f
        var tick = 0
        while (true) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                tick++
                val s = latestState.value
                when (s.screen) {
                    AppScreen.MAIN_MENU -> {
                        menuTime += dt
                        shaderTime = menuTime
                        renderer.renderMainMenuBackdrop(
                            timeSec = menuTime,
                            frameTick = tick,
                            vhsEnabled = s.settings.vhsFilterEnabled
                        )
                    }
                    AppScreen.PLAYING -> {
                        val t = viewModel.stepSimulation(dt)
                        shaderTime = t
                        renderer.renderFrame(
                            timeSec = t,
                            frameTick = tick,
                            state = latestState.value
                        )
                    }
                    AppScreen.PAUSED -> {
                        // Keep last frame crisp underneath pause modal
                    }
                }
                frameCounter = tick
            }
        }
    }

    val frameBitmap = remember(frameCounter) { renderer.buffer.bitmap.asImageBitmap() }
    val skyWeather = remember(
        uiState.prologue.isDay2,
        uiState.prologue.after907Return,
        uiState.prologue.nightShiftStage
    ) {
        resolveSkyWeather(uiState)
    }

    val tension = remember(
        uiState.scareFlashAlpha,
        uiState.screenShake,
        uiState.sleeplessEffect,
        uiState.sleepyEffect,
        uiState.prologue.n5PowerOutageActive,
        uiState.prologue.nightShiftStage
    ) {
        val stage = uiState.prologue.nightShiftStage
        val chaseBoost = if (stage == NightShiftStage.FIN_STAIRS_CHASE ||
            stage == NightShiftStage.FIN_BASE_HIDE_OUTHOUSE ||
            stage == NightShiftStage.FIN_BASE_RUN_CAMPER
        ) 0.55f else 0f
        val outageBoost = if (uiState.prologue.n5PowerOutageActive) 0.35f else 0f
        val sleeplessBoost = if (uiState.sleeplessEffect) 0.28f else 0f
        val sleepyBoost = if (uiState.sleepyEffect) 0.18f else 0f
        maxOf(
            uiState.scareFlashAlpha,
            uiState.screenShake * 0.9f,
            chaseBoost,
            outageBoost,
            sleeplessBoost,
            sleepyBoost
        ).coerceIn(0f, 1f)
    }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val isMenu = uiState.screen == AppScreen.MAIN_MENU
        val ratioMode = if (isMenu) AspectRatioMode.AUTO else uiState.settings.aspectRatioMode
        val screenW = maxWidth
        val screenH = maxHeight
        val screenAspect = if (screenH.value > 0f) screenW.value / screenH.value else 16f / 9f

        val targetAspect = when (ratioMode) {
            AspectRatioMode.RATIO_16_9 -> 16f / 9f
            AspectRatioMode.RATIO_4_3 -> 4f / 3f
            AspectRatioMode.AUTO -> screenAspect
        }

        val viewportModifier = if (ratioMode == AspectRatioMode.AUTO) {
            Modifier.fillMaxSize()
        } else {
            val wDp = if (screenAspect > targetAspect) screenH * targetAspect else screenW
            val hDp = if (screenAspect > targetAspect) screenH else screenW / targetAspect
            Modifier
                .width(wDp)
                .height(hDp)
                .border(1.dp, Color(0xFF1F2A38))
        }

        Box(
            modifier = viewportModifier
                .background(NightInk)
                .ironbarkAtmosphericShader(
                    quality = uiState.settings.shaderQuality,
                    skyWeather = skyWeather,
                    timeSec = shaderTime,
                    tension = tension,
                    scanlinesEnabled = uiState.settings.vhsFilterEnabled
                )
                .pointerInput(Unit) {
                    detectTapGestures {
                        val s = latestState.value
                        if (s.screen == AppScreen.PLAYING) {
                            when {
                                s.activeDialogue != null -> viewModel.advanceDialogue()
                                s.activeChoice == null && s.nearbyInteractable != null -> viewModel.onActionPressed()
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val srcW = CabinMap.INTERNAL_WIDTH.toFloat()
                val srcH = CabinMap.INTERNAL_HEIGHT.toFloat()
                val scale = if (isMenu) {
                    maxOf(size.width / srcW, size.height / srcH)
                } else {
                    // Always fit entire scene so zero walls/doors/hotspots clip in 16:9, 4:3, or AUTO
                    minOf(size.width / srcW, size.height / srcH)
                }
                val dstW = (srcW * scale).roundToInt()
                val dstH = (srcH * scale).roundToInt()
                val shake = latestState.value.screenShake
                val shakeX = if (shake > 0.01f) ((sin(frameCounter * 1.9f) * 18f) * shake).roundToInt() else 0
                val shakeY = if (shake > 0.01f) ((cos(frameCounter * 2.3f) * 12f) * shake).roundToInt() else 0
                val offsetX = ((size.width - dstW) * 0.5f).roundToInt() + shakeX
                val offsetY = ((size.height - dstH) * 0.5f).roundToInt() + shakeY

                drawImage(
                    image = frameBitmap,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(CabinMap.INTERNAL_WIDTH, CabinMap.INTERNAL_HEIGHT),
                    dstOffset = IntOffset(offsetX, offsetY),
                    dstSize = IntSize(dstW, dstH),
                    filterQuality = FilterQuality.None
                )
            }

            AtmosphericShaderFallbackOverlay(
                quality = uiState.settings.shaderQuality,
                skyWeather = skyWeather,
                timeSec = shaderTime,
                tension = tension,
                scanlinesEnabled = uiState.settings.vhsFilterEnabled
            )
        }
    }
}
