package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.BackgroundTheme

@Immutable
data class PawFocusColors(
    val canvasTop: Color,
    val canvasBottom: Color,
    val outline: Color,
    val outlineSoft: Color,
    val dustyPink: Color,
    val dustyPinkSoft: Color,
    val peach: Color,
    val peachSoft: Color,
    val butterYellow: Color,
    val butterYellowSoft: Color,
    val lavender: Color,
    val lavenderSoft: Color,
    val sageMint: Color,
    val sageMintSoft: Color,
    val cardIvory: Color,
    val creamWarm: Color,
)

val LocalPawFocusColors = staticCompositionLocalOf {
    PawFocusColors(
        canvasTop = CreamBg,
        canvasBottom = WarmCreamSurface,
        outline = BrownOutline,
        outlineSoft = BrownOutlineSoft,
        dustyPink = DustyPink,
        dustyPinkSoft = DustyPinkSoft,
        peach = PeachPastel,
        peachSoft = PeachSoft,
        butterYellow = ButterYellow,
        butterYellowSoft = ButterYellowSoft,
        lavender = LavenderPastel,
        lavenderSoft = LavenderSoft,
        sageMint = SageMint,
        sageMintSoft = SageMintSoft,
        cardIvory = IvoryCard,
        creamWarm = WarmCreamSurface,
    )
}

object PawFocusTheme {
    val colors: PawFocusColors
        @Composable get() = LocalPawFocusColors.current
}

private val KawaiiLightColorScheme = lightColorScheme(
    primary = DustyPinkDeep,
    onPrimary = Color.White,
    primaryContainer = DustyPinkSoft,
    onPrimaryContainer = BrownInk,
    secondary = LavenderDeep,
    onSecondary = Color.White,
    secondaryContainer = LavenderSoft,
    onSecondaryContainer = BrownInk,
    tertiary = SageMintDeep,
    onTertiary = Color.White,
    tertiaryContainer = SageMintSoft,
    onTertiaryContainer = BrownInk,
    background = CreamBg,
    onBackground = BrownInk,
    surface = IvoryCard,
    onSurface = BrownInk,
    surfaceVariant = WarmCreamSurface,
    onSurfaceVariant = BrownMutedInk,
    outline = BrownOutline,
    outlineVariant = BrownOutlineSoft,
    error = CoralSoftError,
    onError = Color.White,
)

private val KawaiiShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun PawFocusTheme(
    backgroundTheme: BackgroundTheme = BackgroundTheme.WARM_CREAM,
    content: @Composable () -> Unit,
) {
    val (topColor, bottomColor) = when (backgroundTheme) {
        BackgroundTheme.WARM_CREAM -> CreamBg to WarmCreamSurface
        BackgroundTheme.STRAWBERRY_MILK -> Color(0xFFFFF2F5) to Color(0xFFFFF8EC)
        BackgroundTheme.PEACH_LATTE -> Color(0xFFFFF4EC) to CreamBg
        BackgroundTheme.BUTTER_CLOUD -> Color(0xFFFFFAE6) to CreamBg
        BackgroundTheme.SOFT_LAVENDER -> Color(0xFFF6F2FF) to CreamBg
    }

    val extended = PawFocusColors(
        canvasTop = topColor,
        canvasBottom = bottomColor,
        outline = BrownOutline,
        outlineSoft = BrownOutlineSoft,
        dustyPink = DustyPink,
        dustyPinkSoft = DustyPinkSoft,
        peach = PeachPastel,
        peachSoft = PeachSoft,
        butterYellow = ButterYellow,
        butterYellowSoft = ButterYellowSoft,
        lavender = LavenderPastel,
        lavenderSoft = LavenderSoft,
        sageMint = SageMint,
        sageMintSoft = SageMintSoft,
        cardIvory = IvoryCard,
        creamWarm = WarmCreamSurface,
    )

    CompositionLocalProvider(LocalPawFocusColors provides extended) {
        MaterialTheme(
            colorScheme = KawaiiLightColorScheme,
            typography = AppTypography,
            shapes = KawaiiShapes,
            content = content,
        )
    }
}
