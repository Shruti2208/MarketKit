package dev.marketkit.studio.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import dev.marketkit.studio.ui.StudioDestination
import dev.marketkit.studio.ui.StudioScreen

@Preview(name = "Component catalogue", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun ComponentCataloguePreview(@PreviewParameter(StudioPreviewThemes::class) theme: StudioPreviewTheme) {
    StudioScreen(
        initialBrand = theme.brand,
        initialMode = theme.mode,
        initialDestination = StudioDestination.Catalogue,
    )
}
