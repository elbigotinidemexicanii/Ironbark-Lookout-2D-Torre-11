package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

/**
 * Drowsy blinking eyelid vignette rendered over Tower 11 while Jack wakes up still in bed at 3:26 AM.
 */
@Composable
fun SleepyEyelidOverlay(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "sleepy_blink")
    val lidFraction by infinite.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eyelid_close"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        // Soft sleepy bluish haze
        drawRect(Color(0x4D060A14))
        val h = size.height
        val lidH = h * lidFraction
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF000000), Color(0xEB020408), Color(0x00000000)),
                startY = 0f,
                endY = lidH
            ),
            topLeft = Offset.Zero,
            size = Size(size.width, lidH)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x00000000), Color(0xEB020408), Color(0xFF000000)),
                startY = h - lidH,
                endY = h
            ),
            topLeft = Offset(0f, h - lidH),
            size = Size(size.width, lidH)
        )
    }
}

/**
 * Full black title card displaying "Noche 2" before transitioning to the bright morning balcony.
 */
@Composable
fun Noche2CardOverlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        delay(2600L)
        onContinue()
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onContinue)
            .testTag("noche_2_overlay")
    ) {
        Text(
            text = "Noche 2",
            fontFamily = FontFamily.Monospace,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 46.sp,
            letterSpacing = 5.sp
        )
    }
}

/**
 * Dual-lens night binoculars showing 2 shadowy figures walking through the forest with a flashlight cone.
 */
@Composable
fun BinocularsShadowsOverlay(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "shadow_walk")
    val walkProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shadow_x"
    )
    val bobPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bob"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("binoculars_shadows_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Deep dark night forest backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF040914), Color(0xFF091426), Color(0xFF050B12))
                )
            )
            // Faint distant trees
            val farPine = Color(0xFF03070D)
            for (i in 0..10) {
                val px = size.width * (i / 10f)
                val p = Path().apply {
                    moveTo(px, size.height * 0.28f + (i % 3) * 18f)
                    lineTo(px - 44f, size.height * 0.78f)
                    lineTo(px + 44f, size.height * 0.78f)
                    close()
                }
                drawPath(p, farPine)
            }
            // Forest ground trail
            drawRect(
                color = Color(0xFF080E14),
                topLeft = Offset(0f, size.height * 0.66f),
                size = Size(size.width, size.height * 0.34f)
            )

            // Two shadowy human figures walking slowly left-to-right holding a flashlight!
            val baseX = size.width * (0.28f + walkProgress * 0.44f)
            val groundY = size.height * 0.69f
            val bob1 = sin(bobPhase) * 3.5f
            val bob2 = sin(bobPhase + 1.8f) * 3.5f

            // Flashlight cone projecting forward from the front shadow figure
            val beamOrigin = Offset(baseX + 26f, groundY - 34f + bob1)
            val beamPath = Path().apply {
                moveTo(beamOrigin.x, beamOrigin.y)
                lineTo(beamOrigin.x + 170f, beamOrigin.y - 46f)
                lineTo(beamOrigin.x + 185f, beamOrigin.y + 42f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xCCE8F0BA), Color(0x55C8D4A0), Color(0x00000000)),
                    startX = beamOrigin.x,
                    endX = beamOrigin.x + 185f
                )
            )
            drawCircle(Color(0xFFFFFFDC), radius = 5.5f, center = beamOrigin)

            // Shadow person 1 (leading, carrying flashlight)
            drawShadowPerson(baseX + 16f, groundY + bob1)
            // Shadow person 2 (following slightly behind)
            drawShadowPerson(baseX - 24f, groundY + bob2)

            // Binocular double-lens matte mask (Union + Difference avoids black overlap in middle)
            val r = size.minDimension * 0.40f
            val lenses = Path().apply {
                val left = Path().apply {
                    addOval(Rect(size.width * 0.36f - r, size.height * 0.50f - r, size.width * 0.36f + r, size.height * 0.50f + r))
                }
                val right = Path().apply {
                    addOval(Rect(size.width * 0.64f - r, size.height * 0.50f - r, size.width * 0.64f + r, size.height * 0.50f + r))
                }
                op(left, right, androidx.compose.ui.graphics.PathOperation.Union)
            }
            val fullRect = Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
            val mask = Path().apply { op(fullRect, lenses, androidx.compose.ui.graphics.PathOperation.Difference) }
            drawPath(mask, Color.Black)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xE00A1018), RoundedCornerShape(4.dp))
                    .border(1.5.dp, Color(0xFFE86A58), RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "2 figuras con aspecto de sombra caminan con una linterna...",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFE5DF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Surface(
                onClick = onClose,
                color = Color(0xFF1A2430),
                border = BorderStroke(1.5.dp, Color.White),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("binoculars_shadows_close_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 22.dp)) {
                    Text("BAJAR BINOCULARES", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawShadowPerson(cx: Float, footY: Float) {
    val col = Color(0xFF030508)
    val rim = Color(0xFF283444)
    // Torso
    drawRect(col, topLeft = Offset(cx - 10f, footY - 46f), size = Size(20f, 30f))
    // Legs
    drawRect(col, topLeft = Offset(cx - 9f, footY - 16f), size = Size(7f, 18f))
    drawRect(col, topLeft = Offset(cx + 2f, footY - 16f), size = Size(7f, 18f))
    // Head
    drawCircle(col, radius = 9.5f, center = Offset(cx, footY - 56f))
    // Subtle dark moonlight rim highlight so silhouettes read crisply
    drawCircle(rim, radius = 9.5f, center = Offset(cx, footY - 56f), style = Stroke(width = 1.6f))
}

/**
 * DSLR Camera Viewfinder faithful to the attached screenshot:
 * - Golden-pink sunrise horizon over layered pine silhouettes with flying birds
 * - Real zoom control (1.0x .. 3.0x)
 * - Outer & inner thin black corner brackets + center circle focus reticle
 * - Bottom black LED strip with bright yellow-green readouts: battery, SCN, L, 250, 5.5, exposure scale, ISO 100
 */
@Composable
fun CameraViewfinderOverlay(
    onPhotoTaken: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1.0f) }
    var flashAlpha by remember { mutableFloatStateOf(0f) }
    var shutterFired by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "birds_fly")
    val birdCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bird_x"
    )
    val flapPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bird_flap"
    )

    LaunchedEffect(shutterFired) {
        if (shutterFired) {
            flashAlpha = 0.92f
            delay(90L)
            flashAlpha = 0.45f
            delay(90L)
            flashAlpha = 0f
            delay(180L)
            onPhotoTaken()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camera_viewfinder_overlay")
    ) {
        // Main landscape viewfinder window
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Zoomable golden-pink morning horizon + mountain pines + flying birds
                withTransform({
                    scale(scaleX = zoom, scaleY = zoom, pivot = Offset(w * 0.5f, h * 0.5f))
                }) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF47578C),
                                Color(0xFF8C7DB2),
                                Color(0xFFDF98A4),
                                Color(0xFFFFD6A8),
                                Color(0xFFF3A78E)
                            )
                        )
                    )
                    // Bright morning sun glow slightly right of center (matches reference photo!)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFECC2), Color(0x00FFAA88)),
                            center = Offset(w * 0.58f, h * 0.50f),
                            radius = w * 0.24f
                        ),
                        radius = w * 0.24f,
                        center = Offset(w * 0.58f, h * 0.50f)
                    )

                    // Distant hazy mountain ridge
                    val farRidge = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.58f)
                        lineTo(w * 0.16f, h * 0.52f)
                        lineTo(w * 0.34f, h * 0.56f)
                        lineTo(w * 0.54f, h * 0.49f)
                        lineTo(w * 0.72f, h * 0.55f)
                        lineTo(w * 0.88f, h * 0.50f)
                        lineTo(w, h * 0.57f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(farRidge, Color(0xFFB3869C))

                    // Mid pine ridge
                    val midRidge = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.66f)
                        for (i in 0..24) {
                            val px = w * (i / 24f)
                            val peak = if (i % 2 == 0) h * (0.61f + (i % 3) * 0.025f) else h * 0.69f
                            lineTo(px, peak)
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(midRidge, Color(0xFF5D5378))

                    // Foreground dark pine silhouettes framing bottom left & right
                    val fgCol = Color(0xFF232234)
                    listOf(0.06f to 0.34f, 0.14f to 0.26f, 0.22f to 0.22f, 0.82f to 0.28f, 0.92f to 0.36f).forEach { (cx, hh) ->
                        val p = Path().apply {
                            moveTo(w * cx, h * (0.85f - hh))
                            lineTo(w * cx - 54f, h)
                            lineTo(w * cx + 54f, h)
                            close()
                        }
                        drawPath(p, fgCol)
                    }

                    // Flying birds across the sunrise sky!
                    val flap = sin(flapPhase) * 6f
                    val birdOffsets = listOf(
                        Triple(0.0f, 0.26f, 1.0f),
                        Triple(0.08f, 0.22f, 0.8f),
                        Triple(0.15f, 0.30f, 0.9f),
                        Triple(0.45f, 0.20f, 0.75f),
                        Triple(0.52f, 0.24f, 0.85f)
                    )
                    birdOffsets.forEach { (ox, oy, sc) ->
                        val bx = ((birdCycle + ox) % 1.15f) * w - w * 0.08f
                        val by = h * oy + sin(flapPhase * 0.5f + ox * 9f) * 5f
                        val wing = 11f * sc
                        val bPath = Path().apply {
                            moveTo(bx - wing, by - flap * sc)
                            quadraticTo(bx - wing * 0.35f, by - 5f * sc, bx, by)
                            quadraticTo(bx + wing * 0.35f, by - 5f * sc, bx + wing, by - flap * sc)
                        }
                        drawPath(bPath, Color(0xFF1F1B26), style = Stroke(width = 2.2f))
                    }
                }

                // Thin black DSLR viewfinder frame brackets + center focus circle (matches reference!)
                val padX = w * 0.14f
                val padY = h * 0.11f
                val br = 44f
                val lineW = 2.6f
                val frameCol = Color(0xD8141414)
                // Outer 4 corner brackets
                drawLine(frameCol, Offset(padX, padY), Offset(padX + br, padY), lineW)
                drawLine(frameCol, Offset(padX, padY), Offset(padX, padY + br), lineW)
                drawLine(frameCol, Offset(w - padX, padY), Offset(w - padX - br, padY), lineW)
                drawLine(frameCol, Offset(w - padX, padY), Offset(w - padX, padY + br), lineW)
                drawLine(frameCol, Offset(padX, h - padY), Offset(padX + br, h - padY), lineW)
                drawLine(frameCol, Offset(padX, h - padY), Offset(padX, h - padY - br), lineW)
                drawLine(frameCol, Offset(w - padX, h - padY), Offset(w - padX - br, h - padY), lineW)
                drawLine(frameCol, Offset(w - padX, h - padY), Offset(w - padX, h - padY - br), lineW)

                // Inner center focus box brackets
                val iw = w * 0.11f
                val ih = h * 0.18f
                val ib = 18f
                val cx = w * 0.5f
                val cy = h * 0.5f
                drawLine(frameCol, Offset(cx - iw, cy - ih), Offset(cx - iw + ib, cy - ih), 2f)
                drawLine(frameCol, Offset(cx - iw, cy - ih), Offset(cx - iw, cy - ih + ib), 2f)
                drawLine(frameCol, Offset(cx + iw, cy - ih), Offset(cx + iw - ib, cy - ih), 2f)
                drawLine(frameCol, Offset(cx + iw, cy - ih), Offset(cx + iw, cy - ih + ib), 2f)
                drawLine(frameCol, Offset(cx - iw, cy + ih), Offset(cx - iw + ib, cy + ih), 2f)
                drawLine(frameCol, Offset(cx - iw, cy + ih), Offset(cx - iw, cy + ih - ib), 2f)
                drawLine(frameCol, Offset(cx + iw, cy + ih), Offset(cx + iw - ib, cy + ih), 2f)
                drawLine(frameCol, Offset(cx + iw, cy + ih), Offset(cx + iw, cy + ih - ib), 2f)

                // Center circular reticle
                drawCircle(frameCol, radius = 26f, center = Offset(cx, cy), style = Stroke(width = 2.2f))

                // Shutter flash
                if (flashAlpha > 0f) {
                    drawRect(Color.White.copy(alpha = flashAlpha))
                }
            }

            // Zoom slider & hint caption on bottom center of viewfinder
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp, start = 20.dp, end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ZOOM ${String.format("%.1fx", zoom)}",
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .background(Color(0x99000000), RoundedCornerShape(3.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 1f..3f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFB8FF4A),
                        activeTrackColor = Color(0xFFB8FF4A),
                        inactiveTrackColor = Color(0x88FFFFFF)
                    ),
                    modifier = Modifier
                        .width(150.dp)
                        .testTag("camera_zoom_slider")
                )
                Surface(
                    onClick = { if (!shutterFired) shutterFired = true },
                    color = Color(0xFFD9E0E6),
                    border = BorderStroke(2.dp, Color.Black),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("camera_shutter_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                        Text(
                            text = "TOMAR FOTO",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
                Surface(
                    onClick = onClose,
                    color = Color(0xB3000000),
                    border = BorderStroke(1.dp, Color(0xFF9AA5B4)),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("camera_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text("SALIR", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }

        // Bottom black DSLR LED strip matching the attached screenshot's yellow-green readouts!
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(Color.Black)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val ledGreen = Color(0xFFD6FF5C)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Tiny battery bar icon
                Box(
                    modifier = Modifier
                        .size(width = 16.dp, height = 9.dp)
                        .border(1.5.dp, ledGreen)
                        .padding(1.5.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(ledGreen))
                }
                Text("SCN", fontFamily = FontFamily.Monospace, color = ledGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Text("L", fontFamily = FontFamily.Monospace, color = ledGreen, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("250", fontFamily = FontFamily.Monospace, color = ledGreen, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("5.5", fontFamily = FontFamily.Monospace, color = ledGreen, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("3·2·1·0·1·2·3", fontFamily = FontFamily.Monospace, color = ledGreen, fontSize = 10.sp)
            }
            Text("ISO 100", fontFamily = FontFamily.Monospace, color = ledGreen, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
    }
}

/**
 * Interactive daytime binoculars allowing the player to pan Oeste <-> Norte <-> Este
 * and spot the smoke column rising from the forest to the North.
 */
@Composable
fun BinocularsSmokeOverlay(
    onSmokeSpotted: () -> Unit,
    modifier: Modifier = Modifier
) {
    // pan = -1.0 (Oeste), 0.0 (Norte - smoke!), +1.0 (Este)
    var pan by remember { mutableFloatStateOf(-0.65f) }
    var zoom by remember { mutableFloatStateOf(1.0f) }
    val nearNorth = abs(pan) < 0.28f

    val infinite = rememberInfiniteTransition(label = "smoke_rise")
    val rise by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smoke_p"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("binoculars_smoke_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shiftX = -pan * w * 0.42f * zoom

            // Bright morning forest sky
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF4F87C4), Color(0xFF8BBCE0), Color(0xFFDCE6DC))
                )
            )

            // Distant pine mountain ridges shifting smoothly with pan & zoom
            val ridge = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.56f)
                for (i in -4..28) {
                    val rx = w * 0.5f + (w * (i / 20f - 0.5f)) * zoom + shiftX
                    val ry = h * 0.52f + ((abs(i) % 3) * 0.03f - 0.02f) * h * zoom
                    lineTo(rx, ry)
                }
                lineTo(w, h)
                close()
            }
            drawPath(ridge, Color(0xFF3E6154))

            // Rising gray smoke column located dead center at NORTE (pan == 0f)
            val smokeX = w * 0.5f + shiftX
            val smokeBaseY = h * 0.58f
            for (i in 0..8) {
                val t = ((rise + i / 9f) % 1f)
                val sx = smokeX + (sin(t * 7f + i) * 14f + t * 18f) * zoom
                val sy = smokeBaseY - t * h * 0.36f * zoom
                val rad = (16f + t * 34f) * zoom
                drawCircle(
                    color = Color(0xFF9EA6AD).copy(alpha = (1f - t * 0.72f) * 0.85f),
                    radius = rad,
                    center = Offset(sx, sy)
                )
            }

            // Foreground pine trees
            for (i in -3..14) {
                val px = w * 0.5f + (w * (i / 10f - 0.5f)) * zoom + shiftX * 1.15f
                val p = Path().apply {
                    moveTo(px, h * 0.54f + (abs(i) % 3) * 18f)
                    lineTo(px - 46f * zoom, h)
                    lineTo(px + 46f * zoom, h)
                    close()
                }
                drawPath(p, Color(0xFF1F382E))
            }

            // Black double-lens binocular mask (Union + Difference eliminates black overlap in center)
            val r = size.minDimension * 0.40f
            val lenses = Path().apply {
                val left = Path().apply {
                    addOval(Rect(w * 0.36f - r, h * 0.50f - r, w * 0.36f + r, h * 0.50f + r))
                }
                val right = Path().apply {
                    addOval(Rect(w * 0.64f - r, h * 0.50f - r, w * 0.64f + r, h * 0.50f + r))
                }
                op(left, right, androidx.compose.ui.graphics.PathOperation.Union)
            }
            val fullRect = Path().apply { addRect(Rect(0f, 0f, w, h)) }
            val mask = Path().apply { op(fullRect, lenses, androidx.compose.ui.graphics.PathOperation.Difference) }
            drawPath(mask, Color.Black)
        }

        // Compass heading strip top center
        val heading = when {
            pan < -0.35f -> "OESTE (W)"
            pan > 0.35f -> "ESTE (E)"
            else -> "NORTE (N) — ¡HUMO DETECTADO!"
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
                .background(Color(0xD80A1614), RoundedCornerShape(4.dp))
                .border(1.5.dp, if (nearNorth) Color(0xFFFFB54A) else Color(0xFF68E8C8), RoundedCornerShape(4.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "$heading  ·  x${"%.1f".format(zoom)}",
                fontFamily = FontFamily.Monospace,
                color = if (nearNorth) Color(0xFFFFE5A6) else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        // Left / Right pan arrow buttons (48dp touch targets)
        Surface(
            onClick = { pan = (pan - 0.22f).coerceIn(-1f, 1f) },
            color = Color(0xCC0E1A1E),
            border = BorderStroke(1.5.dp, Color(0xFF68E8C8)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
                .width(52.dp)
                .height(52.dp)
                .testTag("bino_pan_left_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("◄", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        Surface(
            onClick = { pan = (pan + 0.22f).coerceIn(-1f, 1f) },
            color = Color(0xCC0E1A1E),
            border = BorderStroke(1.5.dp, Color(0xFF68E8C8)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp)
                .width(52.dp)
                .height(52.dp)
                .testTag("bino_pan_right_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("►", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Bottom controls: zoom (- / +), pan slider (W <-> E), and confirm north button
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = { zoom = (zoom - 0.25f).coerceIn(1.0f, 2.25f) },
                color = Color(0xCC0E1A1E),
                border = BorderStroke(1.5.dp, Color.White),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .testTag("smoke_zoom_out_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("−", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
            Surface(
                onClick = { zoom = (zoom + 0.25f).coerceIn(1.0f, 2.25f) },
                color = Color(0xCC0E1A1E),
                border = BorderStroke(1.5.dp, Color.White),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .testTag("smoke_zoom_in_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text("W", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)
            Slider(
                value = pan,
                onValueChange = { pan = it },
                valueRange = -1f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF68E8C8),
                    activeTrackColor = Color(0xFF68E8C8)
                ),
                modifier = Modifier
                    .width(170.dp)
                    .testTag("smoke_pan_slider")
            )
            Text("E", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)

            if (nearNorth) {
                Surface(
                    onClick = onSmokeSpotted,
                    color = Color(0xFF3E5E48),
                    border = BorderStroke(2.dp, Color(0xFFFFD84D)),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("confirm_smoke_north_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = "CONFIRMAR HUMO AL NORTE",
                            fontFamily = FontFamily.Monospace,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
