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
        return GameSettings(
            masterVolume = prefs.getFloat("master_vol", 0.8f).coerceIn(0f, 1f),
            sfxVolume = prefs.getFloat("sfx_vol", 0.85f).coerceIn(0f, 1f),
            ambientVolume = prefs.getFloat("ambient_vol", 0.65f).coerceIn(0f, 1f),
            vhsFilterEnabled = prefs.getBoolean("vhs_filter", true),
            controlMode = controlMode,
            controlsOpacity = prefs.getFloat("controls_opacity", 0.72f).coerceIn(0.3f, 1f),
            hapticsEnabled = prefs.getBoolean("haptics", true),
            ambientSubtitlesEnabled = prefs.getBoolean("ambient_subtitles", true)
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
            .apply()
    }

    fun hasCheckpoint(): Boolean = prefs.getBoolean("has_checkpoint", false)

    fun saveCheckpoint(cp: SavedCheckpoint) {
        val p = cp.progress
        prefs.edit()
            .putBoolean("has_checkpoint", true)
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
            .putString("cp_time", cp.savedAtText)
            .apply()
    }

    fun loadCheckpoint(): SavedCheckpoint? {
        if (!hasCheckpoint()) return null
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
        return SavedCheckpoint(
            playerX = prefs.getFloat("cp_x", CabinMap.SPAWN_X),
            playerY = prefs.getFloat("cp_y", CabinMap.SPAWN_Y),
            facing = facing,
            flashlightOn = prefs.getBoolean("cp_flashlight", false),
            progress = progress,
            savedAtText = prefs.getString("cp_time", "18:45") ?: "18:45"
        )
    }
}
