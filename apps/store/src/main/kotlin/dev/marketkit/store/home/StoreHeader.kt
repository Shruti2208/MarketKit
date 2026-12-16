package dev.marketkit.store.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIconButton
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Storefront
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreSheet
import dev.marketkit.store.state.StoreState

@Composable
internal fun StoreHeader(state: StoreState, store: Storefront, actions: StoreActions) {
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
        MkIconButton(MkGlyph.Heart, "View saved products", { actions.selectSection(StoreDestination.Saved) })
        Box(Modifier.size(sizing.touchTarget)) {
            val count = state.basketCount
            val label = if (count == 1) "Basket, 1 item" else "Basket, $count items"
            MkIconButton(MkGlyph.Bag, label, { actions.show(StoreSheet.Basket) })
            if (state.basketCount > 0) {
                Box(Modifier.align(Alignment.TopEnd)) {
                    MkBadge(state.basketCount.toString(), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        }
        MkIconButton(MkGlyph.Chevron, "Switch storefront", { actions.show(StoreSheet.Brands) })
    }
}
