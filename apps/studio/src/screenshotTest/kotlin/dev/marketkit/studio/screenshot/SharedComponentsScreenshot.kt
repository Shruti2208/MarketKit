package dev.marketkit.studio.screenshot

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.studio.catalogue.CatalogueComponent
import dev.marketkit.studio.catalogue.CatalogueDemo
import dev.marketkit.tokens.MarketKitBrand

private const val PreviewWidth = 393

@PreviewTest
@Preview(widthDp = PreviewWidth, locale = "en-rGB")
@Composable
fun BloomLight() = SharedComponents(MarketKitBrand.Bloom, dark = false)

@PreviewTest
@Preview(widthDp = PreviewWidth, locale = "en-rGB", uiMode = UI_MODE_NIGHT_YES)
@Composable
fun BloomDark() = SharedComponents(MarketKitBrand.Bloom, dark = true)

@PreviewTest
@Preview(widthDp = PreviewWidth, locale = "en-rGB")
@Composable
fun MonoLight() = SharedComponents(MarketKitBrand.Mono, dark = false)

@PreviewTest
@Preview(widthDp = PreviewWidth, locale = "en-rGB", uiMode = UI_MODE_NIGHT_YES)
@Composable
fun MonoDark() = SharedComponents(MarketKitBrand.Mono, dark = true)

@PreviewTest
@Preview(widthDp = PreviewWidth, locale = "en-rGB")
@Composable
fun VoltLight() = SharedComponents(MarketKitBrand.Volt, dark = false)

@PreviewTest
@Preview(widthDp = PreviewWidth, locale = "en-rGB", uiMode = UI_MODE_NIGHT_YES)
@Composable
fun VoltDark() = SharedComponents(MarketKitBrand.Volt, dark = true)

@Composable
private fun SharedComponents(brand: MarketKitBrand, dark: Boolean) {
    MarketKitTheme(brand = brand, darkTheme = dark) {
        val spacing = MarketKitTheme.spacing
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MarketKitTheme.colors.background,
            contentColor = MarketKitTheme.colors.text,
        ) {
            Column(
                modifier = Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(brand.name, style = MarketKitTheme.typography.headlineMedium)
                CatalogueComponent.entries.forEach { component ->
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                        Text(component.name, style = MarketKitTheme.typography.labelMedium)
                        CatalogueDemo(component)
                    }
                }
            }
        }
    }
}
