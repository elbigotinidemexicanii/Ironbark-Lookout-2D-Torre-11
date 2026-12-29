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

    fun drawTowerOuthouse(buf: PixelBuffer) {
        val o = PrologueMaps.BASE_OUTHOUSE
        val x = o.x.toInt()
        val y = o.y.toInt()
        val w = o.w.toInt()
        val h = o.h.toInt()
        buf.blendRect(x + 4, y + h - 4, w, 7, 0xFF04060A.toInt(), 140)
        // Rustic wooden plank walls
        buf.fillRect(x, y + 6, w, h - 6, 0xFF543924.toInt())
        for (px in x + 6 until x + w - 2 step 8) {
            buf.fillRect(px, y + 6, 1, h - 6, 0xFF332114.toInt())
        }
        // Slanted shingle roof
        buf.fillRect(x - 4, y, w + 8, 12, 0xFF281C14.toInt())
        buf.rectBorder(x, y + 6, w, h - 6, 0xFF1F140D.toInt())
        // Wooden outhouse door with tiny crescent cutout
        buf.fillRect(x + 12, y + 14, 22, 32, 0xFF6B482C.toInt())
        buf.rectBorder(x + 12, y + 14, 22, 32, 0xFF24160C.toInt())
        buf.fillRect(x + 21, y + 20, 4, 4, 0xFF1A120C.toInt()) // moon cutout
        buf.fillRect(x + 30, y + 30, 3, 2, 0xFFE6BA53.toInt()) // latch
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
