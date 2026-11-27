package com.deepbrown.noise

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The one player used above the home list and in the editor.
 * The orb is the only meter; the switch carries the sleep-timer ring.
 */
@Composable
fun PlayerBar(
    title: String,
    subtitle: String,
    accent: Color,
    orbColor: Color,
    playing: Boolean,
    starting: Boolean,
    timerRemainingMs: Long,
    timerTotalMs: Long,
    statusText: String?,
    visuals: State<AudioVisuals>,
    onOpen: (() -> Unit)?,
    onToggle: () -> Unit,
    onOpenTimer: () -> Unit,
    modifier: Modifier = Modifier,
    playDescription: String = "Play",
    pauseDescription: String = "Pause",
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(20.dp)
    val cardAccent by animateColorAsState(
        targetValue = accent,
        animationSpec = tween(500, easing = Motion.EaseOut),
        label = "player accent",
    )
    val animatedOrb by animateColorAsState(
        targetValue = orbColor,
        animationSpec = tween(500, easing = Motion.EaseOut),
        label = "player orb",
    )
    val readout = if (starting) "Starting…" else playerReadout(timerRemainingMs, statusText)
    val ringProgress by animateFloatAsState(
        targetValue = timerProgress(timerRemainingMs, timerTotalMs),
        animationSpec = tween(400, easing = Motion.EaseOut),
        label = "timer ring",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .shadow(10.dp, shape, clip = false, ambientColor = Color.Black, spotColor = Color.Black)
            .floatingFill(shape, cardAccent)
            .border(1.dp, cardAccent.copy(alpha = 0.26f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onOpen != null) {
                        Modifier
                            .pressable(scale = 0.995f, onClick = onOpen)
                            .semantics {
                                contentDescription = "Open $title"
                                role = Role.Button
                            }
                    } else {
                        Modifier
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .drawBehind {
                        val level = visuals.value.level.coerceIn(0f, 1f)
                        val halo = size.minDimension * (0.58f + level * 0.08f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    cardAccent.copy(alpha = 0.24f + level * 0.05f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = halo,
                            ),
                            radius = halo,
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                ColorOrb(color = animatedOrb, size = 42.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = Fraunces,
                    fontSize = 19.sp,
                    lineHeight = 24.sp,
                    color = OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = subtitle,
                        fontFamily = DmSans,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (readout != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .widthIn(min = 48.dp)
                                .pressable(scale = 0.98f, onClick = onOpenTimer)
                                .semantics {
                                    contentDescription = "Playback settings"
                                    role = Role.Button
                                }
                                .padding(horizontal = 2.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = readout,
                                style = Numeric,
                                fontSize = 12.5.sp,
                                color = if (timerRemainingMs > 0) Brass else OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.width(4.dp))

        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (timerRemainingMs > 0) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(
                        color = OnSurface.copy(alpha = 0.55f),
                        startAngle = -90f,
                        sweepAngle = 360f * ringProgress,
                        useCenter = false,
                        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - 4.dp.toPx(),
                            size.height - 4.dp.toPx(),
                        ),
                        style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .pressable(scale = 0.90f) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggle()
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(cardAccent.copy(alpha = 0.98f), cardAccent),
                        ),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .semantics {
                        contentDescription = if (playing) pauseDescription else playDescription
                        role = Role.Button
                    },
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(playing, animationSpec = tween(180), label = "play state") { isPlaying ->
                    PlayPauseIcon(isPlaying, Ink, 18.dp)
                }
            }
        }
    }
}
