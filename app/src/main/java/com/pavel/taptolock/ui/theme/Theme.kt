package com.pavel.taptolock.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * Exact Material 3 Expressive design tokens matching the StonePulse design system.
 */
object M3ETokens {
    val CornerNone = 0.dp
    val CornerExtraSmall = 4.dp
    val CornerSmall = 8.dp
    val CornerMedium = 12.dp
    val CornerLarge = 16.dp
    val CornerLargeIncreased = 20.dp
    val CornerExtraLarge = 28.dp
    val CornerExtraLargeIncreased = 32.dp
    val CornerExtraExtraLarge = 48.dp

    /** Optical roundness rule for nested containers: inner = outer - padding. */
    fun nestedRadius(outer: Dp, padding: Dp): Dp = (outer - padding).coerceAtLeast(4.dp)

    /** Grouped expressive card shape for connected vertical stacks. */
    fun groupedCardShape(
        index: Int,
        count: Int,
        outer: Dp = 24.dp,
        inner: Dp = CornerExtraSmall
    ): RoundedCornerShape = when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(
            topStart = outer, topEnd = outer,
            bottomStart = inner, bottomEnd = inner
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = inner, topEnd = inner,
            bottomStart = outer, bottomEnd = outer
        )
        else -> RoundedCornerShape(inner)
    }

    /** Connected horizontal pill shape for segmented option bars. */
    fun connectedSegmentShape(
        index: Int,
        count: Int,
        selected: Boolean,
        outer: Dp = 20.dp,
        inner: Dp = 6.dp
    ): RoundedCornerShape = when {
        selected -> RoundedCornerShape(outer)
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(
            topStart = outer, bottomStart = outer,
            topEnd = inner, bottomEnd = inner
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = inner, bottomStart = inner,
            topEnd = outer, bottomEnd = outer
        )
        else -> RoundedCornerShape(inner)
    }

    // Expressive motion springs (Spatial = bounces; Effects = damping 1.0, never overshoots)
    fun <T> defaultSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 380f)
    fun <T> fastSpatial(): SpringSpec<T> = spring(dampingRatio = 0.6f, stiffness = 800f)
    fun <T> slowSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 200f)
    fun <T> defaultEffects(): SpringSpec<T> = spring(dampingRatio = 1.0f, stiffness = 1600f)
    fun <T> fastEffects(): SpringSpec<T> = spring(dampingRatio = 1.0f, stiffness = 3800f)
}

@Immutable
data class M3EEmphasizedTypography(
    val headlineMediumEmphasized: TextStyle,
    val titleLargeEmphasized: TextStyle,
    val titleMediumEmphasized: TextStyle,
    val titleSmallEmphasized: TextStyle,
    val labelLargeEmphasized: TextStyle,
    val labelMediumEmphasized: TextStyle,
    val labelSmallEmphasized: TextStyle
)

val LocalM3EEmphasizedTypography = staticCompositionLocalOf {
    M3EEmphasizedTypography(
        headlineMediumEmphasized = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Medium),
        titleLargeEmphasized = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium),
        titleMediumEmphasized = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp, fontWeight = FontWeight.Bold),
        titleSmallEmphasized = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp, fontWeight = FontWeight.Bold),
        labelLargeEmphasized = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp, fontWeight = FontWeight.Bold),
        labelMediumEmphasized = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp, fontWeight = FontWeight.Bold),
        labelSmallEmphasized = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp, fontWeight = FontWeight.Bold)
    )
}

/**
 * Loads Pixel system variable fonts (/product/fonts/GoogleSansFlex-Regular.ttf
 * and GoogleSans-Regular.ttf). Applies negative Grade (-25) in dark mode to
 * counteract halation per M3 Expressive typography guidelines.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun rememberPixelFontFamily(darkTheme: Boolean): FontFamily {
    return remember(darkTheme) {
        val flexFile = File("/product/fonts/GoogleSansFlex-Regular.ttf")
        val sansFile = File("/product/fonts/GoogleSans-Regular.ttf")
        val gradeVal = if (darkTheme) -25 else 0
        when {
            flexFile.exists() -> FontFamily(
                Font(
                    file = flexFile,
                    weight = FontWeight.Normal,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(400),
                        FontVariation.grade(gradeVal)
                    )
                ),
                Font(
                    file = flexFile,
                    weight = FontWeight.Medium,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(500),
                        FontVariation.grade(gradeVal)
                    )
                ),
                Font(
                    file = flexFile,
                    weight = FontWeight.SemiBold,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(620),
                        FontVariation.grade(gradeVal)
                    )
                ),
                Font(
                    file = flexFile,
                    weight = FontWeight.Bold,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(700),
                        FontVariation.grade(gradeVal)
                    )
                )
            )
            sansFile.exists() -> FontFamily(
                Font(file = sansFile, weight = FontWeight.Normal),
                Font(file = sansFile, weight = FontWeight.Medium),
                Font(file = sansFile, weight = FontWeight.SemiBold),
                Font(file = sansFile, weight = FontWeight.Bold)
            )
            else -> FontFamily.SansSerif
        }
    }
}

private fun buildExpressiveTypography(fontFamily: FontFamily): Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

private fun buildEmphasizedTypography(fontFamily: FontFamily): M3EEmphasizedTypography =
    M3EEmphasizedTypography(
        headlineMediumEmphasized = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.3).sp
        ),
        titleLargeEmphasized = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp
        ),
        titleMediumEmphasized = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.1.sp
        ),
        titleSmallEmphasized = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelLargeEmphasized = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelMediumEmphasized = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp
        ),
        labelSmallEmphasized = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        )
    )

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(M3ETokens.CornerExtraSmall),
    small = RoundedCornerShape(M3ETokens.CornerSmall),
    medium = RoundedCornerShape(M3ETokens.CornerMedium),
    large = RoundedCornerShape(M3ETokens.CornerLargeIncreased),
    extraLarge = RoundedCornerShape(M3ETokens.CornerExtraLarge)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TapToLockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = if (darkTheme) {
        dynamicDarkColorScheme(context)
    } else {
        dynamicLightColorScheme(context)
    }

    val pixelFont = rememberPixelFontFamily(darkTheme)
    val typography = remember(pixelFont) { buildExpressiveTypography(pixelFont) }
    val emphasized = remember(pixelFont) { buildEmphasizedTypography(pixelFont) }

    CompositionLocalProvider(LocalM3EEmphasizedTypography provides emphasized) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = ExpressiveShapes,
            typography = typography,
            content = content
        )
    }
}
