package dev.marketkit.store

import android.app.Application
import dev.marketkit.store.basket.BasketRepository

class StoreApplication : Application() {
    internal val basketRepository = BasketRepository()
}
