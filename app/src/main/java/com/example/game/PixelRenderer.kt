package com.example.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure 2D pixel-perfect renderer (480x270 internal resolution) in RPG Maker / To the Moon style.
 * Renders both the playable Tower 11 cabin interior and the animated main menu lookout backdrop.
 */
class PixelRenderer {
    val buffer = PixelBuffer(CabinMap.INTERNAL_WIDTH, CabinMap.INTERNAL_HEIGHT)

    private val stars = List(34) { i ->
        val x = ((i * 73 + 17) % 468) + 6
        val y = ((i * 41 + 9) % 118) + 4
        val phase = i * 0.7f
        Triple(x, y, phase)
    }

    private val exteriorPinesBack = List(20) { i ->
        val x = i * 26 - 8
        val h = 42 + ((i * 19) % 28)
        x to h
    }

    private val exteriorPinesSide = listOf(
        Pair(26, 178), Pair(58, 198), Pair(82, 165),
        Pair(398, 170), Pair(424, 202), Pair(456, 176),
        Pair(34, 88), Pair(72, 102), Pair(406, 98), Pair(444, 86)
    )

    private val rainDrops = List(42) { i ->
        FloatArray(3) { k ->
            when (k) {
                0 -> ((i * 53) % 480).toFloat()
                1 -> ((i * 29) % 270).toFloat()
                else -> 1.6f + (i % 4) * 0.45f
            }
        }
    }

    private val dustMotes = List(16) { i ->
        Pair(134 + (i * 37) % 212, 76 + (i * 23) % 128)
    }

    private val prologueRenderer = PrologueRenderer(this)

    fun renderFrame(timeSec: Float, frameTick: Int, state: GameUiState) {
        if (state.scene == SceneId.TOWER_CABIN) {
            renderCabinFrame(timeSec, frameTick, state)
        } else {
            prologueRenderer.renderScene(timeSec, frameTick, state)
        }
    }

    fun drawPineSilhouettePublic(cx: Int, baseY: Int, height: Int, color: Int) =
        drawPineSilhouette(cx, baseY, height, color)

    fun drawJackSpritePublic(
        x: Int,
        y: Int,
        facing: Direction,
        isMoving: Boolean,
        isStealth: Boolean,
        flashlightOn: Boolean,
        timeSec: Float,
        holdingBearSpray: Boolean = false,
        sprayMistTimer: Float = 0f,
        hasFlashlightInLeftHand: Boolean = flashlightOn,
        equippedRightItemId: String? = null
    ) = drawJackSprite(
        x = x,
        y = y,
        facing = facing,
        isMoving = isMoving,
        isStealth = isStealth,
        flashlightOn = flashlightOn,
        timeSec = timeSec,
        holdingBearSpray = holdingBearSpray,
        sprayMistTimer = sprayMistTimer,
        hasFlashlightInLeftHand = hasFlashlightInLeftHand,
        equippedRightItemId = equippedRightItemId
    )

    fun drawDroppedItemsPublic(state: GameUiState) {
        val items = state.droppedItems.filter { it.scene == state.scene }
        for (item in items) {
            drawSingleDroppedItem(item)
        }
    }

    private fun drawSingleDroppedItem(item: DroppedItem) {
        val ix = item.x.roundToInt()
        val iy = item.y.roundToInt()
        buffer.blendRect(ix - 5, iy + 2, 12, 4, 0xFF0A0A0C.toInt(), 115)
        when (item.itemId) {
            "bear_spray" -> {
                buffer.fillRect(ix - 3, iy - 6, 7, 10, 0xFFD95B26.toInt())
                buffer.rectBorder(ix - 3, iy - 6, 7, 10, 0xFF2B140A.toInt())
                buffer.fillRect(ix - 2, iy - 8, 5, 3, 0xFF1F2228.toInt())
            }
            "gas_can" -> {
                buffer.fillRect(ix - 5, iy - 7, 10, 11, 0xFFC93B2E.toInt())
                buffer.rectBorder(ix - 5, iy - 7, 10, 11, 0xFF47140F.toInt())
                buffer.fillRect(ix - 3, iy - 9, 5, 3, 0xFF20242A.toInt())
            }
            "matches" -> {
                buffer.fillRect(ix - 4, iy - 3, 9, 6, 0xFFD99F38.toInt())
                buffer.rectBorder(ix - 4, iy - 3, 9, 6, 0xFF4A2E11.toInt())
                buffer.fillRect(ix - 3, iy - 1, 7, 2, 0xFFB83A2E.toInt())
            }
            "compass" -> {
                buffer.fillRect(ix - 4, iy - 4, 8, 8, 0xFFD9AE55.toInt())
                buffer.rectBorder(ix - 4, iy - 4, 8, 8, 0xFF3E2D12.toInt())
                buffer.fillRect(ix - 2, iy - 2, 4, 4, 0xFFF2ECE0.toInt())
            }
            "binoculars" -> {
                buffer.fillRect(ix - 5, iy - 3, 4, 6, 0xFF2B3038.toInt())
                buffer.fillRect(ix + 1, iy - 3, 4, 6, 0xFF2B3038.toInt())
                buffer.fillRect(ix - 1, iy - 2, 2, 3, 0xFF4F5763.toInt())
            }
            "wind_meter" -> {
                buffer.fillRect(ix - 3, iy - 6, 7, 10, 0xFF98A0AB.toInt())
                buffer.rectBorder(ix - 3, iy - 6, 7, 10, 0xFF333840.toInt())
                buffer.fillRect(ix - 2, iy - 4, 5, 3, 0xFF68E86A.toInt())
            }
            "camp_pot" -> {
                buffer.fillRect(ix - 5, iy - 4, 10, 8, 0xFF8C96A2.toInt())
                buffer.rectBorder(ix - 5, iy - 4, 10, 8, 0xFF24282E.toInt())
            }
            "firewood" -> {
                buffer.fillRect(ix - 5, iy - 3, 10, 6, 0xFF7D502E.toInt())
                buffer.rectBorder(ix - 5, iy - 3, 10, 6, 0xFF2B1C12.toInt())
            }
            "flashlight" -> {
                buffer.fillRect(ix - 5, iy - 2, 7, 4, 0xFF282E36.toInt())
                buffer.rectBorder(ix - 5, iy - 2, 7, 4, 0xFF101318.toInt())
                buffer.fillRect(ix + 2, iy - 3, 3, 6, 0xFF6A7480.toInt())
                buffer.fillRect(ix + 4, iy - 2, 1, 4, 0xFFF5E699.toInt())
            }
            else -> {
                buffer.fillRect(ix - 4, iy - 4, 8, 8, 0xFFE6BA53.toInt())
                buffer.rectBorder(ix - 4, iy - 4, 8, 8, 0xFF3A2517.toInt())
            }
        }
    }

    fun drawEmotionBubblePublic(cx: Int, topY: Int, emotion: Emotion, timeSec: Float) =
        drawEmotionBubble(cx, topY, emotion, timeSec)

    fun drawInteractMarkerPublic(cx: Int, cy: Int) = drawInteractMarker(cx, cy)

    fun drawExteriorRainPublic(timeSec: Float, onlyOutsideCabin: Boolean) =
        drawExteriorRain(timeSec, onlyOutsideCabin)

    fun renderCabinFrame(
        timeSec: Float,
        frameTick: Int,
        state: GameUiState
    ) {
        val skyWeather = resolveSkyWeather(state)
        val isDay2 = skyWeather == SkyWeather.DAY_CLEAR
        val night = skyWeather == SkyWeather.NIGHT_CLEAR || skyWeather == SkyWeather.NIGHT_CLOUDY
        drawExteriorForest(timeSec, night, isDay2, skyWeather)
        drawBalconyRim()
        drawCabinWallsAndWindows(night, isDay2)
        drawNight3OutsideShadows(timeSec, state)
        drawCabinFloorAndRug()
        drawSouthDoorAndSwitch(state.progress.lightsOn, state.prologue.doorClosed)

        // Depth-sorted props & Jack Nelson (sorted by feet/bottom Y)
        val drawList = mutableListOf<Pair<Float, () -> Unit>>()
        drawList.add(CabinMap.DESK_RECT.bottom to { drawDeskWithEquipment(timeSec, state.progress, state.prologue) })
        drawList.add(CabinMap.MAP_TABLE_RECT.bottom to { drawMapTable(state.progress.mapChecked || state.prologue.sawRulesPassword) })
        drawList.add(CabinMap.BED_RECT.bottom to { drawBed(state.lyingInBed) })
        drawList.add(CabinMap.CLOSET_RECT.bottom to { drawCloset() })
        drawList.add(CabinMap.STOVE_RECT.bottom to { drawStove(timeSec, state.progress.stoveLit, state.prologue) })
        drawList.add(CabinMap.KITCHEN_STOVE_RECT.bottom to { drawKitchenStoveWithOven(timeSec, state.prologue) })
        drawList.add(CabinMap.COUNTER_RECT.bottom to { drawCoffeeCounter(timeSec, state.progress.coffeeBrewed, state.prologue.day2MugPlaced, state.prologue, state.microwaveTimer) })
        drawList.add(CabinMap.FRIDGE_RECT.bottom to { drawFridge(timeSec, state.prologue) })
        drawList.add(CabinMap.SINK_RECT.bottom to { drawCabinSink(timeSec, state.prologue) })
        drawList.add(CabinMap.STOOL_RECT.bottom to { drawStool() })
        if (state.prologue.suitcaseDropped) {
            drawList.add(148f to { drawDroppedSuitcase(172, 142) })
        }
        drawCabinNightShiftProps(timeSec, state.prologue, state.droppedItems, drawList)
        for (dropped in state.droppedItems) {
            if (dropped.scene == state.scene) {
                drawList.add(dropped.y to { drawSingleDroppedItem(dropped) })
            }
        }
        val flashlightInLeftHand = (state.prologue.hasFlashlight || state.scene == SceneId.TOWER_CABIN) &&
            state.droppedItems.none { it.itemId == "flashlight" }
        val rightHandItem = if (state.holdingFirewood) "firewood" else state.equippedItemId?.takeIf { it != "flashlight" && it != "firewood" }
        if (!state.lyingInBed) {
            val jx = if (state.sittingAtDesk) 191 else state.playerX.roundToInt()
            val jy = if (state.sittingAtDesk) 104 else state.playerY.roundToInt()
            val jFacing = if (state.sittingAtDesk) Direction.UP else state.facing
            drawList.add(jy.toFloat() to {
                drawJackSprite(
                    x = jx,
                    y = jy,
                    facing = jFacing,
                    isMoving = if (state.sittingAtDesk) false else state.isMoving,
                    isStealth = if (state.sittingAtDesk) false else state.isStealth,
                    flashlightOn = if (state.sittingAtDesk) false else state.flashlightOn,
                    timeSec = timeSec,
                    holdingBearSpray = false,
                    sprayMistTimer = state.sprayMistTimer,
                    hasFlashlightInLeftHand = if (state.sittingAtDesk) false else flashlightInLeftHand,
                    equippedRightItemId = if (state.sittingAtDesk) null else rightHandItem
                )
                if (state.carryingSuitcase && !state.prologue.suitcaseDropped) {
                    TrailAndBillyRenderer.drawSuitcaseInHand(buffer, jx, jy, jFacing)
                }
                if (state.holdingCoffeeMug) {
                    val mx = jx + if (jFacing == Direction.LEFT) -7 else 5
                    val my = jy - 12
                    buffer.fillRect(mx, my, 5, 5, 0xFFEAE1CF.toInt())
                    buffer.fillRect(mx + 1, my + 1, 3, 2, 0xFF5C311B.toInt())
                    buffer.rectBorder(mx, my, 5, 5, 0xFF3A2517.toInt())
                }
                if (state.holdingSupplyBox) {
                    val bx = jx - 6
                    val by = jy - 13
                    buffer.fillRect(bx, by, 12, 8, 0xFFB08452.toInt())
                    buffer.fillRect(bx, by, 12, 2, 0xFFD0A976.toInt())
                    buffer.fillRect(bx + 5, by, 2, 8, 0xFFDCC094.toInt()) // packing tape
                    buffer.rectBorder(bx, by, 12, 8, 0xFF3E2916.toInt())
                }
                if (state.holdingLasagna) {
                    val lx = jx - 5
                    val ly = jy - 12
                    buffer.fillRect(lx, ly, 10, 6, 0xFFE8E2D4.toInt()) // ceramic tray
                    buffer.fillRect(lx + 1, ly + 1, 8, 4, if (state.prologue.n3LasagnaReady) 0xFFE8BC58.toInt() else 0xFFB83E2A.toInt())
                    buffer.rectBorder(lx, ly, 10, 6, 0xFF3E2916.toInt())
                }
                if (state.holdingDirtyDish) {
                    val dx = jx - 4
                    val dy = jy - 11
                    buffer.fillRect(dx, dy, 8, 5, 0xFFE2DDD2.toInt())
                    buffer.fillRect(dx + 2, dy + 1, 4, 2, 0xFF9C4736.toInt()) // sauce smear
                    buffer.rectBorder(dx, dy, 8, 5, 0xFF3E2916.toInt())
                }
            })
        }
        if (state.prologue.n3SupplyBoxPlaced) {
            drawList.add(186f to {
                val bx = 228
                val by = 174
                buffer.fillRect(bx + 1, by + 9, 14, 3, 0x66000000.toInt())
                buffer.fillRect(bx, by, 14, 10, 0xFFA67948.toInt())
                buffer.fillRect(bx, by, 14, 3, 0xFFCFA875.toInt())
                buffer.fillRect(bx + 6, by, 2, 10, 0xFFE0C59B.toInt())
                buffer.rectBorder(bx, by, 14, 10, 0xFF3A2614.toInt())
            })
        }
        if (state.billyAtDoor) {
            drawList.add(226f to {
                val bx = 240
                val by = 224
                if (state.billyShadowTimer > 0f) {
                    // Mysterious dark shadow before resolving into Billy
                    buffer.blendRect(bx - 8, by - 24, 16, 22, 0xFF06080D.toInt(), 240)
                    buffer.blendRect(bx - 6, by - 31, 12, 8, 0xFF06080D.toInt(), 245)
                } else {
                    // Ranger / Deputy Billy standing in the open doorway
                    buffer.fillRect(bx - 6, by - 5, 4, 6, 0xFF282E36.toInt()) // boots/legs
                    buffer.fillRect(bx + 2, by - 5, 4, 6, 0xFF282E36.toInt())
                    buffer.fillRect(bx - 7, by - 16, 14, 12, 0xFF566B47.toInt()) // olive ranger uniform
                    buffer.rectBorder(bx - 7, by - 16, 14, 12, 0xFF1F261A.toInt())
                    buffer.fillRect(bx + 2, by - 13, 3, 3, 0xFFE6C15A.toInt()) // deputy badge
                    buffer.fillRect(bx - 5, by - 23, 10, 7, 0xFFD9AE84.toInt()) // head/face
                    buffer.fillRect(bx - 8, by - 25, 16, 3, 0xFF4A3624.toInt()) // ranger hat brim
                    buffer.fillRect(bx - 5, by - 29, 10, 4, 0xFF634830.toInt()) // ranger hat crown
                    if (!state.holdingSupplyBox && !state.prologue.n3SupplyBoxPlaced) {
                        // Billy holding the supply box out toward Jack
                        buffer.fillRect(bx - 6, by - 14, 12, 7, 0xFFB08452.toInt())
                        buffer.fillRect(bx - 1, by - 14, 2, 7, 0xFFDCC094.toInt())
                        buffer.rectBorder(bx - 6, by - 14, 12, 7, 0xFF3E2916.toInt())
                    }
                }
            })
        }

        drawList.sortBy { it.first }
        for (entry in drawList) entry.second()

        // Hanging warm lamp wire silhouette at top center
        drawCeilingLampShade(state.progress.lightsOn)

        // Emotion icon above Jack (!, ?, ...)
        if (state.emotion != Emotion.NONE) {
            drawEmotionBubble(
                cx = state.playerX.roundToInt(),
                topY = state.playerY.roundToInt() - (if (state.isStealth) 28 else 32),
                emotion = state.emotion,
                timeSec = timeSec
            )
        }

        // Interaction marker above nearby hotspot
        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                val mx = (target.zone.centerX + target.promptOffsetX).roundToInt()
                val my = (target.zone.centerY + target.promptOffsetY + sin(timeSec * 5f) * 1.8f).roundToInt()
                drawInteractMarker(mx, my)
            }
        }

        // Atmospheric particles
        drawDustMotes(timeSec, state.progress.lightsOn)
        if (skyWeather == SkyWeather.NIGHT_CLOUDY) {
            drawExteriorRain(timeSec, onlyOutsideCabin = true)
        }

        // Dynamic 2D lighting pass
        applyCabinLighting(timeSec, state)

        if (state.sceneFadeAlpha > 0.01f) {
            buffer.blendRect(0, 0, buffer.width, buffer.height, 0xFF070A0F.toInt(), (state.sceneFadeAlpha * 255f).toInt())
        }
        if (state.settings.vhsFilterEnabled) {
            buffer.applyVhsOverlay(frameTick)
        }
        buffer.flush()
    }

    fun renderMainMenuBackdrop(timeSec: Float, frameTick: Int, vhsEnabled: Boolean) {
        val w = buffer.width
        val h = buffer.height

        // Deep autumn twilight-to-indigo sky gradient
        for (y in 0 until h) {
            val t = y.toFloat() / h
            val r = lerpInt(12, 42, t.coerceIn(0f, 1f))
            val g = lerpInt(18, 34, t.coerceIn(0f, 1f))
            val b = lerpInt(36, 48, t.coerceIn(0f, 1f))
            val col = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            val row = y * w
            for (x in 0 until w) buffer.pixels[row + x] = col
        }
        // Subtle warm sunset band along horizon
        buffer.blendRect(0, 128, w, 34, 0xFFB86A3C.toInt(), 36)
        buffer.blendRect(0, 146, w, 26, 0xFFD98744.toInt(), 24)

        // Twinkling pixel stars
        for ((sx, sy, phase) in stars) {
            val twinkle = 0.45f + 0.55f * sin(timeSec * 2.1f + phase)
            if (twinkle > 0.35f) {
                val c = if (twinkle > 0.8f) 0xFFEAF0FA.toInt() else 0xFF8C9BB8.toInt()
                buffer.setPixel(sx, sy, c)
            }
        }

        // Crescent moon upper left
        buffer.addGlowCircle(118, 56, 38, 120, 105, 80, 0.25f)
        buffer.fillRect(110, 48, 16, 16, 0xFFEADCC2.toInt())
        buffer.fillRect(112, 46, 12, 20, 0xFFEADCC2.toInt())
        buffer.fillRect(108, 50, 20, 12, 0xFFEADCC2.toInt())
        buffer.fillRect(114, 48, 13, 14, 0xFF141D30.toInt())

        // Distant mountain silhouette
        for (x in 0 until w) {
            val ridge = 148 + (sin(x * 0.015) * 14 + cos(x * 0.04) * 6).toInt()
            for (y in ridge until h) buffer.pixels[y * w + x] = 0xFF131B26.toInt()
        }

        // Drifting mist band #1
        val mistShift1 = ((timeSec * 8f) % w).toInt()
        for (i in 0..4) {
            val mx = ((i * 130 + mistShift1) % (w + 120)) - 90
            buffer.blendRect(mx, 152 + (i % 2) * 8, 120, 18, 0xFF6B7F94.toInt(), 24)
        }

        // Midground pine ridge
        for ((px, ph) in exteriorPinesBack) {
            drawPineSilhouette(px, 198, ph, 0xFF0E161E.toInt())
        }

        // Iconic Lookout Tower 11 centered slightly right (leaves crisp space on left for menu buttons!)
        val tx = 312
        val ty = 78
        // Legs & cross bracing
        buffer.fillRect(tx - 16, ty + 48, 5, 118, 0xFF121216.toInt())
        buffer.fillRect(tx + 11, ty + 48, 5, 118, 0xFF121216.toInt())
        buffer.fillRect(tx - 16, ty + 78, 32, 3, 0xFF1A1616.toInt())
        buffer.fillRect(tx - 18, ty + 112, 36, 3, 0xFF1A1616.toInt())
        buffer.fillRect(tx - 20, ty + 146, 40, 3, 0xFF1A1616.toInt())
        buffer.blendLine(tx - 14, ty + 50, tx + 14, ty + 78, 0xFF1F1918.toInt(), 255)
        buffer.blendLine(tx + 14, ty + 50, tx - 14, ty + 78, 0xFF1F1918.toInt(), 255)
        buffer.blendLine(tx - 15, ty + 80, tx + 15, ty + 112, 0xFF1F1918.toInt(), 255)
        buffer.blendLine(tx + 15, ty + 80, tx - 15, ty + 112, 0xFF1F1918.toInt(), 255)
        // Side staircase silhouette
        buffer.blendLine(tx + 16, ty + 48, tx + 34, ty + 80, 0xFF181416.toInt(), 255)
        buffer.blendLine(tx + 34, ty + 80, tx + 16, ty + 112, 0xFF181416.toInt(), 255)

        // Balcony platform & railing
        buffer.fillRect(tx - 38, ty + 44, 76, 5, 0xFF1A1514.toInt())
        buffer.fillRect(tx - 38, ty + 35, 76, 2, 0xFF221A17.toInt())
        for (rx in (tx - 38)..(tx + 36) step 12) {
            buffer.fillRect(rx, ty + 35, 2, 10, 0xFF1B1513.toInt())
        }

        // Cabin walls & pitched roof
        buffer.fillRect(tx - 28, ty + 12, 56, 32, 0xFF2B1F19.toInt())
        buffer.fillTriangle(tx - 36, ty + 14, tx, ty - 6, tx + 36, ty + 14, 0xFF181312.toInt())
        buffer.fillRect(tx - 28, ty + 12, 56, 2, 0xFF473225.toInt())
        // Antenna / lightning rod
        buffer.fillRect(tx, ty - 19, 1, 14, 0xFF3E4A59.toInt())
        val blink = (sin(timeSec * 3.2f) > 0.35f)
        if (blink) buffer.setPixel(tx, ty - 20, 0xFFFF594A.toInt())

        // Warm glowing cabin windows (flickering gently!)
        val flicker = 0.86f + 0.14f * sin(timeSec * 7.5f) * cos(timeSec * 3.1f)
        buffer.fillRect(tx - 23, ty + 18, 20, 14, 0xFFF2A649.toInt())
        buffer.fillRect(tx + 3, ty + 18, 20, 14, 0xFFF2A649.toInt())
        buffer.fillRect(tx - 21, ty + 19, 16, 7, 0xFFFFE18A.toInt())
        buffer.fillRect(tx + 5, ty + 19, 16, 7, 0xFFFFE18A.toInt())
        // Subtle tiny ranger silhouette inside window
        buffer.fillRect(tx - 15, ty + 23, 5, 9, 0xFF5A3720.toInt())
        // Window mullions
        buffer.fillRect(tx - 13, ty + 18, 1, 14, 0xFF2B1F19.toInt())
        buffer.fillRect(tx + 13, ty + 18, 1, 14, 0xFF2B1F19.toInt())
        // Warm glow halo radiating into the misty night
        buffer.addGlowCircle(tx, ty + 25, 78, 210, 130, 55, 0.36f * flicker)

        // Foreground pines framing bottom
        for (i in 0..11) {
            val px = i * 44 - 6 + ((i * 11) % 12)
            val ph = if (px in 260..360) 44 else 72 + (i % 3) * 18
            drawPineSilhouette(px, h + 10, ph, 0xFF070C12.toInt())
        }

        // Foreground drifting mist & falling rain
        val mistShift2 = ((timeSec * 15f) % w).toInt()
        for (i in 0..4) {
            val mx = ((i * 124 + mistShift2) % (w + 150)) - 100
            buffer.blendRect(mx, 206 + (i % 2) * 16, 140, 24, 0xFF495C70.toInt(), 30)
        }
        drawExteriorRain(timeSec, onlyOutsideCabin = false)

        if (vhsEnabled) {
            buffer.applyVhsOverlay(frameTick)
        }
        buffer.flush()
    }

    private fun drawExteriorForest(
        timeSec: Float,
        night: Boolean,
        isDay2: Boolean = false,
        skyWeather: SkyWeather = if (isDay2) SkyWeather.DAY_CLEAR else if (night) SkyWeather.NIGHT_CLEAR else SkyWeather.DUSK_CLOUDY
    ) {
        val w = buffer.width
        val h = buffer.height

        val (topRgb, botRgb) = when (skyWeather) {
            SkyWeather.DAY_CLEAR -> Triple(92, 134, 188) to Triple(212, 186, 168)
            SkyWeather.DUSK_CLOUDY -> Triple(18, 20, 56) to Triple(134, 72, 92)
            SkyWeather.NIGHT_CLOUDY -> Triple(9, 14, 26) to Triple(21, 29, 44)
            SkyWeather.NIGHT_CLEAR -> Triple(5, 10, 22) to Triple(17, 26, 46)
        }
        val (topR, topG, topB) = topRgb
        val (botR, botG, botB) = botRgb

        for (y in 0 until h) {
            val t = (y.toFloat() / h).coerceIn(0f, 1f)
            val col = (0xFF shl 24) or
                (lerpInt(topR, botR, t) shl 16) or
                (lerpInt(topG, botG, t) shl 8) or
                lerpInt(topB, botB, t)
            val row = y * w
            for (x in 0 until w) buffer.pixels[row + x] = col
        }

        // Stars visible when sky is clear or dusk twilight
        if (skyWeather == SkyWeather.NIGHT_CLEAR || skyWeather == SkyWeather.DUSK_CLOUDY) {
            for ((sx, sy, phase) in stars) {
                if (sy < 110 && (sx < 112 || sx > 368 || sy < 40)) {
                    val tw = 0.5f + 0.5f * sin(timeSec * 2.2f + phase)
                    if (tw > 0.4f) buffer.setPixel(sx, sy, 0xFFC7D5EC.toInt())
                }
            }
        }
        // Drifting clouds visible when sky is dusk or cloudy night
        if (skyWeather == SkyWeather.DUSK_CLOUDY || skyWeather == SkyWeather.NIGHT_CLOUDY) {
            val cDark = if (skyWeather == SkyWeather.DUSK_CLOUDY) 0xFF3E355C.toInt() else 0xFF242E3D.toInt()
            val cLight = if (skyWeather == SkyWeather.DUSK_CLOUDY) 0xFF5D466E.toInt() else 0xFF2F3C4F.toInt()
            for (c in 0..3) {
                val cx = (((timeSec * 5f + c * 145f) % (w + 110)) - 55f).toInt()
                val cy = 24 + c * 18
                buffer.blendRect(cx, cy, 74, 8, cDark, 100)
                buffer.blendRect(cx + 14, cy - 5, 42, 6, cLight, 85)
            }
        }

        // Deep autumn valley canopy silhouettes around the tower
        val pineColorBack = if (night) 0xFF0A1118.toInt() else 0xFF152028.toInt()
        val pineColorFront = if (night) 0xFF070C12.toInt() else 0xFF1B2823.toInt()
        val sway = (sin(timeSec * 1.1f) * 1.6f).roundToInt()

        for ((px, ph) in exteriorPinesBack) {
            drawPineSilhouette(px + sway, 150, ph, pineColorBack)
        }
        for ((px, py) in exteriorPinesSide) {
            drawPineSilhouette(px + sway, py, 56, pineColorFront)
        }

        // Subtle drifting fog outside
        val fogX = ((timeSec * 10f) % 480f).toInt()
        buffer.blendRect((fogX - 80), 22, 130, 14, 0xFF6B7F94.toInt(), 22)
        buffer.blendRect(((fogX + 180) % 520) - 60, 240, 140, 18, 0xFF53697D.toInt(), 24)
    }

    private fun drawPineSilhouette(cx: Int, baseY: Int, height: Int, color: Int) {
        val tiers = 4
        for (t in 0 until tiers) {
            val ty = baseY - height + t * (height / (tiers + 1))
            val th = (height / 2) - t * 3
            val halfW = 8 + t * 5
            buffer.fillTriangle(cx, ty - 6, cx - halfW, ty + th, cx + halfW, ty + th, color)
        }
        buffer.fillRect(cx - 2, baseY - 12, 4, 14, color)
    }

    private fun drawBalconyRim() {
        val l = CabinMap.BALCONY_LEFT
        val t = CabinMap.BALCONY_TOP
        val r = CabinMap.BALCONY_RIGHT
        val b = CabinMap.BALCONY_BOTTOM

        // Balcony deck boards
        buffer.fillRect(l, t, r - l, b - t, 0xFF33241B.toInt())
        for (y in t until b step 6) {
            buffer.fillRect(l, y, r - l, 1, 0xFF231812.toInt())
        }
        // Railing outer border
        buffer.rectBorder(l, t, r - l, b - t, 0xFF573E2D.toInt())
        buffer.rectBorder(l - 1, t - 1, r - l + 2, b - t + 2, 0xFF1A120D.toInt())
        // Corner railing posts
        val postCol = 0xFF6B4C37.toInt()
        buffer.fillRect(l - 1, t - 1, 5, 5, postCol)
        buffer.fillRect(r - 4, t - 1, 5, 5, postCol)
        buffer.fillRect(l - 1, b - 4, 5, 5, postCol)
        buffer.fillRect(r - 4, b - 4, 5, 5, postCol)
    }

    private fun drawCabinWallsAndWindows(night: Boolean, isDay2: Boolean = false) {
        val cl = CabinMap.CABIN_LEFT
        val ct = CabinMap.CABIN_TOP
        val cr = CabinMap.CABIN_RIGHT
        val cb = CabinMap.CABIN_BOTTOM
        val woodDark = 0xFF3A261A.toInt()
        val woodMid = 0xFF5E3E29.toInt()
        val woodTrim = 0xFF7D563B.toInt()
        val glassCol = when {
            isDay2 -> 0xFF7CB2DE.toInt()
            night -> 0xFF16283A.toInt()
            else -> 0xFF2C4558.toInt()
        }

        // North wall (top panoramic windows + wood wainscot)
        buffer.fillRect(cl - 4, ct - 4, (cr - cl) + 8, 24, woodDark)
        buffer.fillRect(cl, ct, cr - cl, 10, glassCol)
        // Subtle twilight horizon inside glass
        buffer.blendRect(cl, ct + 5, cr - cl, 5, if (night) 0xFF101C28.toInt() else 0xFF78513E.toInt(), 90)
        // Glass highlights
        for (wx in (cl + 8) until cr step 32) {
            buffer.blendLine(wx, ct + 1, wx + 6, ct + 8, 0xFFA4C6E0.toInt(), 55)
            buffer.fillRect(wx - 8, ct - 1, 3, 12, woodMid) // window mullion
        }
        // Wainscoting below north window
        buffer.fillRect(cl, ct + 10, cr - cl, 10, woodMid)
        buffer.fillRect(cl, ct + 10, cr - cl, 1, woodTrim)
        buffer.fillRect(cl, ct + 18, cr - cl, 2, woodDark)
        for (wx in cl until cr step 16) {
            buffer.fillRect(wx, ct + 11, 1, 7, 0xFF472E1E.toInt())
        }

        // West panoramic wall
        buffer.fillRect(cl - 4, ct, 10, cb - ct, woodDark)
        buffer.fillRect(cl - 2, ct + 20, 6, cb - ct - 42, glassCol)
        for (wy in (ct + 46) until (cb - 24) step 30) {
            buffer.fillRect(cl - 3, wy, 8, 3, woodMid)
        }
        buffer.fillRect(cl + 5, ct + 18, 1, cb - ct - 18, woodTrim)

        // East panoramic wall
        buffer.fillRect(cr - 6, ct, 10, cb - ct, woodDark)
        buffer.fillRect(cr - 4, ct + 20, 6, cb - ct - 42, glassCol)
        for (wy in (ct + 46) until (cb - 24) step 30) {
            buffer.fillRect(cr - 5, wy, 8, 3, woodMid)
        }
        buffer.fillRect(cr - 6, ct + 18, 1, cb - ct - 18, woodTrim)

        // South wall (lower rim framing doorway)
        buffer.fillRect(cl - 4, cb - 6, cr - cl + 8, 12, woodDark)
        buffer.fillRect(cl, cb - 5, 104, 5, woodMid)
        buffer.fillRect(cr - 104, cb - 5, 104, 5, woodMid)
        buffer.fillRect(cl, cb - 2, 104, 3, glassCol)
        buffer.fillRect(cr - 104, cb - 2, 104, 3, glassCol)
        buffer.fillRect(cl, cb - 6, 104, 1, woodTrim)
        buffer.fillRect(cr - 104, cb - 6, 104, 1, woodTrim)
    }

    private fun drawNight3OutsideShadows(timeSec: Float, state: GameUiState) {
        val cl = CabinMap.CABIN_LEFT
        val ct = CabinMap.CABIN_TOP
        val cr = CabinMap.CABIN_RIGHT

        // Brief shadow zipping past outside the north window (~1.0s)
        if (state.windowShadowTimer > 0f) {
            val frac = (1f - (state.windowShadowTimer / 1.0f)).coerceIn(0f, 1f)
            val sx = (cl - 20 + frac * ((cr - cl) + 40)).roundToInt()
            val sy = ct - 22
            buffer.blendRect(sx - 9, sy + 8, 18, 24, 0xFF030407.toInt(), 215)
            buffer.blendRect(sx - 6, sy + 1, 12, 9, 0xFF030407.toInt(), 225)
            // Brief blurred streak inside north glass
            if (sx in cl..cr) {
                buffer.blendRect(sx - 8, ct + 1, 16, 9, 0xFF020306.toInt(), 185)
            }
        }

        // Standing tall silhouette WITH HORNS staring in through the north panoramic window
        if (state.hornedShadowVisible) {
            val cx = (cl + cr) / 2 + 28
            val headY = ct - 18
            val sway = (sin(timeSec * 1.4f) * 1.0f).roundToInt()
            val sx = cx + sway
            val dark = 0xFF030407.toInt()
            // Subtle cold backlight aura so the horned silhouette reads vividly against the night forest
            buffer.blendRect(sx - 18, headY - 12, 36, 40, 0xFF283A52.toInt(), 75)
            // Shoulders & torso rising just behind the north cabin wall & visible across glass
            buffer.fillRect(sx - 9, headY + 10, 18, 18, dark)
            buffer.fillRect(sx - 6, headY + 2, 12, 9, dark)
            // Two unmistakable curved horns flaring up into the night
            buffer.blendLine(sx - 4, headY + 2, sx - 10, headY - 5, dark, 255)
            buffer.blendLine(sx - 10, headY - 5, sx - 14, headY - 11, dark, 255)
            buffer.blendLine(sx - 5, headY + 2, sx - 11, headY - 6, dark, 255)
            buffer.blendLine(sx + 4, headY + 2, sx + 10, headY - 5, dark, 255)
            buffer.blendLine(sx + 10, headY - 5, sx + 14, headY - 11, dark, 255)
            buffer.blendLine(sx + 5, headY + 2, sx + 11, headY - 6, dark, 255)
            // Faint reflection right inside the north window glass
            buffer.blendRect(sx - 9, ct, 18, 10, 0xFF020306.toInt(), 195)
            // Pinpoint pale staring eyes
            val blink = if ((timeSec * 0.7f) % 4f < 0.08f) 40 else 200
            buffer.blendRect(sx - 3, headY + 6, 1, 1, 0xFFD9C7A3.toInt(), blink)
            buffer.blendRect(sx + 2, headY + 6, 1, 1, 0xFFD9C7A3.toInt(), blink)
        }
    }

    private fun drawCabinFloorAndRug() {
        val fl = CabinMap.FLOOR_LEFT.toInt()
        val ft = CabinMap.FLOOR_TOP.toInt()
        val fr = CabinMap.FLOOR_RIGHT.toInt()
        val fb = CabinMap.FLOOR_BOTTOM.toInt()

        val tones = intArrayOf(
            0xFF7B5438.toInt(),
            0xFF734D32.toInt(),
            0xFF82593C.toInt(),
            0xFF6E482E.toInt()
        )
        // Cedar plank rows (8px high planks)
        var rowIdx = 0
        for (y in ft until fb step 8) {
            val h = minOf(8, fb - y)
            val baseCol = tones[rowIdx % tones.size]
            buffer.fillRect(fl, y, fr - fl, h, baseCol)
            // Plank seam line
            buffer.fillRect(fl, y + h - 1, fr - fl, 1, 0xFF4F3421.toInt())
            // Vertical butt joints staggered
            val offset = (rowIdx * 23) % 44
            for (x in (fl + offset) until fr step 44) {
                buffer.fillRect(x, y, 1, h, 0xFF563924.toInt())
                buffer.setPixel(x + 2, y + 2, 0xFF3E291A.toInt())
                buffer.setPixel(x + 2, y + h - 3, 0xFF3E291A.toInt())
            }
            rowIdx++
        }

        // Soft interior wall shadow
        buffer.blendRect(fl, ft, fr - fl, 5, 0xFF1A100A.toInt(), 90)
        buffer.blendRect(fl, ft, 4, fb - ft, 0xFF1A100A.toInt(), 65)
        buffer.blendRect(fr - 4, ft, 4, fb - ft, 0xFF1A100A.toInt(), 65)

        // Cozy autumn woven rug in the center
        val rx = CabinMap.RUG_RECT.x.toInt()
        val ry = CabinMap.RUG_RECT.y.toInt()
        val rw = CabinMap.RUG_RECT.w.toInt()
        val rh = CabinMap.RUG_RECT.h.toInt()
        buffer.fillRect(rx, ry, rw, rh, 0xFF6A2F2A.toInt())
        buffer.rectBorder(rx, ry, rw, rh, 0xFF3D1917.toInt())
        buffer.rectBorder(rx + 3, ry + 3, rw - 6, rh - 6, 0xFFC59656.toInt())
        buffer.fillRect(rx + 8, ry + 8, rw - 16, rh - 16, 0xFF7B3831.toInt())
        // Inner woven diamond pattern
        val dcx = rx + rw / 2
        val dcy = ry + rh / 2
        buffer.fillTriangle(dcx, dcy - 8, dcx - 14, dcy, dcx + 14, dcy, 0xFFB8884B.toInt())
        buffer.fillTriangle(dcx, dcy + 8, dcx - 14, dcy, dcx + 14, dcy, 0xFFB8884B.toInt())
        buffer.fillTriangle(dcx, dcy - 4, dcx - 7, dcy, dcx + 7, dcy, 0xFF566B4C.toInt())
        buffer.fillTriangle(dcx, dcy + 4, dcx - 7, dcy, dcx + 7, dcy, 0xFF566B4C.toInt())
        // Rug fringe
        for (fx in (rx + 2) until (rx + rw - 2) step 4) {
            buffer.fillRect(fx, ry - 2, 2, 2, 0xFFC5A882.toInt())
            buffer.fillRect(fx, ry + rh, 2, 2, 0xFFC5A882.toInt())
        }
    }

    private fun drawSouthDoorAndSwitch(lightsOn: Boolean, doorClosed: Boolean) {
        val d = CabinMap.DOOR_RECT
        val dx = d.x.toInt()
        val dy = d.y.toInt()
        // Doormat
        buffer.fillRect(dx + 2, dy - 7, 28, 8, 0xFF524432.toInt())
        buffer.rectBorder(dx + 2, dy - 7, 28, 8, 0xFF33291E.toInt())
        // Doorway wooden frame (shows dark open gap when not yet closed!)
        if (doorClosed) {
            buffer.fillRect(dx, dy, d.w.toInt(), 11, 0xFF472F1F.toInt())
            buffer.rectBorder(dx, dy, d.w.toInt(), 11, 0xFF21140C.toInt())
            buffer.fillRect(dx + 14, dy + 1, 2, 9, 0xFF2C1D13.toInt())
            buffer.fillRect(dx + 24, dy + 4, 3, 2, 0xFFD9AE55.toInt())
        } else {
            buffer.fillRect(dx, dy, d.w.toInt(), 11, 0xFF0A1018.toInt())
            buffer.rectBorder(dx, dy, d.w.toInt(), 11, 0xFF21140C.toInt())
            // Open door leaf swung slightly outward-left
            buffer.fillRect(dx - 8, dy + 2, 10, 12, 0xFF4F3421.toInt())
            buffer.rectBorder(dx - 8, dy + 2, 10, 12, 0xFF21140C.toInt())
            buffer.fillRect(dx - 1, dy + 6, 2, 2, 0xFFD9AE55.toInt())
        }
        // Subtle exit arrow chevron on mat
        buffer.fillRect(dx + 15, dy - 4, 2, 2, 0xFFA3885E.toInt())
        buffer.fillRect(dx + 14, dy - 3, 4, 1, 0xFFA3885E.toInt())

        // Light switch plate right of door
        val swCol = if (lightsOn) 0xFFE8C868.toInt() else 0xFF556270.toInt()
        buffer.fillRect(264, 211, 7, 6, 0xFFD8D0C0.toInt())
        buffer.rectBorder(264, 211, 7, 6, 0xFF36322B.toInt())
        buffer.fillRect(266, 212, 3, 3, swCol)

        // Wall Thermometer mounted along the south window frame
        buffer.fillRect(298, 206, 7, 11, 0xFFEAE6DA.toInt())
        buffer.rectBorder(298, 206, 7, 11, 0xFF2B2822.toInt())
        buffer.fillRect(301, 208, 1, 6, 0xFFD93E30.toInt())
        buffer.fillRect(300, 213, 3, 3, 0xFFD93E30.toInt())
    }

    private fun drawDroppedSuitcase(x: Int, y: Int) {
        // Drop shadow on floor planks
        buffer.blendRect(x - 8, y + 1, 18, 6, 0xFF0E0906.toInt(), 115)
        // Standing leather suitcase resting on floor
        buffer.fillRect(x - 3, y - 12, 6, 3, 0xFF2B1C12.toInt()) // handle
        buffer.fillRect(x - 8, y - 9, 16, 12, 0xFF7D4B2A.toInt())
        buffer.rectBorder(x - 8, y - 9, 16, 12, 0xFF2E1A0E.toInt())
        buffer.fillRect(x - 5, y - 7, 2, 2, 0xFFE6BA53.toInt()) // brass clasp
        buffer.fillRect(x + 3, y - 7, 2, 2, 0xFFE6BA53.toInt())
        buffer.fillRect(x - 2, y - 4, 4, 2, 0xFF52301A.toInt())
    }

    private fun drawDeskWithEquipment(timeSec: Float, p: CabinProgress, pr: PrologueProgress) {
        val d = CabinMap.DESK_RECT
        val x = d.x.toInt()
        val y = d.y.toInt()
        val w = d.w.toInt()
        val h = d.h.toInt()

        // Shadow & desk body
        buffer.blendRect(x + 2, y + h, w - 2, 4, 0xFF1A100A.toInt(), 100)
        buffer.fillRect(x, y, w, h, 0xFF5C3B24.toInt())
        buffer.fillRect(x, y, w, 13, 0xFF704A2F.toInt()) // desktop surface
        buffer.rectBorder(x, y, w, h, 0xFF2E1B0F.toInt())
        // Front drawer panels
        buffer.fillRect(x + 6, y + 15, 22, 5, 0xFF472C1A.toInt())
        buffer.fillRect(x + 60, y + 15, 22, 5, 0xFF472C1A.toInt())
        buffer.fillRect(x + 15, y + 17, 4, 1, 0xFFC59B52.toInt())
        buffer.fillRect(x + 69, y + 17, 4, 1, 0xFFC59B52.toInt())

        // CB Radio (left)
        buffer.fillRect(x + 5, y + 1, 18, 10, 0xFF2E373D.toInt())
        buffer.rectBorder(x + 5, y + 1, 18, 10, 0xFF14181B.toInt())
        buffer.fillRect(x + 7, y + 3, 8, 4, 0xFF1E4C4A.toInt()) // screen
        val ledOn = sin(timeSec * 4.5f) > -0.2f
        val radioAlert = pr.towerArrivalStage == TowerArrivalStage.CONNOR_CALL ||
            pr.nightShiftStage == NightShiftStage.CONNOR_ASK_FIRE ||
            pr.nightShiftStage == NightShiftStage.REPLY_REPORT ||
            pr.nightShiftStage == NightShiftStage.CONNOR_GOODNIGHT ||
            pr.nightShiftStage == NightShiftStage.WAKE_IN_BED ||
            pr.nightShiftStage == NightShiftStage.WAKE_CHECK_RADIO ||
            pr.nightShiftStage == NightShiftStage.DAY2_CONNOR_RADIO ||
            pr.nightShiftStage == NightShiftStage.DAY2_SMOKE_SPOTTED ||
            pr.nightShiftStage == NightShiftStage.GC_RETURN_RADIO_DEBRIEF
        buffer.fillRect(
            x + 17,
            y + 3,
            3,
            2,
            when {
                radioAlert && ledOn -> 0xFFFFD84D.toInt()
                p.reportSent -> 0xFFE07A5F.toInt()
                ledOn -> 0xFF68E8C8.toInt()
                else -> 0xFF225C52.toInt()
            }
        )
        buffer.fillRect(x + 19, y - 8, 1, 9, 0xFF9AA7B5.toInt()) // antenna
        buffer.fillRect(x + 1, y + 4, 4, 5, 0xFF20262B.toInt()) // mic handset

        // Retro CRT Computer Monitor (center — upgrades to Rainbow 98 bright sky blue!)
        buffer.fillRect(x + 31, y - 4, 22, 13, 0xFFC8C5B8.toInt())
        buffer.rectBorder(x + 31, y - 4, 22, 13, 0xFF47453F.toInt())
        val screenColor = when {
            pr.rainbowUpdated || pr.rainbowUnlocked -> 0xFF2E8BF0.toInt()
            else -> 0xFF265C4A.toInt()
        }
        buffer.fillRect(x + 33, y - 2, 18, 9, screenColor)
        buffer.fillRect(x + 35, y, 10, 1, 0xFFEAF6FF.toInt())
        buffer.fillRect(x + 35, y + 3, 7, 1, 0xFFD9EEFF.toInt())
        // Beige retro keyboard
        buffer.fillRect(x + 32, y + 10, 20, 4, 0xFFD8D4C8.toInt())
        buffer.rectBorder(x + 32, y + 10, 20, 4, 0xFF5A564E.toInt())

        // Old Rotary Phone (right)
        buffer.fillRect(x + 63, y + 2, 16, 9, 0xFF332924.toInt())
        buffer.fillRect(x + 61, y + 0, 20, 3, 0xFF473A32.toInt()) // receiver
        buffer.fillRect(x + 68, y + 5, 6, 5, 0xFFB8A98E.toInt()) // dial
        buffer.fillRect(x + 70, y + 6, 2, 2, 0xFF2E2622.toInt())
    }

    private fun drawMapTable(checked: Boolean) {
        val m = CabinMap.MAP_TABLE_RECT
        val x = m.x.toInt()
        val y = m.y.toInt()
        val w = m.w.toInt()
        val h = m.h.toInt()
        buffer.blendRect(x + 2, y + h, w - 2, 4, 0xFF1A100A.toInt(), 95)
        buffer.fillRect(x, y, w, h, 0xFF593923.toInt())
        buffer.fillRect(x, y, w, 14, 0xFF6B462C.toInt())
        buffer.rectBorder(x, y, w, h, 0xFF2C1B0F.toInt())

        // Unrolled park map
        buffer.fillRect(x + 6, y + 2, w - 12, 11, 0xFFDCCEA8.toInt())
        buffer.rectBorder(x + 6, y + 2, w - 12, 11, 0xFF8C7654.toInt())
        // Topographic green & trail lines
        buffer.fillRect(x + 9, y + 4, 12, 5, 0xFF6B8A5E.toInt())
        buffer.fillRect(x + 25, y + 5, 14, 4, 0xFF5B7A50.toInt())
        buffer.blendLine(x + 8, y + 10, x + 42, y + 4, 0xFF8B4F2C.toInt(), 210)
        // Red marker dot for Tower 11
        buffer.fillRect(x + 22, y + 6, 3, 3, if (checked) 0xFF4FB39B.toInt() else 0xFFD94A38.toInt())
    }

    private fun drawStool() {
        val s = CabinMap.STOOL_RECT
        val x = s.x.toInt()
        val y = s.y.toInt()
        buffer.blendRect(x + 1, y + 8, 12, 3, 0xFF1A100A.toInt(), 85)
        buffer.fillRect(x, y, 14, 6, 0xFF855B3D.toInt())
        buffer.rectBorder(x, y, 14, 6, 0xFF3A2516.toInt())
        buffer.fillRect(x + 2, y + 6, 2, 4, 0xFF3A2516.toInt())
        buffer.fillRect(x + 10, y + 6, 2, 4, 0xFF3A2516.toInt())
    }

    private fun drawBed(jackLyingInBed: Boolean = false) {
        val b = CabinMap.BED_RECT
        val x = b.x.toInt()
        val y = b.y.toInt()
        val w = b.w.toInt()
        val h = b.h.toInt()
        buffer.blendRect(x + 2, y + h, w - 1, 3, 0xFF1A100A.toInt(), 90)
        // Bed frame
        buffer.fillRect(x, y, w, h, 0xFF4A2E1C.toInt())
        buffer.rectBorder(x, y, w, h, 0xFF21130A.toInt())
        // Mattress sheet
        buffer.fillRect(x + 2, y + 4, w - 4, h - 7, 0xFFDCD3BF.toInt())
        // Pillow
        buffer.fillRect(x + 5, y + 6, w - 10, 9, 0xFFF2ECE0.toInt())
        buffer.rectBorder(x + 5, y + 6, w - 10, 9, 0xFFABA08E.toInt())
        if (jackLyingInBed) {
            // Jack's head resting on the pillow!
            buffer.fillRect(x + 9, y + 7, 10, 9, 0xFFE3B796.toInt())
            buffer.fillRect(x + 8, y + 5, 12, 4, 0xFF4A311F.toInt()) // hair
            buffer.fillRect(x + 11, y + 12, 2, 1, 0xFF241B15.toInt()) // closed eye
            buffer.fillRect(x + 15, y + 12, 2, 1, 0xFF241B15.toInt())
        }
        // Autumn plaid blanket
        val blankY = if (jackLyingInBed) y + 17 else y + 20
        val blankH = if (jackLyingInBed) h - 20 else h - 23
        buffer.fillRect(x + 2, blankY, w - 4, blankH, 0xFF7D3B2E.toInt())
        buffer.fillRect(x + 2, y + 26, w - 4, 2, 0xFFB87F46.toInt())
        buffer.fillRect(x + 2, y + 36, w - 4, 2, 0xFFB87F46.toInt())
        buffer.fillRect(x + 9, blankY, 2, blankH, 0xFF52241B.toInt())
        buffer.fillRect(x + 18, blankY, 2, blankH, 0xFF52241B.toInt())
    }

    private fun drawCloset() {
        val c = CabinMap.CLOSET_RECT
        val x = c.x.toInt()
        val y = c.y.toInt()
        val w = c.w.toInt()
        val h = c.h.toInt()
        buffer.blendRect(x + 2, y + h, w, 3, 0xFF1A100A.toInt(), 110)
        buffer.fillRect(x, y - 6, w, h + 6, 0xFF472C1A.toInt())
        buffer.fillRect(x, y - 6, w, 10, 0xFF5C3A23.toInt()) // top crown
        buffer.rectBorder(x, y - 6, w, h + 6, 0xFF1E120A.toInt())
        // Double doors + slats
        buffer.fillRect(x + 13, y + 5, 2, h - 7, 0xFF23150C.toInt())
        for (sy in (y + 10) until (y + h - 8) step 4) {
            buffer.fillRect(x + 4, sy, 7, 1, 0xFF2C1B10.toInt())
            buffer.fillRect(x + 17, sy, 7, 1, 0xFF2C1B10.toInt())
        }
        // Brass knobs
        buffer.fillRect(x + 10, y + 20, 2, 2, 0xFFD9AE55.toInt())
        buffer.fillRect(x + 16, y + 20, 2, 2, 0xFFD9AE55.toInt())
    }

    private fun drawCabinNightShiftProps(
        timeSec: Float,
        pr: PrologueProgress,
        droppedItems: List<DroppedItem>,
        drawList: MutableList<Pair<Float, () -> Unit>>
    ) {
        val pulse = sin(timeSec * 5f) > 0f
        if (!pr.hasGasCan && droppedItems.none { it.itemId == "gas_can" }) {
            drawList.add(200f to {
                val x = 168
                val y = 186
                if (pr.woodPlaced && pulse) {
                    buffer.blendRect(x - 2, y - 2, 16, 18, 0xFFF2B644.toInt(), 90)
                }
                buffer.blendRect(x + 1, y + 12, 12, 4, 0xFF0E0906.toInt(), 110)
                buffer.fillRect(x, y, 12, 14, 0xFFC93B2E.toInt())
                buffer.rectBorder(x, y, 12, 14, 0xFF47140F.toInt())
                buffer.fillRect(x + 3, y - 2, 6, 3, 0xFF20242A.toInt())
                buffer.fillRect(x + 3, y + 5, 6, 5, 0xFF99291E.toInt())
            })
        }
        if (!pr.hasMatches && droppedItems.none { it.itemId == "matches" }) {
            drawList.add(198f to {
                val x = 191
                val y = 188
                if (pr.gasPoured && pulse) {
                    buffer.blendRect(x - 2, y - 2, 14, 12, 0xFFF2B644.toInt(), 95)
                }
                buffer.blendRect(x, y + 7, 10, 3, 0xFF0E0906.toInt(), 100)
                buffer.fillRect(x, y, 10, 7, 0xFFD99F38.toInt())
                buffer.rectBorder(x, y, 10, 7, 0xFF4A2E11.toInt())
                buffer.fillRect(x + 1, y + 2, 8, 3, 0xFFB83A2E.toInt())
            })
        }
        val showGearHint = pr.nightShiftStage == NightShiftStage.CHECK_GEAR_AND_WEATHER
        if (!pr.hasCompass && droppedItems.none { it.itemId == "compass" }) {
            drawList.add(122f to {
                val x = 271
                val y = 114
                if (showGearHint && pulse) {
                    buffer.blendRect(x - 2, y - 2, 13, 13, 0xFF68E8C8.toInt(), 85)
                }
                buffer.fillRect(x, y, 9, 9, 0xFFD9AE55.toInt())
                buffer.rectBorder(x, y, 9, 9, 0xFF3E2D12.toInt())
                buffer.fillRect(x + 2, y + 2, 5, 5, 0xFFF2ECE0.toInt())
                buffer.fillRect(x + 4, y + 2, 1, 3, 0xFFD93E30.toInt())
            })
        }
        if (!pr.hasBinoculars && droppedItems.none { it.itemId == "binoculars" }) {
            drawList.add(186f to {
                val x = 202
                val y = 175
                if (showGearHint && pulse) {
                    buffer.blendRect(x - 2, y - 2, 16, 12, 0xFF68E8C8.toInt(), 85)
                }
                buffer.fillRect(x, y + 2, 5, 6, 0xFF2B3038.toInt())
                buffer.fillRect(x + 7, y + 2, 5, 6, 0xFF2B3038.toInt())
                buffer.fillRect(x + 4, y + 3, 4, 3, 0xFF4F5763.toInt())
                buffer.fillRect(x + 1, y + 6, 3, 2, 0xFF70A6CC.toInt())
                buffer.fillRect(x + 8, y + 6, 3, 2, 0xFF70A6CC.toInt())
            })
        }
        val showN2Wind = pr.nightShiftStage == NightShiftStage.N2_CHECK_WEATHER && !pr.n2WindChecked
        if (!pr.hasWindMeter && droppedItems.none { it.itemId == "wind_meter" }) {
            drawList.add(158f to {
                val x = 281
                val y = 148
                if ((showGearHint || showN2Wind) && pulse) {
                    buffer.blendRect(x - 2, y - 4, 14, 18, 0xFF68E86A.toInt(), 90)
                }
                buffer.fillRect(x + 1, y, 8, 12, 0xFF98A0AB.toInt())
                buffer.rectBorder(x + 1, y, 8, 12, 0xFF333840.toInt())
                buffer.fillRect(x + 2, y + 2, 6, 4, 0xFF68E86A.toInt())
                buffer.fillRect(x, y - 3, 10, 2, 0xFF5B626B.toInt())
            })
        }
        if (!pr.hasBearSpray && droppedItems.none { it.itemId == "bear_spray" }) {
            drawList.add(122f to {
                val x = 238
                val y = 112
                if (pr.nightShiftStage == NightShiftStage.GC_TAKE_BEAR_SPRAY && pulse) {
                    buffer.blendRect(x - 2, y - 2, 12, 16, 0xFFFF8C3A.toInt(), 95)
                }
                buffer.fillRect(x, y, 8, 12, 0xFFD95B26.toInt())
                buffer.rectBorder(x, y, 8, 12, 0xFF2B140A.toInt())
                buffer.fillRect(x + 1, y - 2, 6, 3, 0xFF1F2228.toInt()) // black nozzle cap
                buffer.fillRect(x + 2, y + 4, 4, 4, 0xFFF2ECE0.toInt()) // label
            })
        }
    }

    private fun drawStove(timeSec: Float, lit: Boolean, pr: PrologueProgress) {
        val s = CabinMap.STOVE_RECT
        val x = s.x.toInt()
        val y = s.y.toInt()
        val w = s.w.toInt()
        val h = s.h.toInt()
        buffer.blendRect(x - 1, y + h, w + 1, 3, 0xFF1A100A.toInt(), 100)
        // Heat-shield stone mat underneath
        buffer.fillRect(x - 4, y - 2, w + 6, h + 5, 0xFF3E3B38.toInt())
        // Cast-iron wood stove body
        buffer.fillRect(x + 2, y, w - 4, h, 0xFF25272B.toInt())
        buffer.rectBorder(x + 2, y, w - 4, h, 0xFF121316.toInt())
        // Chimney pipe going up
        buffer.fillRect(x + 12, y - 16, 6, 18, 0xFF1B1D21.toInt())
        buffer.fillRect(x + 13, y - 16, 2, 18, 0xFF363B42.toInt())
        // Stove firebox interior & open/closed little door
        when {
            lit && pr.stoveDoorClosed -> {
                val glowCol = if (sin(timeSec * 14f) > 0f) 0xFFFFB242.toInt() else 0xFFEB6B2F.toInt()
                buffer.fillRect(x + 5, y + 13, 16, 10, 0xFF2B2E33.toInt())
                buffer.rectBorder(x + 5, y + 13, 16, 10, 0xFF101215.toInt())
                buffer.fillRect(x + 8, y + 16, 10, 4, glowCol)
                buffer.fillRect(x + 18, y + 17, 2, 2, 0xFFE6BA53.toInt())
            }
            lit && !pr.stoveDoorClosed -> {
                val fireColor = if (sin(timeSec * 16f) > 0f) 0xFFFFB242.toInt() else 0xFFEB6B2F.toInt()
                buffer.fillRect(x + 6, y + 14, 14, 8, fireColor)
                buffer.fillRect(x + 9, y + 16, 8, 5, 0xFFFFEA8A.toInt())
                // Open stove door swung right
                buffer.fillRect(x + 21, y + 14, 4, 8, 0xFF383C42.toInt())
            }
            pr.woodPlaced -> {
                buffer.fillRect(x + 6, y + 14, 14, 8, 0xFF16171A.toInt())
                buffer.fillRect(x + 8, y + 17, 10, 4, if (pr.gasPoured) 0xFF8C5A2C.toInt() else 0xFF754728.toInt())
                buffer.fillRect(x + 21, y + 14, 4, 8, 0xFF383C42.toInt())
            }
            else -> {
                buffer.fillRect(x + 6, y + 14, 14, 8, 0xFF16171A.toInt())
            }
        }
        if (lit) {
            val sparkY = y + 10 - ((timeSec * 12f) % 10f).toInt()
            buffer.blendRect(x + 11 + (sin(timeSec * 6f) * 3).toInt(), sparkY, 2, 2, 0xFFFFC460.toInt(), 140)
        }
        // Kettle resting on top of the wood-burning fireplace
        buffer.fillRect(x + 6, y + 3, 7, 6, 0xFF6B737D.toInt())
        buffer.fillRect(x + 8, y + 1, 3, 2, 0xFF2B2F36.toInt())
        val highlightStove = pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE ||
            pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE
        if (highlightStove && sin(timeSec * 5f) > 0f) {
            buffer.blendRect(x - 2, y - 2, w + 4, h + 4, 0xFFF2B644.toInt(), 55)
        }
    }

    private fun drawKitchenStoveWithOven(timeSec: Float, pr: PrologueProgress) {
        val k = CabinMap.KITCHEN_STOVE_RECT
        val x = k.x.toInt()
        val y = k.y.toInt()
        val w = k.w.toInt()
        val h = k.h.toInt()
        val isBaking = pr.n2CasseroleInOven && !pr.n2CasseroleBaked
        val highlightOven = pr.nightShiftStage == NightShiftStage.N2_PUT_IN_OVEN ||
            pr.nightShiftStage == NightShiftStage.N2_TAKE_FROM_OVEN
        if (highlightOven && sin(timeSec * 5f) > 0f) {
            buffer.blendRect(x - 3, y - 3, w + 6, h + 6, 0xFFF2B644.toInt(), 70)
        }
        buffer.blendRect(x - 1, y + h, w + 1, 3, 0xFF1A100A.toInt(), 95)
        // Enameled white/cream retro range body
        buffer.fillRect(x, y, w, h, 0xFFDAD5CA.toInt())
        buffer.rectBorder(x, y, w, h, 0xFF33302B.toInt())
        // Stovetop dark plate & 4 burners
        buffer.fillRect(x + 2, y + 2, w - 4, 12, 0xFF2E3238.toInt())
        val burnerGlow = if (isBaking) 0xFFEB6B2F.toInt() else 0xFF1B1D21.toInt()
        buffer.fillRect(x + 5, y + 4, 6, 4, burnerGlow)
        buffer.fillRect(x + 17, y + 4, 6, 4, 0xFF1B1D21.toInt())
        buffer.fillRect(x + 5, y + 9, 6, 4, 0xFF1B1D21.toInt())
        buffer.fillRect(x + 17, y + 9, 6, 4, burnerGlow)
        // Control knobs bar
        buffer.fillRect(x + 2, y + 15, w - 4, 3, 0xFFB8B2A6.toInt())
        for (i in 0..3) {
            buffer.fillRect(x + 4 + i * 6, y + 15, 2, 2, if (i == 0 && isBaking) 0xFFD94A38.toInt() else 0xFF2B2F36.toInt())
        }
        // Integrated oven door, handle & window glow
        buffer.fillRect(x + 3, y + 19, w - 6, 7, 0xFF474A4E.toInt())
        buffer.fillRect(x + 5, y + 19, w - 10, 1, 0xFFEAEEF2.toInt()) // chrome handle
        val ovenGlass = when {
            isBaking -> if (sin(timeSec * 8f) > 0f) 0xFFF5B84B.toInt() else 0xFFCC7824.toInt()
            pr.nightShiftStage == NightShiftStage.N2_TAKE_FROM_OVEN -> 0xFFFFD878.toInt()
            else -> 0xFF1D2229.toInt()
        }
        buffer.fillRect(x + 6, y + 21, w - 12, 4, ovenGlass)
        if (isBaking) {
            // Lasagna tray glowing inside & steam wisps rising
            buffer.fillRect(x + 9, y + 22, 10, 2, 0xFFB84333.toInt())
            val steamP = (timeSec * 0.9f) % 1f
            buffer.blendRect(
                x + 13 + (sin(timeSec * 4f) * 2).toInt(),
                (y + 1 - steamP * 9f).toInt(),
                2,
                2,
                0xFFEAF2FA.toInt(),
                ((1f - steamP) * 145f).toInt()
            )
        }
    }

    private fun drawCoffeeCounter(
        timeSec: Float,
        brewed: Boolean,
        day2MugPlaced: Boolean = false,
        pr: PrologueProgress = PrologueProgress(),
        microwaveTimer: Float = 0f
    ) {
        val c = CabinMap.COUNTER_RECT
        val x = c.x.toInt()
        val y = c.y.toInt()
        val w = c.w.toInt()
        val h = c.h.toInt()
        val highlightMicro = (pr.nightShiftStage == NightShiftStage.N3_LASAGNA_MICROWAVE ||
            pr.nightShiftStage == NightShiftStage.N3_TAKE_LASAGNA) && sin(timeSec * 5f) > 0f
        if (highlightMicro) {
            buffer.blendRect(x - 2, y + 18, w + 4, 22, 0xFFF2B644.toInt(), 65)
        }
        buffer.fillRect(x, y, w, h, 0xFF523522.toInt())
        buffer.fillRect(x + 2, y + 2, w - 4, h - 4, 0xFF6E4B32.toInt())
        buffer.rectBorder(x, y, w, h, 0xFF28180E.toInt())

        // Coffee maker base (upper half of counter)
        buffer.fillRect(x + 6, y + 4, 14, 14, 0xFF262A30.toInt())
        buffer.rectBorder(x + 6, y + 4, 14, 14, 0xFF101214.toInt())
        // Glass pot filled with dark coffee
        buffer.fillRect(x + 8, y + 10, 8, 6, if (brewed) 0xFF472515.toInt() else 0xFF8AA4B5.toInt())
        buffer.fillRect(x + 10, y + 10, 2, 4, if (brewed) 0xFF7D4B30.toInt() else 0xFFC5DBE8.toInt())
        // Power LED
        buffer.fillRect(x + 17, y + 7, 2, 2, if (brewed) 0xFFFF6B4A.toInt() else 0xFF505B63.toInt())

        // Day 2 ceramic mug tucked near coffee maker
        if (day2MugPlaced) {
            buffer.fillRect(x + 1, y + 11, 5, 5, 0xFFF2ECE0.toInt())
            buffer.fillRect(x + 2, y + 12, 3, 2, 0xFF7A533E.toInt())
            buffer.rectBorder(x + 1, y + 11, 5, 5, 0xFF3A2517.toInt())
        }

        // Compact retro microwave on the lower half of the counter
        val mx = x + 3
        val my = y + 20
        buffer.fillRect(mx, my, 20, 14, 0xFFD9D6CE.toInt())
        buffer.rectBorder(mx, my, 20, 14, 0xFF2E2C28.toInt())
        val isHeating = microwaveTimer > 0f && pr.nightShiftStage == NightShiftStage.N3_MICROWAVE_WAIT
        val isReady = pr.nightShiftStage == NightShiftStage.N3_TAKE_LASAGNA
        val glassCol = when {
            isHeating -> if (sin(timeSec * 8f) > 0f) 0xFFF5B84B.toInt() else 0xFFBD8426.toInt()
            isReady -> 0xFFE3C87B.toInt()
            else -> 0xFF1F2833.toInt()
        }
        buffer.fillRect(mx + 2, my + 2, 12, 10, glassCol)
        buffer.fillRect(mx + 15, my + 2, 3, 4, if (isHeating || isReady) 0xFF5CE66B.toInt() else 0xFF223328.toInt()) // timer LED
        buffer.fillRect(mx + 15, my + 7, 3, 5, 0xFF8C8982.toInt()) // keypad

        // Rising steam wisps when coffee is brewed or lasagna is ready
        if (brewed) {
            for (i in 0..2) {
                val p = (timeSec * 0.9f + i * 0.33f) % 1f
                val sy = (y + 9 - p * 10f).toInt()
                val sx = (x + 11 + sin(timeSec * 3.5f + i * 2f) * 2.5f).toInt()
                buffer.blendRect(sx, sy, 2, 2, 0xFFEAF2FA.toInt(), ((1f - p) * 145f).toInt())
            }
        }
        if (isReady && sin(timeSec * 4f) > 0f) {
            buffer.blendRect(mx + 6, my - 4, 2, 3, 0xFFFFF0D4.toInt(), 160)
            buffer.blendRect(mx + 10, my - 6, 2, 3, 0xFFFFF0D4.toInt(), 140)
        }
    }

    private fun drawCabinSink(timeSec: Float, pr: PrologueProgress) {
        val s = CabinMap.SINK_RECT
        val x = s.x.toInt()
        val y = s.y.toInt()
        val w = s.w.toInt()
        val h = s.h.toInt()
        if (pr.nightShiftStage == NightShiftStage.N3_DISH_IN_SINK && sin(timeSec * 5f) > 0f) {
            buffer.blendRect(x - 3, y - 3, w + 6, h + 6, 0xFF7EC8F2.toInt(), 75)
        }
        // Wooden vanity cabinet along south wall
        buffer.fillRect(x, y, w, h, 0xFF4D3422.toInt())
        buffer.rectBorder(x, y, w, h, 0xFF24160C.toInt())
        // Porcelain washbasin + dark drain
        buffer.fillRect(x + 3, y + 2, w - 6, h - 5, 0xFFCBD4DB.toInt())
        buffer.fillRect(x + 5, y + 4, w - 10, h - 9, 0xFF98A9B8.toInt())
        buffer.fillRect(x + w / 2 - 1, y + 6, 2, 2, 0xFF2B343D.toInt())
        // Chrome faucet on rim
        buffer.fillRect(x + w / 2 - 1, y, 2, 4, 0xFFEAEEF2.toInt())
        buffer.fillRect(x + w / 2 - 4, y + 1, 2, 2, 0xFF9AA5B0.toInt())
        buffer.fillRect(x + w / 2 + 2, y + 1, 2, 2, 0xFF9AA5B0.toInt())
        // Dirty lasagna dish resting inside sink at the end of the update
        if (pr.n3DishInSink) {
            buffer.fillRect(x + 8, y + 4, 10, 6, 0xFFEAE5D8.toInt())
            buffer.fillRect(x + 10, y + 5, 6, 3, 0xFF9C4736.toInt())
            buffer.rectBorder(x + 8, y + 4, 10, 6, 0xFF3E2916.toInt())
        }
    }

    private fun drawFridge(timeSec: Float, pr: PrologueProgress) {
        val f = CabinMap.FRIDGE_RECT
        val x = f.x.toInt()
        val y = f.y.toInt()
        val w = f.w.toInt()
        val h = f.h.toInt()
        val highlightFridge = (pr.nightShiftStage == NightShiftStage.N2_COOK_FRIDGE ||
            pr.nightShiftStage == NightShiftStage.N3_LASAGNA_FRIDGE) && sin(timeSec * 5f) > 0f
        if (highlightFridge) {
            buffer.blendRect(x - 3, y - 7, w + 6, h + 9, 0xFFF2B644.toInt(), 65)
        }
        buffer.blendRect(x - 1, y + h, w + 1, 3, 0xFF1A100A.toInt(), 95)
        // Retro pale sage/cream fridge
        buffer.fillRect(x, y - 5, w, h + 5, 0xFFAAB5A8.toInt())
        buffer.fillRect(x + 2, y - 3, w - 4, 8, 0xFFC2CCC0.toInt())
        buffer.rectBorder(x, y - 5, w, h + 5, 0xFF3E453D.toInt())
        // Freezer seam + door handles
        buffer.fillRect(x + 1, y + 10, w - 2, 1, 0xFF5A6359.toInt())
        buffer.fillRect(x + 3, y + 14, 2, 9, 0xFF5A6359.toInt())
        buffer.fillRect(x + 3, y + 2, 2, 5, 0xFF5A6359.toInt())
    }

    private fun drawJackSprite(
        x: Int,
        y: Int,
        facing: Direction,
        isMoving: Boolean,
        isStealth: Boolean,
        flashlightOn: Boolean,
        timeSec: Float,
        holdingBearSpray: Boolean = false,
        sprayMistTimer: Float = 0f,
        hasFlashlightInLeftHand: Boolean = flashlightOn,
        equippedRightItemId: String? = null
    ) {
        // Ground contact shadow
        buffer.blendRect(x - 7, y - 2, 14, 5, 0xFF0E0906.toInt(), 115)

        val stepCycle = if (isMoving) {
            val f = ((timeSec * (if (isStealth) 5.5f else 9f)).toInt()) % 4
            when (f) {
                1 -> -1
                3 -> 1
                else -> 0
            }
        } else 0

        val crouch = if (isStealth) 3 else 0
        val bob = if (isMoving && stepCycle != 0) -1 else 0
        val topY = y - 25 + crouch + bob

        val bootCol = 0xFF211711.toInt()
        val pantsCol = 0xFF2D3947.toInt()
        val jacketCol = 0xFF506B47.toInt()
        val jacketDark = 0xFF384C32.toInt()
        val skinCol = 0xFFE2B48E.toInt()
        val hairCol = 0xFF4B2E1E.toInt()
        val hairHi = 0xFF6E4730.toInt()

        // Legs & boots
        val lFootY = y - 4 + (if (stepCycle == -1) -1 else 0)
        val rFootY = y - 4 + (if (stepCycle == 1) -1 else 0)
        buffer.fillRect(x - 4, lFootY - 4, 3, 6, pantsCol)
        buffer.fillRect(x + 1, rFootY - 4, 3, 6, pantsCol)
        buffer.fillRect(x - 4, lFootY + 1, 3, 2, bootCol)
        buffer.fillRect(x + 1, rFootY + 1, 3, 2, bootCol)

        // Ranger jacket torso
        buffer.fillRect(x - 5, topY + 11, 10, 9 - crouch / 2, jacketCol)
        buffer.fillRect(x - 5, topY + 17 - crouch / 2, 10, 2, jacketDark)
        // Small gold badge if facing down
        if (facing == Direction.DOWN) {
            buffer.fillRect(x + 2, topY + 13, 2, 2, 0xFFE8BC58.toInt())
        }
        // Arms
        val armShift = stepCycle
        buffer.fillRect(x - 7, topY + 11 - armShift, 2, 7, jacketDark)
        buffer.fillRect(x + 5, topY + 11 + armShift, 2, 7, jacketDark)

        // LEFT HAND: Always holds the flashlight (when owned and not dropped on the floor)
        val leftHandX = when (facing) {
            Direction.DOWN -> x + 6
            Direction.UP -> x - 10
            Direction.LEFT -> x - 9
            Direction.RIGHT -> x - 9
        }
        if (hasFlashlightInLeftHand) {
            buffer.fillRect(leftHandX, topY + 14, 4, 3, 0xFF282E36.toInt())
            val tipCol = if (flashlightOn) 0xFFFFF099.toInt() else 0xFF6A7480.toInt()
            buffer.fillRect(if (facing == Direction.LEFT) leftHandX else leftHandX + 2, topY + 14, 2, 3, tipCol)
        }

        // RIGHT HAND: Holds ANY equipped item (never overlaps with left-hand flashlight)
        val rightItem = equippedRightItemId ?: if (holdingBearSpray) "bear_spray" else null
        if (rightItem != null && rightItem != "flashlight") {
            val rx = when (facing) {
                Direction.DOWN -> x - 10
                Direction.UP -> x + 6
                Direction.LEFT -> x + 5
                Direction.RIGHT -> x + 6
            }
            val ry = topY + 12
            when (rightItem) {
                "bear_spray" -> {
                    buffer.fillRect(rx, ry, 4, 6, 0xFFD95B26.toInt())
                    buffer.rectBorder(rx, ry, 4, 6, 0xFF2B140A.toInt())
                    buffer.fillRect(rx + 1, ry - 2, 2, 2, 0xFF1F2228.toInt())
                    buffer.fillRect(rx + 1, ry + 2, 2, 2, 0xFFF2ECE0.toInt())
                }
                "gas_can" -> {
                    buffer.fillRect(rx - 1, ry, 6, 6, 0xFFC93B2E.toInt())
                    buffer.rectBorder(rx - 1, ry, 6, 6, 0xFF47140F.toInt())
                    buffer.fillRect(rx, ry - 1, 3, 2, 0xFF20242A.toInt())
                }
                "matches" -> {
                    buffer.fillRect(rx, ry + 1, 5, 4, 0xFFD99F38.toInt())
                    buffer.fillRect(rx, ry + 2, 5, 2, 0xFFB83A2E.toInt())
                }
                "compass" -> {
                    buffer.fillRect(rx, ry + 1, 4, 4, 0xFFD9AE55.toInt())
                    buffer.fillRect(rx + 1, ry + 2, 2, 2, 0xFFF2ECE0.toInt())
                }
                "binoculars" -> {
                    buffer.fillRect(rx - 1, ry + 1, 6, 4, 0xFF2B3038.toInt())
                    buffer.fillRect(rx, ry + 2, 2, 2, 0xFF70A6CC.toInt())
                    buffer.fillRect(rx + 3, ry + 2, 2, 2, 0xFF70A6CC.toInt())
                }
                "wind_meter" -> {
                    buffer.fillRect(rx, ry, 4, 6, 0xFF98A0AB.toInt())
                    buffer.fillRect(rx + 1, ry + 1, 2, 2, 0xFF68E86A.toInt())
                }
                "camp_pot" -> {
                    buffer.fillRect(rx - 1, ry + 1, 6, 5, 0xFF8C96A2.toInt())
                    buffer.rectBorder(rx - 1, ry + 1, 6, 5, 0xFF24282E.toInt())
                }
                "firewood" -> {
                    buffer.fillRect(rx - 1, ry + 1, 6, 4, 0xFF7D502E.toInt())
                    buffer.rectBorder(rx - 1, ry + 1, 6, 4, 0xFF2B1C12.toInt())
                }
                "phone" -> {
                    buffer.fillRect(rx + 1, ry, 3, 5, 0xFF1F2833.toInt())
                    buffer.fillRect(rx + 1, ry + 1, 3, 3, 0xFF6DB8F2.toInt())
                }
                "radio" -> {
                    buffer.fillRect(rx, ry, 4, 6, 0xFF222830.toInt())
                    buffer.fillRect(rx + 1, ry - 3, 1, 3, 0xFF6E7782.toInt())
                    buffer.fillRect(rx + 1, ry + 1, 2, 2, 0xFF5CE66B.toInt())
                }
                else -> {
                    buffer.fillRect(rx, ry + 1, 4, 4, 0xFFE6BA53.toInt())
                }
            }
        }

        // Active bear spray mist puff
        if (sprayMistTimer > 0f) {
            val alpha = (sprayMistTimer * 240f).toInt().coerceIn(0, 190)
            val dx = when (facing) {
                Direction.LEFT -> -1
                Direction.RIGHT -> 1
                else -> 0
            }
            val dy = when (facing) {
                Direction.UP -> -1
                Direction.DOWN -> 1
                else -> 0
            }
            for (i in 1..3) {
                val spread = i * 5
                buffer.blendRect(
                    x + dx * (8 + i * 9) - spread / 2,
                    y - 12 + dy * (6 + i * 7) - spread / 2,
                    spread + 4,
                    spread + 2,
                    0xFFFF963E.toInt(),
                    alpha / i
                )
            }
        }

        // Head
        buffer.fillRect(x - 5, topY + 2, 10, 9, skinCol)
        buffer.fillRect(x - 5, topY, 10, 4, hairCol)
        buffer.fillRect(x - 3, topY, 6, 1, hairHi)
        when (facing) {
            Direction.UP -> {
                buffer.fillRect(x - 5, topY + 1, 10, 9, hairCol)
                buffer.fillRect(x - 3, topY + 2, 6, 2, hairHi)
            }
            Direction.DOWN -> {
                buffer.fillRect(x - 5, topY + 2, 2, 3, hairCol)
                buffer.fillRect(x + 3, topY + 2, 2, 3, hairCol)
                buffer.fillRect(x - 3, topY + 6, 2, 2, 0xFF14181F.toInt())
                buffer.fillRect(x + 1, topY + 6, 2, 2, 0xFF14181F.toInt())
            }
            Direction.LEFT -> {
                buffer.fillRect(x - 1, topY + 2, 6, 7, hairCol)
                buffer.fillRect(x - 4, topY + 6, 2, 2, 0xFF14181F.toInt())
            }
            Direction.RIGHT -> {
                buffer.fillRect(x - 5, topY + 2, 6, 7, hairCol)
                buffer.fillRect(x + 2, topY + 6, 2, 2, 0xFF14181F.toInt())
            }
        }
    }

    private fun drawCeilingLampShade(lightsOn: Boolean) {
        // Subtle tiny overhead hanging lamp fixture anchored slightly above center
        val lx = 240
        val ly = 56
        buffer.fillRect(lx, 42, 1, 14, 0xFF1E1A18.toInt())
        buffer.fillRect(lx - 4, ly, 9, 3, 0xFF363C42.toInt())
        buffer.fillRect(lx - 2, ly + 3, 5, 2, if (lightsOn) 0xFFFFE594.toInt() else 0xFF4F555E.toInt())
    }

    private fun drawEmotionBubble(cx: Int, topY: Int, emotion: Emotion, timeSec: Float) {
        val by = topY + (sin(timeSec * 8f) * 1.2f).roundToInt()
        buffer.fillRect(cx - 6, by - 10, 12, 10, 0xFFF4EFE4.toInt())
        buffer.rectBorder(cx - 6, by - 10, 12, 10, 0xFF1A222E.toInt())
        buffer.fillRect(cx - 1, by, 3, 2, 0xFFF4EFE4.toInt())
        when (emotion) {
            Emotion.EXCLAMATION -> {
                buffer.fillRect(cx - 1, by - 8, 2, 4, 0xFFD94A38.toInt())
                buffer.fillRect(cx - 1, by - 3, 2, 1, 0xFFD94A38.toInt())
            }
            Emotion.QUESTION -> {
                buffer.fillRect(cx - 2, by - 8, 4, 1, 0xFF28588A.toInt())
                buffer.fillRect(cx + 1, by - 7, 1, 2, 0xFF28588A.toInt())
                buffer.fillRect(cx - 1, by - 5, 2, 1, 0xFF28588A.toInt())
                buffer.fillRect(cx - 1, by - 3, 2, 1, 0xFF28588A.toInt())
            }
            Emotion.SILENCE -> {
                buffer.fillRect(cx - 4, by - 5, 2, 2, 0xFF4A5360.toInt())
                buffer.fillRect(cx - 1, by - 5, 2, 2, 0xFF4A5360.toInt())
                buffer.fillRect(cx + 2, by - 5, 2, 2, 0xFF4A5360.toInt())
            }
            Emotion.NONE -> Unit
        }
    }

    private fun drawInteractMarker(cx: Int, cy: Int) {
        // Crisp glowing amber diamond bobbing above the nearby object
        buffer.fillRect(cx - 3, cy - 3, 6, 6, 0xFF1B1510.toInt())
        buffer.fillRect(cx - 2, cy - 2, 4, 4, 0xFFF2A649.toInt())
        buffer.fillRect(cx - 1, cy - 1, 2, 2, 0xFFFFEBAA.toInt())
    }

    private fun drawDustMotes(timeSec: Float, lightsOn: Boolean) {
        if (!lightsOn) return
        for (i in dustMotes.indices) {
            val (bx, by) = dustMotes[i]
            val mx = (bx + sin(timeSec * 0.6f + i) * 7f).toInt()
            val my = (by + cos(timeSec * 0.45f + i * 1.3f) * 5f).toInt()
            buffer.blendRect(mx, my, 1, 1, 0xFFFFE5A6.toInt(), 95)
        }
    }

    private fun drawExteriorRain(timeSec: Float, onlyOutsideCabin: Boolean) {
        val cl = CabinMap.CABIN_LEFT
        val cr = CabinMap.CABIN_RIGHT
        val ct = CabinMap.CABIN_TOP
        val cb = CabinMap.CABIN_BOTTOM
        for (drop in rainDrops) {
            val speed = drop[2]
            val rx = ((drop[0] + timeSec * 42f * speed) % buffer.width).toInt()
            val ry = ((drop[1] + timeSec * 140f * speed) % buffer.height).toInt()
            if (onlyOutsideCabin && rx in cl..cr && ry in ct..cb) continue
            buffer.blendLine(rx, ry, rx + 2, ry + 6, 0xFF9FB8D4.toInt(), 65)
        }
    }

    private fun applyCabinLighting(timeSec: Float, state: GameUiState) {
        val lightsOn = state.progress.lightsOn
        val isDay2 = state.prologue.isDay2 && !state.prologue.after907Return
        val night = (state.progress.nightMood || state.prologue.after907Return) && !isDay2

        // Base atmospheric grade (bright morning Day 2 vs dusk warm vs midnight cool dark)
        when {
            isDay2 -> buffer.applyTintMultiply(1.0f, 0.98f, 0.94f)
            !lightsOn && night -> buffer.applyTintMultiply(0.32f, 0.40f, 0.62f)
            !lightsOn -> buffer.applyTintMultiply(0.46f, 0.52f, 0.72f)
            night -> buffer.applyTintMultiply(0.76f, 0.78f, 0.90f)
            else -> buffer.applyTintMultiply(0.95f, 0.90f, 0.86f)
        }

        // Warm overhead lamp glow when switched on
        if (lightsOn) {
            val flicker = 0.93f + 0.07f * sin(timeSec * 6.5f) * cos(timeSec * 2.7f)
            buffer.addGlowCircle(240, 128, 128, 120, 78, 34, 0.44f * flicker)
        }

        // Fireplace crackling fire glow (SW corner wood stove)
        if (state.progress.stoveLit) {
            val stoveFlicker = 0.86f + 0.14f * sin(timeSec * 13.0f)
            buffer.addGlowCircle(141, 193, 72, 210, 96, 30, 0.58f * stoveFlicker)
        }
        // Kitchen oven warm glow when baking lasagna
        if (state.prologue.n2CasseroleInOven && !state.prologue.n2CasseroleBaked) {
            val ovenFlicker = 0.90f + 0.10f * sin(timeSec * 8.0f)
            buffer.addGlowCircle(339, 92, 38, 225, 130, 48, 0.36f * ovenFlicker)
        }

        // CB Radio subtle teal glow
        buffer.addGlowCircle(176, 72, 26, 40, 145, 130, 0.35f)
        // Computer CRT subtle screen glow
        if (state.prologue.rainbowUpdated || state.prologue.rainbowUnlocked) {
            buffer.addGlowCircle(202, 70, 32, 60, 150, 240, 0.44f)
        } else {
            buffer.addGlowCircle(202, 70, 24, 55, 155, 115, 0.25f)
        }

        // Jack's directional flashlight cone (always clearly visible when toggled ON and held!)
        if (state.flashlightOn && state.droppedItems.none { it.itemId == "flashlight" }) {
            val dirAngle = when (state.facing) {
                Direction.RIGHT -> 0f
                Direction.DOWN -> (PI / 2.0).toFloat()
                Direction.LEFT -> PI.toFloat()
                Direction.UP -> (-PI / 2.0).toFloat()
            }
            val oy = state.playerY - 12f
            val ox = state.playerX
            buffer.addFlashlightCone(
                ox = ox,
                oy = oy,
                dirAngle = dirAngle,
                range = 144f,
                halfSpreadRad = 0.48f,
                strength = if (lightsOn) 0.78f else 1.0f
            )
        }
    }

    private fun lerpInt(a: Int, b: Int, t: Float): Int = (a + (b - a) * t).toInt().coerceIn(0, 255)
}
