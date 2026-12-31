package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Faithful retro Rainbow 98 "MAP VIEWER" window for "Ironbark Trail Map"
 * matching the user's attached screenshot with all trail labels, lakes,
 * rivers, legend, compass rose, "CLOSED" region, Tower 11 marker,
 * yellow scrollbars, and interactive + / - magnifying-glass zoom & drag pan.
 */
@Composable
fun IronbarkTrailMapWindow(
    hikerRadioMessage: String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("ironbark_map_viewer_window")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .background(Color(0xFFC6C6C6))
                .border(3.dp, Color.Black)
                .padding(3.dp)
        ) {
            // Retro Rainbow 98 window title bar ("MAP VIEWER")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF9EA2AC))
                    .border(1.5.dp, Color.Black)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "≡",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "MAP VIEWER",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "  ${(scale * 100).toInt()}%",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF282C36),
                        fontSize = 11.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color(0xFF7FD957))
                            .border(1.5.dp, Color.Black)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFD9DEE6))
                            .border(1.5.dp, Color.Black)
                            .clickable(onClick = onClose)
                            .testTag("map_viewer_close_button")
                    ) {
                        Text(
                            text = "X",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Main map canvas + right yellow scrollbar
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color(0xFFB7C0DF))
                        .border(2.dp, Color.Black)
                        .clipToBounds()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, panDelta, zoomChange, _ ->
                                val nextScale = (scale * zoomChange).coerceIn(1f, 3.0f)
                                scale = nextScale
                                val maxOff = (nextScale - 1f) * 260f
                                pan = Offset(
                                    x = (pan.x + panDelta.x).coerceIn(-maxOff, maxOff),
                                    y = (pan.y + panDelta.y).coerceIn(-maxOff, maxOff)
                                )
                            }
                        }
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = pan.x
                                translationY = pan.y
                            }
                    ) {
                        drawIronbarkMapArtwork()
                    }

                    // Bottom-right magnifying glass Zoom + / - controls (matching attached photo!)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 14.dp)
                    ) {
                        Surface(
                            onClick = {
                                scale = (scale + 0.4f).coerceAtMost(3.0f)
                            },
                            color = Color(0xEEFFFFFF),
                            border = BorderStroke(2.5.dp, Color.Black),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("map_zoom_in_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                val next = (scale - 0.4f).coerceAtLeast(1f)
                                scale = next
                                if (next <= 1.01f) pan = Offset.Zero
                            },
                            color = Color(0xEEFFFFFF),
                            border = BorderStroke(2.5.dp, Color.Black),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("map_zoom_out_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "−",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp
                                )
                            }
                        }
                    }

                    // Live Hiker radio check-in subtitle while Jack keeps inspecting the map
                    if (hikerRadioMessage != null) {
                        Surface(
                            color = Color(0xE610151E),
                            border = BorderStroke(2.dp, Color(0xFF6BB7C9)),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, bottom = 12.dp, end = 78.dp)
                                .widthIn(max = 460.dp)
                                .testTag("map_hiker_radio_bar")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "RADIO CB · HIKER",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF6BB7C9),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "\"$hikerRadioMessage\"",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFF3F6FA),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }

                // Right retro yellow scrollbar
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFC0C4CC))
                        .border(1.dp, Color.Black)
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.65f)
                            .background(Color(0xFFD9C85B))
                            .border(1.dp, Color(0xFF5A5218))
                    )
                }
            }

            // Bottom retro yellow scrollbar + quick close hint bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .background(Color(0xFFC0C4CC))
                    .border(1.dp, Color.Black)
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight()
                        .background(Color(0xFFD9C85B))
                        .border(1.dp, Color(0xFF5A5218))
                )
                Spacer(modifier = Modifier.weight(0.25f))
            }
        }
    }
}

private fun DrawScope.drawIronbarkMapArtwork() {
    val w = size.width
    val h = size.height

    val paperBg = Color(0xFFC5CCE6)
    val contourCol = Color(0xFF9EA9CC)
    val marshBg = Color(0xFF94A1C8)
    val lakeFill = Color(0xFF7B8DBA)
    val riverCol = Color(0xFF28375E)
    val trailCol = Color(0xFF1F273B)
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)

    drawRect(paperBg)

    // Soft topographic elevation contours
    val contours = listOf(
        Triple(0.22f, 0.25f, 0.14f),
        Triple(0.50f, 0.18f, 0.16f),
        Triple(0.74f, 0.24f, 0.13f),
        Triple(0.26f, 0.72f, 0.18f),
        Triple(0.70f, 0.62f, 0.19f),
        Triple(0.46f, 0.50f, 0.17f)
    )
    contours.forEach { (fx, fy, fr) ->
        val cx = w * fx
        val cy = h * fy
        for (ring in 1..4) {
            drawOval(
                color = contourCol,
                topLeft = Offset(cx - w * fr * ring * 0.36f, cy - h * fr * ring * 0.42f),
                size = Size(w * fr * ring * 0.72f, h * fr * ring * 0.84f),
                style = Stroke(width = 1.6f)
            )
        }
    }

    // Stippled marsh/ridge shading (Cold Creek valley + Hidden Lake area)
    drawOval(marshBg.copy(alpha = 0.75f), Offset(w * 0.24f, h * 0.36f), Size(w * 0.36f, h * 0.11f))
    drawOval(marshBg.copy(alpha = 0.75f), Offset(w * 0.14f, h * 0.66f), Size(w * 0.18f, h * 0.16f))
    drawOval(marshBg.copy(alpha = 0.60f), Offset(w * 0.62f, h * 0.82f), Size(w * 0.22f, h * 0.12f))

    // Lakes (matching screenshot!)
    fun drawLake(cx: Float, cy: Float, rw: Float, rh: Float) {
        drawOval(lakeFill, Offset(w * cx - w * rw, h * cy - h * rh), Size(w * rw * 2f, h * rh * 2f))
        drawOval(riverCol, Offset(w * cx - w * rw, h * cy - h * rh), Size(w * rw * 2f, h * rh * 2f), style = Stroke(2.2f))
    }
    drawLake(0.35f, 0.22f, 0.032f, 0.068f) // Lake Josephine
    drawLake(0.49f, 0.11f, 0.024f, 0.032f) // Insurant Pond
    drawLake(0.61f, 0.35f, 0.038f, 0.034f) // Otakomi Lake
    drawLake(0.51f, 0.56f, 0.044f, 0.064f) // Cold Lake
    drawLake(0.24f, 0.73f, 0.045f, 0.032f) // Hidden Lake
    drawLake(0.76f, 0.64f, 0.022f, 0.034f) // Goat Lake
    drawLake(0.74f, 0.89f, 0.040f, 0.030f) // Mirror Lake

    // Cold Creek & connecting streams
    val creek = Path().apply {
        moveTo(w * 0.35f, h * 0.03f)
        lineTo(w * 0.35f, h * 0.16f)
        moveTo(w * 0.35f, h * 0.29f)
        quadraticTo(w * 0.35f, h * 0.39f, w * 0.43f, h * 0.41f)
        quadraticTo(w * 0.52f, h * 0.40f, w * 0.61f, h * 0.45f)
        moveTo(w * 0.35f, h * 0.39f)
        quadraticTo(w * 0.26f, h * 0.48f, w * 0.22f, h * 0.55f)
        moveTo(w * 0.51f, h * 0.62f)
        lineTo(w * 0.54f, h * 0.72f)
    }
    drawPath(creek, riverCol, style = Stroke(width = 2.6f, cap = StrokeCap.Round))

    // Left solid black highway/park road ("To Arches", Logan Pass Trailhead, Bear Hat Point)
    val road = Path().apply {
        moveTo(w * 0.07f, h * 0.30f)
        quadraticTo(w * 0.08f, h * 0.44f, w * 0.11f, h * 0.52f)
        quadraticTo(w * 0.07f, h * 0.66f, w * 0.09f, h * 0.79f)
        lineTo(w * 0.05f, h * 0.94f)
    }
    drawPath(road, Color.Black, style = Stroke(width = 4.2f, cap = StrokeCap.Round))

    // Dashed hiking trails (Gold Creek Trail, Lacey Trail, Logan Trail, Golden Ridge Trail)
    val trails = Path().apply {
        // Eagle Peak -> Lake Josephine -> Insurant Pond -> Closed
        moveTo(w * 0.22f, h * 0.16f)
        quadraticTo(w * 0.26f, h * 0.22f, w * 0.32f, h * 0.25f)
        // Lacey Trail (vertical through Cold Creek!)
        moveTo(w * 0.47f, h * 0.13f)
        lineTo(w * 0.44f, h * 0.29f)
        lineTo(w * 0.46f, h * 0.47f)
        // Gold Creek Trail (horizontal east from Cold Creek toward To Tower 12)
        moveTo(w * 0.46f, h * 0.47f)
        lineTo(w * 0.66f, h * 0.46f)
        quadraticTo(w * 0.76f, h * 0.43f, w * 0.87f, h * 0.49f)
        // Logan Trail -> intersection near Tower 11 & Old Radio Tower
        moveTo(w * 0.11f, h * 0.52f)
        quadraticTo(w * 0.25f, h * 0.53f, w * 0.36f, h * 0.49f)
        lineTo(w * 0.46f, h * 0.47f)
        // South toward Piegan Pass -> Golden Ridge Trail -> Florence Falls
        moveTo(w * 0.36f, h * 0.49f)
        quadraticTo(w * 0.39f, h * 0.64f, w * 0.44f, h * 0.74f)
        quadraticTo(w * 0.56f, h * 0.82f, w * 0.69f, h * 0.86f)
        // East trail to Split Rock / Spy Rock
        moveTo(w * 0.51f, h * 0.67f)
        quadraticTo(w * 0.63f, h * 0.72f, w * 0.76f, h * 0.69f)
        // East branch from Gold Creek past Mt Misery
        moveTo(w * 0.66f, h * 0.46f)
        quadraticTo(w * 0.75f, h * 0.35f, w * 0.78f, h * 0.26f)
        quadraticTo(w * 0.64f, h * 0.20f, w * 0.51f, h * 0.12f)
    }
    drawPath(trails, trailCol, style = Stroke(width = 2.4f, pathEffect = dash, cap = StrokeCap.Round))

    // Tower 11 red-ringed square icon near center
    val t11 = Offset(w * 0.44f, h * 0.52f)
    drawRect(Color(0xFFB52B25), Offset(t11.x - 6f, t11.y - 6f), Size(12f, 12f))
    drawRect(Color.White, Offset(t11.x - 3f, t11.y - 3f), Size(6f, 6f))
    drawRect(Color.Black, Offset(t11.x - 6f, t11.y - 6f), Size(12f, 12f), style = Stroke(1.8f))

    // Parking markers ("P")
    fun drawParking(px: Float, py: Float) {
        drawRect(Color.White, Offset(w * px - 9f, h * py - 9f), Size(18f, 18f))
        drawRect(Color.Black, Offset(w * px - 9f, h * py - 9f), Size(18f, 18f), style = Stroke(1.8f))
    }
    drawParking(0.11f, 0.55f)
    drawParking(0.10f, 0.77f)

    // Legend box (top-left, matching screenshot!)
    val legW = w * 0.21f
    val legH = h * 0.26f
    drawRect(Color(0xFFD6DCED), Offset(w * 0.02f, h * 0.02f), Size(legW, legH))
    drawRect(Color.Black, Offset(w * 0.02f, h * 0.02f), Size(legW, legH), style = Stroke(2f))
    // Mini legend line swatches
    drawLine(trailCol, Offset(w * 0.03f, h * 0.06f), Offset(w * 0.065f, h * 0.06f), 2f, pathEffect = dash)
    drawLine(riverCol, Offset(w * 0.03f, h * 0.11f), Offset(w * 0.065f, h * 0.11f), 2.5f)
    drawLine(Color.Black, Offset(w * 0.03f, h * 0.16f), Offset(w * 0.065f, h * 0.16f), 3.5f)

    // Compass Rose (top-right, matching screenshot!)
    val crX = w * 0.86f
    val crY = h * 0.13f
    val crR = minOf(w, h) * 0.075f
    drawCircle(Color.Black, radius = crR * 0.22f, center = Offset(crX, crY), style = Stroke(1.6f))
    for (k in 0..7) {
        val ang = (k * 45.0) * Math.PI / 180.0
        val len = if (k % 2 == 0) crR else crR * 0.65f
        drawLine(
            color = Color.Black,
            start = Offset(crX, crY),
            end = Offset(crX + (cos(ang) * len).toFloat(), crY + (sin(ang) * len).toFloat()),
            strokeWidth = if (k % 2 == 0) 2.2f else 1.2f
        )
    }

    // Crisp map labels using nativeCanvas
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.rgb(18, 22, 34)
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
    }
    fun label(text: String, fx: Float, fy: Float, spSize: Float = 15f, angle: Float = 0f, bold: Boolean = true) {
        paint.textSize = (w * spSize / 720f).coerceAtLeast(10f)
        paint.isFakeBoldText = bold
        val nc = drawContext.canvas.nativeCanvas
        nc.save()
        nc.translate(w * fx, h * fy)
        if (angle != 0f) nc.rotate(angle)
        nc.drawText(text, 0f, 0f, paint)
        nc.restore()
    }

    // Legend labels
    label("Trail", 0.072f, 0.07f, 11f, bold = false)
    label("River", 0.072f, 0.12f, 11f, bold = false)
    label("Road", 0.072f, 0.17f, 11f, bold = false)
    label("P Parking", 0.03f, 0.22f, 10.5f, bold = false)
    label("▲ Camp", 0.12f, 0.22f, 10.5f, bold = false)
    label("N", 0.854f, 0.045f, 14f)

    // Key map names matching attached screenshot verbatim!
    label("CLOSED", 0.56f, 0.11f, 32f, angle = 24f)
    label("To Arches", 0.025f, 0.36f, 11.5f)
    label("Eagle Peak", 0.23f, 0.14f, 11.5f)
    label("1958", 0.24f, 0.17f, 10f)
    label("Lake Josephine", 0.34f, 0.28f, 10.5f, bold = false)
    label("Mt Misery", 0.72f, 0.18f, 12f)
    label("Otakomi Lake", 0.58f, 0.30f, 11f)
    label("LACEY TRAIL", 0.44f, 0.33f, 10f, angle = -82f)
    label("Cold Creek", 0.30f, 0.45f, 11f, angle = -18f)
    label("GOLD CREEK TRAIL", 0.54f, 0.46f, 10.5f)
    label("Old Radio Tower", 0.49f, 0.49f, 10.5f, bold = false)
    label("Tower 11", 0.455f, 0.54f, 12.5f)
    label("Cold Lake", 0.49f, 0.62f, 11.5f)
    label("To Tower 12", 0.82f, 0.47f, 11.5f)
    label("Logan Pass", 0.10f, 0.47f, 11f)
    label("Trailhead", 0.10f, 0.50f, 10.5f, bold = false)
    label("LOGAN TRAIL", 0.16f, 0.58f, 10f, angle = -22f)
    label("P", 0.105f, 0.56f, 12f)
    label("Bear Hat Point", 0.09f, 0.72f, 11f)
    label("P", 0.095f, 0.78f, 12f)
    label("CLOSED IN", 0.08f, 0.83f, 10.5f)
    label("WINTERS", 0.085f, 0.86f, 10.5f)
    label("Hidden Lake", 0.21f, 0.70f, 10.5f)
    label("Granite Pass", 0.23f, 0.89f, 10.5f, bold = false)
    label("Piegan Pass", 0.41f, 0.68f, 10.5f)
    label("GOLDEN RIDGE TRAIL", 0.42f, 0.85f, 10f, angle = -12f)
    label("Goat Lake", 0.74f, 0.59f, 10.5f)
    label("Split Rock", 0.67f, 0.72f, 10.5f)
    label("Spy Rock", 0.77f, 0.68f, 10.5f)
    label("Florence Falls", 0.64f, 0.90f, 10.5f, bold = false)
    label("Mirror Lake", 0.73f, 0.95f, 10.5f)
}
