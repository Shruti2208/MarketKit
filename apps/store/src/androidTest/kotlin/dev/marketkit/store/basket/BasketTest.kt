package dev.marketkit.store.basket

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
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
class BasketTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetBasket() = clearSessionBaskets()

    @Test
    fun emptyBasketCanReturnToShoppingAndRemoveTheLastItem() {
        chooseBrand("Bloom")
        openBasket(0)
        compose.onNodeWithText("Your basket is empty").assertExists()
        compose.onNodeWithText("Continue shopping").performClick()
        addFromHome("Organic avocados")
        openBasket(1)
        compose.onNodeWithContentDescription("Decrease quantity for Organic avocados").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Options for Organic avocados").performClick()
        compose.onNodeWithText("Remove Organic avocados").performClick()
        compose.onNodeWithText("Your basket is empty").assertExists()
        compose.onNodeWithContentDescription("Back from basket").performClick()
        compose.onNodeWithContentDescription("Basket, 0 items").assertExists()
    }

    @Test
    fun quantityUpdatesTheSummaryAndFreeDelivery() {
        chooseBrand("Bloom")
        addFromHome("Organic avocados")
        openBasket(1)
        summary("Subtotal", "£3.50")
        summary("Estimated delivery", "£3.50")
        summary("Total", "£7.00")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Organic avocados"))
        val increase = compose.onNodeWithContentDescription("Increase quantity for Organic avocados")
        repeat(7) { increase.performClick() }
        compose.onNodeWithContentDescription("Quantity for Organic avocados: 8").assertExists()
        compose.onNodeWithText("Your basket qualifies for free delivery").assertExists()
        summary("Subtotal", "£28.00")
        summary("Estimated delivery", "Free")
        summary("Total", "£28.00")
        compose.onNodeWithText("Checkout").assertIsEnabled()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Organic avocados"))
        compose.onNodeWithContentDescription("Decrease quantity for Organic avocados").performClick()
        compose.onNodeWithContentDescription("Quantity for Organic avocados: 7").assertExists()
        summary("Estimated delivery", "£3.50")
        summary("Total", "£28.00")
    }

    @Test
    fun basketFollowsTheStorefrontAndAppearance() {
        try {
            for ((brand, products) in listOf(
                "Bloom" to listOf("Organic avocados", "Vine tomatoes", "Blueberries"),
                "Mono" to listOf("Essential cotton tee", "Everyday backpack", "Court trainers"),
                "Volt" to listOf("Wireless headphones", "Smart watch", "Everyday laptop"),
            )) {
                chooseBrand(brand)
                products.forEach(::addFromHome)
                for (appearance in listOf("Light", "Dark")) {
                    chooseAppearance(appearance)
                    openBasket(products.size)
                    compose.onNodeWithText("Your basket").assertExists()
                    compose.onNodeWithText(products.first()).assertExists()
                    captureIfRequested(brand, appearance)
                    compose.onNodeWithContentDescription("Back from basket").performClick()
                }
            }
        } finally {
            val basketBack = compose.onAllNodesWithContentDescription("Back from basket").fetchSemanticsNodes()
            if (basketBack.isNotEmpty()) compose.onNodeWithContentDescription("Back from basket").performClick()
            chooseAppearance("System")
        }
    }

    private fun summary(label: String, value: String) {
        val line = hasText(label) and hasText(value)
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(line)
        compose.onNode(line).assertExists()
    }

    private fun chooseBrand(brand: String) {
        compose.onNodeWithContentDescription("Switch storefront").performScrollTo().performClick()
        compose.onNode(hasText(brand) and hasClickAction()).performClick()
    }

    private fun chooseAppearance(mode: String) {
        compose.onNodeWithText("Profile").performClick()
        compose.onNodeWithText(mode).performClick()
    }

    private fun openBasket(count: Int) {
        val label = if (count == 1) "Basket, 1 item" else "Basket, $count items"
        compose.onNodeWithContentDescription(label).performScrollTo().performClick()
    }

    private fun addFromHome(product: String) {
        compose.onNodeWithContentDescription("Add $product to basket").performScrollTo().performClick()
    }

    private fun captureIfRequested(brand: String, appearance: String) {
        if (InstrumentationRegistry.getArguments().getString("captureBasket") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "basket-screenshots")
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
