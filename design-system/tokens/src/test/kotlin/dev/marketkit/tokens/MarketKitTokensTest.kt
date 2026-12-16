package dev.marketkit.tokens

import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketKitTokensTest {
    @Test
    fun eachBrandHasDistinctLightAndDarkPalettes() {
        val palettes = MarketKitBrand.entries.flatMap { brand ->
            listOf(brand.tokens(dark = false), brand.tokens(dark = true))
        }
        assertEquals(6, palettes.map { it.colors }.distinct().size)
        for (brand in MarketKitBrand.entries) {
            val light = brand.tokens(dark = false)
            val dark = brand.tokens(dark = true)
            assertNotEquals(light.colors.background, dark.colors.background)
            assertEquals(light.displayFamily, dark.displayFamily)
            assertEquals(light.panelRadius, dark.panelRadius)
        }
    }

    @Test
    fun studioTextAndControlPairsMeetContrastThresholds() {
        for (brand in MarketKitBrand.entries) {
            for (dark in listOf(false, true)) {
                val colors = brand.tokens(dark).colors
                val textPairs = listOf(
                    colors.text to colors.background,
                    colors.text to colors.surface,
                    colors.text to colors.subtle,
                    colors.muted to colors.background,
                    colors.muted to colors.surface,
                    colors.action to colors.surface,
                    colors.action to colors.subtle,
                    colors.error to colors.surface,
                    colors.onAction to colors.action,
                    colors.onAccent to colors.accent,
                )
                for ((foreground, background) in textPairs) {
                    assertContrast(brand, dark, foreground, background, 4.5)
                }
                assertContrast(brand, dark, colors.controlOutline, colors.surface, 3.0)
                assertContrast(brand, dark, colors.controlOutline, colors.background, 3.0)
            }
        }
    }

    private fun assertContrast(brand: MarketKitBrand, dark: Boolean, fg: Int, bg: Int, minimum: Double) {
        val lightness = listOf(luminance(fg), luminance(bg)).sorted()
        val ratio = (lightness[1] + 0.05) / (lightness[0] + 0.05)
        assertTrue("$brand dark=$dark ${fg.toString(16)} on ${bg.toString(16)} has ratio $ratio", ratio >= minimum)
    }

    private fun luminance(rgb: Int): Double {
        val weights = listOf(0.2126, 0.7152, 0.0722)
        return listOf(16, 8, 0).zip(weights).sumOf { (shift, weight) ->
            val channel = ((rgb shr shift) and 0xFF) / 255.0
            val linear = if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
            weight * linear
        }
    }
}
