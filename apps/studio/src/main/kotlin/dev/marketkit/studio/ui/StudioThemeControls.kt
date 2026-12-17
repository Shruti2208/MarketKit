package dev.marketkit.studio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.studio.PreviewMode
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun StudioThemeControls(
    brand: MarketKitBrand,
    mode: PreviewMode,
    selectBrand: (MarketKitBrand) -> Unit,
    selectMode: (PreviewMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MarketKitTheme.spacing.md)) {
        PreviewChoices("Brand", MarketKitBrand.entries, brand, { it.name }, selectBrand)
        PreviewChoices("Appearance", PreviewMode.entries, mode, { it.name }, selectMode)
    }
}

@Composable
private fun <T> PreviewChoices(label: String, options: List<T>, current: T, name: (T) -> String, onSelect: (T) -> Unit) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Text(label, style = MarketKitTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            options.forEach { option ->
                val selected = option == current
                val shape = MarketKitTheme.shapes.control
                Surface(
                    shape = shape,
                    border = if (selected) null else BorderStroke(MarketKitTheme.sizing.stroke, colors.controlOutline),
                    color = if (selected) colors.action else colors.surface,
                    contentColor = if (selected) colors.onAction else colors.text,
                ) {
                    Box(
                        Modifier.selectable(selected, role = Role.RadioButton, onClick = { onSelect(option) })
                            .sizeIn(minWidth = MarketKitTheme.sizing.touchTarget, minHeight = MarketKitTheme.sizing.touchTarget)
                            .padding(horizontal = spacing.md, vertical = spacing.xs),
                        contentAlignment = Alignment.Center,
                    ) { Text(name(option), style = MarketKitTheme.typography.labelLarge) }
                }
            }
        }
    }
}
