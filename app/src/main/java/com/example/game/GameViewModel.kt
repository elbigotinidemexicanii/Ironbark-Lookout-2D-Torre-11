package com.example.game

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = GameStorage(application)
    val audio = GameAudio()

    private val _uiState = MutableStateFlow(
        GameUiState(
            settings = storage.loadSettings(),
            hasSavedGame = storage.hasCheckpoint()
        ).let { base -> base.copy(inventory = buildInventory(base.flashlightOn, base.progress, base.prologue)) }
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    @Volatile
    private var inputX = 0f

    @Volatile
    private var inputY = 0f

    private var dialogueQueue: MutableList<DialogueLine> = mutableListOf()
    private var onDialogueComplete: (() -> Unit)? = null
    private var typewriterJob: Job? = null
    private var emotionClearJob: Job? = null
    private var toastClearJob: Job? = null
    private var fadeJob: Job? = null
    private var barbaraTimerJob: Job? = null
    private var ambientCycleTimer = 0f
    private var footstepTimer = 0f
    private var trafficSpawnTimer = 0f
    private var customerChatSeed = 0
    private var timeSec = 0f
    private var ambientIdx = 0

    init {
        val ctx = getApplication<Application>()
        val isTv = DeviceSupport.isTelevision(ctx)
        val hasPad = DeviceSupport.hasGamepadConnected()
        val hasKb = DeviceSupport.hasPhysicalKeyboardConnected()
        val s = _uiState.value.settings
        audio.setSpeakerProfile(DeviceSupport.resolveAudioProfile(s.audioProfile, ctx))
        audio.updateVolumes(s.masterVolume, s.sfxVolume, s.ambientVolume)
        audio.setMenuMusicMode(true)
        audio.startAmbientLoop()
        _uiState.update {
            it.copy(
                isTvMode = isTv,
                externalInputActive = isTv || hasPad || hasKb,
                activeInputHintType = when {
                    hasPad -> "GAMEPAD"
                    isTv -> "GAMEPAD"
                    hasKb -> "KEYBOARD"
                    else -> "TOUCH"
                }
            )
        }
    }

    fun refreshInputDevices() {
        val ctx = getApplication<Application>()
        val isTv = DeviceSupport.isTelevision(ctx)
        val hasPad = DeviceSupport.hasGamepadConnected()
        val hasKb = DeviceSupport.hasPhysicalKeyboardConnected()
        _uiState.update {
            it.copy(
                isTvMode = isTv,
                externalInputActive = isTv || hasPad || hasKb || it.externalInputActive,
                activeInputHintType = when {
                    hasPad -> "GAMEPAD"
                    isTv -> "GAMEPAD"
                    hasKb -> "KEYBOARD"
                    else -> it.activeInputHintType
                }
            )
        }
    }

    fun onExternalInputUsed(inputType: String) {
        val s = _uiState.value
        if (s.activeInputHintType == inputType && (s.externalInputActive == (inputType != "TOUCH"))) return
        _uiState.update {
            it.copy(
                externalInputActive = (inputType != "TOUCH") || it.isTvMode,
                activeInputHintType = inputType
            )
        }
    }

    fun cycleEquippedItem(delta: Int) {
        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING) return
        val usable = s.inventory.filter { it.id != "flashlight" && it.usable }
        if (usable.isEmpty()) return
        val currentIdx = usable.indexOfFirst { it.id == s.equippedItemId }
        val nextIdx = if (currentIdx < 0) {
            if (delta >= 0) 0 else usable.lastIndex
        } else {
            (currentIdx + delta).mod(usable.size)
        }
        selectItem(usable[nextIdx].id)
    }

    fun setMoveInput(x: Float, y: Float) {
        inputX = x.coerceIn(-1f, 1f)
        inputY = y.coerceIn(-1f, 1f)
    }

    fun startNewGame() {
        dialogueQueue.clear()
        typewriterJob?.cancel()
        barbaraTimerJob?.cancel()
        onDialogueComplete = null
        val freshCabin = CabinProgress()
        val freshPrologue = PrologueProgress()
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                scene = SceneId.PROLOGUE_INTRO,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                showStoryGuide = false,
                showMissingBoard = false,
                showTimeCardText = null,
                playerX = 240f,
                playerY = 160f,
                facing = Direction.UP,
                isMoving = false,
                isStealth = false,
                flashlightOn = false,
                carryingSuitcase = false,
                emotion = Emotion.NONE,
                progress = freshCabin,
                prologue = freshPrologue,
                activeDialogue = null,
                activeChoice = null,
                ambientSubtitle = null,
                clockLabel = "13:15",
                routineCompleteBanner = false,
                driveScroll = 0f,
                driveSpeed = 155f,
                driveLaneOffset = 38f,
                truckActive = false,
                truckY = -180f,
                dinerApproachY = -180f,
                drivingInLot = false,
                camperLotX = 78f,
                camperLotY = 186f,
                barbaraX = 192f,
                barbaraY = 66f,
                barbaraTargetX = 192f,
                barbaraTargetY = 66f,
                trafficVehicles = emptyList(),
                plateOnTable = false,
                chiefVisible = false,
                chiefX = 240f,
                chiefY = 122f,
                chiefTargetX = 240f,
                chiefTargetY = 122f,
                sittingAtBooth = false,
                sittingAtDesk = false,
                showRulesBoard = false,
                showRainbowComputer = false,
                rainbowMode = RainbowScreenMode.OLD_TERMINAL,
                passwordError = null,
                showWindMeter = false,
                showThermometer = false,
                showBinocularsSky = false,
                showSleep326 = false,
                sleepyEffect = false,
                lyingInBed = false,
                holdingCoffeeMug = false,
                holdingSupplyBox = false,
                holdingLasagna = false,
                holdingDirtyDish = false,
                holdingFirewood = false,
                showNoche2Card = false,
                showBinocularsShadows = false,
                showCameraViewfinder = false,
                showBinocularsSmoke = false,
                showKaylaPhone = false,
                show837Card = false,
                showEnding907 = false,
                equippedItemId = null,
                droppedItems = emptyList(),
                nearbyDroppedItem = null,
                sprayMistTimer = 0f,
                silasVisible = false,
                silasX = 172f,
                silasY = 160f,
                silasShadowTimer = 0f,
                silasLeaving = false,
                silasFadeDarkness = 0f,
                showN5MonologueCard = false,
                showN5TwoNightsCard = false,
                showN5Time918Card = false,
                showOuthouseMic = false,
                showN5OneWeekLaterCard = false,
                showFinMonologueCard = false,
                showFinTime234Card = false,
                showCultBinoculars = false,
                showCultCamera = false,
                showUnderBedMic = false,
                showOuthouseHideMic = false,
                showFinCaughtGameOver = false,
                finCaughtReason = "",
                finCaughtRetryMode = "bed",
                showFinEpilogue1 = false,
                showFinEpilogue2 = false,
                showFinEpilogue3 = false,
                showFinCreditsDrive = false,
                showFinByCard = false,
                showFinEndBlackMenu = false,
                isSprinting = false,
                cultistVisible = false,
                cultistX = 240f,
                cultistY = 120f,
                cultistAlertTimer = 0f,
                baseHideTimer = 0f,
                screenShake = 0f,
                scareFlashAlpha = 0f,
                sceneFadeAlpha = 0f,
                inventory = buildInventory(false, freshCabin, freshPrologue)
            )
        }
        storage.clearItemState()
        audio.setCalmMusicMode(false)
        audio.setMenuMusicMode(false)
        audio.setEngineMode(false)
        audio.setAmbientPaused(true)
    }

    fun finishIntroSequence() {
        if (_uiState.value.scene != SceneId.PROLOGUE_INTRO) return
        _uiState.update {
            it.copy(
                scene = SceneId.PROLOGUE_DRIVE_DAY,
                ambientSubtitle = "[Motor constante sobre el asfalto]",
                clockLabel = "13:15",
                driveLaneOffset = 38f,
                truckActive = false,
                truckY = -180f,
                dinerApproachY = -180f,
                sceneFadeAlpha = 0f
            )
        }
        audio.setEngineMode(true)
        audio.startAmbientLoop()
        audio.setAmbientPaused(false)
        saveCurrentCheckpoint()
        startDayDriveSequence()
    }

    private fun startDayDriveSequence() {
        enqueueDialogue(RoadChats.fullDayDriveSequence()) {
            _uiState.update {
                it.copy(prologue = it.prologue.copy(dayDriveDone = true, sawDinerSign = true, familyTextStage = 2))
            }
            enqueueDialogue(
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "Vi el restaurante del que hablaba Kayla.",
                        mood = PortraitMood.CALM,
                        emotion = Emotion.EXCLAMATION
                    ),
                    DialogueLine(
                        speaker = Speaker.NARRATOR,
                        speakerName = "ROSEBURG",
                        text = "Pasas unas casas y una gasolinera. Entra al estacionamiento de la cafetería y estaciona tu camper."
                    )
                )
            ) {
                transitionToScene(SceneId.PROLOGUE_DINER_EXTERIOR, 240f, 128f, Direction.UP, "14:25") {
                    _uiState.update {
                        it.copy(
                            drivingInLot = true,
                            camperLotX = 82f,
                            camperLotY = 182f
                        )
                    }
                    audio.setEngineMode(true)
                    showToast("Estaciona tu camper en el cuadro amarillo")
                }
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        updateSettings { it.copy(language = language) }
        audio.playSwitchClick()
    }

    fun continueGame() {
        val cp = storage.loadCheckpoint() ?: return startNewGame()
        dialogueQueue.clear()
        typewriterJob?.cancel()
        onDialogueComplete = null
        val isDriving = cp.scene == SceneId.PROLOGUE_DRIVE_DAY || cp.scene == SceneId.PROLOGUE_DRIVE_NIGHT
        val rawEquipped = storage.loadEquippedItemId()
        val savedEquipped = rawEquipped?.takeIf { it != "firewood" }
        val rawDropped = storage.loadDroppedItems()
        val savedDropped = rawDropped.filterNot { it.itemId == "firewood" }
        if (rawEquipped != savedEquipped || rawDropped.size != savedDropped.size) {
            storage.saveItemState(savedEquipped, savedDropped)
        }
        val upgradedPrologue = if (cp.prologue.nightShiftStage == NightShiftStage.N3_SILAS_ENDING) {
            cp.prologue.copy(nightShiftStage = NightShiftStage.N5_TURN_OFF_LIGHT_SLEEP)
        } else {
            cp.prologue
        }
        val legacyHoldingWood = (upgradedPrologue.hasFirewood && !upgradedPrologue.woodPlaced) ||
            (upgradedPrologue.n2HasFirewood && !upgradedPrologue.n2WoodPlaced) ||
            (upgradedPrologue.n3SilasHasWood && !upgradedPrologue.n3SilasWoodPlaced)
        val savedHoldingFirewood = storage.loadHoldingFirewood(legacyHoldingWood)
        val st = upgradedPrologue.nightShiftStage
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                scene = cp.scene,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                showStoryGuide = false,
                showMissingBoard = false,
                dinerApproachY = -180f,
                showTimeCardText = null,
                playerX = cp.playerX,
                playerY = cp.playerY,
                facing = cp.facing,
                flashlightOn = cp.flashlightOn && (upgradedPrologue.hasFlashlight || cp.scene == SceneId.TOWER_CABIN),
                carryingSuitcase = upgradedPrologue.parkedAtRanger && !upgradedPrologue.suitcaseDropped,
                progress = cp.progress,
                prologue = upgradedPrologue,
                activeDialogue = null,
                activeChoice = null,
                clockLabel = cp.savedAtText,
                chiefVisible = upgradedPrologue.chiefScareDone && cp.scene == SceneId.PROLOGUE_RANGER_OFFICE,
                chiefX = 240f,
                chiefY = 122f,
                chiefTargetX = 240f,
                chiefTargetY = 122f,
                sittingAtBooth = false,
                sittingAtDesk = false,
                showRulesBoard = false,
                showRainbowComputer = false,
                passwordError = null,
                showWindMeter = false,
                showThermometer = false,
                showBinocularsSky = false,
                showSleep326 = st == NightShiftStage.ASLEEP_326,
                sleepyEffect = st == NightShiftStage.WAKE_IN_BED,
                holdingCoffeeMug = st in listOf(
                    NightShiftStage.DAY2_COFFEE_SIP,
                    NightShiftStage.DAY2_TAKE_PHOTO,
                    NightShiftStage.DAY2_FINISH_COFFEE,
                    NightShiftStage.DAY2_ENTER_CABIN,
                    NightShiftStage.DAY2_PUT_MUG
                ),
                showNoche2Card = st == NightShiftStage.NOCHE_2_CARD,
                showBinocularsShadows = false,
                showCameraViewfinder = false,
                showBinocularsSmoke = false,
                showKaylaPhone = false,
                show837Card = st == NightShiftStage.GC_TIME_837,
                showEnding907 = st == NightShiftStage.GC_ENDING_907,
                showEnding227 = st == NightShiftStage.N2_ENDING_227,
                sleeplessEffect = st == NightShiftStage.N3_WAKE_227_IN_BED,
                lyingInBed = st == NightShiftStage.WAKE_IN_BED ||
                    st == NightShiftStage.N3_WAKE_227_IN_BED ||
                    st == NightShiftStage.FIN_WAKE_RADIO_LISTEN ||
                    st == NightShiftStage.FIN_STAND_UP_RADIO,
                windowShadowTimer = 0f,
                hornedShadowVisible = st == NightShiftStage.N3_WAIT_HORNED_SHADOW ||
                    st == NightShiftStage.N3_STAND_AVOID_LIGHT,
                hornedShadowTimer = if (st == NightShiftStage.N3_WAIT_HORNED_SHADOW) 7.0f else 0f,
                showDiscoveredGameOver = false,
                showSkullAtDoor = false,
                showNoche3Card = st == NightShiftStage.N3_NOCHE3_CARD,
                showNoche3Monologue = st == NightShiftStage.N3_MONOLOGUE_CARD,
                showTime834Card = st == NightShiftStage.N3_TIME_834_CARD,
                billyAtDoor = st == NightShiftStage.N3_BILLY_TALKING,
                billyShadowTimer = 0f,
                holdingSupplyBox = st == NightShiftStage.N3_CLOSE_DOOR_AFTER_BILLY ||
                    st == NightShiftStage.N3_PLACE_SUPPLY_BOX,
                holdingLasagna = st == NightShiftStage.N3_LASAGNA_MICROWAVE ||
                    st == NightShiftStage.N3_EAT_LASAGNA_BED,
                holdingDirtyDish = st == NightShiftStage.N3_DISH_IN_SINK,
                holdingFirewood = savedHoldingFirewood,
                showEatLasagna = false,
                microwaveTimer = if (st == NightShiftStage.N3_MICROWAVE_WAIT) 18f else 0f,
                silasVisible = false,
                silasX = 172f,
                silasY = 160f,
                silasShadowTimer = 0f,
                silasLeaving = false,
                silasFadeDarkness = 0f,
                showN5MonologueCard = st == NightShiftStage.N5_MONOLOGUE_CARD,
                showN5TwoNightsCard = st == NightShiftStage.N5_TWO_NIGHTS_CARD,
                showN5Time918Card = st == NightShiftStage.N5_TIME_918_CARD,
                showOuthouseMic = false,
                showN5OneWeekLaterCard = st == NightShiftStage.N5_ONE_WEEK_LATER_ENDING,
                showFinMonologueCard = st == NightShiftStage.FIN_MONOLOGUE_CARD,
                showFinTime234Card = st == NightShiftStage.FIN_TIME_234_CARD,
                showCultBinoculars = false,
                showCultCamera = false,
                showUnderBedMic = false,
                showOuthouseHideMic = false,
                showFinCaughtGameOver = false,
                showFinEpilogue1 = st == NightShiftStage.FIN_EPILOGUE_1,
                showFinEpilogue2 = st == NightShiftStage.FIN_EPILOGUE_2,
                showFinEpilogue3 = st == NightShiftStage.FIN_EPILOGUE_3,
                showFinCreditsDrive = st == NightShiftStage.FIN_DRIVE_CREDITS,
                showFinByCard = st == NightShiftStage.FIN_BY_CARD,
                showFinEndBlackMenu = st == NightShiftStage.FIN_THE_END_MENU,
                isSprinting = false,
                cultistVisible = st == NightShiftStage.FIN_STAIRS_CHASE || st == NightShiftStage.FIN_BASE_RUN_CAMPER,
                baseHideTimer = if (st == NightShiftStage.FIN_BASE_HIDE_OUTHOUSE) 14f else 0f,
                equippedItemId = savedEquipped,
                droppedItems = savedDropped,
                nearbyDroppedItem = null,
                sprayMistTimer = 0f,
                routineCompleteBanner = cp.progress.completedRoutineCount == 4,
                inventory = buildInventory(cp.flashlightOn, cp.progress, upgradedPrologue, savedDropped, savedEquipped)
            )
        }
        audio.setMenuMusicMode(false)
        audio.setEngineMode(isDriving)
        audio.startAmbientLoop()
        audio.setAmbientPaused(false)
        showToast("Continuando — ${GameStrings.sceneTitle(cp.scene, _uiState.value.settings.language)}")
        if (cp.scene == SceneId.PROLOGUE_INTRO) {
            audio.setAmbientPaused(true)
        } else if (cp.scene == SceneId.PROLOGUE_DRIVE_DAY && !cp.prologue.dayDriveDone) {
            startDayDriveSequence()
        } else if (cp.scene == SceneId.PROLOGUE_DINER_EXTERIOR && !cp.prologue.parkedAtDiner) {
            _uiState.update { it.copy(drivingInLot = true, camperLotX = 82f, camperLotY = 182f) }
        } else if (cp.scene == SceneId.PROLOGUE_DRIVE_NIGHT && !cp.prologue.nightDriveDone) {
            startNightDriveSequence()
        } else if (cp.scene == SceneId.PROLOGUE_RANGER_OUTSIDE && !cp.prologue.parkedAtRanger) {
            _uiState.update { it.copy(drivingInLot = true, camperLotX = 365f, camperLotY = 165f) }
        } else if (st == NightShiftStage.FIN_WAKE_RADIO_LISTEN) {
            finishFinTime234Card()
        } else if (st == NightShiftStage.FIN_DRIVE_CREDITS || st == NightShiftStage.FIN_BY_CARD) {
            audio.setCalmMusicMode(true)
            audio.setEngineMode(false)
        }
    }

    private fun startNightDriveSequence() {
        enqueueDialogue(PrologueMaps.nightDriveLines()) {
            _uiState.update {
                it.copy(
                    clockLabel = "20:02",
                    prologue = it.prologue.copy(nightDriveDone = true, saw802Time = true)
                )
            }
            enqueueDialogue(DinerScript.nightArrival802Lines()) {
                transitionToScene(SceneId.PROLOGUE_RANGER_OUTSIDE, 118f, 150f, Direction.UP, "20:02") {
                    _uiState.update {
                        it.copy(
                            drivingInLot = true,
                            camperLotX = 340f,
                            camperLotY = 178f
                        )
                    }
                    audio.setEngineMode(true)
                    showToast("8:02 pm — Estaciona la camper en la grava")
                }
            }
        }
    }

    fun restartCabin() {
        audio.playSwitchClick()
        startNewGame()
    }

    fun pauseGame() {
        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING) return
        inputX = 0f
        inputY = 0f
        audio.setAmbientPaused(true)
        _uiState.update {
            it.copy(
                screen = AppScreen.PAUSED,
                isMoving = false,
                isSprinting = false,
                showInventoryPanel = false,
                showStoryGuide = false
            )
        }
    }

    fun resumeGame() {
        if (_uiState.value.screen != AppScreen.PAUSED) return
        audio.setAmbientPaused(false)
        _uiState.update { it.copy(screen = AppScreen.PLAYING, showOptions = false) }
    }

    fun returnToMainMenu() {
        inputX = 0f
        inputY = 0f
        typewriterJob?.cancel()
        barbaraTimerJob?.cancel()
        dialogueQueue.clear()
        onDialogueComplete = null
        saveCurrentCheckpoint()
        audio.setCalmMusicMode(false)
        audio.setMenuMusicMode(true)
        audio.setEngineMode(false)
        audio.setAmbientPaused(false)
        _uiState.update {
            it.copy(
                screen = AppScreen.MAIN_MENU,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                showStoryGuide = false,
                activeDialogue = null,
                activeChoice = null,
                isMoving = false,
                isSprinting = false
            )
        }
    }

    fun openOptions(open: Boolean) = _uiState.update { it.copy(showOptions = open) }
    fun openCredits(open: Boolean) = _uiState.update { it.copy(showCredits = open) }
    fun openExitConfirm(open: Boolean) = _uiState.update { it.copy(showExitConfirm = open) }
    fun toggleInventoryPanel() = _uiState.update {
        val next = !it.showInventoryPanel
        it.copy(showInventoryPanel = next, showStoryGuide = if (next) false else it.showStoryGuide)
    }

    fun toggleStoryGuide() {
        val next = !_uiState.value.showStoryGuide
        if (next) {
            inputX = 0f
            inputY = 0f
        }
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showStoryGuide = next,
                showInventoryPanel = if (next) false else it.showInventoryPanel,
                isMoving = if (next) false else it.isMoving
            )
        }
    }

    fun onGuideButtonClicked() {
        val s = _uiState.value
        if (!s.settings.storyHelpEnabled) {
            val next = s.settings.copy(storyHelpEnabled = true)
            storage.saveSettings(next)
            inputX = 0f
            inputY = 0f
            audio.playSwitchClick()
            _uiState.update {
                it.copy(
                    settings = next,
                    showStoryGuide = true,
                    showInventoryPanel = false,
                    isMoving = false
                )
            }
            showToast("Ayuda activada")
        } else {
            toggleStoryGuide()
        }
    }

    fun setStoryHelpEnabled(enabled: Boolean) {
        val next = _uiState.value.settings.copy(storyHelpEnabled = enabled)
        storage.saveSettings(next)
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                settings = next,
                showStoryGuide = if (!enabled) false else it.showStoryGuide
            )
        }
        showToast(if (enabled) "Ayuda activada" else "Ayuda desactivada")
    }

    fun closeStoryGuide() {
        if (!_uiState.value.showStoryGuide) return
        audio.playSwitchClick()
        _uiState.update { it.copy(showStoryGuide = false) }
    }
    fun closeMissingBoard() {
        audio.playSwitchClick()
        _uiState.update { it.copy(showMissingBoard = false) }
        if (_uiState.value.prologue.sawMissingBoard) {
            enqueueDialogue(
                listOf(
                    DialogueLine(
                        speaker = Speaker.JACK,
                        speakerName = "Jack Nelson",
                        text = "Tres personas desaparecidas cerca de aquí... Mejor entro ya a la oficina del guardabosques.",
                        mood = PortraitMood.CONCERNED
                    )
                )
            )
        }
    }

    fun closeRulesBoard() {
        audio.playSwitchClick()
        val firstSaw = !_uiState.value.prologue.sawRulesPassword
        _uiState.update {
            val nextStage = if (it.prologue.rainbowUpdated && !it.prologue.rainbowUnlocked) {
                TowerArrivalStage.COMPUTER_LOGIN
            } else it.prologue.towerArrivalStage
            it.copy(
                showRulesBoard = false,
                prologue = it.prologue.copy(
                    sawRulesPassword = true,
                    towerArrivalStage = nextStage
                )
            )
        }
        saveCurrentCheckpoint()
        if (firstSaw) {
            enqueueDialogue(TowerArrivalScript.rulesFoundPasswordLines())
        }
    }

    fun startRainbowUpdate() {
        audio.playInteractConfirm()
        _uiState.update { it.copy(rainbowMode = RainbowScreenMode.UPDATE) }
    }

    fun finishRainbowUpdate() {
        audio.playPhoneChime()
        _uiState.update {
            it.copy(
                rainbowMode = RainbowScreenMode.LOGIN,
                passwordError = null,
                prologue = it.prologue.copy(
                    rainbowUpdated = true,
                    towerArrivalStage = if (it.prologue.sawRulesPassword) TowerArrivalStage.COMPUTER_LOGIN else TowerArrivalStage.FIND_PASSWORD
                )
            )
        }
        saveCurrentCheckpoint()
    }

    fun submitRainbowPassword(rawPassword: String) {
        val cleaned = rawPassword.trim().lowercase()
        val valid = cleaned == "ironbark" || cleaned == "ironbark11" || cleaned == "ironbark 11"
        if (valid) {
            audio.playPhoneChime()
            triggerHaptic(22L)
            _uiState.update {
                it.copy(
                    rainbowMode = RainbowScreenMode.DESKTOP,
                    passwordError = null,
                    prologue = it.prologue.copy(
                        rainbowUnlocked = true,
                        towerArrivalStage = TowerArrivalStage.RAINBOW_OS
                    )
                )
            }
            saveCurrentCheckpoint()
        } else {
            audio.playSwitchClick()
            _uiState.update {
                it.copy(passwordError = "Contraseña incorrecta. Revisa el pizarrón del mapa.")
            }
        }
    }

    fun setRainbowMode(mode: RainbowScreenMode) {
        audio.playSwitchClick()
        _uiState.update { it.copy(rainbowMode = mode) }
    }

    fun submitServiceReport(
        temp: String,
        wind: String,
        weather: String,
        hikers: String,
        reportedBy: String
    ) {
        audio.playInteractConfirm()
        val cur = _uiState.value.prologue
        val isN3 = cur.nightShiftStage == NightShiftStage.N3_CHECK_WEATHER_REPORT ||
            (cur.n3SupplyBoxPlaced && !cur.n3ReportSubmitted)
        val isN2 = !isN3 && (
            cur.nightShiftStage == NightShiftStage.N2_CHECK_WEATHER ||
                cur.nightShiftStage == NightShiftStage.N2_SUBMIT_REPORT ||
                (cur.n2StoveLit && !cur.n2ReportSubmitted)
            )
        _uiState.update {
            when {
                isN3 -> it.copy(
                    clockLabel = "10:14 PM",
                    prologue = it.prologue.copy(
                        n3ReportSubmitted = true,
                        n3SubmittedTemp = temp,
                        n3SubmittedWind = wind,
                        n3SubmittedWeather = weather,
                        n3SubmittedHikers = hikers,
                        n3SubmittedReporter = reportedBy,
                        nightShiftStage = NightShiftStage.N3_LASAGNA_FRIDGE
                    )
                )
                isN2 -> it.copy(
                    prologue = it.prologue.copy(
                        n2ReportSubmitted = true,
                        n2SubmittedTemp = temp,
                        n2SubmittedWind = wind,
                        n2SubmittedWeather = weather,
                        n2SubmittedHikers = hikers,
                        n2SubmittedReporter = reportedBy,
                        nightShiftStage = NightShiftStage.N2_COOK_FRIDGE
                    )
                )
                else -> it.copy(
                    prologue = it.prologue.copy(
                        reportFormSubmitted = true,
                        submittedTemp = temp,
                        submittedWind = wind,
                        submittedWeather = weather,
                        submittedHikers = hikers,
                        submittedReporter = reportedBy
                    ),
                    progress = it.progress.copy(reportSent = true)
                )
            }
        }
        saveCurrentCheckpoint()
        showToast("Reporte meteorológico guardado ($weather)")
    }

    fun closeWindMeter() {
        audio.playSwitchClick()
        val cur = _uiState.value.prologue
        val isN3 = cur.nightShiftStage == NightShiftStage.N3_CHECK_WEATHER_REPORT ||
            (cur.n3SupplyBoxPlaced && !cur.n3ReportSubmitted)
        val isN2 = !isN3 && cur.n2StoveLit && !cur.n2ReportSubmitted
        _uiState.update {
            it.copy(
                showWindMeter = false,
                prologue = when {
                    isN3 -> it.prologue.copy(n3WindChecked = true)
                    isN2 -> it.prologue.copy(n2WindChecked = true)
                    else -> it.prologue.copy(windChecked = true)
                }
            )
        }
        saveCurrentCheckpoint()
        showToast(
            when {
                isN3 -> "Viento registrado: 23 KNOTS"
                isN2 -> "Viento registrado: 19 KNOTS"
                else -> "Viento registrado: 20 KNOTS"
            }
        )
    }

    fun closeThermometer() {
        audio.playSwitchClick()
        val cur = _uiState.value.prologue
        val isN3 = cur.nightShiftStage == NightShiftStage.N3_CHECK_WEATHER_REPORT ||
            (cur.n3SupplyBoxPlaced && !cur.n3ReportSubmitted)
        val isN2 = !isN3 && cur.n2StoveLit && !cur.n2ReportSubmitted
        _uiState.update {
            it.copy(
                showThermometer = false,
                prologue = when {
                    isN3 -> it.prologue.copy(n3TempChecked = true)
                    isN2 -> it.prologue.copy(n2TempChecked = true)
                    else -> it.prologue.copy(tempChecked = true)
                }
            )
        }
        saveCurrentCheckpoint()
        showToast(if (isN3) "Temperatura registrada: 58 °F" else "Temperatura registrada: 46.5 °F")
    }

    fun openPlagueGame() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                rainbowMode = RainbowScreenMode.PLAGUE_GAME,
                prologue = it.prologue.copy(n3PlayedPlague = true)
            )
        }
    }

    fun onPlagueGameClosed() {
        val s = _uiState.value
        if (s.prologue.nightShiftStage == NightShiftStage.N3_MICROWAVE_WAIT && !s.prologue.n3LasagnaReady) {
            audio.playMicrowaveDing()
            _uiState.update {
                it.copy(
                    microwaveTimer = 0f,
                    prologue = it.prologue.copy(
                        n3PlayedPlague = true,
                        n3LasagnaReady = true,
                        nightShiftStage = NightShiftStage.N3_TAKE_LASAGNA
                    )
                )
            }
            saveCurrentCheckpoint()
            showToast("¡DING! Tu lasaña ya está lista en el microondas.")
        } else {
            audio.playSwitchClick()
        }
    }

    fun finishEatingLasagna() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showEatLasagna = false,
                holdingLasagna = false,
                holdingDirtyDish = true,
                prologue = it.prologue.copy(
                    n3LasagnaEaten = true,
                    nightShiftStage = NightShiftStage.N3_DISH_IN_SINK
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night3FinaleScript.afterEatingLasagnaLines())
    }

    fun openRainbowVideo(videoId: String) {
        audio.playInteractConfirm()
        _uiState.update {
            val up = if (videoId == Night2FinaleScript.VIDEO_EMPLOYEE_TRAINING.id) {
                it.prologue.copy(n2WatchedTraining = true)
            } else it.prologue
            it.copy(
                activeVideoId = videoId,
                rainbowMode = RainbowScreenMode.VIDEO_PLAYER,
                prologue = up
            )
        }
        saveCurrentCheckpoint()
    }

    fun openFlashDriveFolder() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                rainbowMode = RainbowScreenMode.FLASH_DRIVE_FOLDER,
                prologue = it.prologue.copy(n2OpenedFlashDrive = true)
            )
        }
        saveCurrentCheckpoint()
    }

    fun openTrailMap() {
        audio.playInteractConfirm()
        val s = _uiState.value
        val startHikerLines = s.prologue.nightShiftStage == NightShiftStage.N3_CHECK_MAP && s.hikerMapRadioStep == 0
        _uiState.update {
            it.copy(
                rainbowMode = RainbowScreenMode.TRAIL_MAP,
                hikerMapRadioStep = if (startHikerLines) 1 else it.hikerMapRadioStep,
                hikerMapRadioTimer = if (startHikerLines) 4.0f else it.hikerMapRadioTimer,
                prologue = it.prologue.copy(
                    n3MapCheckedForHiker = if (it.prologue.nightShiftStage == NightShiftStage.N3_CHECK_MAP) true else it.prologue.n3MapCheckedForHiker
                )
            )
        }
        if (startHikerLines) audio.playRadioSquelch()
        saveCurrentCheckpoint()
    }

    fun finishCasserolePrep() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showCasserolePrep = false,
                prologue = it.prologue.copy(
                    n2CasserolePrepped = true,
                    nightShiftStage = NightShiftStage.N2_PUT_IN_OVEN
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night2FinaleScript.afterCasserolePreppedLines())
    }

    fun closeCasserolePrep() {
        _uiState.update { it.copy(showCasserolePrep = false) }
    }

    fun finishEatingCasserole() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showEatCasserole = false,
                prologue = it.prologue.copy(
                    n2CasseroleEaten = true,
                    nightShiftStage = NightShiftStage.N2_LIGHTS_OFF_SLEEP
                )
            )
        }
        saveCurrentCheckpoint()
        showToast("Guardaste las sobras de lasaña en el refrigerador")
        enqueueDialogue(Night2FinaleScript.afterEatingLines())
    }

    fun closeBinocularsSky() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showBinocularsSky = false,
                prologue = it.prologue.copy(skyChecked = true)
            )
        }
        saveCurrentCheckpoint()
        val skyToast = when (resolveSkyWeather(_uiState.value)) {
            SkyWeather.DAY_CLEAR -> "Cielo despejado: Clear"
            SkyWeather.DUSK_CLOUDY -> "Atardecer nublado: Cloud"
            SkyWeather.NIGHT_CLOUDY -> "Cielo nublado: Cloud"
            SkyWeather.NIGHT_CLEAR -> "Cielo despejado: Clear"
        }
        showToast(skyToast)
    }

    fun wakeUpAt326() {
        val s = _uiState.value
        if (!s.showSleep326) return
        audio.playRadioSquelch()
        _uiState.update {
            it.copy(
                showSleep326 = false,
                lyingInBed = true,
                sleepyEffect = true,
                clockLabel = "03:26",
                playerX = 158f,
                playerY = 112f,
                facing = Direction.RIGHT,
                holdingFirewood = false,
                progress = it.progress.copy(stoveLit = false),
                prologue = it.prologue.copy(
                    woodPlaced = false,
                    gasPoured = false,
                    stoveDoorClosed = false,
                    nightShiftStage = NightShiftStage.WAKE_IN_BED
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Day2Script.wakeRadioUnintelligibleLines())
    }

    fun standUpFromBed326() {
        audio.playFootstep(false)
        _uiState.update {
            it.copy(
                lyingInBed = false,
                sleepyEffect = false,
                playerX = 160f,
                playerY = 116f,
                facing = Direction.RIGHT,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.WAKE_CHECK_RADIO)
            )
        }
        saveCurrentCheckpoint()
        showToast("Revisa la radio en el escritorio")
    }

    // --- Night 3: 2:27 AM -> 8:34 PM ---

    fun wakeUpAt227() {
        val s = _uiState.value
        if (!s.showEnding227 && s.prologue.nightShiftStage != NightShiftStage.N2_ENDING_227) return
        audio.playRadioSquelch()
        _uiState.update {
            it.copy(
                scene = SceneId.TOWER_CABIN,
                showEnding227 = false,
                showDiscoveredGameOver = false,
                showSkullAtDoor = false,
                showNoche3Card = false,
                showNoche3Monologue = false,
                showTime834Card = false,
                lyingInBed = true,
                sleeplessEffect = true,
                sleepyEffect = false,
                flashlightOn = false,
                windowShadowTimer = 1.0f,
                hornedShadowVisible = false,
                hornedShadowTimer = 0f,
                clockLabel = "2:27 AM",
                playerX = 158f,
                playerY = 112f,
                facing = Direction.RIGHT,
                holdingFirewood = false,
                progress = it.progress.copy(lightsOn = false, nightMood = true, stoveLit = false),
                prologue = it.prologue.copy(
                    after907Return = true,
                    doorClosed = true,
                    woodPlaced = false,
                    gasPoured = false,
                    stoveDoorClosed = false,
                    nightShiftStage = NightShiftStage.N3_WAKE_227_IN_BED
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night3Script.wake227Lines())
    }

    fun standUpFromBed227() {
        audio.playFootstep(false)
        _uiState.update {
            it.copy(
                lyingInBed = false,
                sleeplessEffect = false,
                playerX = 160f,
                playerY = 122f,
                facing = Direction.UP,
                hornedShadowVisible = true,
                hornedShadowTimer = 7.0f,
                progress = it.progress.copy(lightsOn = false, nightMood = true),
                prologue = it.prologue.copy(
                    n3SawHornedShadow = true,
                    nightShiftStage = NightShiftStage.N3_WAIT_HORNED_SHADOW
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night3Script.standingWithShadowLines()) {
            showToast("NO prendas la luz. Espera a que la sombra se vaya.")
        }
    }

    fun retryFrom227() {
        audio.playSwitchClick()
        dialogueQueue.clear()
        typewriterJob?.cancel()
        onDialogueComplete = null
        _uiState.update {
            it.copy(
                activeDialogue = null,
                activeChoice = null,
                showDiscoveredGameOver = false,
                scareFlashAlpha = 0f,
                screenShake = 0f,
                showEnding227 = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N2_ENDING_227)
            )
        }
        wakeUpAt227()
    }

    fun closeDoorAfterSkull() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showSkullAtDoor = false,
                playerX = 240f,
                playerY = 200f,
                facing = Direction.UP,
                prologue = it.prologue.copy(
                    doorClosed = true,
                    n3SawSkullAtDoor = true,
                    nightShiftStage = NightShiftStage.N3_CALL_CONNOR
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night3Script.afterClosingDoorLines()) {
            showToast("Ve al escritorio de la radio para contactar con Connor")
        }
    }

    fun finishNoche3Card() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showNoche3Card = false,
                showNoche3Monologue = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_MONOLOGUE_CARD)
            )
        }
        saveCurrentCheckpoint()
    }

    fun finishNoche3Monologue() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showNoche3Monologue = false,
                showTime834Card = true,
                clockLabel = "8:34 PM",
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_TIME_834_CARD)
            )
        }
        saveCurrentCheckpoint()
    }

    fun finishTime834Card() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showTime834Card = false,
                scene = SceneId.PROLOGUE_TOWER_STAIRS,
                playerX = 206f,
                playerY = 74f,
                facing = Direction.UP,
                clockLabel = "8:34 PM",
                lyingInBed = false,
                sleeplessEffect = false,
                hornedShadowVisible = false,
                hornedShadowTimer = 0f,
                flashlightOn = false,
                holdingFirewood = false,
                progress = it.progress.copy(lightsOn = false, nightMood = true, stoveLit = false),
                prologue = it.prologue.copy(
                    after907Return = true,
                    n3Ending834Reached = true,
                    woodPlaced = false,
                    gasPoured = false,
                    stoveDoorClosed = false,
                    nightShiftStage = NightShiftStage.N3_BINOCULARS_DIRTY
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night3HikerScript.maintenanceThoughtLines()) {
            showToast("Usa tus binoculares en el borde izquierdo del balcón")
        }
    }

    fun finishN5MonologueCard() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showN5MonologueCard = false,
                showN5TwoNightsCard = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N5_TWO_NIGHTS_CARD)
            )
        }
        saveCurrentCheckpoint()
    }

    fun finishN5TwoNightsCard() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showN5TwoNightsCard = false,
                showN5Time918Card = true,
                clockLabel = "9:18 PM",
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N5_TIME_918_CARD)
            )
        }
        saveCurrentCheckpoint()
    }

    fun finishN5Time918Card() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showN5Time918Card = false,
                scene = SceneId.TOWER_CABIN,
                playerX = 191f,
                playerY = 104f,
                facing = Direction.UP,
                sittingAtDesk = true,
                lyingInBed = false,
                flashlightOn = false,
                holdingFirewood = false,
                clockLabel = "9:18 PM",
                progress = it.progress.copy(lightsOn = true, nightMood = true, stoveLit = false),
                prologue = it.prologue.copy(
                    doorClosed = true,
                    woodPlaced = false,
                    gasPoured = false,
                    stoveDoorClosed = false,
                    nightShiftStage = NightShiftStage.N5_CONNOR_UPDATE_CALL
                )
            )
        }
        saveCurrentCheckpoint()
        audio.playRadioSquelch()
        enqueueDialogue(Night5UpdateScript.connorUpdateStartLines()) {
            showChoice(Night5UpdateScript.CONNOR_UPDATE_CHOICE_1)
        }
    }

    fun onConsoleUpdateCompleted() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                prologue = it.prologue.copy(n5ConsoleUpdated = true)
            )
        }
        saveCurrentCheckpoint()
        showToast("Sistema actualizado — Sal de la computadora")
    }

    fun finishOuthouseMic() {
        audio.playInteractConfirm()
        val isStoryStage = _uiState.value.prologue.nightShiftStage == NightShiftStage.N5_OUTHOUSE_PEE
        if (!isStoryStage) {
            _uiState.update { it.copy(showOuthouseMic = false) }
            showToast("Saliste del baño portátil")
            return
        }
        _uiState.update {
            it.copy(
                showOuthouseMic = false,
                clockLabel = "9:27 PM",
                prologue = it.prologue.copy(
                    n5OuthousePeed = true,
                    nightShiftStage = NightShiftStage.N5_CLIMB_TO_WEEK_LATER
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night5UpdateScript.afterOuthouseLines()) {
            showToast("Sube las escaleras de regreso a la Torre 11")
        }
    }

    // ---- GRAND FINALE (AFTER "Una semana después" -> ENDING CREDITS) ----

    fun continueFromOneWeekLater() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showN5OneWeekLaterCard = false,
                showFinMonologueCard = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_MONOLOGUE_CARD)
            )
        }
        saveCurrentCheckpoint()
    }

    fun finishFinMonologueCard() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showFinMonologueCard = false,
                showFinTime234Card = true,
                clockLabel = "2:34 AM",
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_TIME_234_CARD)
            )
        }
        saveCurrentCheckpoint()
    }

    fun finishFinTime234Card() {
        audio.playRadioSquelch()
        _uiState.update {
            it.copy(
                showFinTime234Card = false,
                scene = SceneId.TOWER_CABIN,
                playerX = 162f,
                playerY = 108f,
                facing = Direction.RIGHT,
                lyingInBed = true,
                sleepyEffect = true,
                sittingAtDesk = false,
                holdingFirewood = false,
                clockLabel = "2:34 AM",
                progress = it.progress.copy(lightsOn = false, nightMood = true, stoveLit = false),
                prologue = it.prologue.copy(
                    doorClosed = true,
                    woodPlaced = false,
                    gasPoured = false,
                    stoveDoorClosed = false,
                    nightShiftStage = NightShiftStage.FIN_WAKE_RADIO_LISTEN
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night6FinaleScript.wakeRadioListenLines()) {
            _uiState.update {
                it.copy(prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_STAND_UP_RADIO))
            }
            saveCurrentCheckpoint()
            showToast("Levántate de la cama y ve a la radio")
        }
    }

    fun onFinCultBinocularsDone() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showCultBinoculars = false,
                prologue = it.prologue.copy(
                    finRitualZoomed = true,
                    nightShiftStage = NightShiftStage.FIN_CAMERA_RITUAL
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night6FinaleScript.afterBinocularsLines()) {
            showToast("Usa la cámara desde el balcón para tomar pruebas")
        }
    }

    fun playCultCameraShutter() {
        audio.playCameraShutter()
    }

    fun onFinCultCameraDone() {
        audio.playCameraShutter()
        _uiState.update {
            it.copy(
                showCultCamera = false,
                scareFlashAlpha = 1.0f,
                screenShake = 0.9f,
                prologue = it.prologue.copy(
                    finPhotoTaken = true,
                    doorClosed = true,
                    nightShiftStage = NightShiftStage.FIN_HIDE_UNDER_BED
                ),
                progress = it.progress.copy(lightsOn = false)
            )
        }
        transitionToScene(SceneId.TOWER_CABIN, 240f, 192f, Direction.UP, "2:41 AM") {
            saveCurrentCheckpoint()
            enqueueDialogue(Night6FinaleScript.afterPhotoRunInsideLines()) {
                showToast("¡Escóndete debajo de la cama!")
            }
        }
    }

    fun onUnderBedCaught() {
        audio.playRadioSquelch()
        triggerFinCaught(
            reason = "Te escucharon debajo de la cama",
            retryMode = "bed"
        )
    }

    fun onUnderBedSafe() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showUnderBedMic = false,
                lyingInBed = false,
                sleepyEffect = false,
                playerX = 310f,
                playerY = 122f,
                facing = Direction.LEFT,
                prologue = it.prologue.copy(
                    finHidUnderBedDone = true,
                    nightShiftStage = NightShiftStage.FIN_ESCAPE_TOWER
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night6FinaleScript.afterBedHideEscapeLines()) {
            showToast("Sal por la puerta principal de la torre")
        }
    }

    fun onOuthouseHideCaught() {
        audio.playRadioSquelch()
        triggerFinCaught(
            reason = "Te escucharon dentro del baño portátil",
            retryMode = "base"
        )
    }

    fun onOuthouseHideEscape() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showOuthouseHideMic = false,
                playerX = 96f,
                playerY = 140f,
                facing = Direction.DOWN,
                cultistVisible = true,
                cultistX = 286f,
                cultistY = 166f,
                cultistAlertTimer = 0f,
                baseHideTimer = 0f,
                isSprinting = false,
                prologue = it.prologue.copy(
                    finHidOuthouseDone = true,
                    nightShiftStage = NightShiftStage.FIN_BASE_RUN_CAMPER
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night6FinaleScript.outhouseExitChaseLines()) {
            showToast("¡Corre al camper y escapa!")
        }
    }

    private fun triggerFinCaught(reason: String, retryMode: String) {
        inputX = 0f
        inputY = 0f
        _uiState.update {
            it.copy(
                showUnderBedMic = false,
                showOuthouseHideMic = false,
                showFinCaughtGameOver = true,
                finCaughtReason = reason,
                finCaughtRetryMode = retryMode,
                isSprinting = false,
                screenShake = 1.0f,
                scareFlashAlpha = 0.9f
            )
        }
    }

    fun retryFromFinCaught() {
        val mode = _uiState.value.finCaughtRetryMode
        audio.playSwitchClick()
        inputX = 0f
        inputY = 0f
        when (mode) {
            "base" -> {
                _uiState.update {
                    it.copy(
                        showFinCaughtGameOver = false,
                        scene = SceneId.PROLOGUE_TOWER_BASE,
                        playerX = 324f,
                        playerY = 192f,
                        facing = Direction.LEFT,
                        cultistVisible = false,
                        isSprinting = false,
                        baseHideTimer = 14f,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_BASE_HIDE_OUTHOUSE)
                    )
                }
                showToast("¡Escóndete en el baño portátil antes de que llegue!")
            }
            "camper" -> {
                _uiState.update {
                    it.copy(
                        showFinCaughtGameOver = false,
                        scene = SceneId.PROLOGUE_TOWER_BASE,
                        playerX = 112f,
                        playerY = 142f,
                        facing = Direction.LEFT,
                        cultistVisible = true,
                        cultistX = 286f,
                        cultistY = 166f,
                        isSprinting = false,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_BASE_RUN_CAMPER)
                    )
                }
                showToast("¡Sube al camper rápido!")
            }
            else -> {
                _uiState.update {
                    it.copy(
                        showFinCaughtGameOver = false,
                        scene = SceneId.TOWER_CABIN,
                        playerX = 240f,
                        playerY = 192f,
                        facing = Direction.UP,
                        cultistVisible = false,
                        isSprinting = false,
                        showUnderBedMic = true,
                        underBedForced = true,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_HIDE_UNDER_BED)
                    )
                }
            }
        }
    }

    fun advanceFinEpilogue1() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showFinEpilogue1 = false,
                showFinEpilogue2 = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_EPILOGUE_2)
            )
        }
    }

    fun advanceFinEpilogue2() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showFinEpilogue2 = false,
                showFinEpilogue3 = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_EPILOGUE_3)
            )
        }
    }

    fun advanceFinEpilogue3() {
        audio.playSwitchClick()
        audio.setEngineMode(false)
        audio.setCalmMusicMode(true)
        audio.setAmbientPaused(false)
        _uiState.update {
            it.copy(
                showFinEpilogue3 = false,
                showFinCreditsDrive = true,
                showFinByCard = false,
                showFinEndBlackMenu = false,
                scene = SceneId.PROLOGUE_DRIVE_DAY,
                driveLaneOffset = 30f,
                driveSpeed = 110f,
                truckActive = false,
                trafficVehicles = emptyList(),
                clockLabel = "AMANECER",
                prologue = it.prologue.copy(
                    finGameCompleted = true,
                    nightShiftStage = NightShiftStage.FIN_DRIVE_CREDITS
                )
            )
        }
        saveCurrentCheckpoint()
    }

    fun onFinCreditsFinished() {
        _uiState.update {
            it.copy(
                showFinCreditsDrive = false,
                showFinByCard = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_BY_CARD)
            )
        }
    }

    fun onFinByCardFinished() {
        audio.setCalmMusicMode(false)
        _uiState.update {
            it.copy(
                showFinByCard = false,
                showFinEndBlackMenu = true,
                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_THE_END_MENU)
            )
        }
        saveCurrentCheckpoint()
    }

    fun finishDirtyBinoculars() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showDirtyBinoculars = false,
                showFlareSky = true,
                prologue = it.prologue.copy(
                    n3BinocularsCleaned = true,
                    nightShiftStage = NightShiftStage.N3_SEE_FLARE
                )
            )
        }
        saveCurrentCheckpoint()
    }

    fun enterTowerAfterFlare() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showFlareSky = false,
                scene = SceneId.TOWER_CABIN,
                playerX = 240f,
                playerY = 194f,
                facing = Direction.UP,
                clockLabel = "8:39 PM",
                progress = it.progress.copy(lightsOn = false, nightMood = true),
                prologue = it.prologue.copy(
                    n3SawFlare = true,
                    doorClosed = false,
                    nightShiftStage = NightShiftStage.N3_ENTER_FOR_RADIO
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Night3HikerScript.flareSpottedLines()) {
            showToast("Ve al escritorio de la radio CB")
        }
    }

    fun closeBinocularsShadows() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showBinocularsShadows = false,
                prologue = it.prologue.copy(
                    wakeSawShadows = true,
                    nightShiftStage = NightShiftStage.WAKE_BACK_TO_BED
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Day2Script.afterShadowsLines())
    }

    fun finishNoche2Card() {
        val s = _uiState.value
        if (!s.showNoche2Card) return
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showNoche2Card = false,
                scene = SceneId.PROLOGUE_TOWER_STAIRS,
                playerX = 242f,
                playerY = 74f,
                facing = Direction.DOWN,
                flashlightOn = false,
                holdingCoffeeMug = true,
                lyingInBed = false,
                sleepyEffect = false,
                holdingFirewood = false,
                clockLabel = "07:45",
                progress = it.progress.copy(lightsOn = false, nightMood = false, stoveLit = false),
                prologue = it.prologue.copy(
                    isDay2 = true,
                    coffeeSips = 0,
                    day2PhotoTaken = false,
                    day2MugPlaced = false,
                    woodPlaced = false,
                    gasPoured = false,
                    stoveDoorClosed = false,
                    nightShiftStage = NightShiftStage.DAY2_COFFEE_SIP
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Day2Script.day2MorningThoughtLines()) {
            showToast("Acción: darle un sorbo al café")
        }
    }

    fun onCameraPhotoTaken() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showCameraViewfinder = false,
                prologue = it.prologue.copy(
                    day2PhotoTaken = true,
                    nightShiftStage = NightShiftStage.DAY2_FINISH_COFFEE
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Day2Script.day2AfterPhotoLines()) {
            showToast("Acción: acabarte el café")
        }
    }

    fun closeCameraViewfinder() {
        audio.playSwitchClick()
        _uiState.update { it.copy(showCameraViewfinder = false) }
    }

    fun onSmokeSpottedNorth() {
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                showBinocularsSmoke = false,
                prologue = it.prologue.copy(
                    day2SmokeSpotted = true,
                    nightShiftStage = NightShiftStage.DAY2_SMOKE_SPOTTED
                )
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(Day2Script.day2SmokeSpottedLines()) {
            showToast("Regresa a la torre y habla con Connor por radio")
        }
    }

    fun finish837Card() {
        if (!_uiState.value.show837Card) return
        _uiState.update {
            it.copy(
                show837Card = false,
                prologue = it.prologue.copy(
                    saw837Card = true,
                    nightShiftStage = NightShiftStage.GC_NIGHT_CAMP
                )
            )
        }
        transitionToScene(SceneId.CAMPSITE_NIGHT, 46f, 158f, Direction.RIGHT, "8:37 PM") {
            _uiState.update { it.copy(flashlightOn = true) }
            saveCurrentCheckpoint()
            enqueueDialogue(GoldCreekScript.nightTrailArrivalLines())
        }
    }

    fun closeKaylaPhone() {
        audio.playSwitchClick()
        val s = _uiState.value
        val shouldAdvanceGoldCreek = s.prologue.nightShiftStage == NightShiftStage.GC_KAYLA_CHAT ||
            (!s.prologue.kaylaChatDone && s.scene == SceneId.CAMPSITE_NIGHT)
        _uiState.update {
            it.copy(
                showKaylaPhone = false,
                prologue = if (shouldAdvanceGoldCreek) {
                    it.prologue.copy(
                        kaylaChatDone = true,
                        nightShiftStage = NightShiftStage.GC_CLOSED_PATH
                    )
                } else {
                    it.prologue
                }
            )
        }
        if (shouldAdvanceGoldCreek) {
            saveCurrentCheckpoint()
            showToast("Revisa el camino cerrado cerca de la fogata")
        }
    }

    fun finishEnding907ToReturn() {
        val s = _uiState.value
        if (!s.showEnding907) return
        _uiState.update {
            val up = it.prologue.copy(
                after907Return = true,
                nightShiftStage = NightShiftStage.GC_RETURN_CROSSROADS
            )
            it.copy(
                showEnding907 = false,
                flashlightOn = true,
                prologue = up,
                inventory = buildInventory(true, it.progress, up, it.droppedItems, it.equippedItemId)
            )
        }
        transitionToScene(SceneId.GOLD_CREEK_TRAIL, 412f, 158f, Direction.LEFT, "9:07 PM") {
            _uiState.update { it.copy(flashlightOn = true) }
            saveCurrentCheckpoint()
            showToast("Camina de regreso al cruce de Torre 11")
        }
    }

    fun selectItem(itemId: String) {
        if (itemId == "firewood") return
        val s = _uiState.value
        if (s.droppedItems.any { it.itemId == itemId }) return
        val nextEquipped = if (s.equippedItemId == itemId) null else itemId
        audio.playSwitchClick()
        triggerHaptic(14L)
        _uiState.update {
            it.copy(
                equippedItemId = nextEquipped,
                inventory = buildInventory(it.flashlightOn, it.progress, it.prologue, it.droppedItems, nextEquipped)
            )
        }
        storage.saveItemState(nextEquipped, s.droppedItems)
        val label = s.inventory.firstOrNull { it.id == itemId }?.name ?: itemId
        showToast(if (nextEquipped != null) "$label en mano" else "$label guardado en mochila")
    }

    fun unequipItem() {
        val s = _uiState.value
        if (s.equippedItemId == null) return
        audio.playSwitchClick()
        triggerHaptic(14L)
        _uiState.update {
            it.copy(
                equippedItemId = null,
                inventory = buildInventory(it.flashlightOn, it.progress, it.prologue, it.droppedItems, null)
            )
        }
        storage.saveItemState(null, s.droppedItems)
        showToast("Objeto guardado en la mochila")
    }

    fun setDownHeldObject() {
        val s = _uiState.value
        if (s.holdingSupplyBox) {
            audio.playInteractConfirm()
            if (s.prologue.nightShiftStage == NightShiftStage.N3_PLACE_SUPPLY_BOX) {
                _uiState.update {
                    it.copy(
                        holdingSupplyBox = false,
                        prologue = it.prologue.copy(
                            n3SupplyBoxPlaced = true,
                            nightShiftStage = NightShiftStage.N3_CHECK_WEATHER_REPORT
                        )
                    )
                }
                saveCurrentCheckpoint()
                enqueueDialogue(Night3FinaleScript.needReportLines()) {
                    showToast("Mide aire (23 kn), temp (58°F) y llena el reporte en la PC")
                }
            } else {
                _uiState.update { it.copy(holdingSupplyBox = false) }
                showToast("Dejaste la caja de suministros en el suelo")
            }
            return
        }
        if (s.holdingFirewood) {
            audio.playInteractConfirm()
            _uiState.update { st ->
                val pr = st.prologue
                val resetPr = when {
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_EXIT_SHED && !pr.n3SilasWoodPlaced ->
                        pr.copy(n3SilasHasWood = false, nightShiftStage = NightShiftStage.N3_SILAS_NEED_WOOD)
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE && !pr.n3SilasWoodPlaced ->
                        pr.copy(n3SilasHasWood = false)
                    pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE && !pr.n2WoodPlaced ->
                        pr.copy(n2HasFirewood = false, nightShiftStage = NightShiftStage.N2_NEED_FIREWOOD)
                    pr.nightShiftStage == NightShiftStage.LIGHT_STOVE && !pr.woodPlaced ->
                        pr.copy(hasFirewood = false, nightShiftStage = NightShiftStage.NEED_FIREWOOD)
                    else -> pr
                }
                st.copy(
                    holdingFirewood = false,
                    prologue = resetPr
                )
            }
            storage.saveHoldingFirewood(false)
            saveCurrentCheckpoint()
            showToast("Soltaste la leña. Si necesitas más, ve al cobertizo")
            return
        }
        val eq = s.equippedItemId
        if (eq != null) {
            dropItem(eq)
        }
    }

    fun enterUnderBedFreeRoam() {
        audio.playSwitchClick()
        inputX = 0f
        inputY = 0f
        _uiState.update {
            it.copy(
                showUnderBedMic = true,
                underBedForced = false,
                isSprinting = false
            )
        }
    }

    fun exitUnderBedFreeRoam() {
        audio.playSwitchClick()
        _uiState.update {
            it.copy(
                showUnderBedMic = false,
                underBedForced = true
            )
        }
    }

    fun dropItem(itemId: String) {
        if (itemId == "firewood") return
        val s = _uiState.value
        val item = s.inventory.firstOrNull { it.id == itemId } ?: return
        if (!item.droppable) {
            showToast("No puedes soltar este objeto")
            return
        }
        val dx = when (s.facing) {
            Direction.LEFT -> -16f
            Direction.RIGHT -> 16f
            else -> 0f
        }
        val dy = when (s.facing) {
            Direction.UP -> -12f
            Direction.DOWN -> 12f
            else -> 0f
        }
        val floor = floorForScene(s.scene)
        val dropX = (s.playerX + dx).coerceIn(floor.x + 12f, floor.right - 12f)
        val dropY = (s.playerY + dy).coerceIn(floor.y + 12f, floor.bottom - 12f)
        val updatedDrops = s.droppedItems.filterNot { it.itemId == itemId } +
            DroppedItem(itemId = itemId, name = item.name, scene = s.scene, x = dropX, y = dropY)
        val nextEquipped = if (s.equippedItemId == itemId) null else s.equippedItemId
        val nextFlashlightOn = if (itemId == "flashlight") false else s.flashlightOn
        audio.playInteractConfirm()
        triggerHaptic(18L)
        _uiState.update {
            it.copy(
                droppedItems = updatedDrops,
                equippedItemId = nextEquipped,
                flashlightOn = nextFlashlightOn,
                showInventoryPanel = false,
                inventory = buildInventory(nextFlashlightOn, it.progress, it.prologue, updatedDrops, nextEquipped)
            )
        }
        storage.saveItemState(nextEquipped, updatedDrops)
        showToast("Dejaste ${item.name} en el suelo")
    }

    fun useEquippedItem(overrideItemId: String? = null) {
        val s = _uiState.value
        val id = overrideItemId ?: s.equippedItemId ?: return
        if (s.screen != AppScreen.PLAYING) return
        if (overrideItemId != null) {
            _uiState.update { it.copy(showInventoryPanel = false) }
        }
        when (id) {
            "bear_spray" -> {
                audio.playRadioSquelch()
                triggerHaptic(32L)
                _uiState.update { it.copy(sprayMistTimer = 0.7f) }
                showAmbientCue("[Pssshhh — Aerosol contra osos]")
                showToast("¡Rociaste aerosol contra osos!")
            }
            "flashlight" -> toggleFlashlight()
            "binoculars" -> {
                audio.playInteractConfirm()
                when {
                    s.prologue.nightShiftStage == NightShiftStage.WAKE_BINOCULARS_SHADOWS ->
                        _uiState.update { it.copy(showBinocularsShadows = true) }
                    s.prologue.nightShiftStage == NightShiftStage.DAY2_LOOK_SMOKE ->
                        _uiState.update { it.copy(showBinocularsSmoke = true) }
                    else -> _uiState.update { it.copy(showBinocularsSky = true) }
                }
            }
            "wind_meter" -> {
                if (!s.prologue.hasWindMeter) {
                    showToast("Primero debes agarrar el medidor de aire")
                    return
                }
                audio.playInteractConfirm()
                _uiState.update { it.copy(showWindMeter = true) }
            }
            "compass" -> {
                audio.playInteractConfirm()
                val dirLabel = when (s.facing) {
                    Direction.UP -> "Norte (N)"
                    Direction.DOWN -> "Sur (S)"
                    Direction.LEFT -> "Oeste (O)"
                    Direction.RIGHT -> "Este (E)"
                }
                showToast("Brújula: mirando al $dirLabel")
            }
            "phone" -> {
                audio.playPhoneChime()
                _uiState.update { it.copy(showKaylaPhone = true) }
            }
            "matches" -> {
                audio.playSwitchClick()
                showToast("Úsalos junto a la estufa para prender el fuego")
            }
            "gas_can" -> {
                audio.playInteractConfirm()
                showToast("Úsalo en la estufa después de poner la leña")
            }
            "firewood" -> {
                audio.playInteractConfirm()
                showToast("Lleva la leña a la estufa de Torre 11")
            }
            "camp_pot" -> {
                audio.playInteractConfirm()
                if (s.prologue.campPotFilled) {
                    showToast("Olla llena — úsala en la fogata para apagarla")
                } else {
                    showToast("Acércate a la orilla para llenarla de agua")
                }
            }
            "radio" -> {
                audio.playRadioSquelch()
                showToast("Acércate al escritorio de radio en Torre 11")
            }
            else -> showToast("Equípalo y úsalo en su lugar correspondiente")
        }
    }

    fun exitRainbowComputer() {
        val s = _uiState.value
        audio.playSwitchClick()
        _uiState.update { it.copy(showRainbowComputer = false, passwordError = null) }
        val pr = s.prologue
        when {
            pr.n5ConsoleUpdated && !pr.n5PowerRestored && pr.nightShiftStage == NightShiftStage.N5_PC_CONSOLE_UPDATE -> {
                audio.playSwitchClick()
                audio.playScareStinger()
                _uiState.update {
                    it.copy(
                        sittingAtDesk = false,
                        flashlightOn = true,
                        clockLabel = "9:24 PM",
                        screenShake = 0.55f,
                        progress = it.progress.copy(lightsOn = false),
                        prologue = it.prologue.copy(
                            n5PowerOutageActive = true,
                            nightShiftStage = NightShiftStage.N5_GENERATOR_OUTAGE
                        )
                    )
                }
                saveCurrentCheckpoint()
                enqueueDialogue(Night5UpdateScript.powerOutageLines()) {
                    showToast("Baja y recarga el Generador P 2500")
                }
            }
            pr.rainbowUnlocked && !pr.connorCallDone -> {
                _uiState.update {
                    it.copy(
                        sittingAtDesk = true,
                        prologue = it.prologue.copy(towerArrivalStage = TowerArrivalStage.CONNOR_CALL)
                    )
                }
                triggerConnorRadioCall()
            }
            pr.reportFormSubmitted && !pr.goodnightDone -> {
                _uiState.update {
                    it.copy(
                        sittingAtDesk = true,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.CONNOR_GOODNIGHT)
                    )
                }
                audio.playRadioSquelch()
                enqueueDialogue(NightShiftScript.connorGoodnightAlertLines()) {
                    showChoice(NightShiftScript.GOODNIGHT_CHOICE_1)
                }
            }
            pr.n3ReportSubmitted && !pr.n3LasagnaTaken -> {
                _uiState.update {
                    it.copy(
                        sittingAtDesk = false,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_LASAGNA_FRIDGE)
                    )
                }
                enqueueDialogue(Night3FinaleScript.afterN3ReportLines())
            }
            pr.n3LasagnaReady && !pr.n3LasagnaEaten && pr.nightShiftStage == NightShiftStage.N3_TAKE_LASAGNA -> {
                _uiState.update { it.copy(sittingAtDesk = false) }
                enqueueDialogue(Night3FinaleScript.lasagnaReadyLines())
            }
            pr.n2ReportSubmitted && !pr.n2CasserolePrepped -> {
                _uiState.update {
                    it.copy(
                        sittingAtDesk = false,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N2_COOK_FRIDGE)
                    )
                }
                enqueueDialogue(Night2FinaleScript.afterN2ReportLines())
            }
            pr.nightShiftStage == NightShiftStage.N3_CHECK_MAP && pr.n3MapCheckedForHiker -> {
                _uiState.update {
                    it.copy(
                        sittingAtDesk = false,
                        hikerMapRadioStep = 0,
                        hikerMapRadioTimer = 0f,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_HIKER_FINAL_CALL)
                    )
                }
                saveCurrentCheckpoint()
                showToast("Regresa a la radio para guiar al excursionista")
            }
            pr.n2CasseroleInOven && pr.n2WatchedTraining && pr.n2OpenedFlashDrive && !pr.n2ConnorGoodnightDone -> {
                _uiState.update {
                    it.copy(
                        sittingAtDesk = true,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N2_CONNOR_FINAL_CALL)
                    )
                }
                audio.playRadioSquelch()
                enqueueDialogue(Night2FinaleScript.connorBedtimeStartLines()) {
                    showChoice(Night2FinaleScript.N2_CONNOR_CHOICE_1)
                }
            }
            pr.rainbowUpdated && !pr.rainbowUnlocked -> {
                _uiState.update { it.copy(sittingAtDesk = false) }
                if (!pr.sawRulesPassword) {
                    enqueueDialogue(TowerArrivalScript.passwordHintLines())
                }
            }
            else -> {
                _uiState.update { it.copy(sittingAtDesk = false) }
            }
        }
    }

    private fun triggerConnorRadioCall() {
        audio.playRadioSquelch()
        enqueueDialogue(TowerArrivalScript.connorIncomingAlert()) {
            showChoice(TowerArrivalScript.CONNOR_CHOICE_1)
        }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(_uiState.value.settings)
        storage.saveSettings(next)
        audio.setSpeakerProfile(DeviceSupport.resolveAudioProfile(next.audioProfile, getApplication()))
        audio.updateVolumes(next.masterVolume, next.sfxVolume, next.ambientVolume)
        _uiState.update {
            it.copy(
                settings = next,
                showStoryGuide = if (!next.storyHelpEnabled) false else it.showStoryGuide
            )
        }
    }

    fun toggleFlashlight() {
        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING) return
        if (s.droppedItems.any { it.itemId == "flashlight" }) {
            showToast("Dejaste la linterna en el suelo — recógela primero")
            return
        }
        if (!s.prologue.hasFlashlight && s.scene != SceneId.TOWER_CABIN) {
            showToast("Aún no tienes linterna")
            return
        }
        val next = !s.flashlightOn
        audio.playSwitchClick()
        triggerHaptic(18L)
        _uiState.update {
            it.copy(
                flashlightOn = next,
                inventory = buildInventory(next, it.progress, it.prologue, it.droppedItems, it.equippedItemId)
            )
        }
        showAmbientCue(if (next) "[Clic — Linterna encendida]" else "[Clic — Linterna apagada]")
    }

    fun toggleStealth() {
        if (_uiState.value.screen != AppScreen.PLAYING) return
        val next = !_uiState.value.isStealth
        triggerHaptic(14L)
        _uiState.update { it.copy(isStealth = next) }
        showToast(if (next) "Modo sigilo activado" else "Paso normal")
    }

    fun setSprinting(active: Boolean) {
        if (_uiState.value.screen != AppScreen.PLAYING) return
        if (_uiState.value.isSprinting == active) return
        _uiState.update {
            it.copy(
                isSprinting = active,
                isStealth = if (active) false else it.isStealth
            )
        }
    }

    fun onChoiceSelected(optionId: String) {
        val choice = _uiState.value.activeChoice ?: return
        audio.playInteractConfirm()
        triggerHaptic(18L)
        _uiState.update { it.copy(activeChoice = null) }

        when (choice.id) {
            "gc_smoke_yes" -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Si, lo veo")) +
                        GoldCreekScript.connorLaceyTrailLines()
                ) {
                    showChoice(GoldCreekScript.WHITE_SMOKE_CHOICE_2)
                }
            }
            "gc_smoke_check" -> {
                val reply = GoldCreekScript.WHITE_SMOKE_CHOICE_2.options.firstOrNull { it.id == optionId }?.label
                    ?: "De acuerdo, me dirijo al norte, te informaré al respecto"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        GoldCreekScript.connorBearSprayWarningLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            prologue = it.prologue.copy(
                                gcConnorDone = true,
                                nightShiftStage = NightShiftStage.GC_TAKE_BEAR_SPRAY
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Toma el aerosol contra osos antes de salir")
                }
            }
            "gc_closed_path" -> {
                val reply = GoldCreekScript.CLOSED_PATH_CHOICE.options.firstOrNull { it.id == optionId }?.label
                    ?: "¿Quién anda ahí?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        GoldCreekScript.closedPathSilenceLines()
                ) {
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                closedPathChecked = true,
                                nightShiftStage = NightShiftStage.GC_GET_POT
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Toma la olla junto a la fogata")
                }
            }
            "final_c1" -> {
                enqueueDialogue(GoldCreekScript.connorFinalAfterC1()) {
                    showChoice(GoldCreekScript.FINAL_CHOICE_2)
                }
            }
            "final_c2" -> {
                val reply = GoldCreekScript.FINAL_CHOICE_2.options.firstOrNull { it.id == optionId }?.label
                    ?: "¿a qué te refieres?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        GoldCreekScript.connorFinalAfterC2()
                ) {
                    showChoice(GoldCreekScript.FINAL_CHOICE_3)
                }
            }
            "final_c3" -> {
                enqueueDialogue(GoldCreekScript.connorFinalAfterC3(mentionedScream = optionId == "scream")) {
                    showChoice(GoldCreekScript.FINAL_CHOICE_4)
                }
            }
            "final_c4" -> {
                val reply = GoldCreekScript.FINAL_CHOICE_4.options.firstOrNull { it.id == optionId }?.label
                    ?: "¿Se han perdido niños en esa zona?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        GoldCreekScript.connorFinalAfterC4()
                ) {
                    showChoice(GoldCreekScript.FINAL_CHOICE_5)
                }
            }
            "final_c5" -> {
                val reply = GoldCreekScript.FINAL_CHOICE_5.options.firstOrNull { it.id == optionId }?.label
                    ?: "¿Que tiene que ver eso con los campistas?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        GoldCreekScript.connorFinalAfterC5()
                ) {
                    showChoice(GoldCreekScript.FINAL_CHOICE_6)
                }
            }
            "final_c6" -> {
                val reply = GoldCreekScript.FINAL_CHOICE_6.options.firstOrNull { it.id == optionId }?.label
                    ?: "Eso es inquietante"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        GoldCreekScript.connorFinalAfterC6()
                ) {
                    showChoice(GoldCreekScript.FINAL_CHOICE_7)
                }
            }
            "final_c7" -> {
                val reply = GoldCreekScript.FINAL_CHOICE_7.options.firstOrNull { it.id == optionId }?.label
                    ?: "Concuerdo"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        GoldCreekScript.connorFinalAfterC7()
                ) {
                    showChoice(GoldCreekScript.FINAL_CHOICE_8)
                }
            }
            "final_c8" -> {
                enqueueDialogue(
                    listOf(
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "Tu también, cambio y fuera.",
                            mood = PortraitMood.CALM,
                            soundCue = "[Fin de transmisión]"
                        )
                    ) + Night2FinaleScript.startNeedFirewoodLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.DOWN,
                            clockLabel = "9:25 PM",
                            prologue = it.prologue.copy(
                                finalDebriefDone = true,
                                nightShiftStage = NightShiftStage.N2_NEED_FIREWOOD
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Baja al cobertizo por más leña para la chimenea")
                }
            }
            "n2_connor_1" -> {
                val reply = Night2FinaleScript.N2_CONNOR_CHOICE_1.options.firstOrNull { it.id == optionId }?.label ?: "¿Connor?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night2FinaleScript.connorBedtimeAfterC1()
                ) {
                    showChoice(Night2FinaleScript.N2_CONNOR_CHOICE_2)
                }
            }
            "n2_connor_2" -> {
                val reply = Night2FinaleScript.N2_CONNOR_CHOICE_2.options.firstOrNull { it.id == optionId }?.label ?: "Buen trabajo"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night2FinaleScript.connorBedtimeAfterC2()
                ) {
                    showChoice(Night2FinaleScript.N2_CONNOR_CHOICE_3)
                }
            }
            "n2_connor_3" -> {
                val reply = Night2FinaleScript.N2_CONNOR_CHOICE_3.options.firstOrNull { it.id == optionId }?.label ?: "Gracias, Connor"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night2FinaleScript.connorBedtimeAfterC3()
                ) {
                    showChoice(Night2FinaleScript.N2_CONNOR_CHOICE_4)
                }
            }
            "n2_connor_4" -> {
                val reply = Night2FinaleScript.N2_CONNOR_CHOICE_4.options.firstOrNull { it.id == optionId }?.label ?: "Cambio y fuera"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night2FinaleScript.afterConnorBedtimeLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.DOWN,
                            prologue = it.prologue.copy(
                                n2ConnorGoodnightDone = true,
                                nightShiftStage = NightShiftStage.N2_TAKE_FROM_OVEN
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Saca la cacerola del horno de la estufa")
                }
            }
            "n3_connor_1" -> {
                val reply = Night3Script.N3_CHOICE_1.options.firstOrNull { it.id == optionId }?.label ?: "Connor, ¿Me copias?"
                audio.playRadioSquelch()
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3Script.radioDoubleStaticLines()
                ) {
                    showChoice(Night3Script.N3_CHOICE_2)
                }
            }
            "n3_connor_2" -> {
                val reply = Night3Script.N3_CHOICE_2.options.firstOrNull { it.id == optionId }?.label ?: "¿Me copias?"
                audio.playRadioSquelch()
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3Script.connorEllipsisLines()
                ) {
                    showChoice(Night3Script.N3_CHOICE_3)
                }
            }
            "n3_connor_3" -> {
                val reply = Night3Script.N3_CHOICE_3.options.firstOrNull { it.id == optionId }?.label ?: "¿Hola?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3Script.connorWhatTimeLines()
                ) {
                    showChoice(Night3Script.N3_CHOICE_4)
                }
            }
            "n3_connor_4" -> {
                val reply = Night3Script.N3_CHOICE_4.options.firstOrNull { it.id == optionId }?.label ?: "Hay algo fuera de mi puerta"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3Script.connorSoundsLikeMarleyLines()
                ) {
                    showChoice(Night3Script.N3_CHOICE_5)
                }
            }
            "n3_connor_5" -> {
                val reply = Night3Script.N3_CHOICE_5.options.firstOrNull { it.id == optionId }?.label ?: "No creo que estos sean chicos jugando"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3Script.connorKidsCreativeLines()
                ) {
                    showChoice(Night3Script.N3_CHOICE_6)
                }
            }
            "n3_connor_6" -> {
                val reply = Night3Script.N3_CHOICE_6.options.firstOrNull { it.id == optionId }?.label ?: "Se siente como algún ritual real"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3Script.connorLockDoorLines()
                ) {
                    showChoice(Night3Script.N3_CHOICE_7)
                }
            }
            "n3_connor_7" -> {
                val reply = Night3Script.N3_CHOICE_7.options.firstOrNull { it.id == optionId }?.label ?: "[Salir]..."
                audio.playRadioSquelch()
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3Script.afterRadioThoughts()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.DOWN,
                            prologue = it.prologue.copy(
                                n3ConnorCallDone = true,
                                nightShiftStage = NightShiftStage.N3_GO_TO_SLEEP
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Ve a tu cama para intentar descansar")
                }
            }
            "n3h_1" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_1.options.firstOrNull { it.id == optionId }?.label ?: "Soy Jack, Torre 11"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC1()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_2)
                }
            }
            "n3h_2" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_2.options.firstOrNull { it.id == optionId }?.label ?: "Respira hondo"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC2()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_3)
                }
            }
            "n3h_3" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_3.options.firstOrNull { it.id == optionId }?.label ?: "¿Cuál es tu ubicación actual?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC3()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_4)
                }
            }
            "n3h_4" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_4.options.firstOrNull { it.id == optionId }?.label ?: "¿Puedes describir tus alrededores?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC4()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_5)
                }
            }
            "n3h_5" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_5.options.firstOrNull { it.id == optionId }?.label ?: "¿Que ves?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC5()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_6)
                }
            }
            "n3h_6" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_6.options.firstOrNull { it.id == optionId }?.label
                    ?: "[Salir] déjame ver el mapa y volver a ti"
                val extra = if (optionId != "h6_c") {
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Espera, mejor confirmo en Ironbark Trail Map en la computadora primero.", mood = PortraitMood.CONCERNED))
                } else emptyList()
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) + extra
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.UP,
                            hikerMapRadioStep = 0,
                            hikerMapRadioTimer = 0f,
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_CHECK_MAP)
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Abre la computadora → Ironbark Trail Map")
                }
            }
            "n3h_7" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_7.options.firstOrNull { it.id == optionId }?.label ?: "Toma el camino derecho"
                if (optionId == "h7_c") {
                    enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED))
                    ) {
                        _uiState.update {
                            it.copy(
                                sittingAtDesk = false,
                                playerX = 191f,
                                playerY = 122f,
                                facing = Direction.UP,
                                hikerMapRadioStep = 0,
                                hikerMapRadioTimer = 0f,
                                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_CHECK_MAP)
                            )
                        }
                        showToast("Abre la computadora → Ironbark Trail Map")
                    }
                } else {
                    val choseLeft = optionId == "h7_b"
                    enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                            Night3HikerScript.hikerAfterDirection(choseLeft)
                    ) {
                        showChoice(Night3HikerScript.HIKER_CHOICE_8)
                    }
                }
            }
            "n3h_8" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_8.options.firstOrNull { it.id == optionId }?.label ?: "De nada"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night3HikerScript.hikerAfterC8()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_9)
                }
            }
            "n3h_9" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_9.options.firstOrNull { it.id == optionId }?.label ?: "¿Que?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC9()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_10)
                }
            }
            "n3h_10" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_10.options.firstOrNull { it.id == optionId }?.label ?: "No soy yo"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC10()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_11)
                }
            }
            "n3h_11" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_11.options.firstOrNull { it.id == optionId }?.label ?: "¿Estás seguro?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.hikerAfterC11()
                ) {
                    showChoice(Night3HikerScript.HIKER_CHOICE_12)
                }
            }
            "n3h_12" -> {
                val reply = Night3HikerScript.HIKER_CHOICE_12.options.firstOrNull { it.id == optionId }?.label ?: "Corre"
                audio.playScareStinger()
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3HikerScript.radioDeadSilenceLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.DOWN,
                            prologue = it.prologue.copy(
                                n3HikerDirectionChosen = true,
                                n3HikerEndingReached = true,
                                nightShiftStage = NightShiftStage.N3_BILLY_KNOCK
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    audio.playDoorKnock()
                    enqueueDialogue(Night3BillyScript.knockAtDoorLines()) {
                        showToast("Abre la puerta principal")
                    }
                }
            }
            "n3b_1" -> {
                val reply = Night3BillyScript.BILLY_CHOICE_1.options.firstOrNull { it.id == optionId }?.label
                    ?: "Estaba asistiendo a un senderista perdido"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night3BillyScript.billyAfterC1()
                ) {
                    showChoice(Night3BillyScript.BILLY_CHOICE_2)
                }
            }
            "n3b_2" -> {
                audio.playInteractConfirm()
                _uiState.update { it.copy(holdingSupplyBox = true) }
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Tomar suministros", mood = PortraitMood.CALM)) +
                        Night3BillyScript.billyAfterTakingBox()
                ) {
                    showChoice(Night3BillyScript.BILLY_CHOICE_3)
                }
            }
            "n3b_3" -> {
                val reply = Night3BillyScript.BILLY_CHOICE_3.options.firstOrNull { it.id == optionId }?.label ?: "..."
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3BillyScript.billyAfterC3()
                ) {
                    showChoice(Night3BillyScript.BILLY_CHOICE_4)
                }
            }
            "n3b_4" -> {
                val reply = Night3BillyScript.BILLY_CHOICE_4.options.firstOrNull { it.id == optionId }?.label
                    ?: "Solo estoy acostumbrandome al nuevo entorno"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3BillyScript.billyAfterC4()
                ) {
                    showChoice(Night3BillyScript.BILLY_CHOICE_5)
                }
            }
            "n3b_5" -> {
                val reply = Night3BillyScript.BILLY_CHOICE_5.options.firstOrNull { it.id == optionId }?.label ?: "No"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3BillyScript.billyAfterC5()
                ) {
                    showChoice(Night3BillyScript.BILLY_CHOICE_6)
                }
            }
            "n3b_6" -> {
                val reply = Night3BillyScript.BILLY_CHOICE_6.options.firstOrNull { it.id == optionId }?.label
                    ?: "Gracias por los suministros"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM))
                ) {
                    audio.playFootstep(false)
                    _uiState.update {
                        it.copy(
                            billyAtDoor = false,
                            billyShadowTimer = 0f,
                            prologue = it.prologue.copy(
                                n3BillyVisited = true,
                                nightShiftStage = NightShiftStage.N3_CLOSE_DOOR_AFTER_BILLY
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Cierra la puerta principal")
                }
            }
            "n3s_1" -> {
                val reply = Night3SilasScript.SILAS_CHOICE_1.options.firstOrNull { it.id == optionId }?.label
                    ?: "Acabas de provocarme un ataque cardiaco"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3SilasScript.silasAfterC1()
                ) {
                    showChoice(Night3SilasScript.SILAS_CHOICE_2)
                }
            }
            "n3s_2" -> {
                val reply = Night3SilasScript.SILAS_CHOICE_2.options.firstOrNull { it.id == optionId }?.label
                    ?: "Gusto en conocerte"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night3SilasScript.silasAfterC2()
                ) {
                    showChoice(Night3SilasScript.SILAS_CHOICE_3)
                }
            }
            "n3s_3" -> {
                val reply = Night3SilasScript.SILAS_CHOICE_3.options.firstOrNull { it.id == optionId }?.label
                    ?: "Correcto, confiamos en la información sobre avistamientos de incendios."
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3SilasScript.silasAfterC3()
                ) {
                    showChoice(Night3SilasScript.SILAS_CHOICE_4)
                }
            }
            "n3s_4" -> {
                val reply = Night3SilasScript.SILAS_CHOICE_4.options.firstOrNull { it.id == optionId }?.label
                    ?: "Debo regresar a la torre ahora"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3SilasScript.silasAfterC4()
                ) {
                    audio.playFootstep(false)
                    _uiState.update {
                        it.copy(
                            silasShadowTimer = 0f,
                            silasLeaving = true,
                            silasFadeDarkness = 0.08f,
                            prologue = it.prologue.copy(
                                n3SilasEncounterDone = true,
                                nightShiftStage = NightShiftStage.N3_SILAS_PUT_WOOD_STOVE
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Sube a la torre y pon la leña en la chimenea")
                }
            }
            "n3sr_1" -> {
                val reply = Night3SilasScript.SILAS_RADIO_CHOICE_1.options.firstOrNull { it.id == optionId }?.label
                    ?: "Aquí mismo"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night3SilasScript.connorSilasAfterC1()
                ) {
                    showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_2)
                }
            }
            "n3sr_2" -> {
                val reply = Night3SilasScript.SILAS_RADIO_CHOICE_2.options.firstOrNull { it.id == optionId }?.label
                    ?: "Me encontré con Silas bajando la escalera"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3SilasScript.connorSilasAfterC2()
                ) {
                    showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_3)
                }
            }
            "n3sr_3" -> {
                val reply = Night3SilasScript.SILAS_RADIO_CHOICE_3.options.firstOrNull { it.id == optionId }?.label
                    ?: "El sujeto que se ocupa del mantenimiento de aquella torre de radio"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night3SilasScript.connorSilasAfterC3()
                ) {
                    showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_4)
                }
            }
            "n3sr_4" -> {
                val reply = Night3SilasScript.SILAS_RADIO_CHOICE_4.options.firstOrNull { it.id == optionId }?.label
                    ?: "¿A qué te refieres?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3SilasScript.connorSilasAfterC4()
                ) {
                    showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_5)
                }
            }
            "n3sr_5" -> {
                val reply = Night3SilasScript.SILAS_RADIO_CHOICE_5.options.firstOrNull { it.id == optionId }?.label
                    ?: "No estoy seguro"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        Night3SilasScript.connorSilasAfterC5()
                ) {
                    showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_6)
                }
            }
            "n3sr_6" -> {
                val reply = Night3SilasScript.SILAS_RADIO_CHOICE_6.options.firstOrNull { it.id == optionId }?.label
                    ?: "De acuerdo"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night3SilasScript.connorSilasAfterC6()
                ) {
                    showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_7)
                }
            }
            "n3sr_7" -> {
                val reply = Night3SilasScript.SILAS_RADIO_CHOICE_7.options.firstOrNull { it.id == optionId }?.label
                    ?: "Buenas noches, Connor"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night3SilasScript.connorSilasAfterC7()
                ) {
                    showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_8)
                }
            }
            "n3sr_8" -> {
                val finishStandUp = {
                    audio.playRadioSquelch()
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 128f,
                            facing = Direction.DOWN,
                            clockLabel = "10:56 PM",
                            prologue = it.prologue.copy(
                                n3SilasRadioDone = true,
                                nightShiftStage = NightShiftStage.N5_TURN_OFF_LIGHT_SLEEP
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Night5UpdateScript.needSleepAfterRadioLines()) {
                        showToast("Apaga la luz y ve a dormir")
                    }
                }
                if (optionId == "exit_gn") {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Buenas noches. Cambio y fuera",
                                mood = PortraitMood.CALM
                            )
                        )
                    ) {
                        finishStandUp()
                    }
                } else {
                    finishStandUp()
                }
            }
            "n5c_1" -> {
                val reply = Night5UpdateScript.CONNOR_UPDATE_CHOICE_1.options.firstOrNull { it.id == optionId }?.label
                    ?: "Seguro"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night5UpdateScript.connorUpdateAfterC1()
                ) {
                    showChoice(Night5UpdateScript.CONNOR_UPDATE_CHOICE_2)
                }
            }
            "n5c_2" -> {
                val finishUpdateCall = {
                    audio.playRadioSquelch()
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 128f,
                            facing = Direction.DOWN,
                            clockLabel = "9:20 PM",
                            prologue = it.prologue.copy(
                                n5ConnorUpdateDone = true,
                                nightShiftStage = NightShiftStage.N5_PC_CONSOLE_UPDATE
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Abre la computadora → programa «Console»")
                }
                when (optionId) {
                    "how_update" -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "¿Cómo actualizo el ordenador?", mood = PortraitMood.CALM)) +
                            Night5UpdateScript.connorHowToUpdateLines()
                    ) { finishUpdateCall() }
                    "what_about" -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "¿De que trata?", mood = PortraitMood.CALM)) +
                            Night5UpdateScript.connorWhatAboutLines()
                    ) { finishUpdateCall() }
                    else -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Gracias por hacérmelo saber.", mood = PortraitMood.CALM))
                    ) { finishUpdateCall() }
                }
            }
            "fin_c1" -> {
                val reply = Night6FinaleScript.CONNOR_FIN_CHOICE_1.options.firstOrNull { it.id == optionId }?.label
                    ?: "Aquí mismo, Connor"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CALM)) +
                        Night6FinaleScript.connorRadioAfterC1()
                ) {
                    showChoice(Night6FinaleScript.CONNOR_FIN_CHOICE_2)
                }
            }
            "fin_c2" -> {
                audio.playRadioSquelch()
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Déjame echar un vistazo", mood = PortraitMood.CALM))
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 128f,
                            facing = Direction.DOWN,
                            clockLabel = "2:37 AM",
                            prologue = it.prologue.copy(
                                finConnorRadioDone = true,
                                nightShiftStage = NightShiftStage.FIN_DOOR_CONNOR_FAREWELL
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Sal por la puerta principal")
                }
            }
            "connor_c1" -> {
                val reply = TowerArrivalScript.CONNOR_CHOICE_1.options.firstOrNull { it.id == optionId }?.label ?: "Soy Jack"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        TowerArrivalScript.connorAfterChoice1()
                ) {
                    showChoice(TowerArrivalScript.CONNOR_CHOICE_2)
                }
            }
            "connor_c2" -> {
                val reply = TowerArrivalScript.CONNOR_CHOICE_2.options.firstOrNull { it.id == optionId }?.label ?: "¿Quién?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        TowerArrivalScript.connorAfterChoice2()
                ) {
                    showChoice(TowerArrivalScript.CONNOR_CHOICE_3)
                }
            }
            "connor_c3" -> {
                val reply = TowerArrivalScript.CONNOR_CHOICE_3.options.firstOrNull { it.id == optionId }?.label ?: "Solo buscando un cambio"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        TowerArrivalScript.connorClosingChat(optionId) +
                        NightShiftScript.connorAskFireLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.DOWN,
                            prologue = it.prologue.copy(
                                connorCallDone = true,
                                towerArrivalStage = TowerArrivalStage.DONE_LOCKED,
                                nightShiftStage = NightShiftStage.CONNOR_ASK_FIRE
                            ),
                            progress = it.progress.copy(checkedInConnor = true)
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Revisa la estufa de leña cerca de la entrada")
                }
            }
            "connor_marley" -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "¿Marley?")) +
                        NightShiftScript.connorAfterMarleyChoice()
                ) {
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.NEED_FIREWOOD)
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Sal por la puerta y busca leña en el cobertizo")
                }
            }
            "connor_report_reply" -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No, déjame ponerme con ello")) +
                        NightShiftScript.connorReportOrderLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.CHECK_GEAR_AND_WEATHER)
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Recoge brújula, binoculares, medidor y revisa el termómetro")
                }
            }
            "connor_gn_1" -> {
                val reply = NightShiftScript.GOODNIGHT_CHOICE_1.options.firstOrNull { it.id == optionId }?.label ?: "Aquí mismo"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        NightShiftScript.connorGoodnightMidLines()
                ) {
                    showChoice(NightShiftScript.GOODNIGHT_CHOICE_2)
                }
            }
            "connor_gn_2" -> {
                val reply = NightShiftScript.GOODNIGHT_CHOICE_2.options.firstOrNull { it.id == optionId }?.label
                    ?: "Buenas noches, Connor. Hablamos mañana"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        NightShiftScript.afterGoodnightLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.DOWN,
                            prologue = it.prologue.copy(
                                goodnightDone = true,
                                nightShiftStage = NightShiftStage.FREE_ROAM_SLEEP
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Apaga la luz y duerme en tu cama")
                }
            }
            "day2_connor_1" -> {
                val reply = Day2Script.DAY2_CHOICE_1.options.firstOrNull { it.id == optionId }?.label
                    ?: "Entendido, Connor. ¿Que pasa?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        Day2Script.day2ConnorHijoDeFrutaLines()
                ) {
                    showChoice(Day2Script.DAY2_CHOICE_2)
                }
            }
            "day2_connor_2" -> {
                val reply = Day2Script.DAY2_CHOICE_2.options.firstOrNull { it.id == optionId }?.label
                    ?: "¿Disculpa?"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        Day2Script.day2ConnorSmokeLines()
                ) {
                    _uiState.update {
                        it.copy(
                            sittingAtDesk = false,
                            playerX = 191f,
                            playerY = 122f,
                            facing = Direction.DOWN,
                            prologue = it.prologue.copy(
                                day2ConnorDone = true,
                                nightShiftStage = NightShiftStage.DAY2_LOOK_SMOKE
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Usa los binoculares para ver el humo al norte")
                }
            }
            "billy_scare" -> {
                val reply = BillyOfficeScript.CHOICE_1_SCARE.options.firstOrNull { it.id == optionId }?.label ?: "Me asusté"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply, mood = PortraitMood.CONCERNED)) +
                        BillyOfficeScript.afterScareChoice()
                ) {
                    showChoice(BillyOfficeScript.CHOICE_2_PERMIT)
                }
            }
            "billy_permit" -> {
                val reply = BillyOfficeScript.CHOICE_2_PERMIT.options.firstOrNull { it.id == optionId }?.label ?: "Oh, no soy un campista"
                enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply))) {
                    showChoice(BillyOfficeScript.CHOICE_3_TRANSFER)
                }
            }
            "billy_transfer" -> {
                val reply = BillyOfficeScript.CHOICE_3_TRANSFER.options.firstOrNull { it.id == optionId }?.label
                    ?: "Soy el recién transferido a la torre de vigía"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        BillyOfficeScript.afterTransferChoice()
                ) {
                    // Billy walks over to his computer to verify Jack's transfer!
                    _uiState.update {
                        it.copy(
                            chiefTargetX = 224f,
                            chiefTargetY = 120f,
                            prologue = it.prologue.copy(billyStage = BillyStage.CHECKING_COMPUTER)
                        )
                    }
                    showToast("Billy revisando en la computadora...")
                    viewModelScope.launch {
                        delay(2600L)
                        _uiState.update {
                            it.copy(
                                chiefTargetX = 240f,
                                chiefTargetY = 124f,
                                prologue = it.prologue.copy(billyStage = BillyStage.CHATTING)
                            )
                        }
                        delay(600L)
                        enqueueDialogue(BillyOfficeScript.afterComputerCheck()) {
                            showChoice(BillyOfficeScript.CHOICE_4_TAKE_KEYS)
                        }
                    }
                }
            }
            "billy_take_keys" -> {
                audio.playInteractConfirm()
                _uiState.update { st ->
                    val up = st.prologue.copy(hasTowerKeys = true, billyStage = BillyStage.OPENING_PATH)
                    st.copy(
                        prologue = up,
                        inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                    )
                }
                showToast("Llaves de la Torre 11 obtenidas")
                // Billy walks toward door to open the path!
                _uiState.update { it.copy(chiefTargetX = 240f, chiefTargetY = 176f) }
                enqueueDialogue(BillyOfficeScript.openPathThenOfferFlashlight()) {
                    _uiState.update { it.copy(chiefTargetX = 240f, chiefTargetY = 124f) }
                    showChoice(BillyOfficeScript.CHOICE_5_FLASHLIGHT_REPLY)
                }
            }
            "billy_flash_reply" -> {
                val reply = BillyOfficeScript.CHOICE_5_FLASHLIGHT_REPLY.options.firstOrNull { it.id == optionId }?.label
                    ?: "Gracias Billy"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        BillyOfficeScript.offerFlashlightPrompt()
                ) {
                    showChoice(BillyOfficeScript.CHOICE_6_TAKE_FLASHLIGHT)
                }
            }
            "billy_take_flashlight" -> {
                audio.playSwitchClick()
                _uiState.update { st ->
                    val up = st.prologue.copy(hasFlashlight = true)
                    st.copy(
                        flashlightOn = true,
                        prologue = up,
                        inventory = buildInventory(true, st.progress, up, st.droppedItems, st.equippedItemId)
                    )
                }
                showToast("Linterna obtenida")
                enqueueDialogue(BillyOfficeScript.welcomeAndTower12()) {
                    showChoice(BillyOfficeScript.CHOICE_7_CONNOR_REPLY)
                }
            }
            "billy_connor_reply" -> {
                val reply = BillyOfficeScript.CHOICE_7_CONNOR_REPLY.options.firstOrNull { it.id == optionId }?.label
                    ?: "Gracias Billy"
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reply)) +
                        BillyOfficeScript.northAdvice()
                ) {
                    showChoice(BillyOfficeScript.CHOICE_8_NORTH_WARNING)
                }
            }
            "billy_north_warning" -> {
                enqueueDialogue(BillyOfficeScript.finalDangerExplanation(askedWhy = optionId == "why")) {
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                talkedToChief = true,
                                billyStage = BillyStage.DONE
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Sal de la oficina y toma el sendero este →")
                }
            }
            "barbara_ready" -> {
                if (optionId == "yes") {
                    _uiState.update { it.copy(prologue = it.prologue.copy(dinerStage = DinerStage.ORDERING)) }
                    showChoice(DinerScript.FOOD_CHOICE)
                } else {
                    _uiState.update { it.copy(prologue = it.prologue.copy(dinerStage = DinerStage.WAIT_RETRY_ORDER)) }
                    enqueueDialogue(DinerScript.barbaraNotReady()) {
                        sendBarbaraToCounter()
                        barbaraTimerJob?.cancel()
                        barbaraTimerJob = viewModelScope.launch {
                            delay(3500L)
                            if (_uiState.value.scene == SceneId.PROLOGUE_DINER &&
                                _uiState.value.prologue.dinerStage == DinerStage.WAIT_RETRY_ORDER
                            ) {
                                sendBarbaraToChosenSeat()
                                delay(1400L)
                                enqueueDialogue(DinerScript.barbaraApproaches()) {
                                    showChoice(DinerScript.READY_TO_ORDER_CHOICE)
                                }
                            }
                        }
                    }
                }
            }
            "barbara_food" -> {
                val foodLabel = DinerScript.FOOD_CHOICE.options.firstOrNull { it.id == optionId }?.label
                    ?: "Hamburguesa de queso con papas fritas"
                _uiState.update { it.copy(prologue = it.prologue.copy(foodOrdered = foodLabel)) }
                enqueueDialogue(DinerScript.barbaraAfterFood()) {
                    showChoice(DinerScript.DRINK_CHOICE)
                }
            }
            "barbara_drink" -> {
                val drinkLabel = DinerScript.DRINK_CHOICE.options.firstOrNull { it.id == optionId }?.label
                    ?: "Café"
                _uiState.update { it.copy(prologue = it.prologue.copy(drinkOrdered = drinkLabel)) }
                showChoice(DinerScript.ANYTHING_ELSE_CHOICE)
            }
            "barbara_more" -> {
                enqueueDialogue(DinerScript.barbaraBringSoon()) {
                    showChoice(DinerScript.ACK_ORDER_CHOICE)
                }
            }
            "barbara_ack" -> {
                _uiState.update { it.copy(prologue = it.prologue.copy(dinerStage = DinerStage.WAITING_FOR_BATHROOM_THOUGHT)) }
                sendBarbaraToCounter()
                barbaraTimerJob?.cancel()
                barbaraTimerJob = viewModelScope.launch {
                    delay(1800L)
                    if (_uiState.value.scene == SceneId.PROLOGUE_DINER &&
                        _uiState.value.prologue.dinerStage == DinerStage.WAITING_FOR_BATHROOM_THOUGHT
                    ) {
                        enqueueDialogue(DinerScript.bathroomHabitThought()) {
                            standUpFromBooth()
                            _uiState.update {
                                it.copy(prologue = it.prologue.copy(dinerStage = DinerStage.NEED_BATHROOM, needsBathroom = true))
                            }
                            saveCurrentCheckpoint()
                        }
                    }
                }
            }
            "barbara_bill" -> {
                val pct = optionId.toIntOrNull() ?: 0
                audio.playCashRegister()
                _uiState.update {
                    it.copy(
                        prologue = it.prologue.copy(
                            tipPercent = pct,
                            billPaid = true,
                            dinerStage = DinerStage.DONE_LEAVE
                        )
                    )
                }
                saveCurrentCheckpoint()
                enqueueDialogue(DinerScript.barbaraThanksAfterBill(pct)) {
                    standUpFromBooth()
                    sendBarbaraToCounter()
                }
            }
            "family_reply" -> {
                _uiState.update { it.copy(prologue = it.prologue.copy(dayDriveDone = true, familyTextStage = 2)) }
                enqueueDialogue(PrologueMaps.dayDriveAfterReplyLines(optionId)) {
                    transitionToScene(SceneId.PROLOGUE_DINER, 240f, 194f, Direction.UP, "14:25")
                }
            }
            "food_menu" -> {
                val (dish, lines) = PrologueMaps.foodOrderLines(optionId)
                _uiState.update {
                    it.copy(
                        sittingAtBooth = true,
                        prologue = it.prologue.copy(foodOrdered = dish, foodEaten = false)
                    )
                }
                enqueueDialogue(lines) {
                    _uiState.update { it.copy(prologue = it.prologue.copy(foodEaten = true)) }
                    showChoice(PrologueMaps.TIP_CHOICE)
                }
            }
            "tip_choice" -> {
                val pct = optionId.toIntOrNull() ?: 20
                audio.playCashRegister()
                _uiState.update {
                    it.copy(
                        sittingAtBooth = false,
                        playerX = 244f,
                        playerY = 152f,
                        facing = Direction.DOWN,
                        prologue = it.prologue.copy(tipPercent = pct, billPaid = true, needsBathroom = true)
                    )
                }
                saveCurrentCheckpoint()
                enqueueDialogue(PrologueMaps.tipResultLines(pct))
            }
        }
    }

    fun onActionPressed() {
        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING) return
        if (s.activeChoice != null) return
        if (s.activeDialogue != null) {
            advanceDialogue()
            return
        }

        // Parking & exiting the camper in exterior lots
        if (s.drivingInLot) {
            handleLotParkAndExit()
            return
        }

        // Eating & drinking when seated after Bárbara serves food
        if (s.scene == SceneId.PROLOGUE_DINER && s.sittingAtBooth &&
            s.prologue.dinerStage == DinerStage.EATING_FOOD && s.plateOnTable
        ) {
            handleEatServedMeal()
            return
        }

        // Wake up from bed at 3:26 AM (clears sleepy eyelid effect!)
        if (s.lyingInBed && s.prologue.nightShiftStage == NightShiftStage.WAKE_IN_BED) {
            standUpFromBed326()
            return
        }

        // Wake up from bed at 2:27 AM (Night 3 — horned shadow outside, do NOT turn on light!)
        if (s.lyingInBed && s.prologue.nightShiftStage == NightShiftStage.N3_WAKE_227_IN_BED) {
            standUpFromBed227()
            return
        }

        // Grand Finale: stand up from bed at 2:34 AM after Connor's radio wake-up call
        if (s.lyingInBed && s.prologue.nightShiftStage == NightShiftStage.FIN_STAND_UP_RADIO) {
            audio.playSwitchClick()
            _uiState.update {
                it.copy(
                    lyingInBed = false,
                    sleepyEffect = false,
                    playerX = 162f,
                    playerY = 112f,
                    facing = Direction.RIGHT,
                    prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_CONNOR_RADIO_CALL)
                )
            }
            saveCurrentCheckpoint()
            showToast("Ve a la radio CB (funciona sin luz)")
            return
        }

        // Set Billy's supply box down gently on the cabin floor -> start Night 3 weather report
        if (s.scene == SceneId.TOWER_CABIN &&
            s.holdingSupplyBox &&
            s.prologue.nightShiftStage == NightShiftStage.N3_PLACE_SUPPLY_BOX
        ) {
            audio.playInteractConfirm()
            _uiState.update {
                it.copy(
                    holdingSupplyBox = false,
                    prologue = it.prologue.copy(
                        n3SupplyBoxPlaced = true,
                        nightShiftStage = NightShiftStage.N3_CHECK_WEATHER_REPORT
                    )
                )
            }
            saveCurrentCheckpoint()
            enqueueDialogue(Night3FinaleScript.needReportLines()) {
                showToast("Mide aire (23 kn), temp (58°F) y llena el reporte en la PC")
            }
            return
        }

        // Day 2 morning balcony actions (no tiny hotspot required!)
        if (s.scene == SceneId.PROLOGUE_TOWER_STAIRS) {
            when (s.prologue.nightShiftStage) {
                NightShiftStage.DAY2_COFFEE_SIP -> {
                    audio.playInteractConfirm()
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                coffeeSips = 1,
                                nightShiftStage = NightShiftStage.DAY2_TAKE_PHOTO
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Day2Script.day2SipCoffeeLines()) {
                        showToast("Acción: tomar foto al paisaje")
                    }
                    return
                }
                NightShiftStage.DAY2_TAKE_PHOTO -> {
                    audio.playSwitchClick()
                    _uiState.update { it.copy(showCameraViewfinder = true) }
                    return
                }
                NightShiftStage.DAY2_FINISH_COFFEE -> {
                    audio.playInteractConfirm()
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                coffeeSips = 2,
                                nightShiftStage = NightShiftStage.DAY2_ENTER_CABIN
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Day2Script.day2FinishCoffeeLines()) {
                        showToast("Entra a la torre por la puerta de arriba")
                    }
                    return
                }
                else -> Unit
            }
        }

        val target = s.nearbyInteractable ?: run {
            showEmotion(Emotion.SILENCE, 1000L)
            return
        }
        triggerHaptic(22L)
        handleInteract(target.id)
    }

    private fun handleLotParkAndExit() {
        val s = _uiState.value
        val camperBox = PixelRect(s.camperLotX - 24f, s.camperLotY - 12f, 48f, 24f)
        when (s.scene) {
            SceneId.PROLOGUE_DINER_EXTERIOR -> {
                if (PrologueMaps.DINER_EXT_PARKING_BAY.intersects(camperBox)) {
                    audio.playSwitchClick()
                    audio.setEngineMode(false)
                    triggerHaptic(25L)
                    _uiState.update {
                        it.copy(
                            drivingInLot = false,
                            camperLotX = PrologueMaps.DINER_EXT_PARKING_BAY.centerX,
                            camperLotY = PrologueMaps.DINER_EXT_PARKING_BAY.centerY,
                            playerX = PrologueMaps.DINER_EXT_PARKING_BAY.centerX,
                            playerY = PrologueMaps.DINER_EXT_PARKING_BAY.y - 6f,
                            facing = Direction.UP,
                            prologue = it.prologue.copy(parkedAtDiner = true)
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Camper estacionada — Entra a la cafetería")
                } else {
                    showToast("Estaciona dentro del cuadro amarillo")
                }
            }
            SceneId.PROLOGUE_RANGER_OUTSIDE -> {
                if (PrologueMaps.RANGER_PARKING_BAY.intersects(camperBox)) {
                    audio.playSwitchClick()
                    audio.setEngineMode(false)
                    triggerHaptic(25L)
                    _uiState.update {
                        it.copy(
                            drivingInLot = false,
                            carryingSuitcase = true,
                            camperLotX = 95f,
                            camperLotY = 182f,
                            playerX = 148f,
                            playerY = 154f,
                            facing = Direction.UP,
                            prologue = it.prologue.copy(parkedAtRanger = true)
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Bajé con mi maleta. Antes de entrar a la oficina, voy a revisar el tablero de madera con avisos."
                            )
                        )
                    )
                } else {
                    showToast("Estaciona la camper en el espacio amarillo de grava")
                }
            }
            else -> Unit
        }
    }

    private fun handleInteract(id: InteractableId) {
        val s = _uiState.value
        if (id == InteractableId.DROPPED_ITEM) {
            val dropped = s.nearbyDroppedItem ?: return
            val remaining = s.droppedItems.filterNot { it.itemId == dropped.itemId }
            val nextEquipped = if (dropped.itemId == "bear_spray") "bear_spray" else s.equippedItemId
            audio.playInteractConfirm()
            triggerHaptic(16L)
            _uiState.update {
                it.copy(
                    droppedItems = remaining,
                    nearbyDroppedItem = null,
                    equippedItemId = nextEquipped,
                    inventory = buildInventory(it.flashlightOn, it.progress, it.prologue, remaining, nextEquipped)
                )
            }
            storage.saveItemState(nextEquipped, remaining)
            showToast("Recogiste ${dropped.name}")
            return
        }
        when (s.scene) {
            SceneId.TOWER_CABIN -> handleCabinInteract(id)
            SceneId.PROLOGUE_DINER_EXTERIOR -> handleDinerExteriorInteract(id)
            SceneId.PROLOGUE_DINER -> handleDinerInteract(id)
            SceneId.PROLOGUE_BATHROOM -> handleBathroomInteract(id)
            SceneId.PROLOGUE_RANGER_OUTSIDE -> handleRangerOutsideInteract(id)
            SceneId.PROLOGUE_RANGER_OFFICE -> handleRangerOfficeInteract(id)
            SceneId.PROLOGUE_TRAIL_BRIDGE -> handleTrailBridgeInteract(id)
            SceneId.PROLOGUE_TRAIL_CROSSROADS -> handleTrailCrossroadsInteract(id)
            SceneId.PROLOGUE_TOWER_BASE -> handleTowerBaseInteract(id)
            SceneId.PROLOGUE_SHED -> handleShedInteract(id)
            SceneId.PROLOGUE_TOWER_STAIRS -> handleTowerStairsInteract(id)
            SceneId.GOLD_CREEK_TRAIL -> handleGoldCreekTrailInteract(id)
            SceneId.CAMPSITE_NIGHT -> handleCampsiteInteract(id)
            else -> Unit
        }
    }

    private fun handleDinerExteriorInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.DINER_EXT_DOOR -> {
                if (pr.billPaid) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya comí y pagué. Mejor subo a la camper.")))
                } else {
                    audio.playSwitchClick()
                    transitionToScene(SceneId.PROLOGUE_DINER, 240f, 194f, Direction.UP, "14:28") {
                        if (pr.dinerStage == DinerStage.ENTER_GREETING) {
                            enqueueDialogue(DinerScript.enterDinerGreeting()) {
                                _uiState.update { it.copy(prologue = it.prologue.copy(dinerStage = DinerStage.CHOOSE_SEAT)) }
                                saveCurrentCheckpoint()
                            }
                        }
                    }
                }
            }
            InteractableId.DINER_EXT_CAMPER -> {
                if (!pr.billPaid) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Tengo mucha hambre. Primero entro a comer a la cafetería.")))
                } else {
                    audio.playSwitchClick()
                    transitionToScene(SceneId.PROLOGUE_DRIVE_NIGHT, 240f, 160f, Direction.UP, "19:52") {
                        startNightDriveSequence()
                    }
                }
            }
            else -> Unit
        }
    }

    private fun handleDinerInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.DINER_CUSTOMER_1,
            InteractableId.DINER_CUSTOMER_MID,
            InteractableId.DINER_CUSTOMER_2,
            InteractableId.DINER_CUSTOMER_3 -> {
                customerChatSeed++
                audio.playInteractConfirm()
                enqueueDialogue(DinerScript.customerDialogue(id, customerChatSeed))
            }
            InteractableId.DINER_BOOTH_LEFT,
            InteractableId.DINER_BOOTH,
            InteractableId.DINER_BOOTH_BOTTOM -> {
                when (pr.dinerStage) {
                    DinerStage.ENTER_GREETING, DinerStage.CHOOSE_SEAT -> {
                        audio.playInteractConfirm()
                        _uiState.update {
                            it.copy(
                                sittingAtBooth = true,
                                prologue = it.prologue.copy(
                                    chosenSeatId = id,
                                    dinerStage = DinerStage.WAITING_BARBARA_FIRST
                                )
                            )
                        }
                        showToast("Esperando a Bárbara...")
                        sendBarbaraToChosenSeat()
                        barbaraTimerJob?.cancel()
                        barbaraTimerJob = viewModelScope.launch {
                            delay(1700L)
                            if (_uiState.value.scene == SceneId.PROLOGUE_DINER &&
                                _uiState.value.prologue.dinerStage == DinerStage.WAITING_BARBARA_FIRST
                            ) {
                                enqueueDialogue(DinerScript.barbaraApproaches()) {
                                    showChoice(DinerScript.READY_TO_ORDER_CHOICE)
                                }
                            }
                        }
                    }
                    DinerStage.WAITING_FOR_FOOD -> {
                        audio.playInteractConfirm()
                        val seatId = pr.chosenSeatId ?: id
                        _uiState.update {
                            it.copy(
                                sittingAtBooth = true,
                                prologue = it.prologue.copy(chosenSeatId = seatId)
                            )
                        }
                        showToast("Esperando tu comida...")
                        sendBarbaraToChosenSeat()
                        barbaraTimerJob?.cancel()
                        barbaraTimerJob = viewModelScope.launch {
                            delay(1900L)
                            val st = _uiState.value
                            if (st.scene == SceneId.PROLOGUE_DINER && st.prologue.dinerStage == DinerStage.WAITING_FOR_FOOD) {
                                _uiState.update {
                                    it.copy(
                                        plateOnTable = true,
                                        prologue = it.prologue.copy(dinerStage = DinerStage.EATING_FOOD)
                                    )
                                }
                                val food = st.prologue.foodOrdered ?: "tu comida"
                                val drink = st.prologue.drinkOrdered ?: "tu bebida"
                                enqueueDialogue(DinerScript.barbaraDeliversFood(food, drink)) {
                                    sendBarbaraToCounter()
                                    showToast("Presiona ACCIÓN para comer y beber")
                                }
                            }
                        }
                    }
                    DinerStage.EATING_FOOD -> handleEatServedMeal()
                    DinerStage.NEED_BATHROOM -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero voy al baño antes de que llegue mi comida."))
                    )
                    DinerStage.DONE_LEAVE -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya pagué la cuenta. Hora de salir a la camper."))
                    )
                    else -> Unit
                }
            }
            InteractableId.DINER_COUNTER -> {
                val line = when (pr.dinerStage) {
                    DinerStage.CHOOSE_SEAT -> "¡Elige cualquier mesa libre y en un momento voy a atenderte!"
                    DinerStage.NEED_BATHROOM -> "El baño está allí al fondo a la derecha. Tu orden ya se está preparando."
                    DinerStage.DONE_LEAVE -> "¡Gracias por venir, buen viaje hacia Ironbark!"
                    else -> "Siéntate tranquilo en tu mesa, enseguida me acerco."
                }
                enqueueDialogue(listOf(DialogueLine(Speaker.WAITRESS, "Bárbara", line)))
            }
            InteractableId.DINER_BATHROOM_DOOR -> {
                if (pr.dinerStage == DinerStage.NEED_BATHROOM || pr.dinerStage == DinerStage.WAITING_FOR_FOOD && !pr.handsDried) {
                    audio.playSwitchClick()
                    transitionToScene(SceneId.PROLOGUE_BATHROOM, 240f, 184f, Direction.UP, "14:46")
                } else {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Primero voy a sentarme y pedir algo de comer."
                            )
                        )
                    )
                }
            }
            InteractableId.DINER_EXIT_DOOR -> {
                if (!pr.billPaid) {
                    val reason = when (pr.dinerStage) {
                        DinerStage.NEED_BATHROOM -> "Primero debo pasar al baño."
                        DinerStage.EATING_FOOD -> "Primero termino de comer."
                        DinerStage.PAYING_BILL -> "No puedo irme sin pagar la cuenta."
                        else -> "Aún no termino en la cafetería."
                    }
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", reason)))
                } else {
                    audio.playSwitchClick()
                    transitionToScene(
                        SceneId.PROLOGUE_DINER_EXTERIOR,
                        PrologueMaps.DINER_EXT_PARKING_BAY.centerX,
                        PrologueMaps.DINER_EXT_PARKING_BAY.y - 6f,
                        Direction.DOWN,
                        "15:18"
                    ) {
                        _uiState.update { it.copy(drivingInLot = false) }
                        showToast("Sube a tu camper para continuar a Ironbark")
                    }
                }
            }
            else -> Unit
        }
    }

    private fun handleEatServedMeal() {
        val pr = _uiState.value.prologue
        audio.playInteractConfirm()
        _uiState.update {
            it.copy(
                plateOnTable = false,
                prologue = it.prologue.copy(foodEaten = true, dinerStage = DinerStage.AFTER_MEAL_CHAT)
            )
        }
        val food = pr.foodOrdered ?: "comida"
        val drink = pr.drinkOrdered ?: "bebida"
        enqueueDialogue(
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    speakerName = "CAFETERÍA",
                    text = "Comes tu $food y bebes tu $drink mientras observas el tráfico en la carretera.",
                    soundCue = "[Cubiertos suaves sobre el plato]"
                )
            )
        ) {
            sendBarbaraToChosenSeat()
            barbaraTimerJob?.cancel()
            barbaraTimerJob = viewModelScope.launch {
                delay(1500L)
                enqueueDialogue(DinerScript.afterMealBarbaraChat()) {
                    _uiState.update { it.copy(prologue = it.prologue.copy(dinerStage = DinerStage.WAITING_KAYLA_AND_BILL)) }
                    sendBarbaraToCounter()
                    barbaraTimerJob?.cancel()
                    barbaraTimerJob = viewModelScope.launch {
                        delay(1300L)
                        enqueueDialogue(DinerScript.kaylaAfterMealSms(food)) {
                            sendBarbaraToChosenSeat()
                            barbaraTimerJob?.cancel()
                            barbaraTimerJob = viewModelScope.launch {
                                delay(1400L)
                                _uiState.update { it.copy(prologue = it.prologue.copy(dinerStage = DinerStage.PAYING_BILL)) }
                                enqueueDialogue(DinerScript.barbaraBringsBill()) {
                                    showChoice(DinerScript.PAY_BILL_CHOICE)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun standUpFromBooth() {
        val chosen = _uiState.value.prologue.chosenSeatId
        val exitPos = when (chosen) {
            InteractableId.DINER_BOOTH_LEFT -> 124f to 124f
            InteractableId.DINER_BOOTH_BOTTOM -> 298f to 136f
            else -> 210f to 124f
        }
        _uiState.update {
            it.copy(
                sittingAtBooth = false,
                playerX = exitPos.first,
                playerY = exitPos.second,
                facing = Direction.RIGHT
            )
        }
    }

    private fun sendBarbaraToCounter() {
        _uiState.update { it.copy(barbaraTargetX = 192f, barbaraTargetY = 64f) }
    }

    private fun sendBarbaraToChosenSeat() {
        val chosen = _uiState.value.prologue.chosenSeatId
        val target = when (chosen) {
            InteractableId.DINER_BOOTH_LEFT -> 156f to 148f
            InteractableId.DINER_BOOTH_BOTTOM -> 264f to 162f
            else -> 244f to 148f
        }
        _uiState.update { it.copy(barbaraTargetX = target.first, barbaraTargetY = target.second) }
    }

    private fun handleBathroomInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.BATHROOM_TOILET -> {
                if (!pr.peed) {
                    audio.playWaterFlow()
                    _uiState.update { it.copy(prologue = it.prologue.copy(peed = true)) }
                    saveCurrentCheckpoint()
                    enqueueDialogue(
                        listOf(
                            DialogueLine(Speaker.NARRATOR, "BAÑO", "Usas el baño.", soundCue = "[Alivio]"),
                            DialogueLine(Speaker.JACK, "Jack Nelson", "Ahora tengo que bajar la palanca.")
                        )
                    )
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya usé el baño.")))
                }
            }
            InteractableId.BATHROOM_FLUSH -> {
                if (!pr.peed) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero voy a usar el baño.")))
                } else if (!pr.flushed) {
                    audio.playWaterFlow()
                    _uiState.update { it.copy(prologue = it.prologue.copy(flushed = true)) }
                    saveCurrentCheckpoint()
                    enqueueDialogue(
                        listOf(
                            DialogueLine(Speaker.NARRATOR, "INODORO", "Bajas la palanca.", soundCue = "[Agua de la cisterna]"),
                            DialogueLine(Speaker.JACK, "Jack Nelson", "Ahora a lavarme las manos en el lavamanos.")
                        )
                    )
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya bajé la palanca.")))
                }
            }
            InteractableId.BATHROOM_SINK -> {
                if (!pr.flushed) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo terminar en el inodoro y bajar la palanca.")))
                } else if (!pr.handsWashed) {
                    audio.playWaterFlow()
                    _uiState.update { it.copy(prologue = it.prologue.copy(handsWashed = true)) }
                    saveCurrentCheckpoint()
                    enqueueDialogue(
                        listOf(
                            DialogueLine(Speaker.NARRATOR, "LAVAMANOS", "Te lavas bien las manos con agua fría y jabón.", soundCue = "[Agua del grifo corriendo]"),
                            DialogueLine(Speaker.JACK, "Jack Nelson", "Listo, ahora me seco las manos con las toallas de papel.")
                        )
                    )
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya me lavé las manos.")))
                }
            }
            InteractableId.BATHROOM_TOWEL -> {
                if (!pr.handsWashed) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo lavarme las manos.")))
                } else if (!pr.handsDried) {
                    audio.playSwitchClick()
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                handsDried = true,
                                dinerStage = DinerStage.WAITING_FOR_FOOD
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(
                        listOf(
                            DialogueLine(Speaker.NARRATOR, "SECADOR", "Te secas las manos con papel.", soundCue = "[Papel crujiendo]"),
                            DialogueLine(Speaker.JACK, "Jack Nelson", "Listo. Vuelvo a mi mesa a esperar la comida.")
                        )
                    )
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya tengo las manos secas.")))
                }
            }
            InteractableId.BATHROOM_EXIT_DOOR -> {
                if (!pr.handsDried && pr.dinerStage == DinerStage.NEED_BATHROOM) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Me falta terminar aquí (usar baño, bajar palanca, lavar y secar manos).")))
                } else {
                    audio.playSwitchClick()
                    transitionToScene(SceneId.PROLOGUE_DINER, 326f, 88f, Direction.DOWN, "14:52") {
                        showToast("Vuelve a tu mesa para esperar la comida")
                    }
                }
            }
            else -> Unit
        }
    }

    private fun handleRangerOutsideInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.RANGER_BULLETIN_BOARD -> {
                audio.playInteractConfirm()
                _uiState.update {
                    it.copy(
                        showMissingBoard = true,
                        prologue = it.prologue.copy(sawMissingBoard = true)
                    )
                }
                saveCurrentCheckpoint()
            }
            InteractableId.RANGER_OFFICE_DOOR -> {
                if (!pr.sawMissingBoard && !pr.chiefScareDone) {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Antes de entrar, debería echar un vistazo a los postes de madera con información y carteles."
                            )
                        )
                    )
                    return
                }
                audio.playSwitchClick()
                if (!pr.chiefScareDone) {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "¿Buenas noches? No se ve nadie tras el cristal... voy a entrar.",
                                mood = PortraitMood.CONCERNED,
                                emotion = Emotion.QUESTION
                            )
                        )
                    ) {
                        transitionToScene(SceneId.PROLOGUE_RANGER_OFFICE, 240f, 190f, Direction.UP, "20:26")
                    }
                } else {
                    transitionToScene(SceneId.PROLOGUE_RANGER_OFFICE, 240f, 190f, Direction.UP, "20:32")
                }
            }
            InteractableId.RANGER_PARK_SIGN -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.NARRATOR, "PARQUE ESTATAL IRONBARK", "«Bienvenidos. Reportarse en la oficina del guardabosques principal.»"))
                )
            }
            InteractableId.RANGER_CAMPER -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Mi camper se queda aquí segura. Mejor sigo mi turno en la torre."))
                )
            }
            InteractableId.RANGER_DIRT_PATH -> {
                if (!pr.talkedToChief || !pr.hasFlashlight) {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Primero debo reportarme con el guardabosques en su oficina para recibir mis llaves y linterna.",
                                mood = PortraitMood.CONCERNED
                            )
                        )
                    )
                } else {
                    startWalkTo1132Bridge()
                }
            }
            else -> Unit
        }
    }

    private fun startWalkTo1132Bridge() {
        audio.playFootstep(false)
        viewModelScope.launch {
            _uiState.update { it.copy(showTimeCardText = "11:32 PM", clockLabel = "23:32") }
            delay(2400L)
            _uiState.update {
                it.copy(
                    showTimeCardText = null,
                    prologue = it.prologue.copy(saw1132Time = true)
                )
            }
            transitionToScene(SceneId.PROLOGUE_TRAIL_BRIDGE, 42f, 152f, Direction.RIGHT, "23:32") {
                _uiState.update { it.copy(flashlightOn = true, carryingSuitcase = true) }
                enqueueDialogue(
                    listOf(
                        DialogueLine(
                            speaker = Speaker.JACK,
                            speakerName = "Jack Nelson",
                            text = "11:32 PM... El bosque está completamente oscuro. Cruzo este puente pequeño y sigo hacia la Torre 11."
                        )
                    )
                )
            }
        }
    }

    private fun handleTrailBridgeInteract(id: InteractableId) {
        when (id) {
            InteractableId.TRAIL_SIGNAL_TOWER -> {
                audio.playInteractConfirm()
                _uiState.update { it.copy(prologue = it.prologue.copy(sawSignalTower = true)) }
                enqueueDialogue(BillyOfficeScript.signalTowerWarning())
            }
            InteractableId.TRAIL_BRIDGE_EAST -> {
                audio.playFootstep(false)
                _uiState.update { it.copy(prologue = it.prologue.copy(crossedBridge = true)) }
                transitionToScene(SceneId.PROLOGUE_TRAIL_CROSSROADS, 240f, 214f, Direction.UP, "23:39") {
                    _uiState.update { it.copy(flashlightOn = true, carryingSuitcase = true) }
                    showToast("Lee el cartel y elige el camino izquierdo")
                }
            }
            else -> Unit
        }
    }

    private fun handleTrailCrossroadsInteract(id: InteractableId) {
        when (id) {
            InteractableId.CROSSROADS_SIGN -> {
                audio.playInteractConfirm()
                _uiState.update { it.copy(prologue = it.prologue.copy(sawCrossroadsSign = true)) }
                enqueueDialogue(BillyOfficeScript.crossroadsSignLines())
            }
            InteractableId.CROSSROADS_RIGHT_GOLD_CREEK -> {
                val pr = _uiState.value.prologue
                if (pr.after907Return) {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "No pienso volver a ese campamento. Debo regresar a la Torre 11 y avisar a Connor."
                            )
                        )
                    )
                } else if (pr.nightShiftStage == NightShiftStage.GC_GO_GOLD_CREEK || pr.hasBearSpray) {
                    audio.playFootstep(false)
                    transitionToScene(SceneId.GOLD_CREEK_TRAIL, 46f, 158f, Direction.RIGHT, "20:22") {
                        showToast("Avanza hacia el este por Gold Creek Trail")
                    }
                } else {
                    enqueueDialogue(BillyOfficeScript.wrongWayGoldCreek())
                }
            }
            InteractableId.CROSSROADS_LEFT_TOWER -> {
                val pr = _uiState.value.prologue
                audio.playFootstep(false)
                val targetClock = if (pr.after907Return) "9:16 PM" else "23:44"
                if (pr.after907Return && !pr.finalDebriefDone) {
                    _uiState.update {
                        it.copy(prologue = it.prologue.copy(nightShiftStage = NightShiftStage.GC_RETURN_RADIO_DEBRIEF))
                    }
                }
                transitionToScene(SceneId.PROLOGUE_TOWER_BASE, 58f, 168f, Direction.RIGHT, targetClock) {
                    _uiState.update { it.copy(flashlightOn = true, carryingSuitcase = !pr.suitcaseDropped) }
                    if (pr.after907Return && !pr.finalDebriefDone) {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.JACK,
                                    speakerName = "Jack Nelson",
                                    text = "Debo subir a la Torre 11 y reportarle esto a Connor por la radio."
                                )
                            )
                        )
                    } else if (!pr.arrivedTowerCabin) {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.JACK,
                                    speakerName = "Jack Nelson",
                                    text = "Ahí está la Torre 11... y un baño de madera al lado. Hora de subir las escaleras."
                                )
                            )
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    private fun handleRangerOfficeInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.OFFICE_CHIEF -> {
                if (!pr.chiefScareDone) {
                    triggerChiefJumpScare()
                } else {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.CHIEF,
                                speakerName = "Billy",
                                text = "Sigue el camino de tierra hacia el este usando tu linterna. No te alejes media milla al norte de tu torre."
                            )
                        )
                    )
                }
            }
            InteractableId.OFFICE_COMPUTER -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.NARRATOR, "COMPUTADORA", "Una terminal antigua del servicio forestal con el registro de turnos."))
                )
            }
            InteractableId.OFFICE_MAP -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "El parque es enorme... Torre 11 está bien metida entre los pinos al este."))
                )
            }
            InteractableId.OFFICE_EXIT_DOOR -> {
                if (!pr.talkedToChief) {
                    triggerChiefJumpScare()
                } else {
                    audio.playSwitchClick()
                    transitionToScene(SceneId.PROLOGUE_RANGER_OUTSIDE, 212f, 134f, Direction.DOWN, "20:38")
                }
            }
            else -> Unit
        }
    }

    private fun triggerChiefJumpScare() {
        audio.playScareStinger()
        triggerHaptic(220L)
        _uiState.update {
            it.copy(
                chiefVisible = true,
                chiefX = 240f,
                chiefY = 122f,
                chiefTargetX = 240f,
                chiefTargetY = 122f,
                screenShake = 1.0f,
                scareFlashAlpha = 0.88f,
                emotion = Emotion.EXCLAMATION,
                prologue = it.prologue.copy(chiefScareDone = true, billyStage = BillyStage.CHATTING)
            )
        }
        enqueueDialogue(BillyOfficeScript.scareOpening()) {
            showChoice(BillyOfficeScript.CHOICE_1_SCARE)
        }
    }

    private fun handleTowerBaseInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.BASE_GENERATOR_P2500 -> {
                if (pr.nightShiftStage == NightShiftStage.N5_GENERATOR_OUTAGE) {
                    audio.playCoffeeOrStove()
                    audio.playInteractConfirm()
                    _uiState.update {
                        it.copy(
                            clockLabel = "9:26 PM",
                            progress = it.progress.copy(lightsOn = true),
                            prologue = it.prologue.copy(
                                n5PowerOutageActive = false,
                                n5PowerRestored = true,
                                nightShiftStage = NightShiftStage.N5_OUTHOUSE_PEE
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Night5UpdateScript.generatorRefueledLines()) {
                        showToast("Entra al baño portátil aquí cerca")
                    }
                } else {
                    enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "El generador P 2500 está funcionando bien por ahora."))
                    )
                }
            }
            InteractableId.TOWER_OUTHOUSE -> {
                if (pr.nightShiftStage == NightShiftStage.FIN_BASE_HIDE_OUTHOUSE) {
                    audio.playSwitchClick()
                    inputX = 0f
                    inputY = 0f
                    _uiState.update {
                        it.copy(
                            showOuthouseHideMic = true,
                            isSprinting = false,
                            cultistVisible = false
                        )
                    }
                } else {
                    audio.playSwitchClick()
                    _uiState.update { it.copy(showOuthouseMic = true) }
                }
            }
            InteractableId.BASE_ESCAPE_CAMPER -> {
                if (pr.nightShiftStage == NightShiftStage.FIN_BASE_RUN_CAMPER) {
                    audio.playEngineStart()
                    inputX = 0f
                    inputY = 0f
                    _uiState.update {
                        it.copy(
                            cultistVisible = false,
                            isSprinting = false,
                            showFinEpilogue1 = true,
                            prologue = it.prologue.copy(
                                finHidOuthouseDone = true,
                                nightShiftStage = NightShiftStage.FIN_EPILOGUE_1
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                }
            }
            InteractableId.TOWER_SIGN -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.NARRATOR, "SEÑAL", "«TORRE DE VIGILANCIA 11 — SOLO PERSONAL AUTORIZADO»"))
                )
            }
            InteractableId.BASE_SHED_DOOR -> {
                audio.playSwitchClick()
                val shedClk = when (pr.nightShiftStage) {
                    NightShiftStage.N3_SILAS_NEED_WOOD -> "10:42 PM"
                    NightShiftStage.N2_NEED_FIREWOOD -> "9:30 PM"
                    else -> "23:54"
                }
                transitionToScene(SceneId.PROLOGUE_SHED, 240f, 186f, Direction.UP, shedClk) {
                    if (!_uiState.value.holdingFirewood && (
                        pr.nightShiftStage == NightShiftStage.NEED_FIREWOOD ||
                            pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD ||
                            pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD ||
                            (pr.nightShiftStage == NightShiftStage.LIGHT_STOVE && !pr.woodPlaced) ||
                            (pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE && !pr.n2WoodPlaced) ||
                            (pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE && !pr.n3SilasWoodPlaced)
                        )
                    ) {
                        showToast("Busca la madera apilada para llevar leña a la torre")
                    }
                }
            }
            InteractableId.TOWER_STAIRS -> {
                audio.playFootstep(false)
                val stairsClock = when {
                    pr.nightShiftStage == NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> "9:28 PM"
                    pr.nightShiftStage == NightShiftStage.N5_OUTHOUSE_PEE -> "9:26 PM"
                    pr.nightShiftStage == NightShiftStage.N5_GENERATOR_OUTAGE -> "9:25 PM"
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> "10:48 PM"
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD -> "10:41 PM"
                    pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE -> "9:34 PM"
                    pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD -> "9:29 PM"
                    pr.after907Return -> "9:17 PM"
                    pr.isDay2 -> "08:00"
                    else -> "23:56"
                }
                transitionToScene(SceneId.PROLOGUE_TOWER_STAIRS, 176f, 214f, Direction.UP, stairsClock) {
                    _uiState.update { it.copy(flashlightOn = true, carryingSuitcase = !pr.suitcaseDropped) }
                    if (!pr.arrivedTowerCabin) {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.JACK,
                                    speakerName = "Jack Nelson",
                                    text = "Toca subir todas estas escaleras con mi maleta...",
                                    soundCue = "[Viento helado en altura]"
                                )
                            )
                        )
                    }
                }
            }
            InteractableId.BASE_TO_CROSSROADS -> {
                audio.playFootstep(false)
                transitionToScene(SceneId.PROLOGUE_TRAIL_CROSSROADS, 240f, 214f, Direction.UP, if (pr.isDay2) "20:15" else "23:40")
            }
            else -> Unit
        }
    }

    private fun handleGoldCreekTrailInteract(id: InteractableId) {
        when (id) {
            InteractableId.GOLD_BEAR_SIGN -> {
                audio.playInteractConfirm()
                _uiState.update { it.copy(prologue = it.prologue.copy(sawBearSign = true)) }
                saveCurrentCheckpoint()
                enqueueDialogue(GoldCreekScript.bearWarningSignLines())
            }
            InteractableId.GOLD_EXIT_EAST -> {
                audio.playFootstep(false)
                _uiState.update {
                    it.copy(
                        show837Card = true,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.GC_TIME_837)
                    )
                }
                saveCurrentCheckpoint()
            }
            InteractableId.GOLD_EXIT_WEST -> {
                audio.playFootstep(false)
                transitionToScene(SceneId.PROLOGUE_TRAIL_CROSSROADS, 420f, 148f, Direction.LEFT, "9:12 PM") {
                    _uiState.update { it.copy(flashlightOn = true) }
                    showToast("Toma el camino izquierdo hacia Torre 11")
                }
            }
            else -> Unit
        }
    }

    private fun handleCampsiteInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.CAMP_NO_CAMPING_SIGN -> {
                audio.playInteractConfirm()
                _uiState.update { it.copy(prologue = it.prologue.copy(sawNoCampingSign = true)) }
                saveCurrentCheckpoint()
                enqueueDialogue(GoldCreekScript.noCampingSignLines())
            }
            InteractableId.CAMP_FIRE -> {
                when {
                    !pr.kaylaChatDone -> {
                        audio.playInteractConfirm()
                        enqueueDialogue(GoldCreekScript.campfireEmptyArrivalLines()) {
                            _uiState.update {
                                it.copy(
                                    showKaylaPhone = true,
                                    prologue = it.prologue.copy(nightShiftStage = NightShiftStage.GC_KAYLA_CHAT)
                                )
                            }
                        }
                    }
                    !pr.closedPathChecked -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Me parece que escuché algo por el camino cerrado de allá arriba.")))
                    }
                    pr.hasCampPot && pr.campPotFilled && !pr.campFireExtinguished -> {
                        audio.playWaterFlow()
                        _uiState.update { st ->
                            val up = st.prologue.copy(
                                campFireExtinguished = true,
                                nightShiftStage = NightShiftStage.GC_RETURN_TOWER
                            )
                            st.copy(
                                prologue = up,
                                inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(GoldCreekScript.extinguishFireLines()) {
                            showToast("Regresa hacia la izquierda para volver a tu torre")
                        }
                    }
                    pr.campFireExtinguished -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "La fogata ya está apagada. Hora de regresar a la torre.")))
                    }
                    !pr.hasCampPot -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Debería tomar la olla junto a la fogata para apagarla con agua.")))
                    }
                    else -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo llenar la olla con agua en la orilla.")))
                    }
                }
            }
            InteractableId.CAMP_POT -> {
                when {
                    !pr.closedPathChecked -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Una olla olvidada junto a la fogata... primero revisaré el camino cerrado.")))
                    }
                    !pr.hasCampPot -> {
                        audio.playInteractConfirm()
                        _uiState.update { st ->
                            val up = st.prologue.copy(
                                hasCampPot = true,
                                nightShiftStage = NightShiftStage.GC_FILL_POT
                            )
                            st.copy(
                                prologue = up,
                                equippedItemId = "camp_pot",
                                inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, "camp_pot")
                            )
                        }
                        storage.saveItemState("camp_pot", _uiState.value.droppedItems)
                        saveCurrentCheckpoint()
                        enqueueDialogue(GoldCreekScript.pickupPotLines())
                    }
                    else -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya tengo la olla.")))
                    }
                }
            }
            InteractableId.CAMP_WATER -> {
                when {
                    pr.hasCampPot && !pr.campPotFilled -> {
                        audio.playWaterFlow()
                        _uiState.update { st ->
                            val up = st.prologue.copy(
                                campPotFilled = true,
                                nightShiftStage = NightShiftStage.GC_EXTINGUISH_FIRE
                            )
                            st.copy(
                                prologue = up,
                                inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(GoldCreekScript.fillPotWaterLines())
                    }
                    pr.campPotFilled && !pr.campFireExtinguished -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "La olla ya está llena. Vuelve a la fogata para apagarla.")))
                    }
                    else -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "El agua oscura golpea suavemente contra la orilla.")))
                    }
                }
            }
            InteractableId.CAMP_CLOSED_PATH -> {
                when {
                    !pr.kaylaChatDone -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero voy a revisar la fogata.")))
                    }
                    !pr.closedPathChecked -> {
                        audio.playScareStinger()
                        triggerHaptic(140L)
                        enqueueDialogue(GoldCreekScript.closedPathTriggerLines()) {
                            showChoice(GoldCreekScript.CLOSED_PATH_CHOICE)
                        }
                    }
                    else -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya no se mueve nada entre las ramas...")))
                    }
                }
            }
            InteractableId.CAMP_RETURN_TRAIL -> {
                if (pr.campFireExtinguished) {
                    audio.playFootstep(false)
                    _uiState.update {
                        it.copy(
                            showEnding907 = true,
                            clockLabel = "9:07 PM",
                            prologue = it.prologue.copy(
                                ending907Reached = true,
                                nightShiftStage = NightShiftStage.GC_ENDING_907
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo apagar la fogata.")))
                }
            }
            else -> Unit
        }
    }

    private fun handleShedInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.SHED_DESK -> {
                audio.playInteractConfirm()
                enqueueDialogue(NightShiftScript.shedDeskLines())
            }
            InteractableId.SHED_GAS -> {
                audio.playInteractConfirm()
                enqueueDialogue(NightShiftScript.shedGasAndGearLines())
            }
            InteractableId.SHED_BOARD -> {
                audio.playInteractConfirm()
                enqueueDialogue(NightShiftScript.shedBoardLines())
            }
            InteractableId.SHED_SHELF -> {
                audio.playInteractConfirm()
                enqueueDialogue(NightShiftScript.shedShelfLines())
            }
            InteractableId.SHED_WOOD_PILE -> {
                if (_uiState.value.holdingFirewood) {
                    enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya llevo leña en las manos. No puedo cargar más ni guardarla en la mochila."))
                    )
                } else if (pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD && !pr.n3SilasHasWood) {
                    audio.playInteractConfirm()
                    triggerHaptic(30L)
                    _uiState.update { st ->
                        val up = st.prologue.copy(
                            n3SilasHasWood = true,
                            nightShiftStage = if (st.prologue.n3SilasEncounterDone) {
                                NightShiftStage.N3_SILAS_PUT_WOOD_STOVE
                            } else {
                                NightShiftStage.N3_SILAS_EXIT_SHED
                            }
                        )
                        st.copy(
                            holdingFirewood = true,
                            prologue = up,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    storage.saveHoldingFirewood(true)
                    saveCurrentCheckpoint()
                    enqueueDialogue(Night3SilasScript.shedPickedUpWoodLines())
                } else if (pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD && !pr.n2HasFirewood) {
                    audio.playInteractConfirm()
                    triggerHaptic(30L)
                    _uiState.update { st ->
                        val up = st.prologue.copy(
                            n2HasFirewood = true,
                            n2SawShedShadow = true,
                            nightShiftStage = NightShiftStage.N2_LIGHT_STOVE
                        )
                        st.copy(
                            holdingFirewood = true,
                            prologue = up,
                            shedShadowTimer = if (st.prologue.n2SawShedShadow) 0f else 2.6f,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    storage.saveHoldingFirewood(true)
                    saveCurrentCheckpoint()
                    enqueueDialogue(Night2FinaleScript.shedPickupWoodShadowLines())
                } else if (pr.nightShiftStage == NightShiftStage.NEED_FIREWOOD && !pr.hasFirewood) {
                    audio.playInteractConfirm()
                    triggerHaptic(22L)
                    _uiState.update { st ->
                        val up = st.prologue.copy(
                            hasFirewood = true,
                            nightShiftStage = NightShiftStage.LIGHT_STOVE
                        )
                        st.copy(
                            holdingFirewood = true,
                            prologue = up,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    storage.saveHoldingFirewood(true)
                    saveCurrentCheckpoint()
                    enqueueDialogue(NightShiftScript.shedPickupWoodLines())
                } else {
                    audio.playInteractConfirm()
                    triggerHaptic(22L)
                    _uiState.update { st ->
                        val up = when (st.prologue.nightShiftStage) {
                            NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> st.prologue.copy(n3SilasHasWood = true)
                            NightShiftStage.N2_LIGHT_STOVE -> st.prologue.copy(n2HasFirewood = true)
                            NightShiftStage.LIGHT_STOVE -> st.prologue.copy(hasFirewood = true)
                            else -> st.prologue
                        }
                        st.copy(
                            holdingFirewood = true,
                            prologue = up
                        )
                    }
                    storage.saveHoldingFirewood(true)
                    saveCurrentCheckpoint()
                    showToast("Tomaste leña (en mano — un solo uso, no se guarda en mochila)")
                }
            }
            InteractableId.SHED_EXIT_DOOR -> {
                audio.playSwitchClick()
                val clk = when {
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_EXIT_SHED -> "10:44 PM"
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD -> "10:43 PM"
                    pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE -> "9:33 PM"
                    pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD -> "9:30 PM"
                    else -> "23:55"
                }
                if (pr.nightShiftStage == NightShiftStage.N3_SILAS_EXIT_SHED) {
                    transitionToScene(SceneId.PROLOGUE_TOWER_BASE, 172f, 134f, Direction.DOWN, clk) {
                        audio.playScareStinger()
                        triggerHaptic(160L)
                        _uiState.update { st ->
                            st.copy(
                                silasVisible = true,
                                silasX = 172f,
                                silasY = 160f,
                                silasShadowTimer = 1.35f,
                                silasLeaving = false,
                                silasFadeDarkness = 0f,
                                screenShake = 1.0f,
                                scareFlashAlpha = 0.72f,
                                emotion = Emotion.EXCLAMATION,
                                prologue = st.prologue.copy(nightShiftStage = NightShiftStage.N3_SILAS_TALKING)
                            )
                        }
                        enqueueDialogue(Night3SilasScript.silasJumpscareLines()) {
                            showChoice(Night3SilasScript.SILAS_CHOICE_1)
                        }
                    }
                } else {
                    transitionToScene(SceneId.PROLOGUE_TOWER_BASE, 172f, 134f, Direction.DOWN, clk)
                }
            }
            else -> Unit
        }
    }

    private fun handleTowerStairsInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.STAIRS_TOP_DOOR -> {
                audio.playSwitchClick()
                if (pr.nightShiftStage == NightShiftStage.N5_CLIMB_TO_WEEK_LATER) {
                    _uiState.update {
                        it.copy(
                            showN5OneWeekLaterCard = true,
                            prologue = it.prologue.copy(
                                n5OneWeekLaterReached = true,
                                nightShiftStage = NightShiftStage.N5_ONE_WEEK_LATER_ENDING
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_BINOCULARS_DIRTY || pr.nightShiftStage == NightShiftStage.N3_ENDING_834) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo usar y limpiar mis binoculares en el borde izquierdo del balcón.")))
                    return
                }
                if (!pr.arrivedTowerCabin) {
                    _uiState.update {
                        it.copy(
                            carryingSuitcase = true,
                            flashlightOn = true,
                            prologue = it.prologue.copy(
                                arrivedTowerCabin = true,
                                towerArrivalStage = TowerArrivalStage.LIGHTS_OFF,
                                suitcaseDropped = false,
                                doorClosed = false
                            ),
                            progress = it.progress.copy(lightsOn = false, nightMood = true)
                        )
                    }
                    transitionToScene(SceneId.TOWER_CABIN, 240f, 194f, Direction.UP, "23:48") {
                        enqueueDialogue(TowerArrivalScript.cabinArrivalDarkLines())
                    }
                } else if (pr.nightShiftStage == NightShiftStage.DAY2_ENTER_CABIN) {
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                day2ConnorAlerted = true,
                                nightShiftStage = NightShiftStage.DAY2_PUT_MUG
                            )
                        )
                    }
                    transitionToScene(SceneId.TOWER_CABIN, 240f, 194f, Direction.UP, "07:52") {
                        audio.playRadioSquelch()
                        enqueueDialogue(Day2Script.day2ConnorIncomingLines())
                    }
                } else {
                    val clk = when {
                        pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> "10:49 PM"
                        pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD -> "10:41 PM"
                        pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE -> "9:35 PM"
                        pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD -> "9:29 PM"
                        pr.after907Return -> "9:18 PM"
                        pr.isDay2 -> "08:02"
                        pr.nightShiftStage.ordinal >= NightShiftStage.WAKE_IN_BED.ordinal -> "03:34"
                        else -> "23:58"
                    }
                    transitionToScene(SceneId.TOWER_CABIN, 240f, 194f, Direction.UP, clk)
                }
            }
            InteractableId.STAIRS_DOWN_BASE -> {
                if (pr.nightShiftStage == NightShiftStage.FIN_STAIRS_CHASE) {
                    audio.playFootstep(false)
                    transitionToScene(SceneId.PROLOGUE_TOWER_BASE, 324f, 192f, Direction.LEFT, "2:43 AM") {
                        _uiState.update {
                            it.copy(
                                cultistVisible = false,
                                baseHideTimer = 14f,
                                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_BASE_HIDE_OUTHOUSE)
                            )
                        }
                        enqueueDialogue(Night6FinaleScript.baseHideUrgentLines()) {
                            showToast("¡Escóndete en el baño portátil rápido!")
                        }
                    }
                    return
                }
                if (pr.nightShiftStage in listOf(NightShiftStage.WAKE_PEE_BALCONY, NightShiftStage.WAKE_BINOCULARS_SHADOWS)) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No pienso bajar allá abajo a las tres de la mañana.")))
                    return
                }
                audio.playFootstep(false)
                val clk = when {
                    pr.nightShiftStage == NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> "9:27 PM"
                    pr.nightShiftStage == NightShiftStage.N5_OUTHOUSE_PEE -> "9:26 PM"
                    pr.nightShiftStage == NightShiftStage.N5_GENERATOR_OUTAGE -> "9:25 PM"
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> "10:47 PM"
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD -> "10:40 PM"
                    pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE -> "9:34 PM"
                    pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD -> "9:28 PM"
                    pr.after907Return -> "9:17 PM"
                    pr.isDay2 -> "08:05"
                    else -> "23:53"
                }
                transitionToScene(SceneId.PROLOGUE_TOWER_BASE, 324f, 192f, Direction.LEFT, clk)
            }
            InteractableId.STAIRS_PEE_EDGE -> {
                if (pr.nightShiftStage == NightShiftStage.WAKE_PEE_BALCONY) {
                    audio.playWaterFlow()
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                wakePeedBalcony = true,
                                nightShiftStage = NightShiftStage.WAKE_BINOCULARS_SHADOWS
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Day2Script.balconyPeeLines()) {
                        showToast("Mira el bosque con los binoculares")
                    }
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Desde aquí arriba se ve todo el bosque.")))
                }
            }
            InteractableId.STAIRS_LOOK_SKY -> {
                when {
                    pr.nightShiftStage == NightShiftStage.FIN_BINOCULARS_RITUAL -> {
                        audio.playInteractConfirm()
                        _uiState.update { it.copy(showCultBinoculars = true) }
                    }
                    pr.nightShiftStage == NightShiftStage.FIN_CAMERA_RITUAL -> {
                        audio.playInteractConfirm()
                        _uiState.update { it.copy(showCultCamera = true) }
                    }
                    pr.nightShiftStage == NightShiftStage.N3_ENDING_834 ||
                        pr.nightShiftStage == NightShiftStage.N3_BINOCULARS_DIRTY -> {
                        audio.playInteractConfirm()
                        _uiState.update { it.copy(showDirtyBinoculars = true) }
                    }
                    pr.nightShiftStage == NightShiftStage.WAKE_BINOCULARS_SHADOWS -> {
                        audio.playInteractConfirm()
                        _uiState.update { it.copy(showBinocularsShadows = true) }
                    }
                    pr.nightShiftStage == NightShiftStage.DAY2_LOOK_SMOKE -> {
                        audio.playInteractConfirm()
                        _uiState.update { it.copy(showBinocularsSmoke = true) }
                    }
                    pr.hasBinoculars -> {
                        audio.playInteractConfirm()
                        _uiState.update { it.copy(showBinocularsSky = true) }
                    }
                    else -> {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "La noche se ve despejada, pero necesito mis binoculares para confirmar bien."))
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    private fun handleCabinInteract(id: InteractableId) {
        val s = _uiState.value
        val pr = s.prologue

        when (id) {
            InteractableId.LIGHT_SWITCH -> {
                audio.playSwitchClick()
                if (s.hornedShadowVisible ||
                    pr.nightShiftStage == NightShiftStage.N3_WAKE_227_IN_BED ||
                    pr.nightShiftStage == NightShiftStage.N3_STAND_AVOID_LIGHT ||
                    pr.nightShiftStage == NightShiftStage.N3_WAIT_HORNED_SHADOW
                ) {
                    audio.playScareStinger()
                    _uiState.update {
                        it.copy(
                            progress = it.progress.copy(lightsOn = true),
                            scareFlashAlpha = 0.85f,
                            screenShake = 0.9f,
                            showDiscoveredGameOver = true
                        )
                    }
                    return
                }
                if (pr.n5PowerOutageActive) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No hay electricidad. Tengo que bajar y echarle gasolina al generador P 2500.")))
                    return
                }
                if (pr.towerArrivalStage == TowerArrivalStage.LIGHTS_OFF && !s.progress.lightsOn) {
                    _uiState.update {
                        it.copy(
                            progress = it.progress.copy(lightsOn = true),
                            prologue = it.prologue.copy(towerArrivalStage = TowerArrivalStage.DROP_SUITCASE)
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(TowerArrivalScript.lightsTurnedOnLines())
                    return
                }
                val (lines, nextProgress) = CabinMap.buildDialogueFor(id, s.progress)
                _uiState.update { it.copy(progress = nextProgress) }
                enqueueDialogue(lines)
                return
            }

            InteractableId.CABIN_SUITCASE_SPOT -> {
                if (!s.progress.lightsOn && pr.towerArrivalStage == TowerArrivalStage.LIGHTS_OFF) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Está demasiado oscuro. Primero voy a encender la luz.")))
                    return
                }
                if (!pr.suitcaseDropped) {
                    audio.playInteractConfirm()
                    _uiState.update {
                        it.copy(
                            carryingSuitcase = false,
                            prologue = it.prologue.copy(
                                suitcaseDropped = true,
                                towerArrivalStage = TowerArrivalStage.CLOSE_DOOR
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(TowerArrivalScript.suitcaseDroppedLines())
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Mi maleta está segura aquí junto a la cama.")))
                }
                return
            }

            InteractableId.SOUTH_DOOR -> {
                audio.playSwitchClick()
                if (pr.nightShiftStage == NightShiftStage.N3_BILLY_KNOCK) {
                    _uiState.update {
                        it.copy(
                            playerX = 240f,
                            playerY = 198f,
                            facing = Direction.DOWN,
                            billyAtDoor = true,
                            billyShadowTimer = 1.15f,
                            prologue = it.prologue.copy(
                                doorClosed = false,
                                nightShiftStage = NightShiftStage.N3_BILLY_TALKING
                            )
                        )
                    }
                    enqueueDialogue(Night3BillyScript.shadowRevealAndBillyStart()) {
                        showChoice(Night3BillyScript.BILLY_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_CLOSE_DOOR_AFTER_BILLY) {
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                doorClosed = true,
                                nightShiftStage = NightShiftStage.N3_PLACE_SUPPLY_BOX
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Camina al centro y presiona ACCIÓN para bajar la caja al suelo")
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_CLOSE_DOOR_FOR_HIKER) {
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                doorClosed = true,
                                n3DoorClosedForHiker = true,
                                nightShiftStage = NightShiftStage.N3_HIKER_CALL
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Vuelve a la radio para responder")
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.FIN_DOOR_CONNOR_FAREWELL) {
                    audio.playRadioSquelch()
                    enqueueDialogue(Night6FinaleScript.doorConnorFarewellLines()) {
                        _uiState.update {
                            it.copy(
                                prologue = it.prologue.copy(
                                    finDoorFarewellDone = true,
                                    nightShiftStage = NightShiftStage.FIN_BINOCULARS_RITUAL
                                )
                            )
                        }
                        transitionToScene(SceneId.PROLOGUE_TOWER_STAIRS, 242f, 76f, Direction.DOWN, "2:39 AM") {
                            saveCurrentCheckpoint()
                            showToast("Mira hacia el bosque con los binoculares")
                        }
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.FIN_ESCAPE_TOWER) {
                    audio.playSwitchClick()
                    _uiState.update {
                        it.copy(
                            cultistVisible = true,
                            cultistX = 318f,
                            cultistY = 130f,
                            cultistAlertTimer = 1.8f,
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_STAIRS_CHASE)
                        )
                    }
                    transitionToScene(SceneId.PROLOGUE_TOWER_STAIRS, 242f, 76f, Direction.DOWN, "2:42 AM") {
                        saveCurrentCheckpoint()
                        enqueueDialogue(Night6FinaleScript.stairsSightingLines()) {
                            showToast("¡Mantén CORRER y baja a la base!")
                        }
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_OPEN_DOOR_SKULL) {
                    audio.playRadioSquelch()
                    _uiState.update {
                        it.copy(
                            showSkullAtDoor = true,
                            prologue = it.prologue.copy(
                                doorClosed = false,
                                n3SawSkullAtDoor = true
                            )
                        )
                    }
                    return
                }
                when {
                    !pr.doorClosed -> {
                        _uiState.update {
                            it.copy(
                                prologue = it.prologue.copy(
                                    doorClosed = true,
                                    towerArrivalStage = if (it.prologue.suitcaseDropped) {
                                        TowerArrivalStage.SIT_RADIO_STATIC
                                    } else it.prologue.towerArrivalStage
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(TowerArrivalScript.doorClosedLines())
                    }
                    pr.nightShiftStage == NightShiftStage.GC_TAKE_BEAR_SPRAY && !pr.hasBearSpray -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No debo bajar sin el aerosol contra osos.")))
                    }
                    pr.nightShiftStage == NightShiftStage.NEED_FIREWOOD ||
                        (pr.nightShiftStage == NightShiftStage.LIGHT_STOVE && !pr.woodPlaced) ||
                        pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD ||
                        pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE ||
                        pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD ||
                        pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE ||
                        pr.nightShiftStage == NightShiftStage.N5_GENERATOR_OUTAGE ||
                        pr.nightShiftStage == NightShiftStage.N5_OUTHOUSE_PEE ||
                        pr.nightShiftStage == NightShiftStage.N5_CLIMB_TO_WEEK_LATER ||
                        pr.nightShiftStage == NightShiftStage.WAKE_PEE_BALCONY ||
                        pr.nightShiftStage == NightShiftStage.WAKE_BINOCULARS_SHADOWS ||
                        pr.nightShiftStage == NightShiftStage.DAY2_LOOK_SMOKE ||
                        pr.nightShiftStage == NightShiftStage.GC_GO_GOLD_CREEK ||
                        pr.hasBinoculars -> {
                        val clk = when {
                            pr.nightShiftStage == NightShiftStage.N5_GENERATOR_OUTAGE -> "9:24 PM"
                            pr.nightShiftStage == NightShiftStage.N5_OUTHOUSE_PEE -> "9:26 PM"
                            pr.nightShiftStage == NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> "9:27 PM"
                            pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> "10:49 PM"
                            pr.nightShiftStage == NightShiftStage.N3_SILAS_NEED_WOOD -> "10:39 PM"
                            pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE -> "9:35 PM"
                            pr.nightShiftStage == NightShiftStage.N2_NEED_FIREWOOD -> "9:27 PM"
                            pr.isDay2 -> "08:00"
                            pr.nightShiftStage.ordinal >= NightShiftStage.WAKE_IN_BED.ordinal -> "03:30"
                            else -> "23:52"
                        }
                        transitionToScene(SceneId.PROLOGUE_TOWER_STAIRS, 242f, 76f, Direction.DOWN, clk)
                    }
                    else -> {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "La puerta está cerrada. Todavía tengo cosas que revisar aquí adentro.")))
                    }
                }
                return
            }

            InteractableId.STOVE -> {
                audio.playCoffeeOrStove()
                when {
                    pr.nightShiftStage == NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> {
                        if (s.holdingFirewood) {
                            _uiState.update { st ->
                                val up = st.prologue.copy(
                                    n3SilasWoodPlaced = true,
                                    nightShiftStage = NightShiftStage.N3_SILAS_RADIO_CALL
                                )
                                st.copy(
                                    holdingFirewood = false,
                                    clockLabel = "10:51 PM",
                                    silasVisible = false,
                                    silasLeaving = false,
                                    progress = st.progress.copy(stoveLit = true),
                                    prologue = up,
                                    inventory = buildInventory(st.flashlightOn, st.progress.copy(stoveLit = true), up, st.droppedItems, st.equippedItemId)
                                )
                            }
                            storage.saveHoldingFirewood(false)
                            saveCurrentCheckpoint()
                            audio.playRadioSquelch()
                            enqueueDialogue(Night3SilasScript.woodPlacedSmokeRadioLines()) {
                                showToast("Siéntate en la silla de la radio para responder")
                            }
                        } else {
                            enqueueDialogue(
                                listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No llevo leña. Debo bajar al cobertizo por más madera."))
                            )
                        }
                    }
                    pr.nightShiftStage == NightShiftStage.N2_LIGHT_STOVE -> {
                        if (s.holdingFirewood) {
                            audio.playPhoneChime()
                            _uiState.update {
                                it.copy(
                                    holdingFirewood = false,
                                    clockLabel = "9:38 PM",
                                    progress = it.progress.copy(stoveLit = true),
                                    prologue = it.prologue.copy(
                                        n2WoodPlaced = true,
                                        n2StoveLit = true,
                                        n2KaylaUnread = true,
                                        nightShiftStage = NightShiftStage.N2_CHECK_WEATHER
                                    )
                                )
                            }
                            storage.saveHoldingFirewood(false)
                            saveCurrentCheckpoint()
                            enqueueDialogue(Night2FinaleScript.n2StoveLitAndKaylaUnreadLines())
                        } else {
                            enqueueDialogue(
                                listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No llevo leña. Debo bajar al cobertizo por más madera."))
                            )
                        }
                    }
                    pr.nightShiftStage == NightShiftStage.N2_PUT_IN_OVEN && pr.n2CasserolePrepped -> {
                        showToast("Esta es la chimenea de leña. El horno está en la estufa de cocina (derecha).")
                    }
                    pr.nightShiftStage == NightShiftStage.N2_TAKE_FROM_OVEN && pr.n2ConnorGoodnightDone -> {
                        showToast("La lasaña está en el horno de la estufa de cocina (derecha).")
                    }
                    pr.nightShiftStage == NightShiftStage.CONNOR_ASK_FIRE -> {
                        enqueueDialogue(NightShiftScript.noFirewoodCallLines()) {
                            showChoice(NightShiftScript.MARLEY_CHOICE)
                        }
                    }
                    (pr.nightShiftStage == NightShiftStage.NEED_FIREWOOD || pr.nightShiftStage == NightShiftStage.LIGHT_STOVE) &&
                        !pr.woodPlaced && !s.holdingFirewood -> {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No hay leña. Debo bajar las escaleras e ir al cobertizo de almacenamiento."))
                        )
                    }
                    s.holdingFirewood && !pr.woodPlaced -> {
                        _uiState.update {
                            it.copy(
                                holdingFirewood = false,
                                prologue = it.prologue.copy(woodPlaced = true, nightShiftStage = NightShiftStage.LIGHT_STOVE)
                            )
                        }
                        storage.saveHoldingFirewood(false)
                        saveCurrentCheckpoint()
                        enqueueDialogue(NightShiftScript.stovePlaceWoodLines())
                    }
                    pr.woodPlaced && !pr.hasGasCan -> {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Falta el bidón rojo de gasolina. Está en el suelo cerca del clóset."))
                        )
                    }
                    pr.woodPlaced && pr.hasGasCan && !pr.gasPoured -> {
                        _uiState.update { it.copy(prologue = it.prologue.copy(gasPoured = true)) }
                        saveCurrentCheckpoint()
                        enqueueDialogue(NightShiftScript.stovePourGasLines())
                    }
                    pr.gasPoured && !pr.hasMatches -> {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Necesito los cerillos. Están junto a la nevera."))
                        )
                    }
                    pr.gasPoured && pr.hasMatches && !s.progress.stoveLit -> {
                        _uiState.update {
                            it.copy(
                                progress = it.progress.copy(stoveLit = true),
                                inventory = buildInventory(it.flashlightOn, it.progress.copy(stoveLit = true), it.prologue, it.droppedItems, it.equippedItemId)
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(NightShiftScript.stoveLightFireLines())
                    }
                    s.progress.stoveLit && !pr.stoveDoorClosed -> {
                        _uiState.update {
                            it.copy(
                                prologue = it.prologue.copy(
                                    stoveDoorClosed = true,
                                    nightShiftStage = NightShiftStage.REPLY_REPORT
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(NightShiftScript.stoveCloseDoorLines() + NightShiftScript.connorSmokeConfirmLines())
                    }
                    s.holdingFirewood -> {
                        _uiState.update { it.copy(holdingFirewood = false) }
                        storage.saveHoldingFirewood(false)
                        saveCurrentCheckpoint()
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Agregaste la leña a la estufa. Si necesitas más, vuelve al cobertizo por ella."))
                        )
                    }
                    else -> {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "El fuego arde estable detrás de la puertita cerrada."))
                        )
                    }
                }
                return
            }

            InteractableId.CABIN_KITCHEN_OVEN -> {
                audio.playCoffeeOrStove()
                when {
                    pr.nightShiftStage == NightShiftStage.N2_PUT_IN_OVEN && pr.n2CasserolePrepped -> {
                        _uiState.update {
                            it.copy(
                                prologue = it.prologue.copy(
                                    n2CasseroleInOven = true,
                                    nightShiftStage = NightShiftStage.N2_WATCH_PC_VIDEOS
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(Night2FinaleScript.casseroleInOvenLines())
                    }
                    pr.nightShiftStage == NightShiftStage.N2_TAKE_FROM_OVEN && pr.n2ConnorGoodnightDone -> {
                        _uiState.update {
                            it.copy(
                                prologue = it.prologue.copy(
                                    n2CasseroleBaked = true,
                                    nightShiftStage = NightShiftStage.N2_EAT_ON_BED
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(Night2FinaleScript.tookCasseroleFromOvenLines())
                    }
                    pr.n2CasseroleInOven && !pr.n2CasseroleBaked -> {
                        showToast("La lasaña se está horneando. Revisa la computadora mientras tanto.")
                    }
                    else -> {
                        showToast("Estufa y horno de cocina — listos para hornear")
                    }
                }
                return
            }

            InteractableId.FRIDGE -> {
                audio.playInteractConfirm()
                if (pr.nightShiftStage == NightShiftStage.N3_LASAGNA_FRIDGE && !pr.n3LasagnaTaken) {
                    _uiState.update {
                        it.copy(
                            holdingLasagna = true,
                            prologue = it.prologue.copy(
                                n3LasagnaTaken = true,
                                nightShiftStage = NightShiftStage.N3_LASAGNA_MICROWAVE
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Night3FinaleScript.takeLasagnaFromFridgeLines())
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N2_COOK_FRIDGE && !pr.n2CasserolePrepped) {
                    _uiState.update { it.copy(showCasserolePrep = true) }
                    return
                }
                val (lines, nextProgress) = CabinMap.buildDialogueFor(id, s.progress)
                _uiState.update { it.copy(progress = nextProgress) }
                enqueueDialogue(lines)
                return
            }

            InteractableId.CABIN_MICROWAVE -> {
                when (pr.nightShiftStage) {
                    NightShiftStage.N3_LASAGNA_MICROWAVE -> {
                        audio.playSwitchClick()
                        _uiState.update {
                            it.copy(
                                holdingLasagna = false,
                                microwaveTimer = 18f,
                                prologue = it.prologue.copy(
                                    n3LasagnaInMicrowave = true,
                                    nightShiftStage = NightShiftStage.N3_MICROWAVE_WAIT
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(Night3FinaleScript.putLasagnaInMicrowaveLines())
                    }
                    NightShiftStage.N3_MICROWAVE_WAIT -> {
                        audio.playSwitchClick()
                        showToast("Calentando lasaña (${s.microwaveTimer.toInt()}s) — prueba plague.exe en la PC")
                    }
                    NightShiftStage.N3_TAKE_LASAGNA -> {
                        audio.playInteractConfirm()
                        _uiState.update {
                            it.copy(
                                holdingLasagna = true,
                                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_EAT_LASAGNA_BED)
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(Night3FinaleScript.takeHotLasagnaLines())
                    }
                    else -> {
                        audio.playSwitchClick()
                        showToast("Microondas de la cabaña — listo para recalentar comida")
                    }
                }
                return
            }

            InteractableId.CABIN_SINK -> {
                if (pr.nightShiftStage == NightShiftStage.N3_DISH_IN_SINK) {
                    audio.playWaterFlow()
                    _uiState.update {
                        it.copy(
                            holdingDirtyDish = false,
                            prologue = it.prologue.copy(
                                n3DishInSink = true,
                                nightShiftStage = NightShiftStage.N3_SILAS_NEED_WOOD
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Night3SilasScript.dishInSinkNeedFirewoodLines()) {
                        showToast("Baja al cobertizo por más leña para la chimenea")
                    }
                } else {
                    audio.playSwitchClick()
                    showToast("Lavamanos de la cabaña")
                }
                return
            }

            InteractableId.CABIN_GAS_CAN -> {
                if (!pr.hasGasCan) {
                    audio.playInteractConfirm()
                    _uiState.update { st ->
                        val up = st.prologue.copy(hasGasCan = true)
                        st.copy(
                            prologue = up,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(NightShiftScript.pickupGasCanLines())
                }
                return
            }

            InteractableId.CABIN_MATCHES -> {
                if (!pr.hasMatches) {
                    audio.playInteractConfirm()
                    _uiState.update { st ->
                        val up = st.prologue.copy(hasMatches = true)
                        st.copy(
                            prologue = up,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(NightShiftScript.pickupMatchesLines())
                }
                return
            }

            InteractableId.CABIN_COMPASS -> {
                if (!pr.hasCompass) {
                    audio.playInteractConfirm()
                    _uiState.update { st ->
                        val up = st.prologue.copy(hasCompass = true)
                        st.copy(
                            prologue = up,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(NightShiftScript.pickupCompassLines())
                }
                return
            }

            InteractableId.CABIN_BINOCULARS -> {
                if (!pr.hasBinoculars) {
                    audio.playInteractConfirm()
                    _uiState.update { st ->
                        val up = st.prologue.copy(hasBinoculars = true)
                        st.copy(
                            prologue = up,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(NightShiftScript.pickupBinocularsLines())
                }
                return
            }

            InteractableId.CABIN_WIND_METER -> {
                audio.playInteractConfirm()
                if (!pr.hasWindMeter) {
                    _uiState.update { st ->
                        val up = st.prologue.copy(hasWindMeter = true)
                        st.copy(
                            prologue = up,
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, st.equippedItemId)
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Medidor de aire guardado en la mochila — úsalo desde ahí")
                } else {
                    _uiState.update { it.copy(showWindMeter = true) }
                }
                return
            }

            InteractableId.CABIN_THERMOMETER -> {
                audio.playInteractConfirm()
                _uiState.update { it.copy(showThermometer = true) }
                return
            }

            InteractableId.WINDOW_NORTH -> {
                if (pr.nightShiftStage == NightShiftStage.DAY2_LOOK_SMOKE) {
                    audio.playInteractConfirm()
                    _uiState.update { it.copy(showBinocularsSmoke = true) }
                    return
                }
                if (pr.hasBinoculars) {
                    audio.playInteractConfirm()
                    _uiState.update { it.copy(showBinocularsSky = true) }
                    return
                }
                val (lines, nextProgress) = CabinMap.buildDialogueFor(id, s.progress)
                _uiState.update { it.copy(progress = nextProgress) }
                enqueueDialogue(lines)
                return
            }

            InteractableId.BED -> {
                if (pr.nightShiftStage == NightShiftStage.FIN_STAND_UP_RADIO) {
                    audio.playSwitchClick()
                    _uiState.update {
                        it.copy(
                            lyingInBed = false,
                            sleepyEffect = false,
                            playerX = 162f,
                            playerY = 112f,
                            facing = Direction.RIGHT,
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_CONNOR_RADIO_CALL)
                        )
                    }
                    saveCurrentCheckpoint()
                    showToast("Ve a la radio CB (funciona sin luz)")
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.FIN_HIDE_UNDER_BED) {
                    audio.playSwitchClick()
                    inputX = 0f
                    inputY = 0f
                    _uiState.update { it.copy(showUnderBedMic = true, underBedForced = true, isSprinting = false) }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_EAT_LASAGNA_BED && !pr.n3LasagnaEaten) {
                    audio.playInteractConfirm()
                    _uiState.update { it.copy(showEatLasagna = true) }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N2_EAT_ON_BED && pr.n2CasseroleBaked && !pr.n2CasseroleEaten) {
                    audio.playInteractConfirm()
                    _uiState.update { it.copy(showEatCasserole = true) }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N5_TURN_OFF_LIGHT_SLEEP) {
                    if (s.progress.lightsOn) {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo apagar la luz antes de irme a dormir."))
                        )
                    } else {
                        audio.playSwitchClick()
                        _uiState.update {
                            it.copy(
                                showN5MonologueCard = true,
                                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N5_MONOLOGUE_CARD)
                            )
                        }
                        saveCurrentCheckpoint()
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_GO_TO_SLEEP) {
                    audio.playSwitchClick()
                    _uiState.update {
                        it.copy(
                            showNoche3Card = true,
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_NOCHE3_CARD)
                        )
                    }
                    saveCurrentCheckpoint()
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N2_LIGHTS_OFF_SLEEP) {
                    if (s.progress.lightsOn) {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo apagar la luz antes de irme a dormir."))
                        )
                    } else {
                        audio.playSwitchClick()
                        _uiState.update {
                            it.copy(
                                clockLabel = "2:27 AM",
                                showEnding227 = true,
                                prologue = it.prologue.copy(
                                    n2Ending227Reached = true,
                                    nightShiftStage = NightShiftStage.N2_ENDING_227
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.FREE_ROAM_SLEEP) {
                    if (s.progress.lightsOn) {
                        enqueueDialogue(
                            listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo apagar la luz antes de acostarme a dormir."))
                        )
                    } else {
                        audio.playSwitchClick()
                        _uiState.update {
                            it.copy(
                                clockLabel = "3:26 AM",
                                showSleep326 = true,
                                prologue = it.prologue.copy(
                                    asleep326 = true,
                                    nightShiftStage = NightShiftStage.ASLEEP_326
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.WAKE_BACK_TO_BED) {
                    audio.playSwitchClick()
                    _uiState.update {
                        it.copy(
                            showNoche2Card = true,
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.NOCHE_2_CARD)
                        )
                    }
                    saveCurrentCheckpoint()
                    return
                }
                val (lines, nextProgress) = CabinMap.buildDialogueFor(id, s.progress)
                _uiState.update { it.copy(progress = nextProgress) }
                enqueueDialogue(lines)
                return
            }

            InteractableId.COFFEE_MAKER -> {
                if (pr.nightShiftStage == NightShiftStage.DAY2_PUT_MUG) {
                    audio.playInteractConfirm()
                    _uiState.update {
                        it.copy(
                            holdingCoffeeMug = false,
                            prologue = it.prologue.copy(
                                day2MugPlaced = true,
                                nightShiftStage = NightShiftStage.DAY2_CONNOR_RADIO
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Day2Script.day2PutMugLines()) {
                        showToast("Siéntate en la silla para contestar la radio")
                    }
                    return
                }
                val (lines, nextProgress) = CabinMap.buildDialogueFor(id, s.progress)
                audio.playCoffeeOrStove()
                _uiState.update { it.copy(progress = nextProgress) }
                enqueueDialogue(lines)
                return
            }

            InteractableId.RADIO_DESK -> {
                if (pr.nightShiftStage == NightShiftStage.FIN_STAND_UP_RADIO ||
                    pr.nightShiftStage == NightShiftStage.FIN_CONNOR_RADIO_CALL
                ) {
                    audio.playRadioSquelch()
                    _uiState.update {
                        it.copy(
                            lyingInBed = false,
                            sleepyEffect = false,
                            sittingAtDesk = true,
                            playerX = 191f,
                            playerY = 104f,
                            facing = Direction.UP,
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.FIN_CONNOR_RADIO_CALL)
                        )
                    }
                    enqueueDialogue(Night6FinaleScript.connorRadioStartLines()) {
                        showChoice(Night6FinaleScript.CONNOR_FIN_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.WAKE_CHECK_RADIO) {
                    audio.playRadioSquelch()
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(
                                wakeRadioChecked = true,
                                nightShiftStage = NightShiftStage.WAKE_PEE_BALCONY
                            )
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Day2Script.wakeRadioStaticOnlyLines()) {
                        showToast("Sal por la puerta para hacer pipi desde arriba")
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.DAY2_PUT_MUG) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero voy a dejar la taza en el trastero.")))
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.DAY2_CONNOR_RADIO) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true) }
                    enqueueDialogue(Day2Script.day2ConnorRadioStartLines()) {
                        showChoice(Day2Script.DAY2_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.GC_RETURN_RADIO_DEBRIEF) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true) }
                    enqueueDialogue(GoldCreekScript.connorFinalStartLines()) {
                        showChoice(GoldCreekScript.FINAL_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N2_CONNOR_FINAL_CALL) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true) }
                    enqueueDialogue(Night2FinaleScript.connorBedtimeStartLines()) {
                        showChoice(Night2FinaleScript.N2_CONNOR_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_CALL_CONNOR) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true) }
                    enqueueDialogue(Night3Script.radioStaticLine()) {
                        showChoice(Night3Script.N3_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_SILAS_RADIO_CALL) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true, playerX = 191f, playerY = 104f, facing = Direction.UP) }
                    enqueueDialogue(Night3SilasScript.connorSilasCallStartLines()) {
                        showChoice(Night3SilasScript.SILAS_RADIO_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_ENTER_FOR_RADIO) {
                    audio.playRadioSquelch()
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_CLOSE_DOOR_FOR_HIKER)
                        )
                    }
                    saveCurrentCheckpoint()
                    enqueueDialogue(Night3HikerScript.unknownInitialCallLines()) {
                        showToast("Cierra la puerta principal antes de sentarte")
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_CLOSE_DOOR_FOR_HIKER) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero voy a cerrar la puerta principal antes de sentarme.", mood = PortraitMood.CONCERNED)))
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_HIKER_CALL) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true) }
                    enqueueDialogue(Night3HikerScript.unknownAfterDoorLines()) {
                        showChoice(Night3HikerScript.HIKER_CHOICE_1)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_CHECK_MAP) {
                    if (!pr.n3MapCheckedForHiker) {
                        enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo revisar Ironbark Trail Map en la computadora.", mood = PortraitMood.CONCERNED)))
                    } else {
                        _uiState.update {
                            it.copy(
                                sittingAtDesk = true,
                                prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_HIKER_FINAL_CALL)
                            )
                        }
                        audio.playRadioSquelch()
                        enqueueDialogue(Night3HikerScript.hikerAfterMapPrompt()) {
                            showChoice(Night3HikerScript.HIKER_CHOICE_7)
                        }
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_HIKER_FINAL_CALL) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true) }
                    enqueueDialogue(Night3HikerScript.hikerAfterMapPrompt()) {
                        showChoice(Night3HikerScript.HIKER_CHOICE_7)
                    }
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.N3_HIKER_ENDING) {
                    enqueueDialogue(Night3HikerScript.radioDeadSilenceLines())
                    return
                }
                if (pr.nightShiftStage == NightShiftStage.DAY2_SMOKE_SPOTTED) {
                    audio.playRadioSquelch()
                    _uiState.update { it.copy(sittingAtDesk = true) }
                    enqueueDialogue(GoldCreekScript.connorWhiteSmokeStartLines()) {
                        showChoice(GoldCreekScript.WHITE_SMOKE_CHOICE_1)
                    }
                    return
                }
                if (!s.progress.lightsOn || !pr.suitcaseDropped || !pr.doorClosed) {
                    val msg = when {
                        !s.progress.lightsOn -> "Primero enciende la luz junto a la puerta."
                        !pr.suitcaseDropped -> "Primero deja tu maleta en el suelo junto a la cama."
                        else -> "Primero cierra la puerta principal."
                    }
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", msg)))
                    return
                }
                audio.playRadioSquelch()
                when {
                    !pr.radioStaticHeard -> {
                        _uiState.update {
                            it.copy(
                                sittingAtDesk = true,
                                prologue = it.prologue.copy(
                                    radioStaticHeard = true,
                                    towerArrivalStage = TowerArrivalStage.COMPUTER_UPDATE
                                )
                            )
                        }
                        saveCurrentCheckpoint()
                        enqueueDialogue(TowerArrivalScript.radioFirstStaticLines()) {
                            _uiState.update { it.copy(sittingAtDesk = false) }
                            showToast("Ahora revisa la computadora en el escritorio")
                        }
                    }
                    pr.rainbowUnlocked && !pr.connorCallDone -> {
                        _uiState.update { it.copy(sittingAtDesk = true) }
                        triggerConnorRadioCall()
                    }
                    pr.nightShiftStage == NightShiftStage.CONNOR_ASK_FIRE -> {
                        enqueueDialogue(NightShiftScript.connorAskFireLines())
                    }
                    pr.nightShiftStage == NightShiftStage.REPLY_REPORT -> {
                        _uiState.update { it.copy(sittingAtDesk = true) }
                        showChoice(NightShiftScript.REPORT_REPLY_CHOICE)
                    }
                    pr.nightShiftStage == NightShiftStage.CONNOR_GOODNIGHT && !pr.goodnightDone -> {
                        _uiState.update { it.copy(sittingAtDesk = true) }
                        enqueueDialogue(NightShiftScript.connorGoodnightAlertLines()) {
                            showChoice(NightShiftScript.GOODNIGHT_CHOICE_1)
                        }
                    }
                    else -> {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.NARRATOR,
                                    speakerName = "RADIO CB — CANAL 4",
                                    text = "*kssht...* Canal despejado. Torre 12 en espera.",
                                    soundCue = "[Estática suave]"
                                )
                            )
                        )
                    }
                }
                return
            }

            InteractableId.CABIN_COMPUTER -> {
                if (pr.n5PowerOutageActive) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "La computadora no enciende sin energía. Primero debo revisar el generador P 2500.")))
                    return
                }
                if (!pr.radioStaticHeard) {
                    enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero debo encender la luz, dejar mi maleta, cerrar la puerta y probar la radio."))
                    )
                    return
                }
                audio.playInteractConfirm()
                val startMode = when {
                    !pr.rainbowUpdated -> RainbowScreenMode.OLD_TERMINAL
                    !pr.rainbowUnlocked -> RainbowScreenMode.LOGIN
                    else -> RainbowScreenMode.DESKTOP
                }
                _uiState.update {
                    it.copy(
                        sittingAtDesk = true,
                        showRainbowComputer = true,
                        rainbowMode = startMode,
                        passwordError = null
                    )
                }
                return
            }

            InteractableId.PARK_MAP -> {
                audio.playInteractConfirm()
                _uiState.update {
                    it.copy(
                        showRulesBoard = true,
                        progress = it.progress.copy(mapChecked = true)
                    )
                }
                return
            }

            InteractableId.CABIN_BEAR_SPRAY -> {
                if (pr.hasBearSpray) {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya llevo el aerosol contra osos en mi cinturón.")))
                } else if (pr.nightShiftStage == NightShiftStage.GC_TAKE_BEAR_SPRAY || pr.gcConnorDone) {
                    audio.playInteractConfirm()
                    _uiState.update { st ->
                        val up = st.prologue.copy(
                            hasBearSpray = true,
                            nightShiftStage = NightShiftStage.GC_GO_GOLD_CREEK
                        )
                        st.copy(
                            prologue = up,
                            equippedItemId = "bear_spray",
                            inventory = buildInventory(st.flashlightOn, st.progress, up, st.droppedItems, "bear_spray")
                        )
                    }
                    storage.saveItemState("bear_spray", _uiState.value.droppedItems)
                    saveCurrentCheckpoint()
                    enqueueDialogue(GoldCreekScript.pickupBearSprayLines()) {
                        showToast("Sal de la torre y toma Gold Creek Trail a la derecha")
                    }
                } else {
                    enqueueDialogue(listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Es un aerosol contra osos reglamentario. Lo llevaré si tengo que salir al bosque.")))
                }
                return
            }

            else -> {
                val (lines, nextProgress) = CabinMap.buildDialogueFor(id, s.progress)
                when (id) {
                    InteractableId.STOVE, InteractableId.COFFEE_MAKER -> audio.playCoffeeOrStove()
                    else -> audio.playInteractConfirm()
                }
                val routineJustFinished = s.progress.completedRoutineCount < 4 && nextProgress.completedRoutineCount == 4
                val clock = when {
                    nextProgress.nightMood -> "23:48"
                    else -> s.clockLabel
                }
                _uiState.update {
                    it.copy(
                        progress = nextProgress,
                        clockLabel = clock,
                        routineCompleteBanner = routineJustFinished || it.routineCompleteBanner,
                        inventory = buildInventory(it.flashlightOn, nextProgress, it.prologue, it.droppedItems, it.equippedItemId)
                    )
                }
                saveCurrentCheckpoint()
                enqueueDialogue(lines)
                if (routineJustFinished) showToast("Rutina del Acto 1 completada ✓")
            }
        }
    }

    private fun transitionToScene(
        nextScene: SceneId,
        spawnX: Float,
        spawnY: Float,
        facing: Direction,
        clock: String,
        after: (() -> Unit)? = null
    ) {
        fadeJob?.cancel()
        inputX = 0f
        inputY = 0f
        fadeJob = viewModelScope.launch {
            for (step in 1..6) {
                _uiState.update { it.copy(sceneFadeAlpha = step / 6f) }
                delay(28L)
            }
            val isDrive = nextScene == SceneId.PROLOGUE_DRIVE_DAY || nextScene == SceneId.PROLOGUE_DRIVE_NIGHT
            audio.setEngineMode(isDrive)
            if (nextScene != SceneId.PROLOGUE_DINER) {
                barbaraTimerJob?.cancel()
            }
            _uiState.update { st ->
                st.copy(
                    scene = nextScene,
                    playerX = spawnX,
                    playerY = spawnY,
                    facing = facing,
                    isMoving = false,
                    nearbyInteractable = null,
                    clockLabel = clock,
                    sittingAtBooth = false,
                    drivingInLot = false,
                    trafficVehicles = emptyList(),
                    barbaraX = if (nextScene == SceneId.PROLOGUE_DINER) 192f else st.barbaraX,
                    barbaraY = if (nextScene == SceneId.PROLOGUE_DINER) 66f else st.barbaraY,
                    barbaraTargetX = if (nextScene == SceneId.PROLOGUE_DINER) 192f else st.barbaraTargetX,
                    barbaraTargetY = if (nextScene == SceneId.PROLOGUE_DINER) 66f else st.barbaraTargetY,
                    chiefVisible = nextScene == SceneId.PROLOGUE_RANGER_OFFICE && st.prologue.chiefScareDone,
                    flashlightOn = if (nextScene == SceneId.PROLOGUE_TOWER_BASE && st.prologue.hasFlashlight) true else st.flashlightOn
                )
            }
            saveCurrentCheckpoint()
            for (step in 5 downTo 0) {
                _uiState.update { it.copy(sceneFadeAlpha = step / 6f) }
                delay(28L)
            }
            after?.invoke()
        }
    }

    fun advanceDialogue() {
        val s = _uiState.value
        val current = s.activeDialogue ?: return
        if (!s.dialogueFullyRevealed) {
            typewriterJob?.cancel()
            _uiState.update { it.copy(dialogueCharsShown = current.text.length, dialogueFullyRevealed = true) }
            return
        }
        if (dialogueQueue.isNotEmpty()) {
            showNextDialogueLine()
        } else {
            typewriterJob?.cancel()
            val callback = onDialogueComplete
            onDialogueComplete = null
            _uiState.update { it.copy(activeDialogue = null, dialogueCharsShown = 0, dialogueFullyRevealed = false) }
            callback?.invoke()
        }
    }

    fun stepSimulation(dtSec: Float): Float {
        val clampedDt = dtSec.coerceIn(0f, 0.05f)
        timeSec += clampedDt

        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING || s.scene == SceneId.PROLOGUE_INTRO) return timeSec

        // Decay jumpscare flash, screen shake, bear spray mist, shed window shadow & Night 3 shadows
        if (s.screenShake > 0.01f || s.scareFlashAlpha > 0.01f || s.sprayMistTimer > 0.01f ||
            s.shedShadowTimer > 0.01f || s.windowShadowTimer > 0.01f || s.billyShadowTimer > 0.01f ||
            s.silasShadowTimer > 0.01f
        ) {
            _uiState.update {
                it.copy(
                    screenShake = (it.screenShake - clampedDt * 2.8f).coerceAtLeast(0f),
                    scareFlashAlpha = (it.scareFlashAlpha - clampedDt * 3.2f).coerceAtLeast(0f),
                    sprayMistTimer = (it.sprayMistTimer - clampedDt).coerceAtLeast(0f),
                    shedShadowTimer = (it.shedShadowTimer - clampedDt).coerceAtLeast(0f),
                    windowShadowTimer = (it.windowShadowTimer - clampedDt).coerceAtLeast(0f),
                    billyShadowTimer = (it.billyShadowTimer - clampedDt).coerceAtLeast(0f),
                    silasShadowTimer = (it.silasShadowTimer - clampedDt).coerceAtLeast(0f)
                )
            }
        }
        // Night 3: Silas walks away toward the left forest edge, darkening back into a shadow silhouette
        if (s.silasVisible && s.silasLeaving) {
            val nextX = s.silasX - 36f * clampedDt
            val nextDark = ((172f - nextX) / 110f).coerceIn(0f, 1f)
            if (nextX <= 28f) {
                _uiState.update {
                    it.copy(
                        silasVisible = false,
                        silasLeaving = false,
                        silasX = 28f,
                        silasFadeDarkness = 1f
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        silasX = nextX,
                        silasFadeDarkness = nextDark
                    )
                }
            }
        }
        // Night 3: countdown while the horned shadow stares in through the north window
        if (s.prologue.nightShiftStage == NightShiftStage.N3_WAIT_HORNED_SHADOW &&
            s.hornedShadowVisible && !s.showDiscoveredGameOver && s.activeDialogue == null
        ) {
            val nextTimer = (s.hornedShadowTimer - clampedDt).coerceAtLeast(0f)
            if (nextTimer <= 0f) {
                _uiState.update {
                    it.copy(
                        hornedShadowVisible = false,
                        hornedShadowTimer = 0f,
                        prologue = it.prologue.copy(nightShiftStage = NightShiftStage.N3_OPEN_DOOR_SKULL)
                    )
                }
                saveCurrentCheckpoint()
                enqueueDialogue(Night3Script.hornedShadowLeftLines()) {
                    showToast("Abre la puerta principal para revisar afuera")
                }
            } else {
                _uiState.update { it.copy(hornedShadowTimer = nextTimer) }
            }
        }
        // Night 3: Hiker broadcasts worried lines over the radio while Jack views Ironbark Trail Map
        if (s.showRainbowComputer && s.rainbowMode == RainbowScreenMode.TRAIL_MAP &&
            s.hikerMapRadioStep in 1..2
        ) {
            val next = (s.hikerMapRadioTimer - clampedDt).coerceAtLeast(0f)
            if (next <= 0f) {
                audio.playRadioSquelch()
                _uiState.update {
                    it.copy(
                        hikerMapRadioStep = it.hikerMapRadioStep + 1,
                        hikerMapRadioTimer = 4.2f
                    )
                }
            } else {
                _uiState.update { it.copy(hikerMapRadioTimer = next) }
            }
        }

        // Night 3: microwave heating timer (finishes automatically if player waits, or instantly on exiting plague.exe)
        if (s.prologue.nightShiftStage == NightShiftStage.N3_MICROWAVE_WAIT &&
            !s.showRainbowComputer && s.activeDialogue == null
        ) {
            val next = (s.microwaveTimer - clampedDt).coerceAtLeast(0f)
            if (next <= 0f) {
                audio.playMicrowaveDing()
                _uiState.update {
                    it.copy(
                        microwaveTimer = 0f,
                        prologue = it.prologue.copy(
                            n3LasagnaReady = true,
                            nightShiftStage = NightShiftStage.N3_TAKE_LASAGNA
                        )
                    )
                }
                saveCurrentCheckpoint()
                enqueueDialogue(Night3FinaleScript.lasagnaReadyLines())
            } else {
                _uiState.update { it.copy(microwaveTimer = next) }
            }
        }

        // Highway driving scenes scroll smoothly with player speed + lane steering + live traffic!
        if (s.scene == SceneId.PROLOGUE_DRIVE_DAY || s.scene == SceneId.PROLOGUE_DRIVE_NIGHT) {
            val isCreditsDrive = s.showFinCreditsDrive || s.showFinByCard ||
                s.prologue.nightShiftStage == NightShiftStage.FIN_DRIVE_CREDITS ||
                s.prologue.nightShiftStage == NightShiftStage.FIN_BY_CARD
            if (isCreditsDrive) {
                val calmScroll = (s.driveScroll + 108f * clampedDt) % 100000f
                _uiState.update {
                    it.copy(
                        driveScroll = calmScroll,
                        driveSpeed = 108f,
                        driveLaneOffset = 30f,
                        truckActive = false,
                        trafficVehicles = emptyList()
                    )
                }
                return timeSec
            }
            val approachingDiner = s.scene == SceneId.PROLOGUE_DRIVE_DAY && s.prologue.sawDinerSign
            val targetSpeed = when {
                approachingDiner && s.dinerApproachY >= 40f -> 0f
                approachingDiner -> 95f
                else -> (155f - inputY * 72f).coerceIn(85f, 235f)
            }
            val newSpeed = s.driveSpeed + (targetSpeed - s.driveSpeed) * (clampedDt * 4f).coerceAtMost(1f)
            val scrollStep = newSpeed * clampedDt
            val newScroll = (s.driveScroll + scrollStep) % 100000f
            val nextDinerY = if (approachingDiner) {
                (s.dinerApproachY + scrollStep).coerceAtMost(44f)
            } else -180f
            val minLane = if (s.truckActive) 22f else 10f
            val newLane = (s.driveLaneOffset + inputX * 76f * clampedDt).coerceIn(minLane, 48f)
            var nextTruckActive = s.truckActive
            var nextTruckY = s.truckY
            if (s.truckActive) {
                nextTruckY += 350f * clampedDt
                if (nextTruckY > 480f) {
                    nextTruckActive = false
                    nextTruckY = -180f
                }
            }

            trafficSpawnTimer += clampedDt
            val traffic = s.trafficVehicles.mapNotNull { v ->
                val ny = v.y + v.speed * clampedDt
                if (ny in -90f..360f) v.copy(y = ny) else null
            }.toMutableList()
            val canSpawnOncoming = traffic.none { it.y < 90f }
            if (trafficSpawnTimer > 2.6f && traffic.size < 2 && canSpawnOncoming && !s.truckActive) {
                trafficSpawnTimer = 0f
                val isCamper = (timeSec * 7).toInt() % 3 == 0
                val colors = intArrayOf(0xFF426D96.toInt(), 0xFF9C473D.toInt(), 0xFFD9CEB6.toInt(), 0xFF6B7866.toInt())
                traffic.add(
                    TrafficVehicle(
                        x = 182f,
                        y = -54f,
                        speed = 138f,
                        isCamper = isCamper,
                        color = colors[(traffic.size + (timeSec * 5).toInt()).mod(colors.size)]
                    )
                )
            }

            _uiState.update {
                it.copy(
                    driveScroll = newScroll,
                    driveSpeed = newSpeed,
                    driveLaneOffset = newLane,
                    truckActive = nextTruckActive,
                    truckY = nextTruckY,
                    dinerApproachY = nextDinerY,
                    trafficVehicles = traffic
                )
            }
            return timeSec
        }

        // Exterior diner parking lot live highway traffic & camper parking drive!
        if (s.scene == SceneId.PROLOGUE_DINER_EXTERIOR) {
            trafficSpawnTimer += clampedDt
            val traffic = s.trafficVehicles.mapNotNull { v ->
                val nx = v.x + v.speed * clampedDt
                if (nx in -100f..580f) v.copy(x = nx) else null
            }.toMutableList()
            if (trafficSpawnTimer > 1.8f && traffic.size < 4) {
                trafficSpawnTimer = 0f
                val goRight = ((timeSec * 5).toInt() % 2 == 0)
                val isCamper = ((timeSec * 3).toInt() % 3 == 0)
                val colors = intArrayOf(0xFF426D96.toInt(), 0xFF9C473D.toInt(), 0xFFE5DAC2.toInt(), 0xFF5D7860.toInt())
                traffic.add(
                    TrafficVehicle(
                        x = if (goRight) -70f else 550f,
                        y = if (goRight) 258f else 230f,
                        speed = if (goRight) 88f else -96f,
                        isCamper = isCamper,
                        color = colors[(traffic.size + (timeSec * 7).toInt()).mod(colors.size)]
                    )
                )
            }
            if (s.drivingInLot) {
                val frozen = s.activeDialogue != null || s.activeChoice != null
                val vx = if (!frozen) inputX * 86f * clampedDt else 0f
                val vy = if (!frozen) inputY * 68f * clampedDt else 0f
                val nx = (s.camperLotX + vx).coerceIn(72f, 408f)
                val ny = (s.camperLotY + vy).coerceIn(114f, 196f)
                _uiState.update { it.copy(camperLotX = nx, camperLotY = ny, trafficVehicles = traffic) }
                return timeSec
            } else {
                _uiState.update { it.copy(trafficVehicles = traffic) }
            }
        }

        // Ranger entrance camper parking drive!
        if (s.scene == SceneId.PROLOGUE_RANGER_OUTSIDE && s.drivingInLot) {
            val frozen = s.activeDialogue != null || s.activeChoice != null
            val vx = if (!frozen) inputX * 84f * clampedDt else 0f
            val vy = if (!frozen) inputY * 68f * clampedDt else 0f
            val nx = (s.camperLotX + vx).coerceIn(78f, 404f)
            val ny = (s.camperLotY + vy).coerceIn(138f, 196f)
            _uiState.update { it.copy(camperLotX = nx, camperLotY = ny) }
            return timeSec
        }

        // Route Bárbara strictly around the right end of DINER_COUNTER (right=294f, aisle=306f, back=64f, front=124f)
        if (s.scene == SceneId.PROLOGUE_DINER) {
            val goalDist = sqrt(
                (s.barbaraTargetX - s.barbaraX) * (s.barbaraTargetX - s.barbaraX) +
                    (s.barbaraTargetY - s.barbaraY) * (s.barbaraTargetY - s.barbaraY)
            )
            if (goalDist > 1.5f) {
                val (wpX, wpY) = when {
                    s.barbaraY < 100f && s.barbaraTargetY >= 100f -> {
                        if (s.barbaraX < 304f) 306f to 64f else 306f to 124f
                    }
                    s.barbaraY >= 100f && s.barbaraTargetY < 100f -> {
                        when {
                            s.barbaraY > 128f -> s.barbaraX to 124f
                            s.barbaraX < 304f -> 306f to 124f
                            else -> 306f to 64f
                        }
                    }
                    s.barbaraY >= 100f && abs(s.barbaraX - s.barbaraTargetX) > 4f -> {
                        if (s.barbaraY > 128f || s.barbaraY < 120f) s.barbaraX to 124f else s.barbaraTargetX to 124f
                    }
                    else -> s.barbaraTargetX to s.barbaraTargetY
                }
                val dx = wpX - s.barbaraX
                val dy = wpY - s.barbaraY
                val dist = sqrt(dx * dx + dy * dy)
                if (dist > 0.5f) {
                    val step = (128f * clampedDt).coerceAtMost(dist)
                    _uiState.update {
                        it.copy(
                            barbaraX = it.barbaraX + (dx / dist) * step,
                            barbaraY = it.barbaraY + (dy / dist) * step
                        )
                    }
                }
            }
        }

        // Rotate subtle ambient cue inside Tower 11 cabin
        if (s.scene == SceneId.TOWER_CABIN) {
            ambientCycleTimer += clampedDt
            if (ambientCycleTimer > 9.5f) {
                ambientCycleTimer = 0f
                ambientIdx = (ambientIdx + 1) % CabinMap.ambientCues.size
                if (s.activeDialogue == null) showAmbientCue(CabinMap.ambientCues[ambientIdx])
            }
        }

        // Smoothly walk Billy inside his office toward his computer/door target
        if (s.scene == SceneId.PROLOGUE_RANGER_OFFICE && s.chiefVisible) {
            val dx = s.chiefTargetX - s.chiefX
            val dy = s.chiefTargetY - s.chiefY
            val dist = sqrt(dx * dx + dy * dy)
            if (dist > 1.5f) {
                val step = (56f * clampedDt).coerceAtMost(dist)
                _uiState.update {
                    it.copy(
                        chiefX = it.chiefX + (dx / dist) * step,
                        chiefY = it.chiefY + (dy / dist) * step
                    )
                }
            }
        }

        val frozen = s.activeDialogue != null || s.activeChoice != null || s.sittingAtBooth ||
            s.sittingAtDesk || s.lyingInBed || s.showRulesBoard || s.showRainbowComputer || s.showMissingBoard ||
            s.showWindMeter || s.showThermometer || s.showBinocularsSky || s.showSleep326 ||
            s.showNoche2Card || s.showBinocularsShadows || s.showCameraViewfinder || s.showBinocularsSmoke ||
            s.showKaylaPhone || s.show837Card || s.showEnding907 ||
            s.showFinMonologueCard || s.showFinTime234Card || s.showCultBinoculars || s.showCultCamera ||
            s.showUnderBedMic || s.showOuthouseHideMic || s.showFinCaughtGameOver ||
            s.showFinEpilogue1 || s.showFinEpilogue2 || s.showFinEpilogue3 ||
            s.showFinCreditsDrive || s.showFinByCard || s.showFinEndBlackMenu ||
            s.showTimeCardText != null
        val rawX = if (!frozen) inputX else 0f
        val rawY = if (!frozen) inputY else 0f
        val moving = abs(rawX) > 0.08f || abs(rawY) > 0.08f

        var nx = s.playerX
        var ny = s.playerY
        var nFacing = s.facing

        val floor = floorForScene(s.scene)
        val colliders = collidersForScene(s.scene)

        if (moving) {
            val speed = when {
                s.isSprinting && !s.isStealth -> 138f
                s.isStealth -> 46f
                else -> 82f
            }
            val len = sqrt(rawX * rawX + rawY * rawY).coerceAtLeast(1f)
            val vx = (rawX / len) * speed * clampedDt
            val vy = (rawY / len) * speed * clampedDt

            val tryX = (nx + vx).coerceIn(floor.x + 6f, floor.right - 6f)
            if (!collidesAt(tryX, ny, colliders)) nx = tryX

            val tryY = (ny + vy).coerceIn(floor.y + 4f, floor.bottom - 4f)
            if (!collidesAt(nx, tryY, colliders)) ny = tryY

            nFacing = if (abs(rawX) > abs(rawY)) {
                if (rawX < 0f) Direction.LEFT else Direction.RIGHT
            } else {
                if (rawY < 0f) Direction.UP else Direction.DOWN
            }

            footstepTimer += clampedDt
            val stepInterval = when {
                s.isSprinting && !s.isStealth -> 0.17f
                s.isStealth -> 0.42f
                else -> 0.27f
            }
            if (footstepTimer >= stepInterval) {
                footstepTimer = 0f
                audio.playFootstep(s.isStealth)
            }
        } else {
            footstepTimer = 0.2f
        }

        // Grand Finale chase & hide countdown ticks (paused during dialogues or overlays)
        if (!frozen) {
            when (s.prologue.nightShiftStage) {
                NightShiftStage.FIN_STAIRS_CHASE -> if (s.cultistVisible && s.scene == SceneId.PROLOGUE_TOWER_STAIRS) {
                    if (s.cultistAlertTimer > 0f) {
                        _uiState.update { it.copy(cultistAlertTimer = (it.cultistAlertTimer - clampedDt).coerceAtLeast(0f)) }
                    } else {
                        val dx = nx - s.cultistX
                        val dy = ny - s.cultistY
                        val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
                        if (dist < 15f) {
                            triggerFinCaught("El encapuchado te alcanzó en las escaleras", "base")
                            return timeSec
                        }
                        val cSpeed = 52f
                        _uiState.update {
                            it.copy(
                                cultistX = s.cultistX + (dx / dist) * cSpeed * clampedDt,
                                cultistY = s.cultistY + (dy / dist) * cSpeed * clampedDt
                            )
                        }
                    }
                }
                NightShiftStage.FIN_BASE_HIDE_OUTHOUSE -> if (s.scene == SceneId.PROLOGUE_TOWER_BASE && s.baseHideTimer > 0f) {
                    val nextT = (s.baseHideTimer - clampedDt).coerceAtLeast(0f)
                    if (nextT <= 0f) {
                        triggerFinCaught("El encapuchado te alcanzó antes de esconderte", "base")
                        return timeSec
                    } else {
                        _uiState.update { it.copy(baseHideTimer = nextT) }
                    }
                }
                NightShiftStage.FIN_BASE_RUN_CAMPER -> if (s.cultistVisible && s.scene == SceneId.PROLOGUE_TOWER_BASE) {
                    val dx = nx - s.cultistX
                    val dy = ny - s.cultistY
                    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
                    if (dist < 16f) {
                        triggerFinCaught("Te alcanzó antes de llegar al camper", "camper")
                        return timeSec
                    }
                    val cSpeed = 90f
                    _uiState.update {
                        it.copy(
                            cultistX = s.cultistX + (dx / dist) * cSpeed * clampedDt,
                            cultistY = s.cultistY + (dy / dist) * cSpeed * clampedDt
                        )
                    }
                }
                else -> {}
            }
        }

        // Trigger the Chief Ranger sudden jump-scare automatically when stepping into the office!
        if (s.scene == SceneId.PROLOGUE_RANGER_OFFICE && !s.prologue.chiefScareDone && ny < 164f && s.activeDialogue == null) {
            triggerChiefJumpScare()
        }

        val baseNearby = findNearestInteractable(nx, ny, nFacing, interactablesForScene(s.scene))
        val droppedHit = s.droppedItems
            .filter { it.scene == s.scene }
            .minByOrNull { (it.x - nx) * (it.x - nx) + (it.y - ny) * (it.y - ny) }
            ?.takeIf { (it.x - nx) * (it.x - nx) + (it.y - ny) * (it.y - ny) < 26f * 26f }
        val nearby = if (droppedHit != null) {
            Interactable(
                id = InteractableId.DROPPED_ITEM,
                label = "Recoger ${droppedHit.name}",
                kind = ActionKind.HAND,
                zone = PixelRect(droppedHit.x - 12f, droppedHit.y - 12f, 24f, 24f)
            )
        } else baseNearby
        if (nx != s.playerX || ny != s.playerY || nFacing != s.facing ||
            moving != s.isMoving || nearby?.id != s.nearbyInteractable?.id ||
            droppedHit?.itemId != s.nearbyDroppedItem?.itemId
        ) {
            _uiState.update {
                it.copy(
                    playerX = nx,
                    playerY = ny,
                    facing = nFacing,
                    isMoving = moving,
                    nearbyInteractable = nearby,
                    nearbyDroppedItem = droppedHit
                )
            }
        }
        return timeSec
    }

    private fun floorForScene(scene: SceneId): PixelRect = when (scene) {
        SceneId.PROLOGUE_DINER_EXTERIOR -> PrologueMaps.DINER_EXT_FLOOR
        SceneId.PROLOGUE_DINER -> PrologueMaps.DINER_FLOOR
        SceneId.PROLOGUE_BATHROOM -> PrologueMaps.BATH_FLOOR
        SceneId.PROLOGUE_RANGER_OUTSIDE -> PrologueMaps.RANGER_OUT_FLOOR
        SceneId.PROLOGUE_RANGER_OFFICE -> PrologueMaps.OFFICE_FLOOR
        SceneId.PROLOGUE_TRAIL_BRIDGE -> PrologueMaps.TRAIL_BRIDGE_FLOOR
        SceneId.PROLOGUE_TRAIL_CROSSROADS -> PrologueMaps.CROSSROADS_FLOOR
        SceneId.PROLOGUE_TOWER_BASE -> PrologueMaps.BASE_FLOOR
        SceneId.PROLOGUE_SHED -> ShedRenderer.SHED_FLOOR
        SceneId.PROLOGUE_TOWER_STAIRS -> TowerStairsRenderer.STAIRS_FLOOR
        SceneId.GOLD_CREEK_TRAIL -> GoldCreekRenderer.TRAIL_FLOOR
        SceneId.CAMPSITE_NIGHT -> GoldCreekRenderer.CAMP_FLOOR
        else -> PixelRect(CabinMap.FLOOR_LEFT, CabinMap.FLOOR_TOP, CabinMap.FLOOR_RIGHT - CabinMap.FLOOR_LEFT, CabinMap.FLOOR_BOTTOM - CabinMap.FLOOR_TOP)
    }

    private fun collidersForScene(scene: SceneId): List<PixelRect> = when (scene) {
        SceneId.PROLOGUE_DINER_EXTERIOR -> {
            val s = _uiState.value
            if (s.drivingInLot) {
                PrologueMaps.dinerExtColliders
            } else {
                PrologueMaps.dinerExtColliders + PixelRect(
                    x = s.camperLotX - 42f,
                    y = s.camperLotY - 12f,
                    w = 84f,
                    h = 30f
                )
            }
        }
        SceneId.PROLOGUE_DINER -> PrologueMaps.dinerColliders
        SceneId.PROLOGUE_BATHROOM -> PrologueMaps.bathColliders
        SceneId.PROLOGUE_RANGER_OUTSIDE -> PrologueMaps.rangerOutColliders
        SceneId.PROLOGUE_RANGER_OFFICE -> PrologueMaps.officeColliders
        SceneId.PROLOGUE_TRAIL_BRIDGE -> PrologueMaps.bridgeColliders
        SceneId.PROLOGUE_TRAIL_CROSSROADS -> PrologueMaps.crossroadsColliders
        SceneId.PROLOGUE_TOWER_BASE -> PrologueMaps.baseColliders
        SceneId.PROLOGUE_SHED -> ShedRenderer.shedColliders
        SceneId.PROLOGUE_TOWER_STAIRS -> TowerStairsRenderer.stairsColliders
        SceneId.GOLD_CREEK_TRAIL -> GoldCreekRenderer.TRAIL_COLLIDERS
        SceneId.CAMPSITE_NIGHT -> GoldCreekRenderer.CAMP_COLLIDERS
        else -> CabinMap.colliders
    }

    private fun interactablesForScene(scene: SceneId): List<Interactable> {
        val pr = _uiState.value.prologue
        return when (scene) {
            SceneId.PROLOGUE_DINER_EXTERIOR -> PrologueMaps.dinerExtInteractables
            SceneId.PROLOGUE_DINER -> PrologueMaps.dinerInteractables
            SceneId.PROLOGUE_BATHROOM -> PrologueMaps.bathInteractables
            SceneId.PROLOGUE_RANGER_OUTSIDE -> PrologueMaps.rangerOutInteractables
            SceneId.PROLOGUE_RANGER_OFFICE -> PrologueMaps.officeInteractables
            SceneId.PROLOGUE_TRAIL_BRIDGE -> PrologueMaps.bridgeInteractables
            SceneId.PROLOGUE_TRAIL_CROSSROADS -> PrologueMaps.crossroadsInteractables
            SceneId.PROLOGUE_TOWER_BASE -> PrologueMaps.baseInteractables.filter { item ->
                val isFinEscape = pr.nightShiftStage == NightShiftStage.FIN_BASE_HIDE_OUTHOUSE ||
                    pr.nightShiftStage == NightShiftStage.FIN_BASE_RUN_CAMPER
                when (item.id) {
                    InteractableId.BASE_ESCAPE_CAMPER -> pr.nightShiftStage == NightShiftStage.FIN_BASE_RUN_CAMPER
                    InteractableId.BASE_TO_CROSSROADS -> !isFinEscape
                    else -> true
                }
            }
            SceneId.PROLOGUE_SHED -> ShedRenderer.shedInteractables.filter { item ->
                !(item.id == InteractableId.SHED_WOOD_PILE && _uiState.value.holdingFirewood)
            }
            SceneId.PROLOGUE_TOWER_STAIRS -> TowerStairsRenderer.stairsInteractables
            SceneId.GOLD_CREEK_TRAIL -> GoldCreekRenderer.TRAIL_INTERACTABLES.filter { item ->
                when (item.id) {
                    InteractableId.GOLD_EXIT_WEST -> pr.after907Return
                    InteractableId.GOLD_EXIT_EAST -> !pr.after907Return
                    else -> true
                }
            }
            SceneId.CAMPSITE_NIGHT -> GoldCreekRenderer.CAMP_INTERACTABLES.filter { item ->
                !(item.id == InteractableId.CAMP_POT && pr.hasCampPot)
            }
            else -> CabinMap.interactables.filter { item ->
                val showN2Wind = pr.nightShiftStage == NightShiftStage.N2_CHECK_WEATHER && !pr.n2WindChecked
                val showN3Wind = (pr.nightShiftStage == NightShiftStage.N3_CHECK_WEATHER_REPORT ||
                    (pr.n3SupplyBoxPlaced && !pr.n3ReportSubmitted)) && !pr.n3WindChecked
                val useMicrowave = pr.nightShiftStage == NightShiftStage.N3_LASAGNA_MICROWAVE ||
                    pr.nightShiftStage == NightShiftStage.N3_MICROWAVE_WAIT ||
                    pr.nightShiftStage == NightShiftStage.N3_TAKE_LASAGNA
                when (item.id) {
                    InteractableId.CABIN_GAS_CAN -> !pr.hasGasCan
                    InteractableId.CABIN_MATCHES -> !pr.hasMatches
                    InteractableId.CABIN_COMPASS -> !pr.hasCompass
                    InteractableId.CABIN_BINOCULARS -> !pr.hasBinoculars
                    InteractableId.CABIN_WIND_METER -> !pr.hasWindMeter
                    InteractableId.CABIN_BEAR_SPRAY -> !pr.hasBearSpray
                    InteractableId.CABIN_SUITCASE_SPOT -> !pr.suitcaseDropped
                    InteractableId.CABIN_MICROWAVE -> useMicrowave
                    InteractableId.COFFEE_MAKER -> !useMicrowave
                    else -> true
                }
            }
        }
    }

    fun onAppPaused() {
        inputX = 0f
        inputY = 0f
        audio.setAmbientPaused(true)
        if (_uiState.value.screen == AppScreen.PLAYING) {
            saveCurrentCheckpoint()
            _uiState.update { it.copy(screen = AppScreen.PAUSED, isMoving = false, isSprinting = false) }
        }
    }

    fun onAppResumed() {
        if (_uiState.value.screen != AppScreen.PAUSED) {
            audio.startAmbientLoop()
            audio.setAmbientPaused(false)
        }
    }

    fun handleBackPressed(): Boolean {
        val s = _uiState.value
        return when {
            s.showFinEndBlackMenu -> { returnToMainMenu(); true }
            s.showFinByCard || s.showFinCreditsDrive -> { true }
            s.showFinEpilogue3 -> { advanceFinEpilogue3(); true }
            s.showFinEpilogue2 -> { advanceFinEpilogue2(); true }
            s.showFinEpilogue1 -> { advanceFinEpilogue1(); true }
            s.showFinCaughtGameOver -> { retryFromFinCaught(); true }
            s.showOuthouseHideMic || s.showUnderBedMic -> { true }
            s.showCultCamera || s.showCultBinoculars -> { true }
            s.showFinTime234Card -> { finishFinTime234Card(); true }
            s.showFinMonologueCard -> { finishFinMonologueCard(); true }
            s.showN5OneWeekLaterCard -> { continueFromOneWeekLater(); true }
            s.showOuthouseMic -> { true }
            s.showN5Time918Card -> { finishN5Time918Card(); true }
            s.showN5TwoNightsCard -> { finishN5TwoNightsCard(); true }
            s.showN5MonologueCard -> { finishN5MonologueCard(); true }
            s.showFlareSky -> { enterTowerAfterFlare(); true }
            s.showDirtyBinoculars -> { true }
            s.showTime834Card -> { finishTime834Card(); true }
            s.showNoche3Monologue -> { finishNoche3Monologue(); true }
            s.showNoche3Card -> { finishNoche3Card(); true }
            s.showSkullAtDoor -> { closeDoorAfterSkull(); true }
            s.showDiscoveredGameOver -> { retryFrom227(); true }
            s.showEnding227 -> { wakeUpAt227(); true }
            s.showEnding907 -> { finishEnding907ToReturn(); true }
            s.showKaylaPhone -> { closeKaylaPhone(); true }
            s.show837Card -> { finish837Card(); true }
            s.showWindMeter -> { closeWindMeter(); true }
            s.showThermometer -> { closeThermometer(); true }
            s.showCameraViewfinder -> { closeCameraViewfinder(); true }
            s.showBinocularsShadows -> { closeBinocularsShadows(); true }
            s.showBinocularsSky -> { closeBinocularsSky(); true }
            s.showRainbowComputer -> { exitRainbowComputer(); true }
            s.showRulesBoard -> { closeRulesBoard(); true }
            s.showMissingBoard -> { closeMissingBoard(); true }
            s.showOptions -> { openOptions(false); true }
            s.showCredits -> { openCredits(false); true }
            s.showExitConfirm -> { openExitConfirm(false); true }
            s.showStoryGuide -> { closeStoryGuide(); true }
            s.showInventoryPanel -> { toggleInventoryPanel(); true }
            s.screen == AppScreen.PLAYING && s.activeDialogue != null -> { advanceDialogue(); true }
            s.screen == AppScreen.PLAYING -> { pauseGame(); true }
            s.screen == AppScreen.PAUSED -> { resumeGame(); true }
            s.screen == AppScreen.MAIN_MENU -> { openExitConfirm(true); true }
            else -> false
        }
    }

    private fun collidesAt(cx: Float, cy: Float, colliders: List<PixelRect>): Boolean {
        val foot = PixelRect(cx - 6f, cy - 4f, 12f, 8f)
        return colliders.any { it.intersects(foot) }
    }

    private fun findNearestInteractable(
        px: Float,
        py: Float,
        facing: Direction,
        list: List<Interactable>
    ): Interactable? {
        val probeX = when (facing) {
            Direction.LEFT -> px - 10f
            Direction.RIGHT -> px + 10f
            else -> px
        }
        val probeY = when (facing) {
            Direction.UP -> py - 10f
            Direction.DOWN -> py + 10f
            else -> py
        }
        val probe = PixelRect(probeX - 10f, probeY - 10f, 20f, 20f)
        val candidates = list.filter { it.zone.intersects(probe) }
        return candidates.minByOrNull {
            val dx = it.zone.centerX - probeX
            val dy = it.zone.centerY - probeY
            dx * dx + dy * dy
        }
    }

    private fun enqueueDialogue(lines: List<DialogueLine>, onComplete: (() -> Unit)? = null) {
        if (lines.isEmpty()) {
            onComplete?.invoke()
            return
        }
        onDialogueComplete = onComplete
        dialogueQueue.addAll(lines)
        showNextDialogueLine()
    }

    private fun showChoice(choice: ActiveChoice) {
        _uiState.update { it.copy(activeChoice = choice, activeDialogue = null) }
    }

    private fun showNextDialogueLine() {
        val line = dialogueQueue.removeFirstOrNull() ?: return
        typewriterJob?.cancel()
        if (line.emotion != Emotion.NONE) showEmotion(line.emotion, 2400L)
        if (line.soundCue != null) showAmbientCue(line.soundCue)
        if (line.isPhoneMessage && (line.speaker == Speaker.MOM || line.speaker == Speaker.MITCH || line.speaker == Speaker.KAYLA)) {
            audio.playPhoneChime()
        }
        if (line.triggerTruckPass) {
            audio.playTruckWhoosh()
            triggerHaptic(55L)
            _uiState.update {
                it.copy(
                    truckActive = true,
                    truckY = -60f,
                    driveLaneOffset = it.driveLaneOffset.coerceAtLeast(28f),
                    screenShake = 0.24f
                )
            }
        }

        _uiState.update {
            it.copy(
                activeDialogue = line,
                dialogueCharsShown = 0,
                dialogueFullyRevealed = false
            )
        }

        typewriterJob = viewModelScope.launch {
            val total = line.text.length
            for (i in 1..total) {
                delay(22L)
                _uiState.update { st -> st.copy(dialogueCharsShown = i, dialogueFullyRevealed = i >= total) }
                if (i % 3 == 0 && line.text[i - 1] != ' ') audio.playTypeBlip(line.speaker)
            }
        }
    }

    private fun showEmotion(emotion: Emotion, durationMs: Long) {
        emotionClearJob?.cancel()
        _uiState.update { it.copy(emotion = emotion) }
        emotionClearJob = viewModelScope.launch {
            delay(durationMs)
            _uiState.update { it.copy(emotion = Emotion.NONE) }
        }
    }

    private fun showAmbientCue(cue: String) = _uiState.update { it.copy(ambientSubtitle = cue) }

    private fun showToast(text: String) {
        toastClearJob?.cancel()
        _uiState.update { it.copy(statusToast = text) }
        toastClearJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(statusToast = null) }
        }
    }

    private fun saveCurrentCheckpoint() {
        val s = _uiState.value
        storage.saveCheckpoint(
            SavedCheckpoint(
                scene = s.scene,
                playerX = s.playerX,
                playerY = s.playerY,
                facing = s.facing,
                flashlightOn = s.flashlightOn,
                progress = s.progress,
                prologue = s.prologue,
                savedAtText = s.clockLabel
            )
        )
        storage.saveHoldingFirewood(s.holdingFirewood)
        _uiState.update { it.copy(hasSavedGame = true) }
    }

    private fun buildInventory(
        flashlightOn: Boolean,
        progress: CabinProgress,
        prologue: PrologueProgress,
        droppedItems: List<DroppedItem> = emptyList(),
        equippedItemId: String? = null
    ): List<InventoryItem> {
        val droppedIds = droppedItems.map { it.itemId }.toSet()
        val items = mutableListOf<InventoryItem>()
        fun addItem(
            id: String,
            name: String,
            description: String,
            active: Boolean,
            droppable: Boolean = false,
            usable: Boolean = false
        ) {
            if (id in droppedIds) return
            items.add(
                InventoryItem(
                    id = id,
                    name = name,
                    description = description,
                    active = active,
                    droppable = droppable,
                    usable = usable,
                    selected = (id == equippedItemId)
                )
            )
        }
        if (prologue.hasTowerKeys) {
            addItem("keys", "Llaves Torre 11", "Entregadas por Billy para el mirador.", true)
        }
        if (prologue.parkedAtRanger && !prologue.arrivedTowerCabin) {
            addItem("suitcase", "Maleta", "Tu equipaje para la temporada en Ironbark.", true)
        }
        if (prologue.hasFlashlight || prologue.arrivedTowerCabin) {
            addItem(
                id = "flashlight",
                name = "Linterna",
                description = if (flashlightOn) "En mano izq. — encendida." else "En mano izq. — toca para encender o dejar en el suelo.",
                active = flashlightOn,
                droppable = true,
                usable = true
            )
        }
        addItem(
            id = "phone",
            name = "Teléfono móvil",
            description = "Conversaciones con Mitch Scott y Kayla Nelson.",
            active = prologue.familyTextStage > 0,
            droppable = false,
            usable = true
        )
        if (prologue.arrivedTowerCabin) {
            addItem(
                id = "radio",
                name = "Radio CB",
                description = if (progress.reportSent) "Estática en canal 4." else "Enlace con Connor (Torre 12).",
                active = progress.checkedInConnor,
                droppable = false,
                usable = true
            )
            addItem(
                id = "logbook",
                name = "Cuaderno",
                description = "Rutina Acto 1: ${progress.completedRoutineCount}/4 completado.",
                active = progress.completedRoutineCount == 4
            )
        }
        // Firewood is intentionally NOT storable in the backpack inventory (carried single-use in hand only).
        if (prologue.hasGasCan && !prologue.gasPoured) {
            addItem("gas_can", "Bidón de gasolina", "Para prender la madera dentro de la estufa.", true, droppable = true, usable = true)
        }
        if (prologue.hasMatches) {
            addItem("matches", "Cerillos", "Caja de cerillos (infinitos) para encender la chimenea.", true, droppable = true, usable = true)
        }
        if (prologue.hasCompass) {
            addItem("compass", "Brújula", "Orientación de sectores Ironbark.", true, droppable = true, usable = true)
        }
        if (prologue.hasBinoculars) {
            addItem("binoculars", "Binoculares", "Úsalos para observar el bosque o el cielo.", prologue.skyChecked, droppable = true, usable = true)
        }
        if (prologue.hasWindMeter) {
            addItem("wind_meter", "Medidor de aire", "Lectura: 20 KNOTS.", prologue.windChecked, droppable = true, usable = true)
        }
        if (prologue.hasBearSpray) {
            addItem("bear_spray", "Aerosol contra osos", "Protección para el sendero Gold Creek.", true, droppable = true, usable = true)
        }
        if (prologue.hasCampPot) {
            addItem(
                id = "camp_pot",
                name = if (prologue.campPotFilled) "Olla con agua" else "Olla metálica",
                description = if (prologue.campPotFilled) "Lista para apagar la fogata." else "Llénala con agua en la orilla.",
                active = prologue.campPotFilled,
                droppable = true,
                usable = true
            )
        }
        return items
    }

    private fun triggerHaptic(durationMs: Long) {
        if (!_uiState.value.settings.hapticsEnabled) return
        val ctx = getApplication<Application>()
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
