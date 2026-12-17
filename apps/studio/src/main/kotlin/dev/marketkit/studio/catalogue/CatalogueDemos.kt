package dev.marketkit.studio.catalogue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkBadgeTone
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkFilterChip
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.components.MkQuantityStepper
import dev.marketkit.components.MkSearchEntry
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme

@Composable
internal fun CatalogueDemo(component: CatalogueComponent) {
    val spacing = MarketKitTheme.spacing
    when (component) {
        CatalogueComponent.MkButton -> ButtonExample()
        CatalogueComponent.MkIconButton -> {
            var saved by rememberSaveable { mutableStateOf(false) }
            MkIconButton(
                if (saved) MkGlyph.HeartFilled else MkGlyph.Heart,
                if (saved) "Remove sample from saved" else "Save sample",
                { saved = !saved },
            )
        }
        CatalogueComponent.MkTextField -> {
            var text by rememberSaveable { mutableStateOf("") }
            MkTextField(
                text, { text = it }, "Sample nickname", Modifier.fillMaxWidth(),
                error = if (text.isNotEmpty() && text.isBlank()) "Enter a nickname." else null,
            )
        }
        CatalogueComponent.MkFilterChip -> {
            var selected by rememberSaveable { mutableStateOf(false) }
            MkFilterChip("In stock", selected, { selected = !selected })
        }
        CatalogueComponent.MkQuantityStepper -> {
            var value by rememberSaveable { mutableIntStateOf(1) }
            MkQuantityStepper(value, { value = it }, range = 1..5)
        }
        CatalogueComponent.MkSearchEntry -> SearchEntryExample()
        CatalogueComponent.MkCard -> {
            MkCard(tone = MkCardTone.Accent, modifier = Modifier.fillMaxWidth()) {
                Text("Grouped content", Modifier.padding(spacing.md), style = MarketKitTheme.typography.bodyMedium)
            }
        }
        CatalogueComponent.MkBadge -> {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                MkBadge("Draft", tone = MkBadgeTone.Neutral)
                MkBadge("Available", tone = MkBadgeTone.Accent)
                MkBadge("Needs attention", tone = MkBadgeTone.Error)
            }
        }
        CatalogueComponent.MkIcon -> {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                MkIcon(MkGlyph.Delivery, description = "Delivery")
                MkIcon(MkGlyph.Heart, description = "Saved products")
                MkIcon(MkGlyph.Info, description = "More information")
            }
        }
    }
}

@Composable
private fun ButtonExample() {
    val spacing = MarketKitTheme.spacing
    var activated by rememberSaveable { mutableStateOf<MkButtonVariant?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            MkButtonVariant.entries.forEach { variant ->
                MkButton(variant.name, { activated = variant }, size = MkButtonSize.Small, variant = variant)
            }
        }
        activated?.let {
            Text("${it.name} action selected", Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}

@Composable
private fun SearchEntryExample() {
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    if (searching) {
        MkTextField(query, { query = it }, "Sample query", Modifier.fillMaxWidth())
    } else {
        MkSearchEntry("Search products", { searching = true }, Modifier.fillMaxWidth())
    }
}
