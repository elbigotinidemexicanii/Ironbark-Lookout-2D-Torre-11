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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.game.Night5UpdateScript
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

/**
 * Full-screen black card with yellow text shown after turning off the light and going to sleep.
 */
@Composable
fun N5MonologueYellowOverlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onContinue,
        color = Color.Black,
        modifier = modifier
            .fillMaxSize()
            .testTag("n5_monologue_overlay")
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
                modifier = Modifier.widthIn(max = 620.dp)
            ) {
                Text(
                    text = Night5UpdateScript.MONOLOGUE_TEXT,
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
fun N5TwoNightsLaterOverlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onContinue,
        color = Color.Black,
        modifier = modifier
            .fillMaxSize()
            .testTag("n5_two_nights_overlay")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "2 noches después",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFF2EAD9),
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = 1.5.sp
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

@Composable
fun N5Time918Overlay(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onContinue,
        color = Color.Black,
        modifier = modifier
            .fillMaxSize()
            .testTag("n5_time_918_overlay")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "9:18 PM",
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
 * Portable bathroom interior matching the user's screenshot:
 * - Blue-teal interior walls with red portable toilet edge on the lower-left
 * - Real-time microphone volume detector using AudioRecord (RECORD_AUDIO runtime permission)
 * - Right-side vertical white-outlined meter bar with tiny white microphone icon at bottom-left
 */
@Composable
fun OuthouseMicOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var micLevel by remember { mutableFloatStateOf(0f) }
    var peeProgress by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDenied = !granted
    }

    LaunchedEffect(Unit) {
        if (!hasMicPermission) {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Smooth auto-progress for peeing inside the portable bathroom (~4.5 seconds)
    LaunchedEffect(Unit) {
        val steps = 45
        for (i in 1..steps) {
            delay(100L)
            peeProgress = i.toFloat() / steps
        }
        finished = true
    }

    // Live microphone RMS amplitude listener when RECORD_AUDIO is granted
    LaunchedEffect(hasMicPermission) {
        if (!hasMicPermission) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(1024)
            var recorder: AudioRecord? = null
            try {
                @SuppressLint("MissingPermission")
                val rec = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
                if (rec.state == AudioRecord.STATE_INITIALIZED) {
                    recorder = rec
                    rec.startRecording()
                    val buf = ShortArray(minBuf)
                    while (isActive) {
                        val read = rec.read(buf, 0, buf.size)
                        if (read > 0) {
                            var sum = 0.0
                            for (i in 0 until read) {
                                val v = buf[i].toDouble() / 32768.0
                                sum += v * v
                            }
                            val rms = sqrt(sum / read).toFloat()
                            val normalized = (rms * 6.5f).coerceIn(0f, 1f)
                            micLevel = micLevel * 0.65f + normalized * 0.35f
                        }
                        delay(45L)
                    }
                }
            } catch (_: Throwable) {
                // Gracefully leave meter idle if microphone is unavailable
            } finally {
                runCatching {
                    recorder?.stop()
                    recorder?.release()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { micLevel = 0f }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF071D26))
            .testTag("outhouse_mic_overlay")
    ) {
        // Portable bathroom blue-teal interior + red toilet tank/seat edge (matching reference image!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Back blue-teal plastic wall gradient
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0A4A5C), Color(0xFF0C8CA6), Color(0xFF083948)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            // Subtle darker doorway seam on the left
            drawRect(Color(0xFF091B24), Offset(0f, 0f), Size(w * 0.14f, h))
            drawLine(
                color = Color(0xAAFFF0C8),
                start = Offset(w * 0.14f, 0f),
                end = Offset(w * 0.14f, h),
                strokeWidth = 6f
            )
            // Soft diagonal wall panel rib
            drawLine(
                color = Color(0x44031921),
                start = Offset(w * 0.25f, 0f),
                end = Offset(w * 0.42f, h),
                strokeWidth = 10f
            )
            // Red portable toilet plastic lid/tank edge in lower-left foreground
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFE03A52), Color(0xFF9C1E33))),
                topLeft = Offset(-w * 0.04f, h * 0.62f),
                size = Size(w * 0.68f, h * 0.46f),
                cornerRadius = CornerRadius(48f, 48f)
            )
            drawRoundRect(
                color = Color(0x55FFFFFF),
                topLeft = Offset(w * 0.08f, h * 0.64f),
                size = Size(w * 0.36f, 10f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Soft dark vignette around edges for suspense
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xAA02070A)),
                    center = Offset(w * 0.45f, h * 0.45f),
                    radius = w * 0.72f
                )
            )
        }

        // Right-side vertical white-outlined microphone volume bar + tiny white mic icon (exact image match!)
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 26.dp, top = 28.dp, bottom = 28.dp)
                .fillMaxHeight(0.84f)
        ) {
            // Small white microphone icon beside bottom of the bar
            Canvas(modifier = Modifier.size(20.dp)) {
                val cw = size.width / 2f
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(cw - 4.5f, 2f),
                    size = Size(9f, 13f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                drawArc(
                    color = Color.White,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cw - 7.5f, 8f),
                    size = Size(15f, 11f),
                    style = Stroke(2.2f)
                )
                drawLine(Color.White, Offset(cw, 19f), Offset(cw, 23f), strokeWidth = 2.2f)
                drawLine(Color.White, Offset(cw - 5f, 23f), Offset(cw + 5f, 23f), strokeWidth = 2.2f)
            }
            // Vertical white-outlined volume meter
            Canvas(
                modifier = Modifier
                    .width(20.dp)
                    .fillMaxHeight()
            ) {
                val level = micLevel.coerceIn(0f, 1f)
                if (level > 0.01f) {
                    val fillH = (size.height - 6f) * level
                    val fillColor = when {
                        level > 0.78f -> Color(0xFFFF6659)
                        level > 0.45f -> Color(0xFFFFE066)
                        else -> Color.White
                    }
                    drawRect(
                        color = fillColor,
                        topLeft = Offset(3f, size.height - 3f - fillH),
                        size = Size(size.width - 6f, fillH)
                    )
                }
                drawRect(
                    color = Color.White,
                    topLeft = Offset.Zero,
                    size = size,
                    style = Stroke(width = 3.5f)
                )
            }
        }

        // Bottom-left status & exit button
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 22.dp)
        ) {
            Text(
                text = when {
                    permissionDenied -> "Micrófono desactivado · detector en pausa"
                    hasMicPermission -> "DETECTOR DE VOLUMEN ACTIVO"
                    else -> "Permiso de micrófono requerido..."
                },
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFE6F4F8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (finished) "Listo — sal del baño portátil" else "En el baño portátil... ${(peeProgress * 100).toInt()}%",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFC0DDE6),
                fontSize = 10.sp
            )
            if (finished) {
                Surface(
                    onClick = onFinished,
                    color = Color(0xE6142A33),
                    border = BorderStroke(1.5.dp, Color.White),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("outhouse_exit_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                        Text(
                            text = "SALIR DEL BAÑO",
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

/**
 * Full-screen black ending card showing "Una semana después" until the next update.
 */
@Composable
fun N5OneWeekLaterOverlay(
    onContinue: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onContinue)
            .testTag("n5_one_week_later_overlay")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Una semana después",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFF5EFE0),
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                letterSpacing = 1.6.sp
            )
            Text(
                text = "TOCA PARA CONTINUAR",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFD9C05B),
                fontSize = 11.sp,
                letterSpacing = 1.4.sp
            )
            Surface(
                onClick = onOpenMenu,
                color = Color(0xFF141B24),
                border = BorderStroke(1.dp, Color(0xFF7FA6BD)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .padding(top = 18.dp)
                    .height(48.dp)
                    .testTag("n5_week_later_menu_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "MENÚ",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFEAF2F8),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
