package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.Night6FinaleScript
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ParchmentText
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FinMonologueYellowOverlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onContinue,
        color = Color.Black,
        modifier = modifier
            .fillMaxSize()
            .testTag("fin_monologue_overlay")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Text(
                    text = Night6FinaleScript.MONOLOGUE_TEXT,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFD84A),
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "TOCA PARA CONTINUAR",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF9C8840),
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp
                )
            }
        }
    }
}

@Composable
fun FinTime234Overlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onContinue,
        color = Color.Black,
        modifier = modifier
            .fillMaxSize()
            .testTag("fin_time_234_overlay")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "2:34 AM",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFEAF2F8),
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "TOCA PARA CONTINUAR",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF6B7280),
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp
                )
            }
        }
    }
}

/**
 * Shared procedural scene of the moonlit blue forest clearing with the cult ritual bonfire,
 * glowing torches, white tent, dark-robed cultists, and the tall horned white-robed leader.
 */
private fun DrawScope.drawCultRitualScene(
    zoom: Float,
    timeSec: Float,
    cultistsLookingUp: Boolean,
    approachProgress: Float
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.50f

    // Blue misty night forest background
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A2D66), Color(0xFF1557A8), Color(0xFF2873C4), Color(0xFF1E528E))
        )
    )

    // Distant pine silhouettes in deep mist
    val pineCount = 14
    for (i in 0 until pineCount) {
        val px = w * (i / (pineCount - 1f)) + sin(i * 2.1f) * 18f
        val topY = h * (0.14f + (i % 3) * 0.04f)
        val p = Path().apply {
            moveTo(px, topY)
            lineTo(px - 28f * zoom.coerceAtMost(1.35f), h * 0.54f)
            lineTo(px + 28f * zoom.coerceAtMost(1.35f), h * 0.54f)
            close()
        }
        drawPath(p, Color(0xFF0C2B57).copy(alpha = 0.55f))
    }

    // Clearing ground shifting closer as cultists approach
    val sc = (1f + (zoom - 1f) * 0.85f) * (1f + approachProgress * 0.55f)
    val groundY = cy + 36f * sc * 0.55f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF2C66A6).copy(alpha = 0.65f), Color(0xFF1A3A63)),
            startY = groundY - 40f * sc,
            endY = h
        ),
        topLeft = Offset(0f, groundY - 40f * sc),
        size = Size(w, h - (groundY - 40f * sc))
    )

    // Tent on the right side (visible in wide view, pushes off-edge when zoomed)
    val tentX = cx + 150f * sc
    val tentY = groundY + 6f * sc
    val tent = Path().apply {
        moveTo(tentX, tentY - 38f * sc)
        lineTo(tentX - 42f * sc, tentY + 12f * sc)
        lineTo(tentX + 46f * sc, tentY + 14f * sc)
        close()
    }
    drawPath(tent, Color(0xFF8AA8C7).copy(alpha = 0.85f))
    drawPath(
        Path().apply {
            moveTo(tentX, tentY - 38f * sc)
            lineTo(tentX + 8f * sc, tentY + 13f * sc)
            lineTo(tentX + 46f * sc, tentY + 14f * sc)
            close()
        },
        Color(0xFF567496).copy(alpha = 0.85f)
    )

    // Flickering bonfire glow & flames in the center
    val firePulse = 0.9f + 0.14f * sin(timeSec * 11f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD87A).copy(alpha = 0.88f), Color(0xFFFF8830).copy(alpha = 0.42f), Color.Transparent),
            center = Offset(cx, groundY - 2f * sc),
            radius = 52f * sc * firePulse
        ),
        center = Offset(cx, groundY - 2f * sc),
        radius = 52f * sc * firePulse
    )
    // Logs & flame tongues
    drawRect(Color(0xFF281C14), Offset(cx - 18f * sc, groundY + 4f * sc), Size(36f * sc, 6f * sc))
    val flamePath = Path().apply {
        moveTo(cx - 14f * sc, groundY + 5f * sc)
        lineTo(cx - 4f * sc, groundY - 22f * sc * firePulse)
        lineTo(cx + 3f * sc, groundY - 8f * sc)
        lineTo(cx + 9f * sc, groundY - 26f * sc * firePulse)
        lineTo(cx + 15f * sc, groundY + 5f * sc)
        close()
    }
    drawPath(flamePath, Color(0xFFFFE599))

    // Small glowing ritual torches lined around the clearing
    val torchOffsets = listOf(-120f, -86f, -48f, -18f, 18f, 52f, 94f, 118f)
    for ((idx, ox) in torchOffsets.withIndex()) {
        val tx = cx + ox * sc
        val ty = groundY + (12f + (idx % 3) * 4f) * sc
        drawLine(Color(0xFF1B191C), Offset(tx, ty), Offset(tx, ty - 14f * sc), strokeWidth = 2f * sc.coerceAtLeast(1f))
        val fRad = (4.5f + sin(timeSec * 9f + idx) * 1.1f) * sc
        drawCircle(Color(0xFFFFE8A6), radius = fRad, center = Offset(tx, ty - 16f * sc))
        drawCircle(Color(0xFFFFA538).copy(alpha = 0.45f), radius = fRad * 2.2f, center = Offset(tx, ty - 16f * sc))
    }

    // Dark-robed cultist figures flanking the bonfire
    val cultOffsets = listOf(-76f, -44f, 82f)
    for ((i, ox) in cultOffsets.withIndex()) {
        val px = cx + ox * sc
        val py = groundY + (8f + (i % 2) * 3f) * sc
        val hFig = 34f * sc
        val wFig = 14f * sc
        // Long dark robe
        val robe = Path().apply {
            moveTo(px - wFig * 0.4f, py - hFig * 0.72f)
            lineTo(px + wFig * 0.4f, py - hFig * 0.72f)
            lineTo(px + wFig * 0.6f, py + 4f * sc)
            lineTo(px - wFig * 0.6f, py + 4f * sc)
            close()
        }
        drawPath(robe, Color(0xFF10223B))
        // Hooded head
        drawCircle(Color(0xFF0B1A30), radius = 6.2f * sc, center = Offset(px, py - hFig * 0.84f))
        // Glowing tiny eyes looking UP straight at Jack when flash goes off!
        if (cultistsLookingUp) {
            drawCircle(Color(0xFFFFF6D6), radius = 1.6f * sc, center = Offset(px - 2f * sc, py - hFig * 0.86f))
            drawCircle(Color(0xFFFFF6D6), radius = 1.6f * sc, center = Offset(px + 2f * sc, py - hFig * 0.86f))
        }
    }

    // Tall horned white-robed leader (distinctive bright white figure from Images 1–4!)
    val lx = cx + 44f * sc - approachProgress * 22f * sc
    val ly = groundY + 10f * sc + approachProgress * 10f * sc
    val lh = 48f * sc
    val lw = 18f * sc
    val leaderRobe = Path().apply {
        moveTo(lx - lw * 0.42f, ly - lh * 0.68f)
        lineTo(lx + lw * 0.42f, ly - lh * 0.68f)
        lineTo(lx + lw * 0.62f, ly + 4f * sc)
        lineTo(lx - lw * 0.62f, ly + 4f * sc)
        close()
    }
    drawPath(leaderRobe, Color(0xFFEAF3FF))
    // White shoulder mantle
    drawRect(Color(0xFFD5E6FA), Offset(lx - lw * 0.56f, ly - lh * 0.72f), Size(lw * 1.12f, lh * 0.22f))
    // Head + TWO curved horns
    drawCircle(Color(0xFFF4F9FF), radius = 6.8f * sc, center = Offset(lx, ly - lh * 0.80f))
    val hornL = Path().apply {
        moveTo(lx - 3f * sc, ly - lh * 0.84f)
        lineTo(lx - 11f * sc, ly - lh * 1.06f)
        lineTo(lx - 6f * sc, ly - lh * 0.82f)
        close()
    }
    val hornR = Path().apply {
        moveTo(lx + 3f * sc, ly - lh * 0.84f)
        lineTo(lx + 11f * sc, ly - lh * 1.06f)
        lineTo(lx + 6f * sc, ly - lh * 0.82f)
        close()
    }
    drawPath(hornL, Color(0xFFF4F9FF))
    drawPath(hornR, Color(0xFFF4F9FF))
    if (cultistsLookingUp) {
        drawCircle(Color(0xFFFFD84A), radius = 1.9f * sc, center = Offset(lx - 2.2f * sc, ly - lh * 0.80f))
        drawCircle(Color(0xFFFFD84A), radius = 1.9f * sc, center = Offset(lx + 2.2f * sc, ly - lh * 0.80f))
    }

    // Distant silhouette tree frame in top-right (like Image 3!)
    if (zoom < 1.5f) {
        val branch = Path().apply {
            moveTo(w, 0f)
            lineTo(w - 115f, 0f)
            lineTo(w - 64f, 44f)
            lineTo(w - 30f, 34f)
            lineTo(w, 92f)
            close()
        }
        drawPath(branch, Color(0xFF061124).copy(alpha = 0.82f))
    }
}

/**
 * Binoculars view of the cult ritual matching Images 1 & 2.
 */
@Composable
fun CultBinocularsOverlay(
    onFinishedZoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1.0f) }
    var timeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(33L)
            timeSec += 0.033f
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoomChange, _ ->
                    zoom = (zoom * zoomChange).coerceIn(1.0f, 2.4f)
                }
            }
            .testTag("cult_binoculars_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCultRitualScene(zoom = zoom, timeSec = timeSec, cultistsLookingUp = false, approachProgress = 0f)

            // Double circular binocular vignette mask
            val r = h * 0.48f
            val leftCx = w * 0.36f
            val rightCx = w * 0.64f
            val cy = h * 0.50f
            val lenses = Path().apply {
                val left = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(leftCx - r, cy - r, leftCx + r, cy + r))
                }
                val right = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(rightCx - r, cy - r, rightCx + r, cy + r))
                }
                op(left, right, androidx.compose.ui.graphics.PathOperation.Union)
            }
            val fullRect = Path().apply { addRect(androidx.compose.ui.geometry.Rect(0f, 0f, w, h)) }
            val bgMask = Path().apply { op(fullRect, lenses, androidx.compose.ui.graphics.PathOperation.Difference) }
            drawPath(bgMask, Color.Black)

            // Center binocular reticle ticks (like Images 1 & 2)
            drawLine(Color.Black.copy(alpha = 0.85f), Offset(w * 0.28f, cy), Offset(w * 0.72f, cy), strokeWidth = 2f)
            for (i in -10..10) {
                val tx = w * 0.5f + i * (w * 0.015f)
                val th = if (i % 5 == 0) 14f else 7f
                drawLine(Color.Black.copy(alpha = 0.85f), Offset(tx, cy - th), Offset(tx, cy + th), strokeWidth = 2f)
            }
            drawLine(Color.Black.copy(alpha = 0.85f), Offset(w * 0.5f, cy - 26f), Offset(w * 0.5f, cy + 26f), strokeWidth = 2f)
        }

        // Top-right zoom hint text matching Image 1 & 2
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars))
                .padding(bottom = 14.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (zoom >= 1.55f) "Zoom x${"%.1f".format(zoom)} — ¡Se ve el ritual!" else "[Scroll] para Hacer zoom",
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { zoom = (zoom - 0.35f).coerceIn(1.0f, 2.4f) },
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xCC121B28),
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bino_zoom_out")
                            .semantics { contentDescription = "Alejar zoom" }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.ZoomOut, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("−", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 16.sp)
                        }
                    }

                    Surface(
                        onClick = { zoom = (zoom + 0.4f).coerceIn(1.0f, 2.4f) },
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xCC121B28),
                        border = BorderStroke(1.5.dp, AmberBright),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bino_zoom_in")
                            .semantics { contentDescription = "Acercar zoom" }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = AmberBright, modifier = Modifier.size(18.dp))
                            Text("ZOOM", fontFamily = FontFamily.Monospace, color = AmberBright, fontSize = 12.sp)
                        }
                    }

                    if (zoom >= 1.55f) {
                        Surface(
                            onClick = onFinishedZoom,
                            shape = RoundedCornerShape(6.dp),
                            color = AmberGlow,
                            border = BorderStroke(2.dp, AmberBright),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bino_finish_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = "BAJAR BINOCULARES",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF14181F),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * DSLR camera viewfinder matching Images 3 & 4:
 * Taking the photo triggers the bright flash, all cultists turn and stare up at Jack,
 * Jack blinks/looks away, then sees them advancing toward Tower 11!
 */
@Composable
fun CultCameraOverlay(
    onPlayShutter: () -> Unit,
    onSequenceDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1.25f) }
    var timeSec by remember { mutableFloatStateOf(0f) }
    var phase by remember { mutableIntStateOf(0) } // 0=aim, 1=flash, 2=turned, 3=blink, 4=advancing
    var statusText by remember { mutableStateOf("Enfoca y toma la foto de prueba") }
    var flashAlpha by remember { mutableFloatStateOf(0f) }
    var approach by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(33L)
            timeSec += 0.033f
        }
    }

    LaunchedEffect(phase) {
        when (phase) {
            1 -> {
                onPlayShutter()
                flashAlpha = 1.0f
                statusText = "¡El flash los iluminó!"
                delay(180L)
                flashAlpha = 0.2f
                delay(180L)
                flashAlpha = 0f
                phase = 2
            }
            2 -> {
                statusText = "Todos voltearon a verte desde lejos..."
                delay(2200L)
                phase = 3
            }
            3 -> {
                statusText = "..."
                delay(900L)
                phase = 4
            }
            4 -> {
                statusText = "¡SE ESTÁN ACERCANDO HACIA LA TORRE!"
                var t = 0f
                while (t < 1f) {
                    t += 0.04f
                    approach = t
                    delay(75L)
                }
                delay(550L)
                onSequenceDone()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("cult_camera_overlay")
    ) {
        if (phase == 3) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCultRitualScene(
                    zoom = zoom,
                    timeSec = timeSec,
                    cultistsLookingUp = phase >= 2,
                    approachProgress = approach
                )

                // DSLR corner framing brackets & center circle (Images 3 & 4)
                val padX = w * 0.14f
                val padY = h * 0.11f
                val len = 48f
                val ink = Color.Black.copy(alpha = 0.85f)
                // Outer brackets
                drawLine(ink, Offset(padX, padY), Offset(padX + len, padY), 3f)
                drawLine(ink, Offset(padX, padY), Offset(padX, padY + len), 3f)
                drawLine(ink, Offset(w - padX, padY), Offset(w - padX - len, padY), 3f)
                drawLine(ink, Offset(w - padX, padY), Offset(w - padX, padY + len), 3f)
                drawLine(ink, Offset(padX, h - padY - 26f), Offset(padX + len, h - padY - 26f), 3f)
                drawLine(ink, Offset(padX, h - padY - 26f), Offset(padX, h - padY - 26f - len), 3f)
                drawLine(ink, Offset(w - padX, h - padY - 26f), Offset(w - padX - len, h - padY - 26f), 3f)
                drawLine(ink, Offset(w - padX, h - padY - 26f), Offset(w - padX, h - padY - 26f - len), 3f)

                // Inner focus box + circular reticle
                drawCircle(
                    color = ink,
                    radius = 44f,
                    center = Offset(w * 0.5f, h * 0.48f),
                    style = Stroke(width = 3f)
                )
            }
        }

        // Flash burst
        if (flashAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha))
            )
        }

        // Top warning status chip
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .background(Color(0xCC0D131C), RoundedCornerShape(4.dp))
                .border(1.dp, if (phase >= 2) Color(0xFFFF6E61) else AmberGlow, RoundedCornerShape(4.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = statusText,
                fontFamily = FontFamily.Monospace,
                color = if (phase >= 2) Color(0xFFFFC1BA) else ParchmentText,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }

        // Bottom DSLR telemetry bar (Images 3 & 4)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xE605070A))
                .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars))
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "L   250   5.5   3..2..1..0..1..2..3   ISO 100",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFFFF3B0),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp
            )

            if (phase == 0) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { zoom = if (zoom < 1.8f) 2.0f else 1.15f },
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFF1A2533),
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                text = if (zoom < 1.8f) "ZOOM +" else "ZOOM −",
                                fontFamily = FontFamily.Monospace,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Surface(
                        onClick = { phase = 1 },
                        shape = CircleShape,
                        color = Color(0xFFE8EEF2),
                        border = BorderStroke(2.dp, AmberBright),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("camera_shutter_btn")
                            .semantics { contentDescription = "Tomar foto" }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = null,
                                tint = Color(0xFF10151C),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
