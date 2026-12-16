package dev.marketkit.store.home

import android.graphics.Bitmap
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.marketkit.store.MainActivity
import dev.marketkit.store.testing.clearSessionBaskets
import java.io.File
import java.util.Locale
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StoreHomeTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetBasket() = clearSessionBaskets()

    @Test
    fun sameHomeShowsAllThreeStorefronts() {
        for ((brand, headline) in listOf(
            "Bloom" to "Fresh, organic groceries",
            "Mono" to "Modern essentials",
            "Volt" to "Tech for everyday life",
        )) {
            selectBrand(brand)
            compose.onNodeWithText(headline).assertExists()
            captureIfRequested(brand)
        }
    }

    @Test
    fun homeSearchOpensCatalogue() {
        selectBrand("Bloom")
        compose.onNodeWithText("Search groceries").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Blueberries")
        compose.onNodeWithContentDescription("Add Blueberries to basket").assertExists()
        compose.onNodeWithText("Organic avocados").assertDoesNotExist()
    }

    @Test
    fun homeCanSaveProductsAndKeepsBasketCountsSeparate() {
        selectBrand("Bloom")
        compose.onNodeWithContentDescription("Add Organic avocados to basket").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Save Organic avocados").performScrollTo().performClick()
        compose.onNodeWithContentDescription("View saved products").performScrollTo().performClick()
        compose.onNodeWithText("Saved products").assertExists()
        compose.onNodeWithText("Organic avocados").assertExists()
        compose.onNodeWithContentDescription("Basket, 1 item").performScrollTo().performClick()
        compose.onNode(hasText("Subtotal") and hasText("£3.50")).assertExists()
        compose.onNodeWithContentDescription("Back from basket").performClick()
        selectBrand("Volt")
        compose.onNodeWithContentDescription("Basket, 0 items").assertExists()
        selectBrand("Bloom")
        compose.onNodeWithContentDescription("Basket, 1 item").assertExists()
    }

    private fun selectBrand(brand: String) {
        compose.onNodeWithContentDescription("Switch storefront").performScrollTo().performClick()
        compose.onNode(hasText(brand) and hasClickAction()).performClick()
    }

    private fun captureIfRequested(brand: String) {
        if (InstrumentationRegistry.getArguments().getString("captureStore") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "store-screenshots")
        directory.mkdirs()
        val automation = instrumentation.uiAutomation
        // The Android dialog window can still be fading after Compose is idle.
        automation.waitForIdle(700, 5_000)
        val screenshot = checkNotNull(automation.takeScreenshot())
        try {
            File(directory, "${brand.lowercase(Locale.ROOT)}-home.png").outputStream().use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
    }
}
