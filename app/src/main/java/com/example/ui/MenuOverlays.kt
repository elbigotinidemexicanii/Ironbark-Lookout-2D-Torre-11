package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ControlMode
import com.example.game.GameSettings
import com.example.game.InventoryItem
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
    onResume: () -> Unit,
    onOptions: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit
) {
    ModalBackdrop {
        PixelPanelCard(title = stringResource(R.string.pause_title), maxWidth = 310) {
            MenuActionButton(
                label = stringResource(R.string.pause_resume),
                primary = true,
                onClick = onResume,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pause_resume_button")
            )
            MenuActionButton(
                label = stringResource(R.string.menu_options),
                primary = false,
                onClick = onOptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pause_options_button")
            )
            MenuActionButton(
                label = stringResource(R.string.pause_restart),
                primary = false,
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pause_restart_button")
            )
            MenuActionButton(
                label = stringResource(R.string.pause_main_menu),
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
    ModalBackdrop {
        PixelPanelCard(title = stringResource(R.string.options_title), maxWidth = 480) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 210.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionLabel("AUDIO")
                SettingSliderRow(
                    label = "Volumen General",
                    value = settings.masterVolume,
                    onValueChange = { v -> onUpdate { it.copy(masterVolume = v) } }
                )
                SettingSliderRow(
                    label = "Efectos (SFX)",
                    value = settings.sfxVolume,
                    onValueChange = { v -> onUpdate { it.copy(sfxVolume = v) } }
                )
                SettingSliderRow(
                    label = "Ambiente",
                    value = settings.ambientVolume,
                    onValueChange = { v -> onUpdate { it.copy(ambientVolume = v) } }
                )

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                SectionLabel("CONTROLES TÁCTILES")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModeChip(
                        label = "D-PAD EN CRUZ",
                        selected = settings.controlMode == ControlMode.DPAD,
                        onClick = { onUpdate { it.copy(controlMode = ControlMode.DPAD) } },
                        modifier = Modifier.weight(1f)
                    )
                    ModeChip(
                        label = "JOYSTICK VIRTUAL",
                        selected = settings.controlMode == ControlMode.JOYSTICK,
                        onClick = { onUpdate { it.copy(controlMode = ControlMode.JOYSTICK) } },
                        modifier = Modifier.weight(1f)
                    )
                }
                SettingSliderRow(
                    label = "Opacidad Controles",
                    value = settings.controlsOpacity,
                    valueRange = 0.35f..1f,
                    onValueChange = { v -> onUpdate { it.copy(controlsOpacity = v) } }
                )

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                SectionLabel("VISUAL Y ACCESIBILIDAD")
                SettingSwitchRow(
                    label = "Filtro VHS / Grano CRT",
                    checked = settings.vhsFilterEnabled,
                    onCheckedChange = { c -> onUpdate { it.copy(vhsFilterEnabled = c) } }
                )
                SettingSwitchRow(
                    label = "Vibración Háptica",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { c -> onUpdate { it.copy(hapticsEnabled = c) } }
                )
                SettingSwitchRow(
                    label = "Subtítulos Ambientales",
                    checked = settings.ambientSubtitlesEnabled,
                    onCheckedChange = { c -> onUpdate { it.copy(ambientSubtitlesEnabled = c) } }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            MenuActionButton(
                label = stringResource(R.string.options_back),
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
    items: List<InventoryItem>,
    onToggleFlashlight: () -> Unit,
    onClose: () -> Unit
) {
    ModalBackdrop {
        PixelPanelCard(title = "INVENTARIO · TORRE 11", maxWidth = 420) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0E141C), RoundedCornerShape(3.dp))
                            .border(
                                1.5.dp,
                                if (item.active) AmberGlow.copy(alpha = 0.8f) else SlateBorder,
                                RoundedCornerShape(3.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name.uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = if (item.active) AmberBright else ParchmentText,
                                    fontSize = 13.sp
                                )
                            )
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MutedSlateText,
                                    fontSize = 16.sp
                                )
                            )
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
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = if (item.active) "APAGAR" else "ENCENDER",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (item.active) NightInk else ParchmentText
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
            MenuActionButton(
                label = stringResource(R.string.options_back),
                primary = true,
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun CreditsOverlay(onClose: () -> Unit) {
    ModalBackdrop {
        PixelPanelCard(title = "CRÉDITOS", maxWidth = 390) {
            Text(
                text = "Ironbark Lookout 2D — Prototipo inicial basado en el GDD de adaptación móvil.",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp)
            )
            Text(
                text = "Estilo visual: 2D Top-Down pixel-perfect (480×270 escalado sin suavizado), inspirado en RPG Maker y To the Moon.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlateText, fontSize = 17.sp)
            )
            Text(
                text = "Alcance actual: Cabina interior de la Torre 11, movimiento táctil, interacción, subtítulos obligatorios, audio procedural y menú/pausa.",
                style = MaterialTheme.typography.bodyMedium.copy(color = AmberBright, fontSize = 17.sp)
            )
            MenuActionButton(
                label = stringResource(R.string.options_back),
                primary = true,
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ExitConfirmOverlay(
    onConfirmExit: () -> Unit,
    onCancel: () -> Unit
) {
    ModalBackdrop {
        PixelPanelCard(title = "¿SALIR DEL JUEGO?", maxWidth = 320) {
            Text(
                text = "Tu progreso en la cabina se guarda automáticamente.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlateText, fontSize = 17.sp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuActionButton(
                    label = "CANCELAR",
                    primary = false,
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                )
                MenuActionButton(
                    label = "SALIR",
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
        modifier = modifier.height(48.dp)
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
