package dev.marketkit.foundation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.marketkit.tokens.BrandTokens
import dev.marketkit.tokens.DisplayFamily
import dev.marketkit.tokens.MarketKitBrand
import dev.marketkit.tokens.PrimitiveTokens
import dev.marketkit.tokens.SemanticColors
import dev.marketkit.tokens.tokens

class MkColors internal constructor(colors: SemanticColors) {
    val background = colors.background.color()
    val surface = colors.surface.color()
    val subtle = colors.subtle.color()
    val text = colors.text.color()
    val muted = colors.muted.color()
    val action = colors.action.color()
    val onAction = colors.onAction.color()
    val accent = colors.accent.color()
    val onAccent = colors.onAccent.color()
    val border = colors.border.color()
    val controlOutline = colors.controlOutline.color()
    val error = colors.error.color()
}

private fun Int.color() = Color(this or 0xFF000000.toInt())

object MkSpacing {
    val xxs = PrimitiveTokens.Space1.dp
    val xs = PrimitiveTokens.Space2.dp
    val sm = PrimitiveTokens.Space3.dp
    val md = PrimitiveTokens.Space4.dp
    val lg = PrimitiveTokens.Space5.dp
    val xl = PrimitiveTokens.Space6.dp
}

object MkSizing {
    val touchTarget = PrimitiveTokens.TouchTarget.dp
    val icon = PrimitiveTokens.IconRegular.dp
    val smallIcon = PrimitiveTokens.IconSmall.dp
    val contentWidth = 760.dp
    val productWidth = 156.dp
    val thumbnail = 72.dp
    val stroke = 1.dp
}

class MkShapes internal constructor(tokens: BrandTokens) {
    val panel = RoundedCornerShape(tokens.panelRadius.dp)
    val control = RoundedCornerShape(tokens.controlRadius.dp)
    val small = RoundedCornerShape(tokens.smallRadius.dp)
}

object MkElevation {
    val flat = 0.dp
    val raised = 2.dp
}

private data class ThemeValues(val colors: MkColors, val shapes: MkShapes, val typography: Typography)

private fun values(brand: MarketKitBrand, dark: Boolean): ThemeValues {
    val tokens = brand.tokens(dark)
    val family = when (tokens.displayFamily) {
        DisplayFamily.Serif -> FontFamily.Serif
        DisplayFamily.Sans -> FontFamily.SansSerif
    }
    return ThemeValues(
        MkColors(tokens.colors),
        MkShapes(tokens),
        Typography(
            displaySmall = TextStyle(fontFamily = family, fontSize = 38.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold),
            headlineMedium = TextStyle(fontFamily = family, fontSize = 28.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold),
            titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
            titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
            titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
            bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
            bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
            bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
            labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
            labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
        ),
    )
}

private val lightThemes = MarketKitBrand.entries.associateWith { values(it, dark = false) }
private val darkThemes = MarketKitBrand.entries.associateWith { values(it, dark = true) }
private val LocalTheme = staticCompositionLocalOf { lightThemes.getValue(MarketKitBrand.Bloom) }

/** Supplies brand-specific semantic values and their Material 3 adapter to [content]. */
@Composable
fun MarketKitTheme(
    brand: MarketKitBrand = MarketKitBrand.Bloom,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val theme = (if (darkTheme) darkThemes else lightThemes).getValue(brand)
    val colors = theme.colors
    val scheme = (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
        primary = colors.action,
        onPrimary = colors.onAction,
        primaryContainer = colors.accent,
        onPrimaryContainer = colors.onAccent,
        secondary = colors.action,
        onSecondary = colors.onAction,
        secondaryContainer = colors.accent,
        onSecondaryContainer = colors.onAccent,
        background = colors.background,
        onBackground = colors.text,
        surface = colors.surface,
        onSurface = colors.text,
        surfaceVariant = colors.subtle,
        onSurfaceVariant = colors.muted,
        surfaceContainer = colors.surface,
        surfaceContainerHigh = colors.subtle,
        outline = colors.controlOutline,
        outlineVariant = colors.border,
        error = colors.error,
    )
    CompositionLocalProvider(LocalTheme provides theme) {
        MaterialTheme(colorScheme = scheme, typography = theme.typography, content = content)
    }
}

/** Typed semantic theme accessors for MarketKit component and application authors. */
object MarketKitTheme {
    val colors: MkColors @Composable @ReadOnlyComposable get() = LocalTheme.current.colors
    val shapes: MkShapes @Composable @ReadOnlyComposable get() = LocalTheme.current.shapes
    val typography: Typography @Composable @ReadOnlyComposable get() = LocalTheme.current.typography
    val spacing: MkSpacing get() = MkSpacing
    val sizing: MkSizing get() = MkSizing
    val elevation: MkElevation get() = MkElevation
}
