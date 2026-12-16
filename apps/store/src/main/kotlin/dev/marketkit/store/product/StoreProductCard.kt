package dev.marketkit.store.product

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Product
import dev.marketkit.store.data.price

private val CatalogueArtHeight = 134.dp
private val FeaturedArtHeight = 102.dp

@Composable
internal fun StoreProductCard(
    product: Product,
    saved: Boolean,
    onSave: () -> Unit,
    onOpen: () -> Unit,
    add: () -> Unit,
    modifier: Modifier = Modifier,
    compactAction: Boolean = false,
    canAdd: Boolean = true,
) {
    val sizing = MarketKitTheme.sizing
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    MkCard(modifier = modifier, outlined = true) {
        Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "View product details", onClick = onOpen)) {
            Box(Modifier.fillMaxWidth().height(if (compactAction) CatalogueArtHeight else FeaturedArtHeight)) {
                Image(painterResource(product.image), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Surface(
                    Modifier.align(Alignment.TopEnd).padding(spacing.xxs),
                    shape = MarketKitTheme.shapes.small,
                    color = colors.surface,
                    contentColor = colors.action,
                ) {
                    MkIconButton(
                        if (saved) MkGlyph.HeartFilled else MkGlyph.Heart,
                        if (saved) "Remove ${product.name} from saved" else "Save ${product.name}",
                        onSave,
                    )
                }
            }
            Column(
                Modifier.padding(start = spacing.xs, end = spacing.xs, top = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs),
            ) {
                Text(product.name, style = MarketKitTheme.typography.titleSmall)
                Text(product.detail, style = MarketKitTheme.typography.bodySmall, color = colors.muted)
            }
        }
        Column(Modifier.padding(start = spacing.xs, end = spacing.xs, top = spacing.xxs, bottom = spacing.xs), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            val addLabel = "Add ${product.name} to basket"
            if (compactAction) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(price(product.pence), Modifier.weight(1f), style = MarketKitTheme.typography.titleMedium, color = colors.action)
                    Surface(shape = MarketKitTheme.shapes.control, color = colors.accent, contentColor = colors.onAccent) {
                        MkIconButton(MkGlyph.Plus, addLabel, add, enabled = canAdd)
                    }
                }
            } else {
                Text(price(product.pence), style = MarketKitTheme.typography.titleMedium, color = colors.action)
                MkButton(
                    "Add",
                    add,
                    Modifier.fillMaxWidth().semantics { contentDescription = addLabel },
                    size = MkButtonSize.Small,
                    enabled = canAdd,
                    leadingIcon = { MkIcon(MkGlyph.Bag, Modifier.size(sizing.smallIcon)) },
                )
            }
        }
    }
}
