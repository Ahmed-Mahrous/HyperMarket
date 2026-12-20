package com.freshmart.hypermarket.data

data class Category(
    val id: String,
    val name: String,
    val emoji: String,
    val tint: Long
)

data class Product(
    val id: String,
    val name: String,
    val categoryId: String,
    val unit: String,
    val price: Double,
    val originalPrice: Double? = null,
    val emoji: String,
    val description: String,
    val inStock: Boolean = true,
    val featured: Boolean = false,
    val deal: Boolean = false
) {
    val discountPercent: Int?
        get() = originalPrice?.let { original ->
            if (original > price) (((original - price) / original) * 100).toInt() else null
        }
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Double get() = product.price * quantity
}

data class DeliveryDetails(
    val fullName: String,
    val phone: String,
    val address: String,
    val notes: String,
    val paymentMethod: String
)

data class Order(
    val id: String,
    val createdAtMillis: Long,
    val items: List<CartItem>,
    val delivery: DeliveryDetails,
    val subtotal: Double,
    val deliveryFee: Double,
    val total: Double,
    val status: String
)

data class StoreUiState(
    val query: String = "",
    val selectedCategoryId: String? = null,
    val cart: Map<String, Int> = emptyMap(),
    val favorites: Set<String> = emptySet(),
    val orders: List<Order> = emptyList(),
    val lastPlacedOrderId: String? = null
)
