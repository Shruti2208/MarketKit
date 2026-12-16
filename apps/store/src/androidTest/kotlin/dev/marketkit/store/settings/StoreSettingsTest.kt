package dev.marketkit.store.settings

import android.content.Context
import android.graphics.Bitmap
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
import dev.marketkit.components.MarketKitDesignSystem
import dev.marketkit.store.BuildConfig
import dev.marketkit.store.MainActivity
import dev.marketkit.store.testing.clearSessionBaskets
import dev.marketkit.store.testing.openStoreSettings
import java.io.File
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StoreSettingsTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetBasket() = clearSessionBaskets()

    @Test
    fun settingsSaveBrandAndThemeAndKeepTheBrandBasketsSeparate() {
        chooseHomeBrand("Bloom")
        compose.onNodeWithContentDescription("Add Organic avocados to basket").performScrollTo().performClick()
        compose.openStoreSettings()
        select("Mono")
        select("Dark")
        assertSaved("Mono", "Dark")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Mono").assertIsSelected()
        compose.onNodeWithText("Dark").assertIsSelected()
        compose.onNodeWithContentDescription("Back from settings").performClick()
        compose.onNodeWithText("Mono").assertExists()
        compose.onNodeWithContentDescription("Basket, 0 items").assertExists()

        compose.openStoreSettings()
        select("Bloom")
        select("System")
        assertSaved("Bloom", "System")
        compose.onNodeWithContentDescription("Back from settings").performClick()
        compose.onNodeWithText("Bloom").assertExists()
        compose.onNodeWithContentDescription("Basket, 1 item").assertExists()
    }

    @Test
    fun appearanceChangesReturnToTheSameCatalogueCategory() {
        chooseHomeBrand("Bloom")
        compose.onNodeWithText("Berries").performScrollTo().performClick()
        compose.openStoreSettings()
        select("Light")
        compose.onNodeWithContentDescription("Back from settings").performClick()
        compose.onNodeWithText("British strawberries").assertExists()
        compose.onNodeWithText("1 product").assertExists()
        compose.openStoreSettings()
        select("System")
        compose.onNodeWithContentDescription("Back from settings").performClick()
    }

    @Test
    fun settingsShowsVersionsAndAccessibilityAcrossThemes() {
        chooseHomeBrand("Bloom")
        compose.openStoreSettings()
        compose.onNodeWithText("Accessibility").performScrollTo().assertExists()
        compose.onNode(hasText("Store app") and hasText(BuildConfig.VERSION_NAME)).performScrollTo().assertExists()
        compose.onNode(hasText("Design system") and hasText(MarketKitDesignSystem.version)).performScrollTo().assertExists()
        try {
            for (brand in listOf("Bloom", "Mono", "Volt")) {
                select(brand)
                for (mode in listOf("Light", "Dark")) {
                    select(mode)
                    compose.onNodeWithText("Storefront").performScrollTo()
                    captureIfRequested(brand, mode)
                }
            }
        } finally {
            select("Bloom")
            select("System")
            compose.onNodeWithContentDescription("Back from settings").performClick()
        }
    }

    private fun select(option: String) {
        compose.onNodeWithText(option).performScrollTo().performClick().assertIsSelected()
    }

    private fun chooseHomeBrand(brand: String) {
        compose.onNodeWithContentDescription("Switch storefront").performScrollTo().performClick()
        compose.onNode(hasText(brand) and hasClickAction()).performClick()
    }

    private fun assertSaved(brand: String, appearance: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = context.getSharedPreferences("marketkit-store", Context.MODE_PRIVATE)
        assertEquals(brand, preferences.getString("brand", null))
        assertEquals(appearance, preferences.getString("appearance", null))
    }

    private fun captureIfRequested(brand: String, appearance: String) {
        if (InstrumentationRegistry.getArguments().getString("captureSettings") != "true") return
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "settings-screenshots")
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
