package com.deepbrown.noise

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = Ground,
        scrimColor = Color.Black.copy(alpha = 0.50f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetHandle() },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SurfaceHigh, Ground),
                    ),
                ),
        ) {
            content()
        }
    }
}

@Composable
fun SoundSettingsSheet(
    sound: SavedSound,
    onEdit: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    Sheet(onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ColorOrb(sound.color.dot, 44.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    SheetTitle(sound.name)
                    SheetSubtitle(noiseSubtitle(sound.color.label))
                }
            }
            Spacer(Modifier.height(22.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .paperPanel(RoundedCornerShape(20.dp)),
            ) {
                ActionRow(
                    label = "Edit sound",
                    icon = { MusicNoteIcon(OnSurface, 20.dp) },
                    onClick = onEdit,
                )
                HairlineDivider(startPadding = 50.dp)
                ActionRow(
                    label = "Rename",
                    icon = { Icon(Icons.Default.Edit, null, tint = OnSurface, modifier = Modifier.size(20.dp)) },
                    onClick = onRename,
                )
            }

            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(DangerPanelTop, DangerSurface),
                        ),
                    )
                    .border(1.dp, Danger.copy(alpha = 0.30f), RoundedCornerShape(20.dp)),
            ) {
                ActionRow(
                    label = "Delete sound",
                    icon = { Icon(Icons.Default.Delete, null, tint = DangerInk, modifier = Modifier.size(20.dp)) },
                    onClick = onDelete,
                    content = DangerInk,
                )
            }
        }
    }
}

@Composable
fun NameSheet(
    title: String,
    initial: String,
    placeholder: String,
    confirmLabel: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    Sheet(onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SheetTitle(title)
            SheetSubtitle("A name makes it easy to find in your collection.")
            NameField(
                value = value,
                onValueChange = { value = it },
                placeholder = placeholder,
                selectAllOnFocus = initial.isNotEmpty(),
                autoFocus = true,
                focusRequester = focusRequester,
                onSubmit = {
                    if (value.isNotBlank()) onSave(value.trim())
                },
            )
            PrimaryButton(
                text = confirmLabel,
                enabled = value.isNotBlank(),
                onClick = { onSave(value.trim()) },
            )
        }
    }
}

@Composable
fun PlaybackSettingsSheet(
    volume: Float,
    timerMin: Int,
    fadeInSec: Int,
    fadeOutSec: Int,
    onVolume: (Float) -> Unit,
    onTimer: (Int) -> Unit,
    onFadeIn: (Int) -> Unit,
    onFadeOut: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    Sheet(onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        ) {
            SheetTitle("Playback")
            Spacer(Modifier.height(4.dp))
            SheetSubtitle("Level, timer and how the sound enters and leaves.")
            Spacer(Modifier.height(20.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .paperPanel(RoundedCornerShape(20.dp)),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Volume",
                            fontFamily = DmSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = OnSurface,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${(volume * 100).roundToInt()}%",
                            style = Numeric,
                            fontSize = 12.5.sp,
                            color = OnSurfaceVariant,
                        )
                    }
                    SliderTrack(value = volume, onChange = onVolume, contentDescription = "Volume")
                }
                HairlineDivider(startPadding = 18.dp)
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Text(
                        "Sleep timer",
                        fontFamily = DmSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = OnSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    ChoiceChipRow(
                        options = listOf(0 to "Off", 15 to "15 min", 30 to "30 min", 60 to "1 hour", 120 to "2 hours"),
                        selected = timerMin,
                        onSelect = onTimer,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Fades",
                fontFamily = DmSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = OnSurface,
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .paperPanel(RoundedCornerShape(20.dp)),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Text(
                        "Fade in",
                        fontFamily = DmSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = OnSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    ChoiceChipRow(
                        options = listOf(0 to "Off", 1 to "1 s", 2 to "2 s", 5 to "5 s"),
                        selected = fadeInSec,
                        onSelect = onFadeIn,
                    )
                }
                HairlineDivider(startPadding = 18.dp)
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Text(
                        "Sleep fade",
                        fontFamily = DmSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = OnSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    ChoiceChipRow(
                        options = listOf(30 to "30 s", 60 to "1 min", 300 to "5 min", 600 to "10 min", 1200 to "20 min"),
                        selected = fadeOutSec,
                        onSelect = onFadeOut,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoiceChipRow(
    options: List<Pair<Int, String>>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { (value, label) ->
            val active = selected == value
            val shape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .semantics {
                        contentDescription = label
                        this.selected = active
                        role = Role.RadioButton
                    }
                    .pressable(scale = 0.94f) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(value)
                    }
                    .then(
                        if (active) {
                            Modifier
                                .clip(shape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(lerp(OnSurface, Color.White, 0.10f), OnSurface),
                                    ),
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
                        } else {
                            Modifier.paperChip(shape)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (active) Ink else OnSurfaceVariant,
                )
            }
        }
    }
}
