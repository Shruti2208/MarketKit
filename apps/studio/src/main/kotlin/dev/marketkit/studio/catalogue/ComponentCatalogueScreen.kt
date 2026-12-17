package dev.marketkit.studio.catalogue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import dev.marketkit.components.MarketKitDesignSystem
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
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.studio.PreviewMode
import dev.marketkit.studio.ui.StudioThemeControls
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun ComponentCatalogueScreen(
    brand: MarketKitBrand,
    mode: PreviewMode,
    selectBrand: (MarketKitBrand) -> Unit,
    selectMode: (PreviewMode) -> Unit,
    back: () -> Unit,
) {
    val spacing = MarketKitTheme.spacing
    val typography = MarketKitTheme.typography
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<ComponentCategory?>(null) }
    var expanded by rememberSaveable { mutableStateOf<CatalogueComponent?>(null) }
    var themesOpen by rememberSaveable { mutableStateOf(false) }
    val results = remember(query, category) { searchComponents(query, category) }
    val listState = rememberLazyListState()
    LaunchedEffect(results) {
        if (expanded !in results) expanded = null
        listState.scrollToItem(0)
    }

    Column(Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.xs, vertical = spacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MkIconButton(MkGlyph.Back, "Back from component catalogue", back)
            Text(
                "Component catalogue",
                Modifier.weight(1f).semantics { heading() },
                style = typography.headlineMedium,
            )
            MkIconButton(MkGlyph.Settings, "Catalogue theme", { themesOpen = true })
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                MkBadge("${brand.name} · ${mode.name}")
                MkBadge("v${MarketKitDesignSystem.version}", tone = MkBadgeTone.Neutral)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                MkTextField(
                    query,
                    { query = it },
                    "Search components",
                    Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    leadingIcon = { MkIcon(MkGlyph.Search) },
                )
                if (query.isNotEmpty()) MkIconButton(MkGlyph.Close, "Clear component search", { query = "" })
            }
            FlowRow(
                Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                MkFilterChip("All", selected = category == null, onClick = { category = null })
                ComponentCategory.entries.forEach { option ->
                    MkFilterChip(option.name, selected = category == option, onClick = { category = option })
                }
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(start = spacing.md, end = spacing.md, top = spacing.xxs, bottom = spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            item(key = "results") {
                val count = if (results.size == 1) "1 component" else "${results.size} components"
                Text(
                    count,
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = typography.labelLarge,
                    color = MarketKitTheme.colors.muted,
                )
            }
            if (results.isEmpty()) {
                item(key = "empty") {
                    MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Text("No matching components", Modifier.semantics { heading() }, style = typography.titleMedium)
                            Text("Try a component name or a use case such as validation.", style = typography.bodyMedium)
                            MkButton("Reset filters", {
                                query = ""
                                category = null
                            }, variant = MkButtonVariant.Secondary, size = MkButtonSize.Small)
                        }
                    }
                }
            } else {
                items(results, key = CatalogueComponent::name) { component ->
                    ComponentCatalogueEntry(component, expanded == component) {
                        expanded = if (expanded == component) null else component
                    }
                }
            }
        }
    }

    if (themesOpen) {
        AlertDialog(
            onDismissRequest = { themesOpen = false },
            title = { Text("Catalogue theme") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    StudioThemeControls(brand, mode, selectBrand, selectMode)
                }
            },
            confirmButton = { MkButton("Done", { themesOpen = false }, size = MkButtonSize.Small) },
            shape = MarketKitTheme.shapes.panel,
        )
    }
}
