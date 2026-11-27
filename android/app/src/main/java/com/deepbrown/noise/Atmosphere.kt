package com.deepbrown.noise

import android.animation.ValueAnimator
import android.app.ActivityManager
import android.content.Context
import android.os.PowerManager
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.isActive
import kotlin.math.sqrt

/** Effects are chosen from the device and the system's motion preference. */
enum class VisualTier { Full, Lite }

internal fun chooseVisualTier(
    isLowRam: Boolean,
    powerSave: Boolean,
    animatorsEnabled: Boolean,
): VisualTier = if (isLowRam || powerSave || !animatorsEnabled) VisualTier.Lite else VisualTier.Full

internal fun shouldDowngradeVisuals(
    totalFrameNanos: Long,
    frames: Int,
    thresholdNanos: Long = 28_000_000L,
): Boolean = frames > 0 && totalFrameNanos / frames > thresholdNanos

@Composable
fun rememberVisualTier(): MutableState<VisualTier> {
    val context = LocalContext.current
    return remember(context) {
        val activity = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        mutableStateOf(
            chooseVisualTier(
                isLowRam = activity.isLowRamDevice,
                powerSave = power.isPowerSaveMode,
                animatorsEnabled = ValueAnimator.areAnimatorsEnabled(),
            ),
        )
    }
}

/** One smoothed frame of sound + time, shared by every living surface. */
data class AudioVisuals(
    val level: Float = 0f,
    val sub: Float = 0f,
    val low: Float = 0f,
    val mid: Float = 0f,
    val air: Float = 0f,
    val phase: Float = 0f,
)

/**
 * Samples the existing scope and the new spectral bands at 20 or 30 fps.
 * Only a small snapshot is published; the audio thread never waits for Compose.
 * In Full, a slow window of raw frame times can ask the screen to drop to Lite.
 */
@Composable
fun rememberAudioVisuals(
    scope: () -> FloatArray?,
    bands: () -> FloatArray?,
    playing: Boolean,
    tier: VisualTier,
    onJank: () -> Unit = {},
): State<AudioVisuals> {
    val visuals = remember { mutableStateOf(AudioVisuals()) }
    val currentScope by rememberUpdatedState(scope)
    val currentBands by rememberUpdatedState(bands)
    val currentOnJank by rememberUpdatedState(onJank)
    val frameBudget = if (tier == VisualTier.Lite) 50_000_000L else 33_000_000L

    LaunchedEffect(playing, tier) {
        if (!playing) {
            visuals.value = visuals.value.copy(level = 0f, sub = 0f, low = 0f, mid = 0f, air = 0f)
            return@LaunchedEffect
        }
        var last = 0L
        var lastFrame = 0L
        var frameTotal = 0L
        var frameCount = 0
        var phase = visuals.value.phase
        var level = visuals.value.level
        var sub = visuals.value.sub
        var low = visuals.value.low
        var mid = visuals.value.mid
        var air = visuals.value.air
        while (isActive) {
            withFrameNanos { now ->
                if (tier == VisualTier.Full && lastFrame != 0L) {
                    val frameDt = now - lastFrame
                    if (frameDt in 1..200_000_000L) {
                        frameTotal += frameDt
                        frameCount++
                        if (frameCount >= 60) {
                            if (shouldDowngradeVisuals(frameTotal, frameCount)) currentOnJank()
                            frameTotal = 0L
                            frameCount = 0
                        }
                    } else {
                        frameTotal = 0L
                        frameCount = 0
                    }
                }
                lastFrame = now
                if (now - last < frameBudget) return@withFrameNanos
                val dt = if (last == 0L) 0f else (now - last) / 1_000_000_000f
                last = now

                val data = currentScope()
                val target = if (data != null && data.isNotEmpty()) {
                    var sum = 0.0
                    for (v in data) sum += v.toDouble() * v
                    (sqrt(sum / data.size) * 3.8).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }
                level = approach(level, target, attack = 0.34f, release = 0.09f)

                val spectrum = currentBands()
                if (spectrum != null && spectrum.size >= 4) {
                    sub = approach(sub, spectrum[0], 0.30f, 0.08f)
                    low = approach(low, spectrum[1], 0.32f, 0.08f)
                    mid = approach(mid, spectrum[2], 0.34f, 0.08f)
                    air = approach(air, spectrum[3], 0.36f, 0.10f)
                } else {
                    sub = approach(sub, level * 0.62f, 0.30f, 0.08f)
                    low = approach(low, level * 0.82f, 0.32f, 0.08f)
                    mid = approach(mid, level * 0.58f, 0.34f, 0.08f)
                    air = approach(air, level * 0.32f, 0.36f, 0.10f)
                }

                phase = (phase + dt / Motion.BreathSeconds) % 1f
                visuals.value = AudioVisuals(level, sub, low, mid, air, phase)
            }
        }
    }
    return visuals
}

private fun approach(value: Float, target: Float, attack: Float, release: Float): Float =
    value + (target - value) * if (target > value) attack else release

/** The room light behind the app. Static, cheap, and drawn once per colour. */
fun DrawScope.drawLivingLight(color: Color, tier: VisualTier) {
    val w = size.width
    val h = size.height
    val primaryRadius = h * 0.92f
    drawCircle(
        brush = Brush.radialGradient(
            0f to color.copy(alpha = 0.18f),
            0.44f to color.copy(alpha = 0.06f),
            1f to Color.Transparent,
            center = Offset(w * 0.30f, h * 0.83f),
            radius = primaryRadius,
        ),
        center = Offset(w * 0.30f, h * 0.83f),
        radius = primaryRadius,
    )

    if (tier == VisualTier.Full) {
        val secondaryRadius = h * 0.56f
        drawCircle(
            brush = Brush.radialGradient(
                0f to color.copy(alpha = 0.07f),
                1f to Color.Transparent,
                center = Offset(w * 0.83f, h * 0.20f),
                radius = secondaryRadius,
            ),
            center = Offset(w * 0.83f, h * 0.20f),
            radius = secondaryRadius,
        )
    }

    val poolRadius = w * 0.72f
    drawCircle(
        brush = Brush.radialGradient(
            0f to color.copy(alpha = 0.10f),
            1f to Color.Transparent,
            center = Offset(w * 0.18f, h * 0.97f),
            radius = poolRadius,
        ),
        center = Offset(w * 0.18f, h * 0.97f),
        radius = poolRadius,
    )
}

/** Kept tiny so the aura can be placed without another wrapper. */
@Composable
fun LivingAura(
    color: Color,
    tier: VisualTier,
    playing: Boolean,
    modifier: Modifier = Modifier,
) {
    if (playing && tier == VisualTier.Full) {
        val transition = rememberInfiniteTransition(label = "aura breath")
        val breath by transition.animateFloat(
            initialValue = 0.97f,
            targetValue = 1.03f,
            animationSpec = infiniteRepeatable(
                animation = tween((Motion.BreathSeconds * 1000).toInt(), easing = Motion.EaseInOut),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "aura breath value",
        )
        androidx.compose.foundation.Canvas(
            modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = breath
                    scaleY = breath
                    alpha = 0.94f + (breath - 0.97f) * 0.35f
                },
        ) {
            drawLivingLight(color, tier)
        }
    } else {
        androidx.compose.foundation.Canvas(modifier.fillMaxSize()) {
            drawLivingLight(color, tier)
        }
    }
}
