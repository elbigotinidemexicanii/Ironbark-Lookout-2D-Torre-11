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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.Night2FinaleScript
import kotlinx.coroutines.delay

/**
 * Retro Rainbow 98 folder window matching the user's attached screenshot:
 * Title bar: "FLASH DRIVE MEDIA"
 * White body containing exactly 3 orange-and-white traffic-cone .mp4 video icons:
 * - Plant Interview.mp4
 * - Ron Ross.mp4
 * - Cats.mp4
 */
@Composable
fun FlashDriveFolderWindow(
    onOpenVideo: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            .padding(20.dp)
            .testTag("flash_drive_folder_window")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .background(Color(0xFFE6E9EE))
                .border(2.5.dp, Color.Black)
        ) {
            // Retro window title bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(Color(0xFFC7C9CE))
                    .border(1.dp, Color.Black)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "FLASH DRIVE MEDIA",
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.8.sp
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(24.dp)
                        .background(Color(0xFFD66A5E))
                        .border(1.5.dp, Color.Black)
                        .clickable(onClick = onClose)
                        .testTag("close_flash_drive_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("X", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // White folder body with the 3 orange cone .mp4 files
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(Color(0xFFF6F7F9))
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlashDriveVideoIcon(
                    label = Night2FinaleScript.VIDEO_PLANT_INTERVIEW.title,
                    tag = "flash_video_plant",
                    onClick = { onOpenVideo(Night2FinaleScript.VIDEO_PLANT_INTERVIEW.id) }
                )
                FlashDriveVideoIcon(
                    label = Night2FinaleScript.VIDEO_RON_ROSS.title,
                    tag = "flash_video_ron_ross",
                    onClick = { onOpenVideo(Night2FinaleScript.VIDEO_RON_ROSS.id) }
                )
                FlashDriveVideoIcon(
                    label = Night2FinaleScript.VIDEO_CATS.title,
                    tag = "flash_video_cats",
                    onClick = { onOpenVideo(Night2FinaleScript.VIDEO_CATS.id) }
                )
            }
        }
    }
}

@Composable
private fun FlashDriveVideoIcon(
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(126.dp)
            .clickable(onClick = onClick)
            .padding(6.dp)
            .testTag(tag)
    ) {
        // Crisp orange & white traffic-cone VLC icon matching the screenshot
        Canvas(modifier = Modifier.size(60.dp)) {
            val w = size.width
            val h = size.height
            // Base plate outline & fill
            drawRect(Color.Black, Offset(w * 0.08f, h * 0.72f), Size(w * 0.84f, h * 0.22f))
            drawRect(Color(0xFFE86A28), Offset(w * 0.12f, h * 0.75f), Size(w * 0.76f, h * 0.16f))
            // Cone body outline
            val outline = Path().apply {
                moveTo(w * 0.50f, h * 0.06f)
                lineTo(w * 0.18f, h * 0.78f)
                lineTo(w * 0.82f, h * 0.78f)
                close()
            }
            drawPath(outline, Color.Black)
            val inner = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.24f, h * 0.75f)
                lineTo(w * 0.76f, h * 0.75f)
                close()
            }
            drawPath(inner, Color(0xFFF0782C))
            // White reflective stripes
            drawRect(Color.White, Offset(w * 0.36f, h * 0.34f), Size(w * 0.28f, h * 0.12f))
            drawRect(Color.White, Offset(w * 0.29f, h * 0.54f), Size(w * 0.42f, h * 0.12f))
        }
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}

/**
 * Retro Rainbow 98 media player window used for:
 * - Employee Training.mp4 (animated ranger silhouette warning about dangerous people)
 * - Plant Interview.mp4
 * - Ron Ross.mp4
 * - Cats.mp4
 */
@Composable
fun RainbowVideoPlayerWindow(
    video: Night2FinaleScript.VideoMeta,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var slideIndex by remember(video.id) { mutableIntStateOf(0) }
    val slide = video.slides[slideIndex.coerceIn(0, video.slides.lastIndex)]
    val isLast = slideIndex >= video.slides.lastIndex

    LaunchedEffect(video.id, slideIndex) {
        if (!isLast) {
            delay(3800L)
            slideIndex++
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .padding(20.dp)
            .testTag("rainbow_video_player")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .background(Color(0xFFD6D8DC))
                .border(2.5.dp, Color.Black)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(Color(0xFF0E38A3))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "MEDIA PLAYER — ${video.title}",
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(24.dp)
                        .background(Color(0xFFD66A5E))
                        .border(1.5.dp, Color.Black)
                        .clickable(onClick = onClose)
                        .testTag("close_video_player_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("X", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // Video screen canvas with themed retro illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .background(Color(0xFF0E141C))
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    when (video.id) {
                        Night2FinaleScript.VIDEO_EMPLOYEE_TRAINING.id -> {
                            // Green-teal Ironbark VHS backdrop + Park Ranger silhouette in hat
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF173A32), Color(0xFF0C1E1B))))
                            // Ranger hat + head + badge
                            drawRect(Color(0xFF7D5C38), Offset(w * 0.42f, h * 0.14f), Size(w * 0.16f, h * 0.11f))
                            drawRect(Color(0xFF5A4024), Offset(w * 0.36f, h * 0.24f), Size(w * 0.28f, h * 0.05f))
                            drawCircle(Color(0xFFD9AE84), radius = h * 0.11f, center = Offset(w * 0.50f, h * 0.39f))
                            drawRect(Color(0xFF3E6146), Offset(w * 0.35f, h * 0.49f), Size(w * 0.30f, h * 0.45f))
                            drawCircle(Color(0xFFE6BA53), radius = 8f, center = Offset(w * 0.57f, h * 0.62f))
                            // Warning triangle on slide 2+
                            if (slideIndex >= 2) {
                                val warn = Path().apply {
                                    moveTo(w * 0.18f, h * 0.20f)
                                    lineTo(w * 0.08f, h * 0.48f)
                                    lineTo(w * 0.28f, h * 0.48f)
                                    close()
                                }
                                drawPath(warn, Color(0xFFEAC838))
                                drawRect(Color.Black, Offset(w * 0.17f, h * 0.28f), Size(6f, 18f))
                                drawRect(Color.Black, Offset(w * 0.17f, h * 0.41f), Size(6f, 6f))
                            }
                        }
                        Night2FinaleScript.VIDEO_PLANT_INTERVIEW.id -> {
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF284734), Color(0xFF13241A))))
                            listOf(0.22f, 0.50f, 0.78f).forEach { cx ->
                                val p = Path().apply {
                                    moveTo(w * cx, h * 0.12f)
                                    lineTo(w * (cx - 0.12f), h * 0.85f)
                                    lineTo(w * (cx + 0.12f), h * 0.85f)
                                    close()
                                }
                                drawPath(p, Color(0xFF0E1D13))
                            }
                        }
                        Night2FinaleScript.VIDEO_RON_ROSS.id -> {
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF141821), Color(0xFF07090D))))
                            // Subtle VHS static bars
                            for (i in 0..8) {
                                drawRect(
                                    Color(0x33FFFFFF),
                                    Offset((i * 73f + slideIndex * 40f) % w, (i * 22f) % h),
                                    Size(68f, 3f)
                                )
                            }
                        }
                        else -> {
                            // Cats.mp4 cozy living room silhouette with two pixel cats
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF2F3647), Color(0xFF1B202C))))
                            // Orange cat
                            drawRect(Color(0xFFE88D38), Offset(w * 0.26f, h * 0.48f), Size(54f, 36f))
                            drawRect(Color(0xFFE88D38), Offset(w * 0.30f, h * 0.36f), Size(14f, 14f))
                            drawRect(Color(0xFFE88D38), Offset(w * 0.44f, h * 0.36f), Size(14f, 14f))
                            // Red laser dot
                            drawCircle(Color(0xFFFF3B30), radius = 6f, center = Offset(w * (0.62f + slideIndex * 0.08f), h * 0.64f))
                        }
                    }
                }

                // VHS REC timestamp badge
                Text(
                    text = "● REC  ${slide.timestamp} / ${video.durationLabel}",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFF7A70),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.TopStart)
                )

                // Subtitles bar inside video
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xCC000000), RoundedCornerShape(3.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = slide.caption,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFFFF3C4),
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Progress bar & controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (slideIndex + 1f) / video.slides.size },
                    color = Color(0xFF0E38A3),
                    trackColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .border(1.dp, Color.Black)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isLast) {
                        Surface(
                            onClick = { slideIndex++ },
                            color = Color(0xFFC4C8CE),
                            border = BorderStroke(1.5.dp, Color.Black),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("video_next_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("SIGUIENTE ▶", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                    Surface(
                        onClick = onClose,
                        color = Color(0xFF284735),
                        border = BorderStroke(1.5.dp, Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("video_done_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (isLast) "CERRAR VIDEO" else "SALIR", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
