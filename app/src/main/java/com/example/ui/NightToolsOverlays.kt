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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handheld Wind Meter overlay matching the attached reference photo:
 * 3 spinning metallic cups on top, brushed gray body, glowing bright green LCD
 * showing "20" / "KNOTS", and a "Usar" button on the side.
 */
@Composable
fun WindMeterOverlay(
    knots: Int = 20,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "wind_spin")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "anemometer_phase"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xDD070E18))
            .testTag("wind_meter_overlay")
    ) {
        // Subtle night pine sky backdrop behind the handheld device
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1D38), Color(0xFF081426), Color(0xFF050A12))
                )
            )
            // Pine silhouettes
            val pineCol = Color(0xFF040910)
            for (i in 0..8) {
                val cx = size.width * (i / 8f)
                val topY = size.height * (0.28f + (i % 3) * 0.08f)
                val p = Path().apply {
                    moveTo(cx, topY)
                    lineTo(cx - 48f, size.height * 0.72f)
                    lineTo(cx + 48f, size.height * 0.72f)
                    close()
                }
                drawPath(p, pineCol)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // "Usar" badge / button matching reference screenshot left side
                Surface(
                    onClick = onClose,
                    color = Color(0xFF1F2B38),
                    border = BorderStroke(2.dp, Color(0xFF68E86A)),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("wind_meter_use_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "Usar",
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }

                // Handheld gray anemometer body with 3 spinning metallic cups
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(modifier = Modifier.size(width = 210.dp, height = 82.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.56f
                        val radiusX = 72f
                        // Central vertical axle
                        drawRect(Color(0xFF6D747E), topLeft = Offset(cx - 6f, cy), size = Size(12f, 36f))
                        // 3 cups orbiting in perspective sorted back-to-front
                        val cups = (0..2).map { idx ->
                            val a = phase + idx * (2.0 * PI / 3.0).toFloat()
                            val x = cx + cos(a) * radiusX
                            val depth = sin(a)
                            Triple(x, cy + depth * 12f, depth)
                        }.sortedBy { it.third }

                        cups.forEach { (cupX, cupY, depth) ->
                            // Arm bar
                            drawLine(
                                color = Color(0xFFC2C8D0),
                                start = Offset(cx, cy),
                                end = Offset(cupX, cupY),
                                strokeWidth = 5f
                            )
                            val cupR = 26f + depth * 6f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFF4E6), Color(0xFFB59482), Color(0xFF473A34)),
                                    center = Offset(cupX - 6f, cupY - 6f),
                                    radius = cupR * 1.15f
                                ),
                                radius = cupR,
                                center = Offset(cupX, cupY)
                            )
                            drawCircle(
                                color = Color(0xFF28201D),
                                radius = cupR,
                                center = Offset(cupX, cupY),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                            )
                        }
                    }

                    // Brushed metallic body + bright green LCD display
                    Box(
                        modifier = Modifier
                            .width(156.dp)
                            .height(176.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF9EA2AA), Color(0xFFC4BDB9), Color(0xFF7D7878))
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(3.dp, Color(0xFF33363D), RoundedCornerShape(8.dp))
                            .padding(top = 18.dp, start = 16.dp, end = 16.dp, bottom = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Bright green backlit LCD screen showing "20" / "KNOTS"
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .background(Color(0xFF8CFF4A), RoundedCornerShape(6.dp))
                                    .border(3.dp, Color(0xFF3E6B24), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$knots",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF142E0E),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 44.sp,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                                Text(
                                    text = "KNOTS",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF1B3A14),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                            }

                            // Tiny bottom power button
                            Box(
                                modifier = Modifier
                                    .size(width = 26.dp, height = 14.dp)
                                    .background(Color(0xFF636870), RoundedCornerShape(2.dp))
                                    .border(1.5.dp, Color(0xFF2B2F36), RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }

            Text(
                text = "Viento actual: $knots nudos (kn) — Toca «Usar» para guardar lectura",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFC8FFE0),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Close-up cabin thermometer reading exactly 46.5 °F.
 */
@Composable
fun ThermometerOverlay(
    tempText: String = "46.5 °F",
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xCC06090F))
            .clickable(onClick = onClose)
            .testTag("thermometer_overlay")
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .background(Color(0xFFEAE4D5), RoundedCornerShape(6.dp))
                .border(3.dp, Color(0xFF2B241E), RoundedCornerShape(6.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "TERMÓMETRO — TORRE 11",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF2B241E),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Canvas(modifier = Modifier.size(width = 48.dp, height = 112.dp)) {
                    drawRoundRect(
                        color = Color(0xFFB5B8BD),
                        topLeft = Offset(14f, 6f),
                        size = Size(20f, 78f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRect(
                        color = Color(0xFFD93E30),
                        topLeft = Offset(19f, 40f),
                        size = Size(10f, 46f)
                    )
                    drawCircle(
                        color = Color(0xFFD93E30),
                        radius = 18f,
                        center = Offset(24f, 90f)
                    )
                    for (y in 18..72 step 10) {
                        drawLine(Color(0xFF2B241E), Offset(8f, y.toFloat()), Offset(14f, y.toFloat()), strokeWidth = 2f)
                        drawLine(Color(0xFF2B241E), Offset(34f, y.toFloat()), Offset(40f, y.toFloat()), strokeWidth = 2f)
                    }
                }

                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = tempText,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFB83226),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp
                    )
                    Text(
                        text = "Temperatura exterior\nactual registrada.",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF3E352B),
                        fontSize = 11.sp
                    )
                }
            }

            Surface(
                onClick = onClose,
                color = Color(0xFF2B3B32),
                border = BorderStroke(2.dp, Color(0xFF141C17)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 140.dp)
                    .testTag("thermometer_close_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text("ENTENDIDO", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Dual-lens binocular night sky view confirming the weather condition is "Clear".
 */
@Composable
fun BinocularsSkyOverlay(
    skyWeather: com.example.game.SkyWeather = com.example.game.SkyWeather.NIGHT_CLEAR,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (skyWeather) {
        com.example.game.SkyWeather.DAY_CLEAR -> Color(0xFF5C76B2)
        com.example.game.SkyWeather.DUSK_CLOUDY -> Color(0xFF181938)
        com.example.game.SkyWeather.NIGHT_CLOUDY -> Color(0xFF0A101B)
        com.example.game.SkyWeather.NIGHT_CLEAR -> Color(0xFF06101F)
    }
    val statusText = when (skyWeather) {
        com.example.game.SkyWeather.DAY_CLEAR -> "CIELO DESPEJADO (Clear) — Mañana soleada"
        com.example.game.SkyWeather.DUSK_CLOUDY -> "ATARDECER NUBLADO (Cloud) — Nubes en el horizonte"
        com.example.game.SkyWeather.NIGHT_CLOUDY -> "CIELO NUBLADO (Cloud) — Nubes y lluvia ligera"
        com.example.game.SkyWeather.NIGHT_CLEAR -> "CIELO DESPEJADO (Clear) — Sin nubes ni tormenta"
    }
    val badgeBorder = when (skyWeather) {
        com.example.game.SkyWeather.DAY_CLEAR -> Color(0xFFFFD87A)
        com.example.game.SkyWeather.DUSK_CLOUDY -> Color(0xFFE09AB8)
        com.example.game.SkyWeather.NIGHT_CLOUDY -> Color(0xFF8FB0D4)
        com.example.game.SkyWeather.NIGHT_CLEAR -> Color(0xFF68E8C8)
    }
    val pineColor = when (skyWeather) {
        com.example.game.SkyWeather.DAY_CLEAR -> Color(0xFF2C4238)
        com.example.game.SkyWeather.DUSK_CLOUDY -> Color(0xFF151829)
        com.example.game.SkyWeather.NIGHT_CLOUDY,
        com.example.game.SkyWeather.NIGHT_CLEAR -> Color(0xFF03070D)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(onClick = onClose)
            .testTag("binoculars_sky_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (skyWeather) {
                com.example.game.SkyWeather.DAY_CLEAR -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF5C76B2), Color(0xFF88A4C4), Color(0xFFE4B89E))
                        )
                    )
                    // Subtle pixel-style morning birds
                    val birds = listOf(0.32f to 0.30f, 0.44f to 0.25f, 0.62f to 0.34f, 0.70f to 0.28f)
                    birds.forEach { (bx, by) ->
                        val cx = w * bx
                        val cy = h * by
                        drawLine(Color(0xFF23202A), Offset(cx - 12f, cy - 5f), Offset(cx, cy + 2f), strokeWidth = 3f)
                        drawLine(Color(0xFF23202A), Offset(cx, cy + 2f), Offset(cx + 12f, cy - 5f), strokeWidth = 3f)
                    }
                }
                com.example.game.SkyWeather.DUSK_CLOUDY -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF121438), Color(0xFF2B2854), Color(0xFF7A4864), Color(0xFFC47A58))
                        )
                    )
                    val duskStars = listOf(
                        0.24f to 0.24f, 0.34f to 0.19f, 0.42f to 0.28f, 0.54f to 0.21f,
                        0.66f to 0.26f, 0.74f to 0.18f, 0.29f to 0.36f, 0.61f to 0.33f
                    )
                    duskStars.forEach { (sx, sy) ->
                        drawCircle(Color(0xFFF4ECFF), radius = 3f, center = Offset(w * sx, h * sy))
                    }
                    // Drifting dusk clouds matching Tower 11 dusk sky
                    val clouds = listOf(0.22f to 0.40f, 0.48f to 0.36f, 0.64f to 0.46f, 0.32f to 0.52f)
                    clouds.forEach { (cx, cy) ->
                        drawRect(Color(0xB83E355C), topLeft = Offset(w * cx, h * cy), size = androidx.compose.ui.geometry.Size(w * 0.18f, 20f))
                        drawRect(Color(0xA65D466E), topLeft = Offset(w * cx + 24f, h * cy - 12f), size = androidx.compose.ui.geometry.Size(w * 0.10f, 14f))
                    }
                }
                com.example.game.SkyWeather.NIGHT_CLOUDY -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF090E1A), Color(0xFF141D2D), Color(0xFF1B2638))
                        )
                    )
                    // Heavy overcast night clouds
                    val clouds = listOf(0.14f to 0.24f, 0.36f to 0.18f, 0.56f to 0.28f, 0.26f to 0.42f, 0.52f to 0.46f)
                    clouds.forEach { (cx, cy) ->
                        drawRect(Color(0xCC242E3D), topLeft = Offset(w * cx, h * cy), size = androidx.compose.ui.geometry.Size(w * 0.22f, 28f))
                        drawRect(Color(0xBB2F3C4F), topLeft = Offset(w * cx + 28f, h * cy - 14f), size = androidx.compose.ui.geometry.Size(w * 0.13f, 18f))
                    }
                    // Light diagonal rain streaks matching outdoor night rain
                    for (i in 0..28) {
                        val rx = ((i * 67) % 100) / 100f * w
                        val ry = ((i * 43) % 80) / 100f * h
                        drawLine(Color(0x559FB8D4), Offset(rx, ry), Offset(rx + 6f, ry + 20f), strokeWidth = 2f)
                    }
                }
                com.example.game.SkyWeather.NIGHT_CLEAR -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF050B18), Color(0xFF0E203C), Color(0xFF152942))
                        )
                    )
                    val stars = listOf(
                        0.22f to 0.25f, 0.30f to 0.42f, 0.38f to 0.22f, 0.44f to 0.36f,
                        0.56f to 0.28f, 0.63f to 0.40f, 0.71f to 0.24f, 0.78f to 0.38f,
                        0.26f to 0.56f, 0.48f to 0.52f, 0.68f to 0.55f, 0.34f to 0.30f,
                        0.60f to 0.18f, 0.74f to 0.48f, 0.42f to 0.46f
                    )
                    stars.forEach { (sx, sy) ->
                        drawCircle(Color(0xFFEAF2FF), radius = 3.5f, center = Offset(w * sx, h * sy))
                    }
                    drawCircle(Color(0xFFF5E8C8), radius = 26f, center = Offset(w * 0.62f, h * 0.34f))
                    drawCircle(Color(0xFF0B1930), radius = 22f, center = Offset(w * 0.64f, h * 0.31f))
                }
            }

            // Distant pine ridge
            val ridge = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.72f)
                lineTo(w * 0.18f, h * 0.64f)
                lineTo(w * 0.32f, h * 0.70f)
                lineTo(w * 0.52f, h * 0.62f)
                lineTo(w * 0.72f, h * 0.68f)
                lineTo(w * 0.88f, h * 0.61f)
                lineTo(w, h * 0.70f)
                lineTo(w, h)
                close()
            }
            drawPath(ridge, pineColor)

            // Black double-lens binocular mask cutout (Union + Difference avoids black center overlap)
            val r = size.minDimension * 0.40f
            val lenses = Path().apply {
                val left = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            w * 0.36f - r,
                            h * 0.50f - r,
                            w * 0.36f + r,
                            h * 0.50f + r
                        )
                    )
                }
                val right = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            w * 0.64f - r,
                            h * 0.50f - r,
                            w * 0.64f + r,
                            h * 0.50f + r
                        )
                    )
                }
                op(left, right, androidx.compose.ui.graphics.PathOperation.Union)
            }
            val fullRect = Path().apply { addRect(androidx.compose.ui.geometry.Rect(0f, 0f, w, h)) }
            val mask = Path().apply { op(fullRect, lenses, androidx.compose.ui.graphics.PathOperation.Difference) }
            drawPath(mask, Color.Black)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xD90B1522), RoundedCornerShape(4.dp))
                    .border(1.5.dp, badgeBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = statusText,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFD8FFF5),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Surface(
                onClick = onClose,
                color = Color(0xFF1A2838),
                border = BorderStroke(1.5.dp, Color.White),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("binoculars_close_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 22.dp)) {
                    Text("BAJAR BINOCULARES", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Full black screen displaying "3:26 AM" when Jack turns off the lights and goes to sleep.
 */
@Composable
fun Sleep326Overlay(
    onWakeUp: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2600L)
        onWakeUp()
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onWakeUp)
            .testTag("sleep_326_overlay")
    ) {
        Text(
            text = "3:26 AM",
            fontFamily = FontFamily.Monospace,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            letterSpacing = 6.sp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
