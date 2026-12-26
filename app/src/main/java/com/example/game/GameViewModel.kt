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

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = GameStorage(application)
    val audio = GameAudio()

    private val _uiState = MutableStateFlow(
        GameUiState(
            settings = storage.loadSettings(),
            hasSavedGame = storage.hasCheckpoint()
        ).let { base -> base.copy(inventory = buildInventory(base.flashlightOn, base.progress)) }
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    @Volatile
    private var inputX = 0f

    @Volatile
    private var inputY = 0f

    private var dialogueQueue: MutableList<DialogueLine> = mutableListOf()
    private var typewriterJob: Job? = null
    private var emotionClearJob: Job? = null
    private var toastClearJob: Job? = null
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
        val freshProgress = CabinProgress()
        dialogueQueue.clear()
        typewriterJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                playerX = CabinMap.SPAWN_X,
                playerY = CabinMap.SPAWN_Y,
                facing = Direction.UP,
                isMoving = false,
                isStealth = false,
                flashlightOn = false,
                emotion = Emotion.SILENCE,
                progress = freshProgress,
                activeDialogue = null,
                ambientSubtitle = CabinMap.ambientCues.first(),
                clockLabel = "18:45",
                routineCompleteBanner = false,
                inventory = buildInventory(false, freshProgress)
            )
        }
        audio.startAmbientLoop()
        audio.setAmbientPaused(false)
        saveCurrentCheckpoint()
        enqueueDialogue(CabinMap.introDialogue())
    }

    fun continueGame() {
        val cp = storage.loadCheckpoint() ?: return startNewGame()
        dialogueQueue.clear()
        typewriterJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                playerX = cp.playerX,
                playerY = cp.playerY,
                facing = cp.facing,
                flashlightOn = cp.flashlightOn,
                progress = cp.progress,
                activeDialogue = null,
                clockLabel = cp.savedAtText,
                ambientSubtitle = CabinMap.ambientCues.first(),
                routineCompleteBanner = cp.progress.completedRoutineCount == 4,
                inventory = buildInventory(cp.flashlightOn, cp.progress)
            )
        }
        audio.startAmbientLoop()
        audio.setAmbientPaused(false)
        showToast("Partida cargada — Torre 11")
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
                showInventoryPanel = false
            )
        }
    }

    fun resumeGame() {
        if (_uiState.value.screen != AppScreen.PAUSED) return
        audio.setAmbientPaused(false)
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                showOptions = false
            )
        }
    }

    fun returnToMainMenu() {
        inputX = 0f
        inputY = 0f
        typewriterJob?.cancel()
        dialogueQueue.clear()
        saveCurrentCheckpoint()
        audio.setAmbientPaused(false)
        _uiState.update {
            it.copy(
                screen = AppScreen.MAIN_MENU,
                showOptions = false,
                showCredits = false,
                showExitConfirm = false,
                showInventoryPanel = false,
                activeDialogue = null,
                isMoving = false
            )
        }
    }

    fun openOptions(open: Boolean) {
        _uiState.update { it.copy(showOptions = open) }
    }

    fun openCredits(open: Boolean) {
        _uiState.update { it.copy(showCredits = open) }
    }

    fun openExitConfirm(open: Boolean) {
        _uiState.update { it.copy(showExitConfirm = open) }
    }

    fun toggleInventoryPanel() {
        _uiState.update { it.copy(showInventoryPanel = !it.showInventoryPanel) }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(_uiState.value.settings)
        storage.saveSettings(next)
        audio.updateVolumes(next.masterVolume, next.sfxVolume, next.ambientVolume)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleFlashlight() {
        if (_uiState.value.screen != AppScreen.PLAYING) return
        val next = !_uiState.value.flashlightOn
        audio.playSwitchClick()
        triggerHaptic(18L)
        _uiState.update {
            it.copy(
                flashlightOn = next,
                inventory = buildInventory(next, it.progress)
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

    fun onActionPressed() {
        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING) return

        // If dialogue is open, advance or reveal immediately
        if (s.activeDialogue != null) {
            advanceDialogue()
            return
        }

        val target = s.nearbyInteractable ?: run {
            showEmotion(Emotion.SILENCE, 1200L)
            return
        }

        triggerHaptic(22L)
        val (lines, nextProgress) = CabinMap.buildDialogueFor(target.id, s.progress)

        when (target.id) {
            InteractableId.RADIO_DESK -> audio.playRadioSquelch()
            InteractableId.LIGHT_SWITCH -> audio.playSwitchClick()
            InteractableId.STOVE, InteractableId.COFFEE_MAKER -> audio.playCoffeeOrStove()
            else -> audio.playInteractConfirm()
        }

        val routineJustFinished = s.progress.completedRoutineCount < 4 && nextProgress.completedRoutineCount == 4
        val clock = when {
            nextProgress.nightMood -> "19:22"
            nextProgress.completedRoutineCount >= 2 -> "19:02"
            else -> "18:45"
        }

        _uiState.update {
            it.copy(
                progress = nextProgress,
                clockLabel = clock,
                routineCompleteBanner = routineJustFinished || it.routineCompleteBanner,
                inventory = buildInventory(it.flashlightOn, nextProgress)
            )
        }
        saveCurrentCheckpoint()
        enqueueDialogue(lines)
        if (routineJustFinished) {
            showToast("Rutina del Acto 1 completada ✓")
        }
    }

    fun advanceDialogue() {
        val s = _uiState.value
        val current = s.activeDialogue ?: return
        if (!s.dialogueFullyRevealed) {
            typewriterJob?.cancel()
            _uiState.update {
                it.copy(
                    dialogueCharsShown = current.text.length,
                    dialogueFullyRevealed = true
                )
            }
            return
        }
        if (dialogueQueue.isNotEmpty()) {
            showNextDialogueLine()
        } else {
            typewriterJob?.cancel()
            _uiState.update {
                it.copy(
                    activeDialogue = null,
                    dialogueCharsShown = 0,
                    dialogueFullyRevealed = false
                )
            }
        }
    }

    fun stepSimulation(dtSec: Float): Float {
        val clampedDt = dtSec.coerceIn(0f, 0.05f)
        timeSec += clampedDt

        val s = _uiState.value
        if (s.screen != AppScreen.PLAYING) return timeSec

        // Update ambient sound cue subtitle rotation
        ambientCycleTimer += clampedDt
        if (ambientCycleTimer > 9.5f) {
            ambientCycleTimer = 0f
            ambientIdx = (ambientIdx + 1) % CabinMap.ambientCues.size
            if (s.activeDialogue == null) {
                showAmbientCue(CabinMap.ambientCues[ambientIdx])
            }
        }

        // Freeze movement while reading dialogue
        val rawX = if (s.activeDialogue == null) inputX else 0f
        val rawY = if (s.activeDialogue == null) inputY else 0f
        val moving = abs(rawX) > 0.08f || abs(rawY) > 0.08f

        var nx = s.playerX
        var ny = s.playerY
        var nFacing = s.facing

        if (moving) {
            val speed = if (s.isStealth) 44f else 78f
            // Normalize diagonal speed
            val len = kotlin.math.sqrt(rawX * rawX + rawY * rawY).coerceAtLeast(1f)
            val vx = (rawX / len) * speed * clampedDt
            val vy = (rawY / len) * speed * clampedDt

            val tryX = (nx + vx).coerceIn(CabinMap.FLOOR_LEFT + 6f, CabinMap.FLOOR_RIGHT - 6f)
            if (!collidesAt(tryX, ny)) nx = tryX

            val tryY = (ny + vy).coerceIn(CabinMap.FLOOR_TOP + 4f, CabinMap.FLOOR_BOTTOM - 4f)
            if (!collidesAt(nx, tryY)) ny = tryY

            nFacing = if (abs(rawX) > abs(rawY)) {
                if (rawX < 0f) Direction.LEFT else Direction.RIGHT
            } else {
                if (rawY < 0f) Direction.UP else Direction.DOWN
            }

            footstepTimer += clampedDt
            val stepInterval = if (s.isStealth) 0.42f else 0.28f
            if (footstepTimer >= stepInterval) {
                footstepTimer = 0f
                audio.playFootstep(s.isStealth)
            }
        } else {
            footstepTimer = 0.2f
        }

        val nearby = findNearestInteractable(nx, ny, nFacing)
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

    private fun collidesAt(cx: Float, cy: Float): Boolean {
        val foot = PixelRect(cx - 6f, cy - 4f, 12f, 8f)
        return CabinMap.colliders.any { it.intersects(foot) }
    }

    private fun findNearestInteractable(px: Float, py: Float, facing: Direction): Interactable? {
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
        val probe = PixelRect(probeX - 9f, probeY - 9f, 18f, 18f)
        val candidates = CabinMap.interactables.filter { it.zone.intersects(probe) }
        return candidates.minByOrNull {
            val dx = it.zone.centerX - probeX
            val dy = it.zone.centerY - probeY
            dx * dx + dy * dy
        }
    }

    private fun enqueueDialogue(lines: List<DialogueLine>) {
        if (lines.isEmpty()) return
        dialogueQueue.addAll(lines)
        showNextDialogueLine()
    }

    private fun showNextDialogueLine() {
        val line = dialogueQueue.removeFirstOrNull() ?: return
        typewriterJob?.cancel()
        if (line.emotion != Emotion.NONE) showEmotion(line.emotion, 2400L)
        if (line.soundCue != null) showAmbientCue(line.soundCue)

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
                delay(24L)
                _uiState.update { st ->
                    st.copy(
                        dialogueCharsShown = i,
                        dialogueFullyRevealed = i >= total
                    )
                }
                if (i % 3 == 0 && line.text[i - 1] != ' ') {
                    audio.playTypeBlip(line.speaker)
                }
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

    private fun showAmbientCue(cue: String) {
        _uiState.update { it.copy(ambientSubtitle = cue) }
    }

    private fun showToast(text: String) {
        toastClearJob?.cancel()
        _uiState.update { it.copy(statusToast = text) }
        toastClearJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { it.copy(statusToast = null) }
        }
    }

    private fun saveCurrentCheckpoint() {
        val s = _uiState.value
        storage.saveCheckpoint(
            SavedCheckpoint(
                playerX = s.playerX,
                playerY = s.playerY,
                facing = s.facing,
                flashlightOn = s.flashlightOn,
                progress = s.progress,
                savedAtText = s.clockLabel
            )
        )
        _uiState.update { it.copy(hasSavedGame = true) }
    }

    private fun buildInventory(flashlightOn: Boolean, progress: CabinProgress): List<InventoryItem> = listOf(
        InventoryItem(
            id = "flashlight",
            name = "Linterna",
            description = if (flashlightOn) "Encendida — ilumina al frente." else "Apagada — botón LINTE para usar.",
            active = flashlightOn
        ),
        InventoryItem(
            id = "radio",
            name = "Radio CB",
            description = if (progress.reportSent) "Estática en canal 4." else "Enlace con Connor (Torre 12).",
            active = progress.checkedInConnor
        ),
        InventoryItem(
            id = "logbook",
            name = "Cuaderno",
            description = "Rutina Acto 1: ${progress.completedRoutineCount}/4 completado.",
            active = progress.completedRoutineCount == 4
        )
    )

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
