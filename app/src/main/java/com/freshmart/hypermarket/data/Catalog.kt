package com.freshmart.hypermarket.data

object Catalog {
    val categories = listOf(
        Category("produce", "Produce", "🥬", 0xFFDCECC8),
        Category("dairy", "Dairy", "🥛", 0xFFD6E8F5),
        Category("bakery", "Bakery", "🥖", 0xFFF6E3C5),
        Category("meat", "Meat", "🥩", 0xFFF3D0C8),
        Category("drinks", "Drinks", "🧃", 0xFFD9E4F7),
        Category("snacks", "Snacks", "🍪", 0xFFF8E0B8),
        Category("frozen", "Frozen", "🧊", 0xFFD4EEF2),
        Category("home", "Home", "🧴", 0xFFE4DDF2)
    )

    val products = listOf(
        Product("p1", "Bananas", "produce", "1 kg", 1.49, 1.89, "🍌", "Sweet ripe bananas, perfect for breakfast or smoothies.", featured = true, deal = true),
        Product("p2", "Roma Tomatoes", "produce", "1 kg", 2.20, emoji = "🍅", description = "Firm Roma tomatoes for salads, sauces, and roasting.", featured = true),
        Product("p3", "Baby Spinach", "produce", "200 g", 1.80, emoji = "🥬", description = "Washed baby spinach leaves, ready for salads and sautés."),
        Product("p4", "Avocados", "produce", "2 pcs", 2.90, 3.40, "🥑", "Creamy Hass avocados, ripe and ready to eat.", deal = true),
        Product("p5", "Red Apples", "produce", "1 kg", 2.40, emoji = "🍎", description = "Crisp red apples with a sweet finish.", featured = true),
        Product("p6", "Whole Milk", "dairy", "1 L", 1.35, emoji = "🥛", description = "Fresh whole milk from local dairies.", featured = true),
        Product("p7", "Greek Yogurt", "dairy", "500 g", 2.75, 3.20, "🥣", "Thick Greek yogurt with live cultures.", deal = true),
        Product("p8", "Cheddar Cheese", "dairy", "250 g", 3.10, emoji = "🧀", description = "Aged cheddar block for sandwiches and cooking."),
        Product("p9", "Free Range Eggs", "dairy", "12 pcs", 3.40, emoji = "🥚", description = "Large free-range eggs, packed the same day.", featured = true),
        Product("p10", "Sourdough Loaf", "bakery", "1 loaf", 2.60, emoji = "🍞", description = "Crusty sourdough baked in-store every morning.", featured = true),
        Product("p11", "Butter Croissants", "bakery", "4 pcs", 3.20, 3.80, "🥐", "Flaky butter croissants, baked fresh.", deal = true),
        Product("p12", "Bagels", "bakery", "6 pcs", 2.90, emoji = "🥯", description = "Plain bakery bagels, great toasted with cream cheese."),
        Product("p13", "Chicken Breast", "meat", "500 g", 5.40, emoji = "🍗", description = "Boneless skinless chicken breast, trimmed and packed.", featured = true),
        Product("p14", "Beef Mince", "meat", "500 g", 6.10, 6.90, "🥩", "Lean beef mince for burgers, pasta, and kofta.", deal = true),
        Product("p15", "Salmon Fillet", "meat", "300 g", 8.50, emoji = "🐟", description = "Fresh salmon fillet, rich in omega-3."),
        Product("p16", "Orange Juice", "drinks", "1 L", 2.30, emoji = "🍊", description = "100% orange juice with no added sugar.", featured = true),
        Product("p17", "Sparkling Water", "drinks", "6 x 330 ml", 3.00, emoji = "💧", description = "Chilled sparkling water multipack."),
        Product("p18", "Arabic Coffee", "drinks", "250 g", 4.80, 5.50, "☕", "Medium roast Arabic coffee with cardamom notes.", deal = true),
        Product("p19", "Potato Chips", "snacks", "150 g", 1.70, emoji = "🥔", description = "Crispy salted potato chips."),
        Product("p20", "Mixed Nuts", "snacks", "200 g", 4.20, emoji = "🥜", description = "Roasted mixed nuts with a light salt finish.", featured = true),
        Product("p21", "Dark Chocolate", "snacks", "100 g", 2.10, 2.60, "🍫", "70% cocoa dark chocolate bar.", deal = true),
        Product("p22", "Frozen Peas", "frozen", "750 g", 1.90, emoji = "🟢", description = "Garden peas, frozen at peak freshness."),
        Product("p23", "Vanilla Ice Cream", "frozen", "1 L", 3.60, emoji = "🍨", description = "Creamy vanilla ice cream for sharing.", featured = true),
        Product("p24", "Frozen Pizza", "frozen", "400 g", 4.40, 5.10, "🍕", "Stone-baked cheese pizza, ready in 12 minutes.", deal = true),
        Product("p25", "Laundry Detergent", "home", "2 L", 6.80, emoji = "🧴", description = "Concentrated laundry detergent for 40 washes."),
        Product("p26", "Dish Soap", "home", "750 ml", 2.15, emoji = "🫧", description = "Lemon dish soap that cuts through grease."),
        Product("p27", "Paper Towels", "home", "4 rolls", 3.50, emoji = "🧻", description = "Absorbent kitchen paper towels.", featured = true),
        Product("p28", "Olive Oil", "home", "750 ml", 7.20, 8.40, "🫒", "Extra virgin olive oil for cooking and dressing.", deal = true)
    )

    fun categoryById(id: String): Category? = categories.find { it.id == id }

    fun productById(id: String): Product? = products.find { it.id == id }
}
