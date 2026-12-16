package dev.marketkit.store.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreSheet

@Composable
internal fun StoreNavigation(section: StoreDestination, basketCount: Int, actions: StoreActions) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    Surface(color = colors.surface) {
        Column {
            HorizontalDivider(color = colors.border)
            Row(
                Modifier.fillMaxWidth().selectableGroup().padding(horizontal = spacing.xxs),
                horizontalArrangement = Arrangement.Center,
            ) {
                StoreNavItem("Home", MkGlyph.Home, section == StoreDestination.Home) {
                    actions.selectSection(StoreDestination.Home)
                }
                StoreNavItem("Explore", MkGlyph.Search, section == StoreDestination.Explore) {
                    actions.selectSection(StoreDestination.Explore)
                }
                if (section == StoreDestination.Explore) {
                    StoreNavItem("Basket", MkGlyph.Bag, count = basketCount) { actions.show(StoreSheet.Basket) }
                } else {
                    StoreNavItem("Saved", MkGlyph.Heart, section == StoreDestination.Saved) {
                        actions.selectSection(StoreDestination.Saved)
                    }
                }
                StoreNavItem("Profile", MkGlyph.Profile) { actions.show(StoreSheet.Preferences) }
            }
        }
    }
}

@Composable
private fun RowScope.StoreNavItem(
    label: String,
    glyph: MkGlyph,
    selected: Boolean? = null,
    count: Int? = null,
    onClick: () -> Unit,
) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val tint = if (selected == true) colors.action else colors.muted
    val button = if (selected == null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier.selectable(selected, role = Role.Tab, onClick = onClick)
    }
    Column(
        Modifier.weight(1f).then(button)
            .semantics {
                if (count != null) {
                    contentDescription = if (count == 1) "Basket, 1 item" else "Basket, $count items"
                    liveRegion = LiveRegionMode.Polite
                }
            }
            .sizeIn(minHeight = MarketKitTheme.sizing.touchTarget).padding(vertical = spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (LocalDensity.current.fontScale < 1.6f) {
            Box {
                MkIcon(glyph, tint = tint)
                if (count != null && count > 0) {
                    MkBadge(count.toString(), Modifier.align(Alignment.TopEnd).offset(x = spacing.sm, y = -spacing.xxs))
                }
            }
        }
        Text(label, style = MarketKitTheme.typography.labelMedium, color = tint)
    }
}
