package com.example.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import com.example.game.ShaderQuality
import com.example.game.SkyWeather
import kotlin.math.sin

private const val IRONBARK_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float time;
uniform float intensity;
uniform float tension;
uniform float warmMood;
uniform float duskMood;
uniform float nightMood;
uniform float scanlines;

half4 main(float2 fragCoord) {
    float2 safeRes = max(resolution, float2(1.0, 1.0));
    float2 uv = fragCoord / safeRes;
    float2 centered = uv - 0.5;
    float dist = length(centered * float2(1.18, 1.0));

    // Subtle edge chromatic aberration (scales with tension / scare / chase)
    float ca = (0.0008 + tension * 0.0042) * intensity * smoothstep(0.28, 0.85, dist);
    float2 dir = centered * ca * safeRes;
    half r = content.eval(clamp(fragCoord + dir, float2(0.0), safeRes - 1.0)).r;
    half4 base = content.eval(fragCoord);
    half b = content.eval(clamp(fragCoord - dir, float2(0.0), safeRes - 1.0)).b;
    half3 col = half3(r, base.g, b);

    // Subtle warm bloom lift on bright emissive pixels (windows, flashlight, fire)
    float luma = dot(float3(col), float3(0.299, 0.587, 0.114));
    float glowAmt = smoothstep(0.58, 1.0, luma) * 0.14 * intensity;
    col += half3(glowAmt * 1.12, glowAmt * 0.90, glowAmt * 0.55);

    // Atmospheric color grading matched to current weather / time of day
    half3 gradeNight = half3(0.91, 0.96, 1.07);
    half3 gradeDusk = half3(1.05, 0.92, 1.03);
    half3 gradeWarm = half3(1.05, 1.01, 0.93);
    half3 targetGrade = mix(gradeNight, gradeDusk, duskMood);
    targetGrade = mix(targetGrade, gradeWarm, warmMood);
    col *= mix(half3(1.0), targetGrade, 0.55 * intensity);

    // Subtle rolling forest mist near the lower horizon
    float wave1 = sin(uv.x * 7.5 + time * 0.28) * 0.5 + 0.5;
    float wave2 = sin(uv.x * 13.0 - time * 0.19 + 1.7) * 0.5 + 0.5;
    float fogBand = smoothstep(0.52, 1.0, uv.y) * (0.45 + 0.55 * wave1 * wave2);
    float fogStrength = (0.045 + nightMood * 0.045 + duskMood * 0.03) * intensity;
    half3 fogColor = mix(half3(0.11, 0.15, 0.22), half3(0.24, 0.16, 0.22), duskMood);
    col = mix(col, fogColor, fogBand * fogStrength);

    // Fine animated film grain
    float n = fract(sin(dot(floor(fragCoord * 0.5) + floor(time * 24.0), float2(12.9898, 78.233))) * 43758.5453);
    col += half3((n - 0.5) * (0.032 + tension * 0.028) * intensity);

    // Optional soft scanlines
    float scan = sin(fragCoord.y * 1.570796) * 0.5 + 0.5;
    col *= (1.0 - scan * 0.075 * scanlines * intensity);

    // Cinematic vignette (tightens slightly during scares / outages)
    float vigStart = 0.48 - tension * 0.12;
    float vig = 1.0 - smoothstep(vigStart, 0.96, dist) * (0.42 + tension * 0.28) * intensity;
    col *= clamp(vig, 0.35, 1.0);

    return half4(clamp(col, 0.0, 1.0), base.a);
}
"""

/**
 * Applies an AGSL RuntimeShader on Android 13+ (API 33+) for real-time atmospheric
 * color grading, subtle fog wisps, bloom lift, chromatic aberration, film grain, and vignette.
 * On API 24–32, returns the unmodified modifier and relies on AtmosphericShaderFallbackOverlay.
 */
@Composable
fun Modifier.ironbarkAtmosphericShader(
    quality: ShaderQuality,
    skyWeather: SkyWeather,
    timeSec: Float,
    tension: Float,
    scanlinesEnabled: Boolean
): Modifier {
    if (quality == ShaderQuality.OFF || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this
    }
    val runtimeShader = remember {
        runCatching { RuntimeShader(IRONBARK_AGSL) }.getOrNull()
    } ?: return this

    val intensity = when (quality) {
        ShaderQuality.OFF -> 0f
        ShaderQuality.SUBTLE -> 0.58f
        ShaderQuality.ATMOSPHERIC -> 1.0f
    }
    val warmMood = if (skyWeather == SkyWeather.DAY_CLEAR) 1f else 0f
    val duskMood = if (skyWeather == SkyWeather.DUSK_CLOUDY) 1f else 0f
    val nightMood = if (skyWeather == SkyWeather.NIGHT_CLEAR || skyWeather == SkyWeather.NIGHT_CLOUDY) 1f else 0f

    return this.graphicsLayer {
        if (size.width > 1f && size.height > 1f) {
            runtimeShader.setFloatUniform("resolution", size.width, size.height)
            runtimeShader.setFloatUniform("time", timeSec)
            runtimeShader.setFloatUniform("intensity", intensity)
            runtimeShader.setFloatUniform("tension", tension.coerceIn(0f, 1f))
            runtimeShader.setFloatUniform("warmMood", warmMood)
            runtimeShader.setFloatUniform("duskMood", duskMood)
            runtimeShader.setFloatUniform("nightMood", nightMood)
            runtimeShader.setFloatUniform("scanlines", if (scanlinesEnabled) 1f else 0f)
            renderEffect = RenderEffect.createRuntimeShaderEffect(
                runtimeShader,
                "content"
            ).asComposeRenderEffect()
        }
    }
}

/**
 * Software/Compose fallback shader overlay for Android 7–12 phones & older TV boxes,
 * plus subtle extra atmospheric light shafts on ATMOSPHERIC quality.
 */
@Composable
fun AtmosphericShaderFallbackOverlay(
    quality: ShaderQuality,
    skyWeather: SkyWeather,
    timeSec: Float,
    tension: Float,
    scanlinesEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (quality == ShaderQuality.OFF) return
    val useFullFallback = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    if (!useFullFallback && quality != ShaderQuality.ATMOSPHERIC) return

    val intensity = if (quality == ShaderQuality.ATMOSPHERIC) 1f else 0.55f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        // Gentle atmospheric color tint + lower fog band
        val fogColor = when (skyWeather) {
            SkyWeather.DAY_CLEAR -> Color(0xFFFFD8A6)
            SkyWeather.DUSK_CLOUDY -> Color(0xFF7B4878)
            SkyWeather.NIGHT_CLOUDY -> Color(0xFF28384F)
            SkyWeather.NIGHT_CLEAR -> Color(0xFF1A2844)
        }
        val fogDrift = (0.5f + 0.5f * sin(timeSec * 0.45f)) * 0.06f * intensity
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                0.55f to Color.Transparent,
                1f to fogColor.copy(alpha = (0.14f + fogDrift).coerceIn(0f, 0.28f))
            ),
            size = Size(w, h)
        )

        if (useFullFallback) {
            // Soft atmospheric vignette
            val vigAlpha = (0.36f + tension * 0.24f) * intensity
            drawRect(
                brush = Brush.radialGradient(
                    0f to Color.Transparent,
                    0.56f to Color.Transparent,
                    1f to Color.Black.copy(alpha = vigAlpha.coerceIn(0f, 0.72f)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxOf(w, h) * 0.68f
                ),
                size = Size(w, h)
            )
            // Soft tension edge pulse
            if (tension > 0.1f) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color(0xFFC82828).copy(alpha = tension * 0.10f * intensity),
                        0.12f to Color.Transparent,
                        0.88f to Color.Transparent,
                        1f to Color(0xFF2846C8).copy(alpha = tension * 0.08f * intensity)
                    ),
                    size = Size(w, h)
                )
            }
            // Subtle CRT scanlines on fallback devices
            if (scanlinesEnabled) {
                val step = (h / 135f).coerceAtLeast(3f)
                val lineColor = Color.Black.copy(alpha = 0.09f * intensity)
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                    y += step
                }
            }
        }
    }
}
