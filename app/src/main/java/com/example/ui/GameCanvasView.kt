package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.AppScreen
import com.example.game.CabinMap
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.game.PixelRenderer
import com.example.ui.theme.NightInk
import kotlin.math.roundToInt

/**
 * Hosts the 480x270 pixel-perfect software framebuffer and drives a stable 60fps loop.
 * Uses FilterQuality.None so every pixel stays razor-sharp (RPG Maker / To the Moon aesthetic).
 */
@Composable
fun GameCanvasView(
    uiState: GameUiState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val renderer = remember { PixelRenderer() }
    var frameCounter by remember { mutableIntStateOf(0) }
    val latestState = androidx.compose.runtime.rememberUpdatedState(uiState)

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
                        renderer.renderMainMenuBackdrop(
                            timeSec = menuTime,
                            frameTick = tick,
                            vhsEnabled = s.settings.vhsFilterEnabled
                        )
                    }
                    AppScreen.PLAYING -> {
                        val t = viewModel.stepSimulation(dt)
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

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(NightInk)
    ) {
        val srcW = CabinMap.INTERNAL_WIDTH.toFloat()
        val srcH = CabinMap.INTERNAL_HEIGHT.toFloat()
        val scale = if (latestState.value.screen == AppScreen.MAIN_MENU) {
            maxOf(size.width / srcW, size.height / srcH)
        } else {
            // Fit entire scene width/height so zero walls or hotspots ever clip on wide phones
            minOf(size.width / srcW, size.height / srcH)
        }
        val dstW = (srcW * scale).roundToInt()
        val dstH = (srcH * scale).roundToInt()
        val shake = latestState.value.screenShake
        val shakeX = if (shake > 0.01f) ((kotlin.math.sin(frameCounter * 1.9f) * 18f) * shake).roundToInt() else 0
        val shakeY = if (shake > 0.01f) ((kotlin.math.cos(frameCounter * 2.3f) * 12f) * shake).roundToInt() else 0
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
}
