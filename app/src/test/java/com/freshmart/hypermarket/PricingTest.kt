package com.freshmart.hypermarket

import com.freshmart.hypermarket.data.CartItem
import com.freshmart.hypermarket.data.Catalog
import com.freshmart.hypermarket.data.Pricing
import org.junit.Assert.assertEquals
import org.junit.Test

class PricingTest {
    @Test
    fun deliveryIsFreeAtThreshold() {
        assertEquals(0.0, Pricing.deliveryFee(25.0), 0.0)
        assertEquals(2.99, Pricing.deliveryFee(24.99), 0.0)
        assertEquals(0.0, Pricing.deliveryFee(0.0), 0.0)
    }

    @Test
    fun subtotalAddsLineItems() {
        val bananas = Catalog.productById("p1")!!
        val milk = Catalog.productById("p6")!!
        val items = listOf(CartItem(bananas, 2), CartItem(milk, 1))
        assertEquals(bananas.price * 2 + milk.price, Pricing.subtotal(items), 0.001)
    }
}
