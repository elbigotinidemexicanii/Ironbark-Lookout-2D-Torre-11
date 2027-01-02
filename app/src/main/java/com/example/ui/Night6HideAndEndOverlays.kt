package com.example.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.game.Night6FinaleScript
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.NightInk
import com.example.ui.theme.ParchmentText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Shared microphone listener using AudioRecord (runtime RECORD_AUDIO permission).
 * Falls back gracefully to silent level 0f when denied or unavailable.
 */
@SuppressLint("MissingPermission")
@Composable
private fun rememberMicLevel(active: Boolean): Pair<Float, Boolean> {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var micLevel by remember { mutableFloatStateOf(0f) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(active, hasPermission) {
        if (!active || !hasPermission) {
            micLevel = 0f
            return@LaunchedEffect
        }
        withContext(Dispatchers.IO) {
            val sr = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sr,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)
            val recorder = runCatching {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sr,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf
                )
            }.getOrNull() ?: return@withContext
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                runCatching { recorder.release() }
                return@withContext
            }
            val buf = ShortArray(1024)
            runCatching { recorder.startRecording() }
            try {
                while (active) {
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 0) {
                        var sum = 0.0
                        for (i in 0 until read) {
                            val s = buf[i] / 32768.0
                            sum += s * s
                        }
                        val rms = sqrt(sum / read).toFloat()
                        val scaled = ((rms - 0.015f) * 8.5f).coerceIn(0f, 1f)
                        micLevel = micLevel * 0.45f + scaled * 0.55f
                    }
                    delay(40L)
                }
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    recorder.stop()
                    recorder.release()
                }
            }
        }
    }
    return micLevel to hasPermission
}

/**
 * Hiding under the bed inside Tower 11 while the horned cultist climbs the stairs,
 * opens the door, searches the dark cabin, and finally leaves.
 */
@Composable
fun UnderBedMicOverlay(
    onCaughtByNoise: () -> Unit,
    onCultistLeft: () -> Unit,
    allowExit: Boolean = false,
    onExit: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var elapsed by remember { mutableFloatStateOf(0f) }
    var loudStrikes by remember { mutableIntStateOf(0) }
    val (micLevel, hasPerm) = rememberMicLevel(active = true)

    // Phases: 0..6s climbing stairs, 6..16s searching inside room, 16..20s leaving
    val phase = when {
        elapsed < 6f -> 0
        elapsed < 16f -> 1
        else -> 2
    }

    LaunchedEffect(allowExit) {
        if (allowExit) return@LaunchedEffect
        while (elapsed < 20f) {
            delay(100L)
            elapsed += 0.1f
            if (elapsed in 5.5f..16.5f && micLevel > 0.72f) {
                loudStrikes++
                if (loudStrikes >= 4) {
                    onCaughtByNoise()
                    return@LaunchedEffect
                }
            } else if (loudStrikes > 0 && micLevel < 0.35f) {
                loudStrikes--
            }
        }
        onCultistLeft()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF04060A))
            .testTag("under_bed_mic_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Dark floor planks glimpsed from under bed frame
            val floorTop = h * 0.32f
            drawRect(Color(0xFF101620), Offset(0f, floorTop), Size(w, h - floorTop))
            for (y in 0..8) {
                val fy = floorTop + y * (h * 0.08f)
                drawLine(Color(0xFF080B10), Offset(0f, fy), Offset(w, fy), 2f)
            }
            // Faint blue doorway light opening when cultist is inside
            val doorAlpha = if (!allowExit && phase == 1) 0.55f else 0.16f
            drawRect(
                Color(0xFF3E78BA).copy(alpha = doorAlpha),
                Offset(w * 0.42f, floorTop),
                Size(w * 0.16f, h * 0.24f)
            )
            // Cultist heavy boots pacing across cabin floor during phase 1 (only in forced ambush)
            if (!allowExit && phase == 1) {
                val paceX = w * (0.50f + sin(elapsed * 1.15f) * 0.22f)
                val stepY = floorTop + h * 0.24f + sin(elapsed * 4.2f) * 6f
                drawRect(Color(0xFF030508), Offset(paceX - 24f, stepY - 120f), Size(48f, 124f))
                drawRect(Color(0xFF05080D), Offset(paceX - 22f, stepY), Size(18f, 20f))
                drawRect(Color(0xFF05080D), Offset(paceX + 6f, stepY + 4f), Size(18f, 20f))
            }
            // Heavy black bed-frame overhang at top & bottom framing the narrow POV
            drawRect(Color.Black, Offset(0f, 0f), Size(w, h * 0.28f))
            drawRect(Color.Black, Offset(0f, h * 0.80f), Size(w, h * 0.20f))
        }

        // Tension status header
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (allowExit) {
                    "ESCONDIDO DEBAJO DE LA CAMA"
                } else {
                    when (phase) {
                        0 -> "ESCUCHAS PASOS SUBIENDO LAS ESCALERAS..."
                        1 -> "¡NO HAGAS RUIDO! ESTÁ REVISANDO LA TORRE"
                        else -> "SE ESTÁ ALEJANDO..."
                    }
                },
                fontFamily = FontFamily.Monospace,
                color = if (!allowExit && phase == 1) Color(0xFFFF8F82) else Color(0xFFB6C8DB),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (allowExit) {
                    "Micrófono activo — sal cuando quieras"
                } else {
                    "Restante: ${(20f - elapsed).coerceAtLeast(0f).toInt()}s"
                },
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF7D8C9E),
                fontSize = 10.sp
            )
        }

        if (allowExit) {
            Surface(
                onClick = onExit,
                color = Color(0xE6142A33),
                border = BorderStroke(1.5.dp, Color.White),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(top = 14.dp, end = 18.dp)
                    .height(48.dp)
                    .testTag("under_bed_exit_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                    Text(
                        text = "SALIR",
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Horizontal white-outlined mic meter at bottom
        MicHorizontalBar(
            micLevel = micLevel,
            hasPerm = hasPerm,
            danger = micLevel > 0.65f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars))
                .padding(horizontal = 36.dp, vertical = 14.dp)
        )
    }
}

/**
 * Hiding inside the portable bathroom matching Image 6:
 * Blue-teal walls, semi-transparent door/gap revealing the cultist outside in the misty clearing,
 * horizontal white-outlined microphone volume bar + small white mic icon at bottom-left.
 */
@Composable
fun OuthouseHideMicOverlay(
    onCaughtByNoise: () -> Unit,
    onEscapeRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    var timeSec by remember { mutableFloatStateOf(0f) }
    var loudStrikes by remember { mutableIntStateOf(0) }
    val (micLevel, hasPerm) = rememberMicLevel(active = true)

    // Cultist patrols outside: starts close (0..5s), moves away & looks away (5..10s), loops
    val cycle = timeSec % 10.5f
    val cultistAway = timeSec > 4.2f && cycle in 4.2f..9.2f
    val cultistXNorm = if (cultistAway) 0.80f else 0.48f + sin(timeSec * 1.4f) * 0.14f

    LaunchedEffect(Unit) {
        while (true) {
            delay(100L)
            timeSec += 0.1f
            if (!cultistAway && micLevel > 0.72f) {
                loudStrikes++
                if (loudStrikes >= 4) {
                    onCaughtByNoise()
                    return@LaunchedEffect
                }
            } else if (loudStrikes > 0 && micLevel < 0.35f) {
                loudStrikes--
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF142E3A))
            .testTag("outhouse_hide_mic_overlay")
    ) {
        // Misty green-blue forest seen through the semi-transparent portable toilet door (Image 6!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Outer blue-teal frame
            drawRect(Color(0xFF1E6A82))
            // Semi-transparent center door panel revealing forest outside
            val doorX = w * 0.08f
            val doorY = h * 0.16f
            val doorW = w * 0.84f
            val doorH = h * 0.68f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1B3A42), Color(0xFF28584E), Color(0xFF11292C))
                ),
                topLeft = Offset(doorX, doorY),
                size = Size(doorW, doorH)
            )

            // Dark silhouette horned cultist outside looking through the semi-transparent gap!
            val cx = doorX + doorW * cultistXNorm
            val cy = doorY + doorH * 0.56f
            val figH = doorH * 0.52f
            val figW = 46f
            // Mantle & robe
            drawRect(Color(0xFF060B10).copy(alpha = 0.82f), Offset(cx - figW * 0.5f, cy - figH * 0.25f), Size(figW, figH * 0.90f))
            // Shoulders
            val shoulders = Path().apply {
                moveTo(cx - figW * 0.72f, cy - figH * 0.15f)
                lineTo(cx, cy - figH * 0.35f)
                lineTo(cx + figW * 0.72f, cy - figH * 0.15f)
                close()
            }
            drawPath(shoulders, Color(0xFF05090E).copy(alpha = 0.85f))
            // Horns
            val hL = Path().apply {
                moveTo(cx - 8f, cy - figH * 0.34f)
                lineTo(cx - 26f, cy - figH * 0.64f)
                lineTo(cx - 14f, cy - figH * 0.30f)
                close()
            }
            val hR = Path().apply {
                moveTo(cx + 8f, cy - figH * 0.34f)
                lineTo(cx + 26f, cy - figH * 0.64f)
                lineTo(cx + 14f, cy - figH * 0.30f)
                close()
            }
            drawPath(hL, Color(0xFF04070B).copy(alpha = 0.88f))
            drawPath(hR, Color(0xFF04070B).copy(alpha = 0.88f))

            // Semi-transparent blue-teal frosted plastic glaze over the clearing (Image 6!)
            drawRect(
                color = Color(0xFF2B6F82).copy(alpha = 0.38f),
                topLeft = Offset(doorX, doorY),
                size = Size(doorW, doorH)
            )
            // Wood/plastic door trim
            drawRect(Color(0xFF144252), Offset(doorX, doorY), Size(doorW, 8f))
            drawRect(Color(0xFF144252), Offset(doorX, doorY + doorH - 8f), Size(doorW, 8f))
        }

        // Top instruction chip
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .background(Color(0xD90A141C), RoundedCornerShape(4.dp))
                .border(1.5.dp, if (cultistAway) Color(0xFF5CE67A) else Color(0xFFFF7A6B), RoundedCornerShape(4.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (cultistAway) "¡SE ALEJÓ Y NO MIRA! ¡SAL Y CORRE AL CAMPER!" else "SHHH... ESPERA A QUE SE ALEJE",
                fontFamily = FontFamily.Monospace,
                color = if (cultistAway) Color(0xFFA8FFB8) else Color(0xFFFFB5AD),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars))
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (cultistAway) {
                Surface(
                    onClick = onEscapeRun,
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF39C759),
                    border = BorderStroke(2.dp, Color(0xFFC2FFD0)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("outhouse_escape_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 22.dp)) {
                        Text(
                            text = "SALIR Y CORRER AL CAMPER",
                            fontFamily = FontFamily.Monospace,
                            color = NightInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            MicHorizontalBar(
                micLevel = micLevel,
                hasPerm = hasPerm,
                danger = micLevel > 0.65f
            )
        }
    }
}

@Composable
private fun MicHorizontalBar(
    micLevel: Float,
    hasPerm: Boolean,
    danger: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (hasPerm) Icons.Filled.Mic else Icons.Filled.MicOff,
            contentDescription = "Detector de micrófono",
            tint = if (danger) Color(0xFFFF594A) else Color.White,
            modifier = Modifier.size(20.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
                .border(1.5.dp, Color.White, RoundedCornerShape(2.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(micLevel.coerceIn(0f, 1f))
                    .background(if (danger) Color(0xFFFF4B3E) else Color(0xFFEAF2F8))
            )
        }
    }
}

@Composable
fun FinCaughtGameOverOverlay(
    reason: String,
    onRetry: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xF50A0406))
            .testTag("fin_caught_overlay")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "DESCUBIERTO",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFFF4B3E),
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = 3.sp
            )
            Text(
                text = reason,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFE8DCE0),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    onClick = onRetry,
                    shape = RoundedCornerShape(6.dp),
                    color = AmberGlow,
                    border = BorderStroke(2.dp, AmberBright),
                    modifier = Modifier.height(48.dp).testTag("fin_retry_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text("REINTENTAR", fontFamily = FontFamily.Monospace, color = NightInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Surface(
                    onClick = onOpenMenu,
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF1A222E),
                    border = BorderStroke(1.5.dp, Color(0xFF5D6B7D)),
                    modifier = Modifier.height(48.dp).testTag("fin_gameover_menu_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                        Text("MENÚ", fontFamily = FontFamily.Monospace, color = ParchmentText, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FinEpilogueTextOverlay(
    text: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onContinue,
        color = Color.Black,
        modifier = modifier
            .fillMaxSize()
            .testTag("fin_epilogue_overlay")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 34.dp, vertical = 20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Text(
                    text = text,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFF2EAD9),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "TOCA PARA CONTINUAR",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF6B7280),
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp
                )
            }
        }
    }
}

/**
 * Calm highway ending credits exclusively crediting ElBigotiniPaipa,
 * then centered "Juego echo por / ElBigotiniPaipa" over the driving camper,
 * then pure black with only the "MENÚ" button.
 */
@Composable
fun FinCreditsOverlay(
    stage: Int, // 0=scrolling credits, 1="Juego echo por ElBigotiniPaipa", 2=black MENU only
    onCreditsFinished: () -> Unit,
    onByCardFinished: () -> Unit,
    onReturnToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var creditIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(stage) {
        when (stage) {
            0 -> {
                creditIdx = 0
                while (creditIdx < Night6FinaleScript.CREDITS_LIST.size) {
                    delay(2100L)
                    creditIdx++
                }
                onCreditsFinished()
            }
            1 -> {
                delay(4200L)
                onByCardFinished()
            }
        }
    }

    when (stage) {
        0 -> {
            val pair = Night6FinaleScript.CREDITS_LIST.getOrElse(creditIdx) {
                Night6FinaleScript.CREDITS_LIST.last()
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0x55000000))
                    .testTag("fin_credits_overlay")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pair.first,
                        fontFamily = FontFamily.Monospace,
                        color = AmberBright,
                        fontSize = 12.sp,
                        letterSpacing = 2.4.sp
                    )
                    Text(
                        text = pair.second,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }
        1 -> {
            Surface(
                onClick = onByCardFinished,
                color = Color(0x44000000),
                modifier = modifier
                    .fillMaxSize()
                    .testTag("fin_by_card_overlay")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = Night6FinaleScript.CREDITS_BY_CARD,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        lineHeight = 38.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        else -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .testTag("fin_end_menu_overlay")
            ) {
                Surface(
                    onClick = onReturnToMenu,
                    shape = RoundedCornerShape(6.dp),
                    color = AmberGlow,
                    border = BorderStroke(2.dp, AmberBright),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("fin_final_menu_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 32.dp)) {
                        Text(
                            text = "MENÚ",
                            fontFamily = FontFamily.Monospace,
                            color = NightInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }
        }
    }
}
