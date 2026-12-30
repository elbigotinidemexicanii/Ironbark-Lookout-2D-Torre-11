package com.example.ui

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

private val CasseroleIngredients = listOf(
    "Uncooked pasta" to "Pasta cruda",
    "Marinara sauce" to "Salsa marinara",
    "Pepperoni" to "Pepperoni",
    "Mozzarella cheese" to "Queso mozzarella",
    "Diced tomatoes" to "Tomates en cubos"
)

/**
 * Interactive fridge cooking overlay matching Kayla's yellow "Casserole Recipe" note:
 * The player pulls all 5 ingredients out of the fridge one by one into the red/white
 * rectangular casserole dish until it is ready for the oven.
 */
@Composable
fun CasserolePrepOverlay(
    onFinishedPrep: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var addedCount by remember { mutableIntStateOf(0) }
    val allAdded = addedCount >= CasseroleIngredients.size

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xE0070B12))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("casserole_prep_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 660.dp)
                .background(Color(0xFF1A222D), RoundedCornerShape(8.dp))
                .border(2.dp, Color(0xFFF2B644), RoundedCornerShape(8.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REFRIGERADOR — PIZZA PASTA BAKE",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFD875),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "$addedCount / ${CasseroleIngredients.size}",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFBCE6FF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Kayla's yellow recipe note checklist
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .background(Color(0xFFE7DA85), RoundedCornerShape(6.dp))
                        .border(2.dp, Color(0xFF4A311F), RoundedCornerShape(6.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF3E2216), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Notes", color = Color(0xFFF3E7D8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Casserole Recipe", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("+", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("PIZZA PASTA BAKE", color = Color(0xFF241C0C), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        Text("Ingredientes (toca uno por uno):", color = Color(0xFF5A4E2A), fontSize = 9.sp)
                        CasseroleIngredients.forEachIndexed { idx, (en, es) ->
                            val isDone = idx < addedCount
                            val isNext = idx == addedCount
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        when {
                                            isDone -> Color(0x554E7A48)
                                            isNext -> Color(0x66FFFFFF)
                                            else -> Color.Transparent
                                        },
                                        RoundedCornerShape(3.dp)
                                    )
                                    .clickable(enabled = isNext) { addedCount++ }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("ingredient_step_$idx"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${if (isDone) "✓" else "-"} $en",
                                    color = Color(0xFF1F180A),
                                    fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.Normal,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = if (isDone) "LISTO" else if (isNext) "SACAR" else es,
                                    color = if (isNext) Color(0xFF8C3B14) else Color(0xFF4A4024),
                                    fontWeight = if (isNext || isDone) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }
                }

                // Right: Live visual of the red/white rectangular casserole dish filling up layer by layer
                Column(
                    modifier = Modifier.weight(0.54f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CasseroleDishGraphic(
                        layers = addedCount,
                        bakedGolden = allAdded,
                        bitesTaken = 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                    )
                    Text(
                        text = when (addedCount) {
                            0 -> "Saca la pasta cruda del refrigerador."
                            1 -> "Añade la salsa marinara."
                            2 -> "Coloca las rodajas de pepperoni."
                            3 -> "Cubre con queso mozzarella."
                            4 -> "Agrega los tomates en cubos."
                            else -> "¡Cacerola lista! Llévala al horno de la estufa (420°F)."
                        },
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFECEFF4),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onClose,
                    color = Color(0xFF333E4F),
                    border = BorderStroke(1.5.dp, Color(0xFF8594AB)),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("casserole_cancel_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text("CERRAR", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 12.sp)
                    }
                }
                if (!allAdded) {
                    val nextPair = CasseroleIngredients[addedCount]
                    Surface(
                        onClick = { addedCount++ },
                        color = Color(0xFFC85A26),
                        border = BorderStroke(2.dp, Color(0xFFFFD875)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("casserole_next_ingredient_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = "SACAR: ${nextPair.second.uppercase()}",
                                fontFamily = FontFamily.Monospace,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = onFinishedPrep,
                        color = Color(0xFF2F6E48),
                        border = BorderStroke(2.dp, Color(0xFF85F0A8)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("casserole_finish_prep_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = "LISTA — LLEVAR AL HORNO",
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
}

/**
 * Interactive eating overlay when Jack sits on his bed with the baked Pizza Pasta Bake dish.
 */
@Composable
fun EatCasseroleOverlay(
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
            .testTag("eat_casserole_overlay")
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
                text = "CENANDO EN LA CAMA — PIZZA PASTA BAKE",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFFFD875),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            CasseroleDishGraphic(
                layers = 5,
                bakedGolden = true,
                bitesTaken = bites,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
            Text(
                text = if (done) "¡Terminaste toda la cacerola! Ahora apaga la luz y ve a dormir." else "Bocado $bites / 4 — Caliente y recién salida del horno.",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFECEFF4),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            Surface(
                onClick = {
                    if (done) onFinishedEating() else bites++
                },
                color = if (done) Color(0xFF2F6E48) else Color(0xFFC85A26),
                border = BorderStroke(2.dp, Color(0xFFFFD875)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("eat_casserole_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (done) "TERMINAR CENA" else "TOMAR BOCADO",
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

/**
 * Red/terracotta rectangular baking dish with white interior, side handles,
 * ingredient layers, and melted golden mozzarella matching the user's attached photo.
 */
@Composable
private fun CasseroleDishGraphic(
    layers: Int,
    bakedGolden: Boolean,
    bitesTaken: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Wooden counter/bedside surface behind dish
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF47372B), Color(0xFF2E221A))),
            cornerRadius = CornerRadius(12f, 12f)
        )

        val dw = w * 0.68f
        val dh = h * 0.56f
        val dx = (w - dw) * 0.5f
        val dy = (h - dh) * 0.52f

        // Two terracotta side handles
        drawRoundRect(
            color = Color(0xFFC8695B),
            topLeft = Offset(dx - 24f, dy + dh * 0.24f),
            size = Size(28f, dh * 0.30f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = Color(0xFFC8695B),
            topLeft = Offset(dx + dw - 4f, dy + dh * 0.24f),
            size = Size(28f, dh * 0.30f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Outer red/terracotta dish side
        drawRoundRect(
            color = Color(0xFF9E3A2B),
            topLeft = Offset(dx, dy + 16f),
            size = Size(dw, dh),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // White ceramic top rim
        drawRoundRect(
            color = Color(0xFFF3EFE6),
            topLeft = Offset(dx, dy),
            size = Size(dw, dh * 0.86f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = Color(0xFFD8D0C2),
            topLeft = Offset(dx + 12f, dy + 10f),
            size = Size(dw - 24f, dh * 0.86f - 20f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        val ix = dx + 14f
        val iy = dy + 12f
        val iw = dw - 28f
        val ih = dh * 0.86f - 24f

        // Remaining portion shrinks left-to-right as bites are taken
        val remainFrac = ((4 - bitesTaken) / 4f).coerceIn(0f, 1f)
        val foodW = iw * remainFrac

        if (layers >= 1 && foodW > 2f) {
            // Uncooked pasta bed
            drawRoundRect(Color(0xFFE6C87D), Offset(ix, iy), Size(foodW, ih), CornerRadius(6f, 6f))
            var px = ix + 10f
            while (px < ix + foodW - 10f) {
                drawRoundRect(Color(0xFFD4AE55), Offset(px, iy + 10f), Size(16f, 6f), CornerRadius(2f, 2f))
                drawRoundRect(Color(0xFFD4AE55), Offset(px - 6f, iy + ih * 0.45f), Size(18f, 6f), CornerRadius(2f, 2f))
                px += 26f
            }
        }
        if (layers >= 2 && foodW > 2f) {
            // Marinara sauce layer
            drawRoundRect(
                color = Color(0xFFC8432E).copy(alpha = 0.86f),
                topLeft = Offset(ix, iy),
                size = Size(foodW, ih),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        if (layers >= 3 && foodW > 2f) {
            // Pepperoni slices
            val spots = listOf(0.18f to 0.30f, 0.42f to 0.28f, 0.68f to 0.32f, 0.28f to 0.66f, 0.56f to 0.68f, 0.80f to 0.62f)
            spots.forEach { (sx, sy) ->
                val cx = ix + iw * sx
                if (cx < ix + foodW - 6f) {
                    drawCircle(Color(0xFF8F2218), radius = 10f, center = Offset(cx, iy + ih * sy))
                    drawCircle(Color(0xFFB53224), radius = 7f, center = Offset(cx - 1f, iy + ih * sy - 1f))
                }
            }
        }
        if (layers >= 4 && foodW > 2f) {
            // Melted golden mozzarella blanket matching attached image 2!
            drawRoundRect(
                brush = Brush.verticalGradient(
                    if (bakedGolden) listOf(Color(0xFFFFF0A3), Color(0xFFEBCA68), Color(0xFFD99A4E))
                    else listOf(Color(0xFFFFF9E0), Color(0xFFF2E6BA))
                ),
                topLeft = Offset(ix + 6f, iy + 5f),
                size = Size((foodW - 12f).coerceAtLeast(0f), ih - 10f),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }
        if (layers >= 5 && foodW > 2f) {
            // Diced tomatoes & toasted cheese edge highlights
            val tomatoes = listOf(0.22f to 0.24f, 0.48f to 0.52f, 0.72f to 0.28f, 0.34f to 0.74f, 0.64f to 0.76f)
            tomatoes.forEach { (tx, ty) ->
                val cx = ix + iw * tx
                if (cx < ix + foodW - 5f) {
                    drawRect(Color(0xFFBA3422), Offset(cx - 5f, iy + ih * ty - 3f), Size(9f, 6f))
                }
            }
        }
        // Subtle crisp outline on dish rim
        drawRoundRect(
            color = Color(0xFF3A1D16),
            topLeft = Offset(dx, dy),
            size = Size(dw, dh * 0.86f),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 2.5f)
        )
    }
}

/**
 * Full black screen showing "2:27 AM" — tap to wake up in Night 3.
 */
@Composable
fun Ending227Overlay(
    onContinue: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onContinue() }
            .testTag("ending_227_overlay")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = "2:27 AM",
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 52.sp,
                letterSpacing = 6.sp,
                modifier = Modifier.testTag("ending_227_text")
            )
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                onClick = onContinue,
                color = Color(0xFF171B24),
                border = BorderStroke(1.5.dp, Color(0xFF8C97AB)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("ending_227_continue_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "CONTINUAR",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFE7ECF4),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
        Surface(
            onClick = onOpenMenu,
            color = Color(0xFF14181F),
            border = BorderStroke(1.dp, Color(0xFF47505E)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .height(48.dp)
                .testTag("ending_227_menu_button")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "MENÚ",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFB8C2CE),
                    fontSize = 12.sp
                )
            }
        }
    }
}
