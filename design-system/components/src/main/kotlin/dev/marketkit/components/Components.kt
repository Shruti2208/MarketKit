package dev.marketkit.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.tokens.ComponentTokens

enum class MkButtonVariant { Primary, Secondary, Tertiary }
enum class MkButtonSize { Small, Medium, Large }
enum class MkBadgeTone { Neutral, Accent, Error }
enum class MkCardTone { Surface, Subtle, Accent }

/** Invokes [onClick] while enabled. [loading] preserves the label and disables activation. Icon slots are decorative. */
@Composable
fun MkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MkButtonVariant = MkButtonVariant.Primary,
    size: MkButtonSize = MkButtonSize.Medium,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingDescription: String = "Loading",
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val height = when (size) {
        MkButtonSize.Small -> ComponentTokens.ButtonSmall
        MkButtonSize.Medium -> ComponentTokens.ButtonMedium
        MkButtonSize.Large -> ComponentTokens.ButtonLarge
    }
    val primary = variant == MkButtonVariant.Primary
    val container = if (primary) colors.action else Color.Transparent
    val content = if (primary) colors.onAction else colors.action
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = height.dp).semantics {
            if (loading) stateDescription = loadingDescription
        },
        enabled = enabled && !loading,
        shape = MarketKitTheme.shapes.control,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = if (loading) container else colors.subtle,
            disabledContentColor = if (loading) content else colors.muted,
        ),
        border = if (variant == MkButtonVariant.Secondary) BorderStroke(MarketKitTheme.sizing.stroke, colors.controlOutline) else null,
        contentPadding = PaddingValues(
            horizontal = if (size == MkButtonSize.Small) spacing.sm else spacing.md,
            vertical = spacing.xs,
        ),
    ) {
        if (loading || leadingIcon != null) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(MarketKitTheme.sizing.smallIcon), color = content, strokeWidth = MarketKitTheme.sizing.stroke)
            } else {
                leadingIcon?.invoke()
            }
            Spacer(Modifier.width(spacing.xs))
        }
        Text(text, style = MarketKitTheme.typography.labelLarge)
        if (trailingIcon != null) {
            Spacer(Modifier.width(spacing.xs))
            trailingIcon()
        }
    }
}

/** A hoisted, labelled field. [error] appears below the input and is exposed via Material error semantics. */
@Composable
fun MkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.defaultMinSize(minHeight = ComponentTokens.FieldMinimum.dp)
            .semantics { if (error != null) error(error) },
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        enabled = enabled,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        leadingIcon = leadingIcon,
        shape = MarketKitTheme.shapes.control,
    )
}

/** A token-styled surface for grouped content. Set [onClick] only when the entire group is one action. */
@Composable
fun MkCard(
    modifier: Modifier = Modifier,
    tone: MkCardTone = MkCardTone.Surface,
    outlined: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MarketKitTheme.colors
    val background = when (tone) {
        MkCardTone.Surface -> colors.surface
        MkCardTone.Subtle -> colors.subtle
        MkCardTone.Accent -> colors.accent
    }
    val foreground = if (tone == MkCardTone.Accent) colors.onAccent else colors.text
    val shape = MarketKitTheme.shapes.panel
    val border = if (outlined) BorderStroke(MarketKitTheme.sizing.stroke, colors.border) else null
    if (onClick == null) {
        Surface(modifier = modifier, shape = shape, color = background, contentColor = foreground, border = border) {
            Column(content = content)
        }
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier.heightIn(min = MarketKitTheme.sizing.touchTarget),
            shape = shape,
            color = background,
            contentColor = foreground,
            border = border,
        ) { Column(content = content) }
    }
}

/** Renders a short, non-interactive status label. Include status meaning in [text]. */
@Composable
fun MkBadge(text: String, modifier: Modifier = Modifier, tone: MkBadgeTone = MkBadgeTone.Accent) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val (background, foreground) = when (tone) {
        MkBadgeTone.Neutral -> colors.subtle to colors.text
        MkBadgeTone.Accent -> colors.accent to colors.onAccent
        MkBadgeTone.Error -> colors.surface to colors.error
    }
    Box(modifier.background(background, MarketKitTheme.shapes.small).padding(horizontal = spacing.xs, vertical = spacing.xxs)) {
        Text(text, color = foreground, style = MarketKitTheme.typography.labelMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun CoreComponentsPreview() {
    MarketKitTheme {
        MkCard(outlined = true) {
            Column(Modifier.padding(MarketKitTheme.spacing.md)) {
                MkBadge("Available")
                MkTextField("", {}, "Search")
                MkButton("Browse products", {})
                MkButton("Saving", {}, loading = true)
            }
        }
    }
}
