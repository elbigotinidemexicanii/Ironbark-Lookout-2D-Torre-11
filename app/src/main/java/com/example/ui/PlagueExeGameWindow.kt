package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private data class PlagueZombie(
    val id: Int,
    var x: Float, // 0f..1f across arena width
    val lane: Int, // 0..2
    var hp: Int,
    val maxHp: Int,
    val speed: Float,
    var hitFlash: Float = 0f
)

private data class PlagueShot(
    var x: Float,
    val lane: Int
)

private data class PlaguePuff(
    val x: Float,
    val yLane: Int,
    var life: Float
)

/**
 * Retro arcade zombie-fighting game inside Rainbow 98 (`plague.exe`).
 * Players move across 3 forest lanes, fire energy/baton blasts, or tap zombies directly
 * to clear waves until they exit back to the cabin (finishing the microwave wait).
 */
@Composable
fun PlagueExeGameWindow(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playerLane by remember { mutableIntStateOf(1) }
    var hp by remember { mutableIntStateOf(5) }
    var score by remember { mutableIntStateOf(0) }
    var kills by remember { mutableIntStateOf(0) }
    var wave by remember { mutableIntStateOf(1) }
    var gameOver by remember { mutableStateOf(false) }
    var fireCooldown by remember { mutableFloatStateOf(0f) }
    var damageFlash by remember { mutableFloatStateOf(0f) }
    var animTick by remember { mutableFloatStateOf(0f) }
    var nextId by remember { mutableIntStateOf(1) }
    var spawnAccum by remember { mutableFloatStateOf(0.8f) }

    val zombies = remember { mutableStateListOf<PlagueZombie>() }
    val shots = remember { mutableStateListOf<PlagueShot>() }
    val puffs = remember { mutableStateListOf<PlaguePuff>() }

    fun resetGame() {
        playerLane = 1
        hp = 5
        score = 0
        kills = 0
        wave = 1
        gameOver = false
        fireCooldown = 0f
        damageFlash = 0f
        spawnAccum = 0.6f
        zombies.clear()
        shots.clear()
        puffs.clear()
    }

    fun fireShot() {
        if (gameOver || fireCooldown > 0f) return
        shots.add(PlagueShot(x = 0.16f, lane = playerLane))
        fireCooldown = 0.24f
    }

    LaunchedEffect(gameOver) {
        while (!gameOver) {
            delay(40L)
            val dt = 0.04f
            animTick += dt
            fireCooldown = (fireCooldown - dt).coerceAtLeast(0f)
            damageFlash = (damageFlash - dt * 3f).coerceAtLeast(0f)

            // Spawn retro zombies scaling smoothly with wave
            spawnAccum -= dt
            if (spawnAccum <= 0f) {
                val lane = Random.nextInt(3)
                val tough = wave >= 2 && Random.nextFloat() < 0.35f
                val baseSpeed = 0.068f + (wave - 1) * 0.011f + Random.nextFloat() * 0.025f
                zombies.add(
                    PlagueZombie(
                        id = nextId++,
                        x = 1.02f,
                        lane = lane,
                        hp = if (tough) 2 else 1,
                        maxHp = if (tough) 2 else 1,
                        speed = baseSpeed.coerceAtMost(0.16f)
                    )
                )
                spawnAccum = (1.55f - wave * 0.11f).coerceAtLeast(0.65f)
            }

            // Advance shots
            val shotRemove = mutableListOf<PlagueShot>()
            for (s in shots) {
                s.x += 0.92f * dt
                if (s.x > 1.04f) {
                    shotRemove.add(s)
                    continue
                }
                val hit = zombies.firstOrNull { z -> z.lane == s.lane && abs(z.x - s.x) < 0.065f }
                if (hit != null) {
                    shotRemove.add(s)
                    hit.hp -= 1
                    hit.hitFlash = 0.18f
                    if (hit.hp <= 0) {
                        zombies.remove(hit)
                        puffs.add(PlaguePuff(hit.x, hit.lane, 0.36f))
                        kills += 1
                        score += if (hit.maxHp > 1) 25 else 10
                        wave = (1 + kills / 6).coerceAtMost(9)
                    }
                }
            }
            shots.removeAll(shotRemove)

            // Advance zombies toward survivor
            val reached = mutableListOf<PlagueZombie>()
            for (z in zombies) {
                z.x -= z.speed * dt
                z.hitFlash = (z.hitFlash - dt).coerceAtLeast(0f)
                if (z.x <= 0.13f) {
                    reached.add(z)
                }
            }
            if (reached.isNotEmpty()) {
                zombies.removeAll(reached)
                hp = (hp - reached.size).coerceAtLeast(0)
                damageFlash = 0.9f
                if (hp <= 0) {
                    gameOver = true
                }
            }

            // Decay retro pixel puffs
            val deadPuffs = mutableListOf<PlaguePuff>()
            for (p in puffs) {
                p.life -= dt
                if (p.life <= 0f) deadPuffs.add(p)
            }
            puffs.removeAll(deadPuffs)
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("plague_exe_window")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .background(Color(0xFF0B140E))
                .border(3.dp, Color(0xFF4BE06E))
        ) {
            // Retro OS Title bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(Color(0xFF1A3A24))
                    .border(1.dp, Color(0xFF4BE06E))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "PLAGUE.EXE — LUCHA CONTRA ZOMBIES",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF96FFB0),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(26.dp)
                        .background(Color(0xFFD66A5E))
                        .border(1.5.dp, Color.Black)
                        .clickable(onClick = onClose)
                        .padding(horizontal = 10.dp)
                        .testTag("close_plague_game_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SALIR X",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                }
            }

            // Stats Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF070E09))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val hearts = "♥".repeat(hp) + "·".repeat((5 - hp).coerceAtLeast(0))
                Text(
                    text = "HP: $hearts",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFF7A7A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "OLEADA $wave",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFE585),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "BAJAS: $kills   PTS: $score",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF8CFFAD),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            // Playable Pixel Arena (tap any zombie directly OR use lane + ATACAR buttons)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF102016))
                    .pointerInput(gameOver) {
                        detectTapGestures { offset ->
                            if (gameOver) return@detectTapGestures
                            val tapX = offset.x / size.width.coerceAtLeast(1)
                            val tapLane = ((offset.y / size.height.coerceAtLeast(1)) * 3f).toInt().coerceIn(0, 2)
                            playerLane = tapLane
                            val hit = zombies
                                .filter { it.lane == tapLane && abs(it.x - tapX) < 0.14f }
                                .minByOrNull { abs(it.x - tapX) }
                            if (hit != null) {
                                hit.hp -= 1
                                hit.hitFlash = 0.18f
                                if (hit.hp <= 0) {
                                    zombies.remove(hit)
                                    puffs.add(PlaguePuff(hit.x, hit.lane, 0.36f))
                                    kills += 1
                                    score += if (hit.maxHp > 1) 25 else 10
                                    wave = (1 + kills / 6).coerceAtMost(9)
                                }
                            } else {
                                fireShot()
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val laneH = h / 3f

                    // 3 forest dirt/grass lanes
                    for (l in 0..2) {
                        val top = l * laneH
                        drawRect(
                            color = if (l % 2 == 0) Color(0xFF142A1B) else Color(0xFF102316),
                            topLeft = Offset(0f, top),
                            size = Size(w, laneH)
                        )
                        drawLine(
                            color = Color(0xFF284D34),
                            start = Offset(0f, top),
                            end = Offset(w, top),
                            strokeWidth = 2f
                        )
                    }

                    // Faint retro defense line on the left
                    drawLine(
                        color = Color(0xFF3E784B),
                        start = Offset(w * 0.12f, 0f),
                        end = Offset(w * 0.12f, h),
                        strokeWidth = 3f
                    )

                    // Draw Survivor in current lane
                    val px = w * 0.10f
                    val py = playerLane * laneH + laneH * 0.5f
                    // Legs/boots
                    drawRect(Color(0xFF2B3E52), Offset(px - 10f, py + 6f), Size(8f, 16f))
                    drawRect(Color(0xFF2B3E52), Offset(px + 2f, py + 6f), Size(8f, 16f))
                    // Jacket torso
                    drawRect(Color(0xFFE07D3E), Offset(px - 12f, py - 14f), Size(24f, 22f))
                    // Head + visor/hat
                    drawRect(Color(0xFFEBC49C), Offset(px - 9f, py - 28f), Size(18f, 14f))
                    drawRect(Color(0xFF2A422B), Offset(px - 12f, py - 32f), Size(24f, 6f))
                    // Blaster/baton barrel
                    drawRect(Color(0xFFCFD6DC), Offset(px + 10f, py - 8f), Size(18f, 7f))
                    drawRect(Color(0xFF7BFF99), Offset(px + 24f, py - 7f), Size(6f, 5f))

                    // Draw pulse shots
                    for (s in shots) {
                        val sx = s.x * w
                        val sy = s.lane * laneH + laneH * 0.45f
                        drawRect(Color(0xFF9EFFB8), Offset(sx - 10f, sy - 4f), Size(20f, 8f))
                        drawRect(Color.White, Offset(sx - 4f, sy - 2f), Size(10f, 4f))
                    }

                    // Draw pixel zombies
                    val bob = ((animTick * 6f).roundToInt() % 2) * 3f
                    for (z in zombies) {
                        val zx = z.x * w
                        val zy = z.lane * laneH + laneH * 0.5f - bob
                        val bodyCol = when {
                            z.hitFlash > 0f -> Color.White
                            z.maxHp > 1 -> Color(0xFF47786B)
                            else -> Color(0xFF4DA65A)
                        }
                        val clothCol = if (z.hitFlash > 0f) Color.White else if (z.maxHp > 1) Color(0xFF473E54) else Color(0xFF4A4236)
                        // Outstretched arms
                        drawRect(bodyCol, Offset(zx - 22f, zy - 10f), Size(14f, 7f))
                        // Body & legs
                        drawRect(clothCol, Offset(zx - 11f, zy - 14f), Size(22f, 22f))
                        drawRect(Color(0xFF282E2B), Offset(zx - 9f, zy + 8f), Size(7f, 14f))
                        drawRect(Color(0xFF282E2B), Offset(zx + 2f, zy + 8f), Size(7f, 14f))
                        // Head + dark pixel eyes
                        drawRect(bodyCol, Offset(zx - 9f, zy - 29f), Size(18f, 15f))
                        drawRect(Color(0xFF102014), Offset(zx - 6f, zy - 23f), Size(4f, 4f))
                        // HP bar for tough zombies
                        if (z.maxHp > 1 && z.hp < z.maxHp) {
                            drawRect(Color.Black, Offset(zx - 12f, zy - 36f), Size(24f, 4f))
                            drawRect(Color(0xFFFF7A7A), Offset(zx - 11f, zy - 35f), Size(11f, 2f))
                        }
                    }

                    // Pixel pop puffs when zombie defeated
                    for (p in puffs) {
                        val pxp = p.x * w
                        val pyp = p.yLane * laneH + laneH * 0.45f
                        val spread = (0.36f - p.life) * 90f
                        val col = Color(0xFF96FFB0).copy(alpha = (p.life / 0.36f).coerceIn(0f, 1f))
                        drawRect(col, Offset(pxp - spread, pyp - spread * 0.6f), Size(8f, 8f))
                        drawRect(col, Offset(pxp + spread * 0.8f, pyp - spread * 0.5f), Size(8f, 8f))
                        drawRect(col, Offset(pxp - spread * 0.5f, pyp + spread * 0.7f), Size(8f, 8f))
                        drawRect(col, Offset(pxp + spread * 0.6f, pyp + spread * 0.5f), Size(8f, 8f))
                    }

                    // Damage flash
                    if (damageFlash > 0.01f) {
                        drawRect(Color(0xFFD93B3B).copy(alpha = damageFlash * 0.35f))
                    }
                }

                if (gameOver) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color(0xEE0B140E))
                            .border(2.dp, Color(0xFFFF7A7A))
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "GAME OVER",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFF7A7A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                        Text(
                            text = "Zombies derrotados: $kills · Puntos: $score",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFCEFAD9),
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                onClick = { resetGame() },
                                color = Color(0xFF28693B),
                                border = BorderStroke(2.dp, Color(0xFF8CFFAD)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("plague_retry_button")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                    Text("REINTENTAR", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            Surface(
                                onClick = onClose,
                                color = Color(0xFF472522),
                                border = BorderStroke(2.dp, Color(0xFFFF9A94)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("plague_exit_gameover_button")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                    Text("SALIR", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Retro Arcade Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF070E09))
                    .border(1.dp, Color(0xFF284D34))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { playerLane = (playerLane - 1).coerceAtLeast(0) },
                        color = Color(0xFF1E3826),
                        border = BorderStroke(1.5.dp, Color(0xFF6BE08A)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .size(width = 64.dp, height = 48.dp)
                            .testTag("plague_up_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("▲", color = Color(0xFF96FFB0), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = { playerLane = (playerLane + 1).coerceAtMost(2) },
                        color = Color(0xFF1E3826),
                        border = BorderStroke(1.5.dp, Color(0xFF6BE08A)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .size(width = 64.dp, height = 48.dp)
                            .testTag("plague_down_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("▼", color = Color(0xFF96FFB0), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = "Toca un zombie o usa ATACAR",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF79A886),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                )

                Surface(
                    onClick = { fireShot() },
                    color = Color(0xFF28753E),
                    border = BorderStroke(2.dp, Color(0xFFA8FFC0)),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .width(126.dp)
                        .height(48.dp)
                        .testTag("plague_attack_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "ATACAR",
                            fontFamily = FontFamily.Monospace,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
