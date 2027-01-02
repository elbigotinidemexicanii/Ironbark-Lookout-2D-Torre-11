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
                Speaker.MOM -> buildMomPortrait()
                Speaker.WAITRESS -> buildWaitressPortrait()
                Speaker.CHIEF -> buildChiefPortrait(mood)
                Speaker.MITCH -> buildMitchPortrait()
                Speaker.KAYLA -> buildKaylaPortrait()
                Speaker.SILAS -> buildSilasPortrait(mood)
                Speaker.NARRATOR -> buildJackPortrait(mood)
            }
        }
    }

    private fun buildJackPortrait(mood: PortraitMood): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        rect(0, 0, SIZE, SIZE, 0xFF182230.toInt())
        rect(0, 22, SIZE, 10, 0xFF111822.toInt())
        rect(4, 3, 24, 18, 0xFF222E3D.toInt())

        rect(5, 22, 22, 10, 0xFF4F6445.toInt())
        rect(5, 26, 22, 6, 0xFF364730.toInt())
        rect(12, 21, 8, 4, 0xFFCFA07A.toInt())
        rect(10, 22, 3, 5, 0xFF6B805E.toInt())
        rect(19, 22, 3, 5, 0xFF6B805E.toInt())
        rect(20, 27, 4, 3, 0xFFE6B655.toInt())

        rect(9, 8, 14, 13, 0xFFE2B48E.toInt())
        rect(9, 17, 14, 4, 0xFFC6936D.toInt())
        rect(11, 20, 10, 2, 0xFFC6936D.toInt())
        rect(8, 12, 1, 4, 0xFFC6936D.toInt())
        rect(23, 12, 1, 4, 0xFFC6936D.toInt())

        val hair = 0xFF4A2E1E.toInt()
        rect(8, 5, 16, 4, hair)
        rect(7, 7, 3, 7, hair)
        rect(22, 7, 3, 6, hair)
        rect(10, 4, 12, 2, 0xFF6B452F.toInt())
        rect(10, 8, 4, 2, hair)
        rect(16, 8, 3, 1, hair)

        rect(12, 13, 2, 2, 0xFF14181F.toInt())
        rect(18, 13, 2, 2, 0xFF14181F.toInt())
        rect(12, 13, 1, 1, 0xFFEAF2FA.toInt())
        rect(18, 13, 1, 1, 0xFFEAF2FA.toInt())

        rect(11, 11, 3, 1, hair)
        rect(18, 11, 3, 1, hair)
        if (mood == PortraitMood.CONCERNED) {
            rect(13, 12, 1, 1, hair)
            rect(18, 12, 1, 1, hair)
            rect(14, 18, 4, 1, 0xFF7D4E3B.toInt())
        } else {
            rect(14, 18, 4, 1, 0xFF8C5A44.toInt())
            rect(17, 17, 1, 1, 0xFF8C5A44.toInt())
        }

        border(bmp, 0xFF3E4D5F.toInt())
        return bmp
    }

    private fun buildConnorPortrait(mood: PortraitMood): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        val isStatic = mood == PortraitMood.RADIO_STATIC
        rect(0, 0, SIZE, SIZE, if (isStatic) 0xFF102026.toInt() else 0xFF12262A.toInt())
        rect(3, 3, 26, 26, 0xFF18343A.toInt())

        rect(5, 22, 22, 10, 0xFF394E4A.toInt())
        rect(5, 26, 22, 6, 0xFF283836.toInt())
        rect(12, 21, 8, 3, 0xFFBA8D6D.toInt())

        rect(9, 9, 14, 12, 0xFFD4A481.toInt())
        rect(9, 16, 14, 6, 0xFF3E2D24.toInt())
        rect(11, 18, 10, 2, 0xFF523C30.toInt())

        rect(7, 5, 18, 5, 0xFF2C3E35.toInt())
        rect(6, 9, 20, 2, 0xFF1D2923.toInt())
        rect(14, 6, 4, 2, 0xFFD4A349.toInt())

        rect(12, 13, 2, 2, 0xFF10171A.toInt())
        rect(18, 13, 2, 2, 0xFF10171A.toInt())

        rect(7, 11, 2, 6, 0xFF1E262B.toInt())
        rect(23, 11, 2, 6, 0xFF1E262B.toInt())
        rect(7, 16, 7, 1, 0xFF6B7E85.toInt())
        rect(13, 17, 2, 1, 0xFF7FD1C8.toInt())

        rect(14, 17, 4, 1, if (isStatic) 0xFF1A1412.toInt() else 0xFFE6C8B0.toInt())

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

    private fun buildMomPortrait(): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        rect(0, 0, SIZE, SIZE, 0xFF28202B.toInt())
        rect(3, 3, 26, 26, 0xFF3A2C3E.toInt())
        // Warm sweater
        rect(5, 22, 22, 10, 0xFF8C4E52.toInt())
        rect(11, 21, 10, 4, 0xFFD9B296.toInt())
        // Hair behind shoulders
        rect(7, 6, 18, 17, 0xFF5C3E2E.toInt())
        // Face
        rect(10, 9, 12, 12, 0xFFE7BD9A.toInt())
        rect(10, 6, 12, 4, 0xFF6F4D3A.toInt())
        rect(9, 8, 3, 6, 0xFF6F4D3A.toInt())
        // Warm eyes & smile
        rect(12, 13, 2, 2, 0xFF1F1A1B.toInt())
        rect(18, 13, 2, 2, 0xFF1F1A1B.toInt())
        rect(14, 18, 4, 1, 0xFFA35B52.toInt())
        rect(13, 17, 1, 1, 0xFFA35B52.toInt())
        rect(18, 17, 1, 1, 0xFFA35B52.toInt())
        border(bmp, 0xFF9C7685.toInt())
        return bmp
    }

    private fun buildWaitressPortrait(): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        rect(0, 0, SIZE, SIZE, 0xFF2B221B.toInt())
        rect(3, 3, 26, 26, 0xFF423326.toInt())
        // Retro diner teal apron uniform
        rect(5, 22, 22, 10, 0xFF3E7A78.toInt())
        rect(9, 22, 14, 10, 0xFFF0E6D2.toInt())
        rect(12, 21, 8, 3, 0xFFD9AE8B.toInt())
        // Hair bun
        rect(19, 4, 6, 5, 0xFF6E3A24.toInt())
        rect(8, 6, 16, 10, 0xFF7E442B.toInt())
        // Face
        rect(9, 9, 14, 12, 0xFFEBC19C.toInt())
        rect(9, 7, 6, 3, 0xFF7E442B.toInt())
        rect(12, 13, 2, 2, 0xFF1C1714.toInt())
        rect(18, 13, 2, 2, 0xFF1C1714.toInt())
        rect(13, 18, 6, 1, 0xFFB0584A.toInt())
        border(bmp, 0xFFD99A55.toInt())
        return bmp
    }

    private fun buildChiefPortrait(mood: PortraitMood): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        rect(0, 0, SIZE, SIZE, 0xFF1D1B1A.toInt())
        rect(3, 3, 26, 26, 0xFF2B2622.toInt())
        // Dark brown ranger chief coat
        rect(4, 22, 24, 10, 0xFF3B3529.toInt())
        rect(8, 22, 16, 10, 0xFF564B38.toInt())
        rect(20, 26, 4, 4, 0xFFE6BA53.toInt()) // chief star badge
        rect(12, 21, 8, 3, 0xFFB58665.toInt())
        // Face + thick gray mustache
        rect(9, 10, 14, 11, 0xFFCC9C79.toInt())
        rect(10, 16, 12, 3, 0xFFB8B3AA.toInt()) // gray mustache
        rect(12, 18, 8, 3, 0xFF8C877E.toInt())
        // Wide-brimmed Smokey ranger hat
        rect(4, 8, 24, 2, 0xFF4F3E2A.toInt())
        rect(8, 3, 16, 6, 0xFF6B5338.toInt())
        rect(8, 7, 16, 1, 0xFF2E2216.toInt())
        rect(14, 5, 4, 2, 0xFFD9AE4E.toInt())
        // Stern eyes
        rect(12, 13, 2, 2, 0xFF0E1012.toInt())
        rect(18, 13, 2, 2, 0xFF0E1012.toInt())
        rect(11, 11, 4, 1, 0xFF524B42.toInt())
        rect(17, 11, 4, 1, 0xFF524B42.toInt())
        if (mood == PortraitMood.CONCERNED) {
            rect(13, 12, 1, 1, 0xFF524B42.toInt())
            rect(18, 12, 1, 1, 0xFF524B42.toInt())
        }
        border(bmp, 0xFFC59B52.toInt())
        return bmp
    }

    private fun buildMitchPortrait(): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        rect(0, 0, SIZE, SIZE, 0xFF19242E.toInt())
        rect(3, 3, 26, 26, 0xFF233240.toInt())
        // Forest service jacket
        rect(5, 22, 22, 10, 0xFF3E5947.toInt())
        rect(8, 22, 16, 10, 0xFF52705B.toInt())
        rect(12, 21, 8, 3, 0xFFCFA07A.toInt())
        rect(20, 26, 4, 3, 0xFFD9B252.toInt()) // badge
        // Face + trimmed stubble
        rect(9, 9, 14, 12, 0xFFD9AC87.toInt())
        rect(9, 17, 14, 4, 0xFF69503E.toInt())
        // Short sandy-brown hair + sunglasses on head
        rect(8, 5, 16, 5, 0xFF59402B.toInt())
        rect(9, 7, 14, 2, 0xFF222830.toInt()) // sunglasses visor resting on brow
        rect(12, 13, 2, 2, 0xFF14181F.toInt())
        rect(18, 13, 2, 2, 0xFF14181F.toInt())
        rect(13, 18, 6, 1, 0xFFE8C8B0.toInt())
        border(bmp, 0xFF68A8B8.toInt())
        return bmp
    }

    private fun buildKaylaPortrait(): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        rect(0, 0, SIZE, SIZE, 0xFF2B1E2E.toInt())
        rect(3, 3, 26, 26, 0xFF3D2A42.toInt())
        // Casual mustard/cream hoodie
        rect(5, 22, 22, 10, 0xFFC49245.toInt())
        rect(11, 21, 10, 4, 0xFFE6BD9C.toInt())
        rect(13, 23, 6, 9, 0xFFE6D9C2.toInt())
        // Long chestnut wavy hair
        rect(6, 6, 20, 17, 0xFF4F2E20.toInt())
        rect(10, 8, 12, 13, 0xFFE8BF9C.toInt())
        rect(9, 5, 14, 4, 0xFF6B3E2B.toInt())
        rect(8, 8, 3, 11, 0xFF4F2E20.toInt())
        rect(21, 8, 3, 11, 0xFF4F2E20.toInt())
        // Bright friendly eyes & smile
        rect(12, 13, 2, 2, 0xFF1A1416.toInt())
        rect(18, 13, 2, 2, 0xFF1A1416.toInt())
        rect(12, 13, 1, 1, 0xFFFFFFFF.toInt())
        rect(18, 13, 1, 1, 0xFFFFFFFF.toInt())
        rect(13, 18, 6, 1, 0xFFB55D54.toInt())
        rect(12, 17, 1, 1, 0xFFB55D54.toInt())
        rect(19, 17, 1, 1, 0xFFB55D54.toInt())
        border(bmp, 0xFFCC98D6.toInt())
        return bmp
    }

    private fun buildSilasPortrait(mood: PortraitMood): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)

        // Cold dim night background
        rect(0, 0, SIZE, SIZE, 0xFF0E1319.toInt())
        rect(3, 3, 26, 26, 0xFF161E26.toInt())
        // Dark mechanic coveralls / overol with chest flap, straps & brass buttons
        rect(5, 21, 22, 11, 0xFF283A4E.toInt())
        rect(8, 22, 16, 10, 0xFF334A63.toInt())
        // Shoulder straps & brass snaps
        rect(8, 21, 3, 5, 0xFF213040.toInt())
        rect(21, 21, 3, 5, 0xFF213040.toInt())
        rect(9, 25, 2, 2, 0xFFC8B070.toInt())
        rect(21, 25, 2, 2, 0xFFC8B070.toInt())
        // Pale undershirt collar
        rect(12, 20, 8, 4, 0xFFD0CCC4.toInt())
        // Smooth bald head + pale white skin
        rect(10, 5, 12, 4, 0xFFEDE2D8.toInt())
        rect(9, 8, 14, 13, 0xFFE5D8CC.toInt())
        rect(11, 4, 10, 2, 0xFFF5ECE4.toInt()) // subtle bald forehead shine
        rect(11, 19, 10, 2, 0xFFCBBCB0.toInt()) // jaw shadow
        // Ears
        rect(8, 12, 1, 4, 0xFFD4C5B8.toInt())
        rect(23, 12, 1, 4, 0xFFD4C5B8.toInt())
        // Calm unsettling pale-grey eyes
        rect(12, 12, 2, 2, 0xFF182026.toInt())
        rect(18, 12, 2, 2, 0xFF182026.toInt())
        rect(12, 12, 1, 1, 0xFF8CA6B8.toInt())
        rect(18, 12, 1, 1, 0xFF8CA6B8.toInt())
        // Subtle nose & thin mouth
        rect(15, 14, 2, 2, 0xFFD4C5B8.toInt())
        if (mood == PortraitMood.CONCERNED) {
            rect(13, 18, 6, 1, 0xFF857168.toInt())
            rect(11, 10, 3, 1, 0xFFB09F94.toInt())
            rect(18, 10, 3, 1, 0xFFB09F94.toInt())
        } else {
            rect(14, 18, 4, 1, 0xFF968075.toInt())
            rect(17, 17, 1, 1, 0xFF968075.toInt())
        }
        border(bmp, 0xFF4A6278.toInt())
        return bmp
    }

    fun getMissingPersonPortrait(index: Int): Bitmap {
        val key = "MISSING_$index"
        return cache.getOrPut(key) {
            when (index) {
                0 -> buildMissingElenaPortrait()
                1 -> buildMissingDanielPortrait()
                else -> buildMissingSofiaPortrait()
            }
        }
    }

    private fun buildMissingElenaPortrait(): Bitmap {
        // Niño: Mateo Rivas (9 años) — gorra roja, chamarra azul, ojos grandes
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)
        rect(0, 0, SIZE, SIZE, 0xFFCFC8B8.toInt())
        rect(7, 23, 18, 9, 0xFF2B6099.toInt()) // blue kid jacket
        rect(13, 21, 6, 3, 0xFFE6BD9A.toInt())
        rect(10, 11, 12, 10, 0xFFEBC3A2.toInt()) // smaller round child face
        rect(9, 10, 2, 5, 0xFF3A2418.toInt()) // side hair tufts
        rect(21, 10, 2, 5, 0xFF3A2418.toInt())
        rect(8, 6, 16, 5, 0xFFC43A32.toInt()) // red baseball cap
        rect(7, 10, 18, 2, 0xFF8C221D.toInt()) // cap brim
        rect(12, 14, 2, 3, 0xFF14161A.toInt()) // big child eyes
        rect(18, 14, 2, 3, 0xFF14161A.toInt())
        rect(11, 17, 2, 1, 0xFFD99582.toInt()) // cheeks
        rect(19, 17, 2, 1, 0xFFD99582.toInt())
        rect(14, 18, 4, 1, 0xFF9C5E48.toInt())
        border(bmp, 0xFF4F463B.toInt())
        return bmp
    }

    private fun buildMissingDanielPortrait(): Bitmap {
        // Niña: Lucía Morales (7 años) — trenzas castañas, suéter mostaza
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)
        rect(0, 0, SIZE, SIZE, 0xFFCFC8B8.toInt())
        rect(7, 23, 18, 9, 0xFFD49E3B.toInt()) // mustard kid sweater
        rect(13, 21, 6, 3, 0xFFE8BF9C.toInt())
        rect(6, 10, 4, 11, 0xFF5A3720.toInt()) // left braid
        rect(22, 10, 4, 11, 0xFF5A3720.toInt()) // right braid
        rect(6, 14, 4, 2, 0xFFD95B6E.toInt()) // pink hair tie
        rect(22, 14, 4, 2, 0xFFD95B6E.toInt())
        rect(9, 7, 14, 4, 0xFF5A3720.toInt()) // hair top
        rect(10, 10, 12, 11, 0xFFE8BF9C.toInt()) // round child face
        rect(10, 9, 12, 3, 0xFF6B4328.toInt()) // bangs
        rect(12, 14, 2, 3, 0xFF14161A.toInt())
        rect(18, 14, 2, 3, 0xFF14161A.toInt())
        rect(11, 17, 2, 1, 0xFFE09686.toInt())
        rect(19, 17, 2, 1, 0xFFE09686.toInt())
        rect(14, 18, 4, 1, 0xFFB0584A.toInt())
        border(bmp, 0xFF4F463B.toInt())
        return bmp
    }

    private fun buildMissingSofiaPortrait(): Bitmap {
        // Niño: Tomás Herrera (11 años) — sudadera verde, gorra gris
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) = fill(bmp, x, y, w, h, color)
        rect(0, 0, SIZE, SIZE, 0xFFCFC8B8.toInt())
        rect(6, 23, 20, 9, 0xFF3E7047.toInt()) // green hoodie
        rect(13, 21, 6, 3, 0xFFD6A884.toInt())
        rect(10, 10, 12, 11, 0xFFDDB08C.toInt())
        rect(8, 6, 16, 5, 0xFF5A6573.toInt()) // gray cap
        rect(7, 10, 18, 2, 0xFF3B434D.toInt())
        rect(9, 11, 2, 4, 0xFF2B1C14.toInt())
        rect(21, 11, 2, 4, 0xFF2B1C14.toInt())
        rect(12, 14, 2, 3, 0xFF14161A.toInt())
        rect(18, 14, 2, 3, 0xFF14161A.toInt())
        rect(13, 18, 6, 1, 0xFF8C5A44.toInt())
        border(bmp, 0xFF4F463B.toInt())
        return bmp
    }

    private fun fill(bmp: Bitmap, x: Int, y: Int, w: Int, h: Int, color: Int) {
        for (dy in 0 until h) {
            for (dx in 0 until w) {
                val px = x + dx
                val py = y + dy
                if (px in 0 until SIZE && py in 0 until SIZE) bmp.setPixel(px, py, color)
            }
        }
    }

    private fun border(bmp: Bitmap, color: Int) {
        fill(bmp, 0, 0, SIZE, 1, color)
        fill(bmp, 0, SIZE - 1, SIZE, 1, color)
    }
}
