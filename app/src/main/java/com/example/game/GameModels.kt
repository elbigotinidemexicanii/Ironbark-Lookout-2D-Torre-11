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
    PROLOGUE_SHED("COBERTIZO"),
    PROLOGUE_TOWER_STAIRS("ESCALERAS TORRE 11"),
    TOWER_CABIN("TORRE 11"),
    GOLD_CREEK_TRAIL("GOLD CREEK TRAIL"),
    CAMPSITE_NIGHT("CAMPAMENTO")
}

enum class SkyWeather {
    DAY_CLEAR,
    DUSK_CLOUDY,
    NIGHT_CLOUDY,
    NIGHT_CLEAR
}

fun resolveSkyWeather(state: GameUiState): SkyWeather {
    val pr = state.prologue
    val ord = pr.nightShiftStage.ordinal
    return when {
        pr.isDay2 && !pr.after907Return && ord < NightShiftStage.N3_ENDING_834.ordinal -> SkyWeather.DAY_CLEAR
        ord in NightShiftStage.N3_ENDING_834.ordinal..NightShiftStage.N5_TURN_OFF_LIGHT_SLEEP.ordinal -> SkyWeather.DUSK_CLOUDY
        ord in NightShiftStage.N2_NEED_FIREWOOD.ordinal..NightShiftStage.N2_ENDING_227.ordinal -> SkyWeather.NIGHT_CLOUDY
        ord >= NightShiftStage.N5_TWO_NIGHTS_CARD.ordinal -> SkyWeather.NIGHT_CLOUDY
        else -> SkyWeather.NIGHT_CLEAR
    }
}

enum class NightShiftStage {
    NONE,
    CONNOR_ASK_FIRE,
    NEED_FIREWOOD,
    LIGHT_STOVE,
    CONNOR_SMOKE_CHECK,
    REPLY_REPORT,
    CHECK_GEAR_AND_WEATHER,
    SUBMIT_REPORT,
    CONNOR_GOODNIGHT,
    FREE_ROAM_SLEEP,
    ASLEEP_326,
    WAKE_IN_BED,
    WAKE_CHECK_RADIO,
    WAKE_PEE_BALCONY,
    WAKE_BINOCULARS_SHADOWS,
    WAKE_BACK_TO_BED,
    NOCHE_2_CARD,
    DAY2_COFFEE_SIP,
    DAY2_TAKE_PHOTO,
    DAY2_FINISH_COFFEE,
    DAY2_ENTER_CABIN,
    DAY2_PUT_MUG,
    DAY2_CONNOR_RADIO,
    DAY2_LOOK_SMOKE,
    DAY2_SMOKE_SPOTTED,
    GC_CONNOR_REPORT_SMOKE,
    GC_TAKE_BEAR_SPRAY,
    GC_GO_GOLD_CREEK,
    GC_TIME_837,
    GC_NIGHT_CAMP,
    GC_KAYLA_CHAT,
    GC_CLOSED_PATH,
    GC_GET_POT,
    GC_FILL_POT,
    GC_EXTINGUISH_FIRE,
    GC_RETURN_TOWER,
    GC_ENDING_907,
    GC_RETURN_CROSSROADS,
    GC_RETURN_RADIO_DEBRIEF,
    GC_FINAL_DONE,
    N2_NEED_FIREWOOD,
    N2_LIGHT_STOVE,
    N2_CHECK_WEATHER,
    N2_SUBMIT_REPORT,
    N2_COOK_FRIDGE,
    N2_PUT_IN_OVEN,
    N2_WATCH_PC_VIDEOS,
    N2_CONNOR_FINAL_CALL,
    N2_TAKE_FROM_OVEN,
    N2_EAT_ON_BED,
    N2_LIGHTS_OFF_SLEEP,
    N2_ENDING_227,
    N3_WAKE_227_IN_BED,
    N3_STAND_AVOID_LIGHT,
    N3_WAIT_HORNED_SHADOW,
    N3_OPEN_DOOR_SKULL,
    N3_CALL_CONNOR,
    N3_GO_TO_SLEEP,
    N3_NOCHE3_CARD,
    N3_MONOLOGUE_CARD,
    N3_TIME_834_CARD,
    N3_ENDING_834,
    N3_BINOCULARS_DIRTY,
    N3_SEE_FLARE,
    N3_ENTER_FOR_RADIO,
    N3_CLOSE_DOOR_FOR_HIKER,
    N3_HIKER_CALL,
    N3_CHECK_MAP,
    N3_HIKER_FINAL_CALL,
    N3_HIKER_ENDING,
    N3_BILLY_KNOCK,
    N3_BILLY_TALKING,
    N3_CLOSE_DOOR_AFTER_BILLY,
    N3_PLACE_SUPPLY_BOX,
    N3_BILLY_ENDING,
    N3_CHECK_WEATHER_REPORT,
    N3_LASAGNA_FRIDGE,
    N3_LASAGNA_MICROWAVE,
    N3_MICROWAVE_WAIT,
    N3_TAKE_LASAGNA,
    N3_EAT_LASAGNA_BED,
    N3_DISH_IN_SINK,
    N3_FINAL_UPDATE_ENDING,
    N3_SILAS_NEED_WOOD,
    N3_SILAS_EXIT_SHED,
    N3_SILAS_TALKING,
    N3_SILAS_PUT_WOOD_STOVE,
    N3_SILAS_RADIO_CALL,
    N3_SILAS_ENDING,
    N5_TURN_OFF_LIGHT_SLEEP,
    N5_MONOLOGUE_CARD,
    N5_TWO_NIGHTS_CARD,
    N5_TIME_918_CARD,
    N5_CONNOR_UPDATE_CALL,
    N5_PC_CONSOLE_UPDATE,
    N5_GENERATOR_OUTAGE,
    N5_OUTHOUSE_PEE,
    N5_CLIMB_TO_WEEK_LATER,
    N5_ONE_WEEK_LATER_ENDING,
    FIN_MONOLOGUE_CARD,
    FIN_TIME_234_CARD,
    FIN_WAKE_RADIO_LISTEN,
    FIN_STAND_UP_RADIO,
    FIN_CONNOR_RADIO_CALL,
    FIN_DOOR_CONNOR_FAREWELL,
    FIN_BINOCULARS_RITUAL,
    FIN_CAMERA_RITUAL,
    FIN_HIDE_UNDER_BED,
    FIN_ESCAPE_TOWER,
    FIN_STAIRS_CHASE,
    FIN_BASE_HIDE_OUTHOUSE,
    FIN_BASE_RUN_CAMPER,
    FIN_EPILOGUE_1,
    FIN_EPILOGUE_2,
    FIN_EPILOGUE_3,
    FIN_DRIVE_CREDITS,
    FIN_BY_CARD,
    FIN_THE_END_MENU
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
    REPORT_FORM,
    REPORT_OK,
    REPORT_DATA,
    FLASH_DRIVE_FOLDER,
    VIDEO_PLAYER,
    TRAIL_MAP,
    PLAGUE_GAME,
    CONSOLE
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

enum class AspectRatioMode(val label: String) {
    RATIO_16_9("16:9"),
    RATIO_4_3("4:3"),
    AUTO("AUTO")
}

enum class AudioProfile(val label: String) {
    AUTO("AUTO"),
    PHONE("BOCINA"),
    HEADPHONES("AUDÍFONOS"),
    TV("TV")
}

enum class ShaderQuality(val label: String) {
    OFF("OFF"),
    SUBTLE("SUTIL"),
    ATMOSPHERIC("INTENSO")
}

enum class Speaker {
    NARRATOR,
    JACK,
    CONNOR,
    MOM,
    WAITRESS,
    CHIEF,
    MITCH,
    KAYLA,
    SILAS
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
    DINER_CUSTOMER_MID,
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
    BASE_GENERATOR_P2500,
    BASE_ESCAPE_CAMPER,
    TOWER_STAIRS,
    TOWER_SIGN,
    BASE_SHED_DOOR,
    STAIRS_TOP_DOOR,
    STAIRS_DOWN_BASE,
    STAIRS_LOOK_SKY,
    STAIRS_PEE_EDGE,

    // Storage Shed Interior
    SHED_WOOD_PILE,
    SHED_EXIT_DOOR,
    SHED_DESK,
    SHED_GAS,
    SHED_BOARD,
    SHED_SHELF,

    // Tower 11 Arrival additions
    CABIN_SUITCASE_SPOT,
    CABIN_COMPUTER,

    // Tower 11 Night Shift items & tools
    CABIN_GAS_CAN,
    CABIN_MATCHES,
    CABIN_COMPASS,
    CABIN_BINOCULARS,
    CABIN_WIND_METER,
    CABIN_THERMOMETER,
    CABIN_BEAR_SPRAY,
    CABIN_MICROWAVE,
    CABIN_SINK,
    CABIN_KITCHEN_OVEN,
    BASE_TO_CROSSROADS,
    GOLD_BEAR_SIGN,
    GOLD_EXIT_EAST,
    GOLD_EXIT_WEST,
    CAMP_NO_CAMPING_SIGN,
    CAMP_FIRE,
    CAMP_POT,
    CAMP_WATER,
    CAMP_CLOSED_PATH,
    CAMP_RETURN_TRAIL,
    DROPPED_ITEM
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
    val storyHelpEnabled: Boolean = false,
    val language: AppLanguage = AppLanguage.ES,
    val aspectRatioMode: AspectRatioMode = AspectRatioMode.RATIO_16_9,
    val audioProfile: AudioProfile = AudioProfile.AUTO,
    val shaderQuality: ShaderQuality = ShaderQuality.SUBTLE,
    val showTouchControls: Boolean = true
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
    val connorCallDone: Boolean = false,
    val nightShiftStage: NightShiftStage = NightShiftStage.NONE,
    val hasFirewood: Boolean = false,
    val woodPlaced: Boolean = false,
    val hasGasCan: Boolean = false,
    val gasPoured: Boolean = false,
    val hasMatches: Boolean = false,
    val stoveDoorClosed: Boolean = false,
    val hasCompass: Boolean = false,
    val hasBinoculars: Boolean = false,
    val hasWindMeter: Boolean = false,
    val windChecked: Boolean = false,
    val tempChecked: Boolean = false,
    val skyChecked: Boolean = false,
    val submittedTemp: String = "46.5",
    val submittedWind: String = "20",
    val submittedWeather: String = "Clear",
    val submittedHikers: String = "0",
    val submittedReporter: String = "Jack",
    val goodnightDone: Boolean = false,
    val asleep326: Boolean = false,
    val wakeRadioChecked: Boolean = false,
    val wakePeedBalcony: Boolean = false,
    val wakeSawShadows: Boolean = false,
    val isDay2: Boolean = false,
    val coffeeSips: Int = 0,
    val day2PhotoTaken: Boolean = false,
    val day2MugPlaced: Boolean = false,
    val day2ConnorAlerted: Boolean = false,
    val day2ConnorDone: Boolean = false,
    val day2SmokeSpotted: Boolean = false,
    val gcConnorDone: Boolean = false,
    val hasBearSpray: Boolean = false,
    val sawBearSign: Boolean = false,
    val saw837Card: Boolean = false,
    val sawNoCampingSign: Boolean = false,
    val kaylaChatDone: Boolean = false,
    val closedPathChecked: Boolean = false,
    val hasCampPot: Boolean = false,
    val campPotFilled: Boolean = false,
    val campFireExtinguished: Boolean = false,
    val ending907Reached: Boolean = false,
    val after907Return: Boolean = false,
    val finalDebriefDone: Boolean = false,
    // Night 2 finale after Connor's Gold Creek radio debrief
    val n2HasFirewood: Boolean = false,
    val n2SawShedShadow: Boolean = false,
    val n2WoodPlaced: Boolean = false,
    val n2StoveLit: Boolean = false,
    val n2KaylaUnread: Boolean = false,
    val n2WindChecked: Boolean = false,
    val n2TempChecked: Boolean = false,
    val n2ReportSubmitted: Boolean = false,
    val n2SubmittedTemp: String = "46.5",
    val n2SubmittedWind: String = "19",
    val n2SubmittedWeather: String = "Cloud",
    val n2SubmittedHikers: String = "1",
    val n2SubmittedReporter: String = "Jack",
    val n2CasserolePrepped: Boolean = false,
    val n2CasseroleInOven: Boolean = false,
    val n2WatchedTraining: Boolean = false,
    val n2OpenedFlashDrive: Boolean = false,
    val n2ConnorGoodnightDone: Boolean = false,
    val n2CasseroleBaked: Boolean = false,
    val n2CasseroleEaten: Boolean = false,
    val n2Ending227Reached: Boolean = false,
    val n3SawHornedShadow: Boolean = false,
    val n3SawSkullAtDoor: Boolean = false,
    val n3ConnorCallDone: Boolean = false,
    val n3Ending834Reached: Boolean = false,
    val n3BinocularsCleaned: Boolean = false,
    val n3SawFlare: Boolean = false,
    val n3DoorClosedForHiker: Boolean = false,
    val n3MapCheckedForHiker: Boolean = false,
    val n3HikerDirectionChosen: Boolean = false,
    val n3HikerEndingReached: Boolean = false,
    val n3BillyVisited: Boolean = false,
    val n3SupplyBoxPlaced: Boolean = false,
    // Night 3 finale: weather report (23 kn, 58 F, Cloud, 1, Jack) -> lasagna -> microwave + plague.exe -> bed -> sink
    val n3WindChecked: Boolean = false,
    val n3TempChecked: Boolean = false,
    val n3ReportSubmitted: Boolean = false,
    val n3SubmittedTemp: String = "58",
    val n3SubmittedWind: String = "23",
    val n3SubmittedWeather: String = "Cloud",
    val n3SubmittedHikers: String = "1",
    val n3SubmittedReporter: String = "Jack",
    val n3LasagnaTaken: Boolean = false,
    val n3LasagnaInMicrowave: Boolean = false,
    val n3PlayedPlague: Boolean = false,
    val n3LasagnaReady: Boolean = false,
    val n3LasagnaEaten: Boolean = false,
    val n3DishInSink: Boolean = false,
    // Night 3 Silas encounter after shed firewood + Connor silent radio ending
    val n3SilasHasWood: Boolean = false,
    val n3SilasEncounterDone: Boolean = false,
    val n3SilasWoodPlaced: Boolean = false,
    val n3SilasRadioDone: Boolean = false,
    // 2 nights later (9:18 PM): Connor update call -> Console update -> Power outage (P 2500) -> Outhouse mic -> 1 week later
    val n5ConnorUpdateDone: Boolean = false,
    val n5ConsoleUpdated: Boolean = false,
    val n5PowerOutageActive: Boolean = false,
    val n5PowerRestored: Boolean = false,
    val n5OuthousePeed: Boolean = false,
    val n5OneWeekLaterReached: Boolean = false,
    // Grand Finale: 2:34 AM -> Ritual -> Photo -> Hide under bed -> Chase -> Outhouse hide -> Escape camper -> Epilogue -> Credits
    val finConnorRadioDone: Boolean = false,
    val finDoorFarewellDone: Boolean = false,
    val finRitualZoomed: Boolean = false,
    val finPhotoTaken: Boolean = false,
    val finHidUnderBedDone: Boolean = false,
    val finHidOuthouseDone: Boolean = false,
    val finGameCompleted: Boolean = false
)

data class DroppedItem(
    val itemId: String,
    val name: String,
    val scene: SceneId,
    val x: Float,
    val y: Float
)

data class InventoryItem(
    val id: String,
    val name: String,
    val description: String,
    val active: Boolean = false,
    val droppable: Boolean = false,
    val usable: Boolean = false,
    val selected: Boolean = false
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
    val showStoryGuide: Boolean = false,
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
    val dinerApproachY: Float = -180f,
    val drivingInLot: Boolean = false,
    val camperLotX: Float = 66f,
    val camperLotY: Float = 198f,
    val barbaraX: Float = 148f,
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
    val passwordError: String? = null,
    val showWindMeter: Boolean = false,
    val showThermometer: Boolean = false,
    val showBinocularsSky: Boolean = false,
    val showSleep326: Boolean = false,
    val sleepyEffect: Boolean = false,
    val lyingInBed: Boolean = false,
    val holdingCoffeeMug: Boolean = false,
    val showNoche2Card: Boolean = false,
    val showBinocularsShadows: Boolean = false,
    val showCameraViewfinder: Boolean = false,
    val showBinocularsSmoke: Boolean = false,
    val showKaylaPhone: Boolean = false,
    val show837Card: Boolean = false,
    val showEnding907: Boolean = false,
    val equippedItemId: String? = null,
    val droppedItems: List<DroppedItem> = emptyList(),
    val nearbyDroppedItem: DroppedItem? = null,
    val sprayMistTimer: Float = 0f,
    val shedShadowTimer: Float = 0f,
    val showCasserolePrep: Boolean = false,
    val showEatCasserole: Boolean = false,
    val showEnding227: Boolean = false,
    val activeVideoId: String? = null,
    // Night 3 (2:27 AM -> 8:34 PM dusk ending)
    val sleeplessEffect: Boolean = false,
    val windowShadowTimer: Float = 0f,
    val hornedShadowVisible: Boolean = false,
    val hornedShadowTimer: Float = 0f,
    val showDiscoveredGameOver: Boolean = false,
    val showSkullAtDoor: Boolean = false,
    val showNoche3Card: Boolean = false,
    val showNoche3Monologue: Boolean = false,
    val showTime834Card: Boolean = false,
    val showDirtyBinoculars: Boolean = false,
    val showFlareSky: Boolean = false,
    val hikerMapRadioStep: Int = 0,
    val hikerMapRadioTimer: Float = 0f,
    val billyAtDoor: Boolean = false,
    val billyShadowTimer: Float = 0f,
    val holdingSupplyBox: Boolean = false,
    val holdingLasagna: Boolean = false,
    val holdingDirtyDish: Boolean = false,
    val holdingFirewood: Boolean = false,
    val showEatLasagna: Boolean = false,
    val microwaveTimer: Float = 0f,
    val silasVisible: Boolean = false,
    val silasX: Float = 172f,
    val silasY: Float = 160f,
    val silasShadowTimer: Float = 0f,
    val silasLeaving: Boolean = false,
    val silasFadeDarkness: Float = 0f,
    val showN5MonologueCard: Boolean = false,
    val showN5TwoNightsCard: Boolean = false,
    val showN5Time918Card: Boolean = false,
    val showOuthouseMic: Boolean = false,
    val showN5OneWeekLaterCard: Boolean = false,
    // Grand Finale overlays & chase state
    val showFinMonologueCard: Boolean = false,
    val showFinTime234Card: Boolean = false,
    val showCultBinoculars: Boolean = false,
    val showCultCamera: Boolean = false,
    val showUnderBedMic: Boolean = false,
    val underBedForced: Boolean = true,
    val showOuthouseHideMic: Boolean = false,
    val showFinCaughtGameOver: Boolean = false,
    val finCaughtReason: String = "",
    val finCaughtRetryMode: String = "bed",
    val showFinEpilogue1: Boolean = false,
    val showFinEpilogue2: Boolean = false,
    val showFinEpilogue3: Boolean = false,
    val showFinCreditsDrive: Boolean = false,
    val showFinByCard: Boolean = false,
    val showFinEndBlackMenu: Boolean = false,
    val isSprinting: Boolean = false,
    val cultistVisible: Boolean = false,
    val cultistX: Float = 240f,
    val cultistY: Float = 120f,
    val cultistAlertTimer: Float = 0f,
    val baseHideTimer: Float = 0f,
    val isTvMode: Boolean = false,
    val externalInputActive: Boolean = false,
    val activeInputHintType: String = "TOUCH" // TOUCH, GAMEPAD, KEYBOARD
)
