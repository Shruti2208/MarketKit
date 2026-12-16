package dev.marketkit.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.tokens.ComponentTokens

/** Search affordance that opens a dedicated editable search destination via [onClick]. */
@Composable
fun MkSearchEntry(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = ComponentTokens.FieldMinimum.dp),
        shape = MarketKitTheme.shapes.control,
        color = MarketKitTheme.colors.surface,
        contentColor = colors.muted,
        border = BorderStroke(MarketKitTheme.sizing.stroke, colors.controlOutline),
    ) {
        Row(
            Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MkIcon(MkGlyph.Search)
            Text(label, style = MarketKitTheme.typography.bodyMedium)
        }
    }
}


@Preview
@Composable
private fun SearchEntryPreview() {
    MarketKitTheme { MkSearchEntry("Search products", onClick = {}) }
}
