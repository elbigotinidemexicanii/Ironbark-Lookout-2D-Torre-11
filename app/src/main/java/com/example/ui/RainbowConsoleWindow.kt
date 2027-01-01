package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ConsoleLineTone { NORMAL, ERROR, SUCCESS, PROMPT }

private data class ConsoleLine(
    val text: String,
    val tone: ConsoleLineTone = ConsoleLineTone.NORMAL,
    val progressPercent: Int? = null,
    val fullWidthBar: Boolean = false
)

private enum class ConsoleInputState { COMMAND, PACKAGE_CODE, ACTIVE_LINE, BUSY }

/**
 * Faithful Rainbow OS CONSOLE window matching the user's 10 reference screenshots:
 * - HELP -> lists CHKUPD, CHKVER, UPDATE, EXIT
 * - CHKUPD -> "3 Updates found..." then lists 3 updates + Package code: 4346084
 * - UPDATE -> asks package code (4346084) -> lists serviceable/busy lines -> asks active line (5487)
 * - Wrong package code -> red "Invalid Package code, please try again"
 * - Wrong line -> red "Line not available."
 * - Correct line (5487) -> segmented bars 10% / 30% / 50% / 100% -> Update complete! ->
 *   full-width 0..100% bar -> "Your system is now Up-To-Date!" -> triggers lime-green OS theme!
 */
@Composable
fun RainbowConsoleWindow(
    alreadyUpdated: Boolean,
    onUpdateCompleted: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lines = remember {
        mutableStateListOf(
            ConsoleLine("Rainbow OS - Console"),
            ConsoleLine("(c) Rainbow Corporation. All rights reserved."),
            ConsoleLine(""),
            ConsoleLine("For command information, type HELP"),
            ConsoleLine("")
        ).apply {
            if (alreadyUpdated) {
                add(ConsoleLine("Your system is now Up-To-Date!", ConsoleLineTone.SUCCESS))
                add(ConsoleLine(""))
            }
        }
    }
    var inputText by remember { mutableStateOf("") }
    var inputState by remember { mutableStateOf(ConsoleInputState.COMMAND) }
    var cursorBlink by remember { mutableStateOf(true) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            delay(520L)
            cursorBlink = !cursorBlink
        }
    }

    LaunchedEffect(lines.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    fun submitCommand() {
        if (inputState == ConsoleInputState.BUSY) return
        val raw = inputText.trim()
        inputText = ""
        if (raw.isEmpty()) return

        lines.add(ConsoleLine("> ${raw.uppercase()}", ConsoleLineTone.PROMPT))
        val upper = raw.uppercase()

        when (inputState) {
            ConsoleInputState.COMMAND -> when (upper) {
                "HELP" -> {
                    lines.add(ConsoleLine("Available command information"))
                    lines.add(ConsoleLine("CHKUPD   Checks for available system update"))
                    lines.add(ConsoleLine("CHKVER   Checks for current version"))
                    lines.add(ConsoleLine("UPDATE   Installs system update with package code"))
                    lines.add(ConsoleLine("EXIT     Closes the console"))
                    lines.add(ConsoleLine(""))
                }
                "CHKVER" -> {
                    val ver = if (alreadyUpdated) "2.1.1 (Updated)" else "2.1.0"
                    lines.add(ConsoleLine("Rainbow OS Current version: $ver"))
                    lines.add(ConsoleLine(""))
                }
                "CHKUPD" -> {
                    if (alreadyUpdated) {
                        lines.add(ConsoleLine("Your system is already Up-To-Date!", ConsoleLineTone.SUCCESS))
                        lines.add(ConsoleLine(""))
                    } else {
                        inputState = ConsoleInputState.BUSY
                        lines.add(ConsoleLine("3 Updates found in total, filtering . . ."))
                        scope.launch {
                            delay(1100L)
                            lines.add(ConsoleLine(""))
                            lines.add(ConsoleLine("1. Update for Service Reporting System Version 1803"))
                            lines.add(ConsoleLine("2. Update for Rainbow OS"))
                            lines.add(ConsoleLine("3. Security patch Version 5468"))
                            lines.add(ConsoleLine(""))
                            lines.add(ConsoleLine("Package version: 2.1.1"))
                            lines.add(ConsoleLine("Severity: Unknown"))
                            lines.add(ConsoleLine("UpdateClassification - Updates"))
                            lines.add(ConsoleLine("Product - RainbowOS"))
                            lines.add(ConsoleLine("Size (KB) : 10784"))
                            lines.add(ConsoleLine("Package code: 4346084"))
                            lines.add(ConsoleLine("Eula Accepted: true"))
                            lines.add(ConsoleLine(""))
                            inputState = ConsoleInputState.COMMAND
                        }
                    }
                }
                "UPDATE" -> {
                    if (alreadyUpdated) {
                        lines.add(ConsoleLine("Your system is now Up-To-Date!", ConsoleLineTone.SUCCESS))
                        lines.add(ConsoleLine(""))
                    } else {
                        lines.add(ConsoleLine("Please enter the update package code:"))
                        inputState = ConsoleInputState.PACKAGE_CODE
                    }
                }
                "EXIT" -> onClose()
                else -> {
                    lines.add(ConsoleLine("Unknown command: $upper. Type HELP.", ConsoleLineTone.ERROR))
                    lines.add(ConsoleLine(""))
                }
            }

            ConsoleInputState.PACKAGE_CODE -> {
                if (raw == "4346084") {
                    inputState = ConsoleInputState.BUSY
                    lines.add(ConsoleLine("Package found, Looking for serviceable lines ..."))
                    scope.launch {
                        delay(950L)
                        lines.add(ConsoleLine(""))
                        lines.add(ConsoleLine("Serviceable lines:"))
                        lines.add(ConsoleLine("1045   5987   5487   5416"))
                        lines.add(ConsoleLine(""))
                        lines.add(ConsoleLine("Busy Lines:"))
                        lines.add(ConsoleLine("5416   1045   5987"))
                        lines.add(ConsoleLine(""))
                        lines.add(ConsoleLine("Please enter an active line:"))
                        inputState = ConsoleInputState.ACTIVE_LINE
                    }
                } else {
                    lines.add(ConsoleLine("Invalid Package code, please try again", ConsoleLineTone.ERROR))
                    lines.add(ConsoleLine(""))
                }
            }

            ConsoleInputState.ACTIVE_LINE -> {
                if (raw == "5487") {
                    inputState = ConsoleInputState.BUSY
                    lines.add(ConsoleLine("Line Connected, Updating ..."))
                    scope.launch {
                        delay(550L)
                        lines.add(ConsoleLine("10%", progressPercent = 10))
                        delay(650L)
                        lines.add(ConsoleLine("30%", progressPercent = 30))
                        delay(650L)
                        lines.add(ConsoleLine("50%", progressPercent = 50))
                        delay(700L)
                        lines.add(ConsoleLine("100%", progressPercent = 100))
                        delay(550L)
                        lines.add(ConsoleLine("Update complete!", ConsoleLineTone.SUCCESS))
                        lines.add(ConsoleLine("0                                100%", progressPercent = 100, fullWidthBar = true))
                        lines.add(ConsoleLine("Your system is now Up-To-Date!", ConsoleLineTone.SUCCESS))
                        lines.add(ConsoleLine(""))
                        onUpdateCompleted()
                        inputState = ConsoleInputState.COMMAND
                    }
                } else {
                    lines.add(ConsoleLine("Line not available.", ConsoleLineTone.ERROR))
                    lines.add(ConsoleLine("Please enter an active line:"))
                }
            }

            ConsoleInputState.BUSY -> Unit
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x33000000))
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("rainbow_console_window")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.84f)
                .widthIn(max = 560.dp)
                .fillMaxHeight(0.88f)
                .background(Color(0xFFD6D8DC))
                .border(2.5.dp, Color.Black)
        ) {
            // Retro window title bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(Color(0xFFD8D6DA))
                    .border(1.dp, Color.Black)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .border(1.5.dp, Color.Black)
                            .background(Color(0xFFBCC0C6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.size(width = 3.dp, height = 8.dp).background(Color.Black))
                    }
                    Text(
                        text = "CONSOLE",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(22.dp)
                            .background(Color(0xFF9AC94B))
                            .border(1.5.dp, Color.Black)
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("_", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(22.dp)
                            .background(Color(0xFFC98A9C))
                            .border(1.5.dp, Color.Black)
                            .clickable(onClick = onClose)
                            .testTag("close_console_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("X", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Green console body + yellow scrollbar strip (exact match to screenshots 1–10)
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color(0xFF0A471D))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (line in lines) {
                            if (line.progressPercent != null) {
                                if (line.fullWidthBar) {
                                    Text(
                                        text = "0%",
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFEAFCEB),
                                        fontSize = 10.sp
                                    )
                                    SegmentedConsoleBar(
                                        percent = line.progressPercent,
                                        fullWidth = true
                                    )
                                    Text(
                                        text = "100%",
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFEAFCEB),
                                        fontSize = 10.sp
                                    )
                                } else {
                                    Text(
                                        text = line.text,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFEAFCEB),
                                        fontSize = 11.sp
                                    )
                                    SegmentedConsoleBar(
                                        percent = line.progressPercent,
                                        fullWidth = false
                                    )
                                }
                            } else {
                                val textColor = when (line.tone) {
                                    ConsoleLineTone.ERROR -> Color(0xFFFF8F85)
                                    ConsoleLineTone.SUCCESS -> Color(0xFF9BFFAE)
                                    ConsoleLineTone.PROMPT -> Color(0xFFFFFFFF)
                                    ConsoleLineTone.NORMAL -> Color(0xFFE8F5EA)
                                }
                                Text(
                                    text = line.text,
                                    fontFamily = FontFamily.Monospace,
                                    color = textColor,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        // Live prompt line `> _`
                        if (inputState != ConsoleInputState.BUSY) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "> ",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (inputText.isEmpty() && cursorBlink) {
                                        Text(
                                            text = "|",
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.White,
                                            fontSize = 13.sp
                                        )
                                    }
                                    BasicTextField(
                                        value = inputText,
                                        onValueChange = { inputText = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        cursorBrush = SolidColor(Color.White),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Characters,
                                            autoCorrectEnabled = false,
                                            keyboardType = if (inputState == ConsoleInputState.COMMAND) {
                                                KeyboardType.Ascii
                                            } else {
                                                KeyboardType.Number
                                            },
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { submitCommand() }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("console_command_input")
                                    )
                                }
                            }
                        }
                    }

                    // Bottom action bar with send button (guaranteed 48dp touch target)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (inputState) {
                                ConsoleInputState.COMMAND -> "Escribe: HELP, CHKUPD, UPDATE o EXIT"
                                ConsoleInputState.PACKAGE_CODE -> "Ingresa el código de paquete"
                                ConsoleInputState.ACTIVE_LINE -> "Ingresa una línea activa"
                                ConsoleInputState.BUSY -> "Procesando..."
                            },
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFA8E0B4),
                            fontSize = 10.sp
                        )
                        Surface(
                            onClick = { submitCommand() },
                            enabled = inputState != ConsoleInputState.BUSY,
                            color = Color(0xFF196E35),
                            border = BorderStroke(1.5.dp, Color(0xFFBDF7CA)),
                            shape = RoundedCornerShape(3.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("console_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = "ENTRAR",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Classic yellow scrollbar strip on right edge
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFC4C6CC))
                        .border(1.dp, Color.Black)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.65f)
                            .align(Alignment.TopCenter)
                            .background(Color(0xFFF2D66A))
                            .border(1.dp, Color.Black)
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedConsoleBar(percent: Int, fullWidth: Boolean) {
    val barModifier = if (fullWidth) {
        Modifier.fillMaxWidth().height(20.dp)
    } else {
        Modifier.fillMaxWidth(0.56f).height(16.dp)
    }
    Canvas(
        modifier = barModifier
            .border(1.dp, Color(0xFF9DF2B0))
            .background(Color(0xFF0A6633))
    ) {
        val ratio = (percent / 100f).coerceIn(0f, 1f)
        val fillW = size.width * ratio
        drawRect(Color(0xFFE0FFF2), topLeft = Offset.Zero, size = Size(fillW, size.height))
        // Vertical retro segment dividers
        val segCount = if (fullWidth) 16 else 10
        val step = size.width / segCount
        for (i in 1 until segCount) {
            val sx = i * step
            if (sx < fillW) {
                drawLine(Color(0xFF9AC9B5), Offset(sx, 0f), Offset(sx, size.height), strokeWidth = 1.5f)
            }
        }
    }
}
