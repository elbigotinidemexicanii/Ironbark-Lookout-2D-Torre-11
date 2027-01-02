package com.example.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Hand-crafted 480x270 pixel-art renderer for all Ironbark 2D prologue scenes:
 * Day/Night Highway Camper Drive, Roadside Diner, Restroom, Ranger Station Exterior,
 * Ranger Chief Office (with jumpscare NPC), and Tower 11 Base & Stairs.
 */
class PrologueRenderer(private val core: PixelRenderer) {
    private val buf: PixelBuffer get() = core.buffer

    fun renderScene(timeSec: Float, frameTick: Int, state: GameUiState) {
        when (state.scene) {
            SceneId.PROLOGUE_INTRO -> {
                buf.clear(0xFF000000.toInt())
                buf.flush()
                return
            }
            SceneId.PROLOGUE_DRIVE_DAY -> renderDriveScene(timeSec, state, isNight = false)
            SceneId.PROLOGUE_DINER_EXTERIOR -> DinerAndRoadRenderer.renderDinerExterior(core, timeSec, state)
            SceneId.PROLOGUE_DRIVE_NIGHT -> renderDriveScene(timeSec, state, isNight = true)
            SceneId.PROLOGUE_DINER -> renderDiner(timeSec, state)
            SceneId.PROLOGUE_BATHROOM -> renderBathroom(timeSec, state)
            SceneId.PROLOGUE_RANGER_OUTSIDE -> renderRangerOutside(timeSec, state)
            SceneId.PROLOGUE_RANGER_OFFICE -> renderRangerOffice(timeSec, state)
            SceneId.PROLOGUE_TRAIL_BRIDGE -> TrailAndBillyRenderer.renderTrailBridge(core, timeSec, state)
            SceneId.PROLOGUE_TRAIL_CROSSROADS -> TrailAndBillyRenderer.renderTrailCrossroads(core, timeSec, state)
            SceneId.PROLOGUE_TOWER_BASE -> renderTowerBase(timeSec, state)
            SceneId.PROLOGUE_SHED -> ShedRenderer.render(core, timeSec, state)
            SceneId.PROLOGUE_TOWER_STAIRS -> TowerStairsRenderer.render(core, timeSec, state)
            SceneId.TOWER_CABIN -> core.renderCabinFrame(timeSec, frameTick, state)
            SceneId.GOLD_CREEK_TRAIL -> GoldCreekRenderer.renderTrail(core, timeSec, state)
            SceneId.CAMPSITE_NIGHT -> GoldCreekRenderer.renderCampsite(core, timeSec, state)
        }

        // Apply jumpscare white/amber flash + screen fade
        if (state.scene != SceneId.TOWER_CABIN) {
            if (state.scareFlashAlpha > 0.01f) {
                buf.blendRect(0, 0, buf.width, buf.height, 0xFFFFE6C8.toInt(), (state.scareFlashAlpha * 210f).toInt())
            }
            if (state.sceneFadeAlpha > 0.01f) {
                buf.blendRect(0, 0, buf.width, buf.height, 0xFF070A0F.toInt(), (state.sceneFadeAlpha * 255f).toInt())
            }
            if (state.settings.vhsFilterEnabled) {
                buf.applyVhsOverlay(frameTick)
            }
            buf.flush()
        }
    }

    private fun renderDriveScene(timeSec: Float, state: GameUiState, isNight: Boolean) {
        val w = buf.width
        val h = buf.height
        val scroll = state.driveScroll.toInt()

        // Forest floor sides
        val grass = if (isNight) 0xFF101C18.toInt() else 0xFF3E5E35.toInt()
        val grassAlt = if (isNight) 0xFF0C1613.toInt() else 0xFF476B3C.toInt()
        buf.clear(grass)
        for (y in 0 until h step 16) {
            val py = (y + (scroll % 16) + 16) % (h + 16) - 16
            buf.fillRect(0, py, w, 6, grassAlt)
        }

        // Dirt gravel shoulders
        val roadLeft = 148
        val roadRight = 332
        val roadW = roadRight - roadLeft
        val gravel = if (isNight) 0xFF232629.toInt() else 0xFF9C8462.toInt()
        buf.fillRect(roadLeft - 14, 0, 14, h, gravel)
        buf.fillRect(roadRight, 0, 14, h, gravel)

        // Asphalt highway
        val asphalt = if (isNight) 0xFF1D222B.toInt() else 0xFF3B4048.toInt()
        val asphaltWear = if (isNight) 0xFF242A34.toInt() else 0xFF464C56.toInt()
        buf.fillRect(roadLeft, 0, roadW, h, asphalt)
        buf.fillRect(roadLeft + 26, 0, 38, h, asphaltWear)
        buf.fillRect(roadRight - 64, 0, 38, h, asphaltWear)

        // Solid outer road lines
        val edgeLine = if (isNight) 0xFF6B7785.toInt() else 0xFFD9D5C5.toInt()
        buf.fillRect(roadLeft + 5, 0, 3, h, edgeLine)
        buf.fillRect(roadRight - 8, 0, 3, h, edgeLine)

        // Dashed center yellow lane divider scrolling downward
        val dashCol = if (isNight) 0xFFB08A38.toInt() else 0xFFE6B645.toInt()
        val dashStep = 36
        val offset = (scroll % dashStep)
        for (y in -dashStep until h + dashStep step dashStep) {
            buf.fillRect(w / 2 - 2, y + offset, 4, 20, dashCol)
        }

        // Scrolling pine trees flanking both sides of the highway
        val treeCount = 12
        val pineA = if (isNight) 0xFF0A1412.toInt() else 0xFF214023.toInt()
        val pineB = if (isNight) 0xFF0F1B17.toInt() else 0xFF2E522C.toInt()
        val autumnCol = if (isNight) 0xFF191614.toInt() else 0xFF8C4E28.toInt()
        for (i in 0 until treeCount) {
            val ty = ((i * 52 + scroll) % (h + 90)) - 30
            val lx = 26 + ((i * 37) % 86)
            val rx = 368 + ((i * 29) % 86)
            val cLeft = if (i % 5 == 0) autumnCol else if (i % 2 == 0) pineA else pineB
            val cRight = if (i % 4 == 0) autumnCol else if (i % 2 == 1) pineA else pineB
            core.drawPineSilhouettePublic(lx, ty, 38 + (i % 3) * 8, cLeft)
            val blockRight = !isNight && DinerAndRoadRenderer.isRightSideBlockedByLandmark(
                treeY = ty + 14,
                scroll = state.driveScroll,
                sawDinerPhase = state.prologue.sawDinerSign,
                dinerApproachY = state.dinerApproachY
            )
            if (!blockRight) {
                core.drawPineSilhouettePublic(rx, ty + 14, 38 + ((i + 1) % 3) * 8, cRight)
            }
        }

        // Headlight beams projected onto highway at night
        val cx = (240f + state.driveLaneOffset).roundToInt()
        val vib = if (sin(timeSec * 28f) > 0.2f) 1 else 0
        val cy = 148 + vib

        val isCreditsDrive = state.showFinCreditsDrive || state.showFinByCard ||
            state.prologue.nightShiftStage == NightShiftStage.FIN_DRIVE_CREDITS ||
            state.prologue.nightShiftStage == NightShiftStage.FIN_BY_CARD

        if (isNight && !isCreditsDrive) {
            buf.addFlashlightCone(cx - 12f, cy - 26f, (-PI / 2.0).toFloat(), 140f, 0.36f, 0.92f)
            buf.addFlashlightCone(cx + 12f, cy - 26f, (-PI / 2.0).toFloat(), 140f, 0.36f, 0.92f)
        }

        // Roadside houses, gas station & approaching diner during the day drive (skipped during ending credits)
        if (!isNight && !isCreditsDrive) {
            DinerAndRoadRenderer.drawApproachLandmarks(
                buf = buf,
                scroll = state.driveScroll,
                sawDinerPhase = state.prologue.sawDinerSign,
                dinerApproachY = state.dinerApproachY
            )
        }

        // Background passing traffic vehicles (cars & campers)
        if (!isCreditsDrive) {
            for (v in state.trafficVehicles) {
                DinerAndRoadRenderer.drawTrafficVehicleTopDown(buf, v, isNight)
            }
        }

        // Draw passing oncoming semi-truck (tráiler) in the left lane!
        if (!isNight && !isCreditsDrive && state.truckActive) {
            drawOncomingSemiTruck(188, state.truckY.roundToInt())
        }

        // Draw Jack's vintage top-down camper van!
        drawCamperTopDown(cx, cy, isNight && !isCreditsDrive)

        if (isCreditsDrive) {
            // Calm golden-dusk sunlight for the peaceful ending highway drive
            buf.blendRect(0, 0, w, h, 0xFFFFD89B.toInt(), 28)
            buf.blendRect(0, 0, w, h / 3, 0xFF3E5573.toInt(), 42)
        } else if (isNight) {
            buf.applyTintMultiply(0.76f, 0.80f, 0.96f)
            // Keep headlights & taillights punchy
            buf.addGlowCircle(cx - 12, cy - 30, 22, 180, 165, 110, 0.45f)
            buf.addGlowCircle(cx + 12, cy - 30, 22, 180, 165, 110, 0.45f)
            buf.addGlowCircle(cx - 12, cy + 32, 14, 190, 45, 35, 0.65f)
            buf.addGlowCircle(cx + 12, cy + 32, 14, 190, 45, 35, 0.65f)
            core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
        } else {
            // Subtle warm afternoon sunlight streaks across forest
            buf.blendRect(0, 0, w, h, 0xFFFFDDA6.toInt(), 18)
        }
    }

    private fun drawOncomingSemiTruck(cx: Int, cy: Int) {
        // Long white/silver cargo trailer behind the red cab (heading DOWN the left lane!)
        val tw = 44
        val trailerH = 128
        val tx = cx - tw / 2
        val ty = cy - trailerH
        // Shadow
        buf.blendRect(tx + 4, ty + 4, tw + 2, trailerH + 48, 0xFF0A0D12.toInt(), 110)
        // Cargo box
        buf.fillRect(tx, ty, tw, trailerH, 0xFFE6E8EC.toInt())
        buf.rectBorder(tx, ty, tw, trailerH, 0xFF474E59.toInt())
        buf.fillRect(tx + 4, ty + 6, tw - 8, trailerH - 12, 0xFFD5DAE2.toInt())
        for (ry in (ty + 18) until (ty + trailerH - 10) step 22) {
            buf.fillRect(tx + 2, ry, tw - 4, 2, 0xFFBAC2CE.toInt())
        }
        // Subtle blue stripe along trailer
        buf.fillRect(tx + 3, ty + 4, 3, trailerH - 8, 0xFF3E6894.toInt())
        buf.fillRect(tx + tw - 6, ty + 4, 3, trailerH - 8, 0xFF3E6894.toInt())

        // Hitch connector
        buf.fillRect(cx - 5, cy, 10, 6, 0xFF20242A.toInt())

        // Red tractor cab pointing DOWN toward bottom of screen
        val cabW = 40
        val cabX = cx - cabW / 2
        val cabY = cy + 5
        // Wheels
        buf.fillRect(cabX - 3, cabY + 6, 4, 12, 0xFF14161A.toInt())
        buf.fillRect(cabX + cabW - 1, cabY + 6, 4, 12, 0xFF14161A.toInt())
        buf.fillRect(cabX - 3, cabY + 28, 4, 11, 0xFF14161A.toInt())
        buf.fillRect(cabX + cabW - 1, cabY + 28, 4, 11, 0xFF14161A.toInt())
        buf.fillRect(tx - 3, ty + 16, 4, 14, 0xFF14161A.toInt())
        buf.fillRect(tx + tw - 1, ty + 16, 4, 14, 0xFF14161A.toInt())
        buf.fillRect(tx - 3, ty + 36, 4, 14, 0xFF14161A.toInt())
        buf.fillRect(tx + tw - 1, ty + 36, 4, 14, 0xFF14161A.toInt())

        // Cab roof & hood
        buf.fillRect(cabX, cabY, cabW, 44, 0xFFB83A2E.toInt())
        buf.rectBorder(cabX, cabY, cabW, 44, 0xFF36120E.toInt())
        buf.fillRect(cabX + 4, cabY + 4, cabW - 8, 16, 0xFF8C2A21.toInt()) // sleeper roof
        buf.fillRect(cabX + 3, cabY + 22, cabW - 6, 7, 0xFF283D4A.toInt()) // windshield
        buf.fillRect(cabX + 5, cabY + 23, 10, 2, 0xFF88B4CC.toInt()) // glare
        buf.fillRect(cabX + 5, cabY + 30, cabW - 10, 12, 0xFFCF4538.toInt()) // front hood
        // Chrome grille + bright oncoming headlights
        buf.fillRect(cabX + 10, cabY + 42, cabW - 20, 4, 0xFFD9DEE6.toInt())
        buf.fillRect(cabX + 3, cabY + 42, 6, 3, 0xFFFFF2A6.toInt())
        buf.fillRect(cabX + cabW - 9, cabY + 42, 6, 3, 0xFFFFF2A6.toInt())
        buf.addGlowCircle(cabX + 6, cabY + 46, 18, 220, 200, 120, 0.45f)
        buf.addGlowCircle(cabX + cabW - 6, cabY + 46, 18, 220, 200, 120, 0.45f)
    }

    private fun drawCamperTopDown(cx: Int, cy: Int, isNight: Boolean) {
        // Drop shadow
        buf.blendRect(cx - 18, cy - 26, 40, 62, 0xFF0A0D12.toInt(), 120)
        // Wheels sticking slightly out
        buf.fillRect(cx - 19, cy - 18, 3, 10, 0xFF14161A.toInt())
        buf.fillRect(cx + 16, cy - 18, 3, 10, 0xFF14161A.toInt())
        buf.fillRect(cx - 19, cy + 12, 3, 10, 0xFF14161A.toInt())
        buf.fillRect(cx + 16, cy + 12, 3, 10, 0xFF14161A.toInt())

        // Main camper body (cream top + olive forest stripe)
        buf.fillRect(cx - 16, cy - 28, 32, 58, 0xFFE5DAC2.toInt())
        buf.rectBorder(cx - 16, cy - 28, 32, 58, 0xFF2B2822.toInt())
        // Side olive trim stripe
        buf.fillRect(cx - 15, cy - 8, 3, 36, 0xFF536E48.toInt())
        buf.fillRect(cx + 12, cy - 8, 3, 36, 0xFF536E48.toInt())
        // Hood & dark windshield
        buf.fillRect(cx - 14, cy - 26, 28, 10, 0xFFC7BFA8.toInt())
        buf.fillRect(cx - 13, cy - 16, 26, 7, 0xFF283D4A.toInt())
        buf.fillRect(cx - 11, cy - 15, 8, 2, 0xFF7CA4BD.toInt()) // windshield glint
        // Roof AC unit & skylight hatch
        buf.fillRect(cx - 9, cy - 4, 18, 14, 0xFFF2ECE0.toInt())
        buf.rectBorder(cx - 9, cy - 4, 18, 14, 0xFF8C8575.toInt())
        buf.fillRect(cx - 6, cy + 14, 12, 8, 0xFF536E48.toInt())
        // Spare tire mounted on back
        buf.fillRect(cx - 5, cy + 29, 10, 3, 0xFF1E2024.toInt())
        // Headlights & taillights
        val hl = if (isNight) 0xFFFFF0A6.toInt() else 0xFFE5DEC8.toInt()
        buf.fillRect(cx - 13, cy - 29, 5, 2, hl)
        buf.fillRect(cx + 8, cy - 29, 5, 2, hl)
        buf.fillRect(cx - 13, cy + 28, 5, 2, 0xFFD93E30.toInt())
        buf.fillRect(cx + 8, cy + 28, 5, 2, 0xFFD93E30.toInt())
    }

    private fun renderDiner(timeSec: Float, state: GameUiState) {
        buf.clear(0xFF1B191C.toInt())

        // Exterior sunny parking strip glimpsed through top/bottom windows
        buf.fillRect(68, 42, 344, 24, 0xFF536E48.toInt())
        buf.fillRect(68, 214, 344, 36, 0xFF474C54.toInt())

        // Retro checkerboard floor (16x16 tiles)
        val f = PrologueMaps.DINER_FLOOR
        val fx = f.x.toInt()
        val fy = f.y.toInt()
        val fw = f.w.toInt()
        val fh = f.h.toInt()
        for (ty in 0 until fh step 12) {
            for (tx in 0 until fw step 12) {
                val isLight = ((tx / 12) + (ty / 12)) % 2 == 0
                buf.fillRect(
                    fx + tx,
                    fy + ty,
                    minOf(12, fw - tx),
                    minOf(12, fh - ty),
                    if (isLight) 0xFFE2D8C4.toInt() else 0xFF3E444A.toInt()
                )
            }
        }

        // Walls (warm cream upper + turquoise diner wainscot)
        buf.fillRect(fx - 6, fy - 22, fw + 12, 22, 0xFF543C2E.toInt())
        buf.fillRect(fx, fy - 18, fw, 14, 0xFFEADBC0.toInt())
        buf.fillRect(fx, fy - 5, fw, 5, 0xFF3E7A78.toInt())
        buf.rectBorder(fx - 6, fy - 22, fw + 12, fh + 28, 0xFF241B16.toInt())

        // Diner neon sign band
        buf.fillRect(156, fy - 16, 84, 10, 0xFF2B1C1A.toInt())
        buf.fillRect(160, fy - 13, 76, 4, 0xFFFF8C4A.toInt())

        // BAÑO door (upper right corner)
        buf.fillRect(310, fy - 17, 32, 19, 0xFF475C6B.toInt())
        buf.rectBorder(310, fy - 17, 32, 19, 0xFF1E2930.toInt())
        buf.fillRect(316, fy - 13, 20, 6, 0xFFE8EEF2.toInt()) // sign plate
        buf.fillRect(334, fy - 7, 3, 2, 0xFFE6BA55.toInt()) // knob

        // Front exit door (bottom center)
        buf.fillRect(222, fy + fh - 3, 44, 10, 0xFF6B8A9E.toInt())
        buf.rectBorder(222, fy + fh - 3, 44, 10, 0xFF243038.toInt())

        // Bárbara waitress NPC behind counter when barbaraY < 98f
        if (state.barbaraY < 98f) {
            drawDinerWaitress(state.barbaraX.roundToInt(), state.barbaraY.roundToInt(), timeSec)
        }

        // Service counter (Bárbara walks cleanly around the right end without crossing it)
        val c = PrologueMaps.DINER_COUNTER
        buf.fillRect(c.x.toInt(), c.y.toInt(), c.w.toInt(), c.h.toInt(), 0xFF9E3F35.toInt())
        buf.fillRect(c.x.toInt(), c.y.toInt(), c.w.toInt(), 10, 0xFFECE4D2.toInt())
        buf.rectBorder(c.x.toInt(), c.y.toInt(), c.w.toInt(), c.h.toInt(), 0xFF3E1C18.toInt())
        // Coffee pot & pie dome on counter
        buf.fillRect(114, c.y.toInt() - 2, 12, 10, 0xFF2C2F36.toInt())
        buf.fillRect(256, c.y.toInt() - 1, 14, 9, 0xFFC5DBE8.toInt())
        // Round red bar stools with seated customers on the stools (plus mugs on the counter!)
        for (sx in 110..274 step 32) {
            buf.fillRect(sx, c.bottom.toInt() + 2, 10, 8, 0xFFC4493D.toInt())
            buf.rectBorder(sx, c.bottom.toInt() + 2, 10, 8, 0xFF3E1915.toInt())
            // Stool chrome leg
            buf.fillRect(sx + 4, c.bottom.toInt() + 10, 2, 3, 0xFF7C858F.toInt())
        }
        // Coffee mugs placed in front of seated bar customers
        buf.fillRect(113, c.y.toInt() + 14, 4, 4, 0xFFF2ECE0.toInt())
        buf.fillRect(177, c.y.toInt() + 14, 4, 4, 0xFFF2ECE0.toInt())
        buf.fillRect(241, c.y.toInt() + 14, 4, 4, 0xFFF2ECE0.toInt())
        buf.fillRect(273, c.y.toInt() + 14, 4, 4, 0xFFF2ECE0.toInt())

        // Customers seated directly ON the bar stools facing the counter!
        DinerAndRoadRenderer.drawDinerCustomer(buf, 115, 106, 0xFF3B668C.toInt(), 0xFF473322.toInt(), timeSec, 0.3f)
        DinerAndRoadRenderer.drawDinerCustomer(buf, 179, 106, 0xFF6B655B.toInt(), 0xFF2B221D.toInt(), timeSec, 2.4f)
        DinerAndRoadRenderer.drawDinerCustomer(buf, 243, 106, 0xFF8C465E.toInt(), 0xFF2B221D.toInt(), timeSec, 1.8f)

        // Bárbara waitress NPC in front aisle when walking to/from tables
        if (state.barbaraY >= 98f) {
            drawDinerWaitress(state.barbaraX.roundToInt(), state.barbaraY.roundToInt(), timeSec)
        }

        // Right-side NPC table with Customer 3 ("Cliente") + companion both seated properly!
        DinerAndRoadRenderer.drawNpcSideTableWithCustomers(buf, PrologueMaps.DINER_NPC_TABLE, timeSec)

        // Red vinyl booths — seated Jack renders tucked behind the formica table top (never on top!)
        val chosen = state.prologue.chosenSeatId
        val seatBoothId = chosen ?: InteractableId.DINER_BOOTH
        val booths = listOf(
            InteractableId.DINER_BOOTH_LEFT to PrologueMaps.DINER_BOOTH_LEFT,
            InteractableId.DINER_BOOTH to PrologueMaps.DINER_BOOTH_RIGHT,
            InteractableId.DINER_BOOTH_BOTTOM to PrologueMaps.DINER_BOOTH_BOTTOM
        )
        for ((bid, rect) in booths) {
            val jackHere = state.sittingAtBooth && seatBoothId == bid
            drawBoothBackBench(rect)
            if (jackHere) {
                val eatingBob = if (state.prologue.dinerStage == DinerStage.EATING_FOOD && sin(timeSec * 6f) > 0.3f) 1 else 0
                drawJackSeatedAtBooth(rect.centerX.roundToInt(), rect.y.toInt() + 14 + eatingBob, timeSec)
            }
            drawBoothTableAndFrontBench(rect)
            if (state.plateOnTable && chosen == bid) {
                DinerAndRoadRenderer.drawMealAndDrinkOnBooth(buf, rect, state.prologue.drinkOrdered)
            }
        }

        // Jukebox & plant
        val jb = PrologueMaps.DINER_JUKEBOX
        buf.fillRect(jb.x.toInt(), jb.y.toInt(), jb.w.toInt(), jb.h.toInt(), 0xFF6B3E28.toInt())
        val glow = if (sin(timeSec * 5f) > 0) 0xFFFFB242.toInt() else 0xFF68E8C8.toInt()
        buf.fillRect(jb.x.toInt() + 4, jb.y.toInt() + 4, 20, 8, glow)
        val pl = PrologueMaps.DINER_PLANT
        buf.fillRect(pl.x.toInt() + 4, pl.y.toInt() + 10, 14, 12, 0xFF8C4E32.toInt())
        buf.fillRect(pl.x.toInt(), pl.y.toInt(), 22, 12, 0xFF47753E.toInt())

        // Standing player sprite (when not seated at a booth)
        core.drawDroppedItemsPublic(state)
        if (!state.sittingAtBooth) {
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
        }

        drawOverlaysForScene(timeSec, state)

        // Warm sunny diner atmosphere
        buf.addGlowCircle(210, 140, 165, 110, 80, 42, 0.25f)
        buf.blendRect(fx, fy, fw, 42, 0xFFFFE5AE.toInt(), 22)
        if (state.flashlightOn) drawJackFlashlight(state, strength = 0.85f)
    }

    private fun drawBoothBackBench(r: PixelRect) {
        val x = r.x.toInt()
        val y = r.y.toInt()
        val w = r.w.toInt()
        buf.fillRect(x, y, w, 10, 0xFF8F342D.toInt())
        buf.rectBorder(x, y, w, 10, 0xFF3E1915.toInt())
    }

    private fun drawBoothTableAndFrontBench(r: PixelRect) {
        val x = r.x.toInt()
        val y = r.y.toInt()
        val w = r.w.toInt()
        val h = r.h.toInt()
        // Formica table top (overlaps seated Jack's lap naturally!)
        buf.fillRect(x + 4, y + 11, w - 8, h - 22, 0xFFEAE2D0.toInt())
        buf.rectBorder(x + 4, y + 11, w - 8, h - 22, 0xFF6B655B.toInt())
        // Bottom red vinyl bench
        buf.fillRect(x, y + h - 10, w, 10, 0xFF8F342D.toInt())
        buf.rectBorder(x, y + h - 10, w, 10, 0xFF3E1915.toInt())
    }

    private fun drawJackSeatedAtBooth(cx: Int, seatY: Int, timeSec: Float) {
        val breath = if (sin(timeSec * 2.2f) > 0.6f) -1 else 0
        // Seated torso tucked behind the table (facing DOWN so Jack's face is visible)
        buf.fillRect(cx - 5, seatY - 12 + breath, 10, 9, 0xFF506B47.toInt()) // jacket
        buf.fillRect(cx - 7, seatY - 10 + breath, 2, 6, 0xFF384C32.toInt()) // left arm
        buf.fillRect(cx + 5, seatY - 10 + breath, 2, 6, 0xFF384C32.toInt()) // right arm
        buf.fillRect(cx + 2, seatY - 10 + breath, 2, 2, 0xFFE8BC58.toInt()) // badge
        buf.fillRect(cx - 4, seatY - 20 + breath, 8, 8, 0xFFE2B48E.toInt()) // head
        buf.fillRect(cx - 5, seatY - 22 + breath, 10, 4, 0xFF4B2E1E.toInt()) // hair
        buf.fillRect(cx - 3, seatY - 22 + breath, 6, 2, 0xFF6E4730.toInt()) // hair highlight
        buf.fillRect(cx - 2, seatY - 17 + breath, 1, 2, 0xFF1A1412.toInt()) // left eye
        buf.fillRect(cx + 1, seatY - 17 + breath, 1, 2, 0xFF1A1412.toInt()) // right eye
    }

    private fun drawDinerWaitress(x: Int, y: Int, timeSec: Float) {
        val bob = if (sin(timeSec * 2.5f) > 0.5f) -1 else 0
        buf.fillRect(x - 5, y - 16 + bob, 10, 10, 0xFF3E7A78.toInt()) // teal dress
        buf.fillRect(x - 3, y - 15 + bob, 6, 8, 0xFFF0E6D2.toInt())  // apron
        buf.fillRect(x - 4, y - 24 + bob, 8, 8, 0xFFEBC19C.toInt())  // head
        buf.fillRect(x - 5, y - 26 + bob, 10, 4, 0xFF7E442B.toInt()) // hair
        buf.fillRect(x - 2, y - 21 + bob, 1, 2, 0xFF1A1412.toInt())
        buf.fillRect(x + 1, y - 21 + bob, 1, 2, 0xFF1A1412.toInt())
    }

    private fun renderBathroom(timeSec: Float, state: GameUiState) {
        buf.clear(0xFF12181E.toInt())
        val f = PrologueMaps.BATH_FLOOR
        val fx = f.x.toInt()
        val fy = f.y.toInt()
        val fw = f.w.toInt()
        val fh = f.h.toInt()

        // Cool white/sage ceramic tile floor
        for (ty in 0 until fh step 12) {
            for (tx in 0 until fw step 12) {
                val alt = ((tx / 12) + (ty / 12)) % 2 == 0
                buf.fillRect(
                    fx + tx,
                    fy + ty,
                    minOf(12, fw - tx),
                    minOf(12, fh - ty),
                    if (alt) 0xFFC5D0CC.toInt() else 0xFF8FA19B.toInt()
                )
            }
        }
        buf.fillRect(fx - 4, fy - 20, fw + 8, 20, 0xFF6B7F7A.toInt())
        buf.rectBorder(fx - 4, fy - 20, fw + 8, fh + 24, 0xFF283330.toInt())

        // Stall divider + toilet
        val st = PrologueMaps.BATH_STALL
        buf.fillRect(st.x.toInt(), st.y.toInt(), st.w.toInt(), st.h.toInt(), 0xFF70828A.toInt())
        buf.rectBorder(st.x.toInt(), st.y.toInt(), st.w.toInt(), st.h.toInt(), 0xFF364247.toInt())
        buf.fillRect(st.x.toInt() + 14, st.y.toInt() + 8, 22, 18, 0xFFEAF0EE.toInt())
        buf.fillRect(st.x.toInt() + 18, st.y.toInt() + 26, 14, 10, 0xFFD9E3E0.toInt())

        // Urinal
        val u = PrologueMaps.BATH_URINAL
        buf.fillRect(u.x.toInt() + 6, u.y.toInt(), 20, 18, 0xFFEAF0EE.toInt())
        buf.rectBorder(u.x.toInt() + 6, u.y.toInt(), 20, 18, 0xFF6E7D78.toInt())

        // Sink & Mirror on right wall
        val sk = PrologueMaps.BATH_SINK
        buf.fillRect(sk.x.toInt() + 4, sk.y.toInt(), 28, 42, 0xFFEAF0EE.toInt())
        buf.rectBorder(sk.x.toInt() + 4, sk.y.toInt(), 28, 42, 0xFF5D6E69.toInt())
        buf.fillRect(sk.x.toInt() + 10, sk.y.toInt() + 10, 14, 18, 0xFF6EA0AD.toInt()) // water basin
        buf.fillRect(sk.x.toInt() + 26, sk.y.toInt() + 6, 4, 30, 0xFFAAD2E0.toInt()) // mirror strip

        // Flush handle & paper towel dispenser
        DinerAndRoadRenderer.drawBathroomFlushAndTowel(buf, state)

        // Exit door bottom center
        buf.fillRect(220, fy + fh - 3, 40, 8, 0xFF543C2E.toInt())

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

        drawOverlaysForScene(timeSec, state)

        // Subtle flickering fluorescent bathroom light
        val flicker = if (sin(timeSec * 19f) > 0.92f) 0.6f else 1.0f
        buf.applyTintMultiply(0.86f * flicker, 0.94f * flicker, 0.95f * flicker)
        if (state.flashlightOn) drawJackFlashlight(state, strength = 0.88f)
    }

    private fun renderRangerOutside(timeSec: Float, state: GameUiState) {
        buf.clear(0xFF0C1513.toInt())
        val w = buf.width
        val h = buf.height

        // Gravel road + winding dirt path east to Torre 11
        buf.fillRect(0, 134, w, 46, 0xFF3E3529.toInt())
        buf.fillRect(0, 142, w, 30, 0xFF4F4232.toInt())
        // Stone steps leading up to Ranger Office door
        buf.fillRect(198, 118, 28, 22, 0xFF5E5A52.toInt())

        // Pine forest framing top and bottom
        for (i in 0..14) {
            core.drawPineSilhouettePublic(i * 34 + 6, 54, 40 + (i % 3) * 8, 0xFF091210.toInt())
            core.drawPineSilhouettePublic(i * 34 + 14, h + 6, 48 + ((i + 1) % 3) * 10, 0xFF070E0D.toInt())
        }

        // Park wooden entrance sign & gate
        buf.fillRect(36, 102, 46, 22, 0xFF3B281B.toInt())
        buf.fillRect(88, 106, 36, 18, 0xFF5C3E28.toInt())
        buf.rectBorder(88, 106, 36, 18, 0xFF281A10.toInt())
        buf.fillRect(92, 110, 28, 6, 0xFFE5DAC2.toInt()) // "IRONBARK" plaque

        // Ranger Main Office Building
        val b = PrologueMaps.RANGER_BUILDING
        val bx = b.x.toInt()
        val by = b.y.toInt()
        buf.fillRect(bx, by, b.w.toInt(), b.h.toInt(), 0xFF4A3120.toInt())
        buf.fillRect(bx - 6, by - 4, b.w.toInt() + 12, 26, 0xFF241B16.toInt()) // roof
        buf.rectBorder(bx, by, b.w.toInt(), b.h.toInt(), 0xFF1F140D.toInt())
        // Glowing warm office windows
        buf.fillRect(bx + 18, by + 34, 34, 20, 0xFFE8A44A.toInt())
        buf.fillRect(bx + 112, by + 34, 34, 20, 0xFFE8A44A.toInt())
        // Office door
        buf.fillRect(bx + 68, by + 36, 28, 42, 0xFF2B1C12.toInt())
        buf.fillRect(bx + 88, by + 56, 4, 3, 0xFFD9AE55.toInt())

        // Glowing gravel parking bay before Jack parks the camper
        if (!state.prologue.parkedAtRanger || state.drivingInLot) {
            val rBay = PrologueMaps.RANGER_PARKING_BAY
            val p = 0.55f + 0.45f * sin(timeSec * 4.5f)
            buf.blendRect(rBay.x.toInt(), rBay.y.toInt(), rBay.w.toInt(), rBay.h.toInt(), 0xFFF2B644.toInt(), (35 + p * 45).toInt())
            buf.rectBorder(rBay.x.toInt(), rBay.y.toInt(), rBay.w.toInt(), rBay.h.toInt(), 0xFFFFD978.toInt())
        }

        // Wooden bulletin board kiosk with general park info + 3 missing persons posters!
        TrailAndBillyRenderer.drawRangerBulletinBoard(
            buf,
            highlight = !state.prologue.sawMissingBoard && !state.drivingInLot,
            timeSec = timeSec
        )

        // Arrow signpost pointing east toward Torre 11 dirt trail
        buf.fillRect(408, 112, 4, 24, 0xFF4A3220.toInt())
        buf.fillRect(398, 110, 26, 10, 0xFF7D563B.toInt())
        buf.fillRect(424, 112, 6, 6, 0xFF7D563B.toInt())

        // Depth-sort camper & Jack so walking north of the camper tucks Jack behind its roof!
        val drawCamper = {
            if (state.drivingInLot) {
                DinerAndRoadRenderer.drawCamperExteriorSide(buf, state.camperLotX.roundToInt(), state.camperLotY.roundToInt())
            } else {
                drawCamperSideParked(44, 162)
            }
        }
        val camperBottomY = if (state.drivingInLot) state.camperLotY + 18f else 208f
        if (state.drivingInLot) {
            drawCamper()
        } else {
            core.drawDroppedItemsPublic(state)
            val drawJack = {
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
                    TrailAndBillyRenderer.drawSuitcaseInHand(buf, state.playerX.roundToInt(), state.playerY.roundToInt(), state.facing)
                }
            }
            if (state.playerY < camperBottomY) {
                drawJack()
                drawCamper()
            } else {
                drawCamper()
                drawJack()
            }
        }

        drawOverlaysForScene(timeSec, state)

        // Nighttime lighting + warm porch glow + flashlight cone!
        buf.applyTintMultiply(0.45f, 0.52f, 0.72f)
        buf.addGlowCircle(bx + 82, by + 68, 72, 205, 132, 54, 0.55f)
        buf.addGlowCircle(152, 186, 42, 195, 175, 105, 0.40f) // camper idle parking light
        if (state.flashlightOn) {
            drawJackFlashlight(state, strength = 0.96f)
        }
        core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
    }

    private fun drawCamperSideParked(x: Int, y: Int) {
        buf.fillRect(x, y, 102, 44, 0xFFD9CEB6.toInt())
        buf.rectBorder(x, y, 102, 44, 0xFF28241E.toInt())
        buf.fillRect(x, y + 22, 102, 8, 0xFF536E48.toInt())
        buf.fillRect(x + 68, y + 6, 26, 16, 0xFF283E4A.toInt())
        buf.fillRect(x + 16, y + 38, 16, 10, 0xFF16181C.toInt())
        buf.fillRect(x + 70, y + 38, 16, 10, 0xFF16181C.toInt())
        buf.fillRect(x + 98, y + 24, 4, 8, 0xFFFFE594.toInt())
    }

    private fun renderRangerOffice(timeSec: Float, state: GameUiState) {
        buf.clear(0xFF0E1318.toInt())
        val f = PrologueMaps.OFFICE_FLOOR
        val fx = f.x.toInt()
        val fy = f.y.toInt()
        val fw = f.w.toInt()
        val fh = f.h.toInt()

        // Warm old office floorboards
        for (y in fy until (fy + fh) step 8) {
            buf.fillRect(fx, y, fw, 8, if ((y / 8) % 2 == 0) 0xFF6B472E.toInt() else 0xFF5E3E28.toInt())
            buf.fillRect(fx, y + 7, fw, 1, 0xFF3E2818.toInt())
        }
        // Walls
        buf.fillRect(fx - 4, fy - 22, fw + 8, 22, 0xFF472F1E.toInt())
        buf.rectBorder(fx - 4, fy - 22, fw + 8, fh + 26, 0xFF1A110A.toInt())
        // Wall park map & antlers trophy mount
        buf.fillRect(216, fy - 18, 48, 14, 0xFFDCCEA8.toInt())
        buf.fillRect(222, fy - 14, 18, 6, 0xFF5E7A52.toInt())

        // Filing cabinet, shelf, crate, desk
        val cab = PrologueMaps.OFFICE_CABINET_L
        buf.fillRect(cab.x.toInt(), cab.y.toInt(), cab.w.toInt(), cab.h.toInt(), 0xFF4D5861.toInt())
        buf.rectBorder(cab.x.toInt(), cab.y.toInt(), cab.w.toInt(), cab.h.toInt(), 0xFF202529.toInt())
        val sh = PrologueMaps.OFFICE_SHELF_R
        buf.fillRect(sh.x.toInt(), sh.y.toInt(), sh.w.toInt(), sh.h.toInt(), 0xFF543622.toInt())
        buf.rectBorder(sh.x.toInt(), sh.y.toInt(), sh.w.toInt(), sh.h.toInt(), 0xFF24160C.toInt())
        val cr = PrologueMaps.OFFICE_CRATE
        buf.fillRect(cr.x.toInt(), cr.y.toInt(), cr.w.toInt(), cr.h.toInt(), 0xFF6B4C30.toInt())
        buf.rectBorder(cr.x.toInt(), cr.y.toInt(), cr.w.toInt(), cr.h.toInt(), 0xFF2E1E10.toInt())

        val d = PrologueMaps.OFFICE_DESK
        buf.fillRect(d.x.toInt(), d.y.toInt(), d.w.toInt(), d.h.toInt(), 0xFF5C3A23.toInt())
        buf.rectBorder(d.x.toInt(), d.y.toInt(), d.w.toInt(), d.h.toInt(), 0xFF24160C.toInt())
        // Desk lamp + computer monitor Billy checks + flashlight waiting on desk!
        buf.fillRect(d.x.toInt() + 10, d.y.toInt() + 4, 10, 8, 0xFF3E6B47.toInt())
        TrailAndBillyRenderer.drawOfficeComputer(
            buf,
            isChecking = state.prologue.billyStage == BillyStage.CHECKING_COMPUTER,
            timeSec = timeSec
        )
        if (!state.prologue.hasFlashlight) {
            buf.fillRect(d.x.toInt() + 68, d.y.toInt() + 8, 12, 4, 0xFFE6BA53.toInt())
        }

        // South exit door
        buf.fillRect(222, fy + fh - 3, 36, 9, 0xFF3B2416.toInt())

        // Billy Ranger sprite (hidden before scare trigger!)
        if (state.chiefVisible) {
            drawChiefSprite(state.chiefX.roundToInt(), state.chiefY.roundToInt(), timeSec)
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
            holdingBearSpray = state.prologue.hasBearSpray && state.droppedItems.none { it.itemId == "bear_spray" },
            sprayMistTimer = state.sprayMistTimer
        )
        if (state.carryingSuitcase) {
            TrailAndBillyRenderer.drawSuitcaseInHand(buf, state.playerX.roundToInt(), state.playerY.roundToInt(), state.facing)
        }

        drawOverlaysForScene(timeSec, state)

        // Moody dim wood office lighting
        buf.applyTintMultiply(0.68f, 0.65f, 0.62f)
        buf.addGlowCircle(206, 96, 96, 175, 118, 48, 0.45f)
        if (state.flashlightOn) {
            drawJackFlashlight(state, strength = 0.72f)
        }
    }

    private fun drawChiefSprite(x: Int, y: Int, timeSec: Float) {
        buf.blendRect(x - 7, y - 2, 14, 5, 0xFF0E0906.toInt(), 120)
        val bob = if (sin(timeSec * 3.0f) > 0.6f) -1 else 0
        val topY = y - 26 + bob
        // Boots & trousers
        buf.fillRect(x - 4, y - 8, 3, 8, 0xFF2B241E.toInt())
        buf.fillRect(x + 1, y - 8, 3, 8, 0xFF2B241E.toInt())
        // Chief coat + badge
        buf.fillRect(x - 6, topY + 11, 12, 11, 0xFF4A3D2E.toInt())
        buf.fillRect(x + 2, topY + 14, 2, 2, 0xFFE8BC58.toInt())
        // Head + gray mustache
        buf.fillRect(x - 5, topY + 4, 10, 8, 0xFFCC9C79.toInt())
        buf.fillRect(x - 4, topY + 9, 8, 2, 0xFFB8B3AA.toInt())
        buf.fillRect(x - 3, topY + 7, 2, 2, 0xFF14161A.toInt())
        buf.fillRect(x + 1, topY + 7, 2, 2, 0xFF14161A.toInt())
        // Wide-brimmed Smokey hat
        buf.fillRect(x - 8, topY + 3, 16, 2, 0xFF4F3E2A.toInt())
        buf.fillRect(x - 5, topY - 2, 10, 5, 0xFF6B5338.toInt())
    }

    private fun renderTowerBase(timeSec: Float, state: GameUiState) {
        buf.clear(0xFF080E12.toInt())
        val w = buf.width
        val h = buf.height

        // Winding dirt road from west entering Tower 11 clearing
        buf.fillRect(0, 146, 360, 44, 0xFF3E3428.toInt())
        buf.fillRect(0, 152, 340, 32, 0xFF4D4031.toInt())

        // Dense tall pine forest surrounding clearing
        for (i in 0..14) {
            core.drawPineSilhouettePublic(i * 34 + 4, 52, 46 + (i % 3) * 10, 0xFF060C0E.toInt())
            core.drawPineSilhouettePublic(i * 36 + 10, h + 10, 50 + ((i + 1) % 3) * 10, 0xFF050A0C.toInt())
        }

        // Portable bathroom / outhouse near Tower 11 base!
        val highlightOuthouse = state.prologue.nightShiftStage == NightShiftStage.N5_OUTHOUSE_PEE
        TrailAndBillyRenderer.drawTowerOuthouse(buf, highlight = highlightOuthouse, timeSec = timeSec)

        // Industrial Generator P 2500 on the right side of the clearing
        val genNeedsFuel = state.prologue.nightShiftStage == NightShiftStage.N5_GENERATOR_OUTAGE
        val genRunning = !genNeedsFuel && !state.prologue.n5PowerOutageActive
        TrailAndBillyRenderer.drawGeneratorP2500(
            buf = buf,
            needsFuel = genNeedsFuel,
            isRunning = genRunning,
            timeSec = timeSec
        )

        // Storage shed (cobertizo) near Tower 11 base
        val highlightShed = (!state.prologue.hasFirewood &&
            state.prologue.nightShiftStage == NightShiftStage.NEED_FIREWOOD) ||
            (!state.prologue.n2HasFirewood &&
                state.prologue.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD) ||
            (!state.prologue.n3SilasHasWood &&
                state.prologue.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD)
        ShedRenderer.drawExteriorShed(
            buf = buf,
            highlightDoor = highlightShed,
            timeSec = timeSec,
            powerOn = !state.prologue.n5PowerOutageActive
        )

        // Wooden signpost "TORRE 11"
        buf.fillRect(222, 118, 4, 24, 0xFF47301E.toInt())
        buf.fillRect(210, 114, 28, 10, 0xFF704D32.toInt())
        buf.rectBorder(210, 114, 28, 10, 0xFF281A0E.toInt())

        // Towering Base of Torre 11 (massive wooden legs + staircase going UP!)
        val t = PrologueMaps.BASE_TOWER_FOOTPRINT
        val tx = t.x.toInt()
        val ty = t.y.toInt()
        // Shadow footprint
        buf.blendRect(tx + 4, ty + 20, 112, 74, 0xFF04060A.toInt(), 150)
        // Four corner timber legs
        buf.fillRect(tx + 10, ty - 40, 10, 126, 0xFF2B1C14.toInt())
        buf.fillRect(tx + 96, ty - 40, 10, 126, 0xFF2B1C14.toInt())
        // Horizontal beams & X-braces
        buf.fillRect(tx + 10, ty + 20, 96, 6, 0xFF3E291C.toInt())
        buf.fillRect(tx + 10, ty + 58, 96, 6, 0xFF3E291C.toInt())
        buf.blendLine(tx + 16, ty + 24, tx + 96, ty + 58, 0xFF3A2518.toInt(), 255)
        buf.blendLine(tx + 96, ty + 24, tx + 16, ty + 58, 0xFF3A2518.toInt(), 255)

        // Glowing warm cabin window high above (dark during N5 power outage!)
        if (state.prologue.n5PowerOutageActive) {
            buf.fillRect(tx + 28, ty - 56, 60, 20, 0xFF141C24.toInt())
        } else {
            buf.fillRect(tx + 28, ty - 56, 60, 20, 0xFFE6A245.toInt())
            buf.addGlowCircle(tx + 58, ty - 42, 70, 200, 130, 50, 0.35f)
        }

        // Wooden zig-zag stairs leading UP into the darkness
        for (s in 0..8) {
            val sx = tx + 24 + s * 6
            val sy = ty + 84 - s * 8
            buf.fillRect(sx, sy, 26, 5, 0xFF704C31.toInt())
            buf.rectBorder(sx, sy, 26, 5, 0xFF2B1B0F.toInt())
        }

        // Jack's parked escape camper at the west road entrance during the finale escape
        val st = state.prologue.nightShiftStage
        if (st == NightShiftStage.FIN_BASE_HIDE_OUTHOUSE || st == NightShiftStage.FIN_BASE_RUN_CAMPER) {
            drawCamperSideParked(22, 152)
            if (st == NightShiftStage.FIN_BASE_RUN_CAMPER) {
                buf.addGlowCircle(122, 180, 26, 255, 225, 130, 0.45f)
            }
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
            holdingBearSpray = state.prologue.hasBearSpray && state.droppedItems.none { it.itemId == "bear_spray" },
            sprayMistTimer = state.sprayMistTimer,
            hasFlashlightInLeftHand = state.prologue.hasFlashlight && state.droppedItems.none { it.itemId == "flashlight" },
            equippedRightItemId = if (state.holdingFirewood) "firewood" else state.equippedItemId?.takeIf { it != "flashlight" && it != "firewood" }
        )
        if (state.carryingSuitcase) {
            TrailAndBillyRenderer.drawSuitcaseInHand(buf, state.playerX.roundToInt(), state.playerY.roundToInt(), state.facing)
        }

        if (state.silasVisible) {
            val shadowDark = if (state.silasShadowTimer > 0f) {
                (state.silasShadowTimer / 1.35f).coerceIn(0f, 1f)
            } else {
                state.silasFadeDarkness.coerceIn(0f, 1f)
            }
            TrailAndBillyRenderer.drawSilasSprite(
                buf = buf,
                x = state.silasX.roundToInt(),
                y = state.silasY.roundToInt(),
                timeSec = timeSec,
                walkingLeft = state.silasLeaving,
                darkness = shadowDark
            )
        }

        if (state.cultistVisible) {
            TrailAndBillyRenderer.drawHornedCultistSprite(
                buf = buf,
                x = state.cultistX.roundToInt(),
                y = state.cultistY.roundToInt(),
                timeSec = timeSec,
                facingRight = state.playerX > state.cultistX,
                running = true
            )
        }

        drawOverlaysForScene(timeSec, state)

        if (state.prologue.isDay2 && !state.prologue.after907Return) {
            buf.applyTintMultiply(1.0f, 0.96f, 0.88f)
            if (state.flashlightOn) {
                drawJackFlashlight(state, strength = 0.85f)
            }
        } else {
            // Deep creepy forest night + Jack's flashlight cone cutting through!
            buf.applyTintMultiply(0.32f, 0.40f, 0.60f)
            buf.addGlowCircle(tx + 58, ty + 82, 48, 175, 118, 52, 0.38f) // gentle hint at stairs
            if (state.flashlightOn) {
                drawJackFlashlight(state, strength = 1.0f)
            }
            core.drawExteriorRainPublic(timeSec, onlyOutsideCabin = false)
        }
        // Keep Silas faintly visible through the dark forest night so his pale silhouette & shadow fade read clearly
        if (state.silasVisible && !state.prologue.isDay2) {
            val reveal = (1f - state.silasFadeDarkness).coerceIn(0.25f, 1f)
            buf.addGlowCircle(state.silasX.roundToInt(), state.silasY.roundToInt() - 16, 28, 150, 170, 190, 0.22f * reveal)
        }
    }

    private fun drawJackFlashlight(state: GameUiState, strength: Float) {
        if (state.droppedItems.any { it.itemId == "flashlight" }) return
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
            range = 148f,
            halfSpreadRad = 0.46f,
            strength = strength
        )
    }

    private fun drawOverlaysForScene(timeSec: Float, state: GameUiState) {
        if (state.emotion != Emotion.NONE) {
            core.drawEmotionBubblePublic(
                cx = state.playerX.roundToInt(),
                topY = state.playerY.roundToInt() - (if (state.isStealth) 28 else 32),
                emotion = state.emotion,
                timeSec = timeSec
            )
        }
        state.nearbyInteractable?.let { target ->
            if (state.activeDialogue == null && state.activeChoice == null) {
                val mx = (target.zone.centerX + target.promptOffsetX).roundToInt()
                val my = (target.zone.centerY + target.promptOffsetY + sin(timeSec * 5f) * 1.8f).roundToInt()
                core.drawInteractMarkerPublic(mx, my)
            }
        }
    }
}
