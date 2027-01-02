package com.example.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders the two Gold Creek Trail expedition scenes (480x270 pixel-perfect):
 * 1) GOLD_CREEK_TRAIL (dusk/afternoon trail with the "PRECAUCIÓN OSO" sign)
 * 2) CAMPSITE_NIGHT (8:37 PM dark campsite with "Ni camping" sign, campfire, pot,
 *    nearby sea/water shoreline, closed path in the trees, and Jack's flashlight)
 */
object GoldCreekRenderer {
    val TRAIL_FLOOR = PixelRect(24f, 118f, 432f, 84f)
    val TRAIL_COLLIDERS = emptyList<PixelRect>()
    val TRAIL_INTERACTABLES = listOf(
        Interactable(
            id = InteractableId.GOLD_BEAR_SIGN,
            label = "Cartel: Precaución Oso",
            kind = ActionKind.EYE,
            zone = PixelRect(210f, 102f, 44f, 40f),
            promptOffsetY = -14f
        ),
        Interactable(
            id = InteractableId.GOLD_EXIT_EAST,
            label = "Seguir sendero →",
            kind = ActionKind.STAIRS,
            zone = PixelRect(418f, 120f, 42f, 80f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.GOLD_EXIT_WEST,
            label = "← Volver al cruce",
            kind = ActionKind.STAIRS,
            zone = PixelRect(22f, 120f, 42f, 80f),
            promptOffsetY = -10f
        )
    )

    val CAMP_FLOOR = PixelRect(24f, 92f, 432f, 134f)
    val CAMP_COLLIDERS = listOf(
        PixelRect(198f, 134f, 28f, 18f), // campfire pit
        PixelRect(334f, 176f, 122f, 52f) // sea/water shoreline
    )
    val CAMP_INTERACTABLES = listOf(
        Interactable(
            id = InteractableId.CAMP_NO_CAMPING_SIGN,
            label = "Leer cartel",
            kind = ActionKind.EYE,
            zone = PixelRect(84f, 96f, 44f, 42f),
            promptOffsetY = -14f
        ),
        Interactable(
            id = InteractableId.CAMP_FIRE,
            label = "Fogata",
            kind = ActionKind.FIRE,
            zone = PixelRect(184f, 122f, 56f, 42f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CAMP_POT,
            label = "Tomar olla",
            kind = ActionKind.HAND,
            zone = PixelRect(228f, 136f, 34f, 32f),
            promptOffsetY = -10f
        ),
        Interactable(
            id = InteractableId.CAMP_CLOSED_PATH,
            label = "Camino cerrado",
            kind = ActionKind.EYE,
            zone = PixelRect(298f, 92f, 64f, 32f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CAMP_WATER,
            label = "Orilla / Llenar olla",
            kind = ActionKind.WATER,
            zone = PixelRect(318f, 160f, 114f, 36f),
            promptOffsetY = -12f
        ),
        Interactable(
            id = InteractableId.CAMP_RETURN_TRAIL,
            label = "← Volver a Torre 11",
            kind = ActionKind.STAIRS,
            zone = PixelRect(22f, 118f, 38f, 80f),
            promptOffsetY = -10f
        )
    )

    fun renderTrail(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        val w = buf.width
        val h = buf.height

        // Late afternoon / dusk sky before 8:37 PM
        for (y in 0 until h) {
            val t = y.toFloat() / h
            val r = (54 + t * 88).toInt().coerceIn(0, 255)
            val g = (66 + t * 44).toInt().coerceIn(0, 255)
            val b = (98 - t * 28).toInt().coerceIn(0, 255)
            val col = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            val row = y * w
            for (x in 0 until w) buf.pixels[row + x] = col
        }

        // Back forest pine wall
        for (i in 0..15) {
            core.drawPineSilhouettePublic(i * 34 + 6, 126, 72 + (i % 3) * 18, 0xFF1F3326.toInt())
        }

        // Mossy floor & winding dirt trail going left -> right
        buf.fillRect(0, 108, w, 162, 0xFF283A26.toInt())
        buf.fillRect(0, 122, w, 78, 0xFF6B4E35.toInt())
        buf.fillRect(0, 122, w, 4, 0xFF473322.toInt())
        buf.fillRect(0, 196, w, 4, 0xFF473322.toInt())
        for (x in 0 until w step 18) {
            buf.fillRect(x, 148 + (x % 3) * 5, 6, 3, 0xFF543C28.toInt())
        }

        // Prominent "PRECAUCIÓN OSO" yellow warning sign post
        val sx = 226
        buf.fillRect(sx + 5, 92, 4, 34, 0xFF47301E.toInt())
        buf.fillRect(sx - 10, 74, 34, 24, 0xFFEBC83A.toInt())
        buf.rectBorder(sx - 10, 74, 34, 24, 0xFF241B10.toInt())
        // Little bear silhouette icon on sign
        buf.fillRect(sx + 2, 82, 12, 7, 0xFF1A140E.toInt())
        buf.fillRect(sx + 1, 80, 4, 4, 0xFF1A140E.toInt())
        buf.fillRect(sx + 3, 89, 3, 3, 0xFF1A140E.toInt())
        buf.fillRect(sx + 10, 89, 3, 3, 0xFF1A140E.toInt())

        // Arrow indicator (left when returning at night, right when heading east)
        if (state.prologue.after907Return) {
            buf.fillRect(36, 152, 22, 4, 0xFFEBBE68.toInt())
            buf.fillRect(36, 148, 4, 12, 0xFFEBBE68.toInt())
        } else {
            buf.fillRect(422, 152, 22, 4, 0xFFEBBE68.toInt())
            buf.fillRect(438, 148, 4, 12, 0xFFEBBE68.toInt())
        }

        // Foreground pines framing bottom
        for (i in 0..11) {
            if (i in 4..6) continue
            core.drawPineSilhouettePublic(i * 44, h + 14, 62 + (i % 2) * 14, 0xFF13221A.toInt())
        }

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
            equippedRightItemId = state.equippedItemId?.takeIf { it != "flashlight" }
        )

        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                core.drawInteractMarkerPublic(
                    target.zone.centerX.roundToInt(),
                    (target.zone.centerY + target.promptOffsetY).roundToInt()
                )
            }
        }
        val isNight = state.prologue.after907Return
        if (isNight) {
            buf.applyTintMultiply(0.30f, 0.36f, 0.56f)
        } else {
            buf.applyTintMultiply(0.92f, 0.86f, 0.80f)
        }
        if (state.flashlightOn && state.droppedItems.none { it.itemId == "flashlight" }) {
            val dirAngle = when (state.facing) {
                Direction.RIGHT -> 0f
                Direction.DOWN -> (PI / 2.0).toFloat()
                Direction.LEFT -> PI.toFloat()
                Direction.UP -> (-PI / 2.0).toFloat()
            }
            buf.addFlashlightCone(state.playerX, state.playerY - 12f, dirAngle, 152f, 0.46f, if (isNight) 1.0f else 0.68f)
        }
        if (isNight) {
            core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
        }
    }

    fun renderCampsite(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        val w = buf.width
        val h = buf.height
        val pr = state.prologue

        // Night forest sky
        buf.clear(0xFF060B12.toInt())
        for (i in 0..16) {
            core.drawPineSilhouettePublic(i * 32 + 4, 108, 70 + (i % 4) * 14, 0xFF081214.toInt())
        }

        // Dark clearing floor
        buf.fillRect(0, 92, w, h - 92, 0xFF1A261E.toInt())
        buf.fillRect(0, 118, 340, 74, 0xFF3E2F23.toInt())

        // Closed/blocked path into dark pines at top-right (310, 92)
        buf.fillRect(306, 78, 48, 22, 0xFF101618.toInt())
        buf.fillRect(306, 86, 48, 5, 0xFF4F3420.toInt()) // barricade plank
        buf.fillRect(306, 94, 48, 4, 0xFF3D2818.toInt())
        buf.rectBorder(306, 86, 48, 5, 0xFF1E120A.toInt())

        // Nearby dark sea/water shoreline at bottom-right with gentle ripples
        buf.fillRect(334, 176, w - 334, h - 176, 0xFF10283E.toInt())
        buf.fillRect(334, 176, w - 334, 4, 0xFF56748A.toInt()) // foam rim
        for (i in 0..6) {
            val rx = 346 + ((i * 22 + (timeSec * 10f).toInt()) % 118)
            val ry = 188 + (i % 4) * 16
            buf.fillRect(rx, ry, 14, 2, 0xFF28557A.toInt())
        }

        // "Ni camping" wooden sign post (left side)
        val nx = 96
        buf.fillRect(nx + 7, 94, 4, 26, 0xFF3D2818.toInt())
        buf.fillRect(nx - 6, 72, 30, 22, 0xFFD9CBB0.toInt())
        buf.rectBorder(nx - 6, 72, 30, 22, 0xFF281E14.toInt())
        buf.fillRect(nx - 2, 77, 22, 2, 0xFF9E2620.toInt())
        buf.fillRect(nx - 2, 82, 20, 2, 0xFF2B2622.toInt())
        buf.fillRect(nx - 2, 87, 18, 2, 0xFF2B2622.toInt())

        // Campfire stone ring + logs + crackling flame (or extinguished steaming embers!)
        val fx = 212
        val fy = 142
        buf.fillRect(fx - 16, fy - 8, 32, 16, 0xFF3A3C42.toInt())
        buf.rectBorder(fx - 16, fy - 8, 32, 16, 0xFF1A1B1E.toInt())
        buf.fillRect(fx - 10, fy - 4, 20, 8, 0xFF593822.toInt())
        if (!pr.campFireExtinguished) {
            val flicker = (sin(timeSec * 12f) * 2.5f).toInt()
            buf.fillRect(fx - 7, fy - 14 + flicker, 14, 12, 0xFFE65C26.toInt())
            buf.fillRect(fx - 4, fy - 18 - flicker, 8, 12, 0xFFFFB642.toInt())
            buf.fillRect(fx - 2, fy - 12, 4, 6, 0xFFFFF0A6.toInt())
        } else {
            // Extinguished coals & gentle gray steam
            buf.fillRect(fx - 8, fy - 4, 16, 6, 0xFF282B30.toInt())
            for (i in 0..2) {
                val p = (timeSec * 0.8f + i * 0.33f) % 1f
                buf.blendRect(
                    fx - 4 + (sin(timeSec * 3f + i) * 5f).toInt(),
                    fy - 10 - (p * 18f).toInt(),
                    6,
                    4,
                    0xFFB4BDC7.toInt(),
                    ((1f - p) * 140f).toInt()
                )
            }
        }

        // Metal cooking pot sitting next to campfire until picked up (and not dropped elsewhere)
        if (!pr.hasCampPot && state.droppedItems.none { it.itemId == "camp_pot" }) {
            buf.fillRect(236, 146, 12, 9, 0xFF8C96A2.toInt())
            buf.rectBorder(236, 146, 12, 9, 0xFF24282E.toInt())
            buf.fillRect(234, 149, 2, 2, 0xFF42474E.toInt())
            buf.fillRect(248, 149, 2, 2, 0xFF42474E.toInt())
        }

        // Dropped items + Jack Nelson (with bear spray in opposite hand from flashlight!)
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
            equippedRightItemId = state.equippedItemId?.takeIf { it != "flashlight" }
        )
        if (pr.hasCampPot && state.equippedItemId != "camp_pot" && state.droppedItems.none { it.itemId == "camp_pot" }) {
            // Only show water fill indicator on carried pot when equipped via drawJackSprite;
            // keep subtle pot in hand only if not explicitly dropped or unequipped
        }

        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                core.drawInteractMarkerPublic(
                    target.zone.centerX.roundToInt(),
                    (target.zone.centerY + target.promptOffsetY).roundToInt()
                )
            }
        }

        // Deep night lighting + warm campfire glow + Jack's flashlight cone
        buf.applyTintMultiply(0.30f, 0.36f, 0.56f)
        if (!pr.campFireExtinguished) {
            val f = 0.88f + 0.12f * sin(timeSec * 11f)
            buf.addGlowCircle(fx, fy, 88, 225, 118, 38, 0.65f * f)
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
                range = 152f,
                halfSpreadRad = 0.46f,
                strength = 1.0f
            )
        }
        core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
    }
}
