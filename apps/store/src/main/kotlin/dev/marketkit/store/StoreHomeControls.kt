package dev.marketkit.store

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.tokens.MarketKitBrand

@Composable
internal fun StoreHeader(state: StoreState, store: Storefront, actions: StoreHomeActions) {
    val colors = MarketKitTheme.colors
    val sizing = MarketKitTheme.sizing
    val spacing = MarketKitTheme.spacing
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xxs),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Text(
                state.brand.name,
                style = MarketKitTheme.typography.displaySmall,
                color = colors.action,
                modifier = Modifier.semantics { heading() },
            )
            Text(store.tagline, color = colors.muted, style = MarketKitTheme.typography.bodyMedium)
        }
        MkIconButton(MkGlyph.Heart, "View saved products", { actions.selectSection(HomeSection.Saved) })
        Box(Modifier.size(sizing.touchTarget)) {
            val count = state.basketCount
            val label = if (count == 1) "Basket, 1 item" else "Basket, $count items"
            MkIconButton(MkGlyph.Bag, label, { actions.show(HomeSheet.Basket) })
            if (state.basketCount > 0) {
                Box(Modifier.align(Alignment.TopEnd)) {
                    MkBadge(state.basketCount.toString(), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        }
        MkIconButton(MkGlyph.Chevron, "Switch storefront", { actions.show(HomeSheet.Brands) })
    }
}

@Composable
internal fun StoreNavigation(section: HomeSection, actions: StoreHomeActions) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val font = MarketKitTheme.typography
    val largeText = LocalDensity.current.fontScale >= 1.6f
    Surface(color = colors.surface) {
        Column {
            HorizontalDivider(color = colors.border)
            Row(
                Modifier.fillMaxWidth().selectableGroup().padding(horizontal = spacing.xxs),
                horizontalArrangement = Arrangement.Center,
            ) {
                HomeSection.entries.forEach { destination ->
                    val glyph = when (destination) {
                        HomeSection.Home -> MkGlyph.Home
                        HomeSection.Explore -> MkGlyph.Search
                        HomeSection.Saved -> MkGlyph.Heart
                    }
                    val tint = if (section == destination) colors.action else colors.muted
                    Column(
                        Modifier.weight(1f).selectable(section == destination, role = Role.Tab) {
                            actions.selectSection(destination)
                        }.sizeIn(minHeight = MarketKitTheme.sizing.touchTarget).padding(vertical = spacing.xs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (!largeText) MkIcon(glyph, tint = tint)
                        Text(destination.name, style = font.labelMedium, color = tint)
                    }
                }
                Column(
                    Modifier.weight(1f).selectable(selected = false, role = Role.Button) { actions.show(HomeSheet.Preferences) }
                        .sizeIn(minHeight = MarketKitTheme.sizing.touchTarget).padding(vertical = spacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (!largeText) MkIcon(MkGlyph.Profile, tint = colors.muted)
                    Text("Profile", color = colors.muted, style = font.labelMedium)
                }
            }
        }
    }
}

@Composable
internal fun StoreDialog(sheet: HomeSheet, state: StoreState, store: Storefront, actions: StoreHomeActions) {
    val spacing = MarketKitTheme.spacing
    val title = when (sheet) {
        HomeSheet.Brands -> "Choose a storefront"
        HomeSheet.Basket -> "${state.brand.name} basket"
        HomeSheet.Preferences -> "Store preferences"
    }
    AlertDialog(
        onDismissRequest = { actions.show(null) },
        title = { Text(title) },
        shape = MarketKitTheme.shapes.panel,
        confirmButton = { MkButton("Done", { actions.show(null) }, size = MkButtonSize.Small) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                when (sheet) {
                    HomeSheet.Brands -> FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        MarketKitBrand.entries.forEach { brand ->
                            MkButton(
                                brand.name,
                                { actions.selectBrand(brand) },
                                size = MkButtonSize.Small,
                                variant = if (state.brand == brand) MkButtonVariant.Primary else MkButtonVariant.Secondary,
                            )
                        }
                    }
                    HomeSheet.Basket -> {
                        if (state.basket.isEmpty()) Text("Your basket is empty.")
                        var total = 0
                        store.products.forEach { product ->
                            val quantity = state.basket[product.id] ?: 0
                            if (quantity > 0) {
                                val lineTotal = product.pence * quantity
                                total += lineTotal
                                Text("${product.name} × $quantity · ${price(lineTotal)}")
                            }
                        }
                        if (total > 0) Text("Subtotal ${price(total)}", style = MarketKitTheme.typography.titleMedium)
                    }
                    HomeSheet.Preferences -> {
                        Text("Appearance", style = MarketKitTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Appearance.entries.forEach { appearance ->
                                MkButton(
                                    appearance.name,
                                    { actions.selectAppearance(appearance) },
                                    size = MkButtonSize.Small,
                                    variant = if (state.appearance == appearance) MkButtonVariant.Primary else MkButtonVariant.Secondary,
                                )
                            }
                        }
                        MkButton("Switch storefront", { actions.show(HomeSheet.Brands) }, variant = MkButtonVariant.Secondary)
                    }
                }
            }
        },
    )
}
