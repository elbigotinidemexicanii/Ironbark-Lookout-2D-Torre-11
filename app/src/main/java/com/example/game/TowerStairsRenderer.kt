package com.example.game

import kotlin.math.PI
import kotlin.math.roundToInt

/**
 * Walkable night wooden zig-zag staircase scene ascending toward the Tower 11 cabin door.
 */
object TowerStairsRenderer {
    val STAIRS_FLOOR = PixelRect(126f, 44f, 228f, 204f)

    // Side guardrails shaping a vertical zig-zag ascent up to the cabin landing
    val stairsColliders = listOf(
        PixelRect(126f, 166f, 128f, 10f), // bottom flight rail blocking straight jump up
        PixelRect(226f, 104f, 128f, 10f)  // upper flight rail guiding Jack left-to-right to door
    )

    val stairsInteractables = listOf(
        Interactable(
            id = InteractableId.STAIRS_TOP_DOOR,
            label = "Entrar Torre 11",
            kind = ActionKind.DOOR,
            zone = PixelRect(216f, 44f, 52f, 28f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.STAIRS_LOOK_SKY,
            label = "Observar cielo",
            kind = ActionKind.EYE,
            zone = PixelRect(136f, 48f, 46f, 34f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.STAIRS_PEE_EDGE,
            label = "Orinar desde arriba",
            kind = ActionKind.WATER,
            zone = PixelRect(306f, 48f, 44f, 42f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.STAIRS_DOWN_BASE,
            label = "Bajar a la base",
            kind = ActionKind.STAIRS,
            zone = PixelRect(148f, 224f, 92f, 24f),
            promptOffsetY = -10f
        )
    )

    fun render(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        val w = buf.width
        val h = buf.height
        val weather = resolveSkyWeather(state)
        val isDay = weather == SkyWeather.DAY_CLEAR
        val isDusk834 = weather == SkyWeather.DUSK_CLOUDY
        val isCloudyNight = weather == SkyWeather.NIGHT_CLOUDY
        when (weather) {
            SkyWeather.DUSK_CLOUDY -> {
                // 8:34 PM deep twilight indigo-violet-rose dusk sky
                for (y in 0 until h) {
                    val t = y.toFloat() / h
                    val r = (18 + t * t * 116).toInt().coerceIn(0, 255)
                    val g = (20 + t * 52 + t * t * 18).toInt().coerceIn(0, 255)
                    val b = (56 + (1f - kotlin.math.abs(t - 0.55f) * 1.4f).coerceAtLeast(0f) * 58).toInt().coerceIn(0, 255)
                    val col = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                    val row = y * w
                    for (x in 0 until w) buf.pixels[row + x] = col
                }
                buf.blendRect(0, h - 78, w, 40, 0xFFB86B4E.toInt(), 62)
                buf.blendRect(0, h - 46, w, 26, 0xFFD98F5B.toInt(), 42)
                for (i in 0..38) {
                    val sx = (i * 73 + 19) % w
                    val sy = (i * 41 + 9) % (h / 2)
                    val twinkle = 120 + (kotlin.math.sin(timeSec * 2.2f + i * 1.7f) * 95f).toInt()
                    buf.blendRect(sx, sy, 1, 1, 0xFFF4ECFF.toInt(), twinkle.coerceIn(40, 240))
                    if (i % 7 == 0) {
                        buf.blendRect(sx + 1, sy, 1, 1, 0xFFD9E6FF.toInt(), (twinkle * 0.5f).toInt())
                    }
                }
                for (c in 0..3) {
                    val cx = (((timeSec * 5f + c * 145f) % (w + 110)) - 55f).toInt()
                    val cy = 36 + c * 22
                    buf.blendRect(cx, cy, 74, 8, 0xFF3E355C.toInt(), 90)
                    buf.blendRect(cx + 14, cy - 5, 42, 6, 0xFF5D466E.toInt(), 75)
                }
                for (i in 0..16) {
                    core.drawPineSilhouettePublic(i * 30 + 6, h - 10, 62 + (i % 4) * 14, 0xFF151829.toInt())
                }
            }
            SkyWeather.DAY_CLEAR -> {
                for (y in 0 until h) {
                    val t = y.toFloat() / h
                    val r = (92 + t * 145).toInt().coerceIn(0, 255)
                    val g = (118 + t * 72).toInt().coerceIn(0, 255)
                    val b = (178 - t * 28).toInt().coerceIn(0, 255)
                    val col = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                    val row = y * w
                    for (x in 0 until w) buf.pixels[row + x] = col
                }
                for (i in 0..4) {
                    val bx = (((timeSec * 14f + i * 96f) % (w + 40)) - 20f).toInt()
                    val by = 32 + (i % 3) * 18 + (kotlin.math.sin(timeSec * 4.5f + i) * 3f).toInt()
                    val wing = if (kotlin.math.sin(timeSec * 9f + i * 1.4f) > 0f) -2 else 2
                    buf.blendLine(bx - 4, by + wing, bx, by, 0xFF23202A.toInt(), 220)
                    buf.blendLine(bx, by, bx + 4, by + wing, 0xFF23202A.toInt(), 220)
                }
                for (i in 0..16) {
                    core.drawPineSilhouettePublic(i * 30 + 6, h - 10, 62 + (i % 4) * 14, 0xFF2C4238.toInt())
                }
            }
            SkyWeather.NIGHT_CLOUDY -> {
                for (y in 0 until h) {
                    val t = y.toFloat() / h
                    val r = (9 + t * 12).toInt().coerceIn(0, 255)
                    val g = (14 + t * 15).toInt().coerceIn(0, 255)
                    val b = (26 + t * 18).toInt().coerceIn(0, 255)
                    val col = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                    val row = y * w
                    for (x in 0 until w) buf.pixels[row + x] = col
                }
                for (c in 0..4) {
                    val cx = (((timeSec * 6f + c * 120f) % (w + 120)) - 60f).toInt()
                    val cy = 22 + (c % 3) * 26
                    buf.blendRect(cx, cy, 86, 12, 0xFF242E3D.toInt(), 125)
                    buf.blendRect(cx + 16, cy - 6, 54, 8, 0xFF2F3C4F.toInt(), 110)
                }
                for (i in 0..16) {
                    core.drawPineSilhouettePublic(i * 30 + 6, h - 10, 62 + (i % 4) * 14, 0xFF04080C.toInt())
                }
            }
            SkyWeather.NIGHT_CLEAR -> {
                for (y in 0 until h) {
                    val t = y.toFloat() / h
                    val r = (5 + t * 12).toInt().coerceIn(0, 255)
                    val g = (10 + t * 16).toInt().coerceIn(0, 255)
                    val b = (22 + t * 24).toInt().coerceIn(0, 255)
                    val col = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                    val row = y * w
                    for (x in 0 until w) buf.pixels[row + x] = col
                }
                for (i in 0..32) {
                    val sx = (i * 67 + 13) % w
                    val sy = (i * 37 + 7) % (h / 2)
                    val twinkle = 140 + (kotlin.math.sin(timeSec * 2.1f + i * 1.3f) * 90f).toInt()
                    buf.blendRect(sx, sy, 1, 1, 0xFFEAF2FF.toInt(), twinkle.coerceIn(50, 240))
                }
                // Crisp crescent moon in clear night sky
                buf.fillRect(364, 24, 14, 14, 0xFFF5E8C8.toInt())
                buf.fillRect(368, 22, 12, 13, 0xFF08101E.toInt())
                for (i in 0..16) {
                    core.drawPineSilhouettePublic(i * 30 + 6, h - 10, 62 + (i % 4) * 14, 0xFF04080C.toInt())
                }
            }
        }

        // Tall timber structural columns on left and right of staircase shaft
        buf.fillRect(114, 24, 14, 232, 0xFF281A12.toInt())
        buf.fillRect(352, 24, 14, 232, 0xFF281A12.toInt())
        buf.rectBorder(114, 24, 14, 232, 0xFF120B07.toInt())
        buf.rectBorder(352, 24, 14, 232, 0xFF120B07.toInt())

        // Dark diagonal steel/timber X-braces behind stairs
        buf.blendLine(128, 60, 352, 160, 0xFF1F1612.toInt(), 255)
        buf.blendLine(352, 60, 128, 160, 0xFF1F1612.toInt(), 255)
        buf.blendLine(128, 160, 352, 246, 0xFF1F1612.toInt(), 255)
        buf.blendLine(352, 160, 128, 246, 0xFF1F1612.toInt(), 255)

        // Bottom base deck landing (where Jack starts)
        drawWoodDeck(buf, 128, 176, 224, 72)
        // Middle landing (right side connecting lower and upper flights)
        drawWoodDeck(buf, 254, 114, 98, 62)
        // Left turn corridor — extended to y=104 so NO gap ever appears between it and the top porch!
        drawWoodDeck(buf, 128, 104, 126, 62)
        // Top cabin porch landing right in front of the Tower 11 trapdoor/door
        drawWoodDeck(buf, 128, 44, 224, 60)

        // Visible stepped treads along the ascent paths
        for (x in 258..342 step 12) {
            buf.fillRect(x, 116, 2, 58, 0xFF2B1B11.toInt())
        }
        for (x in 134..216 step 12) {
            buf.fillRect(x, 48, 2, 64, 0xFF2B1B11.toInt())
        }

        // Physical guardrails matching the colliders
        buf.fillRect(126, 166, 128, 10, 0xFF3E291C.toInt())
        buf.rectBorder(126, 166, 128, 10, 0xFF1A110A.toInt())
        buf.fillRect(226, 104, 128, 10, 0xFF3E291C.toInt())
        buf.rectBorder(226, 104, 128, 10, 0xFF1A110A.toInt())

        // Tower 11 cabin south wall & entrance door at top center
        buf.fillRect(128, 8, 224, 38, 0xFF332218.toInt())
        val winColor = if (state.progress.lightsOn && !state.prologue.n5PowerOutageActive) {
            0xFFD9A24C.toInt()
        } else {
            0xFF162230.toInt()
        }
        buf.fillRect(138, 14, 72, 16, winColor)
        buf.fillRect(270, 14, 72, 16, winColor)
        buf.rectBorder(138, 14, 72, 16, 0xFF211610.toInt())
        buf.rectBorder(270, 14, 72, 16, 0xFF211610.toInt())
        // Cabin entry door (slightly ajar inviting Jack inside)
        buf.fillRect(226, 12, 32, 34, 0xFF121820.toInt())
        buf.fillRect(226, 12, 22, 34, 0xFF4F3421.toInt())
        buf.rectBorder(226, 12, 32, 34, 0xFF1E120A.toInt())
        buf.fillRect(243, 28, 3, 2, 0xFFE6BA53.toInt())

        // Subtle directional step arrows (chalk/worn marks) guiding player UP
        buf.fillRect(298, 186, 6, 2, 0xFFC59B52.toInt())
        buf.fillRect(300, 184, 2, 2, 0xFFC59B52.toInt())
        buf.fillRect(172, 134, 2, 6, 0xFFC59B52.toInt())
        buf.fillRect(170, 136, 2, 2, 0xFFC59B52.toInt())

        // Jack Nelson climbing the stairs carrying his suitcase!
        core.drawDroppedItemsPublic(state)
        core.drawJackSpritePublic(
            x = state.playerX.roundToInt(),
            y = state.playerY.roundToInt(),
            facing = state.facing,
            isMoving = state.isMoving,
            isStealth = state.isStealth,
            flashlightOn = state.flashlightOn,
            timeSec = timeSec,
            holdingBearSpray = false,
            sprayMistTimer = state.sprayMistTimer,
            hasFlashlightInLeftHand = state.prologue.hasFlashlight && state.droppedItems.none { it.itemId == "flashlight" },
            equippedRightItemId = if (state.holdingFirewood) "firewood" else state.equippedItemId?.takeIf { it != "flashlight" && it != "firewood" }
        )
        if (state.carryingSuitcase) {
            TrailAndBillyRenderer.drawSuitcaseInHand(
                buf,
                state.playerX.roundToInt(),
                state.playerY.roundToInt(),
                state.facing
            )
        }

        if (state.holdingCoffeeMug) {
            val mx = state.playerX.roundToInt() + if (state.facing == Direction.LEFT) -7 else 5
            val my = state.playerY.roundToInt() - 12
            buf.fillRect(mx, my, 5, 5, 0xFFEAE1CF.toInt())
            buf.fillRect(mx + 1, my + 1, 3, 2, 0xFF5C311B.toInt())
            buf.rectBorder(mx, my, 5, 5, 0xFF3A2517.toInt())
        }

        // Horned cultist silhouette staring down the balcony during the finale chase
        if (state.cultistVisible) {
            TrailAndBillyRenderer.drawHornedCultistSprite(
                buf = buf,
                x = state.cultistX.roundToInt(),
                y = state.cultistY.roundToInt(),
                timeSec = timeSec,
                facingRight = state.playerX > state.cultistX,
                running = state.prologue.nightShiftStage == NightShiftStage.FIN_STAIRS_CHASE && state.cultistAlertTimer <= 0f
            )
        }

        // Interaction marker above nearby target
        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                core.drawInteractMarkerPublic(
                    target.zone.centerX.roundToInt(),
                    (target.zone.centerY + target.promptOffsetY).roundToInt()
                )
            }
        }

        val hasFlashlight = state.flashlightOn && state.droppedItems.none { it.itemId == "flashlight" }
        if (isDay) {
            buf.applyTintMultiply(1.0f, 0.98f, 0.93f)
            if (hasFlashlight) {
                val dirAngle = when (state.facing) {
                    Direction.RIGHT -> 0f
                    Direction.DOWN -> (PI / 2.0).toFloat()
                    Direction.LEFT -> PI.toFloat()
                    Direction.UP -> (-PI / 2.0).toFloat()
                }
                buf.addFlashlightCone(state.playerX, state.playerY - 12f, dirAngle, 144f, 0.46f, 0.58f)
            }
        } else {
            if (isDusk834) {
                buf.applyTintMultiply(0.60f, 0.58f, 0.78f)
            } else {
                buf.applyTintMultiply(0.32f, 0.39f, 0.58f)
            }
            if (!state.prologue.n5PowerOutageActive) {
                buf.addGlowCircle(242, 46, 36, 175, 128, 70, 0.30f)
            }
            if (hasFlashlight) {
                val dirAngle = when (state.facing) {
                    Direction.RIGHT -> 0f
                    Direction.DOWN -> (PI / 2.0).toFloat()
                    Direction.LEFT -> PI.toFloat()
                    Direction.UP -> (-PI / 2.0).toFloat()
                }
                buf.addFlashlightCone(
                    ox = state.playerX,
                    oy = state.playerY - 12f,
                    dirAngle = dirAngle,
                    range = 152f,
                    halfSpreadRad = 0.48f,
                    strength = 1.0f
                )
            }
            if (isCloudyNight) {
                core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
            }
        }
    }

    private fun drawWoodDeck(buf: PixelBuffer, x: Int, y: Int, w: Int, h: Int) {
        buf.fillRect(x, y, w, h, 0xFF5E3F29.toInt())
        for (py in y until (y + h) step 7) {
            buf.fillRect(x, py, w, 1, 0xFF3A2517.toInt())
        }
        buf.rectBorder(x, y, w, h, 0xFF21140C.toInt())
    }
}
