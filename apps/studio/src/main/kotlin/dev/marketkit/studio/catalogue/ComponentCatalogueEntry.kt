package dev.marketkit.studio.catalogue

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme

@Composable
internal fun ComponentCatalogueEntry(component: CatalogueComponent, expanded: Boolean, toggle: () -> Unit) {
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    val typography = MarketKitTheme.typography
    MkCard(modifier = Modifier.fillMaxWidth(), outlined = true) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = toggle)
                .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
                .heightIn(min = MarketKitTheme.sizing.touchTarget).padding(spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(MarketKitTheme.sizing.touchTarget).background(colors.accent, MarketKitTheme.shapes.small),
                contentAlignment = Alignment.Center,
            ) { MkIcon(component.glyph, tint = colors.onAccent) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(component.name, Modifier.semantics { heading() }, style = typography.titleMedium)
                Text(component.description, color = colors.muted, style = typography.bodySmall)
            }
            MkIcon(MkGlyph.Chevron, Modifier.rotate(if (expanded) 180f else 0f))
        }

        if (expanded) {
            HorizontalDivider(color = colors.border)
            Column(Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text("Live preview", style = typography.titleSmall)
                MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(spacing.sm)) { CatalogueDemo(component) }
                }
                Text("Usage", style = typography.titleSmall)
                Text(component.usage, color = colors.muted, style = typography.bodyMedium)
                Text("API parameters", style = typography.titleSmall)
                Text(component.parameters, color = colors.muted, style = typography.bodyMedium)
            }
        }
    }
}
