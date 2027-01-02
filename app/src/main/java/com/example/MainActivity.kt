package com.example

import android.content.Context
import android.hardware.input.InputManager
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.abs
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.game.SceneId
import com.example.ui.CreditsOverlay
import com.example.ui.ExitConfirmOverlay
import com.example.ui.GameCanvasView
import com.example.ui.InGameHudAndDialogue
import com.example.ui.IntroSequenceOverlay
import com.example.ui.InventoryOverlay
import com.example.ui.MainMenuOverlay
import com.example.ui.OptionsPanelOverlay
import com.example.ui.PauseMenuOverlay
import com.example.ui.TouchControlsOverlay
import com.example.ui.theme.IronbarkTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()
    private val pressedMoveKeys = mutableSetOf<Int>()
    private var analogX = 0f
    private var analogY = 0f
    private var inputManager: InputManager? = null

    private val inputDeviceListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = viewModel.refreshInputDevices()
        override fun onInputDeviceRemoved(deviceId: Int) = viewModel.refreshInputDevices()
        override fun onInputDeviceChanged(deviceId: Int) = viewModel.refreshInputDevices()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        inputManager = getSystemService(Context.INPUT_SERVICE) as? InputManager
        inputManager?.registerInputDeviceListener(inputDeviceListener, null)

        setContent {
            IronbarkTheme {
                IronbarkApp(
                    viewModel = viewModel,
                    onExitApp = { finish() }
                )
            }
        }
    }

    override fun onDestroy() {
        inputManager?.unregisterInputDeviceListener(inputDeviceListener)
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun isGameplayMoveAllowed(): Boolean {
        val s = viewModel.uiState.value
        if (s.screen != AppScreen.PLAYING || s.scene == SceneId.PROLOGUE_INTRO) return false
        if (s.showRainbowComputer || s.showCameraViewfinder || s.showBinocularsSmoke ||
            s.showKaylaPhone || s.show837Card || s.showEnding907 ||
            s.showCasserolePrep || s.showEatCasserole || s.showEatLasagna || s.showEnding227 ||
            s.showDiscoveredGameOver || s.showSkullAtDoor || s.showNoche3Card ||
            s.showNoche3Monologue || s.showTime834Card ||
            s.showDirtyBinoculars || s.showFlareSky ||
            s.showN5MonologueCard || s.showN5TwoNightsCard || s.showN5Time918Card ||
            s.showOuthouseMic || s.showN5OneWeekLaterCard ||
            s.showFinMonologueCard || s.showFinTime234Card ||
            s.showCultBinoculars || s.showCultCamera ||
            s.showUnderBedMic || s.showOuthouseHideMic || s.showFinCaughtGameOver ||
            s.showFinEpilogue1 || s.showFinEpilogue2 || s.showFinEpilogue3 ||
            s.showFinCreditsDrive || s.showFinByCard || s.showFinEndBlackMenu ||
            s.showStoryGuide || s.showInventoryPanel || s.showOptions ||
            s.showCredits || s.showExitConfirm || s.showMissingBoard || s.showRulesBoard ||
            s.activeChoice != null
        ) {
            return false
        }
        return true
    }

    private fun updateCombinedMoveVector() {
        var kx = 0f
        var ky = 0f
        if (KeyEvent.KEYCODE_A in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_LEFT in pressedMoveKeys) kx -= 1f
        if (KeyEvent.KEYCODE_D in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_RIGHT in pressedMoveKeys) kx += 1f
        if (KeyEvent.KEYCODE_W in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_UP in pressedMoveKeys) ky -= 1f
        if (KeyEvent.KEYCODE_S in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_DOWN in pressedMoveKeys) ky += 1f
        val mx = if (abs(kx) > 0.1f) kx else analogX
        val my = if (abs(ky) > 0.1f) ky else analogY
        viewModel.setMoveInput(mx, my)
    }

    private fun isGamepadEvent(src: Int): Boolean {
        return (src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val src = event.source
        if (event.action == MotionEvent.ACTION_SCROLL &&
            (src and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
        ) {
            val scrollY = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
            if (isGameplayMoveAllowed() && abs(scrollY) > 0.1f) {
                viewModel.cycleEquippedItem(if (scrollY > 0f) -1 else 1)
                return true
            }
        }
        if (isGamepadEvent(src) && event.action == MotionEvent.ACTION_MOVE) {
            viewModel.onExternalInputUsed("GAMEPAD")
            if (!isGameplayMoveAllowed()) {
                analogX = 0f
                analogY = 0f
                return super.dispatchGenericMotionEvent(event)
            }
            val deadzone = 0.22f
            var lx = event.getAxisValue(MotionEvent.AXIS_X)
            var ly = event.getAxisValue(MotionEvent.AXIS_Y)
            if (abs(lx) < deadzone) lx = 0f
            if (abs(ly) < deadzone) ly = 0f
            val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
            analogX = if (abs(hatX) > 0.35f) hatX else lx
            analogY = if (abs(hatY) > 0.35f) hatY else ly
            updateCombinedMoveVector()

            // Analog triggers: R2/GAS = Sprint, L2/BRAKE = use equipped item edge
            val rTrig = maxOf(
                event.getAxisValue(MotionEvent.AXIS_RTRIGGER),
                event.getAxisValue(MotionEvent.AXIS_GAS)
            )
            viewModel.setSprinting(rTrig > 0.45f)
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val s = viewModel.uiState.value
        val keyCode = event.keyCode
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val isUp = event.action == KeyEvent.ACTION_UP
        val isRepeat = event.repeatCount > 0

        val isPad = isGamepadEvent(event.source)
        val inputLabel = if (isPad || s.isTvMode) "GAMEPAD" else "KEYBOARD"

        // Let physical keyboards type normally inside Rainbow OS console / login / report form
        if (s.showRainbowComputer && !isPad && keyCode != KeyEvent.KEYCODE_ESCAPE) {
            return super.dispatchKeyEvent(event)
        }

        // Track external device usage for TV / gamepad / keyboard HUD hints
        if (isDown && (isPad || keyCode in listOf(
                KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_D,
                KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_G,
                KeyEvent.KEYCODE_TAB, KeyEvent.KEYCODE_I, KeyEvent.KEYCODE_ESCAPE,
                KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT
            ))
        ) {
            viewModel.onExternalInputUsed(inputLabel)
        }

        // Global pause / menu shortcut for gamepad Start or keyboard P / Esc
        if (isDown && !isRepeat && (keyCode == KeyEvent.KEYCODE_BUTTON_START || keyCode == KeyEvent.KEYCODE_MENU)) {
            if (s.screen == AppScreen.PLAYING) {
                viewModel.pauseGame()
                return true
            } else if (s.screen == AppScreen.PAUSED) {
                viewModel.resumeGame()
                return true
            }
        }
        if (isDown && !isRepeat && keyCode == KeyEvent.KEYCODE_BUTTON_B) {
            if (viewModel.handleBackPressed()) return true
        }
        if (isDown && !isRepeat && keyCode == KeyEvent.KEYCODE_BUTTON_SELECT) {
            if (s.screen == AppScreen.PLAYING) {
                viewModel.onGuideButtonClicked()
                return true
            }
        }

        // Number key shortcuts (1..5) for dialogue/choice menus
        val choice = s.activeChoice
        if (isDown && !isRepeat && choice != null && keyCode in KeyEvent.KEYCODE_1..KeyEvent.KEYCODE_5) {
            val idx = keyCode - KeyEvent.KEYCODE_1
            choice.options.getOrNull(idx)?.let { opt ->
                viewModel.onChoiceSelected(opt.id)
                return true
            }
        }

        // Dialogue advance shortcut with A / E / Space / Enter / DPAD_CENTER
        if (s.screen == AppScreen.PLAYING && s.activeDialogue != null && s.activeChoice == null &&
            !s.showRainbowComputer && !s.showInventoryPanel && !s.showStoryGuide
        ) {
            if (isDown && !isRepeat && keyCode in listOf(
                    KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_E,
                    KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER
                )
            ) {
                viewModel.advanceDialogue()
                return true
            }
        }

        if (!isGameplayMoveAllowed()) {
            if (isUp && keyCode in listOf(
                    KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_D,
                    KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT
                )
            ) {
                pressedMoveKeys.remove(keyCode)
                updateCombinedMoveVector()
            }
            if (isUp && keyCode in listOf(
                    KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT, KeyEvent.KEYCODE_BUTTON_R1
                )
            ) {
                viewModel.setSprinting(false)
            }
            return super.dispatchKeyEvent(event)
        }

        when (keyCode) {
            KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_D,
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (isDown) pressedMoveKeys.add(keyCode)
                else if (isUp) pressedMoveKeys.remove(keyCode)
                updateCombinedMoveVector()
                return true
            }
            KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_BUTTON_A -> {
                if (isDown && !isRepeat) viewModel.onActionPressed()
                return true
            }
            KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_BUTTON_X -> {
                if (isDown && !isRepeat) viewModel.toggleFlashlight()
                return true
            }
            KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT, KeyEvent.KEYCODE_BUTTON_R1 -> {
                if (isDown) viewModel.setSprinting(true)
                else if (isUp) viewModel.setSprinting(false)
                return true
            }
            KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_BUTTON_THUMBL -> {
                if (isDown && !isRepeat) viewModel.toggleStealth()
                return true
            }
            KeyEvent.KEYCODE_TAB, KeyEvent.KEYCODE_I, KeyEvent.KEYCODE_BUTTON_Y -> {
                if (isDown && !isRepeat) viewModel.toggleInventoryPanel()
                return true
            }
            KeyEvent.KEYCODE_G -> {
                if (isDown && !isRepeat) viewModel.onGuideButtonClicked()
                return true
            }
            KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_BUTTON_L1 -> {
                if (isDown && !isRepeat) viewModel.cycleEquippedItem(1)
                return true
            }
            KeyEvent.KEYCODE_R -> {
                if (isDown && !isRepeat) viewModel.cycleEquippedItem(-1)
                return true
            }
            KeyEvent.KEYCODE_U, KeyEvent.KEYCODE_BUTTON_R2 -> {
                if (isDown && !isRepeat) viewModel.useEquippedItem()
                return true
            }
            KeyEvent.KEYCODE_B, KeyEvent.KEYCODE_BUTTON_THUMBR -> {
                if (isDown && !isRepeat) viewModel.setDownHeldObject()
                return true
            }
            KeyEvent.KEYCODE_P, KeyEvent.KEYCODE_ESCAPE -> {
                if (isDown && !isRepeat) viewModel.handleBackPressed()
                return true
            }
            else -> return super.dispatchKeyEvent(event)
        }
    }
}

@Composable
private fun IronbarkApp(
    viewModel: GameViewModel,
    onExitApp: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lang = uiState.settings.language

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = true) {
        viewModel.handleBackPressed()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GameCanvasView(
            uiState = uiState,
            viewModel = viewModel
        )

        when (uiState.screen) {
            AppScreen.MAIN_MENU -> {
                MainMenuOverlay(
                    hasSavedGame = uiState.hasSavedGame,
                    language = lang,
                    onLanguageSelected = { selected -> viewModel.setLanguage(selected) },
                    onPlay = { viewModel.startNewGame() },
                    onContinue = { viewModel.continueGame() },
                    onOptions = { viewModel.openOptions(true) },
                    onCredits = { viewModel.openCredits(true) },
                    onExit = { viewModel.openExitConfirm(true) },
                    isTvMode = uiState.isTvMode,
                    inputHintType = uiState.activeInputHintType
                )
            }
            AppScreen.PLAYING, AppScreen.PAUSED -> {
                if (uiState.scene == SceneId.PROLOGUE_INTRO) {
                    IntroSequenceOverlay(
                        language = lang,
                        onComplete = { viewModel.finishIntroSequence() }
                    )
                } else {
                    if (uiState.sleepyEffect) {
                        com.example.ui.SleepyEyelidOverlay()
                    }
                    if (uiState.sleeplessEffect && uiState.screen == AppScreen.PLAYING) {
                        com.example.ui.SleeplessVignetteOverlay()
                    }
                    TouchControlsOverlay(
                        uiState = uiState,
                        onMoveInput = { x, y -> viewModel.setMoveInput(x, y) },
                        onActionPressed = { viewModel.onActionPressed() },
                        onFlashlightToggle = { viewModel.toggleFlashlight() },
                        onStealthToggle = { viewModel.toggleStealth() },
                        onSprintChanged = { active -> viewModel.setSprinting(active) },
                        onUseEquippedItem = { viewModel.useEquippedItem() },
                        onSetDownHeld = { viewModel.setDownHeldObject() },
                        onHideUnderBed = { viewModel.enterUnderBedFreeRoam() }
                    )
                    InGameHudAndDialogue(
                        uiState = uiState,
                        onPauseClick = { viewModel.pauseGame() },
                        onInventoryClick = { viewModel.toggleInventoryPanel() },
                        onGuideClick = { viewModel.onGuideButtonClicked() },
                        onAdvanceDialogue = { viewModel.advanceDialogue() },
                        onChoiceSelected = { id -> viewModel.onChoiceSelected(id) }
                    )
                }
            }
        }

        if (uiState.screen == AppScreen.PAUSED && !uiState.showOptions) {
            PauseMenuOverlay(
                language = lang,
                onResume = { viewModel.resumeGame() },
                onOptions = { viewModel.openOptions(true) },
                onRestart = { viewModel.restartCabin() },
                onMainMenu = { viewModel.returnToMainMenu() }
            )
        }

        if (uiState.showInventoryPanel) {
            InventoryOverlay(
                language = lang,
                items = uiState.inventory,
                onSelectItem = { id -> viewModel.selectItem(id) },
                onUseItem = { id -> viewModel.useEquippedItem(id) },
                onUnequipItem = { viewModel.unequipItem() },
                onDropItem = { id -> viewModel.dropItem(id) },
                onToggleFlashlight = { viewModel.toggleFlashlight() },
                onClose = { viewModel.toggleInventoryPanel() }
            )
        }

        if (uiState.showOptions) {
            OptionsPanelOverlay(
                settings = uiState.settings,
                onUpdate = { transform -> viewModel.updateSettings(transform) },
                onClose = { viewModel.openOptions(false) }
            )
        }

        if (uiState.showCredits) {
            CreditsOverlay(
                language = lang,
                onClose = { viewModel.openCredits(false) }
            )
        }

        if (uiState.showMissingBoard) {
            com.example.ui.MissingBoardOverlay(
                onClose = { viewModel.closeMissingBoard() }
            )
        }

        if (uiState.showRulesBoard) {
            com.example.ui.TowerRulesBoardOverlay(
                onClose = { viewModel.closeRulesBoard() }
            )
        }

        if (uiState.showRainbowComputer) {
            val mapMsg = when (uiState.hikerMapRadioStep) {
                1 -> com.example.game.Night3HikerScript.MAP_RADIO_LINES[0]
                2 -> com.example.game.Night3HikerScript.MAP_RADIO_LINES[1]
                3 -> com.example.game.Night3HikerScript.MAP_RADIO_LINES[2]
                else -> null
            }
            com.example.ui.RainbowOsOverlay(
                mode = uiState.rainbowMode,
                passwordError = uiState.passwordError,
                prologue = uiState.prologue,
                activeVideoId = uiState.activeVideoId,
                hikerMapRadioMessage = if (uiState.rainbowMode == com.example.game.RainbowScreenMode.TRAIL_MAP) mapMsg else null,
                onStartUpdate = { viewModel.startRainbowUpdate() },
                onUpdateFinished = { viewModel.finishRainbowUpdate() },
                onSubmitPassword = { pw -> viewModel.submitRainbowPassword(pw) },
                onOpenMode = { m -> viewModel.setRainbowMode(m) },
                onOpenVideo = { id -> viewModel.openRainbowVideo(id) },
                onOpenFlashDrive = { viewModel.openFlashDriveFolder() },
                onOpenTrailMap = { viewModel.openTrailMap() },
                onOpenPlagueGame = { viewModel.openPlagueGame() },
                onClosePlagueGame = { viewModel.onPlagueGameClosed() },
                onConsoleUpdateComplete = { viewModel.onConsoleUpdateCompleted() },
                onSubmitReport = { t, w, c, h, r -> viewModel.submitServiceReport(t, w, c, h, r) },
                onExitComputer = { viewModel.exitRainbowComputer() }
            )
        }

        val isN3Report = uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.N3_CHECK_WEATHER_REPORT ||
            (uiState.prologue.n3SupplyBoxPlaced && !uiState.prologue.n3ReportSubmitted)

        if (uiState.showWindMeter) {
            val knots = when {
                isN3Report -> 23
                uiState.prologue.n2StoveLit && !uiState.prologue.n2ReportSubmitted -> 19
                else -> 20
            }
            com.example.ui.WindMeterOverlay(
                knots = knots,
                onClose = { viewModel.closeWindMeter() }
            )
        }

        if (uiState.showThermometer) {
            com.example.ui.ThermometerOverlay(
                tempText = if (isN3Report) "58 °F" else "46.5 °F",
                onClose = { viewModel.closeThermometer() }
            )
        }

        if (uiState.showBinocularsSky) {
            com.example.ui.BinocularsSkyOverlay(
                skyWeather = com.example.game.resolveSkyWeather(uiState),
                onClose = { viewModel.closeBinocularsSky() }
            )
        }

        if (uiState.showSleep326) {
            com.example.ui.Sleep326Overlay(
                onWakeUp = { viewModel.wakeUpAt326() },
                onOpenMenu = { viewModel.pauseGame() }
            )
        }

        if (uiState.showNoche2Card) {
            com.example.ui.Noche2CardOverlay(
                onContinue = { viewModel.finishNoche2Card() }
            )
        }

        if (uiState.showBinocularsShadows) {
            com.example.ui.BinocularsShadowsOverlay(
                onClose = { viewModel.closeBinocularsShadows() }
            )
        }

        if (uiState.showCameraViewfinder) {
            com.example.ui.CameraViewfinderOverlay(
                onPhotoTaken = { viewModel.onCameraPhotoTaken() },
                onClose = { viewModel.closeCameraViewfinder() }
            )
        }

        if (uiState.showBinocularsSmoke) {
            com.example.ui.BinocularsSmokeOverlay(
                onSmokeSpotted = { viewModel.onSmokeSpottedNorth() }
            )
        }

        if (uiState.show837Card) {
            com.example.ui.Time837Overlay(
                onContinue = { viewModel.finish837Card() }
            )
        }

        if (uiState.showKaylaPhone) {
            com.example.ui.KaylaPhoneOverlay(
                onCloseFinished = { viewModel.closeKaylaPhone() }
            )
        }

        if (uiState.showEnding907) {
            com.example.ui.Ending907Overlay(
                onContinueToReturn = { viewModel.finishEnding907ToReturn() }
            )
        }

        if (uiState.showCasserolePrep) {
            com.example.ui.CasserolePrepOverlay(
                onFinishedPrep = { viewModel.finishCasserolePrep() },
                onClose = { viewModel.closeCasserolePrep() }
            )
        }

        if (uiState.showEatCasserole) {
            com.example.ui.EatCasseroleOverlay(
                onFinishedEating = { viewModel.finishEatingCasserole() }
            )
        }

        if (uiState.showEatLasagna) {
            com.example.ui.EatLasagnaOverlay(
                onFinishedEating = { viewModel.finishEatingLasagna() }
            )
        }

        if (uiState.showEnding227) {
            com.example.ui.Ending227Overlay(
                onContinue = { viewModel.wakeUpAt227() },
                onOpenMenu = { viewModel.pauseGame() }
            )
        }

        if (uiState.showDiscoveredGameOver) {
            com.example.ui.DiscoveredGameOverOverlay(
                onRetry = { viewModel.retryFrom227() },
                onOpenMenu = { viewModel.pauseGame() }
            )
        }

        if (uiState.showSkullAtDoor) {
            com.example.ui.SkullAtDoorOverlay(
                onGoInsideAndClose = { viewModel.closeDoorAfterSkull() }
            )
        }

        if (uiState.showNoche3Card) {
            com.example.ui.Noche3CardOverlay(
                onContinue = { viewModel.finishNoche3Card() }
            )
        }

        if (uiState.showNoche3Monologue) {
            com.example.ui.Noche3MonologueOverlay(
                onContinue = { viewModel.finishNoche3Monologue() }
            )
        }

        if (uiState.showTime834Card) {
            com.example.ui.Time834CardOverlay(
                onContinue = { viewModel.finishTime834Card() }
            )
        }

        if (uiState.showDirtyBinoculars) {
            com.example.ui.DirtyBinocularsOverlay(
                onFinishedCleaning = { viewModel.finishDirtyBinoculars() }
            )
        }

        if (uiState.showFlareSky) {
            com.example.ui.FlareSkyOverlay(
                onContinueToTower = { viewModel.enterTowerAfterFlare() }
            )
        }

        if (uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.N3_BILLY_ENDING &&
            uiState.screen == AppScreen.PLAYING
        ) {
            com.example.ui.EndingBillySuppliesBanner(
                onOpenMenu = { viewModel.pauseGame() }
            )
        }

        if (uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.N3_FINAL_UPDATE_ENDING &&
            uiState.screen == AppScreen.PLAYING
        ) {
            com.example.ui.EndingSinkDishBanner(
                onOpenMenu = { viewModel.pauseGame() }
            )
        }

        if (uiState.prologue.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_ENDING &&
            uiState.screen == AppScreen.PLAYING
        ) {
            com.example.ui.EndingSilasRadioSilentBanner(
                onOpenMenu = { viewModel.pauseGame() }
            )
        }

        if (uiState.showN5MonologueCard) {
            com.example.ui.N5MonologueYellowOverlay(
                onContinue = { viewModel.finishN5MonologueCard() }
            )
        }

        if (uiState.showN5TwoNightsCard) {
            com.example.ui.N5TwoNightsLaterOverlay(
                onContinue = { viewModel.finishN5TwoNightsCard() }
            )
        }

        if (uiState.showN5Time918Card) {
            com.example.ui.N5Time918Overlay(
                onContinue = { viewModel.finishN5Time918Card() }
            )
        }

        if (uiState.showOuthouseMic) {
            com.example.ui.OuthouseMicOverlay(
                onFinished = { viewModel.finishOuthouseMic() }
            )
        }

        if (uiState.showN5OneWeekLaterCard) {
            com.example.ui.N5OneWeekLaterOverlay(
                onContinue = { viewModel.continueFromOneWeekLater() },
                onOpenMenu = { viewModel.returnToMainMenu() }
            )
        }

        if (uiState.showFinMonologueCard) {
            com.example.ui.FinMonologueYellowOverlay(
                onContinue = { viewModel.finishFinMonologueCard() }
            )
        }

        if (uiState.showFinTime234Card) {
            com.example.ui.FinTime234Overlay(
                onContinue = { viewModel.finishFinTime234Card() }
            )
        }

        if (uiState.showCultBinoculars) {
            com.example.ui.CultBinocularsOverlay(
                onFinishedZoom = { viewModel.onFinCultBinocularsDone() }
            )
        }

        if (uiState.showCultCamera) {
            com.example.ui.CultCameraOverlay(
                onPlayShutter = { viewModel.playCultCameraShutter() },
                onSequenceDone = { viewModel.onFinCultCameraDone() }
            )
        }

        if (uiState.showUnderBedMic) {
            com.example.ui.UnderBedMicOverlay(
                onCaughtByNoise = { viewModel.onUnderBedCaught() },
                onCultistLeft = { viewModel.onUnderBedSafe() },
                allowExit = !uiState.underBedForced,
                onExit = { viewModel.exitUnderBedFreeRoam() }
            )
        }

        if (uiState.showOuthouseHideMic) {
            com.example.ui.OuthouseHideMicOverlay(
                onCaughtByNoise = { viewModel.onOuthouseHideCaught() },
                onEscapeRun = { viewModel.onOuthouseHideEscape() }
            )
        }

        if (uiState.showFinCaughtGameOver) {
            com.example.ui.FinCaughtGameOverOverlay(
                reason = uiState.finCaughtReason,
                onRetry = { viewModel.retryFromFinCaught() },
                onOpenMenu = { viewModel.returnToMainMenu() }
            )
        }

        if (uiState.showFinEpilogue1) {
            com.example.ui.FinEpilogueTextOverlay(
                text = com.example.game.Night6FinaleScript.EPILOGUE_1_TEXT,
                onContinue = { viewModel.advanceFinEpilogue1() }
            )
        }

        if (uiState.showFinEpilogue2) {
            com.example.ui.FinEpilogueTextOverlay(
                text = com.example.game.Night6FinaleScript.EPILOGUE_2_TEXT,
                onContinue = { viewModel.advanceFinEpilogue2() }
            )
        }

        if (uiState.showFinEpilogue3) {
            com.example.ui.FinEpilogueTextOverlay(
                text = com.example.game.Night6FinaleScript.EPILOGUE_3_TEXT,
                onContinue = { viewModel.advanceFinEpilogue3() }
            )
        }

        if (uiState.showFinCreditsDrive || uiState.showFinByCard || uiState.showFinEndBlackMenu) {
            val creditsStage = when {
                uiState.showFinEndBlackMenu -> 2
                uiState.showFinByCard -> 1
                else -> 0
            }
            com.example.ui.FinCreditsOverlay(
                stage = creditsStage,
                onCreditsFinished = { viewModel.onFinCreditsFinished() },
                onByCardFinished = { viewModel.onFinByCardFinished() },
                onReturnToMenu = { viewModel.returnToMainMenu() }
            )
        }

        uiState.showTimeCardText?.let { timeCard ->
            com.example.ui.TimeInterludeOverlay(timeText = timeCard)
        }

        val overlayCoversHud = uiState.screen == AppScreen.PLAYING && (
            uiState.showRainbowComputer || uiState.showRulesBoard || uiState.showMissingBoard ||
                uiState.showWindMeter || uiState.showThermometer || uiState.showCasserolePrep ||
                uiState.showEatCasserole || uiState.showEatLasagna || uiState.showBinocularsSky ||
                uiState.showBinocularsShadows || uiState.showBinocularsSmoke
            )
        if (overlayCoversHud && !uiState.showStoryGuide) {
            com.example.ui.FloatingOverlayGuideButton(
                helpEnabled = uiState.settings.storyHelpEnabled,
                onClick = { viewModel.onGuideButtonClicked() },
                alignBottomStart = uiState.showRainbowComputer,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (uiState.showStoryGuide) {
            com.example.ui.StoryGuideOverlay(
                uiState = uiState,
                onClose = { viewModel.closeStoryGuide() },
                onDisableHelp = { viewModel.setStoryHelpEnabled(false) }
            )
        }

        if (uiState.showExitConfirm) {
            ExitConfirmOverlay(
                language = lang,
                onConfirmExit = onExitApp,
                onCancel = { viewModel.openExitConfirm(false) }
            )
        }
    }
}
