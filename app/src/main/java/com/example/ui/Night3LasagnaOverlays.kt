package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Interactive eating overlay when Jack sits on his bed with the reheated leftover lasagna.
 */
@Composable
fun EatLasagnaOverlay(
    onFinishedEating: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bites by remember { mutableIntStateOf(0) }
    val done = bites >= 4

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xD906090F))
            .padding(20.dp)
            .testTag("eat_lasagna_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .background(Color(0xFF1A222D), RoundedCornerShape(8.dp))
                .border(2.dp, Color(0xFFF2B644), RoundedCornerShape(8.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "COMIENDO EN LA CAMA — LASAÑA",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFFFD875),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            // Warm reheated lasagna tray shrinking per bite
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF47372B), Color(0xFF2B2019))),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                val dw = w * 0.62f
                val dh = h * 0.56f
                val dx = (w - dw) * 0.5f
                val dy = (h - dh) * 0.52f

                // White ceramic dish
                drawRoundRect(Color(0xFFEAE5D8), Offset(dx, dy), Size(dw, dh), CornerRadius(12f, 12f))
                drawRoundRect(Color(0xFF33261E), Offset(dx, dy), Size(dw, dh), CornerRadius(12f, 12f), style = Stroke(3f))

                val ix = dx + 14f
                val iy = dy + 12f
                val iw = dw - 28f
                val ih = dh - 24f
                val remain = ((4 - bites) / 4f).coerceIn(0f, 1f)

                if (remain > 0.01f) {
                    val fw = iw * remain
                    // Pasta + tomato sauce layers
                    drawRoundRect(Color(0xFFB33E29), Offset(ix, iy), Size(fw, ih), CornerRadius(6f, 6f))
                    drawRoundRect(Color(0xFFD99A4E), Offset(ix + 4f, iy + ih * 0.34f), Size((fw - 8f).coerceAtLeast(0f), ih * 0.16f))
                    // Golden melted cheese crust
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFEC9E), Color(0xFFE8BC58))),
                        topLeft = Offset(ix + 5f, iy + 5f),
                        size = Size((fw - 10f).coerceAtLeast(0f), ih * 0.55f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Subtle herbs/toast specks
                    var tx = ix + 18f
                    while (tx < ix + fw - 14f) {
                        drawCircle(Color(0xFF9C4E22), radius = 4f, center = Offset(tx, iy + ih * 0.25f))
                        tx += 28f
                    }
                } else {
                    // Empty messy dish streaks waiting for the sink
                    drawRect(Color(0x66B33E29), Offset(ix + 12f, iy + 14f), Size(iw * 0.45f, 8f))
                    drawRect(Color(0x55E0B052), Offset(ix + iw * 0.35f, iy + ih * 0.55f), Size(iw * 0.40f, 9f))
                }
            }

            Text(
                text = if (done) {
                    "¡Terminaste la lasaña! Ahora lleva el traste al lavamanos."
                } else {
                    "Bocado $bites / 4 — Recalentada del día anterior."
                },
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFECEFF4),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Surface(
                onClick = { if (done) onFinishedEating() else bites++ },
                color = if (done) Color(0xFF2F6E48) else Color(0xFFC85A26),
                border = BorderStroke(2.dp, Color(0xFFFFD875)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("eat_lasagna_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (done) "TERMINAR — LLEVAR AL LAVAMANOS" else "TOMAR BOCADO",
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
 * Resting banner shown once the dirty lasagna dish is placed in the sink (end of current update).
 */
@Composable
fun EndingSinkDishBanner(
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ending_sink_dish_banner")
    ) {
        Surface(
            color = Color(0xCC0C121A),
            border = BorderStroke(1.5.dp, Color(0xFF8DBAD9)),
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
                    text = "TRASTE EN EL LAVAMANOS  ·  FIN HASTA LA PRÓXIMA ACTUALIZACIÓN",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFD6EBFB),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                )
            }
        }
        Surface(
            onClick = onOpenMenu,
            color = Color(0xCC121622),
            border = BorderStroke(1.dp, Color(0xFF8DBAD9)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .height(48.dp)
                .testTag("ending_sink_menu_button")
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
 * Resting banner shown after Silas leaves, wood is placed in the stove, and Connor goes silent on the radio.
 */
@Composable
fun EndingSilasRadioSilentBanner(
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ending_silas_radio_banner")
    ) {
        Surface(
            color = Color(0xCC0A1018),
            border = BorderStroke(1.5.dp, Color(0xFF7FA6BD)),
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
                    text = "CAMBIO Y FUERA  ·  FIN HASTA LA PRÓXIMA ACTUALIZACIÓN",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFD3E7F5),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                )
            }
        }
        Surface(
            onClick = onOpenMenu,
            color = Color(0xCC121622),
            border = BorderStroke(1.dp, Color(0xFF7FA6BD)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .height(48.dp)
                .testTag("ending_silas_menu_button")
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

