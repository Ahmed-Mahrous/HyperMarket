package com.freshmart.hypermarket.data

object Pricing {
    const val FREE_DELIVERY_THRESHOLD = 25.0
    const val DELIVERY_FEE = 2.99

    fun subtotal(items: List<CartItem>): Double = items.sumOf { it.lineTotal }

    fun deliveryFee(subtotal: Double): Double =
        if (subtotal <= 0.0 || subtotal >= FREE_DELIVERY_THRESHOLD) 0.0 else DELIVERY_FEE

    fun total(subtotal: Double): Double = subtotal + deliveryFee(subtotal)

    fun format(amount: Double): String = "$" + String.format("%.2f", amount)
}
