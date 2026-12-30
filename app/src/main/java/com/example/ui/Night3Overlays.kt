package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.Night3Script
import kotlin.math.sin

/**
 * Sleepless / wide-awake tense dark vignette overlay shown when Jack wakes at 2:27 AM.
 * Unlike the drowsy eyelid droop, this keeps the viewport sharp and open with cold pulsing edges.
 */
@Composable
fun SleeplessVignetteOverlay(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "sleepless")
    val pulse by transition.animateFloat(
        initialValue = 0.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("sleepless_vignette")
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val outerR = maxOf(w, h) * 0.72f
        val edgeAlpha = 0.62f + pulse * 0.16f
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.42f to Color(0xFF060B14).copy(alpha = 0.12f),
                    0.76f to Color(0xFF030509).copy(alpha = edgeAlpha * 0.78f),
                    1.0f to Color.Black.copy(alpha = (edgeAlpha + 0.18f).coerceAtMost(0.95f))
                ),
                center = Offset(cx, cy),
                radius = outerR
            )
        )
        // Subtle wide-awake horizontal tension lines near top and bottom
        val lineA = 0.08f + pulse * 0.06f
        drawRect(Color(0xFF9BB4D6).copy(alpha = lineA), Offset(0f, h * 0.06f), Size(w, 2f))
        drawRect(Color(0xFF9BB4D6).copy(alpha = lineA), Offset(0f, h * 0.94f), Size(w, 2f))
    }
}

/**
 * Discovered / Game Over overlay triggered if Jack turns on the tower light
 * while the horned silhouette is watching outside.
 */
@Composable
fun DiscoveredGameOverOverlay(
    onRetry: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "discovered")
    val flicker by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(240, easing = LinearEasing), RepeatMode.Reverse),
        label = "flicker"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090304))
            .testTag("discovered_gameover_overlay")
    ) {
        // Eerie horned silhouette staring into the tower
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val baseY = h * 0.85f
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF6E1216).copy(alpha = 0.35f + flicker * 0.2f),
                        Color(0xFF090304)
                    ),
                    center = Offset(cx, h * 0.36f),
                    radius = w * 0.45f
                )
            )
            val dark = Color(0xFF050203)
            // Shoulders & head
            drawOval(dark, Offset(cx - w * 0.14f, h * 0.36f), Size(w * 0.28f, h * 0.58f))
            drawCircle(dark, radius = minOf(w, h) * 0.11f, center = Offset(cx, h * 0.30f))
            // Two tall curved horns
            val leftHorn = Path().apply {
                moveTo(cx - h * 0.06f, h * 0.24f)
                quadraticTo(cx - h * 0.16f, h * 0.12f, cx - h * 0.22f, h * 0.05f)
                quadraticTo(cx - h * 0.13f, h * 0.10f, cx - h * 0.03f, h * 0.21f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(cx + h * 0.06f, h * 0.24f)
                quadraticTo(cx + h * 0.16f, h * 0.12f, cx + h * 0.22f, h * 0.05f)
                quadraticTo(cx + h * 0.13f, h * 0.10f, cx + h * 0.03f, h * 0.21f)
                close()
            }
            drawPath(leftHorn, dark)
            drawPath(rightHorn, dark)
            // Faint pale eye reflections
            val eyeAlpha = 0.65f + flicker * 0.3f
            drawCircle(Color(0xFFFFD8A8).copy(alpha = eyeAlpha), radius = 4f, center = Offset(cx - h * 0.04f, h * 0.29f))
            drawCircle(Color(0xFFFFD8A8).copy(alpha = eyeAlpha), radius = 4f, center = Offset(cx + h * 0.04f, h * 0.29f))
            drawRect(Color.Black.copy(alpha = 0.15f), Offset(0f, baseY), Size(w, h - baseY))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp, start = 24.dp, end = 24.dp)
                .widthIn(max = 460.dp)
        ) {
            Text(
                text = "TE DESCUBRIERON",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFFF5E5B),
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Prendiste la luz mientras la sombra con cuernos miraba tu torre.",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFECE2DC),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Surface(
                onClick = onRetry,
                color = Color(0xFF7A1D1F),
                border = BorderStroke(2.dp, Color(0xFFFF9F9D)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("discovered_retry_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "REINTENTAR (2:27 AM)",
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
            Surface(
                onClick = onOpenMenu,
                color = Color(0xFF1A1518),
                border = BorderStroke(1.dp, Color(0xFF5D4B52)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("discovered_menu_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "MENÚ",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFD0C4C8),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * Full-screen atmospheric night view matching the user's attached reference image:
 * pale weathered horizontal wooden balcony rail with a horned goat/deer skull resting over it,
 * vertical weathered deck planks with dark seams below, and 3 flickering candles lighting up the skull.
 */
@Composable
fun SkullAtDoorOverlay(
    onGoInsideAndClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "candle_flicker")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("skull_at_door_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val flicker = 0.88f + sin(phase * 3.1f) * 0.08f + sin(phase * 7.3f) * 0.04f

            // Deep cold blue-black night forest sky background
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF010205), Color(0xFF040712), Color(0xFF091021), Color(0xFF050810))
                )
            )

            // Warm golden-amber candlelight radial wash radiating upward from the 3 candles
            val candleBaseY = h * 0.69f
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFFFE59E).copy(alpha = 0.72f * flicker),
                        0.28f to Color(0xFFD98E3A).copy(alpha = 0.42f * flicker),
                        0.62f to Color(0xFF6B3E16).copy(alpha = 0.16f * flicker),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(cx, candleBaseY - h * 0.11f),
                    radius = minOf(w, h) * 0.56f
                ),
                center = Offset(cx, candleBaseY - h * 0.11f),
                radius = minOf(w, h) * 0.56f
            )

            // Foreground weathered vertical wooden deck planks (bottom 29% of screen)
            val deckTop = h * 0.71f
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF8C8B84), Color(0xFF666662), Color(0xFF474849))
                ),
                topLeft = Offset(0f, deckTop),
                size = Size(w, h - deckTop)
            )
            // Warm glow pool cast on center planks right around candles
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFDD91).copy(alpha = 0.55f * flicker),
                        Color(0xFF9C7245).copy(alpha = 0.22f * flicker),
                        Color.Transparent
                    ),
                    center = Offset(cx, deckTop + 10f),
                    radius = w * 0.28f
                ),
                topLeft = Offset(0f, deckTop),
                size = Size(w, h - deckTop)
            )
            // Dark vertical plank seams tapering slightly in perspective
            val seamOffsets = listOf(-0.28f, -0.09f, 0.12f, 0.30f)
            seamOffsets.forEach { frac ->
                val sxTop = cx + w * frac
                val sxBot = cx + w * (frac * 1.28f)
                drawLine(
                    color = Color(0xFF1A1B1D),
                    start = Offset(sxTop, deckTop),
                    end = Offset(sxBot, h),
                    strokeWidth = 7f,
                    cap = StrokeCap.Round
                )
            }

            // Pale weathered horizontal wooden balcony rail
            val railY = h * 0.44f
            val railH = h * 0.082f
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF565550),
                        0.30f to Color(0xFF9C937F),
                        0.50f to Color(0xFFD8CCA8),
                        0.72f to Color(0xFF9F947B),
                        1.0f to Color(0xFF54524C)
                    )
                ),
                topLeft = Offset(0f, railY),
                size = Size(w, railH)
            )
            drawRect(Color(0xFF2B2822), Offset(0f, railY + railH), Size(w, 6f))
            // Faint warm upward highlight under skull on the rail
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0xFFFFF1C7).copy(alpha = 0.65f * flicker), Color.Transparent)
                ),
                topLeft = Offset(cx - w * 0.18f, railY),
                size = Size(w * 0.36f, railH)
            )

            // Horned goat/deer skull resting over the horizontal rail
            val skullW = minOf(w, h) * 0.25f
            val skullTop = h * 0.26f
            val snoutBot = railY + railH + h * 0.055f

            // Curved dark-tipped horns flaring outward into pitch-black sky
            val leftHorn = Path().apply {
                moveTo(cx - skullW * 0.36f, skullTop + skullW * 0.06f)
                quadraticTo(cx - skullW * 0.56f, skullTop - skullW * 0.42f, cx - skullW * 1.05f, skullTop - skullW * 0.88f)
                quadraticTo(cx - skullW * 0.68f, skullTop - skullW * 0.34f, cx - skullW * 0.44f, skullTop - skullW * 0.05f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(cx + skullW * 0.36f, skullTop + skullW * 0.06f)
                quadraticTo(cx + skullW * 0.56f, skullTop - skullW * 0.42f, cx + skullW * 1.05f, skullTop - skullW * 0.88f)
                quadraticTo(cx + skullW * 0.68f, skullTop - skullW * 0.34f, cx + skullW * 0.44f, skullTop - skullW * 0.05f)
                close()
            }
            drawPath(
                leftHorn,
                Brush.linearGradient(
                    listOf(Color(0xFF9C9892), Color(0xFF3E424C), Color(0xFF141821)),
                    start = Offset(cx - skullW * 0.38f, skullTop),
                    end = Offset(cx - skullW * 1.05f, skullTop - skullW * 0.88f)
                )
            )
            drawPath(
                rightHorn,
                Brush.linearGradient(
                    listOf(Color(0xFF9C9892), Color(0xFF3E424C), Color(0xFF141821)),
                    start = Offset(cx + skullW * 0.38f, skullTop),
                    end = Offset(cx + skullW * 1.05f, skullTop - skullW * 0.88f)
                )
            )

            // Main pale bone skull silhouette (cranium + cheekbones + elongated snout)
            val skullPath = Path().apply {
                moveTo(cx - skullW * 0.42f, skullTop)
                quadraticTo(cx, skullTop + skullW * 0.05f, cx + skullW * 0.42f, skullTop)
                lineTo(cx + skullW * 0.47f, skullTop + skullW * 0.25f)
                lineTo(cx + skullW * 0.56f, skullTop + skullW * 0.33f) // right brow/cheekbone
                lineTo(cx + skullW * 0.42f, skullTop + skullW * 0.44f)
                lineTo(cx + skullW * 0.27f, railY + railH * 0.9f)
                lineTo(cx + skullW * 0.16f, snoutBot - 8f)
                quadraticTo(cx, snoutBot + 8f, cx - skullW * 0.16f, snoutBot - 8f)
                lineTo(cx - skullW * 0.27f, railY + railH * 0.9f)
                lineTo(cx - skullW * 0.42f, skullTop + skullW * 0.44f)
                lineTo(cx - skullW * 0.56f, skullTop + skullW * 0.33f) // left brow/cheekbone
                lineTo(cx - skullW * 0.47f, skullTop + skullW * 0.25f)
                close()
            }
            drawPath(
                skullPath,
                Brush.verticalGradient(
                    listOf(Color(0xFFD6CEBD), Color(0xFFFFF8E2), Color(0xFFF3E6C6), Color(0xFFD4C6A9)),
                    startY = skullTop,
                    endY = snoutBot
                )
            )
            // Soft forehead shadow between horn bases
            drawOval(
                Color(0xFF70583F).copy(alpha = 0.42f),
                Offset(cx - skullW * 0.24f, skullTop + 6f),
                Size(skullW * 0.48f, skullW * 0.28f)
            )
            // Hollow dark eye sockets & nasal tip
            drawOval(Color(0xFF281D15), Offset(cx - skullW * 0.41f, skullTop + skullW * 0.28f), Size(skullW * 0.13f, skullW * 0.09f))
            drawOval(Color(0xFF281D15), Offset(cx + skullW * 0.28f, skullTop + skullW * 0.28f), Size(skullW * 0.13f, skullW * 0.09f))
            drawOval(Color(0xFF241B14), Offset(cx - skullW * 0.11f, snoutBot - 16f), Size(skullW * 0.08f, skullW * 0.14f))
            drawOval(Color(0xFF241B14), Offset(cx + skullW * 0.03f, snoutBot - 16f), Size(skullW * 0.08f, skullW * 0.14f))
            drawPath(skullPath, Color(0xFF2E2218), style = Stroke(width = 2.5f))

            // 3 small glowing flickering candles on the weathered deck planks
            val candles = listOf(
                Triple(cx - skullW * 0.19f, deckTop - 8f, 1.0f),
                Triple(cx + skullW * 0.15f, deckTop + 14f, 0.86f),
                Triple(cx + skullW * 0.02f, deckTop + 26f, 0.72f)
            )
            candles.forEachIndexed { idx, (kx, ky, scale) ->
                val sway = sin(phase * 3.8f + idx * 1.9f) * 3f
                val ch = 34f * scale
                val cw = 20f * scale
                // Wax body
                drawRoundRect(
                    Color(0xFFFFF5DC),
                    Offset(kx - cw * 0.5f, ky - ch * 0.35f),
                    Size(cw, ch),
                    CornerRadius(6f, 6f)
                )
                // Bright golden halo
                drawCircle(
                    Color(0xFFFFCF6E).copy(alpha = 0.55f * flicker),
                    radius = 28f * scale,
                    center = Offset(kx + sway * 0.4f, ky - ch * 0.55f)
                )
                // Flame
                val flame = Path().apply {
                    moveTo(kx - 7f * scale, ky - ch * 0.35f)
                    quadraticTo(kx + sway, ky - ch * 1.15f, kx + 7f * scale, ky - ch * 0.35f)
                    close()
                }
                drawPath(flame, Color(0xFFFFFBF0))
            }

            // Subtle retro scanlines & vignette
            var sy = 0f
            while (sy < h) {
                drawRect(Color.Black.copy(alpha = 0.11f), Offset(0f, sy), Size(w, 1.5f))
                sy += 4f
            }
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.55f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.72f)
                    ),
                    center = Offset(cx, h * 0.48f),
                    radius = maxOf(w, h) * 0.65f
                )
            )
        }

        // Jack's verbatim thought at the bottom + button to step back inside and close door
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 18.dp)
                .widthIn(max = 520.dp)
        ) {
            Surface(
                color = Color(0xE010141B),
                border = BorderStroke(1.5.dp, Color(0xFFD4BA7A)),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "\"${Night3Script.SKULL_THOUGHT}\"",
                    fontFamily = FontFamily.Monospace,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFFFFE59E),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            Surface(
                onClick = onGoInsideAndClose,
                color = Color(0xFF28201B),
                border = BorderStroke(2.dp, Color(0xFFE0B45A)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("skull_close_door_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "VOLVER ADENTRO Y CERRAR LA PUERTA",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFFFF4D6),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * Full black screen displaying "Noche 3".
 */
@Composable
fun Noche3CardOverlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onContinue() }
            .testTag("noche3_card_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Noche 3",
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 46.sp,
                letterSpacing = 5.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "TOCA PARA CONTINUAR",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF8B95A5),
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

/**
 * Dark screen with yellow/parchment reflection monologue following "Noche 3".
 */
@Composable
fun Noche3MonologueOverlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onContinue() }
            .testTag("noche3_monologue_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 620.dp)
        ) {
            Night3Script.MONOLOGUE_LINES.forEach { line ->
                Text(
                    text = line,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFD866),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "TOCA PARA CONTINUAR",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF7D8594),
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

/**
 * Full black screen displaying "8:34 PM".
 */
@Composable
fun Time834CardOverlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onContinue() }
            .testTag("time_834_card_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "8:34 PM",
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 52.sp,
                letterSpacing = 6.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "TOCA PARA CONTINUAR",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF8B95A5),
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

/**
 * Minimal resting badge shown on the 8:34 PM balcony dusk sky ending.
 */
@Composable
fun Ending834Banner(
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ending_834_banner")
    ) {
        Surface(
            color = Color(0xAA0C101B),
            border = BorderStroke(1.dp, Color(0xFF6B5C82)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        ) {
            Text(
                text = "8:34 PM  ·  NOCHE 3",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFF3D7A6),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        Surface(
            onClick = onOpenMenu,
            color = Color(0xCC121622),
            border = BorderStroke(1.dp, Color(0xFF6B5C82)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .height(48.dp)
                .testTag("ending_834_menu_button")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "MENÚ",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFE7DCEB),
                    fontSize = 12.sp
                )
            }
        }
    }
}
