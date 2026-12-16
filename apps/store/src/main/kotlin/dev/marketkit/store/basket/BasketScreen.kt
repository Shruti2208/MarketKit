package dev.marketkit.store.basket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.foundation.MarketKitTheme

@Composable
internal fun BasketScreen(
    quote: BasketQuote,
    back: () -> Unit,
    setQuantity: (String, Int) -> Unit,
) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = spacing.xs, vertical = spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MkIconButton(MkGlyph.Back, "Back from basket", back)
                Text("Your basket", style = MarketKitTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                if (quote.lines.isEmpty()) {
                    item(key = "empty") { EmptyBasket(back) }
                } else {
                    item(key = "delivery") { DeliveryBanner(quote) }
                    itemsIndexed(quote.lines, key = { _, line -> line.product.id }) { index, line ->
                        BasketItem(
                            line,
                            changeQuantity = { quantity -> setQuantity(line.product.id, quantity) },
                            remove = { setQuantity(line.product.id, 0) },
                        )
                        if (index < quote.lines.lastIndex) HorizontalDivider(color = colors.border)
                    }
                    item(key = "summary") { BasketSummary(quote) }
                }
            }
            if (quote.lines.isNotEmpty()) {
                Surface(color = colors.surface) {
                    Column {
                        HorizontalDivider(color = colors.border)
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.sm),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                        ) {
                            MkButton(
                                "Checkout",
                                onClick = {},
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false,
                                size = MkButtonSize.Large,
                                leadingIcon = { MkIcon(MkGlyph.Lock) },
                            )
                            Text(
                                "Checkout is coming soon.",
                                color = colors.muted,
                                style = MarketKitTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyBasket(continueShopping: () -> Unit) {
    val spacing = MarketKitTheme.spacing
    MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            MkIcon(MkGlyph.Bag, tint = MarketKitTheme.colors.action)
            Text("Your basket is empty", style = MarketKitTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text("Add products as you shop and they’ll appear here.", color = MarketKitTheme.colors.muted, textAlign = TextAlign.Center)
            MkButton("Continue shopping", onClick = continueShopping)
        }
    }
}
