package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AppLanguage
import com.example.game.AspectRatioMode
import com.example.game.AudioProfile
import com.example.game.ControlMode
import com.example.game.GameSettings
import com.example.game.GameStrings
import com.example.game.InventoryItem
import com.example.game.ShaderQuality
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ForestTeal
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NightInk
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.RadioCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanelSolid

@Composable
fun PauseMenuOverlay(
    language: AppLanguage,
    onResume: () -> Unit,
    onOptions: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit
) {
    val s = remember(language) { GameStrings.of(language) }
    ModalBackdrop {
        PixelPanelCard(title = s.pauseTitle, maxWidth = 310) {
            MenuActionButton(
                label = s.resume,
                primary = true,
                onClick = onResume,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pause_resume_button")
            )
            MenuActionButton(
                label = s.options,
                primary = false,
                onClick = onOptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pause_options_button")
            )
            MenuActionButton(
                label = s.restart,
                primary = false,
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pause_restart_button")
            )
            MenuActionButton(
                label = s.mainMenu,
                primary = false,
                onClick = onMainMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pause_main_menu_button")
            )
        }
    }
}

@Composable
fun OptionsPanelOverlay(
    settings: GameSettings,
    onUpdate: ((GameSettings) -> GameSettings) -> Unit,
    onClose: () -> Unit
) {
    val s = remember(settings.language) { GameStrings.of(settings.language) }
    ModalBackdrop {
        PixelPanelCard(title = s.optionsTitle, maxWidth = 480) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 216.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionLabel(s.languageSection)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        ModeChip(
                            label = lang.label.uppercase(),
                            selected = settings.language == lang,
                            onClick = { onUpdate { it.copy(language = lang) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                SectionLabel(s.audioSection)
                SettingSliderRow(
                    label = s.masterVol,
                    value = settings.masterVolume,
                    onValueChange = { v -> onUpdate { it.copy(masterVolume = v) } }
                )
                SettingSliderRow(
                    label = s.sfxVol,
                    value = settings.sfxVolume,
                    onValueChange = { v -> onUpdate { it.copy(sfxVolume = v) } }
                )
                SettingSliderRow(
                    label = s.ambientVol,
                    value = settings.ambientVolume,
                    onValueChange = { v -> onUpdate { it.copy(ambientVolume = v) } }
                )

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                SectionLabel(s.audioProfileLabel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AudioProfile.entries.forEach { profile ->
                        ModeChip(
                            label = profile.label,
                            selected = settings.audioProfile == profile,
                            onClick = { onUpdate { it.copy(audioProfile = profile) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                SectionLabel(s.controlsSection)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModeChip(
                        label = s.dpadLabel,
                        selected = settings.controlMode == ControlMode.DPAD,
                        onClick = { onUpdate { it.copy(controlMode = ControlMode.DPAD) } },
                        modifier = Modifier.weight(1f)
                    )
                    ModeChip(
                        label = s.joystickLabel,
                        selected = settings.controlMode == ControlMode.JOYSTICK,
                        onClick = { onUpdate { it.copy(controlMode = ControlMode.JOYSTICK) } },
                        modifier = Modifier.weight(1f)
                    )
                }
                SettingSwitchRow(
                    label = s.showTouchControlsLabel,
                    checked = settings.showTouchControls,
                    onCheckedChange = { c -> onUpdate { it.copy(showTouchControls = c) } }
                )
                SettingSliderRow(
                    label = s.controlsOpacity,
                    value = settings.controlsOpacity,
                    valueRange = 0.35f..1f,
                    onValueChange = { v -> onUpdate { it.copy(controlsOpacity = v) } }
                )

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                SectionLabel(s.displaySection)
                Text(
                    text = s.aspectRatioLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AspectRatioMode.entries.forEach { ratio ->
                        ModeChip(
                            label = ratio.label,
                            selected = settings.aspectRatioMode == ratio,
                            onClick = { onUpdate { it.copy(aspectRatioMode = ratio) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    text = s.shaderQualityLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShaderQuality.entries.forEach { q ->
                        ModeChip(
                            label = q.label,
                            selected = settings.shaderQuality == q,
                            onClick = { onUpdate { it.copy(shaderQuality = q) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                SectionLabel(s.visualSection)
                SettingSwitchRow(
                    label = s.vhsFilter,
                    checked = settings.vhsFilterEnabled,
                    onCheckedChange = { c -> onUpdate { it.copy(vhsFilterEnabled = c) } }
                )
                SettingSwitchRow(
                    label = s.haptics,
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { c -> onUpdate { it.copy(hapticsEnabled = c) } }
                )
                SettingSwitchRow(
                    label = s.ambientSubtitles,
                    checked = settings.ambientSubtitlesEnabled,
                    onCheckedChange = { c -> onUpdate { it.copy(ambientSubtitlesEnabled = c) } }
                )
                SettingSwitchRow(
                    label = s.storyHelp,
                    checked = settings.storyHelpEnabled,
                    onCheckedChange = { c -> onUpdate { it.copy(storyHelpEnabled = c) } }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            MenuActionButton(
                label = s.back,
                primary = true,
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("options_close_button")
            )
        }
    }
}

@Composable
fun InventoryOverlay(
    language: AppLanguage,
    items: List<InventoryItem>,
    onSelectItem: (String) -> Unit,
    onUseItem: (String) -> Unit,
    onUnequipItem: () -> Unit = {},
    onDropItem: (String) -> Unit,
    onToggleFlashlight: () -> Unit,
    onClose: () -> Unit
) {
    val s = remember(language) { GameStrings.of(language) }
    ModalBackdrop {
        PixelPanelCard(title = s.inventoryTitle, maxWidth = 520) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEach { item ->
                    val isSelected = item.selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isSelected) Color(0xFF1A2633) else Color(0xFF0E141C),
                                RoundedCornerShape(3.dp)
                            )
                            .border(
                                if (isSelected) 2.dp else 1.5.dp,
                                when {
                                    isSelected -> AmberBright
                                    item.active -> AmberGlow.copy(alpha = 0.8f)
                                    else -> SlateBorder
                                },
                                RoundedCornerShape(3.dp)
                            )
                            .clickable { onSelectItem(item.id) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("inventory_item_${item.id}"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.name.uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = if (isSelected || item.active) AmberBright else ParchmentText,
                                        fontSize = 12.sp
                                    )
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .background(AmberGlow, RoundedCornerShape(2.dp))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "EN MANO",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = NightInk,
                                                fontSize = 8.sp
                                            )
                                        )
                                    }
                                }
                            }
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MutedSlateText,
                                    fontSize = 14.sp
                                )
                            )
                        }
                        if (isSelected && item.id != "flashlight") {
                            Surface(
                                onClick = onUnequipItem,
                                shape = RoundedCornerShape(3.dp),
                                color = Color(0xFF283444),
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("unequip_item_${item.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 9.dp)
                                ) {
                                    Text(
                                        text = "NO USAR",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ParchmentText,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                        }
                        if (item.id == "flashlight") {
                            Surface(
                                onClick = onToggleFlashlight,
                                shape = RoundedCornerShape(3.dp),
                                color = if (item.active) AmberGlow else ForestTeal,
                                border = BorderStroke(1.dp, if (item.active) AmberBright else RadioCyan),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = if (item.active) s.turnOff else s.turnOn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (item.active) NightInk else ParchmentText,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        } else if (item.usable) {
                            Surface(
                                onClick = { onUseItem(item.id) },
                                shape = RoundedCornerShape(3.dp),
                                color = ForestTeal,
                                border = BorderStroke(1.dp, RadioCyan),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("use_item_${item.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = "USAR",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ParchmentText,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }
                        if (item.droppable) {
                            Surface(
                                onClick = { onDropItem(item.id) },
                                shape = RoundedCornerShape(3.dp),
                                color = Color(0xFF3A2322),
                                border = BorderStroke(1.dp, Color(0xFFD9726A)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("drop_item_${item.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 9.dp)
                                ) {
                                    Text(
                                        text = "SOLTAR",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFFFFCFCB),
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
            MenuActionButton(
                label = s.back,
                primary = true,
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun CreditsOverlay(language: AppLanguage, onClose: () -> Unit) {
    val s = remember(language) { GameStrings.of(language) }
    ModalBackdrop {
        PixelPanelCard(title = s.creditsTitle, maxWidth = 390) {
            Text(
                text = s.creditsLine1,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp)
            )
            Text(
                text = s.creditsLine2,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlateText, fontSize = 17.sp)
            )
            Text(
                text = s.creditsLine3,
                style = MaterialTheme.typography.bodyMedium.copy(color = AmberBright, fontSize = 17.sp)
            )
            MenuActionButton(
                label = s.back,
                primary = true,
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ExitConfirmOverlay(
    language: AppLanguage,
    onConfirmExit: () -> Unit,
    onCancel: () -> Unit
) {
    val s = remember(language) { GameStrings.of(language) }
    ModalBackdrop {
        PixelPanelCard(title = s.exitTitle, maxWidth = 320) {
            Text(
                text = s.exitMessage,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlateText, fontSize = 17.sp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuActionButton(
                    label = s.cancel,
                    primary = false,
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                )
                MenuActionButton(
                    label = s.exit,
                    primary = true,
                    onClick = onConfirmExit,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ModalBackdrop(content: @Composable () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8080D14))
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun PixelPanelCard(
    title: String,
    maxWidth: Int,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth.dp)
            .background(SlatePanelSolid, RoundedCornerShape(4.dp))
            .border(2.dp, AmberGlow.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = AmberBright,
                fontSize = 19.sp
            )
        )
        content()
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            color = AmberGlow,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp
        )
    )
}

@Composable
private fun SettingSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 17.sp))
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(color = AmberBright)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = AmberBright,
                activeTrackColor = AmberGlow,
                inactiveTrackColor = SlateBorder
            ),
            modifier = Modifier.height(34.dp)
        )
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 17.sp),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NightInk,
                checkedTrackColor = AmberGlow,
                uncheckedThumbColor = MutedSlateText,
                uncheckedTrackColor = Color(0xFF1F2A38)
            )
        )
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(3.dp),
        color = if (selected) AmberGlow else Color(0xFF0E141C),
        border = BorderStroke(1.5.dp, if (selected) AmberBright else SlateBorder),
        modifier = modifier
            .height(48.dp)
            .tvFocusHighlight(cornerRadius = 3.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (selected) NightInk else ParchmentText,
                    fontSize = 11.sp
                )
            )
        }
    }
}
