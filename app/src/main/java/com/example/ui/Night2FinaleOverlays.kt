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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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

private data class LasagnaIngredientChoice(
    val id: String,
    val label: String,
    val isCorrect: Boolean
)

private val LasagnaAllChoices = listOf(
    LasagnaIngredientChoice("pasta", "Láminas de lasaña", true),
    LasagnaIngredientChoice("milk", "Leche fría", false),
    LasagnaIngredientChoice("marinara", "Salsa boloñesa", true),
    LasagnaIngredientChoice("apple", "Manzana", false),
    LasagnaIngredientChoice("meat", "Carne molida", true),
    LasagnaIngredientChoice("cereal", "Cereal dulce", false),
    LasagnaIngredientChoice("ricotta", "Queso ricotta", true),
    LasagnaIngredientChoice("fish", "Pescado crudo", false),
    LasagnaIngredientChoice("mozzarella", "Queso mozzarella", true)
)

/**
 * Interactive fridge cooking overlay for Lasagna:
 * Player must tap ONLY the 5 correct lasagna ingredients from a mixed grid containing distractors.
 */
@Composable
fun CasserolePrepOverlay(
    onFinishedPrep: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIds = remember { mutableStateListOf<String>() }
    var wrongFeedback by remember { mutableStateOf<String?>(null) }
    val correctCount = selectedIds.size
    val allAdded = correctCount >= 5

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xE0070B12))
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("casserole_prep_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .background(Color(0xFF1A222D), RoundedCornerShape(8.dp))
                .border(2.dp, Color(0xFFF2B644), RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REFRIGERADOR — PREPARAR LASAÑA",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFD875),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "$correctCount / 5 INGREDIENTES",
                    fontFamily = FontFamily.Monospace,
                    color = if (allAdded) Color(0xFF85F0A8) else Color(0xFFBCE6FF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Touch grid mixing real lasagna ingredients and wrong distractors
                Column(
                    modifier = Modifier
                        .weight(0.56f)
                        .background(Color(0xFF121821), RoundedCornerShape(6.dp))
                        .border(1.5.dp, Color(0xFF475569), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Toca solo los 5 ingredientes correctos:",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFE7DA85),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    LasagnaAllChoices.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { choice ->
                                val picked = choice.id in selectedIds
                                val isWrongHighlight = wrongFeedback == choice.id
                                Surface(
                                    onClick = {
                                        if (picked || allAdded) return@Surface
                                        if (choice.isCorrect) {
                                            selectedIds.add(choice.id)
                                            wrongFeedback = null
                                        } else {
                                            wrongFeedback = choice.id
                                        }
                                    },
                                    color = when {
                                        picked -> Color(0xFF28593A)
                                        isWrongHighlight -> Color(0xFF6B2220)
                                        else -> Color(0xFF232E3D)
                                    },
                                    border = BorderStroke(
                                        1.5.dp,
                                        when {
                                            picked -> Color(0xFF85F0A8)
                                            isWrongHighlight -> Color(0xFFFF8C82)
                                            else -> Color(0xFF64748B)
                                        }
                                    ),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("lasagna_ing_${choice.id}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = if (picked) "✓ ${choice.label}" else choice.label,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (picked) Color(0xFFD9FFE5) else Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (wrongFeedback != null) {
                        val badLabel = LasagnaAllChoices.firstOrNull { it.id == wrongFeedback }?.label ?: "eso"
                        Text(
                            text = "✕ \"$badLabel\" no lleva la lasaña. Prueba otro ingrediente.",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFF9A92),
                            fontSize = 10.sp
                        )
                    }
                }

                // Right: Live visual of the baking dish filling up layer by layer
                Column(
                    modifier = Modifier.weight(0.44f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CasseroleDishGraphic(
                        layers = correctCount,
                        bakedGolden = allAdded,
                        bitesTaken = 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                    )
                    Text(
                        text = if (allAdded) {
                            "¡Lasaña armada! Llévala al horno integrado de la estufa de cocina."
                        } else {
                            "Elige láminas de lasaña, salsa boloñesa, carne, ricotta y mozzarella."
                        },
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFECEFF4),
                        fontSize = 10.sp,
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
                if (allAdded) {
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
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(Color(0xFF222A36), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF475569), RoundedCornerShape(4.dp))
                    ) {
                        Text(
                            text = "FALTAN ${5 - correctCount} INGREDIENTES",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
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
                text = "CENANDO EN LA CAMA — LASAÑA",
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
                text = if (done) "Dejaste unas sobras de lasaña. Guárdalas en el refrigerador antes de dormir." else "Bocado $bites / 4 — Caliente y recién salida del horno.",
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
                        text = if (done) "GUARDAR SOBRAS EN EL REFRI" else "TOMAR BOCADO",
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
        }
    }
}
