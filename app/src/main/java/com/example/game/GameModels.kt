package com.example.game

enum class AppScreen {
    MAIN_MENU,
    PLAYING,
    PAUSED
}

enum class SceneId(val displayTitle: String) {
    PROLOGUE_DRIVE_DAY("RUTA 19 — DÍA"),
    PROLOGUE_DINER("CAFETERÍA DE RUTA"),
    PROLOGUE_BATHROOM("BAÑO"),
    PROLOGUE_DRIVE_NIGHT("RUTA 19 — NOCHE"),
    PROLOGUE_RANGER_OUTSIDE("ENTRADA DEL PARQUE"),
    PROLOGUE_RANGER_OFFICE("OFICINA DEL JEFE"),
    PROLOGUE_TOWER_BASE("BASE TORRE 11"),
    TOWER_CABIN("TORRE 11")
}

enum class Direction {
    DOWN,
    UP,
    LEFT,
    RIGHT
}

enum class Emotion {
    NONE,
    EXCLAMATION, // !
    QUESTION,    // ?
    SILENCE      // ...
}

enum class ControlMode {
    DPAD,
    JOYSTICK
}

enum class Speaker {
    NARRATOR,
    JACK,
    CONNOR,
    MOM,
    WAITRESS,
    CHIEF
}

enum class PortraitMood {
    CALM,
    CONCERNED,
    RADIO_FRIENDLY,
    RADIO_STATIC
}

enum class ActionKind {
    HAND,
    EYE,
    RADIO,
    COFFEE,
    FIRE,
    SWITCH,
    DOOR,
    CLOSET,
    PHONE,
    BOOK,
    FRIDGE,
    BED,
    FOOD,
    WATER,
    STAIRS,
    PERSON,
    CAR
}

enum class InteractableId {
    // Tower 11 Cabin
    RADIO_DESK,
    PARK_MAP,
    LOGBOOK,
    PHONE,
    STOVE,
    COFFEE_MAKER,
    FRIDGE,
    BED,
    CLOSET,
    LIGHT_SWITCH,
    SOUTH_DOOR,
    WINDOW_NORTH,
    WINDOW_WEST,
    WINDOW_EAST,

    // Diner
    DINER_BOOTH,
    DINER_COUNTER,
    DINER_BATHROOM_DOOR,
    DINER_EXIT_DOOR,

    // Bathroom
    BATHROOM_TOILET,
    BATHROOM_SINK,
    BATHROOM_EXIT_DOOR,

    // Ranger Station Exterior
    RANGER_OFFICE_DOOR,
    RANGER_PARK_SIGN,
    RANGER_CAMPER,
    RANGER_DIRT_PATH,

    // Ranger Office Interior
    OFFICE_CENTER_TRIGGER,
    OFFICE_CHIEF,
    OFFICE_MAP,
    OFFICE_EXIT_DOOR,

    // Tower Base Exterior
    TOWER_STAIRS,
    TOWER_SIGN
}

data class PixelRect(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float
) {
    val right: Float get() = x + w
    val bottom: Float get() = y + h
    val centerX: Float get() = x + w * 0.5f
    val centerY: Float get() = y + h * 0.5f

    fun intersects(other: PixelRect): Boolean {
        return x < other.right && right > other.x && y < other.bottom && bottom > other.y
    }
}

data class Interactable(
    val id: InteractableId,
    val label: String,
    val kind: ActionKind,
    val zone: PixelRect,
    val promptOffsetX: Float = 0f,
    val promptOffsetY: Float = -6f
)

data class DialogueLine(
    val speaker: Speaker,
    val speakerName: String,
    val text: String,
    val mood: PortraitMood = PortraitMood.CALM,
    val emotion: Emotion = Emotion.NONE,
    val soundCue: String? = null,
    val isPhoneMessage: Boolean = false
)

data class ChoiceOption(
    val id: String,
    val label: String,
    val subtitle: String? = null
)

data class ActiveChoice(
    val id: String,
    val title: String,
    val options: List<ChoiceOption>
)

data class GameSettings(
    val masterVolume: Float = 0.8f,
    val sfxVolume: Float = 0.85f,
    val ambientVolume: Float = 0.65f,
    val vhsFilterEnabled: Boolean = true,
    val controlMode: ControlMode = ControlMode.DPAD,
    val controlsOpacity: Float = 0.72f,
    val hapticsEnabled: Boolean = true,
    val ambientSubtitlesEnabled: Boolean = true
)

data class CabinProgress(
    val checkedInConnor: Boolean = false,
    val coffeeBrewed: Boolean = false,
    val stoveLit: Boolean = false,
    val mapChecked: Boolean = false,
    val logbookRead: Boolean = false,
    val reportSent: Boolean = false,
    val phoneChecked: Boolean = false,
    val closetChecked: Boolean = false,
    val lightsOn: Boolean = true,
    val nightMood: Boolean = false
) {
    val completedRoutineCount: Int
        get() = listOf(coffeeBrewed, stoveLit, mapChecked, reportSent).count { it }
}

data class PrologueProgress(
    val familyTextStage: Int = 0,
    val dayDriveDone: Boolean = false,
    val foodOrdered: String? = null,
    val foodEaten: Boolean = false,
    val tipPercent: Int? = null,
    val needsBathroom: Boolean = false,
    val peed: Boolean = false,
    val handsWashed: Boolean = false,
    val nightDriveDone: Boolean = false,
    val chiefScareDone: Boolean = false,
    val talkedToChief: Boolean = false,
    val hasFlashlight: Boolean = false,
    val arrivedTowerCabin: Boolean = false
)

data class InventoryItem(
    val id: String,
    val name: String,
    val description: String,
    val active: Boolean = false
)

data class SavedCheckpoint(
    val scene: SceneId,
    val playerX: Float,
    val playerY: Float,
    val facing: Direction,
    val flashlightOn: Boolean,
    val progress: CabinProgress,
    val prologue: PrologueProgress,
    val savedAtText: String
)

data class GameUiState(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val scene: SceneId = SceneId.PROLOGUE_DRIVE_DAY,
    val showOptions: Boolean = false,
    val showCredits: Boolean = false,
    val showExitConfirm: Boolean = false,
    val showInventoryPanel: Boolean = false,
    val hasSavedGame: Boolean = false,
    val settings: GameSettings = GameSettings(),
    val playerX: Float = 240f,
    val playerY: Float = 166f,
    val facing: Direction = Direction.UP,
    val isMoving: Boolean = false,
    val isStealth: Boolean = false,
    val flashlightOn: Boolean = false,
    val emotion: Emotion = Emotion.NONE,
    val nearbyInteractable: Interactable? = null,
    val progress: CabinProgress = CabinProgress(),
    val prologue: PrologueProgress = PrologueProgress(),
    val activeDialogue: DialogueLine? = null,
    val dialogueCharsShown: Int = 0,
    val dialogueFullyRevealed: Boolean = false,
    val activeChoice: ActiveChoice? = null,
    val ambientSubtitle: String? = null,
    val statusToast: String? = null,
    val clockLabel: String = "13:15",
    val routineCompleteBanner: Boolean = false,
    val inventory: List<InventoryItem> = emptyList(),
    // Drive & cinematic effects
    val driveScroll: Float = 0f,
    val driveLaneOffset: Float = 0f,
    val chiefVisible: Boolean = false,
    val chiefX: Float = 240f,
    val chiefY: Float = 112f,
    val screenShake: Float = 0f,
    val scareFlashAlpha: Float = 0f,
    val sceneFadeAlpha: Float = 0f,
    val sittingAtBooth: Boolean = false
)
