package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.DoorSliding
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ActionKind
import com.example.game.ControlMode
import com.example.game.GameUiState
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ForestTeal
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanel
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Multi-touch Android controls overlay (GDD Section 7):
 * Left: D-Pad en Cruz or Virtual Joystick (user selectable in Options).
 * Right: Large contextual Action button, Flashlight toggle, Stealth toggle.
 */
@Composable
fun TouchControlsOverlay(
    uiState: GameUiState,
    onMoveInput: (Float, Float) -> Unit,
    onActionPressed: () -> Unit,
    onFlashlightToggle: () -> Unit,
    onStealthToggle: () -> Unit,
    onSprintChanged: (Boolean) -> Unit,
    onUseEquippedItem: () -> Unit,
    onSetDownHeld: () -> Unit = {},
    onHideUnderBed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = remember(uiState.settings.language) { com.example.game.GameStrings.of(uiState.settings.language) }
    val opacity = uiState.settings.controlsOpacity
    val isHighway = uiState.scene == com.example.game.SceneId.PROLOGUE_DRIVE_DAY ||
        uiState.scene == com.example.game.SceneId.PROLOGUE_DRIVE_NIGHT
    val overlayBlocking = uiState.showMissingBoard || uiState.showRulesBoard || uiState.showRainbowComputer ||
        uiState.showWindMeter || uiState.showThermometer || uiState.showBinocularsSky || uiState.showSleep326 ||
        uiState.showNoche2Card || uiState.showBinocularsShadows || uiState.showCameraViewfinder ||
        uiState.showBinocularsSmoke || uiState.showKaylaPhone || uiState.show837Card || uiState.showEnding907 ||
        uiState.showCasserolePrep || uiState.showEatCasserole || uiState.showEnding227 ||
        uiState.showDiscoveredGameOver || uiState.showSkullAtDoor || uiState.showNoche3Card ||
        uiState.showNoche3Monologue || uiState.showTime834Card ||
        uiState.showDirtyBinoculars || uiState.showFlareSky ||
        uiState.showN5MonologueCard || uiState.showN5TwoNightsCard || uiState.showN5Time918Card ||
        uiState.showOuthouseMic || uiState.showN5OneWeekLaterCard ||
        uiState.showFinMonologueCard || uiState.showFinTime234Card ||
        uiState.showCultBinoculars || uiState.showCultCamera ||
        uiState.showUnderBedMic || uiState.showOuthouseHideMic || uiState.showFinCaughtGameOver ||
        uiState.showFinEpilogue1 || uiState.showFinEpilogue2 || uiState.showFinEpilogue3 ||
        uiState.showFinCreditsDrive || uiState.showFinByCard || uiState.showFinEndBlackMenu ||
        uiState.showStoryGuide || uiState.showTimeCardText != null
    val isChaseStage = uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.FIN_STAIRS_CHASE ||
        uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.FIN_BASE_HIDE_OUTHOUSE ||
        uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.FIN_BASE_RUN_CAMPER
    val hideMovePad = overlayBlocking || (uiState.activeDialogue != null && !isHighway) || uiState.activeChoice != null ||
        (uiState.sittingAtBooth && !uiState.drivingInLot) || uiState.sittingAtDesk || uiState.lyingInBed
    val canEatSeated = uiState.sittingAtBooth &&
        uiState.prologue.dinerStage == com.example.game.DinerStage.EATING_FOOD &&
        uiState.plateOnTable
    val showActionCluster = !overlayBlocking && uiState.activeDialogue == null && uiState.activeChoice == null && !isHighway
    val isFlashlightDropped = uiState.droppedItems.any { it.itemId == "flashlight" }
    val hasFlashlight = (uiState.prologue.hasFlashlight || uiState.scene == com.example.game.SceneId.TOWER_CABIN) && !isFlashlightDropped
    val canSetDownHeld = uiState.holdingSupplyBox || uiState.holdingFirewood || (uiState.equippedItemId != null && uiState.equippedItemId != "flashlight" && uiState.equippedItemId != "firewood")
    val canHideUnderBed = uiState.nearbyInteractable?.id == com.example.game.InteractableId.BED &&
        !uiState.lyingInBed &&
        uiState.prologue.nightShiftStage != com.example.game.NightShiftStage.FIN_HIDE_UNDER_BED
    val contextLabel = when {
        uiState.drivingInLot -> "BAJAR / ESTACIONAR"
        canEatSeated -> "COMER Y BEBER"
        uiState.lyingInBed && (uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.WAKE_IN_BED ||
            uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.FIN_STAND_UP_RADIO) -> "LEVANTARSE"
        uiState.scene == com.example.game.SceneId.PROLOGUE_TOWER_STAIRS && uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.DAY2_COFFEE_SIP -> "SORBO DE CAFÉ"
        uiState.scene == com.example.game.SceneId.PROLOGUE_TOWER_STAIRS && uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.DAY2_TAKE_PHOTO -> "TOMAR FOTO"
        uiState.scene == com.example.game.SceneId.PROLOGUE_TOWER_STAIRS && uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.DAY2_FINISH_COFFEE -> "ACABAR CAFÉ"
        else -> uiState.nearbyInteractable?.label?.uppercase()
    }

    val hideTouchButtons = uiState.isTvMode || !uiState.settings.showTouchControls
    val padH = if (uiState.isTvMode) 36.dp else 20.dp
    val padV = if (uiState.isTvMode) 22.dp else 14.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars))
            .padding(horizontal = padH, vertical = padV)
    ) {
        if (hideTouchButtons) {
            if (showActionCluster) {
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.FIN_BASE_HIDE_OUTHOUSE &&
                        uiState.baseHideTimer > 0f
                    ) {
                        val secs = kotlin.math.ceil(uiState.baseHideTimer).toInt().coerceAtLeast(0)
                        Box(
                            modifier = Modifier
                                .background(Color(0xE67A1919), RoundedCornerShape(4.dp))
                                .border(1.5.dp, Color(0xFFFFB2A8), RoundedCornerShape(4.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("base_hide_countdown_badge")
                        ) {
                            Text(
                                text = "ESCÓNDETE: ${secs}s",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFFFECEA),
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                    contextLabel?.let { lbl ->
                        Box(
                            modifier = Modifier
                                .background(Color(0xE6121A24), RoundedCornerShape(4.dp))
                                .border(1.5.dp, AmberGlow, RoundedCornerShape(4.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "[A / E]  $lbl",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AmberBright,
                                    fontSize = if (uiState.isTvMode) 13.sp else 11.sp
                                )
                            )
                        }
                    }
                    ControllerHintBar(
                        inputType = if (uiState.activeInputHintType == "TOUCH") "GAMEPAD" else uiState.activeInputHintType,
                        language = uiState.settings.language,
                        isTvMode = uiState.isTvMode
                    )
                }
            }
            return@Box
        }

        if (!hideMovePad) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .alpha(opacity)
            ) {
                when (uiState.settings.controlMode) {
                    ControlMode.DPAD -> VirtualDPad(onMoveInput = onMoveInput)
                    ControlMode.JOYSTICK -> VirtualJoystick(onMoveInput = onMoveInput)
                }
            }
        }

        // Action cluster bottom-right
        if (showActionCluster) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .alpha(opacity.coerceAtLeast(0.65f)),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Countdown chip while running to hide in the portable bathroom
                if (uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.FIN_BASE_HIDE_OUTHOUSE &&
                    uiState.baseHideTimer > 0f
                ) {
                    val secs = kotlin.math.ceil(uiState.baseHideTimer).toInt().coerceAtLeast(0)
                    Box(
                        modifier = Modifier
                            .background(Color(0xE67A1919), RoundedCornerShape(4.dp))
                            .border(1.5.dp, Color(0xFFFFB2A8), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("base_hide_countdown_badge")
                    ) {
                        Text(
                            text = "ESCÓNDETE: ${secs}s",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFFFECEA),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Contextual target label badge above buttons
                contextLabel?.let { lbl ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xD9121A24), RoundedCornerShape(4.dp))
                            .border(1.dp, AmberGlow, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AmberBright,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Always-available hold-to-sprint CORRER button whenever movement is enabled
                if (!hideMovePad) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                when {
                                    uiState.isSprinting -> Color(0xFFE04B3E)
                                    isChaseStage -> Color(0xE68F251F)
                                    else -> SlatePanel
                                }
                            )
                            .border(
                                2.dp,
                                when {
                                    uiState.isSprinting -> Color(0xFFFFE1DC)
                                    isChaseStage -> Color(0xFFFFA59E)
                                    else -> SlateBorder
                                },
                                RoundedCornerShape(24.dp)
                            )
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    onSprintChanged(true)
                                    do {
                                        val event = awaitPointerEvent(PointerEventPass.Main)
                                    } while (event.changes.any { it.pressed })
                                    onSprintChanged(false)
                                }
                            }
                            .padding(horizontal = 16.dp)
                            .testTag("sprint_button")
                            .semantics { contentDescription = "Mantener presionado para correr" }
                    ) {
                        Text(
                            text = if (uiState.isSprinting) "CORRIENDO" else "CORRER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (uiState.isSprinting || isChaseStage) Color(0xFFFFF2F0) else ParchmentText,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Secondary row: ESCONDERSE (bed) + BAJAR (held item/box) + USAR (equipped item) + LINTE (Flashlight)
                val equippedId = uiState.equippedItemId
                if (hasFlashlight || equippedId != null || canSetDownHeld || canHideUnderBed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (canHideUnderBed) {
                            Surface(
                                onClick = onHideUnderBed,
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xE6222C3A),
                                border = androidx.compose.foundation.BorderStroke(2.dp, AmberGlow),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hide_under_bed_button")
                                    .semantics { contentDescription = "Esconderse debajo de la cama" }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Hotel,
                                        contentDescription = null,
                                        tint = AmberBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "ESCONDERSE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = AmberBright
                                        )
                                    )
                                }
                            }
                        }

                        if (canSetDownHeld) {
                            Surface(
                                onClick = onSetDownHeld,
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xE64B3828),
                                border = androidx.compose.foundation.BorderStroke(2.dp, AmberGlow),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("set_down_held_button")
                                    .semantics { contentDescription = "Bajar objeto al suelo" }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PanTool,
                                        contentDescription = null,
                                        tint = AmberBright,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "BAJAR",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = AmberBright
                                        )
                                    )
                                }
                            }
                        }

                        if (equippedId != null) {
                            val shortItemLabel = when (equippedId) {
                                "bear_spray" -> "AEROSOL"
                                "binoculars" -> "BINOC."
                                "compass" -> "BRÚJULA"
                                "wind_meter" -> "AIRE"
                                "camp_pot" -> "OLLA"
                                "matches" -> "CERILLOS"
                                "gas_can" -> "GASOLINA"
                                "firewood" -> "LEÑA"
                                "flashlight" -> "LINTERNA"
                                "phone" -> "TELÉFONO"
                                "radio" -> "RADIO"
                                else -> "OBJETO"
                            }
                            Surface(
                                onClick = onUseEquippedItem,
                                shape = RoundedCornerShape(26.dp),
                                color = Color(0xE6C85A26),
                                border = androidx.compose.foundation.BorderStroke(2.dp, AmberBright),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("use_equipped_item_button")
                                    .semantics { contentDescription = "Usar $shortItemLabel" }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PanTool,
                                        contentDescription = null,
                                        tint = ParchmentText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "USAR $shortItemLabel",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = ParchmentText
                                        )
                                    )
                                }
                            }
                        }

                        if (hasFlashlight) {
                            val flashDesc = stringResource(R.string.cd_flashlight)
                            Surface(
                                onClick = onFlashlightToggle,
                                shape = CircleShape,
                                color = if (uiState.flashlightOn) AmberGlow.copy(alpha = 0.88f) else SlatePanel,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 2.dp,
                                    color = if (uiState.flashlightOn) AmberBright else SlateBorder
                                ),
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("flashlight_button")
                                    .semantics { contentDescription = flashDesc }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (uiState.flashlightOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                                        contentDescription = null,
                                        tint = if (uiState.flashlightOn) Color(0xFF14181F) else ParchmentText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = strings.flashlightLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.sp,
                                            color = if (uiState.flashlightOn) Color(0xFF14181F) else ParchmentText
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stealth / Crouch toggle
                    val stealthDesc = stringResource(R.string.cd_stealth)
                    Surface(
                        onClick = onStealthToggle,
                        shape = RoundedCornerShape(24.dp),
                        color = if (uiState.isStealth) ForestTeal else SlatePanel,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 2.dp,
                            color = if (uiState.isStealth) AmberGlow else SlateBorder
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("stealth_button")
                            .semantics { contentDescription = stealthDesc }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isStealth) Icons.Filled.VisibilityOff else Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                tint = if (uiState.isStealth) AmberBright else ParchmentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.stealthLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (uiState.isStealth) AmberBright else ParchmentText,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    // Primary circular ACTION button
                    val hasTarget = uiState.nearbyInteractable != null || uiState.drivingInLot || canEatSeated
                    val actionDesc = stringResource(R.string.cd_action)
                    Surface(
                        onClick = onActionPressed,
                        shape = CircleShape,
                        color = if (hasTarget) AmberGlow.copy(alpha = 0.92f) else SlatePanel,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 2.5.dp,
                            color = if (hasTarget) AmberBright else SlateBorder
                        ),
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("action_button")
                            .semantics { contentDescription = actionDesc }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = actionIconFor(uiState.nearbyInteractable?.kind),
                                contentDescription = null,
                                tint = if (hasTarget) Color(0xFF14181F) else ParchmentText,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = strings.actionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    color = if (hasTarget) Color(0xFF14181F) else ParchmentText
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualDPad(
    onMoveInput: (Float, Float) -> Unit
) {
    var activeVec by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .size(138.dp)
            .testTag("virtual_dpad")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    fun send(pos: Offset) {
                        val dx = pos.x - cx
                        val dy = pos.y - cy
                        val dead = size.width * 0.12f
                        if (hypot(dx, dy) < dead) {
                            activeVec = Offset.Zero
                            onMoveInput(0f, 0f)
                        } else if (abs(dx) > abs(dy)) {
                            val sx = if (dx < 0) -1f else 1f
                            activeVec = Offset(sx, 0f)
                            onMoveInput(sx, 0f)
                        } else {
                            val sy = if (dy < 0) -1f else 1f
                            activeVec = Offset(0f, sy)
                            onMoveInput(0f, sy)
                        }
                    }
                    send(down.position)
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val p = event.changes.firstOrNull { it.id == down.id }
                        if (p == null || !p.pressed) break
                        send(p.position)
                        p.consume()
                    } while (true)
                    activeVec = Offset.Zero
                    onMoveInput(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val arm = w * 0.34f
            val pad = w * 0.33f
            val borderColor = Color(0xFF8C9EB2)
            val fillIdle = Color(0x88131B26)
            val fillActive = Color(0xCCF2A649)

            // Cross silhouette arms
            drawRoundRect(
                color = if (activeVec.y < -0.5f) fillActive else fillIdle,
                topLeft = Offset(pad, 0f),
                size = androidx.compose.ui.geometry.Size(arm, pad + 6f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
            )
            drawRoundRect(
                color = if (activeVec.y > 0.5f) fillActive else fillIdle,
                topLeft = Offset(pad, h - pad - 6f),
                size = androidx.compose.ui.geometry.Size(arm, pad + 6f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
            )
            drawRoundRect(
                color = if (activeVec.x < -0.5f) fillActive else fillIdle,
                topLeft = Offset(0f, pad),
                size = androidx.compose.ui.geometry.Size(pad + 6f, arm),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
            )
            drawRoundRect(
                color = if (activeVec.x > 0.5f) fillActive else fillIdle,
                topLeft = Offset(w - pad - 6f, pad),
                size = androidx.compose.ui.geometry.Size(pad + 6f, arm),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
            )
            // Center hub
            drawRect(
                color = fillIdle,
                topLeft = Offset(pad, pad),
                size = androidx.compose.ui.geometry.Size(arm, arm)
            )
            drawCircle(
                color = borderColor.copy(alpha = 0.7f),
                radius = 12f,
                center = Offset(w / 2f, h / 2f),
                style = Stroke(width = 2f)
            )
            // Crisp triangular arrow pips
            drawCircle(
                color = if (activeVec.y < -0.5f) Color(0xFF14181F) else ParchmentText,
                radius = 5f,
                center = Offset(w / 2f, pad * 0.52f)
            )
            drawCircle(
                color = if (activeVec.y > 0.5f) Color(0xFF14181F) else ParchmentText,
                radius = 5f,
                center = Offset(w / 2f, h - pad * 0.52f)
            )
            drawCircle(
                color = if (activeVec.x < -0.5f) Color(0xFF14181F) else ParchmentText,
                radius = 5f,
                center = Offset(pad * 0.52f, h / 2f)
            )
            drawCircle(
                color = if (activeVec.x > 0.5f) Color(0xFF14181F) else ParchmentText,
                radius = 5f,
                center = Offset(w - pad * 0.52f, h / 2f)
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMoveInput: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 44f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(134.dp)
            .clip(CircleShape)
            .background(Color(0x66131B26))
            .border(2.dp, SlateBorder, CircleShape)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val radius = size.width * 0.34f
                    fun send(pos: Offset) {
                        val dx = pos.x - cx
                        val dy = pos.y - cy
                        val dist = hypot(dx, dy)
                        val clamped = dist.coerceAtMost(radius)
                        val nx = if (dist > 4f) (dx / dist) * (clamped / radius) else 0f
                        val ny = if (dist > 4f) (dy / dist) * (clamped / radius) else 0f
                        knobOffset = Offset(nx * maxRadiusPx, ny * maxRadiusPx)
                        onMoveInput(nx, ny)
                    }
                    send(down.position)
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val p = event.changes.firstOrNull { it.id == down.id }
                        if (p == null || !p.pressed) break
                        send(p.position)
                        p.consume()
                    } while (true)
                    knobOffset = Offset.Zero
                    onMoveInput(0f, 0f)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(54.dp)
                .clip(CircleShape)
                .background(if (knobOffset == Offset.Zero) Color(0xAA253242) else AmberGlow)
                .border(2.dp, if (knobOffset == Offset.Zero) SlateBorder else AmberBright, CircleShape)
        )
    }
}

private fun actionIconFor(kind: ActionKind?): ImageVector = when (kind) {
    ActionKind.RADIO -> Icons.Filled.Radio
    ActionKind.EYE -> Icons.Filled.RemoveRedEye
    ActionKind.COFFEE -> Icons.Filled.Coffee
    ActionKind.FIRE -> Icons.Filled.LocalFireDepartment
    ActionKind.SWITCH -> Icons.Filled.ToggleOn
    ActionKind.DOOR -> Icons.Filled.DoorFront
    ActionKind.CLOSET -> Icons.Filled.DoorSliding
    ActionKind.PHONE -> Icons.Filled.Phone
    ActionKind.BOOK -> Icons.AutoMirrored.Filled.MenuBook
    ActionKind.FRIDGE -> Icons.Filled.Kitchen
    ActionKind.BED -> Icons.Filled.Hotel
    ActionKind.FOOD -> Icons.Filled.Restaurant
    ActionKind.WATER -> Icons.Filled.WaterDrop
    ActionKind.STAIRS -> Icons.Filled.Stairs
    ActionKind.PERSON -> Icons.Filled.Person
    ActionKind.CAR -> Icons.Filled.DirectionsCar
    ActionKind.HAND, null -> Icons.Filled.PanTool
}
