package dev.marketkit.store.details

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Product
import kotlinx.coroutines.launch

private val GalleryViews = listOf("Product photo", "Close-up")

@Composable
internal fun ProductGallery(product: Product, modifier: Modifier = Modifier) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val pager = rememberPagerState { GalleryViews.size }
    val scope = rememberCoroutineScope()
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.22f)
                .clip(MarketKitTheme.shapes.panel).background(colors.subtle),
        ) { page ->
            Image(
                painterResource(product.image),
                contentDescription = "${GalleryViews[page]} of ${product.name}",
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    if (page == 1) {
                        scaleX = 1.5f
                        scaleY = 1.5f
                    }
                },
                contentScale = ContentScale.Crop,
            )
        }
        Row(
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.Center,
        ) {
            GalleryViews.forEachIndexed { index, label ->
                val selected = pager.currentPage == index
                Box(
                    Modifier.size(MarketKitTheme.sizing.touchTarget).selectable(selected, role = Role.Tab) {
                        scope.launch { pager.scrollToPage(index) }
                    }.semantics { contentDescription = "Show ${label.lowercase(java.util.Locale.ROOT)}" },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(spacing.xs).background(if (selected) colors.action else colors.controlOutline, CircleShape))
                }
            }
        }
    }
}
