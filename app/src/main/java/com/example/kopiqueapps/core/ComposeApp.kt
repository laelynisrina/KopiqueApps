package com.example.kopiqueapps.core

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.kopiqueapps.ui.theme.Purple
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.kopiqueapps.feature.cart.CartScreen
import com.example.kopiqueapps.feature.detail.DetailScreen
import com.example.kopiqueapps.feature.favorite.FavoriteScreen
import com.example.kopiqueapps.feature.home.HomeScreen
import com.example.kopiqueapps.feature.login.LoginScreen
import com.example.kopiqueapps.feature.orders.OrdersScreen
import com.example.kopiqueapps.feature.promo.PromoScreen
import com.example.kopiqueapps.feature.search.SearchScreen
import com.example.kopiqueapps.feature.admin.AdminScreen
import com.example.kopiqueapps.ui.theme.KopiqueAppsTheme

@Composable
fun ComposeApp() {
    KopiqueAppsTheme {
        val navController = rememberNavController()
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
        val customerBottomRoutes = listOf(Routes.HOME, Routes.SEARCH, Routes.FAVORITE, Routes.CART, Routes.ORDERS)
        val adminBottomRoutes = listOf(Routes.ADMIN, Routes.ORDERS)
        val showBottom = currentRoute in customerBottomRoutes || currentRoute in adminBottomRoutes

        Scaffold(
            bottomBar = {
                if (showBottom) {
                    if (SessionManager.isAdmin()) {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = currentRoute == Routes.ADMIN,
                                onClick = { navController.navigate(Routes.ADMIN) { popUpTo(Routes.ADMIN) { inclusive = true } } },
                                icon = { Icon(Icons.Default.Dashboard, null) },
                                label = { Text("Dashboard", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFFEDE7FF))
                            )
                            NavigationBarItem(
                                selected = currentRoute == Routes.ORDERS,
                                onClick = { navController.navigate(Routes.ORDERS) },
                                icon = { Icon(Icons.Default.ListAlt, null) },
                                label = { Text("Pesanan", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFFEDE7FF))
                            )
                        }
                    } else {
                        NavigationBar(containerColor = Color.White) {
                            listOf(
                                Triple(Routes.HOME, Icons.Default.Home, "Home"),
                                Triple(Routes.SEARCH, Icons.Default.Search, "Cari"),
                                Triple(Routes.FAVORITE, Icons.Default.Favorite, "Favorit"),
                                Triple(Routes.CART, Icons.Default.ShoppingCart, "Keranjang"),
                                Triple(Routes.ORDERS, Icons.Default.Receipt, "Pesanan")
                            ).forEach { (route, icon, label) ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = { navController.navigate(route) { launchSingleTop = true } },
                                    icon = {
                                        if (route == Routes.CART) {
                                            BadgedBox(badge = { if (CartManager.totalItems > 0) Badge { Text(CartManager.totalItems.toString()) } }) {
                                                Icon(icon, null)
                                            }
                                        } else Icon(icon, null)
                                    },
                                    label = { Text(label, fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFFEDE7FF))
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(navController = navController, startDestination = Routes.LOGIN, modifier = Modifier.padding(innerPadding)) {
                composable(Routes.LOGIN) {
                    LoginScreen(onLoginSuccess = { isAdmin ->
                        if (isAdmin) navController.navigate(Routes.ADMIN) { popUpTo(Routes.LOGIN) { inclusive = true } }
                        else navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    })
                }
                composable(Routes.HOME) {
                    HomeScreen(
                        onMenuClick = { navController.navigate(Routes.detail(it)) },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onPromoClick = { navController.navigate(Routes.PROMO) },
                        onLogout = { SessionManager.logout(); CartManager.clearCart(); navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } }
                    )
                }
                composable(Routes.SEARCH) { SearchScreen(onMenuClick = { navController.navigate(Routes.detail(it)) }) }
                composable(Routes.FAVORITE) { FavoriteScreen(onMenuClick = { navController.navigate(Routes.detail(it)) }) }
                composable(Routes.PROMO) { PromoScreen(onBack = { navController.popBackStack() }) }
                composable(Routes.CART) {
                    CartScreen(
                        onBack = { navController.popBackStack() },
                        onOrderSuccess = { navController.navigate(Routes.ORDERS) { popUpTo(Routes.CART) { inclusive = true } } }
                    )
                }
                composable(Routes.ORDERS) { OrdersScreen(onBack = { navController.popBackStack() }) }
                composable(Routes.ADMIN) {
                    AdminScreen(onLogout = { SessionManager.logout(); navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } })
                }
                composable(Routes.DETAIL, arguments = listOf(navArgument("menuId") { type = NavType.IntType })) { back ->
                    DetailScreen(
                        menuId = back.arguments?.getInt("menuId") ?: 0,
                        onBack = { navController.popBackStack() },
                        onCartClick = { navController.navigate(Routes.CART) }
                    )
                }
                composable("admin_dashboard") {
                    AdminScreen(
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(onLogout: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") }
            )
        }
    ) { padding ->
        Text(
            text = "Halaman Admin",
            modifier = Modifier.padding(padding)
        )
    }
}