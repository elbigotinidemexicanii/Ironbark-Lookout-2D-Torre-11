package com.example.game

import android.content.Context
import android.content.SharedPreferences

class GameStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ironbark_2d_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): GameSettings {
        val modeName = prefs.getString("control_mode", ControlMode.DPAD.name)
        val controlMode = runCatching { ControlMode.valueOf(modeName ?: ControlMode.DPAD.name) }
            .getOrDefault(ControlMode.DPAD)
        val langName = prefs.getString("app_language", AppLanguage.ES.name)
        val language = runCatching { AppLanguage.valueOf(langName ?: AppLanguage.ES.name) }
            .getOrDefault(AppLanguage.ES)
        return GameSettings(
            masterVolume = prefs.getFloat("master_vol", 0.8f).coerceIn(0f, 1f),
            sfxVolume = prefs.getFloat("sfx_vol", 0.85f).coerceIn(0f, 1f),
            ambientVolume = prefs.getFloat("ambient_vol", 0.65f).coerceIn(0f, 1f),
            vhsFilterEnabled = prefs.getBoolean("vhs_filter", true),
            controlMode = controlMode,
            controlsOpacity = prefs.getFloat("controls_opacity", 0.72f).coerceIn(0.3f, 1f),
            hapticsEnabled = prefs.getBoolean("haptics", true),
            ambientSubtitlesEnabled = prefs.getBoolean("ambient_subtitles", true),
            language = language
        )
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putFloat("master_vol", settings.masterVolume)
            .putFloat("sfx_vol", settings.sfxVolume)
            .putFloat("ambient_vol", settings.ambientVolume)
            .putBoolean("vhs_filter", settings.vhsFilterEnabled)
            .putString("control_mode", settings.controlMode.name)
            .putFloat("controls_opacity", settings.controlsOpacity)
            .putBoolean("haptics", settings.hapticsEnabled)
            .putBoolean("ambient_subtitles", settings.ambientSubtitlesEnabled)
            .putString("app_language", settings.language.name)
            .apply()
    }

    fun hasCheckpoint(): Boolean = prefs.getBoolean("has_checkpoint_v2", false)

    fun saveCheckpoint(cp: SavedCheckpoint) {
        val p = cp.progress
        val pr = cp.prologue
        prefs.edit()
            .putBoolean("has_checkpoint_v2", true)
            .putString("cp_scene", cp.scene.name)
            .putFloat("cp_x", cp.playerX)
            .putFloat("cp_y", cp.playerY)
            .putString("cp_facing", cp.facing.name)
            .putBoolean("cp_flashlight", cp.flashlightOn)
            .putBoolean("cp_checked_connor", p.checkedInConnor)
            .putBoolean("cp_coffee", p.coffeeBrewed)
            .putBoolean("cp_stove", p.stoveLit)
            .putBoolean("cp_map", p.mapChecked)
            .putBoolean("cp_logbook", p.logbookRead)
            .putBoolean("cp_report", p.reportSent)
            .putBoolean("cp_phone", p.phoneChecked)
            .putBoolean("cp_closet", p.closetChecked)
            .putBoolean("cp_lights", p.lightsOn)
            .putBoolean("cp_night", p.nightMood)
            .putBoolean("pr_day_done", pr.dayDriveDone)
            .putBoolean("pr_saw_diner_sign", pr.sawDinerSign)
            .putBoolean("pr_parked_diner", pr.parkedAtDiner)
            .putString("pr_diner_stage", pr.dinerStage.name)
            .putString("pr_chosen_seat", pr.chosenSeatId?.name)
            .putString("pr_food", pr.foodOrdered)
            .putString("pr_drink", pr.drinkOrdered)
            .putBoolean("pr_eaten", pr.foodEaten)
            .putInt("pr_tip", pr.tipPercent ?: -1)
            .putBoolean("pr_bill_paid", pr.billPaid)
            .putBoolean("pr_needs_bath", pr.needsBathroom)
            .putBoolean("pr_peed", pr.peed)
            .putBoolean("pr_flushed", pr.flushed)
            .putBoolean("pr_washed", pr.handsWashed)
            .putBoolean("pr_dried", pr.handsDried)
            .putBoolean("pr_night_done", pr.nightDriveDone)
            .putBoolean("pr_saw_802", pr.saw802Time)
            .putBoolean("pr_parked_ranger", pr.parkedAtRanger)
            .putBoolean("pr_saw_missing", pr.sawMissingBoard)
            .putString("pr_billy_stage", pr.billyStage.name)
            .putBoolean("pr_has_keys", pr.hasTowerKeys)
            .putBoolean("pr_scare_done", pr.chiefScareDone)
            .putBoolean("pr_talked_chief", pr.talkedToChief)
            .putBoolean("pr_has_flash", pr.hasFlashlight)
            .putBoolean("pr_saw_1132", pr.saw1132Time)
            .putBoolean("pr_crossed_bridge", pr.crossedBridge)
            .putBoolean("pr_saw_signal", pr.sawSignalTower)
            .putBoolean("pr_saw_crossroads", pr.sawCrossroadsSign)
            .putBoolean("pr_arrived", pr.arrivedTowerCabin)
            .putString("pr_arrival_stage", pr.towerArrivalStage.name)
            .putBoolean("pr_suitcase_dropped", pr.suitcaseDropped)
            .putBoolean("pr_door_closed", pr.doorClosed)
            .putBoolean("pr_radio_static", pr.radioStaticHeard)
            .putBoolean("pr_rainbow_updated", pr.rainbowUpdated)
            .putBoolean("pr_saw_rules_pw", pr.sawRulesPassword)
            .putBoolean("pr_rainbow_unlocked", pr.rainbowUnlocked)
            .putBoolean("pr_report_submitted", pr.reportFormSubmitted)
            .putBoolean("pr_connor_call", pr.connorCallDone)
            .putString("cp_time", cp.savedAtText)
            .apply()
    }

    fun loadCheckpoint(): SavedCheckpoint? {
        if (!hasCheckpoint()) return null
        val sceneName = prefs.getString("cp_scene", SceneId.PROLOGUE_DRIVE_DAY.name)
        val scene = runCatching { SceneId.valueOf(sceneName ?: SceneId.PROLOGUE_DRIVE_DAY.name) }
            .getOrDefault(SceneId.PROLOGUE_DRIVE_DAY)
        val facingName = prefs.getString("cp_facing", Direction.UP.name)
        val facing = runCatching { Direction.valueOf(facingName ?: Direction.UP.name) }
            .getOrDefault(Direction.UP)
        val progress = CabinProgress(
            checkedInConnor = prefs.getBoolean("cp_checked_connor", false),
            coffeeBrewed = prefs.getBoolean("cp_coffee", false),
            stoveLit = prefs.getBoolean("cp_stove", false),
            mapChecked = prefs.getBoolean("cp_map", false),
            logbookRead = prefs.getBoolean("cp_logbook", false),
            reportSent = prefs.getBoolean("cp_report", false),
            phoneChecked = prefs.getBoolean("cp_phone", false),
            closetChecked = prefs.getBoolean("cp_closet", false),
            lightsOn = prefs.getBoolean("cp_lights", true),
            nightMood = prefs.getBoolean("cp_night", false)
        )
        val tipVal = prefs.getInt("pr_tip", -1)
        val stageName = prefs.getString("pr_diner_stage", DinerStage.ENTER_GREETING.name)
        val dinerStage = runCatching { DinerStage.valueOf(stageName ?: DinerStage.ENTER_GREETING.name) }
            .getOrDefault(DinerStage.ENTER_GREETING)
        val billyName = prefs.getString("pr_billy_stage", BillyStage.NOT_SCARED.name)
        val billyStage = runCatching { BillyStage.valueOf(billyName ?: BillyStage.NOT_SCARED.name) }
            .getOrDefault(BillyStage.NOT_SCARED)
        val seatName = prefs.getString("pr_chosen_seat", null)
        val chosenSeat = seatName?.let { runCatching { InteractableId.valueOf(it) }.getOrNull() }
        val arrivalName = prefs.getString("pr_arrival_stage", TowerArrivalStage.LIGHTS_OFF.name)
        val arrivalStage = runCatching { TowerArrivalStage.valueOf(arrivalName ?: TowerArrivalStage.LIGHTS_OFF.name) }
            .getOrDefault(TowerArrivalStage.LIGHTS_OFF)
        val prologue = PrologueProgress(
            dayDriveDone = prefs.getBoolean("pr_day_done", false),
            sawDinerSign = prefs.getBoolean("pr_saw_diner_sign", false),
            parkedAtDiner = prefs.getBoolean("pr_parked_diner", false),
            dinerStage = dinerStage,
            chosenSeatId = chosenSeat,
            foodOrdered = prefs.getString("pr_food", null),
            drinkOrdered = prefs.getString("pr_drink", null),
            foodEaten = prefs.getBoolean("pr_eaten", false),
            tipPercent = if (tipVal >= 0) tipVal else null,
            billPaid = prefs.getBoolean("pr_bill_paid", false),
            needsBathroom = prefs.getBoolean("pr_needs_bath", false),
            peed = prefs.getBoolean("pr_peed", false),
            flushed = prefs.getBoolean("pr_flushed", false),
            handsWashed = prefs.getBoolean("pr_washed", false),
            handsDried = prefs.getBoolean("pr_dried", false),
            nightDriveDone = prefs.getBoolean("pr_night_done", false),
            saw802Time = prefs.getBoolean("pr_saw_802", false),
            parkedAtRanger = prefs.getBoolean("pr_parked_ranger", false),
            sawMissingBoard = prefs.getBoolean("pr_saw_missing", false),
            billyStage = billyStage,
            hasTowerKeys = prefs.getBoolean("pr_has_keys", false),
            chiefScareDone = prefs.getBoolean("pr_scare_done", false),
            talkedToChief = prefs.getBoolean("pr_talked_chief", false),
            hasFlashlight = prefs.getBoolean("pr_has_flash", false),
            saw1132Time = prefs.getBoolean("pr_saw_1132", false),
            crossedBridge = prefs.getBoolean("pr_crossed_bridge", false),
            sawSignalTower = prefs.getBoolean("pr_saw_signal", false),
            sawCrossroadsSign = prefs.getBoolean("pr_saw_crossroads", false),
            arrivedTowerCabin = prefs.getBoolean("pr_arrived", false),
            towerArrivalStage = arrivalStage,
            suitcaseDropped = prefs.getBoolean("pr_suitcase_dropped", false),
            doorClosed = prefs.getBoolean("pr_door_closed", false),
            radioStaticHeard = prefs.getBoolean("pr_radio_static", false),
            rainbowUpdated = prefs.getBoolean("pr_rainbow_updated", false),
            sawRulesPassword = prefs.getBoolean("pr_saw_rules_pw", false),
            rainbowUnlocked = prefs.getBoolean("pr_rainbow_unlocked", false),
            reportFormSubmitted = prefs.getBoolean("pr_report_submitted", false),
            connorCallDone = prefs.getBoolean("pr_connor_call", false)
        )
        return SavedCheckpoint(
            scene = scene,
            playerX = prefs.getFloat("cp_x", CabinMap.SPAWN_X),
            playerY = prefs.getFloat("cp_y", CabinMap.SPAWN_Y),
            facing = facing,
            flashlightOn = prefs.getBoolean("cp_flashlight", false),
            progress = progress,
            prologue = prologue,
            savedAtText = prefs.getString("cp_time", "13:15") ?: "13:15"
        )
    }
}
