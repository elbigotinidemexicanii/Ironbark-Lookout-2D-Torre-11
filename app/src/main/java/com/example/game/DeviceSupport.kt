package com.example.game

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.view.InputDevice

/**
 * Hardware/platform detection helpers for Android TV / TV Box and external gamepads/keyboards.
 */
object DeviceSupport {
    fun isTelevision(context: Context): Boolean {
        val uiMode = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        if (uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION) return true
        val pm = context.packageManager
        return pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
            @Suppress("DEPRECATION") pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
    }

    fun hasGamepadConnected(): Boolean {
        return runCatching {
            val ids = InputDevice.getDeviceIds()
            ids.any { id ->
                val dev = InputDevice.getDevice(id) ?: return@any false
                if (dev.isVirtual) return@any false
                val src = dev.sources
                val isGamepad = (src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                val isJoystick = (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                isGamepad || isJoystick
            }
        }.getOrDefault(false)
    }

    fun hasPhysicalKeyboardConnected(): Boolean {
        return runCatching {
            val ids = InputDevice.getDeviceIds()
            ids.any { id ->
                val dev = InputDevice.getDevice(id) ?: return@any false
                !dev.isVirtual &&
                    dev.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC &&
                    (dev.sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD
            }
        }.getOrDefault(false)
    }

    fun resolveAudioProfile(configured: AudioProfile, context: Context): AudioProfile {
        return if (configured != AudioProfile.AUTO) {
            configured
        } else if (isTelevision(context)) {
            AudioProfile.TV
        } else {
            AudioProfile.PHONE
        }
    }
}
