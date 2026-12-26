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
    private var ambientCycleTimer = 0f
    private var footstepTimer = 0f
    private var timeSec = 0f
    private var ambientIdx = 0

    init {
        val s = _uiState.value.settings
        audio.updateVolumes(s.masterVolume, s.sfxVolume, s.ambientVolume)
    }

    fun setMoveInput(x: Float, y: Float) {
        inputX = x.coerceIn(-1f, 1f)
        inputY = y.coerceIn(-1f, 1f)
    }

    fun startNewGame() {
        dialogueQueue.clear()
        typewriterJob?.cancel()
        onDialogueComplete = null
        val freshCabin = CabinProgress()
        val freshPrologue = PrologueProgress()
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                scene = SceneId.PROLOGUE_DRIVE_DAY,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                playerX = 240f,
                playerY = 160f,
                facing = Direction.UP,
                isMoving = false,
                isStealth = false,
                flashlightOn = false,
                emotion = Emotion.NONE,
                progress = freshCabin,
                prologue = freshPrologue,
                activeDialogue = null,
                activeChoice = null,
                ambientSubtitle = "[Motor constante sobre el asfalto]",
                clockLabel = "13:15",
                routineCompleteBanner = false,
                driveScroll = 0f,
                driveLaneOffset = 0f,
                chiefVisible = false,
                sittingAtBooth = false,
                screenShake = 0f,
                scareFlashAlpha = 0f,
                sceneFadeAlpha = 0f,
                inventory = buildInventory(false, freshCabin, freshPrologue)
            )
        }
        audio.setEngineMode(true)
        audio.startAmbientLoop()
        audio.setAmbientPaused(false)
        saveCurrentCheckpoint()
        enqueueDialogue(PrologueMaps.dayDriveStartLines()) {
            showChoice(PrologueMaps.FAMILY_REPLY_CHOICE)
        }
    }

    fun continueGame() {
        val cp = storage.loadCheckpoint() ?: return startNewGame()
        dialogueQueue.clear()
        typewriterJob?.cancel()
        onDialogueComplete = null
        val isDriving = cp.scene == SceneId.PROLOGUE_DRIVE_DAY || cp.scene == SceneId.PROLOGUE_DRIVE_NIGHT
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                scene = cp.scene,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                playerX = cp.playerX,
                playerY = cp.playerY,
                facing = cp.facing,
                flashlightOn = cp.flashlightOn && (cp.prologue.hasFlashlight || cp.scene == SceneId.TOWER_CABIN),
                progress = cp.progress,
                prologue = cp.prologue,
                activeDialogue = null,
                activeChoice = null,
                clockLabel = cp.savedAtText,
                chiefVisible = cp.prologue.chiefScareDone && cp.scene == SceneId.PROLOGUE_RANGER_OFFICE,
                sittingAtBooth = false,
                routineCompleteBanner = cp.progress.completedRoutineCount == 4,
                inventory = buildInventory(cp.flashlightOn, cp.progress, cp.prologue)
            )
        }
        audio.setEngineMode(isDriving)
        audio.startAmbientLoop()
        audio.setAmbientPaused(false)
        showToast("Continuando — ${cp.scene.displayTitle}")
        if (cp.scene == SceneId.PROLOGUE_DRIVE_DAY && !cp.prologue.dayDriveDone) {
            enqueueDialogue(PrologueMaps.dayDriveStartLines()) { showChoice(PrologueMaps.FAMILY_REPLY_CHOICE) }
        } else if (cp.scene == SceneId.PROLOGUE_DRIVE_NIGHT && !cp.prologue.nightDriveDone) {
            enqueueDialogue(PrologueMaps.nightDriveLines()) { transitionToScene(SceneId.PROLOGUE_RANGER_OUTSIDE, 146f, 152f, Direction.RIGHT, "20:24") }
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
        _uiState.update { it.copy(screen = AppScreen.PAUSED, isMoving = false, showInventoryPanel = false) }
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
        dialogueQueue.clear()
        onDialogueComplete = null
        saveCurrentCheckpoint()
        audio.setEngineMode(false)
        audio.setAmbientPaused(false)
        _uiState.update {
            it.copy(
                screen = AppScreen.MAIN_MENU,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                activeDialogue = null,
                activeChoice = null,
                isMoving = false
            )
        }
    }

    fun openOptions(open: Boolean) = _uiState.update { it.copy(showOptions = open) }
    fun openCredits(open: Boolean) = _uiState.update { it.copy(showCredits = open) }
    fun openExitConfirm(open: Boolean) = _uiState.update { it.copy(showExitConfirm = open) }
    fun toggleInventoryPanel() = _uiState.update { it.copy(showInventoryPanel = !it.showInventoryPanel) }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(_uiState.value.settings)
        storage.saveSettings(next)
        audio.updateVolumes(next.masterVolume, next.sfxVolume, next.ambientVolume)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleFlashlight() {
        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING) return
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
                inventory = buildInventory(next, it.progress, it.prologue)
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

    fun onChoiceSelected(optionId: String) {
        val choice = _uiState.value.activeChoice ?: return
        audio.playInteractConfirm()
        triggerHaptic(18L)
        _uiState.update { it.copy(activeChoice = null) }

        when (choice.id) {
            "family_reply" -> {
                _uiState.update { it.copy(prologue = it.prologue.copy(dayDriveDone = true, familyTextStage = 2)) }
                enqueueDialogue(PrologueMaps.dayDriveAfterReplyLines(optionId)) {
                    transitionToScene(SceneId.PROLOGUE_DINER, 240f, 194f, Direction.UP, "14:25") {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.JACK,
                                    speakerName = "Jack Nelson",
                                    text = "Qué olor tan rico a café y parrilla. Voy a sentarme en esa mesa para pedir algo de comer.",
                                    mood = PortraitMood.CALM
                                )
                            )
                        )
                    }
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
                        prologue = it.prologue.copy(tipPercent = pct, needsBathroom = true)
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

        val target = s.nearbyInteractable ?: run {
            showEmotion(Emotion.SILENCE, 1000L)
            return
        }
        triggerHaptic(22L)
        handleInteract(target.id)
    }

    private fun handleInteract(id: InteractableId) {
        val s = _uiState.value
        when (s.scene) {
            SceneId.TOWER_CABIN -> handleCabinInteract(id)
            SceneId.PROLOGUE_DINER -> handleDinerInteract(id)
            SceneId.PROLOGUE_BATHROOM -> handleBathroomInteract(id)
            SceneId.PROLOGUE_RANGER_OUTSIDE -> handleRangerOutsideInteract(id)
            SceneId.PROLOGUE_RANGER_OFFICE -> handleRangerOfficeInteract(id)
            SceneId.PROLOGUE_TOWER_BASE -> handleTowerBaseInteract(id)
            else -> Unit
        }
    }

    private fun handleDinerInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.DINER_BOOTH, InteractableId.DINER_COUNTER -> {
                when {
                    !pr.foodEaten && pr.foodOrdered == null -> {
                        audio.playInteractConfirm()
                        showChoice(PrologueMaps.FOOD_MENU_CHOICE)
                    }
                    pr.tipPercent == null -> {
                        showChoice(PrologueMaps.TIP_CHOICE)
                    }
                    !pr.handsWashed -> {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.JACK,
                                    speakerName = "Jack Nelson",
                                    text = "Mejor voy al baño antes de salir a la carretera."
                                )
                            )
                        )
                    }
                    else -> {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.WAITRESS,
                                    speakerName = "Camarera",
                                    text = "¡Buen viaje hacia Ironbark! Tu camper te espera afuera."
                                )
                            )
                        )
                    }
                }
            }
            InteractableId.DINER_BATHROOM_DOOR -> {
                if (!pr.foodEaten) {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Primero tengo demasiada hambre. Voy a sentarme a pedir comida."
                            )
                        )
                    )
                } else {
                    audio.playSwitchClick()
                    transitionToScene(SceneId.PROLOGUE_BATHROOM, 240f, 184f, Direction.UP, "15:05")
                }
            }
            InteractableId.DINER_EXIT_DOOR -> {
                when {
                    !pr.foodEaten -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Me muero de hambre... mejor pido algo antes de irme."))
                    )
                    pr.tipPercent == null -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Aún no he dejado la propina."))
                    )
                    !pr.peed -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "No aguanto el viaje sin pasar al baño primero."))
                    )
                    !pr.handsWashed -> enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero voy a lavarme las manos."))
                    )
                    else -> {
                        audio.playSwitchClick()
                        transitionToScene(SceneId.PROLOGUE_DRIVE_NIGHT, 240f, 160f, Direction.UP, "20:10") {
                            enqueueDialogue(PrologueMaps.nightDriveLines()) {
                                transitionToScene(SceneId.PROLOGUE_RANGER_OUTSIDE, 146f, 152f, Direction.RIGHT, "20:24") {
                                    enqueueDialogue(
                                        listOf(
                                            DialogueLine(
                                                speaker = Speaker.JACK,
                                                speakerName = "Jack Nelson",
                                                text = "Llegué. Ahí está la oficina del guardabosques principal."
                                            )
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    private fun handleBathroomInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.BATHROOM_TOILET -> {
                audio.playWaterFlow()
                if (!pr.peed) {
                    _uiState.update { it.copy(prologue = it.prologue.copy(peed = true)) }
                    saveCurrentCheckpoint()
                    enqueueDialogue(
                        listOf(
                            DialogueLine(Speaker.NARRATOR, "BAÑO", "Terminas de hacer pipí.", soundCue = "[Agua de la cisterna]"),
                            DialogueLine(Speaker.JACK, "Jack Nelson", "Mucho mejor. Ahora a lavarme las manos en el lavamanos.")
                        )
                    )
                } else {
                    enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Ya estoy listo. Mejor me lavo las manos si no lo hice."))
                    )
                }
            }
            InteractableId.BATHROOM_SINK -> {
                audio.playWaterFlow()
                if (!pr.peed) {
                    enqueueDialogue(
                        listOf(DialogueLine(Speaker.JACK, "Jack Nelson", "Primero voy a usar el baño."))
                    )
                } else {
                    _uiState.update { it.copy(prologue = it.prologue.copy(handsWashed = true)) }
                    saveCurrentCheckpoint()
                    enqueueDialogue(
                        listOf(
                            DialogueLine(Speaker.NARRATOR, "LAVAMANOS", "Te lavas bien las manos con agua fría y jabón.", soundCue = "[Agua del grifo corriendo]"),
                            DialogueLine(Speaker.JACK, "Jack Nelson", "Listo. De vuelta a la camper, ya casi oscurece.")
                        )
                    )
                }
            }
            InteractableId.BATHROOM_EXIT_DOOR -> {
                audio.playSwitchClick()
                transitionToScene(SceneId.PROLOGUE_DINER, 326f, 88f, Direction.DOWN, "15:12")
            }
            else -> Unit
        }
    }

    private fun handleRangerOutsideInteract(id: InteractableId) {
        val pr = _uiState.value.prologue
        when (id) {
            InteractableId.RANGER_OFFICE_DOOR -> {
                audio.playSwitchClick()
                if (!pr.chiefScareDone) {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "¿Buenas noches? No se ve nadie tras el cristal... voy a entrar a ver si está el jefe.",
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
                if (!pr.hasFlashlight) {
                    enqueueDialogue(
                        listOf(
                            DialogueLine(
                                speaker = Speaker.JACK,
                                speakerName = "Jack Nelson",
                                text = "Ese camino de tierra está totalmente a oscuras. Primero debo hablar con el guardabosques principal en su oficina.",
                                mood = PortraitMood.CONCERNED
                            )
                        )
                    )
                } else {
                    audio.playInteractConfirm()
                    transitionToScene(SceneId.PROLOGUE_TOWER_BASE, 58f, 168f, Direction.RIGHT, "20:38") {
                        enqueueDialogue(
                            listOf(
                                DialogueLine(
                                    speaker = Speaker.JACK,
                                    speakerName = "Jack Nelson",
                                    text = "Con esta linterna puedo seguir el sendero hasta las escaleras de la Torre 11."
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
                                speakerName = "Jefe Miller",
                                text = "Tu torre es la 11. Sigue el camino de tierra hacia el este usando tu linterna. ¡No pierdas contacto con Connor!"
                            )
                        )
                    )
                }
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
                    transitionToScene(SceneId.PROLOGUE_RANGER_OUTSIDE, 212f, 134f, Direction.DOWN, "20:32")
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
                screenShake = 1.0f,
                scareFlashAlpha = 0.88f,
                emotion = Emotion.EXCLAMATION,
                prologue = it.prologue.copy(chiefScareDone = true)
            )
        }
        enqueueDialogue(PrologueMaps.chiefScareLines()) {
            _uiState.update { st ->
                val updatedPrologue = st.prologue.copy(talkedToChief = true, hasFlashlight = true)
                st.copy(
                    flashlightOn = true,
                    prologue = updatedPrologue,
                    inventory = buildInventory(true, st.progress, updatedPrologue)
                )
            }
            saveCurrentCheckpoint()
            showToast("Linterna obtenida — Sal al camino de tierra")
        }
    }

    private fun handleTowerBaseInteract(id: InteractableId) {
        when (id) {
            InteractableId.TOWER_SIGN -> {
                enqueueDialogue(
                    listOf(DialogueLine(Speaker.NARRATOR, "SEÑAL", "«TORRE DE VIGILANCIA 11 — SOLO PERSONAL AUTORIZADO»"))
                )
            }
            InteractableId.TOWER_STAIRS -> {
                audio.playFootstep(false)
                enqueueDialogue(
                    listOf(
                        DialogueLine(
                            speaker = Speaker.NARRATOR,
                            speakerName = "ESCALERAS DE LA TORRE",
                            text = "Subes los escalones de madera que crujen bajo el viento helado hasta llegar a la cabina...",
                            soundCue = "[Pasos crujiendo en las escaleras]"
                        )
                    )
                ) {
                    _uiState.update {
                        it.copy(
                            prologue = it.prologue.copy(arrivedTowerCabin = true),
                            progress = it.progress.copy(nightMood = true)
                        )
                    }
                    transitionToScene(SceneId.TOWER_CABIN, CabinMap.SPAWN_X, CabinMap.SPAWN_Y, Direction.UP, "20:48") {
                        enqueueDialogue(CabinMap.introDialogue())
                    }
                }
            }
            else -> Unit
        }
    }

    private fun handleCabinInteract(id: InteractableId) {
        val s = _uiState.value
        val (lines, nextProgress) = CabinMap.buildDialogueFor(id, s.progress)

        when (id) {
            InteractableId.RADIO_DESK -> audio.playRadioSquelch()
            InteractableId.LIGHT_SWITCH -> audio.playSwitchClick()
            InteractableId.STOVE, InteractableId.COFFEE_MAKER -> audio.playCoffeeOrStove()
            else -> audio.playInteractConfirm()
        }

        val routineJustFinished = s.progress.completedRoutineCount < 4 && nextProgress.completedRoutineCount == 4
        val clock = when {
            nextProgress.nightMood -> "21:15"
            nextProgress.completedRoutineCount >= 2 -> "21:00"
            else -> s.clockLabel
        }

        _uiState.update {
            it.copy(
                progress = nextProgress,
                clockLabel = clock,
                routineCompleteBanner = routineJustFinished || it.routineCompleteBanner,
                inventory = buildInventory(it.flashlightOn, nextProgress, it.prologue)
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(lines)
        if (routineJustFinished) showToast("Rutina del Acto 1 completada ✓")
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
        if (s.screen != AppScreen.PLAYING) return timeSec

        // Decay jumpscare flash & screen shake
        if (s.screenShake > 0.01f || s.scareFlashAlpha > 0.01f) {
            _uiState.update {
                it.copy(
                    screenShake = (it.screenShake - clampedDt * 2.8f).coerceAtLeast(0f),
                    scareFlashAlpha = (it.scareFlashAlpha - clampedDt * 3.2f).coerceAtLeast(0f)
                )
            }
        }

        // Highway driving scenes scroll smoothly with gentle player steering!
        if (s.scene == SceneId.PROLOGUE_DRIVE_DAY || s.scene == SceneId.PROLOGUE_DRIVE_NIGHT) {
            val speed = 155f
            val newScroll = (s.driveScroll + speed * clampedDt) % 100000f
            val newLane = (s.driveLaneOffset + inputX * 72f * clampedDt).coerceIn(-44f, 44f)
            _uiState.update { it.copy(driveScroll = newScroll, driveLaneOffset = newLane) }
            return timeSec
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

        val frozen = s.activeDialogue != null || s.activeChoice != null || s.sittingAtBooth
        val rawX = if (!frozen) inputX else 0f
        val rawY = if (!frozen) inputY else 0f
        val moving = abs(rawX) > 0.08f || abs(rawY) > 0.08f

        var nx = s.playerX
        var ny = s.playerY
        var nFacing = s.facing

        val floor = floorForScene(s.scene)
        val colliders = collidersForScene(s.scene)

        if (moving) {
            val speed = if (s.isStealth) 46f else 82f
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
            val stepInterval = if (s.isStealth) 0.42f else 0.27f
            if (footstepTimer >= stepInterval) {
                footstepTimer = 0f
                audio.playFootstep(s.isStealth)
            }
        } else {
            footstepTimer = 0.2f
        }

        // Trigger the Chief Ranger sudden jump-scare automatically when stepping into the office!
        if (s.scene == SceneId.PROLOGUE_RANGER_OFFICE && !s.prologue.chiefScareDone && ny < 164f && s.activeDialogue == null) {
            triggerChiefJumpScare()
        }

        val nearby = findNearestInteractable(nx, ny, nFacing, interactablesForScene(s.scene))
        if (nx != s.playerX || ny != s.playerY || nFacing != s.facing ||
            moving != s.isMoving || nearby?.id != s.nearbyInteractable?.id
        ) {
            _uiState.update {
                it.copy(
                    playerX = nx,
                    playerY = ny,
                    facing = nFacing,
                    isMoving = moving,
                    nearbyInteractable = nearby
                )
            }
        }
        return timeSec
    }

    private fun floorForScene(scene: SceneId): PixelRect = when (scene) {
        SceneId.PROLOGUE_DINER -> PrologueMaps.DINER_FLOOR
        SceneId.PROLOGUE_BATHROOM -> PrologueMaps.BATH_FLOOR
        SceneId.PROLOGUE_RANGER_OUTSIDE -> PrologueMaps.RANGER_OUT_FLOOR
        SceneId.PROLOGUE_RANGER_OFFICE -> PrologueMaps.OFFICE_FLOOR
        SceneId.PROLOGUE_TOWER_BASE -> PrologueMaps.BASE_FLOOR
        else -> PixelRect(CabinMap.FLOOR_LEFT, CabinMap.FLOOR_TOP, CabinMap.FLOOR_RIGHT - CabinMap.FLOOR_LEFT, CabinMap.FLOOR_BOTTOM - CabinMap.FLOOR_TOP)
    }

    private fun collidersForScene(scene: SceneId): List<PixelRect> = when (scene) {
        SceneId.PROLOGUE_DINER -> PrologueMaps.dinerColliders
        SceneId.PROLOGUE_BATHROOM -> PrologueMaps.bathColliders
        SceneId.PROLOGUE_RANGER_OUTSIDE -> PrologueMaps.rangerOutColliders
        SceneId.PROLOGUE_RANGER_OFFICE -> PrologueMaps.officeColliders
        SceneId.PROLOGUE_TOWER_BASE -> PrologueMaps.baseColliders
        else -> CabinMap.colliders
    }

    private fun interactablesForScene(scene: SceneId): List<Interactable> = when (scene) {
        SceneId.PROLOGUE_DINER -> PrologueMaps.dinerInteractables
        SceneId.PROLOGUE_BATHROOM -> PrologueMaps.bathInteractables
        SceneId.PROLOGUE_RANGER_OUTSIDE -> PrologueMaps.rangerOutInteractables
        SceneId.PROLOGUE_RANGER_OFFICE -> PrologueMaps.officeInteractables
        SceneId.PROLOGUE_TOWER_BASE -> PrologueMaps.baseInteractables
        else -> CabinMap.interactables
    }

    fun onAppPaused() {
        inputX = 0f
        inputY = 0f
        audio.setAmbientPaused(true)
        if (_uiState.value.screen == AppScreen.PLAYING) {
            saveCurrentCheckpoint()
            _uiState.update { it.copy(screen = AppScreen.PAUSED, isMoving = false) }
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
            s.showOptions -> { openOptions(false); true }
            s.showCredits -> { openCredits(false); true }
            s.showExitConfirm -> { openExitConfirm(false); true }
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
        if (line.isPhoneMessage && line.speaker == Speaker.MOM) {
            audio.playPhoneChime()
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
        _uiState.update { it.copy(hasSavedGame = true) }
    }

    private fun buildInventory(
        flashlightOn: Boolean,
        progress: CabinProgress,
        prologue: PrologueProgress
    ): List<InventoryItem> {
        val items = mutableListOf<InventoryItem>()
        if (prologue.hasFlashlight || prologue.arrivedTowerCabin) {
            items.add(
                InventoryItem(
                    id = "flashlight",
                    name = "Linterna",
                    description = if (flashlightOn) "Encendida — ilumina al frente." else "Apagada — botón LINTE para usar.",
                    active = flashlightOn
                )
            )
        }
        items.add(
            InventoryItem(
                id = "phone",
                name = "Teléfono móvil",
                description = "Mensajes con mamá y tu familia.",
                active = prologue.familyTextStage > 0
            )
        )
        if (prologue.arrivedTowerCabin) {
            items.add(
                InventoryItem(
                    id = "radio",
                    name = "Radio CB",
                    description = if (progress.reportSent) "Estática en canal 4." else "Enlace con Connor (Torre 12).",
                    active = progress.checkedInConnor
                )
            )
            items.add(
                InventoryItem(
                    id = "logbook",
                    name = "Cuaderno",
                    description = "Rutina Acto 1: ${progress.completedRoutineCount}/4 completado.",
                    active = progress.completedRoutineCount == 4
                )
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
