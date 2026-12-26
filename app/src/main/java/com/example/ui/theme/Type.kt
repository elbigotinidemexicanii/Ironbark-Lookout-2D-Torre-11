package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PixelDisplayFont = FontFamily(
    Font(R.font.pixelify_sans, FontWeight.Normal),
    Font(R.font.pixelify_sans, FontWeight.Bold)
)

val PixelDialogueFont = FontFamily(
    Font(R.font.vt323, FontWeight.Normal)
)

val IronbarkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PixelDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = 2.sp,
        color = ParchmentText
    ),
    headlineMedium = TextStyle(
        fontFamily = PixelDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 1.sp,
        color = ParchmentText
    ),
    titleMedium = TextStyle(
        fontFamily = PixelDisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.8.sp,
        color = AmberGlow
    ),
    bodyLarge = TextStyle(
        fontFamily = PixelDialogueFont,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.4.sp,
        color = ParchmentText
    ),
    bodyMedium = TextStyle(
        fontFamily = PixelDialogueFont,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.3.sp,
        color = ParchmentText
    ),
    labelLarge = TextStyle(
        fontFamily = PixelDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 1.sp,
        color = ParchmentText
    ),
    labelSmall = TextStyle(
        fontFamily = PixelDisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
        color = MutedSlateText
    )
)
