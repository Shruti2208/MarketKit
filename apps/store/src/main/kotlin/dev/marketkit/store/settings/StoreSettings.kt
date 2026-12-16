package dev.marketkit.store.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.marketkit.components.MarketKitDesignSystem
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkFilterChip
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.BuildConfig
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.state.Appearance
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun StoreSettings(
    brand: MarketKitBrand,
    appearance: Appearance,
    back: () -> Unit,
    selectBrand: (MarketKitBrand) -> Unit,
    selectAppearance: (Appearance) -> Unit,
) {
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    val typography = MarketKitTheme.typography
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = spacing.xs, vertical = spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MkIconButton(MkGlyph.Back, "Back from settings", back)
                Text("Settings", Modifier.semantics { heading() }, style = typography.headlineMedium)
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                SettingsCard("Storefront", MkGlyph.Bag) {
                    Text("Each storefront keeps its own basket.", color = colors.muted, style = typography.bodyMedium)
                    SettingsChoices(MarketKitBrand.entries, brand, { it.name }, selectBrand)
                    Text(storefronts.getValue(brand).tagline, style = typography.labelMedium, color = colors.action)
                }
                SettingsCard("Appearance", MkGlyph.Settings) {
                    Text("System follows Android’s display setting.", color = colors.muted, style = typography.bodyMedium)
                    SettingsChoices(Appearance.entries, appearance, { it.name }, selectAppearance)
                }
                SettingsCard("Accessibility", MkGlyph.Check, tone = MkCardTone.Subtle) {
                    Text("The Store follows Android’s text size. Product grids switch to one column at larger sizes.", style = typography.bodyMedium)
                    Text("TalkBack reads control labels and selections. Find text size and TalkBack in Android Settings → Accessibility.", style = typography.bodyMedium)
                }
                SettingsCard("About MarketKit", MkGlyph.Info) {
                    Text("Bloom, Mono and Volt share the MarketKit design system.", color = colors.muted, style = typography.bodyMedium)
                    HorizontalDivider(color = colors.border)
                    VersionRow("Store app", BuildConfig.VERSION_NAME)
                    VersionRow("Design system", MarketKitDesignSystem.version)
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    glyph: MkGlyph,
    tone: MkCardTone = MkCardTone.Surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MarketKitTheme.spacing
    MkCard(modifier = Modifier.fillMaxWidth(), tone = tone, outlined = tone == MkCardTone.Surface) {
        Column(Modifier.fillMaxWidth().padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                MkIcon(glyph, tint = MarketKitTheme.colors.action)
                Text(title, Modifier.semantics { heading() }, style = MarketKitTheme.typography.titleMedium)
            }
            content()
        }
    }
}

@Composable
private fun <T> SettingsChoices(options: List<T>, current: T, name: (T) -> String, select: (T) -> Unit) {
    FlowRow(
        Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(MarketKitTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(MarketKitTheme.spacing.xxs),
    ) {
        options.forEach { option ->
            MkFilterChip(
                label = name(option),
                selected = option == current,
                onClick = { if (option != current) select(option) },
            )
        }
    }
}

@Composable
private fun VersionRow(label: String, value: String) {
    val typography = MarketKitTheme.typography
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(MarketKitTheme.spacing.sm),
    ) {
        Text(label, Modifier.weight(1f), style = typography.bodyMedium)
        Text(value, textAlign = TextAlign.End, style = typography.labelLarge)
    }
}
