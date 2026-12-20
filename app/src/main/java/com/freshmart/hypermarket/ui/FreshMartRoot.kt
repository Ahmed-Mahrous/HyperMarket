package com.freshmart.hypermarket.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.freshmart.hypermarket.StoreViewModel
import com.freshmart.hypermarket.data.Catalog

private data class TabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreshMartRoot(viewModel: StoreViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val tabs = listOf(
        TabItem("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
        TabItem("categories", "Categories", Icons.Filled.GridView, Icons.Outlined.GridView),
        TabItem("cart", "Cart", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart),
        TabItem("orders", "Orders", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
        TabItem("account", "Account", Icons.Filled.Person, Icons.Outlined.Person)
    )
    val showBottomBar = currentRoute in tabs.map { it.route }
    val cartCount = viewModel.cartCount(state)

    LaunchedEffect(state.lastPlacedOrderId) {
        val orderId = state.lastPlacedOrderId ?: return@LaunchedEffect
        viewModel.consumeLastOrder()
        navController.navigate("orders") {
            popUpTo("home")
        }
        snackbarHostState.showSnackbar("Order $orderId placed")
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (showBottomBar) {
                TopAppBar(title = { Text(tabs.find { it.route == currentRoute }?.label ?: "FreshMart") })
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (tab.route == "cart") {
                                    BadgedBox(badge = {
                                        if (cartCount > 0) Badge { Text("$cartCount") }
                                    }) {
                                        Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(
                    state = state,
                    products = viewModel.visibleProducts(state),
                    onQueryChange = viewModel::setQuery,
                    onCategoryClick = { id ->
                        viewModel.selectCategory(id)
                        if (id != null) viewModel.setQuery("")
                    },
                    onOpenProduct = { navController.navigate("product/$it") },
                    onAdd = viewModel::addToCart,
                    onRemove = viewModel::decrementCart,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onSeeDeals = { navController.navigate("deals") }
                )
            }
            composable("categories") {
                CategoriesScreen(state = state, onOpenCategory = { navController.navigate("category/$it") })
            }
            composable("cart") {
                CartScreen(
                    items = viewModel.cartItems(state),
                    onAdd = viewModel::addToCart,
                    onRemove = viewModel::decrementCart,
                    onDelete = viewModel::removeFromCart,
                    onCheckout = { navController.navigate("checkout") }
                )
            }
            composable("orders") {
                OrdersScreen(orders = state.orders, onOpenOrder = { navController.navigate("order/$it") })
            }
            composable("account") {
                AccountScreen(
                    favoriteCount = state.favorites.size,
                    orderCount = state.orders.size,
                    onOpenFavorites = { navController.navigate("favorites") }
                )
            }
            composable(
                route = "product/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val product = Catalog.productById(entry.arguments?.getString("id").orEmpty())
                if (product == null) {
                    Text("Product not found")
                } else {
                    ProductDetailScreen(
                        product = product,
                        quantity = state.cart[product.id] ?: 0,
                        favorite = product.id in state.favorites,
                        onBack = { navController.popBackStack() },
                        onAdd = { viewModel.addToCart(product.id) },
                        onRemove = { viewModel.decrementCart(product.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(product.id) }
                    )
                }
            }
            composable(
                route = "category/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val categoryId = entry.arguments?.getString("id").orEmpty()
                val category = Catalog.categoryById(categoryId)
                androidx.compose.material3.Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(category?.name ?: "Category") },
                            navigationIcon = {
                                androidx.compose.material3.IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        )
                    }
                ) { inner ->
                    androidx.compose.foundation.layout.Box(Modifier.padding(inner)) {
                        ProductGridScreen(
                            title = category?.name ?: "Category",
                            products = Catalog.products.filter { it.categoryId == categoryId },
                            state = state,
                            onOpenProduct = { navController.navigate("product/$it") },
                            onAdd = viewModel::addToCart,
                            onRemove = viewModel::decrementCart,
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }
                }
            }
            composable("deals") {
                DetailScaffold("Weekly deals", onBack = { navController.popBackStack() }) {
                    ProductGridScreen(
                        title = "Weekly deals",
                        products = Catalog.products.filter { it.deal },
                        state = state,
                        onOpenProduct = { navController.navigate("product/$it") },
                        onAdd = viewModel::addToCart,
                        onRemove = viewModel::decrementCart,
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                }
            }
            composable("favorites") {
                DetailScaffold("Favorites", onBack = { navController.popBackStack() }) {
                    ProductGridScreen(
                        title = "Favorites",
                        products = Catalog.products.filter { it.id in state.favorites },
                        state = state,
                        onOpenProduct = { navController.navigate("product/$it") },
                        onAdd = viewModel::addToCart,
                        onRemove = viewModel::decrementCart,
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                }
            }
            composable("checkout") {
                CheckoutScreen(
                    items = viewModel.cartItems(state),
                    onBack = { navController.popBackStack() },
                    onPlaceOrder = { details -> viewModel.placeOrder(details) }
                )
            }
            composable(
                route = "order/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val order = state.orders.find { it.id == entry.arguments?.getString("id") }
                if (order == null) Text("Order not found") else OrderDetailScreen(order) { navController.popBackStack() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
            content()
        }
    }
}
