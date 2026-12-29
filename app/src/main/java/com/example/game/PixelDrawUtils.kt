package com.example.game

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Fast software pixel framebuffer (480x270) writing directly to an IntArray
 * and uploading once per frame to an ARGB_8888 Bitmap for razor-sharp FilterQuality.None blitting.
 */
class PixelBuffer(
    val width: Int = CabinMap.INTERNAL_WIDTH,
    val height: Int = CabinMap.INTERNAL_HEIGHT
) {
    val pixels = IntArray(width * height)
    private val bitmapA: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    private val bitmapB: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    private var useA = true

    val bitmap: Bitmap
        get() = if (useA) bitmapA else bitmapB

    fun clear(color: Int) {
        pixels.fill(color)
    }

    fun flush() {
        useA = !useA
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    fun setPixel(x: Int, y: Int, color: Int) {
        if (x < 0 || x >= width || y < 0 || y >= height) return
        pixels[y * width + x] = color
    }

    fun fillRect(x: Int, y: Int, w: Int, h: Int, color: Int) {
        val x0 = x.coerceAtLeast(0)
        val y0 = y.coerceAtLeast(0)
        val x1 = (x + w).coerceAtMost(width)
        val y1 = (y + h).coerceAtMost(height)
        for (py in y0 until y1) {
            val row = py * width
            for (px in x0 until x1) {
                pixels[row + px] = color
            }
        }
    }

    fun rectBorder(x: Int, y: Int, w: Int, h: Int, color: Int) {
        fillRect(x, y, w, 1, color)
        fillRect(x, y + h - 1, w, 1, color)
        fillRect(x, y, 1, h, color)
        fillRect(x + w - 1, y, 1, h, color)
    }

    fun blendRect(x: Int, y: Int, w: Int, h: Int, color: Int, alpha: Int) {
        val a = alpha.coerceIn(0, 255)
        if (a == 0) return
        val inv = 255 - a
        val sr = (color ushr 16) and 0xFF
        val sg = (color ushr 8) and 0xFF
        val sb = color and 0xFF
        val x0 = x.coerceAtLeast(0)
        val y0 = y.coerceAtLeast(0)
        val x1 = (x + w).coerceAtMost(width)
        val y1 = (y + h).coerceAtMost(height)
        for (py in y0 until y1) {
            val row = py * width
            for (px in x0 until x1) {
                val dst = pixels[row + px]
                val dr = (dst ushr 16) and 0xFF
                val dg = (dst ushr 8) and 0xFF
                val db = dst and 0xFF
                val r = (dr * inv + sr * a) ushr 8
                val g = (dg * inv + sg * a) ushr 8
                val b = (db * inv + sb * a) ushr 8
                pixels[row + px] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
    }

    fun addGlowCircle(cx: Int, cy: Int, radius: Int, rAdd: Int, gAdd: Int, bAdd: Int, strength: Float) {
        if (radius <= 0 || strength <= 0f) return
        val x0 = (cx - radius).coerceAtLeast(0)
        val y0 = (cy - radius).coerceAtLeast(0)
        val x1 = (cx + radius).coerceAtMost(width - 1)
        val y1 = (cy + radius).coerceAtMost(height - 1)
        val rSq = (radius * radius).toFloat()
        for (py in y0..y1) {
            val dy = py - cy
            val dy2 = dy * dy
            val row = py * width
            for (px in x0..x1) {
                val dx = px - cx
                val d2 = (dx * dx + dy2).toFloat()
                if (d2 >= rSq) continue
                val t = 1f - d2 / rSq
                val f = t * t * strength
                val dst = pixels[row + px]
                val r = (((dst ushr 16) and 0xFF) + (rAdd * f).toInt()).coerceAtMost(255)
                val g = (((dst ushr 8) and 0xFF) + (gAdd * f).toInt()).coerceAtMost(255)
                val b = ((dst and 0xFF) + (bAdd * f).toInt()).coerceAtMost(255)
                pixels[row + px] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
    }

    fun addFlashlightCone(
        ox: Float,
        oy: Float,
        dirAngle: Float,
        range: Float,
        halfSpreadRad: Float,
        strength: Float
    ) {
        val rInt = range.toInt()
        val x0 = (ox - rInt).toInt().coerceAtLeast(0)
        val y0 = (oy - rInt).toInt().coerceAtLeast(0)
        val x1 = (ox + rInt).toInt().coerceAtMost(width - 1)
        val y1 = (oy + rInt).toInt().coerceAtMost(height - 1)
        val cosDir = cos(dirAngle.toDouble())
        val sinDir = sin(dirAngle.toDouble())
        val cosSpread = cos(halfSpreadRad.toDouble()).toFloat()
        val rangeSq = range * range

        for (py in y0..y1) {
            val dy = py - oy
            val dy2 = dy * dy
            val row = py * width
            for (px in x0..x1) {
                val dx = px - ox
                val d2 = dx * dx + dy2
                if (d2 > rangeSq || d2 < 1f) continue
                val d = sqrt(d2.toDouble()).toFloat()
                val dot = ((dx * cosDir + dy * sinDir) / d).toFloat()
                if (dot < cosSpread) continue
                val distFade = (1f - d / range)
                val edgeFade = ((dot - cosSpread) / (1f - cosSpread)).coerceIn(0f, 1f)
                val f = (distFade * edgeFade * strength).coerceIn(0f, 1.25f)
                val dst = pixels[row + px]
                val r = (((dst ushr 16) and 0xFF) + (215f * f).toInt()).coerceAtMost(255)
                val g = (((dst ushr 8) and 0xFF) + (198f * f).toInt()).coerceAtMost(255)
                val b = ((dst and 0xFF) + (132f * f).toInt()).coerceAtMost(255)
                pixels[row + px] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        // Crisp bulb source hotspot
        addGlowCircle(ox.toInt(), oy.toInt(), 14, 255, 240, 170, 0.56f * strength)
    }

    fun fillTriangle(x0: Int, y0: Int, x1: Int, y1: Int, x2: Int, y2: Int, color: Int) {
        val minY = minOf(y0, y1, y2).coerceAtLeast(0)
        val maxY = maxOf(y0, y1, y2).coerceAtMost(height - 1)
        val minX = minOf(x0, x1, x2).coerceAtLeast(0)
        val maxX = maxOf(x0, x1, x2).coerceAtMost(width - 1)
        val area = ((x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0)).toFloat()
        if (abs(area) < 0.01f) return
        val sign = if (area > 0f) 1f else -1f
        for (py in minY..maxY) {
            val row = py * width
            for (px in minX..maxX) {
                val w0 = ((x1 - x0) * (py - y0) - (y1 - y0) * (px - x0)) * sign
                val w1 = ((x2 - x1) * (py - y1) - (y2 - y1) * (px - x1)) * sign
                val w2 = ((x0 - x2) * (py - y2) - (y0 - y2) * (px - x2)) * sign
                if (w0 >= 0 && w1 >= 0 && w2 >= 0) {
                    pixels[row + px] = color
                }
            }
        }
    }

    fun applyTintMultiply(rMul: Float, gMul: Float, bMul: Float) {
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (((c ushr 16) and 0xFF) * rMul).toInt().coerceIn(0, 255)
            val g = (((c ushr 8) and 0xFF) * gMul).toInt().coerceIn(0, 255)
            val b = ((c and 0xFF) * bMul).toInt().coerceIn(0, 255)
            pixels[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
    }

    fun applyVhsOverlay(frameTick: Int) {
        var seed = frameTick * 1664525 + 1013904223
        for (y in 0 until height) {
            val scanDarken = (y and 1) == 1
            val row = y * width
            for (x in 0 until width) {
                val c = pixels[row + x]
                var r = (c ushr 16) and 0xFF
                var g = (c ushr 8) and 0xFF
                var b = c and 0xFF
                if (scanDarken) {
                    r = (r * 224) ushr 8
                    g = (g * 224) ushr 8
                    b = (b * 230) ushr 8
                }
                // Subtle film grain on sparse pixels for authentic retro feel & speed
                if (((x + y * 3 + frameTick) and 7) == 0) {
                    seed = seed * 1664525 + 1013904223
                    val n = ((seed ushr 24) and 0x0F) - 7
                    r = (r + n).coerceIn(0, 255)
                    g = (g + n).coerceIn(0, 255)
                    b = (b + n).coerceIn(0, 255)
                }
                pixels[row + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        // Soft corner vignette
        for (y in 0 until height) {
            val dy = (y - height * 0.5f) / (height * 0.5f)
            val dy2 = dy * dy
            val row = y * width
            for (x in 0 until width) {
                val dx = (x - width * 0.5f) / (width * 0.5f)
                val dist2 = dx * dx + dy2
                if (dist2 > 0.72f) {
                    val darken = ((dist2 - 0.72f) * 0.42f).coerceIn(0f, 0.36f)
                    val m = (255f * (1f - darken)).toInt()
                    val c = pixels[row + x]
                    val r = (((c ushr 16) and 0xFF) * m) ushr 8
                    val g = (((c ushr 8) and 0xFF) * m) ushr 8
                    val b = ((c and 0xFF) * m) ushr 8
                    pixels[row + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
        }
    }

    fun blendLine(x0: Int, y0: Int, x1: Int, y1: Int, color: Int, alpha: Int) {
        val dx = abs(x1 - x0)
        val dy = abs(y1 - y0)
        val steps = maxOf(dx, dy).coerceAtLeast(1)
        for (i in 0..steps) {
            val px = x0 + ((x1 - x0) * i) / steps
            val py = y0 + ((y1 - y0) * i) / steps
            blendRect(px, py, 1, 1, color, alpha)
        }
    }
}
