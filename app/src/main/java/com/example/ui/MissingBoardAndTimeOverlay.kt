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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BillyOfficeScript
import com.example.game.MissingPersonInfo
import com.example.game.PixelPortraits
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ParchmentText

/**
 * Wooden park bulletin board modal outside Billy's office showing general park notices
 * and 3 Missing Persons posters with crisp pixel-art portraits and details.
 */
@Composable
fun MissingBoardOverlay(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xD8070A0E))
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("missing_board_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .background(Color(0xFF47301E), RoundedCornerShape(6.dp))
                .border(3.dp, Color(0xFF281A0E), RoundedCornerShape(6.dp))
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Wooden header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B1C12), RoundedCornerShape(3.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TABLERO DEL PARQUE IRONBARK",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = AmberBright,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "NIÑOS DESAPARECIDOS (3)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFFE86A5A),
                        fontSize = 10.sp
                    )
                )
            }

            // General park notices pinned along top
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BillyOfficeScript.parkNotices.forEach { notice ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFEAE0C9), RoundedCornerShape(2.dp))
                            .border(1.dp, Color(0xFF6B5D4A), RoundedCornerShape(2.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF241E18),
                                fontSize = 12.sp,
                                lineHeight = 13.sp
                            )
                        )
                    }
                }
            }

            // 3 Missing Persons Posters with pixel portraits
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BillyOfficeScript.missingPersons.forEach { person ->
                    MissingPersonCard(
                        person = person,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Surface(
                onClick = onClose,
                shape = RoundedCornerShape(4.dp),
                color = AmberGlow,
                border = BorderStroke(1.5.dp, AmberBright),
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 180.dp)
                    .testTag("close_missing_board_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                    Text(
                        text = "CERRAR TABLERO",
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
private fun MissingPersonCard(
    person: MissingPersonInfo,
    modifier: Modifier = Modifier
) {
    val portraitBmp = remember(person.id) {
        PixelPortraits.getMissingPersonPortrait(person.id).asImageBitmap()
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .background(Color(0xFFF2EAD9), RoundedCornerShape(3.dp))
            .border(2.dp, Color(0xFF8C2E26), RoundedCornerShape(3.dp))
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF9E2F26), RoundedCornerShape(2.dp))
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "NIÑO/A DESAPARECIDO/A",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp
                )
            )
        }
        Box(
            modifier = Modifier
                .size(60.dp)
                .border(1.5.dp, Color(0xFF3A3128), RoundedCornerShape(2.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawImage(
                    image = portraitBmp,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(portraitBmp.width, portraitBmp.height),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                    filterQuality = FilterQuality.None
                )
            }
        }
        Text(
            text = person.name,
            style = MaterialTheme.typography.labelLarge.copy(
                color = Color(0xFF1A1612),
                fontSize = 11.sp
            ),
            textAlign = TextAlign.Center
        )
        Text(
            text = "${person.age} · ${person.lastSeen}",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF8C2E26),
                fontSize = 9.sp
            ),
            textAlign = TextAlign.Center
        )
        Text(
            text = person.details,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF2B241E),
                fontSize = 11.sp,
                lineHeight = 12.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Full-screen black time card overlay (used for "11:32 PM" during the night walk to Tower 11).
 */
@Composable
fun TimeInterludeOverlay(
    timeText: String,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("time_interlude_overlay")
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.displaySmall.copy(
                color = ParchmentText,
                fontSize = 44.sp,
                letterSpacing = 6.sp
            )
        )
    }
}
