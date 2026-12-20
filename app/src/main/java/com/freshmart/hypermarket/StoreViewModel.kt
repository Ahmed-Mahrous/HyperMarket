package com.freshmart.hypermarket

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.freshmart.hypermarket.data.CartItem
import com.freshmart.hypermarket.data.Catalog
import com.freshmart.hypermarket.data.DeliveryDetails
import com.freshmart.hypermarket.data.Order
import com.freshmart.hypermarket.data.Pricing
import com.freshmart.hypermarket.data.Product
import com.freshmart.hypermarket.data.StoreRepository
import com.freshmart.hypermarket.data.StoreUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class StoreViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StoreRepository(application)

    private val _uiState = MutableStateFlow(
        StoreUiState(
            cart = repository.loadCart(),
            favorites = repository.loadFavorites(),
            orders = repository.loadOrders()
        )
    )
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    val products: List<Product> = Catalog.products

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun selectCategory(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun addToCart(productId: String) {
        updateCart { cart ->
            cart.toMutableMap().apply { this[productId] = (this[productId] ?: 0) + 1 }
        }
    }

    fun decrementCart(productId: String) {
        updateCart { cart ->
            val next = (cart[productId] ?: 0) - 1
            cart.toMutableMap().apply {
                if (next <= 0) remove(productId) else this[productId] = next
            }
        }
    }

    fun removeFromCart(productId: String) {
        updateCart { it - productId }
    }

    fun toggleFavorite(productId: String) {
        _uiState.update { state ->
            val favorites = state.favorites.toMutableSet().apply {
                if (!add(productId)) remove(productId)
            }
            repository.saveFavorites(favorites)
            state.copy(favorites = favorites)
        }
    }

    fun cartItems(state: StoreUiState = _uiState.value): List<CartItem> =
        state.cart.mapNotNull { (id, qty) ->
            Catalog.productById(id)?.let { CartItem(it, qty) }
        }

    fun cartCount(state: StoreUiState = _uiState.value): Int = state.cart.values.sum()

    fun visibleProducts(state: StoreUiState = _uiState.value): List<Product> {
        val query = state.query.trim()
        return products.filter { product ->
            val matchesCategory = state.selectedCategoryId == null || product.categoryId == state.selectedCategoryId
            val matchesQuery = query.isEmpty() ||
                product.name.contains(query, ignoreCase = true) ||
                product.description.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    fun placeOrder(details: DeliveryDetails): Order? {
        val items = cartItems()
        if (items.isEmpty()) return null
        val subtotal = Pricing.subtotal(items)
        val deliveryFee = Pricing.deliveryFee(subtotal)
        val order = Order(
            id = "FM-" + UUID.randomUUID().toString().take(8).uppercase(),
            createdAtMillis = System.currentTimeMillis(),
            items = items,
            delivery = details,
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            total = Pricing.total(subtotal),
            status = "Preparing"
        )
        _uiState.update { state ->
            val orders = listOf(order) + state.orders
            repository.saveOrders(orders)
            repository.saveCart(emptyMap())
            state.copy(cart = emptyMap(), orders = orders, lastPlacedOrderId = order.id)
        }
        return order
    }

    fun consumeLastOrder() {
        _uiState.update { it.copy(lastPlacedOrderId = null) }
    }

    private fun updateCart(transform: (Map<String, Int>) -> Map<String, Int>) {
        _uiState.update { state ->
            val cart = transform(state.cart).filterValues { it > 0 }
            repository.saveCart(cart)
            state.copy(cart = cart)
        }
    }
}
