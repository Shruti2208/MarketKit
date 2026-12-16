package dev.marketkit.store.data

import dev.marketkit.store.R
import dev.marketkit.tokens.MarketKitBrand
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

internal data class Product(
    val id: String,
    val name: String,
    val detail: String,
    val category: String,
    val pence: Int,
    val image: Int,
    val stock: Int = 10,
    val unitsPerPack: Int = 1,
)

internal data class Storefront(
    val tagline: String,
    val searchLabel: String,
    val headline: String,
    val description: String,
    val action: String,
    val promotion: Int,
    val featured: String,
    val products: List<Product>,
) {
    val categories = products.distinctBy(Product::category)

    fun matching(query: String, category: String?, saved: Set<String>?): List<Product> =
        products.filter { product ->
            (category == null || product.category == category) &&
                (saved == null || product.id in saved) &&
                (query.isBlank() || listOf(product.name, product.detail, product.category).any {
                    it.contains(query.trim(), ignoreCase = true)
                })
        }
}

internal val storefronts = mapOf(
    MarketKitBrand.Bloom to Storefront(
        "Naturally better.", "Search groceries", "Fresh, organic groceries",
        "Seasonal produce, handpicked for you.", "Shop now", R.drawable.hero_bloom, "Today’s picks",
        listOf(
            Product("avocado", "Organic avocados", "Pack of 2", "Fruit & veg", 350, R.drawable.avocado, unitsPerPack = 2),
            Product("strawberry", "British strawberries", "400 g", "Berries", 275, R.drawable.strawberry),
            Product("tomato", "Vine tomatoes", "250 g", "Salad", 180, R.drawable.tomato),
            Product("blueberry", "Blueberries", "150 g", "Organic", 250, R.drawable.blueberry),
        ),
    ),
    MarketKitBrand.Mono to Storefront(
        "Less, but better.", "Search fashion & lifestyle", "Modern essentials",
        "Timeless pieces for every day.", "Shop the collection", R.drawable.hero_mono, "New arrivals",
        listOf(
            Product("tee", "Essential cotton tee", "Off-white", "Clothing", 2500, R.drawable.tee),
            Product("backpack", "Everyday backpack", "Black", "Accessories", 5900, R.drawable.backpack),
            Product("sneakers", "Court trainers", "White", "Footwear", 6900, R.drawable.sneakers),
            Product("lamp", "Angle desk lamp", "Matte black", "Home", 4500, R.drawable.lamp),
        ),
    ),
    MarketKitBrand.Volt to Storefront(
        "Power your everyday.", "Search electronics", "Tech for everyday life",
        "The latest devices, all in one place.", "Shop tech", R.drawable.hero_volt, "Featured products",
        listOf(
            Product("headphones", "Wireless headphones", "Noise cancelling", "Audio", 8900, R.drawable.headphones),
            Product("watch", "Smart watch", "Fitness & health", "Wearables", 12900, R.drawable.watch),
            Product("laptop", "Everyday laptop", "14-inch display", "Computing", 54900, R.drawable.laptop),
            Product("controller", "Wireless controller", "Graphite", "Gaming", 4900, R.drawable.controller),
        ),
    ),
)

internal fun price(pence: Int): String =
    NumberFormat.getCurrencyInstance(Locale.UK).format(BigDecimal.valueOf(pence.toLong(), 2))
