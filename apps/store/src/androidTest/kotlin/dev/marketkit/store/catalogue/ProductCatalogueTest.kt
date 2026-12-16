package dev.marketkit.store.catalogue

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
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
class ProductCatalogueTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetBasket() = clearSessionBaskets()

    @Test
    fun categorySortSavedFilterAndBasketWorkOnTheCatalogue() {
        chooseBrand("Bloom")
        compose.onNodeWithText("Explore").performClick()
        compose.onNodeWithText("4 products").assertExists()
        compose.onNode(hasText("Berries") and hasClickAction()).let { chip ->
            chip.performClick().assertIsSelected()
        }
        compose.onNodeWithText("1 product").assertExists()
        compose.onNodeWithText("British strawberries").assertExists()
        compose.onNodeWithText("All").performClick().assertIsSelected()
        compose.onNodeWithText("Sort: Popular").performClick()
        compose.onNodeWithText("Price low to high").performClick()
        compose.onNodeWithText("Sort: Price low to high").assertExists()
        compose.onNodeWithContentDescription("Save Vine tomatoes").performClick()
        compose.onNodeWithContentDescription("Filter products").performClick()
        compose.onNodeWithText("Saved only").performClick()
        compose.onNodeWithText("1 product").assertExists()
        compose.onNodeWithText("Vine tomatoes").assertExists()
        compose.onNodeWithContentDescription("Add Vine tomatoes to basket").performClick()
        compose.onNodeWithContentDescription("Basket, 1 item").performClick()
        compose.onNode(hasText("Subtotal") and hasText("£1.80")).assertExists()
        compose.onNodeWithContentDescription("Back from basket").performClick()
        compose.onNodeWithContentDescription("Back to Home").performClick()
        compose.onNodeWithContentDescription("Basket, 1 item").assertExists()
    }

    @Test
    fun searchShowsEmptyStateAndClearFiltersRestoresResults() {
        chooseBrand("Bloom")
        compose.onNodeWithText("Search groceries").performClick()
        val search = compose.onNode(hasSetTextAction())
        search.performTextInput("no match")
        search.performImeAction()
        compose.onNodeWithText("No products found").assertExists()
        compose.onNodeWithText("Clear filters").performClick()
        compose.onNodeWithText("4 products").assertExists()
    }

    @Test
    fun catalogueUsesTheActiveStorefrontAndAppearance() {
        try {
            for ((brand, featured) in listOf(
                "Bloom" to "Organic avocados",
                "Mono" to "Essential cotton tee",
                "Volt" to "Wireless headphones",
            )) {
                chooseBrand(brand)
                compose.onNodeWithText("Explore").performClick()
                compose.onNodeWithText(featured).assertExists()
                for (appearance in listOf("Light", "Dark")) {
                    chooseAppearance(appearance)
                    compose.onNodeWithText(featured).assertExists()
                    captureIfRequested(brand, appearance)
                }
                compose.onNodeWithContentDescription("Back to Home").performClick()
            }
        } finally {
            chooseAppearance("System")
        }
    }

    private fun chooseBrand(brand: String) {
        compose.onNodeWithContentDescription("Switch storefront").performClick()
        compose.onNode(hasText(brand) and hasClickAction()).performClick()
    }

    private fun chooseAppearance(mode: String) {
        compose.onNodeWithText("Profile").performClick()
        compose.onNodeWithText(mode).performClick()
    }

    private fun captureIfRequested(brand: String, appearance: String) {
        if (InstrumentationRegistry.getArguments().getString("captureCatalogue") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "catalogue-screenshots")
        directory.mkdirs()
        val automation = instrumentation.uiAutomation
        automation.waitForIdle(700, 5_000)
        val screenshot = checkNotNull(automation.takeScreenshot())
        try {
            val filename = "$brand-$appearance.png".lowercase(Locale.ROOT)
            File(directory, filename).outputStream().use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
    }
}
