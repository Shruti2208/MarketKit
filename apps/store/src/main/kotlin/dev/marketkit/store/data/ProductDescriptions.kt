package dev.marketkit.store.data

internal data class ProductDescription(val text: String, val highlights: List<String>)

internal val productDescriptions = mapOf(
    "avocado" to ProductDescription(
        "Two organic avocados selected for their creamy flesh and mellow flavour. Slice onto toast, toss into a salad or mash for guacamole.",
        listOf("Ripe & ready", "Organically grown", "Pack of two"),
    ),
    "strawberry" to ProductDescription(
        "British strawberries with a bright, sweet flavour. Serve chilled or fold into yoghurt just before eating.",
        listOf("British grown", "Naturally sweet", "400 g pack"),
    ),
    "tomato" to ProductDescription(
        "Juicy tomatoes left on the vine for their fresh aroma. Slice into salads or roast with olive oil.",
        listOf("On the vine", "Sweet & juicy", "250 g pack"),
    ),
    "blueberry" to ProductDescription(
        "Plump blueberries with a sweet, gently tart finish. Enjoy straight from the pack or scatter over porridge.",
        listOf("Organically grown", "Ready to snack", "150 g pack"),
    ),
    "tee" to ProductDescription(
        "An off-white cotton tee with a straight cut and a ribbed crew neck. Designed for everyday layering.",
        listOf("Cotton fabric", "Regular fit", "Off-white"),
    ),
    "backpack" to ProductDescription(
        "A charcoal backpack with a zipped front pocket and adjustable straps. A simple carry for everyday essentials.",
        listOf("Adjustable straps", "Front pocket", "Black"),
    ),
    "sneakers" to ProductDescription(
        "Low-profile white trainers with a lace-up front and a cushioned footbed, inspired by classic court shoes.",
        listOf("Cushioned footbed", "Lace-up", "White"),
    ),
    "lamp" to ProductDescription(
        "A matte-black desk lamp with an adjustable arm. Direct light onto your desk, desk mat or reading material.",
        listOf("Adjustable arm", "Directional light", "Matte black"),
    ),
    "headphones" to ProductDescription(
        "Navy wireless over-ear headphones with noise cancelling and padded ear cups for commuting or focused listening.",
        listOf("Noise cancelling", "Wireless audio", "Over-ear fit"),
    ),
    "watch" to ProductDescription(
        "A graphite smart watch with activity tracking and a lightweight strap for everyday wear.",
        listOf("Activity tracking", "Touch display", "Graphite"),
    ),
    "laptop" to ProductDescription(
        "A graphite laptop with a 14-inch display and a compact chassis for everyday work and study.",
        listOf("14-inch display", "Compact chassis", "Graphite"),
    ),
    "controller" to ProductDescription(
        "A graphite wireless controller with textured grips and dual analogue sticks.",
        listOf("Wireless play", "Textured grip", "Dual sticks"),
    ),
)
