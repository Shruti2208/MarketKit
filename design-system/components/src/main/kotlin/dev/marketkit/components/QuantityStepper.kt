package dev.marketkit.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.tooling.preview.Preview
import dev.marketkit.foundation.MarketKitTheme

/** Changes a hoisted [value] by one within [range]. Set [enabled] to control both actions. */
@Composable
fun MkQuantityStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 1..10,
    enabled: Boolean = true,
    decreaseLabel: String = "Decrease quantity",
    increaseLabel: String = "Increase quantity",
    quantityLabel: String = "Quantity: $value",
) {
    val colors = MarketKitTheme.colors
    val sizing = MarketKitTheme.sizing
    Surface(
        modifier = modifier,
        color = colors.accent,
        contentColor = colors.onAccent,
        shape = MarketKitTheme.shapes.control,
        border = BorderStroke(sizing.stroke, colors.border),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MkIconButton(MkGlyph.Minus, decreaseLabel, { onValueChange(value - 1) }, enabled = enabled && value > range.first)
            Text(
                value.toString(),
                Modifier.padding(horizontal = MarketKitTheme.spacing.xxs).clearAndSetSemantics {
                    contentDescription = quantityLabel
                    liveRegion = LiveRegionMode.Polite
                },
                style = MarketKitTheme.typography.labelLarge,
            )
            MkIconButton(MkGlyph.Plus, increaseLabel, { onValueChange(value + 1) }, enabled = enabled && value < range.last)
        }
    }
}

@Preview
@Composable
private fun QuantityStepperPreview() {
    MarketKitTheme { MkQuantityStepper(2, onValueChange = {}) }
}
