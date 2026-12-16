package dev.marketkit.store.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.liveRegion
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Product
import dev.marketkit.store.data.productDescriptions

internal class ProductDetailsActions(
    val back: () -> Unit,
    val toggleSaved: () -> Unit,
    val share: () -> Unit,
    val add: (Int) -> Boolean,
    val viewBasket: () -> Unit,
)

@Composable
internal fun ProductDetails(
    product: Product,
    saved: Boolean,
    basketQuantity: Int,
    actions: ProductDetailsActions,
) {
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    val available = (product.stock - basketQuantity).coerceAtLeast(0)
    var requested by rememberSaveable(product.id) { mutableIntStateOf(1) }
    var lastAdded by rememberSaveable(product.id) { mutableIntStateOf(0) }
    val quantity = requested.coerceIn(1, available.coerceAtLeast(1))

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = spacing.xs, vertical = spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MkIconButton(MkGlyph.Back, "Back", actions.back)
                Spacer(Modifier.weight(1f))
                MkIconButton(
                    if (saved) MkGlyph.HeartFilled else MkGlyph.Heart,
                    if (saved) "Remove ${product.name} from saved" else "Save ${product.name}",
                    actions.toggleSaved,
                )
                MkIconButton(MkGlyph.Share, "Share ${product.name}", actions.share)
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = spacing.md, end = spacing.md, bottom = spacing.md),
            ) {
                ProductGallery(product)
                ProductInformation(
                    product = product,
                    description = productDescriptions.getValue(product.id),
                    quantity = quantity,
                    available = available,
                    changeQuantity = { requested = it },
                )
            }
            Surface(color = colors.surface) {
                Column {
                    HorizontalDivider(color = colors.border)
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        if (lastAdded > 0) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.weight(1f)) {
                                    MkBadge(
                                        if (lastAdded == 1) "Added 1 item" else "Added $lastAdded items",
                                        Modifier.semantics {
                                            stateDescription = "Basket quantity for ${product.name}: $basketQuantity."
                                            liveRegion = LiveRegionMode.Polite
                                        },
                                    )
                                }
                                MkButton(
                                    "View basket", actions.viewBasket,
                                    variant = MkButtonVariant.Tertiary, size = MkButtonSize.Small,
                                )
                            }
                        }
                        MkButton(
                            "Add to basket",
                            onClick = {
                                if (actions.add(quantity)) {
                                    lastAdded = quantity
                                    requested = 1
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            size = MkButtonSize.Large,
                            enabled = available > 0,
                            leadingIcon = { MkIcon(MkGlyph.Bag) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProductUnavailable(back: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(MarketKitTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(MarketKitTheme.spacing.md, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Product unavailable", style = MarketKitTheme.typography.titleLarge)
        MkButton("Go back", back, variant = MkButtonVariant.Secondary)
    }
}
