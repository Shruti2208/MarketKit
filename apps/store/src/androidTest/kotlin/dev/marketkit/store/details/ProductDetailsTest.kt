package dev.marketkit.store.details

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
class ProductDetailsTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetBasket() = clearSessionBaskets()

    @Test
    fun homeOpensDetailsAndAddsTheSelectedQuantity() {
        chooseBrand("Bloom")
        openProduct("Organic avocados")
        compose.onNodeWithText("£1.75 each").assertExists()
        compose.onNodeWithContentDescription("Decrease quantity").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Show close-up").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithContentDescription("Save Organic avocados").performClick()
        compose.onNodeWithContentDescription("Remove Organic avocados from saved").assertExists()
        compose.onNodeWithText("Product details").performScrollTo().performClick()
        compose.onNodeWithText("Two organic avocados", substring = true).assertExists()
        compose.onNodeWithContentDescription("Increase quantity").performScrollTo().performClick().performClick()
        compose.onNodeWithContentDescription("Quantity: 3").assertExists()
        compose.onNodeWithText("Add to basket").performClick()
        compose.onNodeWithText("Added 3 items").assertExists()
        compose.onNodeWithText("View basket").performClick()
        compose.onNodeWithContentDescription("Quantity for Organic avocados: 3").assertExists()
        compose.onNode(hasText("Subtotal") and hasText("£10.50")).assertExists()
        compose.onNodeWithContentDescription("Back from basket").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Basket, 3 items").assertExists()
    }

    @Test
    fun catalogueReturnKeepsCategoryAndQuantityCannotExceedStock() {
        chooseBrand("Bloom")
        compose.onNodeWithText("Berries").performScrollTo().performClick()
        compose.onNodeWithText("1 product").assertExists()
        compose.onNode(hasText("British strawberries") and hasClickAction()).performClick()
        val increase = compose.onNodeWithContentDescription("Increase quantity").performScrollTo()
        repeat(9) { increase.performClick() }
        increase.assertIsNotEnabled()
        compose.onNodeWithContentDescription("Quantity: 10").assertExists()
        compose.onNodeWithText("Add to basket").performClick()
        compose.onNodeWithText("Added 10 items").assertExists()
        compose.onNodeWithText("Add to basket").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("1 product").assertExists()
        compose.onNodeWithContentDescription("Add British strawberries to basket").assertIsNotEnabled()
    }

    @Test
    fun productDetailsFollowsEachBrandInBothAppearances() {
        try {
            for ((brand, product) in listOf(
                "Bloom" to "Organic avocados",
                "Mono" to "Essential cotton tee",
                "Volt" to "Wireless headphones",
            )) {
                chooseBrand(brand)
                for (appearance in listOf("Light", "Dark")) {
                    chooseAppearance(appearance)
                    openProduct(product)
                    compose.onNodeWithContentDescription("Product photo of $product").assertExists()
                    captureIfRequested(brand, appearance)
                    compose.onNodeWithContentDescription("Back").performClick()
                }
            }
        } finally {
            chooseAppearance("System")
        }
    }

    private fun chooseBrand(brand: String) {
        compose.onNodeWithContentDescription("Switch storefront").performScrollTo().performClick()
        compose.onNode(hasText(brand) and hasClickAction()).performClick()
    }

    private fun chooseAppearance(mode: String) {
        compose.onNodeWithText("Profile").performClick()
        compose.onNodeWithText(mode).performClick()
    }

    private fun openProduct(name: String) {
        compose.onNode(hasText(name) and hasClickAction()).performScrollTo().performClick()
    }

    private fun captureIfRequested(brand: String, appearance: String) {
        if (InstrumentationRegistry.getArguments().getString("captureDetails") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "product-details-screenshots")
        directory.mkdirs()
        val automation = instrumentation.uiAutomation
        automation.waitForIdle(700, 5_000)
        val screenshot = checkNotNull(automation.takeScreenshot())
        try {
            File(directory, "$brand-$appearance.png".lowercase(Locale.ROOT)).outputStream().use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
    }
}
