package com.example.game

enum class AppScreen {
    MAIN_MENU,
    PLAYING,
    PAUSED
}

enum class SceneId(val displayTitle: String) {
    PROLOGUE_INTRO("IRONBARK"),
    PROLOGUE_DRIVE_DAY("RUTA 19 — DÍA"),
    PROLOGUE_DINER_EXTERIOR("ESTACIONAMIENTO"),
    PROLOGUE_DINER("CAFETERÍA DE RUTA"),
    PROLOGUE_BATHROOM("BAÑO"),
    PROLOGUE_DRIVE_NIGHT("RUTA 19 — NOCHE"),
    PROLOGUE_RANGER_OUTSIDE("ENTRADA DEL PARQUE"),
    PROLOGUE_RANGER_OFFICE("OFICINA DEL JEFE"),
    PROLOGUE_TRAIL_BRIDGE("PUENTE Y ANTENA"),
    PROLOGUE_TRAIL_CROSSROADS("BIFURCACIÓN"),
    PROLOGUE_TOWER_BASE("BASE TORRE 11"),
    PROLOGUE_TOWER_STAIRS("ESCALERAS TORRE 11"),
    TOWER_CABIN("TORRE 11")
}

enum class TowerArrivalStage {
    LIGHTS_OFF,
    DROP_SUITCASE,
    CLOSE_DOOR,
    SIT_RADIO_STATIC,
    COMPUTER_UPDATE,
    FIND_PASSWORD,
    COMPUTER_LOGIN,
    RAINBOW_OS,
    CONNOR_CALL,
    DONE_LOCKED
}

enum class RainbowScreenMode {
    OLD_TERMINAL,
    UPDATE,
    LOGIN,
    DESKTOP,
    REPORT_FORM
}

enum class BillyStage {
    NOT_SCARED,
    CHATTING,
    CHECKING_COMPUTER,
    OPENING_PATH,
    DONE
}

enum class DinerStage {
    ENTER_GREETING,
    CHOOSE_SEAT,
    WAITING_BARBARA_FIRST,
    WAIT_RETRY_ORDER,
    ORDERING,
    WAITING_FOR_BATHROOM_THOUGHT,
    NEED_BATHROOM,
    WAITING_FOR_FOOD,
    EATING_FOOD,
    AFTER_MEAL_CHAT,
    WAITING_KAYLA_AND_BILL,
    PAYING_BILL,
    DONE_LEAVE
}

data class TrafficVehicle(
    val x: Float,
    val y: Float,
    val speed: Float,
    val isCamper: Boolean,
    val color: Int
)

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
    CHIEF,
    MITCH,
    KAYLA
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

    // Diner Exterior
    DINER_EXT_DOOR,
    DINER_EXT_CAMPER,

    // Diner
    DINER_BOOTH,
    DINER_BOOTH_LEFT,
    DINER_BOOTH_BOTTOM,
    DINER_COUNTER,
    DINER_CUSTOMER_1,
    DINER_CUSTOMER_2,
    DINER_CUSTOMER_3,
    DINER_BATHROOM_DOOR,
    DINER_EXIT_DOOR,

    // Bathroom
    BATHROOM_TOILET,
    BATHROOM_FLUSH,
    BATHROOM_SINK,
    BATHROOM_TOWEL,
    BATHROOM_EXIT_DOOR,

    // Ranger Station Exterior
    RANGER_BULLETIN_BOARD,
    RANGER_OFFICE_DOOR,
    RANGER_PARK_SIGN,
    RANGER_CAMPER,
    RANGER_DIRT_PATH,

    // Ranger Office Interior
    OFFICE_CENTER_TRIGGER,
    OFFICE_CHIEF,
    OFFICE_COMPUTER,
    OFFICE_MAP,
    OFFICE_EXIT_DOOR,

    // Night Trail: Bridge & Signal Tower
    TRAIL_SIGNAL_TOWER,
    TRAIL_BRIDGE_EAST,

    // Night Trail: Crossroads
    CROSSROADS_SIGN,
    CROSSROADS_LEFT_TOWER,
    CROSSROADS_RIGHT_GOLD_CREEK,

    // Tower Base Exterior & Stairs
    TOWER_OUTHOUSE,
    TOWER_STAIRS,
    TOWER_SIGN,
    STAIRS_TOP_DOOR,

    // Tower 11 Arrival additions
    CABIN_SUITCASE_SPOT,
    CABIN_COMPUTER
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
    val isPhoneMessage: Boolean = false,
    val chatHeader: String? = null,
    val showIdCard: Boolean = false,
    val triggerTruckPass: Boolean = false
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
    val ambientSubtitlesEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.ES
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
    val sawDinerSign: Boolean = false,
    val parkedAtDiner: Boolean = false,
    val dinerStage: DinerStage = DinerStage.ENTER_GREETING,
    val chosenSeatId: InteractableId? = null,
    val foodOrdered: String? = null,
    val drinkOrdered: String? = null,
    val foodEaten: Boolean = false,
    val tipPercent: Int? = null,
    val billPaid: Boolean = false,
    val needsBathroom: Boolean = false,
    val peed: Boolean = false,
    val flushed: Boolean = false,
    val handsWashed: Boolean = false,
    val handsDried: Boolean = false,
    val nightDriveDone: Boolean = false,
    val saw802Time: Boolean = false,
    val parkedAtRanger: Boolean = false,
    val sawMissingBoard: Boolean = false,
    val billyStage: BillyStage = BillyStage.NOT_SCARED,
    val hasTowerKeys: Boolean = false,
    val chiefScareDone: Boolean = false,
    val talkedToChief: Boolean = false,
    val hasFlashlight: Boolean = false,
    val saw1132Time: Boolean = false,
    val crossedBridge: Boolean = false,
    val sawSignalTower: Boolean = false,
    val sawCrossroadsSign: Boolean = false,
    val arrivedTowerCabin: Boolean = false,
    val towerArrivalStage: TowerArrivalStage = TowerArrivalStage.LIGHTS_OFF,
    val suitcaseDropped: Boolean = false,
    val doorClosed: Boolean = false,
    val radioStaticHeard: Boolean = false,
    val rainbowUpdated: Boolean = false,
    val sawRulesPassword: Boolean = false,
    val rainbowUnlocked: Boolean = false,
    val reportFormSubmitted: Boolean = false,
    val connorCallDone: Boolean = false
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
    val showMissingBoard: Boolean = false,
    val showTimeCardText: String? = null,
    val hasSavedGame: Boolean = false,
    val settings: GameSettings = GameSettings(),
    val playerX: Float = 240f,
    val playerY: Float = 166f,
    val facing: Direction = Direction.UP,
    val isMoving: Boolean = false,
    val isStealth: Boolean = false,
    val flashlightOn: Boolean = false,
    val carryingSuitcase: Boolean = false,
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
    val driveSpeed: Float = 155f,
    val driveLaneOffset: Float = 38f,
    val truckActive: Boolean = false,
    val truckY: Float = -180f,
    val drivingInLot: Boolean = false,
    val camperLotX: Float = 66f,
    val camperLotY: Float = 198f,
    val barbaraX: Float = 192f,
    val barbaraY: Float = 66f,
    val barbaraTargetX: Float = 192f,
    val barbaraTargetY: Float = 66f,
    val trafficVehicles: List<TrafficVehicle> = emptyList(),
    val plateOnTable: Boolean = false,
    val chiefVisible: Boolean = false,
    val chiefX: Float = 240f,
    val chiefY: Float = 122f,
    val chiefTargetX: Float = 240f,
    val chiefTargetY: Float = 122f,
    val screenShake: Float = 0f,
    val scareFlashAlpha: Float = 0f,
    val sceneFadeAlpha: Float = 0f,
    val sittingAtBooth: Boolean = false,
    val sittingAtDesk: Boolean = false,
    val showRulesBoard: Boolean = false,
    val showRainbowComputer: Boolean = false,
    val rainbowMode: RainbowScreenMode = RainbowScreenMode.OLD_TERMINAL,
    val passwordError: String? = null
)
