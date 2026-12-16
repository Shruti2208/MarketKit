package dev.marketkit.store.basket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.price

@Composable
internal fun DeliveryBanner(quote: BasketQuote) {
    val spacing = MarketKitTheme.spacing
    MkCard(tone = MkCardTone.Accent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MkIcon(MkGlyph.Delivery)
            Text(
                if (quote.untilFreeDelivery == 0) "Your basket qualifies for free delivery"
                else "Spend ${price(quote.untilFreeDelivery)} more for free delivery",
                style = MarketKitTheme.typography.labelLarge,
            )
        }
    }
}
