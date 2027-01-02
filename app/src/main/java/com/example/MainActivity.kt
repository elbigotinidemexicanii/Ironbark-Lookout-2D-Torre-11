package com.example

import android.os.Bundle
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        setContent {
            IronbarkTheme {
                IronbarkApp(
                    viewModel = viewModel,
                    onExitApp = { finish() }
                )
            }
        }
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (uiState.showRainbowComputer || uiState.showCameraViewfinder || uiState.showBinocularsSmoke ||
                    uiState.showKaylaPhone || uiState.show837Card || uiState.showEnding907 ||
                    uiState.showCasserolePrep || uiState.showEatCasserole || uiState.showEatLasagna || uiState.showEnding227 ||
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
                    uiState.showStoryGuide ||
                    uiState.screen != AppScreen.PLAYING || uiState.scene == SceneId.PROLOGUE_INTRO
                ) {
                    return@onPreviewKeyEvent false
                }
                val isDown = event.type == KeyEventType.KeyDown
                val isUp = event.type == KeyEventType.KeyUp
                when (event.key) {
                    Key.W, Key.DirectionUp -> {
                        if (isDown) viewModel.setMoveInput(0f, -1f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.S, Key.DirectionDown -> {
                        if (isDown) viewModel.setMoveInput(0f, 1f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.A, Key.DirectionLeft -> {
                        if (isDown) viewModel.setMoveInput(-1f, 0f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.D, Key.DirectionRight -> {
                        if (isDown) viewModel.setMoveInput(1f, 0f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.E, Key.Spacebar, Key.Enter -> {
                        if (isDown && uiState.screen == AppScreen.PLAYING && uiState.scene != SceneId.PROLOGUE_INTRO) {
                            viewModel.onActionPressed()
                            true
                        } else false
                    }
                    Key.F -> {
                        if (isDown) { viewModel.toggleFlashlight(); true } else false
                    }
                    Key.ShiftLeft, Key.ShiftRight -> {
                        if (isDown) { viewModel.toggleStealth(); true } else false
                    }
                    Key.P -> {
                        if (isDown) { viewModel.handleBackPressed(); true } else false
                    }
                    else -> false
                }
            }
    ) {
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
                    onExit = { viewModel.openExitConfirm(true) }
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
