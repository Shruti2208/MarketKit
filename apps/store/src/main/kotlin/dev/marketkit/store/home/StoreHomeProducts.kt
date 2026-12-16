package dev.marketkit.store.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Product
import dev.marketkit.store.data.Storefront
import dev.marketkit.store.product.StoreProductCard
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState

private object HomeSize {
    val categoryWidth = 82.dp
    val categoryArt = 54.dp
    val heroHeight = 192.dp
    val compactArt = 102.dp
}

@Composable
internal fun Promotion(store: Storefront, onExplore: () -> Unit) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val largeText = LocalDensity.current.fontScale >= 1.4f
    val clearTint = colors.accent.copy(alpha = 0f)
    val transitionTint = colors.accent.copy(alpha = .89f)
    val gradient = if (LocalLayoutDirection.current == LayoutDirection.Ltr) {
        Brush.horizontalGradient(0f to colors.accent, .42f to colors.accent, .62f to transitionTint, 1f to clearTint)
    } else {
        Brush.horizontalGradient(0f to clearTint, .38f to transitionTint, .58f to colors.accent, 1f to colors.accent)
    }
    MkCard(modifier = Modifier.fillMaxWidth(), tone = MkCardTone.Accent) {
        if (largeText) {
            Image(painterResource(store.promotion), null, Modifier.fillMaxWidth().height(HomeSize.compactArt), contentScale = ContentScale.Crop)
            PromotionCopy(store, Modifier.fillMaxWidth(), onExplore)
        } else {
            Box(Modifier.fillMaxWidth().heightIn(min = HomeSize.heroHeight)) {
                Image(
                    painterResource(store.promotion),
                    null,
                    Modifier.matchParentSize(),
                    alignment = Alignment.CenterEnd,
                    contentScale = ContentScale.Crop,
                )
                Box(Modifier.matchParentSize().background(gradient))
                PromotionCopy(store, Modifier.fillMaxWidth(.66f).padding(end = spacing.xxs), onExplore)
            }
        }
    }
}

@Composable
private fun PromotionCopy(store: Storefront, modifier: Modifier, onExplore: () -> Unit) {
    val spacing = MarketKitTheme.spacing
    Column(modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Text(store.headline, style = MarketKitTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        Text(store.description, style = MarketKitTheme.typography.bodyMedium)
        MkButton(store.action, onExplore, size = MkButtonSize.Small, trailingIcon = { MkIcon(MkGlyph.Forward) })
    }
}

@Composable
internal fun Categories(store: Storefront, actions: StoreActions) {
    val spacing = MarketKitTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StoreHomeHeading("Shop by category", Modifier.weight(1f))
            MkButton("See all", { actions.selectSection(StoreDestination.Explore) }, variant = MkButtonVariant.Tertiary, size = MkButtonSize.Small)
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(store.categories, key = Product::category) { product ->
                MkCard(
                    modifier = Modifier.width(HomeSize.categoryWidth),
                    tone = MkCardTone.Subtle,
                    onClick = { actions.selectCategory(product.category) },
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(spacing.xxs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painterResource(product.image),
                            null,
                            Modifier.fillMaxWidth().height(HomeSize.categoryArt),
                            contentScale = ContentScale.Fit,
                        )
                        Text(product.category, Modifier.padding(bottom = spacing.xxs), style = MarketKitTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProductGrid(products: List<Product>, state: StoreState, actions: StoreActions) {
    val spacing = MarketKitTheme.spacing
    val columns = if (LocalDensity.current.fontScale >= 1.6f) 1 else 2
    Column(
        modifier = Modifier.semantics { collectionInfo = CollectionInfo((products.size + columns - 1) / columns, columns) },
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        products.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                row.forEach { product ->
                    StoreProductCard(
                        product,
                        product.id in state.saved,
                        onSave = { actions.toggleSaved(product.id) },
                        onOpen = { actions.openProduct(product.id) },
                        add = { actions.add(product.id) },
                        modifier = Modifier.weight(1f),
                        canAdd = (state.basket[product.id] ?: 0) < product.stock,
                    )
                }
                if (row.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}
