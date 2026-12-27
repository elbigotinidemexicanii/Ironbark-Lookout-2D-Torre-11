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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.TowerArrivalScript
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow

/**
 * Interactive chalkboard / bulletin wall inside Tower 11 displaying:
 * - Forest map
 * - IRONBARK FIRE DEPARTMENT
 * - Exact 8-rule sheet ("All lookouts Must Follow These Rules While Occupying This Tower")
 * - Footer: "Lista hecha por el departamento del bosque"
 * - 4 small differently colored sticky notes with work reminders
 */
@Composable
fun TowerRulesBoardOverlay(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xDC06090D))
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("tower_rules_board_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .background(Color(0xFF1E3328), RoundedCornerShape(6.dp))
                .border(4.dp, Color(0xFF5A3D28), RoundedCornerShape(6.dp))
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chalkboard Header: IRONBARK FIRE DEPARTMENT
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF16261E), RoundedCornerShape(3.dp))
                    .border(1.5.dp, Color(0xFF8AA896), RoundedCornerShape(3.dp))
                    .padding(vertical = 6.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = TowerArrivalScript.RULES_DEPARTMENT_TITLE,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFFF2F5E8),
                        fontSize = 15.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Main 3-column layout: Forest Map | Rules Sheet | 4 Colored Sticky Notes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                // LEFT: Forest Map panel
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .background(Color(0xFFDDCFA8), RoundedCornerShape(3.dp))
                        .border(2.dp, Color(0xFF6B5438), RoundedCornerShape(3.dp))
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "IRONBARK FOREST MAP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF283A26),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .border(1.dp, Color(0xFF4F422F))
                    ) {
                        val w = size.width
                        val h = size.height
                        // Topographic parchment background
                        drawRect(Color(0xFFE5D9B5))
                        // Forest green zones
                        drawRect(Color(0xFF7B9E69), topLeft = Offset(w * 0.05f, h * 0.06f), size = Size(w * 0.56f, h * 0.44f))
                        drawRect(Color(0xFF6A8F59), topLeft = Offset(w * 0.42f, h * 0.40f), size = Size(w * 0.52f, h * 0.52f))
                        // Gold Creek blue stream
                        drawLine(
                            color = Color(0xFF3A7EA8),
                            start = Offset(w * 0.25f, 0f),
                            end = Offset(w * 0.62f, h),
                            strokeWidth = 6f
                        )
                        // Dirt trail line between towers
                        drawLine(
                            color = Color(0xFF8C4E28),
                            start = Offset(w * 0.14f, h * 0.85f),
                            end = Offset(w * 0.46f, h * 0.46f),
                            strokeWidth = 4f
                        )
                        drawLine(
                            color = Color(0xFF8C4E28),
                            start = Offset(w * 0.46f, h * 0.46f),
                            end = Offset(w * 0.80f, h * 0.28f),
                            strokeWidth = 4f
                        )
                        // Tiny pine tree triangles
                        val treeCoords = listOf(
                            0.18f to 0.22f, 0.34f to 0.18f, 0.72f to 0.68f,
                            0.84f to 0.58f, 0.22f to 0.64f, 0.58f to 0.82f
                        )
                        treeCoords.forEach { (tx, ty) ->
                            val path = Path().apply {
                                moveTo(w * tx, h * ty - 8f)
                                lineTo(w * tx - 6f, h * ty + 6f)
                                lineTo(w * tx + 6f, h * ty + 6f)
                                close()
                            }
                            drawPath(path, Color(0xFF284D28))
                        }
                        // Tower 11 marker (Red square)
                        drawRect(Color(0xFFD93E30), topLeft = Offset(w * 0.46f - 6f, h * 0.46f - 6f), size = Size(12f, 12f))
                        // Tower 12 marker (Blue square)
                        drawRect(Color(0xFF2C6EB5), topLeft = Offset(w * 0.80f - 5f, h * 0.28f - 5f), size = Size(10f, 10f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "■ T-11 (TÚ)",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF9E2F26), fontSize = 8.sp)
                        )
                        Text(
                            text = "■ T-12 (CONNOR)",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF28588A), fontSize = 8.sp)
                        )
                    }
                }

                // CENTER: Exact Rules Sheet
                Column(
                    modifier = Modifier
                        .weight(1.65f)
                        .background(Color(0xFFF4EFE1), RoundedCornerShape(3.dp))
                        .border(2.dp, Color(0xFF42392E), RoundedCornerShape(3.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = TowerArrivalScript.RULES_HEADER,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color(0xFF1A1612),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 13.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF6B5D4A))
                    )
                    TowerArrivalScript.rulesList.forEachIndexed { idx, rule ->
                        val isPasswordLine = idx == 3
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isPasswordLine) Color(0xFFFFF0A6) else Color.Transparent,
                                    RoundedCornerShape(2.dp)
                                )
                                .padding(horizontal = if (isPasswordLine) 4.dp else 0.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = rule,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isPasswordLine) Color(0xFF7D2418) else Color(0xFF221E18),
                                    fontWeight = if (isPasswordLine) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    lineHeight = 15.sp
                                )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .height(1.dp)
                            .background(Color(0xFFB5A892))
                    )
                    Text(
                        text = TowerArrivalScript.RULES_FOOTER,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF4F4639),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // RIGHT: 4 differently colored sticky notes!
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val notes = TowerArrivalScript.stickyNotes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StickyNoteCard(notes[0], Modifier.weight(1f))
                        StickyNoteCard(notes[1], Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StickyNoteCard(notes[2], Modifier.weight(1f))
                        StickyNoteCard(notes[3], Modifier.weight(1f))
                    }
                }
            }

            // Close button (48.dp touch target)
            Surface(
                onClick = onClose,
                shape = RoundedCornerShape(4.dp),
                color = AmberGlow,
                border = BorderStroke(1.5.dp, AmberBright),
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 190.dp)
                    .testTag("close_rules_board_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "VOLVER A LA CABINA",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color(0xFF14181F),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StickyNoteCard(
    note: com.example.game.StickyNoteInfo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 78.dp)
            .background(Color(note.bgHex), RoundedCornerShape(2.dp))
            .border(1.5.dp, Color(note.borderHex), RoundedCornerShape(2.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = note.title,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF1F1C18),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = note.body,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF28241E),
                fontSize = 10.sp,
                lineHeight = 11.sp
            )
        )
    }
}
