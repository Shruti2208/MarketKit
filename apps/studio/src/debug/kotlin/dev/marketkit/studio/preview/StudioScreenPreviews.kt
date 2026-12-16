package dev.marketkit.studio.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.marketkit.studio.PreviewMode
import dev.marketkit.studio.ui.StudioScreen
import dev.marketkit.tokens.MarketKitBrand

@Preview(name = "Studio", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun StudioPreview(@PreviewParameter(StudioPreviewThemes::class) theme: StudioPreviewTheme) {
    StudioScreen(initialBrand = theme.brand, initialMode = theme.mode)
}

internal data class StudioPreviewTheme(val brand: MarketKitBrand, val mode: PreviewMode)

internal class StudioPreviewThemes : PreviewParameterProvider<StudioPreviewTheme> {
    override val values = MarketKitBrand.entries.asSequence().flatMap { brand ->
        PreviewMode.entries.asSequence().map { mode -> StudioPreviewTheme(brand, mode) }
    }

    override fun getDisplayName(index: Int): String =
        values.elementAt(index).let { "${it.brand.name} · ${it.mode.name}" }
}
