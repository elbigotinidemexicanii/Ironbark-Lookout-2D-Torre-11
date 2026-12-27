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
        )
    )

    fun render(core: PixelRenderer, timeSec: Float, state: GameUiState) {
        val buf = core.buffer
        val w = buf.width
        val h = buf.height
        buf.clear(0xFF060B10.toInt())

        // Distant pine forest canopy far below the tower
        for (i in 0..16) {
            core.drawPineSilhouettePublic(i * 30 + 6, h - 10, 62 + (i % 4) * 14, 0xFF04080C.toInt())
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
        // Left turn corridor
        drawWoodDeck(buf, 128, 114, 126, 52)
        // Top cabin porch landing right in front of the Tower 11 trapdoor/door
        drawWoodDeck(buf, 128, 44, 224, 60)

        // Visible stepped treads along the ascent paths
        for (x in 258..342 step 12) {
            buf.fillRect(x, 116, 2, 58, 0xFF2B1B11.toInt())
        }
        for (x in 134..216 step 12) {
            buf.fillRect(x, 48, 2, 54, 0xFF2B1B11.toInt())
        }

        // Physical guardrails matching the colliders
        buf.fillRect(126, 166, 128, 10, 0xFF3E291C.toInt())
        buf.rectBorder(126, 166, 128, 10, 0xFF1A110A.toInt())
        buf.fillRect(226, 104, 128, 10, 0xFF3E291C.toInt())
        buf.rectBorder(226, 104, 128, 10, 0xFF1A110A.toInt())

        // Tower 11 cabin south wall & entrance door at top center
        buf.fillRect(128, 8, 224, 38, 0xFF332218.toInt())
        buf.fillRect(138, 14, 72, 16, 0xFF162230.toInt()) // dark unlit cabin window!
        buf.fillRect(270, 14, 72, 16, 0xFF162230.toInt())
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
        core.drawJackSpritePublic(
            x = state.playerX.roundToInt(),
            y = state.playerY.roundToInt(),
            facing = state.facing,
            isMoving = state.isMoving,
            isStealth = state.isStealth,
            flashlightOn = state.flashlightOn,
            timeSec = timeSec
        )
        if (state.carryingSuitcase) {
            TrailAndBillyRenderer.drawSuitcaseInHand(
                buf,
                state.playerX.roundToInt(),
                state.playerY.roundToInt(),
                state.facing
            )
        }

        // Interaction marker above cabin door
        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                core.drawInteractMarkerPublic(
                    target.zone.centerX.roundToInt(),
                    (target.zone.centerY + target.promptOffsetY).roundToInt()
                )
            }
        }

        // Deep windy night lighting + flashlight cone!
        buf.applyTintMultiply(0.32f, 0.39f, 0.58f)
        buf.addGlowCircle(242, 46, 36, 175, 128, 70, 0.30f) // subtle porch dim light hint
        if (state.flashlightOn) {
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
        core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
    }

    private fun drawWoodDeck(buf: PixelBuffer, x: Int, y: Int, w: Int, h: Int) {
        buf.fillRect(x, y, w, h, 0xFF5E3F29.toInt())
        for (py in y until (y + h) step 7) {
            buf.fillRect(x, py, w, 1, 0xFF3A2517.toInt())
        }
        buf.rectBorder(x, y, w, h, 0xFF21140C.toInt())
    }
}
