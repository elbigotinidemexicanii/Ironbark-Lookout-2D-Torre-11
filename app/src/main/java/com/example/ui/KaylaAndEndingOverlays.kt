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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Black interlude card showing "8:37 PM" before transitioning to the night campsite.
 */
@Composable
fun Time837Overlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        delay(2400L)
        onContinue()
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onContinue)
            .testTag("time_837_overlay")
    ) {
        Text(
            text = "8:37 PM",
            fontFamily = FontFamily.Monospace,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            letterSpacing = 6.sp
        )
    }
}

/**
 * Interactive SMS conversation with Kayla Nelson matching the attached reference photos:
 * - Incoming check-in messages ("¿Estás bien?", "respóndeme en cuanto veas esto")
 * - Jack's sequential replies + landscape sunrise photo attachment bubble
 * - Scrollable / tap-to-view yellow iOS Notes "Casserole Recipe" (PIZZA PASTA BAKE) image!
 */
@Composable
fun KaylaPhoneOverlay(
    onCloseFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // sendStep: 0 = waiting for reply 1, 1 = sent all + photo, 2 = viewed recipe
    var sendStep by remember { mutableIntStateOf(0) }
    var showFullRecipe by remember { mutableStateOf(false) }
    var recipeSeen by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    LaunchedEffect(sendStep) {
        if (sendStep == 1) {
            delay(200L)
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xD905070C))
            .padding(12.dp)
            .testTag("kayla_phone_overlay")
    ) {
        if (showFullRecipe) {
            // Exact yellow Notes screenshot view matching the 2nd attached image (AD&D 8:52 PM)
            Column(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .fillMaxWidth(0.62f)
                    .background(Color(0xFFECEEF2), RoundedCornerShape(12.dp))
                    .border(3.dp, Color(0xFF1F232B), RoundedCornerShape(12.dp))
                    .padding(10.dp)
                    .testTag("kayla_full_recipe_view")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("AD&D", fontFamily = FontFamily.Monospace, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("8:52 PM", fontFamily = FontFamily.Monospace, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("▮", color = Color.Black, fontSize = 10.sp)
                }
                YellowCasseroleRecipeCard(
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = { showFullRecipe = false },
                    color = Color(0xFF2B2F36),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("close_full_recipe_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("VOLVER AL CHAT", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 390.dp)
                    .fillMaxWidth(0.82f)
                    .background(Color(0xFFECEFF4), RoundedCornerShape(12.dp))
                    .border(3.dp, Color(0xFF1E222A), RoundedCornerShape(12.dp))
            ) {
                // Phone header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1C2330), RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kayla Nelson", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("8:52 PM", fontFamily = FontFamily.Monospace, color = Color(0xFFCBD5E1), fontSize = 11.sp)
                }

                // Scrollable message thread
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(scroll)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Earlier recipe thread matching attached image 1!
                    SmsBubble(text = "¡perdón acabo de llegar a casa!", outgoing = false)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .clickable {
                                recipeSeen = true
                                showFullRecipe = true
                            }
                            .testTag("kayla_recipe_thumbnail")
                    ) {
                        YellowCasseroleRecipeCard(modifier = Modifier.fillMaxWidth())
                    }
                    SmsBubble(text = "¡no creerás lo fácil que es armar esto!", outgoing = false)
                    SmsBubble(text = "¿ya llegaste?", outgoing = false)

                    // Current check-in messages
                    SmsBubble(text = "¿Estás bien?", outgoing = false)
                    SmsBubble(text = "respóndeme en cuanto veas esto", outgoing = false)

                    if (sendStep >= 1) {
                        SmsBubble(text = "me están asignando a", outgoing = true)
                        SmsBubble(text = "no creo que mo sector tenga una cobertura muy buena", outgoing = true)
                        // Mini landscape photo attachment bubble
                        Box(
                            modifier = Modifier
                                .align(Alignment.End)
                                .size(width = 140.dp, height = 78.dp)
                                .border(2.dp, Color(0xFF1F6FEB), RoundedCornerShape(8.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF47578C), Color(0xFFDF98A4), Color(0xFFFFD6A8))
                                    )
                                )
                                drawCircle(Color(0xFFFFF3C8), radius = 14f, center = Offset(size.width * 0.6f, size.height * 0.45f))
                                val p = Path().apply {
                                    moveTo(0f, size.height)
                                    lineTo(0f, size.height * 0.68f)
                                    lineTo(size.width * 0.35f, size.height * 0.56f)
                                    lineTo(size.width * 0.7f, size.height * 0.64f)
                                    lineTo(size.width, size.height * 0.54f)
                                    lineTo(size.width, size.height)
                                    close()
                                }
                                drawPath(p, Color(0xFF28283C))
                            }
                        }
                        SmsBubble(text = "la vista desde mi torre :)", outgoing = true)
                        SmsBubble(text = "y gracias por la receta, puede que la pruebe está noche", outgoing = true)
                    }
                }

                // Bottom action row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFDDE2EA), RoundedCornerShape(bottomStart = 9.dp, bottomEnd = 9.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (sendStep == 0) {
                        Surface(
                            onClick = { sendStep = 1 },
                            color = Color(0xFF1F6FEB),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kayla_send_reply_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("ENVIAR RESPUESTA Y FOTO", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    } else {
                        Surface(
                            onClick = {
                                recipeSeen = true
                                showFullRecipe = true
                            },
                            color = Color(0xFFEBD972),
                            border = BorderStroke(1.5.dp, Color(0xFF6B5910)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kayla_view_recipe_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("VER RECETA", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                        Surface(
                            onClick = onCloseFinished,
                            color = if (recipeSeen) Color(0xFF284735) else Color(0xFF47505E),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kayla_close_chat_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("CERRAR CHAT", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmsBubble(text: String, outgoing: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (outgoing) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .background(
                    if (outgoing) Color(0xFF1F6FEB) else Color(0xFFFFFFFF),
                    RoundedCornerShape(10.dp)
                )
                .border(1.dp, if (outgoing) Color(0xFF124EA8) else Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = text,
                color = if (outgoing) Color.White else Color(0xFF14181F),
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun YellowCasseroleRecipeCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFFE7DA85), RoundedCornerShape(6.dp))
            .border(2.dp, Color(0xFF4A311F), RoundedCornerShape(6.dp))
    ) {
        // Dark brown iOS Notes header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF3E2216), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Notes", color = Color(0xFFF3E7D8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("Casserole Recipe", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("+", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Today", color = Color(0xFF5A4E2A), fontSize = 8.sp)
                Text("May 12", color = Color(0xFF5A4E2A), fontSize = 8.sp)
            }
            Text("PIZZA PASTA BAKE", color = Color(0xFF241C0C), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("Ingredients:", color = Color(0xFF241C0C), fontWeight = FontWeight.SemiBold, fontSize = 9.sp)
            listOf(
                "- Uncooked pasta",
                "- Marinara sauce",
                "- Pepperoni",
                "- Mozzarella cheese",
                "- Diced tomatoes"
            ).forEach { line ->
                Text(line, color = Color(0xFF241C0C), fontSize = 9.sp, lineHeight = 11.sp)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text("Instructions", color = Color(0xFF241C0C), fontWeight = FontWeight.SemiBold, fontSize = 9.sp)
            listOf(
                "-Place all the ingredients in casserole",
                "-Bake at 420 degrees",
                "-Bake for 35-40mins",
                "-Enjoy x"
            ).forEach { line ->
                Text(line, color = Color(0xFF241C0C), fontSize = 9.sp, lineHeight = 11.sp)
            }
        }
    }
}

/**
 * Ending card displaying "9:07 PM" and the yellow epilogue text requested by the user.
 */
@Composable
fun Ending907Overlay(
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 32.dp, vertical = 20.dp)
            .testTag("ending_907_overlay")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "9:07 PM",
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 46.sp,
                letterSpacing = 6.sp
            )
            Text(
                text = com.example.game.GoldCreekScript.ENDING_907_TEXT,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFF5D142),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center
            )
        }
        Surface(
            onClick = onOpenMenu,
            color = Color(0xFF14181F),
            border = BorderStroke(1.dp, Color(0xFF47505E)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .height(48.dp)
                .testTag("ending_907_menu_button")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("MENÚ", fontFamily = FontFamily.Monospace, color = Color(0xFFB8C2CE), fontSize = 12.sp)
            }
        }
    }
}
