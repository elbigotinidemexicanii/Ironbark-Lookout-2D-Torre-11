package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AppLanguage
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.NightInk
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SlateBorder

/**
 * Adds a high-contrast focus ring when navigated with TV remote, gamepad D-pad, or keyboard.
 */
fun Modifier.tvFocusHighlight(
    cornerRadius: Dp = 3.dp,
    focusColor: Color = AmberBright
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    this
        .onFocusChanged { focused = it.isFocused }
        .then(
            if (focused) {
                Modifier.border(2.5.dp, focusColor, RoundedCornerShape(cornerRadius))
            } else {
                Modifier
            }
        )
}

/**
 * Compact living-room / desktop controller hint bar displayed when playing on Android TV,
 * with a gamepad, or with a physical keyboard.
 */
@Composable
fun ControllerHintBar(
    inputType: String,
    language: AppLanguage,
    isTvMode: Boolean,
    modifier: Modifier = Modifier
) {
    val hints = remember(inputType, language) {
        when (inputType) {
            "KEYBOARD" -> when (language) {
                AppLanguage.EN -> listOf("WASD" to "Move", "E" to "Use", "Shift" to "Run", "F" to "Light", "Tab" to "Bag", "Esc" to "Pause")
                AppLanguage.PT -> listOf("WASD" to "Mover", "E" to "Usar", "Shift" to "Correr", "F" to "Lanterna", "Tab" to "Mochila", "Esc" to "Pausa")
                else -> listOf("WASD" to "Mover", "E" to "Usar", "Shift" to "Correr", "F" to "Linterna", "Tab" to "Mochila", "Esc" to "Pausa")
            }
            else -> when (language) {
                AppLanguage.EN -> listOf("A" to "Use", "B" to "Back", "X" to "Light", "Y" to "Bag", "R1" to "Run", "Start" to "Pause")
                AppLanguage.PT -> listOf("A" to "Usar", "B" to "Voltar", "X" to "Lanterna", "Y" to "Mochila", "R1" to "Correr", "Start" to "Pausa")
                else -> listOf("A" to "Usar", "B" to "Volver", "X" to "Linterna", "Y" to "Mochila", "R1" to "Correr", "Start" to "Pausa")
            }
        }
    }

    Row(
        modifier = modifier
            .background(NightInk.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
            .border(1.dp, SlateBorder.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
            .padding(horizontal = if (isTvMode) 14.dp else 10.dp, vertical = if (isTvMode) 7.dp else 4.dp),
        horizontalArrangement = Arrangement.spacedBy(if (isTvMode) 12.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        hints.forEach { (btn, desc) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .background(AmberGlow.copy(alpha = 0.90f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = btn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NightInk,
                            fontSize = if (isTvMode) 10.sp else 8.sp
                        )
                    )
                }
                Text(
                    text = desc,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ParchmentText.copy(alpha = 0.92f),
                        fontSize = if (isTvMode) 10.sp else 8.sp
                    )
                )
            }
        }
    }
}
