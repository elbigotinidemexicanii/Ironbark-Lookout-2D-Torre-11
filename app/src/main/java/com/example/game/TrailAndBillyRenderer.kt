package com.example.game

import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pixel-art renderer for the updated Billy Ranger Office & Night Forest Trail:
 * - Brown suitcase visibly carried in Jack's hand
 * - Wooden bulletin board kiosk outside Billy's office with 3 missing-persons posters
 * - Desk computer CRT monitor in Billy's office
 * - Night Trail Bridge over flowing creek + fenced-off signal/radio tower with warning posts
 * - Crossroads fork with dual-arrow signpost (Left: Ironbark Tower 11 / Lacey Trail, Right: Gold Creek Trail)
 * - Rustic wooden outhouse next to Tower 11 base
 */
object TrailAndBillyRenderer {

    fun drawSuitcaseInHand(buf: PixelBuffer, px: Int, py: Int, facing: Direction) {
        val sx = when (facing) {
            Direction.LEFT -> px - 12
            Direction.RIGHT -> px + 4
            Direction.UP -> px + 5
            Direction.DOWN -> px - 11
        }
        val sy = py - 10
        // Handle
        buf.fillRect(sx + 2, sy - 2, 4, 2, 0xFF2B1C12.toInt())
        // Leather case body
        buf.fillRect(sx, sy, 8, 7, 0xFF7D4B2A.toInt())
        buf.rectBorder(sx, sy, 8, 7, 0xFF2E1A0E.toInt())
        // Brass clasps & strap
        buf.fillRect(sx + 1, sy + 1, 2, 1, 0xFFE6BA53.toInt())
        buf.fillRect(sx + 5, sy + 1, 2, 1, 0xFFE6BA53.toInt())
        buf.fillRect(sx + 3, sy + 3, 2, 1, 0xFF52301A.toInt())
    }

    fun drawRangerBulletinBoard(buf: PixelBuffer, highlight: Boolean, timeSec: Float) {
        val b = PrologueMaps.RANGER_BULLETIN
        val x = b.x.toInt()
        val y = b.y.toInt()
        val w = b.w.toInt()
        // Shadow
        buf.blendRect(x + 2, y + 26, w, 6, 0xFF060A0D.toInt(), 120)
        // Wooden support posts
        buf.fillRect(x + 4, y + 6, 5, 24, 0xFF4A311E.toInt())
        buf.fillRect(x + w - 9, y + 6, 5, 24, 0xFF4A311E.toInt())
        // Cork board backing frame
        buf.fillRect(x, y, w, 22, 0xFF5E3E26.toInt())
        buf.fillRect(x + 3, y + 3, w - 6, 16, 0xFF9E7B52.toInt())
        buf.rectBorder(x, y, w, 22, 0xFF281A0E.toInt())
        // Small wooden roof overhang
        buf.fillRect(x - 3, y - 4, w + 6, 5, 0xFF3A2414.toInt())

        // General park flyer + 3 small missing-persons posters with red headers!
        buf.fillRect(x + 6, y + 5, 11, 12, 0xFFE8E0C8.toInt()) // park rules flyer
        buf.fillRect(x + 8, y + 8, 7, 1, 0xFF364730.toInt())
        buf.fillRect(x + 8, y + 11, 6, 1, 0xFF364730.toInt())

        for (i in 0..2) {
            val px = x + 21 + i * 14
            buf.fillRect(px, y + 5, 11, 13, 0xFFF2EAD9.toInt())
            buf.fillRect(px, y + 5, 11, 2, 0xFFB0342A.toInt()) // red MISSING header
            buf.fillRect(px + 2, y + 8, 7, 6, 0xFF594B3E.toInt()) // tiny silhouette portrait
        }

        if (highlight) {
            val pulse = 0.5f + 0.5f * sin(timeSec * 4.5f)
            buf.addGlowCircle(x + w / 2, y + 10, 32, 220, 175, 95, 0.28f + pulse * 0.16f)
        }
    }

    fun drawOfficeComputer(buf: PixelBuffer, isChecking: Boolean, timeSec: Float) {
        val d = PrologueMaps.OFFICE_DESK
        val cx = d.x.toInt() + 26
        val cy = d.y.toInt() + 2
        // Monitor casing
        buf.fillRect(cx, cy, 18, 12, 0xFF2B2F36.toInt())
        val screenColor = if (isChecking && sin(timeSec * 14f) > 0f) 0xFF72E0A8.toInt() else 0xFF367A5A.toInt()
        buf.fillRect(cx + 2, cy + 2, 14, 8, screenColor)
        // Tiny blinking terminal lines
        buf.fillRect(cx + 4, cy + 4, 8, 1, 0xFFD9FFE8.toInt())
        buf.fillRect(cx + 4, cy + 6, 6, 1, 0xFFD9FFE8.toInt())
        // Keyboard strip
        buf.fillRect(cx + 2, cy + 13, 14, 4, 0xFF8C8D91.toInt())
        if (isChecking) {
            buf.addGlowCircle(cx + 9, cy + 6, 26, 95, 225, 165, 0.42f)
        }
    }

    fun renderTrailBridge(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        val w = buf.width
        val h = buf.height
        buf.clear(0xFF091211.toInt())

        // Dense tall pine silhouettes top & bottom
        for (i in 0..14) {
            core.drawPineSilhouettePublic(i * 34 + 2, 74, 46 + (i % 3) * 10, 0xFF050B0B.toInt())
            core.drawPineSilhouettePublic(i * 34 + 14, h + 14, 52 + ((i + 1) % 3) * 10, 0xFF040909.toInt())
        }

        // Flowing dark mountain creek cutting north-south around x=126..182
        val creekX = 126
        val creekW = 54
        buf.fillRect(creekX, 0, creekW, h, 0xFF142A3A.toInt())
        buf.fillRect(creekX + 6, 0, creekW - 12, h, 0xFF1B3A4E.toInt())
        // Animated water shimmer ripples flowing down
        val ripOff = ((timeSec * 22f).toInt()) % 24
        for (ry in -24 until h + 24 step 24) {
            buf.fillRect(creekX + 12, ry + ripOff, 10, 2, 0xFF477894.toInt())
            buf.fillRect(creekX + 28, ry + ripOff + 10, 12, 2, 0xFF3E6C87.toInt())
        }

        // Winding dirt trail left & right
        buf.fillRect(0, 128, w, 46, 0xFF3E3428.toInt())
        buf.fillRect(0, 134, w, 34, 0xFF4D4031.toInt())

        // Small wooden footbridge spanning the creek!
        val bx = creekX - 10
        val bw = creekW + 20
        buf.fillRect(bx, 126, bw, 50, 0xFF543822.toInt())
        buf.rectBorder(bx, 126, bw, 50, 0xFF24160C.toInt())
        for (px in bx + 4 until (bx + bw - 2) step 8) {
            buf.fillRect(px, 128, 6, 46, 0xFF704D32.toInt())
            buf.fillRect(px + 6, 128, 2, 46, 0xFF2B1C12.toInt())
        }
        // Bridge handrails
        buf.fillRect(bx, 124, bw, 4, 0xFF8C6340.toInt())
        buf.fillRect(bx, 174, bw, 4, 0xFF8C6340.toInt())

        // Fenced-off Signal / Radio Tower with warning tape so nobody touches it!
        val f = PrologueMaps.TRAIL_SIGNAL_FENCE
        val fx = f.x.toInt()
        val fy = f.y.toInt()
        val fw = f.w.toInt()
        val fh = f.h.toInt()
        buf.fillRect(fx, fy, fw, fh, 0xFF282B2E.toInt()) // concrete pad
        // Chain-link hazard perimeter fence
        buf.rectBorder(fx, fy, fw, fh, 0xFF8E96A0.toInt())
        buf.rectBorder(fx + 2, fy + 2, fw - 4, fh - 4, 0xFFE6B645.toInt()) // yellow caution band
        for (px in fx until fx + fw step 14) {
            buf.fillRect(px, fy - 2, 3, 6, 0xFF4F555E.toInt())
            buf.fillRect(px, fy + fh - 4, 3, 6, 0xFF4F555E.toInt())
        }
        // Tall metal lattice signal tower + red blinking aviation beacon
        val tx = fx + fw / 2
        val ty = fy + fh / 2
        buf.fillRect(tx - 14, ty - 2, 28, 12, 0xFF3A414A.toInt()) // steel base box
        buf.fillRect(tx - 4, ty - 56, 8, 56, 0xFF6B7480.toInt())
        buf.fillRect(tx - 12, ty - 34, 24, 3, 0xFF565E69.toInt())
        buf.fillRect(tx - 8, ty - 48, 16, 3, 0xFF565E69.toInt())
        val blink = sin(timeSec * 4.2f) > 0.1f
        buf.fillRect(tx - 2, ty - 60, 4, 4, if (blink) 0xFFFF4238.toInt() else 0xFF5E1B18.toInt())
        // Warning sign on fence front
        buf.fillRect(tx - 10, fy + fh - 9, 20, 9, 0xFFE6B645.toInt())
        buf.fillRect(tx - 7, fy + fh - 6, 14, 3, 0xFF1A1814.toInt())

        // Player & suitcase
        core.drawDroppedItemsPublic(state)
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
        if (state.carryingSuitcase) {
            drawSuitcaseInHand(buf, state.playerX.roundToInt(), state.playerY.roundToInt(), state.facing)
        }

        // Interaction marker
        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                val mx = (target.zone.centerX + target.promptOffsetX).roundToInt()
                val my = (target.zone.centerY + target.promptOffsetY + sin(timeSec * 5f) * 1.8f).roundToInt()
                core.drawInteractMarkerPublic(mx, my)
            }
        }

        // Deep night tint + red signal beacon glow + Jack's flashlight cone!
        buf.applyTintMultiply(0.30f, 0.37f, 0.56f)
        if (blink) {
            buf.addGlowCircle(tx, ty - 58, 36, 220, 50, 42, 0.65f)
        }
        buf.addGlowCircle(creekX + creekW / 2, 150, 48, 85, 130, 165, 0.25f)
        if (state.flashlightOn) drawFlashlightCone(buf, state)
        core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
    }

    fun renderTrailCrossroads(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        val w = buf.width
        val h = buf.height
        buf.clear(0xFF081010.toInt())

        // Dense forest border
        for (i in 0..14) {
            core.drawPineSilhouettePublic(i * 34 + 4, 62, 48 + (i % 3) * 10, 0xFF050A0A.toInt())
            core.drawPineSilhouettePublic(i * 34 + 12, h + 12, 50 + ((i + 1) % 3) * 10, 0xFF040808.toInt())
        }

        // Incoming path from bottom center
        buf.fillRect(216, 152, 48, h - 152, 0xFF3E3428.toInt())
        buf.fillRect(222, 154, 36, h - 154, 0xFF4D4031.toInt())

        // Fork left: Ironbark Tower 11 (170ft) / Lacey Trail (3.2 mi)
        buf.fillRect(0, 126, 240, 44, 0xFF3E3428.toInt())
        buf.fillRect(0, 132, 236, 32, 0xFF4D4031.toInt())

        // Fork right: Gold Creek Trail (0.4 mi)
        buf.fillRect(240, 128, w - 240, 42, 0xFF3B3025.toInt())
        buf.fillRect(242, 134, w - 242, 30, 0xFF473A2C.toInt())

        // Central wooden dual-arrow signpost!
        val cx = 240
        val cy = 128
        buf.fillRect(cx - 3, cy - 34, 6, 48, 0xFF4A311E.toInt())
        // Left arrow plaque (Ironbark Tower 11)
        buf.fillRect(cx - 48, cy - 32, 46, 14, 0xFF6E4B2E.toInt())
        buf.fillRect(cx - 54, cy - 29, 6, 8, 0xFF6E4B2E.toInt()) // arrow tip left
        buf.rectBorder(cx - 48, cy - 32, 46, 14, 0xFF281A0E.toInt())
        buf.fillRect(cx - 44, cy - 27, 36, 2, 0xFFF2EAD9.toInt())
        buf.fillRect(cx - 44, cy - 23, 28, 2, 0xFFE6BA53.toInt())

        // Right arrow plaque (Gold Creek Trail)
        buf.fillRect(cx + 2, cy - 16, 44, 12, 0xFF63442B.toInt())
        buf.fillRect(cx + 46, cy - 13, 6, 6, 0xFF63442B.toInt()) // arrow tip right
        buf.rectBorder(cx + 2, cy - 16, 44, 12, 0xFF281A0E.toInt())
        buf.fillRect(cx + 6, cy - 11, 34, 2, 0xFFEAE2CE.toInt())

        // Player & suitcase
        core.drawDroppedItemsPublic(state)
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
        if (state.carryingSuitcase) {
            drawSuitcaseInHand(buf, state.playerX.roundToInt(), state.playerY.roundToInt(), state.facing)
        }

        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                val mx = (target.zone.centerX + target.promptOffsetX).roundToInt()
                val my = (target.zone.centerY + target.promptOffsetY + sin(timeSec * 5f) * 1.8f).roundToInt()
                core.drawInteractMarkerPublic(mx, my)
            }
        }

        buf.applyTintMultiply(0.30f, 0.37f, 0.56f)
        buf.addGlowCircle(cx, cy - 18, 44, 195, 145, 78, 0.34f)
        if (state.flashlightOn) drawFlashlightCone(buf, state)
        core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
    }

    fun drawTowerOuthouse(buf: PixelBuffer, highlight: Boolean = false, timeSec: Float = 0f) {
        val o = PrologueMaps.BASE_OUTHOUSE
        val x = o.x.toInt()
        val y = o.y.toInt()
        val w = o.w.toInt()
        val h = o.h.toInt()
        buf.blendRect(x + 4, y + h - 4, w, 7, 0xFF04060A.toInt(), 140)
        // Rustic blue-teal portable toilet / outhouse walls
        buf.fillRect(x, y + 6, w, h - 6, 0xFF3E6C7A.toInt())
        for (px in x + 6 until x + w - 2 step 8) {
            buf.fillRect(px, y + 6, 1, h - 6, 0xFF284752.toInt())
        }
        // Slanted roof
        buf.fillRect(x - 4, y, w + 8, 12, 0xFF537D8A.toInt())
        buf.rectBorder(x - 4, y, w + 8, 12, 0xFF1F363D.toInt())
        buf.rectBorder(x, y + 6, w, h - 6, 0xFF1A2D33.toInt())
        // Door with tiny vent cutout
        buf.fillRect(x + 12, y + 14, 22, 32, 0xFF4A7E8E.toInt())
        buf.rectBorder(x + 12, y + 14, 22, 32, 0xFF1A2D33.toInt())
        buf.fillRect(x + 18, y + 19, 10, 4, 0xFF182429.toInt()) // vent
        buf.fillRect(x + 30, y + 30, 3, 2, 0xFFE6BA53.toInt()) // latch
        if (highlight) {
            val pulse = 0.5f + 0.5f * sin(timeSec * 4.6f)
            buf.addGlowCircle(x + w / 2, y + h / 2, 34, 105, 200, 225, 0.25f + pulse * 0.16f)
        }
    }

    /**
     * Draws the industrial Generator P 2500 on the right side of the Tower 11 clearing.
     */
    fun drawGeneratorP2500(
        buf: PixelBuffer,
        needsFuel: Boolean,
        isRunning: Boolean,
        timeSec: Float
    ) {
        val g = PrologueMaps.BASE_GENERATOR
        val x = g.x.toInt()
        val y = g.y.toInt()
        val w = g.w.toInt()
        val h = g.h.toInt()
        val vib = if (isRunning && sin(timeSec * 42f) > 0.3f) -1 else 0

        // Shadow & concrete pad
        buf.blendRect(x + 2, y + h - 3, w, 7, 0xFF04060A.toInt(), 155)
        buf.fillRect(x - 2, y + h - 6, w + 4, 6, 0xFF3A3F45.toInt())
        // Tubular black steel roll-cage frame
        buf.fillRect(x, y + 2 + vib, w, h - 5, 0xFF1E2228.toInt())
        buf.rectBorder(x, y + 2 + vib, w, h - 5, 0xFF424A54.toInt())
        // Red fuel tank top & gas cap
        buf.fillRect(x + 3, y + 3 + vib, w - 6, 7, 0xFFB83529.toInt())
        buf.fillRect(x + 12, y + 1 + vib, 6, 3, 0xFF282C32.toInt())
        buf.rectBorder(x + 3, y + 3 + vib, w - 6, 7, 0xFF5C1913.toInt())
        // Engine vents & front control panel
        buf.fillRect(x + 3, y + 11 + vib, 14, 12, 0xFF4D545E.toInt())
        for (vy in y + 13 + vib..y + 20 + vib step 2) {
            buf.fillRect(x + 5, vy, 10, 1, 0xFF23272C.toInt())
        }
        // Control panel ("P 2500" tiny pixel plate)
        buf.fillRect(x + 19, y + 11 + vib, 12, 12, 0xFF252A30.toInt())
        buf.fillRect(x + 21, y + 14 + vib, 8, 2, 0xFFEAE2CE.toInt()) // "P2500" bar
        buf.fillRect(x + 21, y + 17 + vib, 6, 2, 0xFF9AA6B2.toInt())
        // Status LED
        val blink = sin(timeSec * 6f) > 0f
        val ledColor = when {
            needsFuel -> if (blink) 0xFFFF3A30.toInt() else 0xFF6B1512.toInt()
            isRunning -> 0xFF49E857.toInt()
            else -> 0xFF7D858E.toInt()
        }
        buf.fillRect(x + 28, y + 20 + vib, 2, 2, ledColor)

        if (needsFuel) {
            val pulse = 0.5f + 0.5f * sin(timeSec * 5f)
            buf.addGlowCircle(x + w / 2, y + h / 2, 34, 245, 110, 62, 0.28f + pulse * 0.20f)
        } else if (isRunning) {
            buf.addGlowCircle(x + 28, y + 18, 20, 75, 225, 95, 0.28f)
        }
    }

    /**
     * Renders Silas outside the shed: bald head, pale skin, dark slate-blue mechanic coveralls.
     * Blends with a dark shadow overlay during the jumpscare reveal and while walking into the forest.
     */
    fun drawSilasSprite(
        buf: PixelBuffer,
        x: Int,
        y: Int,
        timeSec: Float,
        walkingLeft: Boolean,
        darkness: Float
    ) {
        val d = darkness.coerceIn(0f, 1f)
        val stride = if (walkingLeft && sin(timeSec * 10f) > 0f) 1 else 0
        val bob = if (walkingLeft) (if (stride == 1) -1 else 0) else (if (sin(timeSec * 2.5f) > 0.65f) -1 else 0)
        val topY = y - 27 + bob

        // Ground shadow
        buf.blendRect(x - 7, y - 2, 14, 5, 0xFF030508.toInt(), 155)
        // Heavy mechanic boots & legs
        buf.fillRect(x - 4 + stride, y - 9, 3, 9, 0xFF202D3C.toInt())
        buf.fillRect(x + 1 - stride, y - 9, 3, 9, 0xFF202D3C.toInt())
        buf.fillRect(x - 4 + stride, y - 2, 3, 2, 0xFF15181C.toInt())
        buf.fillRect(x + 1 - stride, y - 2, 3, 2, 0xFF15181C.toInt())
        // Dark blue-slate mechanic coveralls (overol de mecánico)
        buf.fillRect(x - 6, topY + 11, 12, 11, 0xFF2B4157.toInt())
        buf.fillRect(x - 5, topY + 12, 10, 9, 0xFF35506B.toInt())
        // Straps & brass buttons + pale undershirt peek
        buf.fillRect(x - 3, topY + 11, 6, 3, 0xFFD2CEC7.toInt())
        buf.fillRect(x - 4, topY + 11, 2, 4, 0xFF233647.toInt())
        buf.fillRect(x + 2, topY + 11, 2, 4, 0xFF233647.toInt())
        buf.fillRect(x - 4, topY + 14, 1, 1, 0xFFD4BA6A.toInt())
        buf.fillRect(x + 3, topY + 14, 1, 1, 0xFFD4BA6A.toInt())
        // Arms in coveralls + pale hands
        buf.fillRect(x - 8, topY + 12, 2, 8, 0xFF263A4E.toInt())
        buf.fillRect(x + 6, topY + 12, 2, 8, 0xFF263A4E.toInt())
        buf.fillRect(x - 8, topY + 19, 2, 2, 0xFFE6D9CC.toInt())
        buf.fillRect(x + 6, topY + 19, 2, 2, 0xFFE6D9CC.toInt())
        // Bald head & pale white skin (no hat, no hair!)
        buf.fillRect(x - 4, topY + 2, 8, 3, 0xFFEDE3D9.toInt())
        buf.fillRect(x - 5, topY + 4, 10, 7, 0xFFE6D9CC.toInt())
        buf.fillRect(x - 3, topY + 1, 6, 1, 0xFFF7EFE8.toInt()) // subtle bald highlight
        // Calm staring eyes (facing up toward Jack, or left while departing)
        if (walkingLeft) {
            buf.fillRect(x - 4, topY + 6, 2, 2, 0xFF14181E.toInt())
        } else {
            buf.fillRect(x - 3, topY + 6, 2, 2, 0xFF14181E.toInt())
            buf.fillRect(x + 1, topY + 6, 2, 2, 0xFF14181E.toInt())
        }
        // Dark shadow veil overlay during initial jumpscare & forest fade-out
        if (d > 0.02f) {
            val alpha = (d * 242f).toInt().coerceIn(0, 245)
            buf.blendRect(x - 8, topY + 1, 16, y - topY - 1, 0xFF04060A.toInt(), alpha)
        }
    }

    /**
     * Renders the tall horned hooded cultist silhouette (sharp curved horns, wide pointed shoulder mantle, long robe).
     */
    fun drawHornedCultistSprite(
        buf: PixelBuffer,
        x: Int,
        y: Int,
        timeSec: Float,
        facingRight: Boolean,
        running: Boolean
    ) {
        val bob = if (running) {
            if (sin(timeSec * 14f) > 0f) -2 else 0
        } else {
            if (sin(timeSec * 2.1f) > 0.65f) -1 else 0
        }
        val stride = if (running && sin(timeSec * 14f) > 0f) 2 else 0
        val topY = y - 34 + bob
        val bodyCol = 0xFF06070B.toInt()
        val edgeCol = 0xFF141822.toInt()
        val hornCol = 0xFF0C0E14.toInt()
        val hornRim = 0xFF283042.toInt()

        // Ground shadow
        buf.blendRect(x - 10, y - 3, 20, 6, 0xFF020306.toInt(), 180)
        // Lower flowing robe hem + running stride
        buf.fillRect(x - 8 - stride / 2, topY + 20, 16 + stride, 14, bodyCol)
        buf.fillRect(x - 7, topY + 21, 14, 12, bodyCol)
        buf.fillRect(x - 9, y - 3, 5, 3, bodyCol)
        buf.fillRect(x + 4, y - 3, 5, 3, bodyCol)
        // Wide pointed shoulder mantle / hooded cape
        buf.fillRect(x - 12, topY + 12, 24, 5, bodyCol)
        buf.fillRect(x - 14, topY + 15, 28, 3, bodyCol)
        buf.fillRect(x - 10, topY + 10, 20, 11, bodyCol)
        buf.blendLine(x - 13, topY + 15, x - 5, topY + 9, edgeCol, 220)
        buf.blendLine(x + 13, topY + 15, x + 5, topY + 9, edgeCol, 220)
        // Hooded head
        buf.fillRect(x - 5, topY + 4, 10, 8, bodyCol)
        buf.fillRect(x - 4, topY + 2, 8, 3, bodyCol)
        // Two tall sharp curved horns sweeping upward and slightly outward
        buf.blendLine(x - 3, topY + 3, x - 7, topY - 4, hornCol, 255)
        buf.blendLine(x - 7, topY - 4, x - 9, topY - 10, hornCol, 255)
        buf.blendLine(x - 4, topY + 3, x - 8, topY - 4, hornRim, 165)
        buf.blendLine(x + 3, topY + 3, x + 7, topY - 4, hornCol, 255)
        buf.blendLine(x + 7, topY - 4, x + 9, topY - 10, hornCol, 255)
        buf.blendLine(x + 4, topY + 3, x + 8, topY - 4, hornRim, 165)
        // Subtle eerie faint eye glints looking at Jack
        val eyeOffset = if (facingRight) 1 else -1
        buf.blendRect(x - 2 + eyeOffset, topY + 6, 1, 1, 0xFFCFD8EE.toInt(), 115)
        buf.blendRect(x + 1 + eyeOffset, topY + 6, 1, 1, 0xFFCFD8EE.toInt(), 115)
    }

    private fun drawFlashlightCone(buf: PixelBuffer, state: GameUiState) {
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
            halfSpreadRad = 0.46f,
            strength = 1.0f
        )
    }
}
