package com.example.game

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor

/**
 * Generates crisp 32x32 pixel-art character portraits for the RPG Maker style dialogue box.
 */
object PixelPortraits {
    private const val SIZE = 32
    private val cache = mutableMapOf<String, Bitmap>()

    fun getPortrait(speaker: Speaker, mood: PortraitMood): Bitmap? {
        if (speaker == Speaker.NARRATOR) return null
        val key = "${speaker.name}_${mood.name}"
        return cache.getOrPut(key) {
            when (speaker) {
                Speaker.JACK -> buildJackPortrait(mood)
                Speaker.CONNOR -> buildConnorPortrait(mood)
                Speaker.NARRATOR -> buildJackPortrait(mood)
            }
        }
    }

    private fun buildJackPortrait(mood: PortraitMood): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun p(x: Int, y: Int, color: Int) {
            if (x in 0 until SIZE && y in 0 until SIZE) bmp.setPixel(x, y, color)
        }
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) {
            for (dy in 0 until h) for (dx in 0 until w) p(x + dx, y + dy, color)
        }

        // Warm slate backdrop
        rect(0, 0, SIZE, SIZE, 0xFF182230.toInt())
        rect(0, 22, SIZE, 10, 0xFF111822.toInt())
        // Subtle warm rim glow behind Jack
        rect(4, 3, 24, 18, 0xFF222E3D.toInt())

        // Shoulders & ranger olive jacket
        val shirt = 0xFF4F6445.toInt()
        val shirtDark = 0xFF364730.toInt()
        val collar = 0xFF6B805E.toInt()
        rect(5, 22, 22, 10, shirt)
        rect(5, 26, 22, 6, shirtDark)
        rect(12, 21, 8, 4, 0xFFCFA07A.toInt()) // neck
        rect(10, 22, 3, 5, collar)
        rect(19, 22, 3, 5, collar)
        rect(20, 27, 4, 3, 0xFFE6B655.toInt()) // tiny badge

        // Face
        val skin = 0xFFE2B48E.toInt()
        val skinShade = 0xFFC6936D.toInt()
        rect(9, 8, 14, 13, skin)
        rect(9, 17, 14, 4, skinShade)
        rect(11, 20, 10, 2, skinShade)
        // Ears
        rect(8, 12, 1, 4, skinShade)
        rect(23, 12, 1, 4, skinShade)

        // Chestnut hair (slightly messy indie hero look)
        val hair = 0xFF4A2E1E.toInt()
        val hairHi = 0xFF6B452F.toInt()
        rect(8, 5, 16, 4, hair)
        rect(7, 7, 3, 7, hair)
        rect(22, 7, 3, 6, hair)
        rect(10, 4, 12, 2, hairHi)
        rect(10, 8, 4, 2, hair)
        rect(16, 8, 3, 1, hair)

        // Eyes & expression
        val eye = 0xFF14181F.toInt()
        rect(12, 13, 2, 2, eye)
        rect(18, 13, 2, 2, eye)
        rect(12, 13, 1, 1, 0xFFEAF2FA.toInt())
        rect(18, 13, 1, 1, 0xFFEAF2FA.toInt())

        if (mood == PortraitMood.CONCERNED) {
            // Furrowed brows
            rect(11, 11, 3, 1, hair)
            rect(18, 11, 3, 1, hair)
            rect(13, 12, 1, 1, hair)
            rect(18, 12, 1, 1, hair)
            // Tight mouth
            rect(14, 18, 4, 1, 0xFF7D4E3B.toInt())
        } else {
            rect(11, 11, 3, 1, hair)
            rect(18, 11, 3, 1, hair)
            // Calm slight line mouth
            rect(14, 18, 4, 1, 0xFF8C5A44.toInt())
            rect(17, 17, 1, 1, 0xFF8C5A44.toInt())
        }

        // Subtle pixel border highlight
        rect(0, 0, SIZE, 1, 0xFF3E4D5F.toInt())
        rect(0, SIZE - 1, SIZE, 1, 0xFF3E4D5F.toInt())
        return bmp
    }

    private fun buildConnorPortrait(mood: PortraitMood): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun p(x: Int, y: Int, color: Int) {
            if (x in 0 until SIZE && y in 0 until SIZE) bmp.setPixel(x, y, color)
        }
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) {
            for (dy in 0 until h) for (dx in 0 until w) p(x + dx, y + dy, color)
        }

        // CRT radio teal backdrop
        val isStatic = mood == PortraitMood.RADIO_STATIC
        rect(0, 0, SIZE, SIZE, if (isStatic) 0xFF102026.toInt() else 0xFF12262A.toInt())
        rect(3, 3, 26, 26, 0xFF18343A.toInt())

        // Jacket
        rect(5, 22, 22, 10, 0xFF394E4A.toInt())
        rect(5, 26, 22, 6, 0xFF283836.toInt())
        rect(12, 21, 8, 3, 0xFFBA8D6D.toInt())

        // Face + beard
        val skin = 0xFFD4A481.toInt()
        rect(9, 9, 14, 12, skin)
        rect(9, 16, 14, 6, 0xFF3E2D24.toInt()) // friendly beard
        rect(11, 18, 10, 2, 0xFF523C30.toInt())

        // Ranger cap
        rect(7, 5, 18, 5, 0xFF2C3E35.toInt())
        rect(6, 9, 20, 2, 0xFF1D2923.toInt())
        rect(14, 6, 4, 2, 0xFFD4A349.toInt()) // cap emblem

        // Eyes
        rect(12, 13, 2, 2, 0xFF10171A.toInt())
        rect(18, 13, 2, 2, 0xFF10171A.toInt())

        // Radio headset + mic boom
        rect(7, 11, 2, 6, 0xFF1E262B.toInt())
        rect(23, 11, 2, 6, 0xFF1E262B.toInt())
        rect(7, 16, 7, 1, 0xFF6B7E85.toInt())
        rect(13, 17, 2, 1, 0xFF7FD1C8.toInt())

        // Mouth inside beard
        if (isStatic) {
            rect(14, 17, 4, 1, 0xFF1A1412.toInt())
        } else {
            rect(13, 17, 5, 1, 0xFFE6C8B0.toInt())
        }

        // Radio scanlines tint
        for (y in 0 until SIZE step 2) {
            val alpha = if (isStatic && (y % 4 == 0)) 95 else 42
            for (x in 0 until SIZE) {
                val c = bmp.getPixel(x, y)
                val r = ((AndroidColor.red(c) * (255 - alpha) + 115 * alpha) / 255).coerceIn(0, 255)
                val g = ((AndroidColor.green(c) * (255 - alpha) + 215 * alpha) / 255).coerceIn(0, 255)
                val b = ((AndroidColor.blue(c) * (255 - alpha) + 205 * alpha) / 255).coerceIn(0, 255)
                bmp.setPixel(x, y, AndroidColor.argb(255, r, g, b))
            }
        }
        return bmp
    }
}
