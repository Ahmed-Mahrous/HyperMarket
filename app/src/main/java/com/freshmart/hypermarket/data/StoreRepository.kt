package com.freshmart.hypermarket.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class StoreRepository(context: Context) {
    private val prefs = context.getSharedPreferences("freshmart_store", Context.MODE_PRIVATE)

    fun loadCart(): Map<String, Int> {
        val raw = prefs.getString(KEY_CART, null) ?: return emptyMap()
        val json = JSONObject(raw)
        return json.keys().asSequence().associateWith { json.getInt(it) }.filterValues { it > 0 }
    }

    fun saveCart(cart: Map<String, Int>) {
        val json = JSONObject()
        cart.filterValues { it > 0 }.forEach { (id, qty) -> json.put(id, qty) }
        prefs.edit().putString(KEY_CART, json.toString()).apply()
    }

    fun loadFavorites(): Set<String> {
        val raw = prefs.getString(KEY_FAVORITES, null) ?: return emptySet()
        val array = JSONArray(raw)
        return buildSet {
            for (i in 0 until array.length()) add(array.getString(i))
        }
    }

    fun saveFavorites(favorites: Set<String>) {
        val array = JSONArray()
        favorites.forEach { array.put(it) }
        prefs.edit().putString(KEY_FAVORITES, array.toString()).apply()
    }

    fun loadOrders(): List<Order> {
        val raw = prefs.getString(KEY_ORDERS, null) ?: return emptyList()
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) add(array.getJSONObject(i).toOrder())
        }
    }

    fun saveOrders(orders: List<Order>) {
        val array = JSONArray()
        orders.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_ORDERS, array.toString()).apply()
    }

    private fun Order.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("createdAtMillis", createdAtMillis)
        put("subtotal", subtotal)
        put("deliveryFee", deliveryFee)
        put("total", total)
        put("status", status)
        put("delivery", JSONObject().apply {
            put("fullName", delivery.fullName)
            put("phone", delivery.phone)
            put("address", delivery.address)
            put("notes", delivery.notes)
            put("paymentMethod", delivery.paymentMethod)
        })
        put("items", JSONArray().apply {
            items.forEach { item ->
                put(JSONObject().apply {
                    put("productId", item.product.id)
                    put("quantity", item.quantity)
                })
            }
        })
    }

    private fun JSONObject.toOrder(): Order {
        val itemsJson = getJSONArray("items")
        val items = buildList {
            for (i in 0 until itemsJson.length()) {
                val item = itemsJson.getJSONObject(i)
                val product = Catalog.productById(item.getString("productId")) ?: continue
                add(CartItem(product, item.getInt("quantity")))
            }
        }
        val deliveryJson = getJSONObject("delivery")
        return Order(
            id = getString("id"),
            createdAtMillis = getLong("createdAtMillis"),
            items = items,
            delivery = DeliveryDetails(
                fullName = deliveryJson.getString("fullName"),
                phone = deliveryJson.getString("phone"),
                address = deliveryJson.getString("address"),
                notes = deliveryJson.optString("notes"),
                paymentMethod = deliveryJson.getString("paymentMethod")
            ),
            subtotal = getDouble("subtotal"),
            deliveryFee = getDouble("deliveryFee"),
            total = getDouble("total"),
            status = getString("status")
        )
    }

    companion object {
        private const val KEY_CART = "cart"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_ORDERS = "orders"
    }
}
