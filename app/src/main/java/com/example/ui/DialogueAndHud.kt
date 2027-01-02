package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.game.PixelPortraits
import com.example.game.PrologueMaps
import com.example.game.SceneId
import com.example.game.Speaker
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.MossGreen
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NightInk
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.RadioCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.SlatePanelSolid

/**
 * Compact top HUD (inventory bar, contextual prologue objective or Act 1 routine icons,
 * scene clock, pause button), mandatory ambient subtitle strip, RPG Maker dialogue box
 * with pixel portraits & SMS phone styling, and interactive choice menus (SMS reply,
 * 3 diner food options, 10/20/30% tip selector).
 */
@Composable
fun InGameHudAndDialogue(
    uiState: GameUiState,
    onPauseClick: () -> Unit,
    onInventoryClick: () -> Unit,
    onGuideClick: () -> Unit,
    onAdvanceDialogue: () -> Unit,
    onChoiceSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.showFinCreditsDrive || uiState.showFinByCard || uiState.showFinEndBlackMenu) return
    val hudHPad = if (uiState.isTvMode) 36.dp else 14.dp
    val hudVPad = if (uiState.isTvMode) 22.dp else 10.dp
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.statusBars))
            .padding(horizontal = hudHPad, vertical = hudVPad)
    ) {
        // Interactive Choice Overlay rendered underneath top HUD bars so GUÍA & PAUSA stay clickable
        val choice = uiState.activeChoice
        if (choice != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88080D14))
                    .padding(horizontal = 16.dp, vertical = 56.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp)
                        .background(SlatePanelSolid, RoundedCornerShape(4.dp))
                        .border(2.dp, AmberGlow, RoundedCornerShape(4.dp))
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = choice.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = AmberBright,
                            fontSize = 14.sp
                        )
                    )
                    choice.options.forEach { opt ->
                        Surface(
                            onClick = { onChoiceSelected(opt.id) },
                            shape = RoundedCornerShape(3.dp),
                            color = Color(0xFF1A2533),
                            border = BorderStroke(1.5.dp, SlateBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .tvFocusHighlight(cornerRadius = 3.dp)
                                .testTag("choice_${opt.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = opt.label,
                                    maxLines = 2,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = ParchmentText,
                                        fontSize = 18.sp,
                                        lineHeight = 20.sp
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                if (opt.subtitle != null) {
                                    Text(
                                        text = opt.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = AmberGlow,
                                            fontSize = 9.sp
                                        ),
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // TOP LEFT: Compact inventory bar + contextual objective badge
        Row(
            modifier = Modifier.align(Alignment.TopStart),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val invDesc = stringResource(R.string.cd_inventory)
            Surface(
                onClick = onInventoryClick,
                shape = RoundedCornerShape(4.dp),
                color = SlatePanel,
                border = BorderStroke(1.5.dp, SlateBorder),
                modifier = Modifier
                    .height(48.dp)
                    .tvFocusHighlight(cornerRadius = 4.dp)
                    .testTag("inventory_button")
                    .semantics { contentDescription = invDesc }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Backpack,
                        contentDescription = null,
                        tint = AmberGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "EQ",
                        style = MaterialTheme.typography.labelSmall.copy(color = ParchmentText)
                    )
                    if (uiState.prologue.hasFlashlight || uiState.scene == SceneId.TOWER_CABIN) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (uiState.flashlightOn) AmberBright else Color(0xFF435061),
                                    RoundedCornerShape(1.dp)
                                )
                        )
                    }
                }
            }

            val helpOn = uiState.settings.storyHelpEnabled
            val guideDesc = stringResource(
                if (helpOn) R.string.cd_story_guide else R.string.cd_story_guide_off
            )
            Surface(
                onClick = onGuideClick,
                shape = RoundedCornerShape(4.dp),
                color = when {
                    uiState.showStoryGuide -> AmberGlow
                    helpOn -> SlatePanel
                    else -> Color(0x99101721)
                },
                border = BorderStroke(
                    1.5.dp,
                    if (helpOn) AmberGlow.copy(alpha = 0.85f) else SlateBorder.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .height(48.dp)
                    .tvFocusHighlight(cornerRadius = 4.dp)
                    .testTag("story_guide_button")
                    .semantics { contentDescription = guideDesc }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.HelpOutline,
                        contentDescription = null,
                        tint = when {
                            uiState.showStoryGuide -> NightInk
                            helpOn -> AmberBright
                            else -> MutedSlateText
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(
                            if (helpOn) R.string.guide_button_label else R.string.guide_off_badge
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = when {
                                uiState.showStoryGuide -> NightInk
                                helpOn -> AmberBright
                                else -> MutedSlateText
                            }
                        )
                    )
                }
            }

            if (helpOn) {
                if (uiState.scene == SceneId.TOWER_CABIN && uiState.prologue.connorCallDone) {
                    Row(
                        modifier = Modifier
                            .background(SlatePanel, RoundedCornerShape(4.dp))
                            .border(1.5.dp, SlateBorder, RoundedCornerShape(4.dp))
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoutineIcon(Icons.Filled.Coffee, uiState.progress.coffeeBrewed)
                        RoutineIcon(Icons.Filled.LocalFireDepartment, uiState.progress.stoveLit)
                        RoutineIcon(Icons.Filled.Map, uiState.progress.mapChecked)
                        RoutineIcon(Icons.Filled.Radio, uiState.progress.reportSent)
                        Text(
                            text = "${uiState.progress.completedRoutineCount}/4",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (uiState.progress.completedRoutineCount == 4) AmberBright else MutedSlateText
                            )
                        )
                    }
                } else {
                    val hint = currentObjectiveHint(uiState)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .widthIn(max = 240.dp)
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onGuideClick)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(SlatePanel, RoundedCornerShape(4.dp))
                                .border(1.5.dp, SlateBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = hint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AmberBright,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
            if (uiState.prologue.n2KaylaUnread && !uiState.prologue.n2Ending227Reached) {
                Row(
                    modifier = Modifier
                        .background(Color(0xE81C2330), RoundedCornerShape(4.dp))
                        .border(1.5.dp, Color(0xFFD69EE3), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("kayla_unread_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhoneAndroid,
                        contentDescription = null,
                        tint = Color(0xFFD69EE3),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Kayla (sin leer)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFFF3D8FA),
                            fontSize = 9.sp
                        )
                    )
                }
            }
        }

        // TOP RIGHT: Scene title + Clock + Pause button
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .background(SlatePanel, RoundedCornerShape(4.dp))
                    .border(1.5.dp, SlateBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = com.example.game.GameStrings.sceneTitle(uiState.scene, uiState.settings.language),
                    style = MaterialTheme.typography.labelSmall.copy(color = AmberGlow, fontSize = 10.sp)
                )
                Text(
                    text = uiState.clockLabel,
                    style = MaterialTheme.typography.labelSmall.copy(color = ParchmentText, fontSize = 9.sp)
                )
            }

            val pauseDesc = stringResource(R.string.cd_pause)
            Surface(
                onClick = onPauseClick,
                shape = RoundedCornerShape(4.dp),
                color = SlatePanel,
                border = BorderStroke(1.5.dp, SlateBorder),
                modifier = Modifier
                    .size(48.dp)
                    .tvFocusHighlight(cornerRadius = 4.dp)
                    .testTag("pause_button")
                    .semantics { contentDescription = pauseDesc }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = null,
                        tint = ParchmentText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Toast pill
        AnimatedVisibility(
            visible = uiState.statusToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xE816202B), RoundedCornerShape(4.dp))
                    .border(1.5.dp, AmberGlow, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = uiState.statusToast.orEmpty(),
                    style = MaterialTheme.typography.labelSmall.copy(color = AmberBright)
                )
            }
        }

        // Ambient sound cue subtitle strip
        val showAmbient = uiState.settings.ambientSubtitlesEnabled &&
            !uiState.ambientSubtitle.isNullOrBlank() &&
            uiState.activeDialogue == null &&
            uiState.activeChoice == null
        AnimatedVisibility(
            visible = showAmbient,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xCC0D131C), RoundedCornerShape(3.dp))
                    .border(1.dp, SlateBorder.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = uiState.ambientSubtitle.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedSlateText,
                        fontSize = 16.sp
                    )
                )
            }
        }

        // RPG Maker Dialogue Box (with SMS chat header + ID Card photo attachment!)
        val dialogue = uiState.activeDialogue
        if (dialogue != null) {
            val shownText = dialogue.text.take(uiState.dialogueCharsShown)
            val portraitBmp = remember(dialogue.speaker, dialogue.mood) {
                PixelPortraits.getPortrait(dialogue.speaker, dialogue.mood)?.asImageBitmap()
            }
            val speakerAccent = when {
                dialogue.speaker == Speaker.MITCH -> Color(0xFF6BB7C9)
                dialogue.speaker == Speaker.KAYLA -> Color(0xFFD69EE3)
                dialogue.speaker == Speaker.MOM -> Color(0xFFE09AB2)
                dialogue.isPhoneMessage && dialogue.speaker == Speaker.JACK -> Color(0xFF6BE09E)
                dialogue.speaker == Speaker.CONNOR -> RadioCyan
                dialogue.speaker == Speaker.WAITRESS -> AmberBright
                dialogue.speaker == Speaker.CHIEF -> Color(0xFFE88D5A)
                dialogue.speaker == Speaker.SILAS -> Color(0xFF9CB4C9)
                dialogue.speaker == Speaker.JACK -> AmberGlow
                else -> MutedSlateText
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Phone conversation header chip (Mitch Scott / Kayla Nelson)
                if (dialogue.isPhoneMessage && dialogue.chatHeader != null) {
                    Row(
                        modifier = Modifier
                            .background(Color(0xE60D1A1E), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .border(1.5.dp, speakerAccent.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhoneAndroid,
                            contentDescription = null,
                            tint = Color(0xFF6BE09E),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "CHAT · ${dialogue.chatHeader.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF9DF0BE),
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                // Official Fire Lookout ID Card photo attachment sent to Kayla!
                if (dialogue.showIdCard) {
                    JackIdCardAttachment(
                        modifier = Modifier.align(Alignment.End)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (dialogue.isPhoneMessage) Color(0xF2101F1C) else Color(0xF0101721),
                            RoundedCornerShape(4.dp)
                        )
                        .border(2.dp, if (dialogue.isPhoneMessage) speakerAccent else SlateBorder, RoundedCornerShape(4.dp))
                        .clickable(onClick = onAdvanceDialogue)
                        .padding(10.dp)
                        .testTag("dialogue_box")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (portraitBmp != null) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .background(Color(0xFF0A0F16), RoundedCornerShape(2.dp))
                                    .border(2.dp, speakerAccent.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                                    .padding(2.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawImage(
                                        image = portraitBmp,
                                        srcOffset = IntOffset.Zero,
                                        srcSize = IntSize(portraitBmp.width, portraitBmp.height),
                                        dstOffset = IntOffset.Zero,
                                        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                        filterQuality = FilterQuality.None
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dialogue.speakerName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = speakerAccent,
                                        fontSize = 13.sp
                                    )
                                )
                                if (uiState.settings.ambientSubtitlesEnabled && dialogue.soundCue != null) {
                                    Text(
                                        text = dialogue.soundCue,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MutedSlateText,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }

                            Text(
                                text = shownText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = ParchmentText,
                                    fontSize = 21.sp,
                                    lineHeight = 23.sp
                                ),
                                minLines = 2
                            )
                        }

                        if (uiState.dialogueFullyRevealed) {
                            Text(
                                text = "▼",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = AmberBright,
                                    fontSize = 14.sp
                                ),
                                modifier = Modifier.align(Alignment.Bottom)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JackIdCardAttachment(modifier: Modifier = Modifier) {
    val jackBmp = remember {
        PixelPortraits.getPortrait(Speaker.JACK, com.example.game.PortraitMood.CALM)?.asImageBitmap()
    }
    Column(
        modifier = modifier
            .widthIn(max = 310.dp)
            .background(Color(0xFFF0E9D8), RoundedCornerShape(5.dp))
            .border(2.dp, Color(0xFF334E3C), RoundedCornerShape(5.dp))
            .testTag("jack_id_card")
    ) {
        // Green official state header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF284734))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ESTADO DE WASHINGTON",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFF5D882),
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
            )
            Text(
                text = "IRONBARK FIRE DEPARTMENT",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontSize = 9.sp
                )
            )
        }

        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (jackBmp != null) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .border(1.5.dp, Color(0xFF284734), RoundedCornerShape(2.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawImage(
                            image = jackBmp,
                            srcOffset = IntOffset.Zero,
                            srcSize = IntSize(jackBmp.width, jackBmp.height),
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                            filterQuality = FilterQuality.None
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "JACK NELSON",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color(0xFF1A221E),
                        fontSize = 13.sp
                    )
                )
                Text(
                    text = "Fire Lookout",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF3A5243),
                        fontSize = 15.sp
                    )
                )
                Text(
                    text = "10023X1A002",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF5A5246),
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}

private fun currentObjectiveHint(s: GameUiState): String {
    val pr = s.prologue
    return when (s.scene) {
        SceneId.PROLOGUE_INTRO -> ""
        SceneId.PROLOGUE_DRIVE_DAY -> if (pr.sawDinerSign) "LLEGANDO A LA CAFETERÍA" else "CONDUCE Y RESPONDE MENSAJES"
        SceneId.PROLOGUE_DINER_EXTERIOR -> when {
            s.drivingInLot -> if (PrologueMaps.DINER_EXT_PARKING_BAY.intersects(
                    com.example.game.PixelRect(s.camperLotX - 24f, s.camperLotY - 12f, 48f, 24f)
                )
            ) "ACCIÓN: BAJAR DE LA CAMPER" else "ESTACIONA EN EL CUADRO AMARILLO"
            pr.billPaid -> "SUBE A LA CAMPER"
            else -> "ENTRA A LA CAFETERÍA"
        }
        SceneId.PROLOGUE_DINER -> when (pr.dinerStage) {
            com.example.game.DinerStage.ENTER_GREETING,
            com.example.game.DinerStage.CHOOSE_SEAT -> "ELIGE UNA MESA (O HABLA CON CLIENTES)"
            com.example.game.DinerStage.WAITING_BARBARA_FIRST,
            com.example.game.DinerStage.WAIT_RETRY_ORDER -> "ESPERA A BÁRBARA"
            com.example.game.DinerStage.ORDERING -> "ELIGE TU COMIDA Y BEBIDA"
            com.example.game.DinerStage.WAITING_FOR_BATHROOM_THOUGHT -> "ESPERANDO..."
            com.example.game.DinerStage.NEED_BATHROOM -> "VE AL BAÑO"
            com.example.game.DinerStage.WAITING_FOR_FOOD -> if (!s.sittingAtBooth) "VUELVE A TU MESA" else "ESPERA TU COMIDA"
            com.example.game.DinerStage.EATING_FOOD -> "ACCIÓN: COMER Y BEBER"
            com.example.game.DinerStage.AFTER_MEAL_CHAT,
            com.example.game.DinerStage.WAITING_KAYLA_AND_BILL -> "ESPERA LA CUENTA"
            com.example.game.DinerStage.PAYING_BILL -> "PAGA LA CUENTA ($6)"
            com.example.game.DinerStage.DONE_LEAVE -> "SAL A LA CAMPER"
        }
        SceneId.PROLOGUE_BATHROOM -> when {
            !pr.peed -> "1/4 USA EL BAÑO"
            !pr.flushed -> "2/4 BAJA LA PALANCA"
            !pr.handsWashed -> "3/4 LÁVATE LAS MANOS"
            !pr.handsDried -> "4/4 SÉCATE LAS MANOS"
            else -> "VUELVE A LA CAFETERÍA"
        }
        SceneId.PROLOGUE_DRIVE_NIGHT -> if (pr.saw802Time) "8:02 PM — IRONBARK" else "CONDUCE HACIA IRONBARK"
        SceneId.PROLOGUE_RANGER_OUTSIDE -> when {
            s.drivingInLot -> if (PrologueMaps.RANGER_PARKING_BAY.intersects(
                    com.example.game.PixelRect(s.camperLotX - 24f, s.camperLotY - 12f, 48f, 24f)
                )
            ) "ACCIÓN: BAJAR DE LA CAMPER" else "ESTACIONA EN LA GRAVA"
            !pr.sawMissingBoard -> "REVISA EL TABLERO DE AVISOS"
            !pr.talkedToChief -> "ENTRA A LA OFICINA DE BILLY"
            else -> "SIGUE EL CAMINO DE TIERRA →"
        }
        SceneId.PROLOGUE_RANGER_OFFICE -> if (!pr.talkedToChief) {
            "HABLA CON BILLY"
        } else {
            "SAL HACIA EL SENDERO"
        }
        SceneId.PROLOGUE_TRAIL_BRIDGE -> "CRUZA EL PUENTE →"
        SceneId.PROLOGUE_TRAIL_CROSSROADS -> when {
            pr.after907Return && !pr.finalDebriefDone -> "← IZQUIERDA: VOLVER A TORRE 11"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_GO_GOLD_CREEK || pr.hasBearSpray -> "→ DERECHA: GOLD CREEK TRAIL 0.4 MI"
            else -> "← IZQUIERDA: TORRE 11 (170FT)"
        }
        SceneId.PROLOGUE_TOWER_BASE -> when {
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_GENERATOR_OUTAGE -> "RECARGA EL GENERADOR P 2500"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_OUTHOUSE_PEE -> "ENTRA AL BAÑO PORTÁTIL"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> "SUBE A LA TORRE 11"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_NEED_WOOD && !pr.n3SilasHasWood -> "ENTRA AL COBERTIZO POR LEÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_TALKING -> "HABLA CON EL DESCONOCIDO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> "SUBE A LA TORRE CON LA LEÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_RETURN_RADIO_DEBRIEF -> "SUBE A LA TORRE 11 (RADIO)"
            pr.nightShiftStage == com.example.game.NightShiftStage.NEED_FIREWOOD && !pr.hasFirewood -> "ENTRA AL COBERTIZO POR LEÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_GO_GOLD_CREEK -> "← IZQUIERDA: VOLVER AL CRUCE"
            else -> "SUBE LAS ESCALERAS"
        }
        SceneId.GOLD_CREEK_TRAIL -> when {
            pr.after907Return -> "← VUELVE AL CRUCE"
            !pr.sawBearSign -> "REVISA EL CARTEL DE OSO →"
            else -> "SIGUE POR EL SENDERO →"
        }
        SceneId.CAMPSITE_NIGHT -> when {
            !pr.kaylaChatDone -> "VE A LA FOGATA"
            !pr.closedPathChecked -> "REVISA EL CAMINO CERRADO"
            !pr.hasCampPot -> "TOMA LA OLLA JUNTO A LA FOGATA"
            !pr.campPotFilled -> "LLENA LA OLLA EN LA ORILLA"
            !pr.campFireExtinguished -> "APAGA LA FOGATA CON EL AGUA"
            else -> "← REGRESA A TU TORRE"
        }
        SceneId.PROLOGUE_SHED -> {
            val hasWood = when (pr.nightShiftStage) {
                com.example.game.NightShiftStage.N3_SILAS_NEED_WOOD,
                com.example.game.NightShiftStage.N3_SILAS_EXIT_SHED -> pr.n3SilasHasWood
                com.example.game.NightShiftStage.N2_NEED_FIREWOOD -> pr.n2HasFirewood
                else -> pr.hasFirewood
            }
            if (!hasWood) "TOMA LA MADERA APILADA" else "SAL Y SUBE A LA TORRE 11"
        }
        SceneId.PROLOGUE_TOWER_STAIRS -> when (pr.nightShiftStage) {
            com.example.game.NightShiftStage.N3_SILAS_NEED_WOOD -> if (!pr.n3SilasHasWood) "BAJA AL COBERTIZO POR LEÑA" else "CAMINA HASTA LA PUERTA DE ARRIBA"
            com.example.game.NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> "ENTRA A LA TORRE CON LA LEÑA"
            com.example.game.NightShiftStage.NEED_FIREWOOD -> if (!pr.hasFirewood) "BAJA POR LAS ESCALERAS" else "CAMINA HASTA LA PUERTA DE ARRIBA"
            com.example.game.NightShiftStage.GC_GO_GOLD_CREEK -> "BAJA HASTA LA BASE DE LA TORRE"
            com.example.game.NightShiftStage.WAKE_PEE_BALCONY -> "ORINA DESDE EL BORDE DERECHO"
            com.example.game.NightShiftStage.WAKE_BINOCULARS_SHADOWS -> "MIRA CON BINOCULARES (IZQUIERDA)"
            com.example.game.NightShiftStage.WAKE_BACK_TO_BED -> "ENTRA A LA TORRE A DORMIR"
            com.example.game.NightShiftStage.DAY2_COFFEE_SIP -> "ACCIÓN: TOMAR SORBO DE CAFÉ"
            com.example.game.NightShiftStage.DAY2_TAKE_PHOTO -> "ACCIÓN: TOMAR FOTO AL PAISAJE"
            com.example.game.NightShiftStage.DAY2_FINISH_COFFEE -> "ACCIÓN: ACABARTE EL CAFÉ"
            com.example.game.NightShiftStage.DAY2_ENTER_CABIN -> "ENTRA A LA TORRE 11"
            com.example.game.NightShiftStage.DAY2_LOOK_SMOKE -> "USA BINOCULARES (BUSCAR HUMO)"
            com.example.game.NightShiftStage.N5_GENERATOR_OUTAGE -> "BAJA AL GENERADOR P 2500"
            com.example.game.NightShiftStage.N5_OUTHOUSE_PEE -> "BAJA AL BAÑO PORTÁTIL"
            com.example.game.NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> "CAMINA HASTA LA PUERTA DE ARRIBA"
            else -> "CAMINA HASTA LA PUERTA DE ARRIBA"
        }
        SceneId.TOWER_CABIN -> when {
            pr.nightShiftStage == com.example.game.NightShiftStage.CONNOR_ASK_FIRE -> "REVISA LA ESTUFA DE LEÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.NEED_FIREWOOD -> if (!pr.hasFirewood) "BAJA AL COBERTIZO POR LEÑA" else "PON LA LEÑA EN LA ESTUFA"
            pr.nightShiftStage == com.example.game.NightShiftStage.LIGHT_STOVE -> when {
                !pr.woodPlaced -> "PON LA LEÑA EN LA ESTUFA"
                !pr.hasGasCan -> "TOMA EL BIDÓN DE GASOLINA"
                !pr.gasPoured -> "ECHA GASOLINA EN LA ESTUFA"
                !pr.hasMatches -> "TOMA LOS CERILLOS"
                !s.progress.stoveLit -> "ENCIENDE LA ESTUFA"
                !pr.stoveDoorClosed -> "CIERRA LA PUERTITA DE LA ESTUFA"
                else -> "ESPERA A CONNOR"
            }
            pr.nightShiftStage == com.example.game.NightShiftStage.REPLY_REPORT -> "CONTESTA A CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.CHECK_GEAR_AND_WEATHER -> when {
                !pr.hasCompass -> "TOMA LA BRÚJULA"
                !pr.hasBinoculars -> "TOMA LOS BINOCULARES"
                !pr.windChecked -> "USA EL MEDIDOR DE AIRE"
                !pr.tempChecked -> "REVISA EL TERMÓMETRO"
                !pr.skyChecked -> "MIRA EL CIELO CON BINOCULARES"
                !pr.reportFormSubmitted -> "LLENA EL INFORME EN LA PC"
                else -> "SAL DE LA COMPUTADORA"
            }
            pr.nightShiftStage == com.example.game.NightShiftStage.CONNOR_GOODNIGHT -> "HABLA CON CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.FREE_ROAM_SLEEP -> if (s.progress.lightsOn) "APAGA LA LUZ" else "VE A DORMIR A LA CAMA"
            pr.nightShiftStage == com.example.game.NightShiftStage.ASLEEP_326 -> "3:26 AM"
            pr.nightShiftStage == com.example.game.NightShiftStage.WAKE_IN_BED -> "ACCIÓN: LEVANTARTE DE LA CAMA"
            pr.nightShiftStage == com.example.game.NightShiftStage.WAKE_CHECK_RADIO -> "REVISA LA RADIO CB"
            pr.nightShiftStage == com.example.game.NightShiftStage.WAKE_PEE_BALCONY -> "SAL POR LA PUERTA A ORINAR"
            pr.nightShiftStage == com.example.game.NightShiftStage.WAKE_BINOCULARS_SHADOWS -> "SAL Y MIRA CON BINOCULARES"
            pr.nightShiftStage == com.example.game.NightShiftStage.WAKE_BACK_TO_BED -> "VUELVE A DORMIR EN LA CAMA"
            pr.nightShiftStage == com.example.game.NightShiftStage.NOCHE_2_CARD -> "NOCHE 2"
            pr.nightShiftStage == com.example.game.NightShiftStage.DAY2_PUT_MUG -> "DEJA LA TAZA EN EL TRASTERO"
            pr.nightShiftStage == com.example.game.NightShiftStage.DAY2_CONNOR_RADIO -> "CONTESTA A CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.DAY2_LOOK_SMOKE -> "MIRA EL HUMO CON BINOCULARES"
            pr.nightShiftStage == com.example.game.NightShiftStage.DAY2_SMOKE_SPOTTED -> "HABLA CON CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_TAKE_BEAR_SPRAY -> "TOMA EL AEROSOL CONTRA OSOS"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_GO_GOLD_CREEK -> "SAL HACIA GOLD CREEK TRAIL"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_RETURN_CROSSROADS -> "← REGRESA AL CRUCE Y A TORRE 11"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_RETURN_RADIO_DEBRIEF -> "HABLA CON CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.GC_FINAL_DONE -> "BAJA POR MÁS LEÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_NEED_FIREWOOD -> if (!pr.n2HasFirewood) "BAJA AL COBERTIZO POR LEÑA" else "SUBE A LA TORRE 11"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_LIGHT_STOVE -> "AVIVA LA ESTUFA CON LA LEÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_CHECK_WEATHER -> when {
                !pr.n2WindChecked -> "MIDE EL AIRE (19 KNOTS)"
                !pr.n2TempChecked -> "MIRA EL TERMÓMETRO (46.5)"
                !pr.n2ReportSubmitted -> "PC: CLOUD · 1 · TU NOMBRE"
                else -> "SAL DE LA COMPUTADORA"
            }
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_SUBMIT_REPORT -> "PC: CLOUD · 1 · TU NOMBRE"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_COOK_FRIDGE -> "REFRIGERADOR: PREPARA LA LASAÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_PUT_IN_OVEN -> "METE LA LASAÑA AL HORNO DE LA COCINA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_WATCH_PC_VIDEOS -> when {
                !pr.n2WatchedTraining -> "PC: EMPLOYEE TRAINING.MP4"
                !pr.n2OpenedFlashDrive -> "PC: FLASH DRIVE MEDIA"
                else -> "SAL DE LA COMPUTADORA"
            }
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_CONNOR_FINAL_CALL -> "HABLA CON CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_TAKE_FROM_OVEN -> "SACA LA LASAÑA DEL HORNO DE LA COCINA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_EAT_ON_BED -> "SIÉNTATE EN LA CAMA A COMER"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_LIGHTS_OFF_SLEEP -> if (s.progress.lightsOn) "APAGA LA LUZ" else "VE A DORMIR A LA CAMA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N2_ENDING_227 -> "2:27 AM"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_WAKE_227_IN_BED -> "LEVÁNTATE DE LA CAMA (NO PRENDAS LA LUZ)"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_STAND_AVOID_LIGHT -> "MIRA LA VENTANA — NO PRENDAS LA LUZ"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_WAIT_HORNED_SHADOW -> "NO PRENDAS LA LUZ · ESPERA A QUE SE VAYA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_OPEN_DOOR_SKULL -> "ABRE LA PUERTA PRINCIPAL"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_CALL_CONNOR -> "CONTACTA A CONNOR POR LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_GO_TO_SLEEP -> "VE A DORMIR A LA CAMA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_NOCHE3_CARD -> "NOCHE 3"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_MONOLOGUE_CARD -> "NOCHE 3"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_TIME_834_CARD -> "8:34 PM"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_ENDING_834 -> "8:34 PM"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_BINOCULARS_DIRTY -> "USA Y LIMPIA TUS BINOCULARES"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SEE_FLARE -> "OBSERVA LA BENGALA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_ENTER_FOR_RADIO -> "ENTRA A LA TORRE Y USA LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_CLOSE_DOOR_FOR_HIKER -> "CIERRA LA PUERTA PRINCIPAL"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_HIKER_CALL -> "HABLA CON EL EXCURSIONISTA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_CHECK_MAP -> "PC: IRONBARK TRAIL MAP"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_HIKER_FINAL_CALL -> "REGRESA A LA RADIO (HIKER)"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_HIKER_ENDING -> "ESCUCHA LA PUERTA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_BILLY_KNOCK -> "ABRE LA PUERTA PRINCIPAL"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_BILLY_TALKING -> "HABLA CON BILLY"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_CLOSE_DOOR_AFTER_BILLY -> "CIERRA LA PUERTA PRINCIPAL"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_PLACE_SUPPLY_BOX -> "BAJA LA CAJA AL SUELO (ACCIÓN)"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_BILLY_ENDING -> "FIN ACTUAL · SUMINISTROS EN SUELO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_CHECK_WEATHER_REPORT -> when {
                !pr.n3WindChecked -> "MIDE EL AIRE (23 KNOTS)"
                !pr.n3TempChecked -> "MIRA EL TERMÓMETRO (58 °F)"
                !pr.n3ReportSubmitted -> "PC: 58 · 23 · CLOUD · 1 · JACK"
                else -> "SAL DE LA COMPUTADORA"
            }
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_LASAGNA_FRIDGE -> "REFRIGERADOR: SACA LA LASAÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_LASAGNA_MICROWAVE -> "METE LA LASAÑA AL MICROONDAS"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_MICROWAVE_WAIT -> "ESPERA O JUEGA PLAGUE.EXE EN LA PC"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_TAKE_LASAGNA -> "SACA LA LASAÑA DEL MICROONDAS"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_EAT_LASAGNA_BED -> "SIÉNTATE EN LA CAMA A COMER"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_DISH_IN_SINK -> "PON EL TRASTE EN EL LAVAMANOS"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_FINAL_UPDATE_ENDING -> "FIN HASTA LA PRÓXIMA ACTUALIZACIÓN"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_NEED_WOOD -> "BAJA AL COBERTIZO POR LEÑA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_EXIT_SHED -> "SAL DEL COBERTIZO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_TALKING -> "HABLA CON SILAS"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_PUT_WOOD_STOVE -> "PON LA LEÑA EN LA CHIMENEA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_RADIO_CALL -> "SIÉNTATE EN LA SILLA DE LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N3_SILAS_ENDING -> "APAGA LA LUZ Y VE A DORMIR"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_TURN_OFF_LIGHT_SLEEP -> if (s.progress.lightsOn) "APAGA LA LUZ" else "VE A DORMIR A LA CAMA"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_MONOLOGUE_CARD -> "TOCA PARA CONTINUAR"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_TWO_NIGHTS_CARD -> "2 NOCHES DESPUÉS"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_TIME_918_CARD -> "9:18 PM"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_CONNOR_UPDATE_CALL -> "HABLA CON CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_PC_CONSOLE_UPDATE -> if (pr.n5ConsoleUpdated) "SAL DE LA COMPUTADORA" else "PC: CONSOLE (4346084 · 5487)"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_GENERATOR_OUTAGE -> "BAJA AL GENERADOR P 2500"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_OUTHOUSE_PEE -> "VE AL BAÑO PORTÁTIL"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_CLIMB_TO_WEEK_LATER -> "SUBE A LA TORRE 11"
            pr.nightShiftStage == com.example.game.NightShiftStage.N5_ONE_WEEK_LATER_ENDING -> "TOCA PARA CONTINUAR"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_MONOLOGUE_CARD -> "TOCA PARA CONTINUAR"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_TIME_234_CARD -> "2:34 AM"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_WAKE_RADIO_LISTEN -> "ESCUCHA A CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_STAND_UP_RADIO -> if (s.lyingInBed) "LEVÁNTATE DE LA CAMA" else "VE A LA RADIO CB"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_CONNOR_RADIO_CALL -> "CONTESTA A CONNOR EN LA RADIO"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_DOOR_CONNOR_FAREWELL -> "SAL POR LA PUERTA PRINCIPAL"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_BINOCULARS_RITUAL -> "USA LOS BINOCULARES EN EL BALCÓN"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_CAMERA_RITUAL -> "TOMA UNA FOTO EN EL BALCÓN"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_HIDE_UNDER_BED -> "¡ESCÓNDETE DEBAJO DE LA CAMA!"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_ESCAPE_TOWER -> "SAL POR LA PUERTA PRINCIPAL"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_STAIRS_CHASE -> "¡CORRE Y BAJA A LA BASE!"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_BASE_HIDE_OUTHOUSE -> "¡ESCÓNDETE EN EL BAÑO PORTÁTIL!"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_BASE_RUN_CAMPER -> "¡CORRE AL CAMPER Y ESCAPA!"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_EPILOGUE_1 ||
                pr.nightShiftStage == com.example.game.NightShiftStage.FIN_EPILOGUE_2 ||
                pr.nightShiftStage == com.example.game.NightShiftStage.FIN_EPILOGUE_3 -> "EPÍLOGO"
            pr.nightShiftStage == com.example.game.NightShiftStage.FIN_DRIVE_CREDITS ||
                pr.nightShiftStage == com.example.game.NightShiftStage.FIN_BY_CARD ||
                pr.nightShiftStage == com.example.game.NightShiftStage.FIN_THE_END_MENU -> "FINAL"
            else -> when (pr.towerArrivalStage) {
                com.example.game.TowerArrivalStage.LIGHTS_OFF -> "ENCIENDE LA LUZ"
                com.example.game.TowerArrivalStage.DROP_SUITCASE -> "DEJA LA MALETA JUNTO A LA CAMA"
                com.example.game.TowerArrivalStage.CLOSE_DOOR -> "CIERRA LA PUERTA"
                com.example.game.TowerArrivalStage.SIT_RADIO_STATIC -> "USA LA RADIO EN EL ESCRITORIO"
                com.example.game.TowerArrivalStage.COMPUTER_UPDATE -> "ACTUALIZA LA COMPUTADORA A RAINBOW 98"
                com.example.game.TowerArrivalStage.FIND_PASSWORD -> "BUSCA LA CLAVE EN EL PIZARRÓN"
                com.example.game.TowerArrivalStage.COMPUTER_LOGIN -> "ESCRIBE LA CLAVE EN LA PC"
                com.example.game.TowerArrivalStage.RAINBOW_OS -> "REVISA RAINBOW OS Y SAL DE LA PC"
                com.example.game.TowerArrivalStage.CONNOR_CALL -> "HABLA CON CONNOR POR RADIO"
                com.example.game.TowerArrivalStage.DONE_LOCKED -> "REVISA LA ESTUFA DE LEÑA"
            }
        }
    }
}

@Composable
private fun RoutineIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, done: Boolean) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (done) MossGreen.copy(alpha = 0.95f) else Color(0xFF4F5E70),
        modifier = Modifier.size(16.dp)
    )
}
