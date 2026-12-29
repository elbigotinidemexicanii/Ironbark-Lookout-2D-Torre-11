package com.example.game

import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Helper pixel-art renderer for the expanded highway landmarks (houses, gas station, diner),
 * live passing traffic (cars & campers), diner exterior parking lot, diner NPC customers,
 * meal/drink presentation, bathroom flush handle & towel dispenser, and ranger parking bay.
 */
object DinerAndRoadRenderer {

    fun drawTrafficVehicleTopDown(buf: PixelBuffer, v: TrafficVehicle, isNight: Boolean) {
        val cx = v.x.roundToInt()
        val cy = v.y.roundToInt()
        val w = if (v.isCamper) 28 else 22
        val h = if (v.isCamper) 48 else 34
        val left = cx - w / 2
        val top = cy - h / 2

        // Drop shadow
        buf.blendRect(left + 3, top + 3, w, h, 0xFF0A0D12.toInt(), 110)
        // Tires
        buf.fillRect(left - 2, top + 6, 3, 8, 0xFF14161A.toInt())
        buf.fillRect(left + w - 1, top + 6, 3, 8, 0xFF14161A.toInt())
        buf.fillRect(left - 2, top + h - 14, 3, 8, 0xFF14161A.toInt())
        buf.fillRect(left + w - 1, top + h - 14, 3, 8, 0xFF14161A.toInt())
        // Body
        buf.fillRect(left, top, w, h, v.color)
        buf.rectBorder(left, top, w, h, 0xFF1F2228.toInt())

        val goingDown = v.speed > 0f
        if (v.isCamper) {
            // Cream roof AC & stripe
            buf.fillRect(left + 5, top + 12, w - 10, 12, 0xFFF2ECE0.toInt())
            buf.rectBorder(left + 5, top + 12, w - 10, 12, 0xFF8C8575.toInt())
            buf.fillRect(left + 1, top + 6, 2, h - 12, 0xFF476944.toInt())
            buf.fillRect(left + w - 3, top + 6, 2, h - 12, 0xFF476944.toInt())
        } else {
            // Roof panel
            buf.fillRect(left + 3, top + 9, w - 6, h - 18, darken(v.color, 0.85f))
        }

        // Windshield & lights oriented by travel direction
        if (goingDown) {
            buf.fillRect(left + 3, top + h - 11, w - 6, 5, 0xFF283D4A.toInt())
            val hl = if (isNight) 0xFFFFF2A6.toInt() else 0xFFE6DFC8.toInt()
            buf.fillRect(left + 2, top + h - 2, 5, 2, hl)
            buf.fillRect(left + w - 7, top + h - 2, 5, 2, hl)
            buf.fillRect(left + 2, top, 5, 2, 0xFFD93E30.toInt())
            buf.fillRect(left + w - 7, top, 5, 2, 0xFFD93E30.toInt())
            if (isNight) {
                buf.addGlowCircle(left + 4, top + h + 3, 14, 210, 190, 120, 0.42f)
                buf.addGlowCircle(left + w - 4, top + h + 3, 14, 210, 190, 120, 0.42f)
            }
        } else {
            buf.fillRect(left + 3, top + 6, w - 6, 5, 0xFF283D4A.toInt())
            val hl = if (isNight) 0xFFFFF2A6.toInt() else 0xFFE6DFC8.toInt()
            buf.fillRect(left + 2, top, 5, 2, hl)
            buf.fillRect(left + w - 7, top, 5, 2, hl)
            buf.fillRect(left + 2, top + h - 2, 5, 2, 0xFFD93E30.toInt())
            buf.fillRect(left + w - 7, top + h - 2, 5, 2, 0xFFD93E30.toInt())
            if (isNight) {
                buf.addGlowCircle(left + 4, top - 3, 14, 210, 190, 120, 0.42f)
                buf.addGlowCircle(left + w - 4, top - 3, 14, 210, 190, 120, 0.42f)
            }
        }
    }

    fun drawTrafficVehicleSide(buf: PixelBuffer, v: TrafficVehicle, isNight: Boolean) {
        val x = v.x.roundToInt()
        val y = v.y.roundToInt()
        val w = if (v.isCamper) 68 else 46
        val h = if (v.isCamper) 26 else 18
        val left = x - w / 2
        val top = y - h

        buf.blendRect(left + 2, y - 2, w, 5, 0xFF0B0E12.toInt(), 110)
        buf.fillRect(left, top, w, h - 4, v.color)
        buf.rectBorder(left, top, w, h - 4, 0xFF1E2228.toInt())
        if (v.isCamper) {
            buf.fillRect(left + 2, top + 10, w - 4, 4, 0xFF4E6E46.toInt())
            buf.fillRect(left + 10, top + 4, 14, 6, 0xFF283D4A.toInt())
            buf.fillRect(left + 32, top + 4, 14, 6, 0xFF283D4A.toInt())
            buf.fillRect(left + 52, top + 4, 12, 8, 0xFF283D4A.toInt())
        } else {
            buf.fillRect(left + 8, top - 6, w - 18, 7, darken(v.color, 0.88f))
            buf.fillRect(left + 11, top - 5, w - 24, 5, 0xFF283D4A.toInt())
        }
        // Wheels
        buf.fillRect(left + 8, y - 6, 9, 7, 0xFF14161A.toInt())
        buf.fillRect(left + w - 17, y - 6, 9, 7, 0xFF14161A.toInt())
        buf.fillRect(left + 11, y - 4, 3, 3, 0xFF9EA6B2.toInt())
        buf.fillRect(left + w - 14, y - 4, 3, 3, 0xFF9EA6B2.toInt())
        // Lights
        val hl = if (isNight) 0xFFFFF2A6.toInt() else 0xFFEAE2C4.toInt()
        if (v.speed >= 0f) {
            buf.fillRect(left + w - 2, top + h - 10, 2, 4, hl)
            buf.fillRect(left, top + h - 10, 2, 4, 0xFFD93E30.toInt())
        } else {
            buf.fillRect(left, top + h - 10, 2, 4, hl)
            buf.fillRect(left + w - 2, top + h - 10, 2, 4, 0xFFD93E30.toInt())
        }
    }

    private const val LANDMARK_CYCLE = 1500
    private const val HOUSE1_OFFSET = 0
    private const val HOUSE2_OFFSET = 1120
    private const val GAS_OFFSET = 740

    private fun computeLandmarkYs(scroll: Float): Triple<Int, Int, Int> {
        val world = scroll.toInt()
        val h1y = ((world + HOUSE1_OFFSET).mod(LANDMARK_CYCLE)) - 130
        val h2y = ((world + HOUSE2_OFFSET).mod(LANDMARK_CYCLE)) - 130
        val gsY = ((world + GAS_OFFSET).mod(LANDMARK_CYCLE)) - 150
        return Triple(h1y, h2y, gsY)
    }

    fun isRightSideBlockedByLandmark(
        treeY: Int,
        scroll: Float,
        sawDinerPhase: Boolean,
        dinerApproachY: Float
    ): Boolean {
        val (h1y, h2y, gsY) = computeLandmarkYs(scroll)
        val dinerY = dinerApproachY.roundToInt()
        val dinerActive = sawDinerPhase && dinerY in -180..360
        if (dinerActive && treeY in (dinerY - 22)..(dinerY + 158)) return true
        if (treeY in (h1y - 18)..(h1y + 72)) return true
        if (treeY in (h2y - 18)..(h2y + 72)) return true
        if (treeY in (gsY - 20)..(gsY + 104)) return true
        return false
    }

    /**
     * Scrolls wooden houses -> gas station -> roadside diner along the highway right shoulder
     * locked to the exact 1.0x road/ground scroll speed so no building drifts or jumps.
     */
    fun drawApproachLandmarks(
        buf: PixelBuffer,
        scroll: Float,
        sawDinerPhase: Boolean,
        dinerApproachY: Float
    ) {
        val w = buf.width
        val h = buf.height
        val (h1y, h2y, gsY) = computeLandmarkYs(scroll)
        val dinerY = dinerApproachY.roundToInt()
        val dinerActive = sawDinerPhase && dinerY in -180..360

        fun overlapsDiner(top: Int, bottom: Int): Boolean {
            if (!dinerActive) return false
            return bottom >= dinerY - 24 && top <= dinerY + 152
        }

        // Fixed roadside houses & gas station grounded at exact 1.0x road speed
        if (h1y in -90..(h + 20) && !overlapsDiner(h1y, h1y + 56)) {
            drawSmallHouse(buf, 354, h1y, 0xFF7D5D46.toInt(), 0xFF473124.toInt())
        }
        if (h2y in -90..(h + 20) && !overlapsDiner(h2y, h2y + 56)) {
            drawSmallHouse(buf, 362, h2y, 0xFF5D6B73.toInt(), 0xFF343D42.toInt())
        }
        if (gsY in -120..(h + 30) && !overlapsDiner(gsY, gsY + 90)) {
            drawGasStationTopDown(buf, 348, gsY)
        }

        // Approaching diner parking lot apron & red-roof diner moving locked with the road
        if (dinerActive) {
            buf.fillRect(334, dinerY + 46, w - 334, 92, 0xFF484E57.toInt()) // asphalt apron
            buf.fillRect(352, dinerY, 108, 48, 0xFF9E3F35.toInt()) // diner building
            buf.fillRect(350, dinerY - 4, 112, 12, 0xFFD9C9A8.toInt()) // roof trim
            buf.fillRect(362, dinerY + 12, 88, 12, 0xFFE8A44A.toInt()) // glowing windows
            buf.fillRect(368, dinerY + 60, 44, 18, 0xFF3B668C.toInt()) // parked blue car
            buf.fillRect(422, dinerY + 86, 44, 18, 0xFF7D3A34.toInt()) // parked red car
        }
    }

    private fun drawSmallHouse(buf: PixelBuffer, x: Int, y: Int, wall: Int, roof: Int) {
        buf.blendRect(x + 4, y + 6, 76, 56, 0xFF141812.toInt(), 90)
        buf.fillRect(x, y, 74, 52, wall)
        buf.fillRect(x - 3, y - 3, 80, 26, roof)
        buf.rectBorder(x, y, 74, 52, 0xFF281F1A.toInt())
        buf.fillRect(x + 12, y + 28, 16, 12, 0xFF9CC2D6.toInt())
        buf.fillRect(x + 44, y + 28, 16, 12, 0xFF9CC2D6.toInt())
        buf.fillRect(x + 31, y + 36, 12, 16, 0xFF4A2E1E.toInt())
        // Gravel driveway connecting toward road
        buf.fillRect(x - 16, y + 34, 16, 18, 0xFF9C8462.toInt())
    }

    private fun drawGasStationTopDown(buf: PixelBuffer, x: Int, y: Int) {
        // Paved gas apron
        buf.fillRect(x - 14, y - 8, 134, 96, 0xFF565B63.toInt())
        // White & red fuel canopy
        buf.fillRect(x + 6, y + 6, 86, 52, 0xFFEAE5DC.toInt())
        buf.fillRect(x + 6, y + 6, 86, 8, 0xFFBF3B32.toInt())
        buf.fillRect(x + 6, y + 50, 86, 8, 0xFFBF3B32.toInt())
        buf.rectBorder(x + 6, y + 6, 86, 52, 0xFF3A3630.toInt())
        // Fuel pump islands underneath
        buf.fillRect(x + 22, y + 26, 12, 12, 0xFFCC4B3E.toInt())
        buf.fillRect(x + 58, y + 26, 12, 12, 0xFFCC4B3E.toInt())
        // Mini-mart shack behind canopy
        buf.fillRect(x + 98, y + 4, 28, 62, 0xFFD6CBB8.toInt())
        buf.rectBorder(x + 98, y + 4, 28, 62, 0xFF363029.toInt())
        // Price pole sign
        buf.fillRect(x - 6, y + 66, 14, 18, 0xFFBF3B32.toInt())
        buf.fillRect(x - 4, y + 69, 10, 6, 0xFFFFE58A.toInt())
    }

    fun renderDinerExterior(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        val w = buf.width
        val h = buf.height

        // Sky strip + sunny forest behind the diner
        buf.clear(0xFF476B3C.toInt())
        buf.fillRect(0, 0, w, 40, 0xFF6B9EC4.toInt())
        buf.fillRect(0, 26, w, 18, 0xFF8AB5D4.toInt())
        for (i in 0..14) {
            core.drawPineSilhouettePublic(i * 34 + 6, 62, 42 + (i % 3) * 8, 0xFF234224.toInt())
        }

        // Asphalt parking lot
        buf.fillRect(0, 82, w, 130, 0xFF4B5159.toInt())
        buf.fillRect(0, 82, w, 6, 0xFF8F8B82.toInt()) // sidewalk curb

        // Painted parking space lines
        val lineCol = 0xFFE8E2D0.toInt()
        for (lx in listOf(46, 118, 190, 288, 382)) {
            buf.fillRect(lx, 104, 3, 60, lineCol)
        }
        buf.fillRect(46, 104, 340, 3, lineCol)

        // Glowing target parking bay for Jack's camper
        val bay = PrologueMaps.DINER_EXT_PARKING_BAY
        val pulse = 0.55f + 0.45f * sin(timeSec * 4.5f)
        if (!state.prologue.parkedAtDiner || state.drivingInLot) {
            buf.blendRect(bay.x.toInt(), bay.y.toInt(), bay.w.toInt(), bay.h.toInt(), 0xFFF2B644.toInt(), (45 + pulse * 55).toInt())
            buf.rectBorder(bay.x.toInt(), bay.y.toInt(), bay.w.toInt(), bay.h.toInt(), 0xFFFFD978.toInt())
        }

        // Diner building storefront
        val b = PrologueMaps.DINER_EXT_BUILDING
        val bx = b.x.toInt()
        val by = b.y.toInt()
        buf.fillRect(bx, by, b.w.toInt(), b.h.toInt(), 0xFFE8DAC0.toInt())
        buf.fillRect(bx - 6, by - 4, b.w.toInt() + 12, 18, 0xFFBF3B32.toInt()) // retro red roof awning
        buf.fillRect(bx - 6, by + 10, b.w.toInt() + 12, 4, 0xFFF2EAE0.toInt())
        buf.fillRect(bx, by + 44, b.w.toInt(), 20, 0xFF3E7A78.toInt()) // turquoise wainscot
        buf.rectBorder(bx, by, b.w.toInt(), b.h.toInt(), 0xFF2B221D.toInt())
        // Diner roof sign
        buf.fillRect(bx + 76, by - 14, 100, 14, 0xFF2B1C1A.toInt())
        buf.fillRect(bx + 80, by - 10, 92, 6, 0xFFFFA84A.toInt())
        // Windows
        for (wx in listOf(bx + 14, bx + 54, bx + 158, bx + 198)) {
            buf.fillRect(wx, by + 22, 32, 24, 0xFF8AB5D4.toInt())
            buf.fillRect(wx + 2, by + 24, 8, 12, 0xFFC5E3F5.toInt())
            buf.rectBorder(wx, by + 22, 32, 24, 0xFF382D26.toInt())
        }
        // Entrance glass door
        buf.fillRect(222, by + 24, 36, 40, 0xFF5D8AA6.toInt())
        buf.rectBorder(222, by + 24, 36, 40, 0xFF243038.toInt())
        buf.fillRect(249, by + 44, 4, 4, 0xFFE6BA55.toInt())

        // Depth-sort parked cars, Jack's camper, and Jack on foot so Jack never draws on top of a vehicle
        data class LotSprite(val sortY: Float, val draw: () -> Unit)
        val lotDrawables = mutableListOf<LotSprite>()
        lotDrawables.add(LotSprite(PrologueMaps.DINER_EXT_PARKED_CAR_1.bottom) {
            drawParkedCarSide(buf, PrologueMaps.DINER_EXT_PARKED_CAR_1, 0xFF3D6894.toInt())
        })
        lotDrawables.add(LotSprite(PrologueMaps.DINER_EXT_PARKED_CAR_2.bottom) {
            drawParkedCarSide(buf, PrologueMaps.DINER_EXT_PARKED_CAR_2, 0xFF8F3E38.toInt())
        })
        lotDrawables.add(LotSprite(PrologueMaps.DINER_EXT_PARKED_CAR_3.bottom) {
            drawParkedCarSide(buf, PrologueMaps.DINER_EXT_PARKED_CAR_3, 0xFF6B7866.toInt())
        })
        val camperFeetY = state.camperLotY + 18f
        lotDrawables.add(LotSprite(camperFeetY) {
            drawCamperExteriorSide(buf, state.camperLotX.roundToInt(), state.camperLotY.roundToInt())
        })
        if (!state.drivingInLot) {
            core.drawDroppedItemsPublic(state)
            lotDrawables.add(LotSprite(state.playerY) {
                core.drawJackSpritePublic(
                    x = state.playerX.roundToInt(),
                    y = state.playerY.roundToInt(),
                    facing = state.facing,
                    isMoving = state.isMoving,
                    isStealth = state.isStealth,
                    flashlightOn = state.flashlightOn,
                    timeSec = timeSec,
                    holdingBearSpray = state.prologue.hasBearSpray && state.droppedItems.none { it.itemId == "bear_spray" },
                    sprayMistTimer = state.sprayMistTimer
                )
            })
        }
        lotDrawables.sortedBy { it.sortY }.forEach { it.draw() }

        // Busy afternoon highway running along the bottom with passing cars & campers
        buf.fillRect(0, 210, w, 60, 0xFF343940.toInt())
        buf.fillRect(0, 210, w, 3, 0xFFD9D5C5.toInt())
        buf.fillRect(0, 266, w, 3, 0xFFD9D5C5.toInt())
        val dashOffset = ((timeSec * 36f).toInt()) % 36
        for (dx in -36 until w + 36 step 36) {
            buf.fillRect(dx - dashOffset, 238, 18, 3, 0xFFE6B645.toInt())
        }
        for (v in state.trafficVehicles) {
            drawTrafficVehicleSide(buf, v, isNight = false)
        }

        // Interaction marker when on foot
        if (!state.drivingInLot && state.activeDialogue == null && state.activeChoice == null) {
            state.nearbyInteractable?.let { target ->
                val mx = (target.zone.centerX + target.promptOffsetX).roundToInt()
                val my = (target.zone.centerY + target.promptOffsetY + sin(timeSec * 5f) * 1.8f).roundToInt()
                core.drawInteractMarkerPublic(mx, my)
            }
        }

        // Warm late-afternoon sunlight wash
        buf.blendRect(0, 0, w, h, 0xFFFFDDA6.toInt(), 18)
        if (!state.drivingInLot && state.flashlightOn) {
            val dirAngle = when (state.facing) {
                Direction.RIGHT -> 0f
                Direction.DOWN -> (kotlin.math.PI / 2.0).toFloat()
                Direction.LEFT -> kotlin.math.PI.toFloat()
                Direction.UP -> (-kotlin.math.PI / 2.0).toFloat()
            }
            buf.addFlashlightCone(state.playerX, state.playerY - 12f, dirAngle, 138f, 0.45f, 0.65f)
        }
    }

    private fun drawParkedCarSide(buf: PixelBuffer, r: PixelRect, color: Int) {
        val x = r.x.toInt()
        val y = r.y.toInt()
        val w = r.w.toInt()
        val h = r.h.toInt()
        buf.blendRect(x + 2, y + h - 4, w, 6, 0xFF0E1217.toInt(), 120)
        buf.fillRect(x, y + 8, w, h - 14, color)
        buf.fillRect(x + 10, y, w - 22, 11, darken(color, 0.88f))
        buf.fillRect(x + 14, y + 2, w - 30, 7, 0xFF2B414F.toInt())
        buf.rectBorder(x, y + 8, w, h - 14, 0xFF1E2228.toInt())
        buf.fillRect(x + 8, y + h - 9, 11, 9, 0xFF14161A.toInt())
        buf.fillRect(x + w - 19, y + h - 9, 11, 9, 0xFF14161A.toInt())
    }

    fun drawCamperExteriorSide(buf: PixelBuffer, cx: Int, cy: Int) {
        val x = cx - 42
        val y = cy - 20
        buf.blendRect(x + 2, y + 36, 86, 6, 0xFF0B0E12.toInt(), 130)
        buf.fillRect(x, y, 84, 36, 0xFFE5DAC2.toInt())
        buf.rectBorder(x, y, 84, 36, 0xFF2B2822.toInt())
        buf.fillRect(x, y + 18, 84, 7, 0xFF536E48.toInt())
        buf.fillRect(x + 56, y + 5, 20, 12, 0xFF283E4A.toInt())
        buf.fillRect(x + 12, y + 6, 18, 9, 0xFF283E4A.toInt())
        buf.fillRect(x + 14, y + 31, 13, 9, 0xFF16181C.toInt())
        buf.fillRect(x + 58, y + 31, 13, 9, 0xFF16181C.toInt())
        buf.fillRect(x + 80, y + 20, 4, 6, 0xFFFFE594.toInt())
        buf.fillRect(x, y + 20, 3, 6, 0xFFD93E30.toInt())
    }

    fun drawDinerCustomer(buf: PixelBuffer, x: Int, y: Int, shirtColor: Int, hairColor: Int, timeSec: Float, phase: Float) {
        val bob = if (sin(timeSec * 2.1f + phase) > 0.65f) -1 else 0
        // Seated facing up on a red bar stool (back visible, bent legs beneath cushion)
        buf.fillRect(x - 4, y + 1, 3, 4, 0xFF2B3542.toInt()) // left leg
        buf.fillRect(x + 1, y + 1, 3, 4, 0xFF2B3542.toInt()) // right leg
        buf.fillRect(x - 4, y + 4, 3, 2, 0xFF1A1614.toInt()) // left boot
        buf.fillRect(x + 1, y + 4, 3, 2, 0xFF1A1614.toInt()) // right boot
        buf.fillRect(x - 5, y - 4, 10, 5, 0xFF2B3542.toInt()) // seated hips on stool
        buf.fillRect(x - 5, y - 13 + bob, 10, 10, shirtColor) // back/torso
        buf.fillRect(x - 7, y - 12 + bob, 2, 6, shirtColor) // left arm resting forward
        buf.fillRect(x + 5, y - 12 + bob, 2, 6, shirtColor) // right arm resting forward
        buf.fillRect(x - 4, y - 20 + bob, 8, 7, hairColor) // back of head facing counter
        buf.fillRect(x - 3, y - 14 + bob, 6, 2, 0xFFE2B48E.toInt()) // neck
    }

    fun drawNpcSideTableWithCustomers(buf: PixelBuffer, r: PixelRect, timeSec: Float) {
        val x = r.x.toInt()
        val y = r.y.toInt()
        val w = r.w.toInt()
        val h = r.h.toInt()
        val cx = x + w / 2

        // Upper chair back + seated Customer 3 ("Cliente") facing DOWN toward table
        buf.fillRect(cx - 7, y - 14, 14, 12, 0xFF8F342D.toInt())
        buf.rectBorder(cx - 7, y - 14, 14, 12, 0xFF3E1915.toInt())
        val bobTop = if (sin(timeSec * 2.1f + 3.1f) > 0.65f) -1 else 0
        buf.fillRect(cx - 5, y - 8 + bobTop, 10, 9, 0xFF5D784B.toInt())
        buf.fillRect(cx - 7, y - 6 + bobTop, 2, 6, 0xFF5D784B.toInt())
        buf.fillRect(cx + 5, y - 6 + bobTop, 2, 6, 0xFF5D784B.toInt())
        buf.fillRect(cx - 4, y - 16 + bobTop, 8, 8, 0xFFE2B48E.toInt())
        buf.fillRect(cx - 5, y - 18 + bobTop, 10, 4, 0xFF6B655B.toInt())
        buf.fillRect(cx - 2, y - 13 + bobTop, 1, 2, 0xFF1A1412.toInt())
        buf.fillRect(cx + 1, y - 13 + bobTop, 1, 2, 0xFF1A1412.toInt())

        // Formica table top with two mugs & a plate
        buf.blendRect(x + 2, y + h - 2, w, 4, 0xFF0E1014.toInt(), 90)
        buf.fillRect(x, y, w, h, 0xFFEAE2D0.toInt())
        buf.rectBorder(x, y, w, h, 0xFF6B655B.toInt())
        buf.fillRect(cx - 10, y + 4, 8, 6, 0xFFFFFFFF.toInt()) // plate
        buf.fillRect(cx - 8, y + 5, 4, 4, 0xFFB86E35.toInt()) // burger/toast
        buf.fillRect(cx + 4, y + 5, 5, 5, 0xFFF2ECE0.toInt()) // top coffee mug
        buf.fillRect(cx - 6, y + 14, 5, 5, 0xFFF2ECE0.toInt()) // bottom coffee mug

        // Bottom chair + ambient seated diner patron facing UP toward table
        val by = y + h
        buf.fillRect(cx - 7, by + 2, 14, 10, 0xFF8F342D.toInt())
        buf.rectBorder(cx - 7, by + 2, 14, 10, 0xFF3E1915.toInt())
        val bobBot = if (sin(timeSec * 1.9f + 1.2f) > 0.7f) -1 else 0
        buf.fillRect(cx - 4, by + 9, 3, 5, 0xFF28303B.toInt())
        buf.fillRect(cx + 1, by + 9, 3, 5, 0xFF28303B.toInt())
        buf.fillRect(cx - 5, by - 1 + bobBot, 10, 9, 0xFF6E5338.toInt())
        buf.fillRect(cx - 4, by - 8 + bobBot, 8, 7, 0xFF2B221D.toInt())
        buf.fillRect(cx - 3, by - 2 + bobBot, 6, 2, 0xFFE2B48E.toInt())
    }

    fun drawMealAndDrinkOnBooth(buf: PixelBuffer, r: PixelRect, drinkOrdered: String?) {
        val x = r.x.toInt()
        val y = r.y.toInt()
        // Plate with food
        buf.fillRect(x + 15, y + 14, 15, 10, 0xFFFFFFFF.toInt())
        buf.fillRect(x + 18, y + 16, 9, 6, 0xFFB86E35.toInt())
        // Drink cup colored by choice!
        val cupColor = when {
            drinkOrdered?.contains("Coca", ignoreCase = true) == true -> 0xFFB82B2B.toInt()
            drinkOrdered?.contains("Slush", ignoreCase = true) == true -> 0xFFE86A92.toInt()
            else -> 0xFFF2ECE0.toInt()
        }
        buf.fillRect(x + 34, y + 15, 7, 8, cupColor)
        buf.fillRect(x + 36, y + 12, 2, 4, 0xFFEAE2D0.toInt()) // straw
    }

    fun drawBathroomFlushAndTowel(buf: PixelBuffer, state: GameUiState) {
        // Flush handle next to urinal/toilet
        val flushColor = if (state.prologue.flushed) 0xFF68B07B.toInt() else 0xFFE6BA55.toInt()
        buf.fillRect(228, 96, 12, 4, flushColor)
        buf.rectBorder(228, 96, 12, 4, 0xFF2B2822.toInt())

        // Paper towel dispenser below sink on right wall
        val towelColor = if (state.prologue.handsDried) 0xFFA2D4AE.toInt() else 0xFFF0EDE6.toInt()
        buf.fillRect(290, 156, 20, 14, towelColor)
        buf.rectBorder(290, 156, 20, 14, 0xFF475753.toInt())
        buf.fillRect(294, 168, 12, 5, 0xFFFFFFFF.toInt()) // hanging paper towel
    }

    private fun darken(color: Int, factor: Float): Int {
        val a = (color ushr 24) and 0xFF
        val r = (((color ushr 16) and 0xFF) * factor).toInt().coerceIn(0, 255)
        val g = (((color ushr 8) and 0xFF) * factor).toInt().coerceIn(0, 255)
        val b = ((color and 0xFF) * factor).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
