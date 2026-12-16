package dev.marketkit.store.testing

import androidx.test.platform.app.InstrumentationRegistry
import dev.marketkit.store.StoreApplication

internal fun clearSessionBaskets() {
    val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as StoreApplication
    val repository = app.basketRepository
    repository.baskets.value.forEach { (brand, basket) -> repository.complete(brand, basket) }
}
