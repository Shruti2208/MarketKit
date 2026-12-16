package dev.marketkit.store.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkSearchEntry
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState

@Composable
internal fun StoreHome(state: StoreState, actions: StoreActions, savedOnly: Boolean = false) {
    val store = storefronts.getValue(state.brand)
    val spacing = MarketKitTheme.spacing
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            StoreHeader(state, store, actions)
            MkSearchEntry(store.searchLabel, onClick = actions.openSearch, modifier = Modifier.fillMaxWidth())
            if (!savedOnly) {
                Promotion(store) { actions.selectSection(StoreDestination.Explore) }
                Categories(store, actions)
            }
            val products = store.matching("", category = null, saved = state.saved.takeIf { savedOnly })
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                StoreHomeHeading(if (savedOnly) "Saved products" else store.featured)
                if (products.isEmpty()) {
                    MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth()) {
                        Text("Save a product to find it here.", Modifier.padding(spacing.md), color = MarketKitTheme.colors.muted)
                    }
                } else {
                    ProductGrid(products, state, actions)
                }
            }
        }
    }
}

@Composable
internal fun StoreHomeHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = MarketKitTheme.typography.titleLarge)
}
