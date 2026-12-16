package dev.marketkit.store.order

import android.graphics.Bitmap
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.marketkit.store.MainActivity
import dev.marketkit.store.testing.clearSessionBaskets
import dev.marketkit.store.testing.fillSampleCheckout
import java.io.File
import java.util.Locale
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrderConfirmationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetBasket() = clearSessionBaskets()

    @Test
    fun confirmationSurvivesRecreationAndBackReturnsHome() {
        chooseBrand("Bloom")
        addFromHome("Organic avocados")
        placeOrder(1)
        compose.onNode(hasText("Total") and hasText("£7.00")).assertExists()
        val reference = reference()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(reference).assertExists()
        compose.onNodeWithText("1 × Organic avocados").assertExists()
        compose.onNode(hasText("Total") and hasText("£7.00")).assertExists()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Fresh, organic groceries").assertExists()
        compose.onNodeWithContentDescription("Basket, 0 items").assertExists()
        compose.onNodeWithText("Place demo order").assertDoesNotExist()
    }

    @Test
    fun showsTheOrderForAllThreeBrandsAndBothAppearances() {
        try {
            for ((brand, products) in listOf(
                "Bloom" to listOf("Organic avocados", "British strawberries"),
                "Mono" to listOf("Essential cotton tee", "Everyday backpack"),
                "Volt" to listOf("Wireless headphones", "Smart watch"),
            )) {
                chooseBrand(brand)
                for (appearance in listOf("Light", "Dark")) {
                    chooseAppearance(appearance)
                    products.forEach(::addFromHome)
                    placeOrder(products.size)
                    products.forEach { compose.onNodeWithText("1 × $it").assertExists() }
                    captureIfRequested(brand, appearance)
                    compose.onNodeWithText("Continue shopping").performClick()
                    compose.onNodeWithContentDescription("Basket, 0 items").assertExists()
                }
            }
        } finally {
            if (compose.onAllNodesWithText("Demo order placed").fetchSemanticsNodes().isNotEmpty()) {
                compose.onNodeWithText("Continue shopping").performClick()
            }
            if (compose.onAllNodesWithText("Profile").fetchSemanticsNodes().isNotEmpty()) chooseAppearance("System")
        }
    }

    private fun reference(): String {
        val node = compose.onNodeWithText("Order reference MK-", substring = true).fetchSemanticsNode()
        return node.config[androidx.compose.ui.semantics.SemanticsProperties.Text].single().text
    }

    private fun placeOrder(count: Int) {
        val label = if (count == 1) "Basket, 1 item" else "Basket, $count items"
        compose.onNodeWithContentDescription(label).performScrollTo().performClick()
        compose.onNode(hasText("Checkout") and hasClickAction()).performClick()
        compose.fillSampleCheckout()
        compose.onNodeWithText("Place demo order").performClick()
        compose.onNodeWithText("Demo order placed").assertExists()
        compose.onNodeWithText("Order reference MK-", substring = true).assertExists()
    }

    private fun chooseBrand(brand: String) {
        compose.onNodeWithContentDescription("Switch storefront").performScrollTo().performClick()
        compose.onNode(hasText(brand) and hasClickAction()).performClick()
    }

    private fun chooseAppearance(mode: String) {
        compose.onNodeWithText("Profile").performClick()
        compose.onNodeWithText(mode).performClick()
    }

    private fun addFromHome(product: String) {
        compose.onNodeWithContentDescription("Add $product to basket").performScrollTo().performClick()
    }

    private fun captureIfRequested(brand: String, appearance: String) {
        if (InstrumentationRegistry.getArguments().getString("captureConfirmation") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "confirmation-screenshots")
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
