package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.RainbowScreenMode
import kotlinx.coroutines.delay

private val RainbowSkyBlue = Color(0xFF2B8BF2)
private val RainbowSkyDot = Color(0xFF1A6AC4)
private val RainbowGreenBg = Color(0xFF42E022)
private val RainbowGreenDot = Color(0xFF219E0B)
private val RainbowDockBlue = Color(0xFF0E38A3)
private val RainbowBarGray = Color(0xFFE3E4E6)
private val RainbowWinGray = Color(0xFFD6D8DC)

/**
 * Full retro computer overlay implementing:
 * - Old Forest Service terminal -> update software to Rainbow 98
 * - Rainbow 98 profesional Login (User: Tower 11, real soft keyboard password input: "ironbark")
 * - Faithful Rainbow OS Desktop matching all 6 reference screenshots
 * - Interactive SERVICE REPORTING FORM window
 */
@Composable
fun RainbowOsOverlay(
    mode: RainbowScreenMode,
    passwordError: String?,
    prologue: com.example.game.PrologueProgress,
    activeVideoId: String?,
    hikerMapRadioMessage: String?,
    onStartUpdate: () -> Unit,
    onUpdateFinished: () -> Unit,
    onSubmitPassword: (String) -> Unit,
    onOpenMode: (RainbowScreenMode) -> Unit,
    onOpenVideo: (String) -> Unit,
    onOpenFlashDrive: () -> Unit,
    onOpenTrailMap: () -> Unit,
    onOpenPlagueGame: () -> Unit = {},
    onClosePlagueGame: () -> Unit = {},
    onConsoleUpdateComplete: () -> Unit = {},
    onSubmitReport: (temp: String, wind: String, weather: String, hikers: String, reportedBy: String) -> Unit,
    onExitComputer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var desktopToast by remember { mutableStateOf<String?>(null) }
    val greenTheme = prologue.n5ConsoleUpdated

    LaunchedEffect(desktopToast) {
        if (desktopToast != null) {
            delay(2400L)
            desktopToast = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .imePadding()
            .testTag("rainbow_os_overlay")
    ) {
        when (mode) {
            RainbowScreenMode.OLD_TERMINAL -> OldTerminalScreen(
                onStartUpdate = onStartUpdate,
                onExit = onExitComputer
            )
            RainbowScreenMode.UPDATE -> UpdateProgressScreen(
                onComplete = onUpdateFinished
            )
            RainbowScreenMode.LOGIN -> RainbowLoginScreen(
                errorText = passwordError,
                onSubmitPassword = onSubmitPassword,
                onExitToFindPassword = onExitComputer
            )
            RainbowScreenMode.DESKTOP -> RainbowDesktopScreen(
                toastMessage = desktopToast,
                greenTheme = greenTheme,
                onDesktopToast = { desktopToast = it },
                onOpenConsole = { onOpenMode(RainbowScreenMode.CONSOLE) },
                onOpenServiceReporting = { onOpenMode(RainbowScreenMode.REPORT_FORM) },
                onOpenTrainingVideo = { onOpenVideo(com.example.game.Night2FinaleScript.VIDEO_EMPLOYEE_TRAINING.id) },
                onOpenFlashDrive = onOpenFlashDrive,
                onOpenTrailMap = onOpenTrailMap,
                onOpenPlagueGame = onOpenPlagueGame,
                onExitComputer = onExitComputer
            )
            RainbowScreenMode.REPORT_FORM -> {
                val isN3 = prologue.nightShiftStage == com.example.game.NightShiftStage.N3_CHECK_WEATHER_REPORT ||
                    (prologue.n3SupplyBoxPlaced && !prologue.n3ReportSubmitted)
                val isN2 = !isN3 && (
                    prologue.nightShiftStage == com.example.game.NightShiftStage.N2_CHECK_WEATHER ||
                        prologue.nightShiftStage == com.example.game.NightShiftStage.N2_SUBMIT_REPORT ||
                        prologue.n2StoveLit
                    )
                RainbowDesktopScreen(
                    toastMessage = desktopToast,
                    greenTheme = greenTheme,
                    onDesktopToast = { desktopToast = it },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onExitComputer = onExitComputer
                )
                ServiceReportingFormWindow(
                    initialTemp = when {
                        isN3 -> if (prologue.n3TempChecked) "58" else ""
                        isN2 -> if (prologue.n2TempChecked) "46.5" else ""
                        else -> if (prologue.tempChecked) "46.5" else ""
                    },
                    initialWind = when {
                        isN3 -> if (prologue.n3WindChecked) "23" else ""
                        isN2 -> if (prologue.n2WindChecked) "19" else ""
                        else -> if (prologue.windChecked) "20" else ""
                    },
                    initialWeather = if (isN3 || isN2) "Cloud" else if (prologue.skyChecked) "Clear" else "Cloud",
                    initialReporter = if (!isN3 && prologue.reportFormSubmitted) prologue.submittedReporter else "",
                    timeDisplay = when {
                        isN3 -> "10:14 pm"
                        isN2 -> "9:42 pm"
                        else -> "11:32 pm"
                    },
                    requireN3Values = isN3,
                    onClose = { onOpenMode(RainbowScreenMode.DESKTOP) },
                    onSubmit = { t, w, c, h, r ->
                        onSubmitReport(t, w, c, h, r)
                        onOpenMode(RainbowScreenMode.REPORT_OK)
                    }
                )
            }
            RainbowScreenMode.REPORT_OK -> {
                RainbowDesktopScreen(
                    toastMessage = null,
                    greenTheme = greenTheme,
                    onDesktopToast = { },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onExitComputer = onExitComputer
                )
                ReportSubmittedOkDialog(
                    onOkClick = { onOpenMode(RainbowScreenMode.REPORT_DATA) }
                )
            }
            RainbowScreenMode.REPORT_DATA -> {
                RainbowDesktopScreen(
                    toastMessage = null,
                    greenTheme = greenTheme,
                    onDesktopToast = { },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onExitComputer = onExitComputer
                )
                ServiceReportingDataWindow(
                    rows = com.example.game.NightShiftScript.buildServiceReportData(prologue),
                    onClose = { onOpenMode(RainbowScreenMode.DESKTOP) }
                )
            }
            RainbowScreenMode.FLASH_DRIVE_FOLDER -> {
                RainbowDesktopScreen(
                    toastMessage = null,
                    greenTheme = greenTheme,
                    onDesktopToast = { },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onExitComputer = onExitComputer
                )
                FlashDriveFolderWindow(
                    onOpenVideo = onOpenVideo,
                    onClose = { onOpenMode(RainbowScreenMode.DESKTOP) }
                )
            }
            RainbowScreenMode.VIDEO_PLAYER -> {
                val vidId = activeVideoId ?: com.example.game.Night2FinaleScript.VIDEO_EMPLOYEE_TRAINING.id
                RainbowDesktopScreen(
                    toastMessage = null,
                    greenTheme = greenTheme,
                    onDesktopToast = { },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onExitComputer = onExitComputer
                )
                RainbowVideoPlayerWindow(
                    video = com.example.game.Night2FinaleScript.videoById(vidId),
                    onClose = {
                        if (vidId == com.example.game.Night2FinaleScript.VIDEO_EMPLOYEE_TRAINING.id) {
                            onOpenMode(RainbowScreenMode.DESKTOP)
                        } else {
                            onOpenMode(RainbowScreenMode.FLASH_DRIVE_FOLDER)
                        }
                    }
                )
            }
            RainbowScreenMode.TRAIL_MAP -> {
                RainbowDesktopScreen(
                    toastMessage = null,
                    greenTheme = greenTheme,
                    onDesktopToast = { },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onOpenTrailMap = { },
                    onExitComputer = onExitComputer
                )
                IronbarkTrailMapWindow(
                    hikerRadioMessage = hikerMapRadioMessage,
                    onClose = { onOpenMode(RainbowScreenMode.DESKTOP) }
                )
            }
            RainbowScreenMode.PLAGUE_GAME -> {
                RainbowDesktopScreen(
                    toastMessage = null,
                    greenTheme = greenTheme,
                    onDesktopToast = { },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onOpenTrailMap = { },
                    onOpenPlagueGame = { },
                    onExitComputer = onExitComputer
                )
                PlagueExeGameWindow(
                    onClose = {
                        onClosePlagueGame()
                        onOpenMode(RainbowScreenMode.DESKTOP)
                    }
                )
            }
            RainbowScreenMode.CONSOLE -> {
                RainbowDesktopScreen(
                    toastMessage = null,
                    greenTheme = greenTheme,
                    onDesktopToast = { },
                    onOpenConsole = { },
                    onOpenServiceReporting = { },
                    onOpenTrainingVideo = { },
                    onOpenFlashDrive = { },
                    onOpenTrailMap = { },
                    onOpenPlagueGame = { },
                    onExitComputer = onExitComputer
                )
                RainbowConsoleWindow(
                    alreadyUpdated = prologue.n5ConsoleUpdated,
                    onUpdateCompleted = onConsoleUpdateComplete,
                    onClose = { onOpenMode(RainbowScreenMode.DESKTOP) }
                )
            }
        }
    }
}

@Composable
private fun OldTerminalScreen(
    onStartUpdate: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1D14))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .background(Color(0xFF0E291C), RoundedCornerShape(4.dp))
                .border(2.dp, Color(0xFF4BE09B), RoundedCornerShape(4.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "IRONBARK OS v1.4 — TOWER 11",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF6EF5B5),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Estado del sistema: DESACTUALIZADO\n\nHay una nueva versión obligatoria disponible:\n>> Rainbow 98 profesional <<",
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFC8FFE4),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    onClick = onStartUpdate,
                    color = Color(0xFF4BE09B),
                    shape = RoundedCornerShape(3.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("update_rainbow_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "ACTUALIZAR A RAINBOW 98",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF0A1D14),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                Surface(
                    onClick = onExit,
                    color = Color(0xFF1D3B2C),
                    border = BorderStroke(1.5.dp, Color(0xFF6EF5B5)),
                    shape = RoundedCornerShape(3.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("exit_old_terminal_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = "SALIR",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFC8FFE4),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateProgressScreen(onComplete: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val steps = 20
        for (i in 1..steps) {
            delay(110L)
            progress = i.toFloat() / steps
        }
        delay(280L)
        onComplete()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RainbowSkyBlue)
    ) {
        RainbowSpeckleBackground()
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.84f)
                .background(RainbowWinGray)
                .border(2.5.dp, Color.Black)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Instalando Rainbow 98 profesional...",
                fontFamily = FontFamily.Monospace,
                color = Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { progress },
                color = RainbowDockBlue,
                trackColor = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .border(1.5.dp, Color.Black)
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                fontFamily = FontFamily.Monospace,
                color = Color.Black,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun RainbowLoginScreen(
    errorText: String?,
    onSubmitPassword: (String) -> Unit,
    onExitToFindPassword: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(true) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RainbowSkyBlue)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        RainbowSpeckleBackground()

        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.90f)
                .verticalScroll(rememberScrollState())
                .background(RainbowWinGray)
                .border(3.dp, Color.Black)
                .padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Title bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RainbowDockBlue)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rainbow 98 profesional",
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "11:32",
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    fontSize = 11.sp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "User: Tower 11",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Password",
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF2B2F36),
                        fontSize = 11.sp
                    )
                }

                // Real Android soft-keyboard password field with explicit high-contrast styling
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    textStyle = TextStyle(
                        color = Color.Black,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    placeholder = {
                        Text(
                            text = "Escribe la contraseña",
                            color = Color(0xFF6B7280),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        )
                    },
                    trailingIcon = {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .padding(end = 6.dp)
                                .background(Color(0xFFD9DEE6), RoundedCornerShape(2.dp))
                                .border(1.5.dp, Color.Black, RoundedCornerShape(2.dp))
                                .clickable { showPassword = !showPassword }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("rainbow_toggle_password_visibility"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (showPassword) "OCULTAR" else "VER",
                                fontFamily = FontFamily.Monospace,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        keyboardType = if (showPassword) KeyboardType.Text else KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSubmitPassword(password) }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black,
                        focusedPlaceholderColor = Color(0xFF6B7280),
                        unfocusedPlaceholderColor = Color(0xFF6B7280),
                        focusedBorderColor = RainbowDockBlue,
                        unfocusedBorderColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rainbow_password_input")
                )

                if (errorText != null) {
                    Text(
                        text = errorText,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFB0221C),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { onSubmitPassword(password) },
                        color = Color(0xFFC4C8CF),
                        border = BorderStroke(2.dp, Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rainbow_login_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "ENTRAR",
                                fontFamily = FontFamily.Monospace,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Surface(
                        onClick = onExitToFindPassword,
                        color = Color(0xFFE6E6E6),
                        border = BorderStroke(2.dp, Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rainbow_search_pw_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "BUSCAR EN TORRE",
                                fontFamily = FontFamily.Monospace,
                                color = Color.Black,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RainbowDesktopScreen(
    toastMessage: String?,
    greenTheme: Boolean = false,
    onDesktopToast: (String) -> Unit,
    onOpenConsole: () -> Unit = {},
    onOpenServiceReporting: () -> Unit,
    onOpenTrainingVideo: () -> Unit,
    onOpenFlashDrive: () -> Unit,
    onOpenTrailMap: () -> Unit = {},
    onOpenPlagueGame: () -> Unit = {},
    onExitComputer: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // ---- TOP MENU BAR (matches screenshot 4!) ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(RainbowBarGray)
                .border(1.dp, Color(0xFF474A50))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "Rainbow",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "OS",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp
                    )
                }
                TopBarItem(label = "Folder", iconType = 0) {
                    onDesktopToast("Carpeta vacía — Tower 11")
                }
                TopBarItem(label = "Folder", iconType = 0) {
                    onDesktopToast("Registros anteriores archivados")
                }
                TopBarItem(label = "Disk", iconType = 1) {
                    onDesktopToast("Disco local (C:) — 128 MB libres")
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "11:32",
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(26.dp)
                        .background(Color(0xFFD9DEE6), RoundedCornerShape(2.dp))
                        .border(1.5.dp, Color.Black, RoundedCornerShape(2.dp))
                        .clickable(onClick = onExitComputer)
                        .padding(horizontal = 8.dp)
                        .testTag("rainbow_exit_pc_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SALIR PC",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // ---- MAIN DESKTOP + RIGHT DOCK (green speckled wallpaper spans full width when greenTheme is active!) ----
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (greenTheme) RainbowGreenBg else RainbowSkyBlue)
        ) {
            RainbowSpeckleBackground(greenTheme = greenTheme)

            Row(modifier = Modifier.fillMaxSize()) {
                // Left Desktop area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {

                // Left Vertical Icon Column: Console, Plague.exe, Service Reporting, Ironbark Trail Map
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 18.dp, top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DesktopIconItem("Console", IconKind.CONSOLE, tag = "desktop_console_icon") {
                        onOpenConsole()
                    }
                    DesktopIconItem("Plague.exe", IconKind.PLAGUE, tag = "desktop_plague_exe_icon") {
                        onOpenPlagueGame()
                    }
                    DesktopIconItem("Service Reporting", IconKind.REPORT, tag = "desktop_service_reporting_icon") {
                        onOpenServiceReporting()
                    }
                    DesktopIconItem("Ironbark Trail Map", IconKind.MAP, tag = "desktop_trail_map_icon") {
                        onOpenTrailMap()
                    }
                }

                // Desktop feedback toast
                if (toastMessage != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp)
                            .background(Color(0xFFFDF5D2))
                            .border(2.dp, Color.Black)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = toastMessage,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontSize = 11.sp
                        )
                    }
                }

                // Bottom-Right Smiley Assistant + White Speech Bubble (matches screenshot 3!)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .background(Color.White, RoundedCornerShape(4.dp))
                            .border(2.dp, Color.Black, RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Hola, soy Smiley, tu asistente virtual de confianza, estoy aquí para ayudarte a sacar el máximo rendimiento a tu ordenador.",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontSize = 11.sp,
                            lineHeight = 13.sp
                        )
                    }

                    // Pixel-style Smiley Yellow Face
                    Canvas(modifier = Modifier.size(48.dp)) {
                        val r = size.minDimension * 0.48f
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(Color(0xFF473500), radius = r + 2f, center = c)
                        drawCircle(Color(0xFFF5C736), radius = r, center = c)
                        drawCircle(Color(0xFFFFE56B), radius = r * 0.78f, center = Offset(c.x - 3f, c.y - 3f))
                        // Eyes
                        drawRect(Color.Black, topLeft = Offset(c.x - 8f, c.y - 9f), size = Size(4f, 6f))
                        drawRect(Color.Black, topLeft = Offset(c.x + 4f, c.y - 9f), size = Size(4f, 6f))
                        // Smile arc
                        val smile = Path().apply {
                            moveTo(c.x - 11f, c.y + 4f)
                            quadraticTo(c.x, c.y + 16f, c.x + 11f, c.y + 4f)
                        }
                        drawPath(
                            path = smile,
                            color = Color.Black,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f)
                        )
                    }
                }
            }

            // ---- RIGHT VERTICAL DOCK BAR (matches green wallpaper when updated, blue before update) ----
            Column(
                modifier = Modifier
                    .width(96.dp)
                    .fillMaxHeight()
                    .background(if (greenTheme) Color.Transparent else RainbowDockBlue)
                    .then(
                        if (greenTheme) Modifier else Modifier.border(1.dp, Color(0xFF061B52))
                    )
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DockIconItem("Employee Training.mp4", IconKind.CONE, tag = "dock_training_video", darkText = greenTheme) {
                        onOpenTrainingVideo()
                    }
                    DockIconItem("Flash Drive Media", IconKind.FLASH_FOLDER, tag = "dock_flash_drive", darkText = greenTheme) {
                        onOpenFlashDrive()
                    }
                }
                DockIconItem("BIN", IconKind.BIN, darkText = greenTheme) {
                    onDesktopToast("Papelera vacía.")
                }
            }
            }
        }
    }
}

@Composable
private fun RainbowSpeckleBackground(greenTheme: Boolean = false) {
    val dotColor = if (greenTheme) RainbowGreenDot else RainbowSkyDot
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 22f
        var y = 6f
        while (y < size.height) {
            var x = 8f
            while (x < size.width) {
                drawRect(dotColor, topLeft = Offset(x, y), size = Size(2.5f, 2.5f))
                drawRect(dotColor, topLeft = Offset(x + 4f, y + 3f), size = Size(2.5f, 2.5f))
                drawRect(dotColor, topLeft = Offset(x + 2f, y + 6f), size = Size(2.5f, 2.5f))
                x += step
            }
            y += step
        }
    }
}

private enum class IconKind { CONSOLE, PLAGUE, REPORT, MAP, CONE, FLASH_FOLDER, BIN }

@Composable
private fun TopBarItem(label: String, iconType: Int, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            if (iconType == 0) {
                drawRect(Color.Black, topLeft = Offset(1f, 2f), size = Size(6f, 3f))
                drawRect(Color(0xFFC8CED6), topLeft = Offset(1f, 4f), size = Size(12f, 8f))
                drawRect(Color.Black, topLeft = Offset(1f, 4f), size = Size(12f, 8f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
            } else {
                drawRect(Color(0xFF1A3A9E), topLeft = Offset(1f, 1f), size = Size(12f, 12f))
                drawRect(Color.White, topLeft = Offset(3f, 2f), size = Size(8f, 4f))
                drawRect(Color.White, topLeft = Offset(4f, 8f), size = Size(6f, 4f))
            }
        }
        Text(text = label, fontFamily = FontFamily.Monospace, color = Color.Black, fontSize = 11.sp)
    }
}

@Composable
private fun DesktopIconItem(
    label: String,
    kind: IconKind,
    tag: String? = null,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(84.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(onClick = onClick)
            .padding(2.dp)
    ) {
        PixelDesktopIconGraphic(kind, modifier = Modifier.size(34.dp))
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            lineHeight = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DockIconItem(
    label: String,
    kind: IconKind,
    tag: String? = null,
    darkText: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(onClick = onClick)
            .padding(2.dp)
    ) {
        PixelDesktopIconGraphic(kind, modifier = Modifier.size(30.dp))
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            color = if (darkText) Color.Black else Color(0xFFEAF2FF),
            fontWeight = if (darkText) FontWeight.Bold else FontWeight.Normal,
            fontSize = 8.sp,
            lineHeight = 9.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PixelDesktopIconGraphic(kind: IconKind, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (kind) {
            IconKind.CONSOLE -> {
                drawRect(Color.Black, Offset(2f, 4f), Size(w - 4f, h - 8f))
                drawRect(Color(0xFFC5C9CF), Offset(2f, 4f), Size(w - 4f, 6f))
                drawRect(Color.White, Offset(7f, 16f), Size(4f, 2f))
                drawRect(Color.White, Offset(11f, 18f), Size(2f, 2f))
                drawRect(Color.White, Offset(7f, 20f), Size(4f, 2f))
                drawRect(Color.White, Offset(15f, 21f), Size(6f, 2f))
            }
            IconKind.PLAGUE -> {
                drawRect(Color(0xFF6B3E26), Offset(4f, h - 8f), Size(w - 8f, 6f))
                drawRect(Color(0xFF288538), Offset(w * 0.34f, 8f), Size(w * 0.32f, h - 16f))
                drawRect(Color(0xFF39B54A), Offset(w * 0.38f, 10f), Size(w * 0.24f, h - 20f))
                drawRect(Color(0xFF288538), Offset(w * 0.16f, 12f), Size(w * 0.18f, 8f))
                drawRect(Color(0xFF288538), Offset(w * 0.66f, 14f), Size(w * 0.18f, 8f))
                drawRect(Color.Black, Offset(w * 0.42f, 12f), Size(3f, 3f))
                drawRect(Color.Black, Offset(w * 0.56f, 12f), Size(3f, 3f))
            }
            IconKind.REPORT -> {
                drawRect(Color(0xFF473628), Offset(4f, 5f), Size(w - 8f, h - 7f))
                drawRect(Color.White, Offset(7f, 8f), Size(w - 14f, h - 13f))
                drawRect(Color(0xFFAAD2E0), Offset(10f, 3f), Size(w - 20f, 6f))
                // Lines & orange pencil
                drawRect(Color(0xFF7D8591), Offset(10f, 13f), Size(w - 20f, 2f))
                drawRect(Color(0xFF7D8591), Offset(10f, 18f), Size(w - 20f, 2f))
                drawRect(Color(0xFFEB9834), Offset(w * 0.58f, 12f), Size(5f, 18f))
                drawRect(Color(0xFFEBC19C), Offset(w * 0.58f, 28f), Size(5f, 3f))
            }
            IconKind.MAP -> {
                drawRect(Color(0xFF477842), Offset(3f, h * 0.58f), Size(w - 6f, h * 0.34f))
                drawRect(Color(0xFF3E6894), Offset(w * 0.25f, h * 0.58f), Size(6f, h * 0.34f))
                drawCircle(Color(0xFFE06BB8), radius = w * 0.32f, center = Offset(w * 0.5f, h * 0.40f))
                drawCircle(Color(0xFF2B6CB0), radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.40f))
                drawCircle(Color.Black, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.40f))
            }
            IconKind.CONE -> {
                val tri = Path().apply {
                    moveTo(w * 0.5f, 3f)
                    lineTo(w * 0.18f, h - 6f)
                    lineTo(w * 0.82f, h - 6f)
                    close()
                }
                drawPath(tri, Color(0xFFE86A28))
                drawRect(Color.White, Offset(w * 0.33f, h * 0.46f), Size(w * 0.34f, 6f))
                drawRect(Color(0xFFB54918), Offset(w * 0.10f, h - 7f), Size(w * 0.80f, 5f))
            }
            IconKind.FLASH_FOLDER -> {
                drawRect(Color(0xFFB5D6B0), Offset(3f, 6f), Size(w * 0.4f, 5f))
                drawRect(Color.White, Offset(3f, 10f), Size(w - 6f, h - 14f))
                drawRect(Color(0xFF3B8C3B), Offset(5f, 13f), Size(w - 10f, h - 19f))
                drawRect(Color.Black, Offset(9f, 18f), Size(w - 18f, 3f))
            }
            IconKind.BIN -> {
                drawRect(Color(0xFFC47A3B), Offset(6f, 9f), Size(w - 12f, h - 12f))
                drawRect(Color(0xFFD99552), Offset(4f, 5f), Size(w - 8f, 5f))
                drawRect(Color(0xFF6B3E1C), Offset(10f, 12f), Size(2f, h - 18f))
                drawRect(Color(0xFF6B3E1C), Offset(w / 2f - 1f, 12f), Size(2f, h - 18f))
                drawRect(Color(0xFF6B3E1C), Offset(w - 12f, 12f), Size(2f, h - 18f))
            }
        }
    }
}

@Composable
private fun ServiceReportingFormWindow(
    initialTemp: String,
    initialWind: String,
    initialWeather: String,
    initialReporter: String,
    timeDisplay: String = "11:32 pm",
    requireN3Values: Boolean = false,
    onClose: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit
) {
    var temperature by remember(initialTemp) { mutableStateOf(initialTemp) }
    var windSpeed by remember(initialWind) { mutableStateOf(initialWind) }
    var weather by remember(initialWeather) { mutableStateOf(initialWeather) }
    var weatherExpanded by remember { mutableStateOf(false) }
    var hikers by remember(timeDisplay) { mutableStateOf("") }
    var reportedBy by remember(initialReporter) { mutableStateOf(initialReporter) }
    var formError by remember { mutableStateOf<String?>(null) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("service_reporting_window")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .background(RainbowWinGray)
                .border(2.5.dp, Color.Black)
        ) {
            // Retro window title bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(Color(0xFFC7C9CE))
                    .border(1.dp, Color.Black)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SERVICE REPORTING FORM",
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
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
                            .background(Color(0xFFD66A5E))
                            .border(1.5.dp, Color.Black)
                            .clickable(onClick = onClose)
                            .testTag("close_report_form_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("X", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Form body with yellow retro scrollbar strip on right (matches screenshots 5 & 6!)
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(max = 270.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header with faint blue pine silhouette logo
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(width = 96.dp, height = 34.dp)) {
                            val pineCol = Color(0xFF9BC2E6)
                            listOf(0.28f to 0.7f, 0.50f to 1.0f, 0.72f to 0.7f).forEach { (cx, sc) ->
                                val p = Path().apply {
                                    moveTo(size.width * cx, size.height * (1f - sc))
                                    lineTo(size.width * cx - 14f * sc, size.height * 0.9f)
                                    lineTo(size.width * cx + 14f * sc, size.height * 0.9f)
                                    close()
                                }
                                drawPath(p, pineCol)
                            }
                        }
                        Text(
                            text = "IRONBARK FORESTRY SERVICE",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    // Date / Time Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ReadOnlyBoxRow("Date", "6/11/2002")
                        ReadOnlyBoxRow("Time", timeDisplay)
                    }

                    // Temperature
                    LabeledReportInput(
                        label = "Temperature",
                        value = temperature,
                        placeholder = "Temperature in Fahrenheit",
                        unit = "°F",
                        keyboardType = KeyboardType.Number,
                        onValueChange = { temperature = it }
                    )

                    // Wind Speed
                    LabeledReportInput(
                        label = "Wind Speed",
                        value = windSpeed,
                        placeholder = "Wind Speed in Knots",
                        unit = "kn",
                        keyboardType = KeyboardType.Number,
                        onValueChange = { windSpeed = it }
                    )

                    // Weather Condition dropdown with blue cloud icon
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Weather Condition",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontSize = 12.sp
                        )
                        Box {
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .width(190.dp)
                                    .background(Color(0xFFC5CDD6))
                                    .border(1.5.dp, Color.Black)
                                    .clickable { weatherExpanded = true }
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Canvas(modifier = Modifier.size(18.dp, 12.dp)) {
                                        drawCircle(Color(0xFF4F92D6), radius = 6f, center = Offset(6f, 8f))
                                        drawCircle(Color(0xFF3E7EC2), radius = 7f, center = Offset(11f, 6f))
                                        drawRect(Color(0xFF3E7EC2), Offset(4f, 7f), Size(11f, 6f))
                                    }
                                    Text(text = weather, fontFamily = FontFamily.Monospace, color = Color.Black, fontSize = 12.sp)
                                }
                                Text("▼", color = Color.Black, fontSize = 10.sp)
                            }
                            DropdownMenu(
                                expanded = weatherExpanded,
                                onDismissRequest = { weatherExpanded = false }
                            ) {
                                listOf("Cloud", "Mist", "Clear", "Wind", "Rain", "Heat Waves", "Blizzard").forEach { cond ->
                                    DropdownMenuItem(
                                        text = { Text(cond, fontFamily = FontFamily.Monospace) },
                                        onClick = {
                                            weather = cond
                                            weatherExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Number of hikers assisted
                    LabeledReportInput(
                        label = "Number of hikers assisted",
                        value = hikers,
                        placeholder = "Number of hikers assisted",
                        unit = "",
                        keyboardType = KeyboardType.Number,
                        onValueChange = { hikers = it }
                    )

                    // Reported by
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Reported by",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = reportedBy,
                            onValueChange = { reportedBy = it },
                            textStyle = TextStyle(
                                color = Color.Black,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            ),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color(0xFFEBECEF),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                cursorColor = Color.Black,
                                focusedBorderColor = Color.Black,
                                unfocusedBorderColor = Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("report_by_input")
                        )
                    }

                    if (formError != null) {
                        Text(
                            text = formError.orEmpty(),
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFB0221C),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Centered Submit button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            onClick = {
                                val t = temperature.trim()
                                val w = windSpeed.trim()
                                val h = hikers.trim()
                                val r = reportedBy.trim()
                                when {
                                    t.isBlank() || w.isBlank() || h.isBlank() || r.isBlank() -> {
                                        formError = if (requireN3Values) {
                                            "Completa todos los campos: 58, 23, Cloud, 1, Jack."
                                        } else {
                                            "Completa todos los campos (ej: 46.5, 20, 0, Jack)."
                                        }
                                    }
                                    requireN3Values && (t != "58" || w != "23" || weather != "Cloud" || h != "1" || !r.equals("Jack", ignoreCase = true)) -> {
                                        formError = "Verifica los datos: Temp 58, Wind 23, Weather Cloud, Hikers 1, Reported by Jack."
                                    }
                                    else -> {
                                        formError = null
                                        onSubmit(t, w, weather, h, r)
                                    }
                                }
                            },
                            color = Color(0xFFC4C8CE),
                            border = BorderStroke(2.dp, Color.Black),
                            modifier = Modifier
                                .height(48.dp)
                                .widthIn(min = 140.dp)
                                .testTag("report_submit_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 24.dp)) {
                                Text(
                                    text = "Submit",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // Right vertical yellow retro scrollbar matching screenshot 5!
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(270.dp)
                        .background(Color(0xFFC2C6CC))
                        .border(1.dp, Color.Black)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .align(Alignment.TopCenter)
                            .background(Color(0xFFEAC838))
                            .border(1.dp, Color.Black)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadOnlyBoxRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, fontFamily = FontFamily.Monospace, color = Color.Black, fontSize = 12.sp)
        Box(
            modifier = Modifier
                .background(Color.White)
                .border(1.5.dp, Color.Black)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(text = value, fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LabeledReportInput(
    label: String,
    value: String,
    placeholder: String,
    unit: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, fontFamily = FontFamily.Monospace, color = Color.Black, fontSize = 12.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = Color.Black,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                ),
                placeholder = {
                    Text(
                        placeholder,
                        color = Color(0xFF6B7280),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color(0xFFEBECEF),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color.Black,
                    focusedPlaceholderColor = Color(0xFF6B7280),
                    unfocusedPlaceholderColor = Color(0xFF6B7280),
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Black
                ),
                modifier = Modifier.weight(1f)
            )
            if (unit.isNotEmpty()) {
                Text(text = unit, fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun ReportSubmittedOkDialog(
    onOkClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            .testTag("report_ok_dialog")
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 260.dp, max = 380.dp)
                .background(RainbowWinGray)
                .border(3.dp, Color.Black),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RainbowDockBlue)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "IRONBARK FORESTRY SERVICE",
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Reporte enviado correctamente.",
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Surface(
                    onClick = onOkClick,
                    color = Color(0xFFC4C8CE),
                    border = BorderStroke(2.dp, Color.Black),
                    modifier = Modifier
                        .height(48.dp)
                        .widthIn(min = 120.dp)
                        .testTag("report_ok_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 24.dp)) {
                        Text(
                            text = "OK",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceReportingDataWindow(
    rows: List<com.example.game.ServiceReportRow>,
    onClose: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("service_reporting_data_window")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .background(RainbowWinGray)
                .border(2.5.dp, Color.Black)
        ) {
            // Retro window title bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(Color(0xFFC7C9CE))
                    .border(1.dp, Color.Black)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SERVICE REPORTING DATA",
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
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
                            .background(Color(0xFFD66A5E))
                            .border(1.5.dp, Color.Black)
                            .clickable(onClick = onClose)
                            .testTag("close_report_data_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("X", fontFamily = FontFamily.Monospace, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Spreadsheet grid matching screenshot 3 (rotated 90 CCW in reference)
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(max = 264.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .background(Color(0xFFE6ECF5))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    rows.forEach { r ->
                        val weight = if (r.isCurrentTower) FontWeight.ExtraBold else FontWeight.Normal
                        Row(
                            modifier = Modifier
                                .background(if (r.isCurrentTower) Color(0xFFD8E6F8) else Color.Transparent)
                                .padding(vertical = 3.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.tower, fontFamily = FontFamily.Monospace, fontWeight = weight, color = Color.Black, fontSize = 11.sp, modifier = Modifier.width(34.dp))
                            Text(r.reporter, fontFamily = FontFamily.Monospace, fontWeight = weight, color = Color.Black, fontSize = 11.sp, modifier = Modifier.width(156.dp))
                            Text(r.time, fontFamily = FontFamily.Monospace, fontWeight = weight, color = Color.Black, fontSize = 11.sp, modifier = Modifier.width(74.dp))
                            Text(r.temp, fontFamily = FontFamily.Monospace, fontWeight = weight, color = Color.Black, fontSize = 11.sp, modifier = Modifier.width(48.dp))
                            Text(r.wind, fontFamily = FontFamily.Monospace, fontWeight = weight, color = Color.Black, fontSize = 11.sp, modifier = Modifier.width(40.dp))
                            Row(
                                modifier = Modifier.width(104.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (r.weather != "-") {
                                    Canvas(modifier = Modifier.size(16.dp, 12.dp)) {
                                        if (r.weather == "Clear") {
                                            drawCircle(Color(0xFFEAC838), radius = 4f, center = Offset(11f, 4f))
                                        }
                                        drawCircle(Color(0xFF4F92D6), radius = 4.5f, center = Offset(5f, 8f))
                                        drawCircle(Color(0xFF3E7EC2), radius = 5f, center = Offset(9f, 6f))
                                        drawRect(Color(0xFF3E7EC2), Offset(3f, 7f), Size(9f, 5f))
                                    }
                                }
                                Text(r.weather, fontFamily = FontFamily.Monospace, fontWeight = weight, color = Color.Black, fontSize = 11.sp)
                            }
                            Text(r.hikers, fontFamily = FontFamily.Monospace, fontWeight = weight, color = Color.Black, fontSize = 11.sp, modifier = Modifier.width(30.dp))
                        }
                    }
                }
                // Yellow retro right vertical scrollbar
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(264.dp)
                        .background(Color(0xFFC2C6CC))
                        .border(1.dp, Color.Black)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .align(Alignment.TopCenter)
                            .background(Color(0xFFEAC838))
                            .border(1.dp, Color.Black)
                    )
                }
            }
        }
    }
}
