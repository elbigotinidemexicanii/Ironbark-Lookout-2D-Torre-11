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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.Night3HikerScript
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive twin-lens dusk binoculars overlay where the lenses start dirty/smudged
 * and the player taps/wipes the 6 dirt spots to clean them.
 */
@Composable
fun DirtyBinocularsOverlay(
    onFinishedCleaning: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 6 smudge positions expressed as normalized offsets inside the box (-0.5..0.5)
    val smudgeCleared = remember { mutableStateListOf(false, false, false, false, false, false) }
    val clearedCount = smudgeCleared.count { it }
    val allClean = clearedCount == smudgeCleared.size

    val smudgeCoords = remember {
        listOf(
            Pair(0.24f, 0.34f),
            Pair(0.36f, 0.56f),
            Pair(0.22f, 0.62f),
            Pair(0.66f, 0.32f),
            Pair(0.76f, 0.52f),
            Pair(0.64f, 0.64f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("dirty_binoculars_overlay")
    ) {
        // Dusk pine canopy seen through twin binocular lenses
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val r = minOf(w * 0.29f, h * 0.44f)
            val leftC = Offset(w * 0.33f, h * 0.46f)
            val rightC = Offset(w * 0.67f, h * 0.46f)

            val lensPath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(leftC.x - r, leftC.y - r, leftC.x + r, leftC.y + r))
                addOval(androidx.compose.ui.geometry.Rect(rightC.x - r, rightC.y - r, rightC.x + r, rightC.y + r))
            }

            // Fill dusk view behind binoculars
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF15182B), Color(0xFF282B47), Color(0xFF5D465E), Color(0xFF1A2029))
                )
            )
            // Pine tree silhouettes spanning horizon
            var tx = 0f
            var i = 0
            while (tx < w + 30f) {
                val th = h * (0.28f + (i % 4) * 0.055f)
                val baseY = h * 0.78f
                val pine = Path().apply {
                    moveTo(tx, baseY - th)
                    lineTo(tx - 34f, baseY)
                    lineTo(tx + 34f, baseY)
                    close()
                }
                drawPath(pine, if (i % 2 == 0) Color(0xFF10151E) else Color(0xFF18202D))
                tx += 38f
                i++
            }

            // Subtle dirt haze fading out as player wipes smudges
            val dirtAlpha = (1f - (clearedCount / smudgeCleared.size.toFloat())) * 0.46f
            if (dirtAlpha > 0.01f) {
                drawRect(Color(0xFF6B5C49).copy(alpha = dirtAlpha))
            }

            // Outer black binocular mask using even-odd fill
            val maskPath = Path().apply {
                fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                addRect(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
                addOval(androidx.compose.ui.geometry.Rect(leftC.x - r, leftC.y - r, leftC.x + r, leftC.y + r))
                addOval(androidx.compose.ui.geometry.Rect(rightC.x - r, rightC.y - r, rightC.x + r, rightC.y + r))
            }
            drawPath(maskPath, Color.Black)

            // Subtle brass/rubber rings + crosshair ticks
            drawPath(lensPath, Color(0xFF232933), style = Stroke(width = 8f))
            drawLine(Color(0x66DCE4F2), Offset(w * 0.5f - 18f, h * 0.46f), Offset(w * 0.5f + 18f, h * 0.46f), 2f)
            drawLine(Color(0x66DCE4F2), Offset(leftC.x, leftC.y - 16f), Offset(leftC.x, leftC.y + 16f), 1.5f)
            drawLine(Color(0x66DCE4F2), Offset(rightC.x, rightC.y - 16f), Offset(rightC.x, rightC.y + 16f), 1.5f)
        }

        // Interactive tappable dirt smudges overlaid across both lenses
        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val boxW = maxWidth
            val boxH = maxHeight
            smudgeCoords.forEachIndexed { idx, (fx, fy) ->
                if (!smudgeCleared[idx]) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (boxW.toPx() * fx - 32.dp.toPx()).roundToInt(),
                                    y = (boxH.toPx() * fy - 32.dp.toPx()).roundToInt()
                                )
                            }
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA6A5A45))
                            .clickable { smudgeCleared[idx] = true }
                            .testTag("binocular_smudge_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "LIMPIAR",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFE8DEC8),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Top badge showing clean progress
        Surface(
            color = Color(0xCC111622),
            border = BorderStroke(1.dp, if (allClean) Color(0xFF7BE0A0) else Color(0xFFD4BA7A)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        ) {
            Text(
                text = if (allClean) {
                    "BINOCULARES LIMPIOS (6/6)"
                } else {
                    "TOCA LAS MANCHAS PARA LIMPIAR ($clearedCount/6)"
                },
                fontFamily = FontFamily.Monospace,
                color = if (allClean) Color(0xFF9DF0B8) else Color(0xFFFFE59E),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        // Bottom verbatim monologue + button when all smudges are cleaned
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 580.dp)
        ) {
            Surface(
                color = Color(0xE00F131B),
                border = BorderStroke(1.5.dp, Color(0xFFD4BA7A)),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = if (allClean) {
                        "\"${Night3HikerScript.BINOCULARS_CLEAN_THOUGHT}\""
                    } else {
                        "\"${Night3HikerScript.BINOCULARS_SCAN_THOUGHT}\""
                    },
                    fontFamily = FontFamily.Monospace,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFFFFE59E),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            if (allClean) {
                Surface(
                    onClick = onFinishedCleaning,
                    color = Color(0xFF283A52),
                    border = BorderStroke(2.dp, Color(0xFFFFD875)),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("lower_binoculars_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 22.dp)) {
                        Text(
                            text = "BAJAR BINOCULARES",
                            fontFamily = FontFamily.Monospace,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dramatic dusk-sky view showing a bright crimson flare rising over the dark pines.
 */
@Composable
fun FlareSkyOverlay(
    onContinueToTower: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "flare")
    val rise by transition.animateFloat(
        initialValue = 0.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "rise"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("flare_sky_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF101325), Color(0xFF242442), Color(0xFF563E52), Color(0xFF151924))
                )
            )
            // Twinkling dusk stars
            for (i in 0..28) {
                val sx = (i * 89 + 21) % w.toInt()
                val sy = (i * 47 + 12) % (h * 0.45f).toInt().coerceAtLeast(1)
                drawCircle(Color(0xFFF3ECFF).copy(alpha = 0.55f + sin(rise * 6f + i) * 0.25f), 2f, Offset(sx.toFloat(), sy.toFloat()))
            }

            val flareX = w * 0.62f
            val flareY = h * (0.48f - rise * 0.14f)
            // Smoke trail beneath the falling/rising flare
            drawLine(
                color = Color(0xAAFFB59A),
                start = Offset(flareX - 10f, h * 0.72f),
                end = Offset(flareX, flareY),
                strokeWidth = 6f
            )
            // Crimson-orange atmospheric glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFF5E0), Color(0xFFFF5C33).copy(alpha = 0.85f), Color(0xFFB31B1B).copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(flareX, flareY),
                    radius = minOf(w, h) * 0.34f
                ),
                center = Offset(flareX, flareY),
                radius = minOf(w, h) * 0.34f
            )
            // Bright flare core
            drawCircle(Color.White, radius = 9f + rise * 3f, center = Offset(flareX, flareY))

            // Dark pine horizon silhouette lit red near the flare
            var tx = 0f
            var idx = 0
            while (tx < w + 36f) {
                val th = h * (0.24f + (idx % 4) * 0.055f)
                val baseY = h
                val pine = Path().apply {
                    moveTo(tx, baseY - th)
                    lineTo(tx - 38f, baseY)
                    lineTo(tx + 38f, baseY)
                    close()
                }
                drawPath(pine, if (kotlin.math.abs(tx - flareX) < w * 0.18f) Color(0xFF281216) else Color(0xFF0A0E16))
                tx += 34f
                idx++
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
        ) {
            Surface(
                color = Color(0xDD1A0C10),
                border = BorderStroke(1.5.dp, Color(0xFFFF7A59)),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "¡Una luz de bengala acaba de subir en el cielo!",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFE5CC),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            Surface(
                onClick = onContinueToTower,
                color = Color(0xFF8C261B),
                border = BorderStroke(2.dp, Color(0xFFFFD875)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("flare_enter_tower_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 22.dp)) {
                    Text(
                        text = "IR A LA RADIO DE LA TORRE",
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * Subtle resting badge shown after the Hiker radio call cuts to dead silence.
 */
@Composable
fun EndingHikerSilentBanner(
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ending_hiker_silent_banner")
    ) {
        Surface(
            color = Color(0xBB0C0E14),
            border = BorderStroke(1.dp, Color(0xFF6A4E56)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "RADIO EN SILENCIO  ·  FIN ACTUAL",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFE3C9CE),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
            }
        }
        Surface(
            onClick = onOpenMenu,
            color = Color(0xCC121622),
            border = BorderStroke(1.dp, Color(0xFF6A4E56)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .height(48.dp)
                .testTag("ending_hiker_menu_button")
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

/**
 * Subtle resting badge shown after Billy leaves and Jack sets the supply box down on the floor.
 */
@Composable
fun EndingBillySuppliesBanner(
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ending_billy_supplies_banner")
    ) {
        Surface(
            color = Color(0xBB0C0E14),
            border = BorderStroke(1.dp, Color(0xFF9E7B52)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "SUMINISTROS EN SUELO  ·  FIN ACTUAL",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFF3DEC0),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
            }
        }
        Surface(
            onClick = onOpenMenu,
            color = Color(0xCC121622),
            border = BorderStroke(1.dp, Color(0xFF9E7B52)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .height(48.dp)
                .testTag("ending_billy_menu_button")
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
