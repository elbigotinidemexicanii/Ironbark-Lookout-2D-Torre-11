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
        val aspectName = prefs.getString("aspect_ratio_mode", AspectRatioMode.RATIO_16_9.name)
        val aspectMode = runCatching { AspectRatioMode.valueOf(aspectName ?: AspectRatioMode.RATIO_16_9.name) }
            .getOrDefault(AspectRatioMode.RATIO_16_9)
        val audioName = prefs.getString("audio_profile", AudioProfile.AUTO.name)
        val audioProfile = runCatching { AudioProfile.valueOf(audioName ?: AudioProfile.AUTO.name) }
            .getOrDefault(AudioProfile.AUTO)
        val shaderName = prefs.getString("shader_quality", ShaderQuality.SUBTLE.name)
        val shaderQuality = runCatching { ShaderQuality.valueOf(shaderName ?: ShaderQuality.SUBTLE.name) }
            .getOrDefault(ShaderQuality.SUBTLE)
        return GameSettings(
            masterVolume = prefs.getFloat("master_vol", 0.8f).coerceIn(0f, 1f),
            sfxVolume = prefs.getFloat("sfx_vol", 0.85f).coerceIn(0f, 1f),
            ambientVolume = prefs.getFloat("ambient_vol", 0.65f).coerceIn(0f, 1f),
            vhsFilterEnabled = prefs.getBoolean("vhs_filter", true),
            controlMode = controlMode,
            controlsOpacity = prefs.getFloat("controls_opacity", 0.72f).coerceIn(0.3f, 1f),
            hapticsEnabled = prefs.getBoolean("haptics", true),
            ambientSubtitlesEnabled = prefs.getBoolean("ambient_subtitles", true),
            storyHelpEnabled = prefs.getBoolean("story_help_enabled", false),
            language = language,
            aspectRatioMode = aspectMode,
            audioProfile = audioProfile,
            shaderQuality = shaderQuality,
            showTouchControls = prefs.getBoolean("show_touch_controls", true)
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
            .putBoolean("story_help_enabled", settings.storyHelpEnabled)
            .putString("app_language", settings.language.name)
            .putString("aspect_ratio_mode", settings.aspectRatioMode.name)
            .putString("audio_profile", settings.audioProfile.name)
            .putString("shader_quality", settings.shaderQuality.name)
            .putBoolean("show_touch_controls", settings.showTouchControls)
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
            .putString("pr_ns_stage", pr.nightShiftStage.name)
            .putBoolean("pr_has_firewood", pr.hasFirewood)
            .putBoolean("pr_wood_placed", pr.woodPlaced)
            .putBoolean("pr_has_gas", pr.hasGasCan)
            .putBoolean("pr_gas_poured", pr.gasPoured)
            .putBoolean("pr_has_matches", pr.hasMatches)
            .putBoolean("pr_stove_door_closed", pr.stoveDoorClosed)
            .putBoolean("pr_has_compass", pr.hasCompass)
            .putBoolean("pr_has_binoculars", pr.hasBinoculars)
            .putBoolean("pr_has_wind_meter", pr.hasWindMeter)
            .putBoolean("pr_wind_checked", pr.windChecked)
            .putBoolean("pr_temp_checked", pr.tempChecked)
            .putBoolean("pr_sky_checked", pr.skyChecked)
            .putString("pr_sub_temp", pr.submittedTemp)
            .putString("pr_sub_wind", pr.submittedWind)
            .putString("pr_sub_weather", pr.submittedWeather)
            .putString("pr_sub_hikers", pr.submittedHikers)
            .putString("pr_sub_reporter", pr.submittedReporter)
            .putBoolean("pr_goodnight_done", pr.goodnightDone)
            .putBoolean("pr_asleep_326", pr.asleep326)
            .putBoolean("pr_wake_radio", pr.wakeRadioChecked)
            .putBoolean("pr_wake_peed", pr.wakePeedBalcony)
            .putBoolean("pr_wake_shadows", pr.wakeSawShadows)
            .putBoolean("pr_is_day2", pr.isDay2)
            .putInt("pr_coffee_sips", pr.coffeeSips)
            .putBoolean("pr_day2_photo", pr.day2PhotoTaken)
            .putBoolean("pr_day2_mug", pr.day2MugPlaced)
            .putBoolean("pr_day2_connor_alert", pr.day2ConnorAlerted)
            .putBoolean("pr_day2_connor_done", pr.day2ConnorDone)
            .putBoolean("pr_day2_smoke", pr.day2SmokeSpotted)
            .putBoolean("pr_gc_connor", pr.gcConnorDone)
            .putBoolean("pr_has_bear_spray", pr.hasBearSpray)
            .putBoolean("pr_saw_bear_sign", pr.sawBearSign)
            .putBoolean("pr_saw_837", pr.saw837Card)
            .putBoolean("pr_saw_no_camp", pr.sawNoCampingSign)
            .putBoolean("pr_kayla_done", pr.kaylaChatDone)
            .putBoolean("pr_closed_path", pr.closedPathChecked)
            .putBoolean("pr_has_pot", pr.hasCampPot)
            .putBoolean("pr_pot_filled", pr.campPotFilled)
            .putBoolean("pr_fire_out", pr.campFireExtinguished)
            .putBoolean("pr_end_907", pr.ending907Reached)
            .putBoolean("pr_after_907_return", pr.after907Return)
            .putBoolean("pr_final_debrief_done", pr.finalDebriefDone)
            .putBoolean("pr_n2_has_wood", pr.n2HasFirewood)
            .putBoolean("pr_n2_shed_shadow", pr.n2SawShedShadow)
            .putBoolean("pr_n2_wood_placed", pr.n2WoodPlaced)
            .putBoolean("pr_n2_stove_lit", pr.n2StoveLit)
            .putBoolean("pr_n2_kayla_unread", pr.n2KaylaUnread)
            .putBoolean("pr_n2_wind_checked", pr.n2WindChecked)
            .putBoolean("pr_n2_temp_checked", pr.n2TempChecked)
            .putBoolean("pr_n2_report_sub", pr.n2ReportSubmitted)
            .putString("pr_n2_sub_temp", pr.n2SubmittedTemp)
            .putString("pr_n2_sub_wind", pr.n2SubmittedWind)
            .putString("pr_n2_sub_weather", pr.n2SubmittedWeather)
            .putString("pr_n2_sub_hikers", pr.n2SubmittedHikers)
            .putString("pr_n2_sub_reporter", pr.n2SubmittedReporter)
            .putBoolean("pr_n2_cass_prepped", pr.n2CasserolePrepped)
            .putBoolean("pr_n2_cass_oven", pr.n2CasseroleInOven)
            .putBoolean("pr_n2_watched_train", pr.n2WatchedTraining)
            .putBoolean("pr_n2_open_flash", pr.n2OpenedFlashDrive)
            .putBoolean("pr_n2_connor_gn", pr.n2ConnorGoodnightDone)
            .putBoolean("pr_n2_cass_baked", pr.n2CasseroleBaked)
            .putBoolean("pr_n2_cass_eaten", pr.n2CasseroleEaten)
            .putBoolean("pr_n2_end_227", pr.n2Ending227Reached)
            .putBoolean("pr_n3_horned", pr.n3SawHornedShadow)
            .putBoolean("pr_n3_skull", pr.n3SawSkullAtDoor)
            .putBoolean("pr_n3_connor", pr.n3ConnorCallDone)
            .putBoolean("pr_n3_end_834", pr.n3Ending834Reached)
            .putBoolean("pr_n3_bino_clean", pr.n3BinocularsCleaned)
            .putBoolean("pr_n3_flare", pr.n3SawFlare)
            .putBoolean("pr_n3_door_hiker", pr.n3DoorClosedForHiker)
            .putBoolean("pr_n3_map_hiker", pr.n3MapCheckedForHiker)
            .putBoolean("pr_n3_dir_hiker", pr.n3HikerDirectionChosen)
            .putBoolean("pr_n3_hiker_end", pr.n3HikerEndingReached)
            .putBoolean("pr_n3_billy", pr.n3BillyVisited)
            .putBoolean("pr_n3_box", pr.n3SupplyBoxPlaced)
            .putBoolean("pr_n3_wind_chk", pr.n3WindChecked)
            .putBoolean("pr_n3_temp_chk", pr.n3TempChecked)
            .putBoolean("pr_n3_rep_sub", pr.n3ReportSubmitted)
            .putString("pr_n3_sub_temp", pr.n3SubmittedTemp)
            .putString("pr_n3_sub_wind", pr.n3SubmittedWind)
            .putString("pr_n3_sub_weather", pr.n3SubmittedWeather)
            .putString("pr_n3_sub_hikers", pr.n3SubmittedHikers)
            .putString("pr_n3_sub_reporter", pr.n3SubmittedReporter)
            .putBoolean("pr_n3_las_taken", pr.n3LasagnaTaken)
            .putBoolean("pr_n3_las_micro", pr.n3LasagnaInMicrowave)
            .putBoolean("pr_n3_plague", pr.n3PlayedPlague)
            .putBoolean("pr_n3_las_ready", pr.n3LasagnaReady)
            .putBoolean("pr_n3_las_eaten", pr.n3LasagnaEaten)
            .putBoolean("pr_n3_dish_sink", pr.n3DishInSink)
            .putBoolean("pr_n3_silas_wood", pr.n3SilasHasWood)
            .putBoolean("pr_n3_silas_done", pr.n3SilasEncounterDone)
            .putBoolean("pr_n3_silas_placed", pr.n3SilasWoodPlaced)
            .putBoolean("pr_n3_silas_radio_done", pr.n3SilasRadioDone)
            .putBoolean("pr_n5_connor_upd", pr.n5ConnorUpdateDone)
            .putBoolean("pr_n5_console_upd", pr.n5ConsoleUpdated)
            .putBoolean("pr_n5_outage", pr.n5PowerOutageActive)
            .putBoolean("pr_n5_power_ok", pr.n5PowerRestored)
            .putBoolean("pr_n5_outhouse", pr.n5OuthousePeed)
            .putBoolean("pr_n5_week_later", pr.n5OneWeekLaterReached)
            .putBoolean("pr_fin_connor_done", pr.finConnorRadioDone)
            .putBoolean("pr_fin_door_done", pr.finDoorFarewellDone)
            .putBoolean("pr_fin_ritual_zoom", pr.finRitualZoomed)
            .putBoolean("pr_fin_photo_taken", pr.finPhotoTaken)
            .putBoolean("pr_fin_bed_done", pr.finHidUnderBedDone)
            .putBoolean("pr_fin_outhouse_done", pr.finHidOuthouseDone)
            .putBoolean("pr_fin_completed", pr.finGameCompleted)
            .putString("cp_time", cp.savedAtText)
            .apply()
    }

    fun saveItemState(equippedItemId: String?, droppedItems: List<DroppedItem>) {
        val encoded = droppedItems.joinToString("|") {
            "${it.itemId};${it.name.replace(';', ' ').replace('|', ' ')};${it.scene.name};${it.x};${it.y}"
        }
        prefs.edit()
            .putString("inv_equipped", equippedItemId)
            .putString("inv_dropped", encoded)
            .apply()
    }

    fun loadEquippedItemId(): String? = prefs.getString("inv_equipped", null)

    fun loadDroppedItems(): List<DroppedItem> {
        val raw = prefs.getString("inv_dropped", "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split("|").mapNotNull { entry ->
            val parts = entry.split(";")
            if (parts.size != 5) return@mapNotNull null
            val scene = runCatching { SceneId.valueOf(parts[2]) }.getOrNull() ?: return@mapNotNull null
            val x = parts[3].toFloatOrNull() ?: return@mapNotNull null
            val y = parts[4].toFloatOrNull() ?: return@mapNotNull null
            DroppedItem(parts[0], parts[1], scene, x, y)
        }
    }

    fun saveHoldingFirewood(holding: Boolean) {
        prefs.edit().putBoolean("pr_holding_wood", holding).apply()
    }

    fun loadHoldingFirewood(legacyDefault: Boolean): Boolean {
        return if (prefs.contains("pr_holding_wood")) {
            prefs.getBoolean("pr_holding_wood", false)
        } else {
            legacyDefault
        }
    }

    fun clearItemState() {
        prefs.edit().remove("inv_equipped").remove("inv_dropped").remove("pr_holding_wood").apply()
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
        val nsName = prefs.getString("pr_ns_stage", NightShiftStage.NONE.name)
        val nsStage = runCatching { NightShiftStage.valueOf(nsName ?: NightShiftStage.NONE.name) }
            .getOrDefault(NightShiftStage.NONE)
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
            connorCallDone = prefs.getBoolean("pr_connor_call", false),
            nightShiftStage = nsStage,
            hasFirewood = prefs.getBoolean("pr_has_firewood", false),
            woodPlaced = prefs.getBoolean("pr_wood_placed", false),
            hasGasCan = prefs.getBoolean("pr_has_gas", false),
            gasPoured = prefs.getBoolean("pr_gas_poured", false),
            hasMatches = prefs.getBoolean("pr_has_matches", false),
            stoveDoorClosed = prefs.getBoolean("pr_stove_door_closed", false),
            hasCompass = prefs.getBoolean("pr_has_compass", false),
            hasBinoculars = prefs.getBoolean("pr_has_binoculars", false),
            hasWindMeter = prefs.getBoolean("pr_has_wind_meter", false),
            windChecked = prefs.getBoolean("pr_wind_checked", false),
            tempChecked = prefs.getBoolean("pr_temp_checked", false),
            skyChecked = prefs.getBoolean("pr_sky_checked", false),
            submittedTemp = prefs.getString("pr_sub_temp", "46.5") ?: "46.5",
            submittedWind = prefs.getString("pr_sub_wind", "20") ?: "20",
            submittedWeather = prefs.getString("pr_sub_weather", "Clear") ?: "Clear",
            submittedHikers = prefs.getString("pr_sub_hikers", "0") ?: "0",
            submittedReporter = prefs.getString("pr_sub_reporter", "Jack") ?: "Jack",
            goodnightDone = prefs.getBoolean("pr_goodnight_done", false),
            asleep326 = prefs.getBoolean("pr_asleep_326", false),
            wakeRadioChecked = prefs.getBoolean("pr_wake_radio", false),
            wakePeedBalcony = prefs.getBoolean("pr_wake_peed", false),
            wakeSawShadows = prefs.getBoolean("pr_wake_shadows", false),
            isDay2 = prefs.getBoolean("pr_is_day2", false),
            coffeeSips = prefs.getInt("pr_coffee_sips", 0),
            day2PhotoTaken = prefs.getBoolean("pr_day2_photo", false),
            day2MugPlaced = prefs.getBoolean("pr_day2_mug", false),
            day2ConnorAlerted = prefs.getBoolean("pr_day2_connor_alert", false),
            day2ConnorDone = prefs.getBoolean("pr_day2_connor_done", false),
            day2SmokeSpotted = prefs.getBoolean("pr_day2_smoke", false),
            gcConnorDone = prefs.getBoolean("pr_gc_connor", false),
            hasBearSpray = prefs.getBoolean("pr_has_bear_spray", false),
            sawBearSign = prefs.getBoolean("pr_saw_bear_sign", false),
            saw837Card = prefs.getBoolean("pr_saw_837", false),
            sawNoCampingSign = prefs.getBoolean("pr_saw_no_camp", false),
            kaylaChatDone = prefs.getBoolean("pr_kayla_done", false),
            closedPathChecked = prefs.getBoolean("pr_closed_path", false),
            hasCampPot = prefs.getBoolean("pr_has_pot", false),
            campPotFilled = prefs.getBoolean("pr_pot_filled", false),
            campFireExtinguished = prefs.getBoolean("pr_fire_out", false),
            ending907Reached = prefs.getBoolean("pr_end_907", false),
            after907Return = prefs.getBoolean("pr_after_907_return", false),
            finalDebriefDone = prefs.getBoolean("pr_final_debrief_done", false),
            n2HasFirewood = prefs.getBoolean("pr_n2_has_wood", false),
            n2SawShedShadow = prefs.getBoolean("pr_n2_shed_shadow", false),
            n2WoodPlaced = prefs.getBoolean("pr_n2_wood_placed", false),
            n2StoveLit = prefs.getBoolean("pr_n2_stove_lit", false),
            n2KaylaUnread = prefs.getBoolean("pr_n2_kayla_unread", false),
            n2WindChecked = prefs.getBoolean("pr_n2_wind_checked", false),
            n2TempChecked = prefs.getBoolean("pr_n2_temp_checked", false),
            n2ReportSubmitted = prefs.getBoolean("pr_n2_report_sub", false),
            n2SubmittedTemp = prefs.getString("pr_n2_sub_temp", "46.5") ?: "46.5",
            n2SubmittedWind = prefs.getString("pr_n2_sub_wind", "19") ?: "19",
            n2SubmittedWeather = prefs.getString("pr_n2_sub_weather", "Cloud") ?: "Cloud",
            n2SubmittedHikers = prefs.getString("pr_n2_sub_hikers", "1") ?: "1",
            n2SubmittedReporter = prefs.getString("pr_n2_sub_reporter", "Jack") ?: "Jack",
            n2CasserolePrepped = prefs.getBoolean("pr_n2_cass_prepped", false),
            n2CasseroleInOven = prefs.getBoolean("pr_n2_cass_oven", false),
            n2WatchedTraining = prefs.getBoolean("pr_n2_watched_train", false),
            n2OpenedFlashDrive = prefs.getBoolean("pr_n2_open_flash", false),
            n2ConnorGoodnightDone = prefs.getBoolean("pr_n2_connor_gn", false),
            n2CasseroleBaked = prefs.getBoolean("pr_n2_cass_baked", false),
            n2CasseroleEaten = prefs.getBoolean("pr_n2_cass_eaten", false),
            n2Ending227Reached = prefs.getBoolean("pr_n2_end_227", false),
            n3SawHornedShadow = prefs.getBoolean("pr_n3_horned", false),
            n3SawSkullAtDoor = prefs.getBoolean("pr_n3_skull", false),
            n3ConnorCallDone = prefs.getBoolean("pr_n3_connor", false),
            n3Ending834Reached = prefs.getBoolean("pr_n3_end_834", false),
            n3BinocularsCleaned = prefs.getBoolean("pr_n3_bino_clean", false),
            n3SawFlare = prefs.getBoolean("pr_n3_flare", false),
            n3DoorClosedForHiker = prefs.getBoolean("pr_n3_door_hiker", false),
            n3MapCheckedForHiker = prefs.getBoolean("pr_n3_map_hiker", false),
            n3HikerDirectionChosen = prefs.getBoolean("pr_n3_dir_hiker", false),
            n3HikerEndingReached = prefs.getBoolean("pr_n3_hiker_end", false),
            n3BillyVisited = prefs.getBoolean("pr_n3_billy", false),
            n3SupplyBoxPlaced = prefs.getBoolean("pr_n3_box", false),
            n3WindChecked = prefs.getBoolean("pr_n3_wind_chk", false),
            n3TempChecked = prefs.getBoolean("pr_n3_temp_chk", false),
            n3ReportSubmitted = prefs.getBoolean("pr_n3_rep_sub", false),
            n3SubmittedTemp = prefs.getString("pr_n3_sub_temp", "58") ?: "58",
            n3SubmittedWind = prefs.getString("pr_n3_sub_wind", "23") ?: "23",
            n3SubmittedWeather = prefs.getString("pr_n3_sub_weather", "Cloud") ?: "Cloud",
            n3SubmittedHikers = prefs.getString("pr_n3_sub_hikers", "1") ?: "1",
            n3SubmittedReporter = prefs.getString("pr_n3_sub_reporter", "Jack") ?: "Jack",
            n3LasagnaTaken = prefs.getBoolean("pr_n3_las_taken", false),
            n3LasagnaInMicrowave = prefs.getBoolean("pr_n3_las_micro", false),
            n3PlayedPlague = prefs.getBoolean("pr_n3_plague", false),
            n3LasagnaReady = prefs.getBoolean("pr_n3_las_ready", false),
            n3LasagnaEaten = prefs.getBoolean("pr_n3_las_eaten", false),
            n3DishInSink = prefs.getBoolean("pr_n3_dish_sink", false),
            n3SilasHasWood = prefs.getBoolean("pr_n3_silas_wood", false),
            n3SilasEncounterDone = prefs.getBoolean("pr_n3_silas_done", false),
            n3SilasWoodPlaced = prefs.getBoolean("pr_n3_silas_placed", false),
            n3SilasRadioDone = prefs.getBoolean("pr_n3_silas_radio_done", false),
            n5ConnorUpdateDone = prefs.getBoolean("pr_n5_connor_upd", false),
            n5ConsoleUpdated = prefs.getBoolean("pr_n5_console_upd", false),
            n5PowerOutageActive = prefs.getBoolean("pr_n5_outage", false),
            n5PowerRestored = prefs.getBoolean("pr_n5_power_ok", false),
            n5OuthousePeed = prefs.getBoolean("pr_n5_outhouse", false),
            n5OneWeekLaterReached = prefs.getBoolean("pr_n5_week_later", false),
            finConnorRadioDone = prefs.getBoolean("pr_fin_connor_done", false),
            finDoorFarewellDone = prefs.getBoolean("pr_fin_door_done", false),
            finRitualZoomed = prefs.getBoolean("pr_fin_ritual_zoom", false),
            finPhotoTaken = prefs.getBoolean("pr_fin_photo_taken", false),
            finHidUnderBedDone = prefs.getBoolean("pr_fin_bed_done", false),
            finHidOuthouseDone = prefs.getBoolean("pr_fin_outhouse_done", false),
            finGameCompleted = prefs.getBoolean("pr_fin_completed", false)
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
