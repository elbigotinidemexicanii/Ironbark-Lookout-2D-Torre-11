package com.example.game

import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Hand-crafted 480x270 pixel-art renderer and map for the Tower 11 Storage Shed (PROLOGUE_SHED).
 * Contains all 11 requested props:
 * 1. Mueble con papeles (desk/cabinet with papers)
 * 2. Bidón con gasolina (red jerrycan)
 * 3. Medidor de aire (anemometer)
 * 4. Repelente de osos (orange bear spray)
 * 5. Linterna (spare flashlight)
 * 6. Tablero en la pared con cosas (wall pegboard/bulletin board with items)
 * 7. Perchera con suéter (coat rack with hanging sweater)
 * 8. Silla para sentarse (wooden chair)
 * 9. Madera bien apilada (neatly stacked firewood - interactive pickup!)
 * 10. 2 ventanas (two small dark-night windows on back wall)
 * 11. Mueble vertical con libros y cajas (tall shelf with books and boxes)
 */
object ShedRenderer {
    val SHED_FLOOR = PixelRect(102f, 80f, 276f, 134f)

    // Solid prop collision boxes inside the shed
    val DESK_RECT = PixelRect(110f, 84f, 64f, 28f)
    val SUPPLY_TABLE_RECT = PixelRect(184f, 84f, 54f, 24f)
    val CHAIR_RECT = PixelRect(134f, 120f, 18f, 16f)
    val SHELF_RECT = PixelRect(324f, 84f, 44f, 46f)
    val WOOD_PILE_RECT = PixelRect(306f, 146f, 62f, 48f)

    val shedColliders: List<PixelRect> = listOf(
        DESK_RECT,
        SUPPLY_TABLE_RECT,
        CHAIR_RECT,
        SHELF_RECT,
        WOOD_PILE_RECT
    )

    val shedInteractables: List<Interactable> = listOf(
        Interactable(
            id = InteractableId.SHED_DESK,
            label = "Mueble con papeles",
            kind = ActionKind.BOOK,
            zone = PixelRect(106f, 106f, 70f, 22f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.SHED_GAS,
            label = "Suministros",
            kind = ActionKind.EYE,
            zone = PixelRect(180f, 102f, 62f, 24f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.SHED_BOARD,
            label = "Tablero y perchera",
            kind = ActionKind.EYE,
            zone = PixelRect(244f, 80f, 72f, 34f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.SHED_SHELF,
            label = "Estante y ventanas",
            kind = ActionKind.EYE,
            zone = PixelRect(310f, 120f, 60f, 22f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.SHED_WOOD_PILE,
            label = "Tomar leña",
            kind = ActionKind.FIRE,
            zone = PixelRect(284f, 142f, 34f, 54f),
            promptOffsetX = 18f,
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.SHED_EXIT_DOOR,
            label = "Salir al exterior",
            kind = ActionKind.DOOR,
            zone = PixelRect(214f, 194f, 52f, 22f),
            promptOffsetY = -6f
        )
    )

    fun render(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        buf.clear(0xFF0A0D10.toInt())

        val fl = SHED_FLOOR.x.toInt()
        val ft = SHED_FLOOR.y.toInt()
        val fw = SHED_FLOOR.w.toInt()
        val fh = SHED_FLOOR.h.toInt()

        // Exterior night forest silhouette peek around shed
        for (i in 0..10) {
            core.drawPineSilhouettePublic(i * 48 + 12, 66, 42 + (i % 3) * 8, 0xFF060B0E.toInt())
        }

        // Shed wood walls & plank floor
        buf.fillRect(fl - 8, ft - 42, fw + 16, 42, 0xFF3E291A.toInt()) // back wall
        for (wx in (fl - 4) until (fl + fw + 4) step 14) {
            buf.fillRect(wx, ft - 40, 1, 40, 0xFF281910.toInt())
        }
        // Concrete/rough cedar plank floor
        for (py in ft until (ft + fh) step 8) {
            val shade = if (((py - ft) / 8) % 2 == 0) 0xFF5A402C.toInt() else 0xFF4F3826.toInt()
            buf.fillRect(fl, py, fw, 8, shade)
            buf.fillRect(fl, py + 7, fw, 1, 0xFF332216.toInt())
        }
        // Outer framing border
        buf.rectBorder(fl - 8, ft - 42, fw + 16, fh + 48, 0xFF1A110A.toInt())

        // 10. Two small dark-night windows on the back wall (shadow walks past when picking up Night 2 wood!)
        val shadowProgress = if (state.shedShadowTimer > 0f) {
            (1f - (state.shedShadowTimer / 2.6f)).coerceIn(0f, 1f)
        } else -1f
        drawSmallWindow(buf, 140, ft - 34, shadowProgress = -1f)
        drawSmallWindow(buf, 314, ft - 34, shadowProgress = shadowProgress)

        // 6. Wall pegboard/bulletin board with hanging tools & papers
        buf.fillRect(244, ft - 36, 48, 28, 0xFF8C623D.toInt())
        buf.rectBorder(244, ft - 36, 48, 28, 0xFF2B1A0E.toInt())
        // Pinned notes, map scrap & keys on board
        buf.fillRect(248, ft - 32, 10, 10, 0xFFF2E6B3.toInt())
        buf.fillRect(261, ft - 33, 12, 9, 0xFFDCEEF5.toInt())
        buf.fillRect(277, ft - 30, 10, 12, 0xFFEBC8BE.toInt())
        buf.fillRect(252, ft - 18, 6, 8, 0xFF9AA7B5.toInt()) // wrench/tool silhouette
        buf.fillRect(264, ft - 17, 2, 6, 0xFFE6BA53.toInt()) // spare key
        buf.fillRect(270, ft - 17, 2, 5, 0xFFE6BA53.toInt())
        buf.fillRect(280, ft - 15, 8, 4, 0xFFB04132.toInt()) // tape roll

        // 7. Coat rack (perchera) with hanging sweater next to pegboard
        buf.fillRect(298, ft - 36, 4, 38, 0xFF472D1C.toInt())
        buf.fillRect(294, ft - 34, 12, 3, 0xFF6B472E.toInt())
        // Hanging knitted forest sweater
        buf.fillRect(295, ft - 30, 10, 16, 0xFF3E6856.toInt())
        buf.fillRect(292, ft - 28, 3, 12, 0xFF345748.toInt()) // left sleeve
        buf.fillRect(305, ft - 28, 3, 12, 0xFF345748.toInt()) // right sleeve
        buf.fillRect(296, ft - 16, 8, 2, 0xFF284237.toInt()) // hem

        // 1. Mueble con papeles (Desk/cabinet with papers)
        val dk = DESK_RECT
        buf.fillRect(dk.x.toInt(), dk.y.toInt(), dk.w.toInt(), dk.h.toInt(), 0xFF6B462C.toInt())
        buf.fillRect(dk.x.toInt(), dk.y.toInt(), dk.w.toInt(), 12, 0xFF82593C.toInt())
        buf.rectBorder(dk.x.toInt(), dk.y.toInt(), dk.w.toInt(), dk.h.toInt(), 0xFF28180E.toInt())
        // Scattered papers & folders
        buf.fillRect(dk.x.toInt() + 6, dk.y.toInt() + 2, 16, 10, 0xFFF2ECE0.toInt())
        buf.fillRect(dk.x.toInt() + 9, dk.y.toInt() + 4, 10, 1, 0xFF555961.toInt())
        buf.fillRect(dk.x.toInt() + 9, dk.y.toInt() + 7, 8, 1, 0xFF555961.toInt())
        buf.fillRect(dk.x.toInt() + 28, dk.y.toInt() + 3, 14, 9, 0xFFD9C08B.toInt())
        buf.fillRect(dk.x.toInt() + 46, dk.y.toInt() + 2, 12, 8, 0xFFEAF0EE.toInt())
        // Cabinet drawers
        buf.fillRect(dk.x.toInt() + 6, dk.y.toInt() + 16, 24, 8, 0xFF4A2E1B.toInt())
        buf.fillRect(dk.x.toInt() + 34, dk.y.toInt() + 16, 24, 8, 0xFF4A2E1B.toInt())
        buf.fillRect(dk.x.toInt() + 16, dk.y.toInt() + 19, 4, 2, 0xFFE6BA53.toInt())
        buf.fillRect(dk.x.toInt() + 44, dk.y.toInt() + 19, 4, 2, 0xFFE6BA53.toInt())

        // Supply bench with: 2. Bidón de gasolina, 3. Medidor de aire, 4. Repelente de osos, 5. Linterna
        val st = SUPPLY_TABLE_RECT
        buf.fillRect(st.x.toInt(), st.y.toInt(), st.w.toInt(), st.h.toInt(), 0xFF593D29.toInt())
        buf.rectBorder(st.x.toInt(), st.y.toInt(), st.w.toInt(), st.h.toInt(), 0xFF24160C.toInt())
        // 2. Red jerrycan (bidón con gasolina)
        buf.fillRect(st.x.toInt() + 4, st.y.toInt() - 6, 13, 16, 0xFFC93B2E.toInt())
        buf.rectBorder(st.x.toInt() + 4, st.y.toInt() - 6, 13, 16, 0xFF4F1510.toInt())
        buf.fillRect(st.x.toInt() + 7, st.y.toInt() - 8, 7, 3, 0xFF1F2226.toInt())
        buf.fillRect(st.x.toInt() + 7, st.y.toInt() + 1, 7, 5, 0xFF9E2B20.toInt())
        // 3. Medidor de aire (gray anemometer with green LCD & spinning cup hint)
        buf.fillRect(st.x.toInt() + 21, st.y.toInt() - 2, 8, 12, 0xFF98A0AB.toInt())
        buf.fillRect(st.x.toInt() + 22, st.y.toInt() + 1, 6, 4, 0xFF68E86A.toInt())
        buf.fillRect(st.x.toInt() + 20, st.y.toInt() - 5, 10, 2, 0xFF5B626B.toInt())
        // 4. Repelente de osos (bright orange bear spray canister)
        buf.fillRect(st.x.toInt() + 33, st.y.toInt() - 3, 6, 13, 0xFFE87A2A.toInt())
        buf.fillRect(st.x.toInt() + 33, st.y.toInt() - 6, 6, 3, 0xFF1A1D22.toInt())
        buf.fillRect(st.x.toInt() + 34, st.y.toInt() + 2, 4, 4, 0xFF1E2228.toInt())
        // 5. Linterna (spare flashlight)
        buf.fillRect(st.x.toInt() + 42, st.y.toInt() + 4, 9, 4, 0xFF2B3038.toInt())
        buf.fillRect(st.x.toInt() + 49, st.y.toInt() + 3, 3, 6, 0xFFE6BA53.toInt())

        // 8. Silla para sentarse (wooden chair)
        val ch = CHAIR_RECT
        buf.fillRect(ch.x.toInt() + 2, ch.y.toInt(), 14, 12, 0xFF7D5333.toInt())
        buf.rectBorder(ch.x.toInt() + 2, ch.y.toInt(), 14, 12, 0xFF2E1B0F.toInt())
        buf.fillRect(ch.x.toInt() + 2, ch.y.toInt() + 12, 3, 4, 0xFF3E2616.toInt())
        buf.fillRect(ch.x.toInt() + 13, ch.y.toInt() + 12, 3, 4, 0xFF3E2616.toInt())

        // 11. Mueble vertical con libros y cajas (tall vertical shelf)
        val sh = SHELF_RECT
        buf.fillRect(sh.x.toInt(), sh.y.toInt() - 18, sh.w.toInt(), sh.h.toInt() + 18, 0xFF4F331F.toInt())
        buf.rectBorder(sh.x.toInt(), sh.y.toInt() - 18, sh.w.toInt(), sh.h.toInt() + 18, 0xFF21130A.toInt())
        for (row in 0..3) {
            val ry = sh.y.toInt() - 14 + row * 14
            buf.fillRect(sh.x.toInt() + 3, ry, sh.w.toInt() - 6, 10, 0xFF301E12.toInt())
            if (row % 2 == 0) {
                // Colorful books
                buf.fillRect(sh.x.toInt() + 5, ry + 2, 5, 8, 0xFF9E3A30.toInt())
                buf.fillRect(sh.x.toInt() + 11, ry + 1, 5, 9, 0xFF3E6A8F.toInt())
                buf.fillRect(sh.x.toInt() + 17, ry + 3, 4, 7, 0xFF4E7A48.toInt())
                buf.fillRect(sh.x.toInt() + 23, ry + 2, 6, 8, 0xFFB8883C.toInt())
            } else {
                // Cardboard supply boxes
                buf.fillRect(sh.x.toInt() + 5, ry + 1, 16, 9, 0xFFC29A69.toInt())
                buf.rectBorder(sh.x.toInt() + 5, ry + 1, 16, 9, 0xFF5C4228.toInt())
                buf.fillRect(sh.x.toInt() + 24, ry + 2, 14, 8, 0xFFB58A5B.toInt())
                buf.rectBorder(sh.x.toInt() + 24, ry + 2, 14, 8, 0xFF5C4228.toInt())
            }
        }

        // 9. Madera bien apilada (neatly stacked firewood — highlights if needed!)
        val wp = WOOD_PILE_RECT
        val highlightWood = !state.holdingFirewood && (
            state.prologue.nightShiftStage == NightShiftStage.NEED_FIREWOOD ||
                state.prologue.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD ||
                state.prologue.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD ||
                (state.prologue.nightShiftStage == NightShiftStage.LIGHT_STOVE && !state.prologue.woodPlaced) ||
                (state.prologue.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE && !state.prologue.n2WoodPlaced) ||
                (state.prologue.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE && !state.prologue.n3SilasWoodPlaced)
            )
        if (highlightWood) {
            val pulse = 0.55f + 0.45f * sin(timeSec * 5f)
            buf.blendRect(wp.x.toInt() - 3, wp.y.toInt() - 3, wp.w.toInt() + 6, wp.h.toInt() + 6, 0xFFF2B644.toInt(), (40 + pulse * 45).toInt())
        }
        buf.fillRect(wp.x.toInt(), wp.y.toInt(), wp.w.toInt(), wp.h.toInt(), 0xFF2B1C12.toInt())
        for (ry in wp.y.toInt() + 2 until (wp.bottom.toInt() - 4) step 9) {
            for (rx in wp.x.toInt() + 2 until (wp.right.toInt() - 6) step 10) {
                buf.fillRect(rx, ry, 8, 7, 0xFF7D502E.toInt())
                buf.fillRect(rx + 1, ry + 1, 6, 5, 0xFFB88352.toInt())
                buf.fillRect(rx + 3, ry + 3, 2, 1, 0xFF6B4223.toInt())
            }
        }
        buf.rectBorder(wp.x.toInt(), wp.y.toInt(), wp.w.toInt(), wp.h.toInt(), 0xFF1A110A.toInt())

        // Exit door at bottom center
        buf.fillRect(220, ft + fh - 3, 40, 10, 0xFF4F3421.toInt())
        buf.rectBorder(220, ft + fh - 3, 40, 10, 0xFF21140C.toInt())
        buf.fillRect(252, ft + fh + 1, 3, 2, 0xFFD9AE55.toInt())

        // Jack Nelson inside the shed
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

        // Nearby interaction marker
        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                val mx = (target.zone.centerX + target.promptOffsetX).roundToInt()
                val my = (target.zone.centerY + target.promptOffsetY + sin(timeSec * 5f) * 1.6f).roundToInt()
                core.drawInteractMarkerPublic(mx, my)
            }
        }

        // Sync firewood shed power with Tower 11 generator outage/restoration
        val shedPowerOn = !state.prologue.n5PowerOutageActive
        if (shedPowerOn) {
            buf.applyTintMultiply(0.72f, 0.72f, 0.76f)
            buf.addGlowCircle(240, 128, 120, 145, 118, 72, 0.44f)
        } else {
            // Deep outage darkness — only Jack's flashlight illuminates the shed
            buf.applyTintMultiply(0.24f, 0.28f, 0.42f)
        }
        if (state.flashlightOn && state.droppedItems.none { it.itemId == "flashlight" }) {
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
                range = 128f,
                halfSpreadRad = 0.46f,
                strength = 0.65f
            )
        }
    }

    private fun drawSmallWindow(buf: PixelBuffer, x: Int, y: Int, shadowProgress: Float = -1f) {
        buf.fillRect(x, y, 36, 22, 0xFF142230.toInt())
        // Distant moonlight sky strip so a dark silhouette reads clearly passing outside
        buf.fillRect(x + 2, y + 2, 32, 12, 0xFF233A52.toInt())
        if (shadowProgress in 0f..1f) {
            val sx = x + 2 + (shadowProgress * 26f).toInt()
            val sy = y + 4
            // Distant tall humanoid shadow walking left-to-right across the pane
            buf.fillRect(sx + 1, sy, 4, 4, 0xFF04070B.toInt())      // head
            buf.fillRect(sx, sy + 4, 6, 9, 0xFF04070B.toInt())      // torso
            buf.fillRect(sx, sy + 13, 2, 5, 0xFF04070B.toInt())     // left leg
            buf.fillRect(sx + 4, sy + 13, 2, 5, 0xFF04070B.toInt()) // right leg
        }
        buf.rectBorder(x, y, 36, 22, 0xFF281910.toInt())
        buf.fillRect(x + 17, y, 2, 22, 0xFF3E291A.toInt())
        buf.fillRect(x, y + 10, 36, 2, 0xFF3E291A.toInt())
        buf.blendLine(x + 4, y + 2, x + 12, y + 8, 0xFF9AC2E0.toInt(), 55)
    }

    fun drawExteriorShed(buf: PixelBuffer, highlightDoor: Boolean, timeSec: Float, powerOn: Boolean = true) {
        val sx = 138
        val sy = 56
        // Ground shadow
        buf.blendRect(sx + 4, sy + 42, 68, 10, 0xFF05080A.toInt(), 135)
        // Shed timber walls & sloped roof
        buf.fillRect(sx, sy + 12, 68, 36, 0xFF4F3421.toInt())
        buf.fillRect(sx - 4, sy + 2, 76, 12, 0xFF241B16.toInt())
        buf.rectBorder(sx, sy + 12, 68, 36, 0xFF1E130B.toInt())
        // Horizontal board texture
        for (by in (sy + 18) until (sy + 46) step 7) {
            buf.fillRect(sx, by, 68, 1, 0xFF332115.toInt())
        }
        // Two small front windows (glow warm when power is ON, dark during outage)
        val winCol = if (powerOn) 0xFFCC9547.toInt() else 0xFF101822.toInt()
        buf.fillRect(sx + 8, sy + 20, 14, 10, winCol)
        buf.fillRect(sx + 46, sy + 20, 14, 10, winCol)
        if (powerOn) {
            buf.addGlowCircle(sx + 15, sy + 25, 18, 185, 125, 50, 0.24f)
            buf.addGlowCircle(sx + 53, sy + 25, 18, 185, 125, 50, 0.24f)
        }
        // Shed door
        buf.fillRect(sx + 26, sy + 20, 16, 28, 0xFF3B2416.toInt())
        buf.rectBorder(sx + 26, sy + 20, 16, 28, 0xFF1A1009.toInt())
        buf.fillRect(sx + 38, sy + 34, 2, 2, 0xFFE6BA53.toInt())
        if (highlightDoor) {
            val pulse = 0.55f + 0.45f * sin(timeSec * 5f)
            buf.rectBorder(sx + 24, sy + 18, 20, 32, 0xFFFFD978.toInt())
            buf.blendRect(sx + 26, sy + 20, 16, 28, 0xFFF2B644.toInt(), (35 + pulse * 45).toInt())
        }
    }
}
