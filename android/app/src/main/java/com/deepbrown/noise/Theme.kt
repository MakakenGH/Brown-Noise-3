package com.deepbrown.noise

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* Night Lamp: an espresso ground, warm paper text, brass controls, and four
 * muted noise pigments that behave as light rather than as a UI theme. */
val Ground = Color(0xFF17110E)
val GroundDeep = Color(0xFF120D0A)
val Bg = Ground
val Surface = Color(0xFF1E1611)
val SurfaceHigh = Color(0xFF241A15)
val SurfaceHigher = Color(0xFF2A1D15)
val Hairline = Color(0x1AF4EBDD)
val OnSurface = Color(0xFFF4EBDD)
val OnSurfaceVariant = Color(0xFFC9B6A0)
val LabelMuted = Color(0xFFA08A74)
val Track = GroundDeep

val Ink = Color(0xFF2B1B10)
val Brass = Color(0xFFE3B77F)
val BrassInk = Ink

/* Temporary aliases for the old surfaces while Tasks 2–8 replace them. */
val GlassTop = Surface
val GlassBottom = Surface
val GlassRim = Hairline
val GlassChip = SurfaceHigh
val SheetGlow = SurfaceHigh
val SolidSurface = SurfaceHigh
val SolidTop = SurfaceHigher
val SolidSecondary = SurfaceHigher
val SolidRim = Hairline
val Scrim = Color(0x80000000)
val ControlRecess = GroundDeep
val ControlDot = Color(0x66C9B6A0)
val ControlDotMajor = Color(0xA3C9B6A0)
val DangerPanelTop = Color(0xFF3B1D18)
val Danger = Color(0xFFD98B7D)
val DangerInk = Color(0xFFFFDAD2)
val DangerSurface = Color(0xFF2A1512)

val WhiteNoise = Color(0xFFEFE3D2)
val BrownNoise = Color(0xFFC98B62)
val PinkNoise = Color(0xFFD5A1A1)
val GreenNoise = Color(0xFF9FB38C)
val NeutralAura = Color(0xFF8A7A64)

/** Saved sounds get a brighter or darker orb depending on their depth. */
fun soundOrbColor(base: Color, deep: Float): Color {
    val d = deep.coerceIn(0f, 1f)
    val lifted = lerp(base, Color.White, 0.20f * (1f - d))
    return lerp(lifted, Color.Black, 0.30f * d)
}

val NoiseColor.dot: Color
    get() = when (this) {
        NoiseColor.WHITE -> WhiteNoise
        NoiseColor.BROWN -> BrownNoise
        NoiseColor.PINK -> PinkNoise
        NoiseColor.GREEN -> GreenNoise
    }

val Fraunces = FontFamily(
    Font(R.font.fraunces_regular, FontWeight.Normal),
)

val FrauncesDisplay = FontFamily(
    Font(R.font.fraunces_display, FontWeight.Normal),
)

val DmSans = FontFamily(
    Font(R.font.dmsans_regular, FontWeight.Normal),
    Font(R.font.dmsans_medium, FontWeight.Medium),
    Font(R.font.dmsans_semibold, FontWeight.SemiBold),
)

/** Shared motion language: one press, one quiet state change, one slow breath. */
object Motion {
    const val PressMs = 90
    const val StateMs = 220
    const val EnterMs = 320
    const val ExitMs = 200
    const val BloomMs = 700
    const val BreathSeconds = 8f
    const val AmbientSeconds = 18f // kept until the aura rewrite in Task 7

    val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val EaseInOut = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
    val Sheet = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
}

/** Tabular figures for slider values and percentages. */
val Numeric = TextStyle(
    fontFamily = DmSans,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum",
    fontSize = 12.5.sp,
)

private val AppTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = Fraunces,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
    ),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ColorsOfNoiseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = OnSurface,
            onPrimary = Ink,
            background = Bg,
            onBackground = OnSurface,
            surface = Surface,
            onSurface = OnSurface,
            surfaceVariant = SurfaceHigh,
            onSurfaceVariant = OnSurfaceVariant,
            outline = Hairline,
            outlineVariant = Track,
            error = Danger,
            onError = DangerInk,
        ),
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
