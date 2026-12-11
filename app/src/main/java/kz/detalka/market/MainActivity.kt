package kz.detalka.market

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kz.detalka.market.ui.AboutScreen
import kz.detalka.market.ui.AdminScreen
import kz.detalka.market.ui.AuthScreen
import kz.detalka.market.ui.CartScreen
import kz.detalka.market.ui.CatalogScreen
import kz.detalka.market.ui.DetalkaTheme
import kz.detalka.market.ui.FavoritesScreen
import kz.detalka.market.ui.OrdersScreen
import kz.detalka.market.ui.PartDetailScreen
import kz.detalka.market.ui.ProfileScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DetalkaTheme { AppRoot() } }
    }
}

private data class Tab(val route: String, val title: String, val icon: ImageVector)

@Composable
fun AppRoot(vm: AppViewModel = viewModel()) {
    val user by vm.user.collectAsState()
    if (user == null) {
        AuthScreen()
        return
    }

    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val cart by vm.cart.collectAsState()
    val tabs = listOf(
        Tab("catalog", "Каталог", Icons.Filled.Home),
        Tab("favorites", "Избранное", Icons.Filled.Favorite),
        Tab("cart", "Корзина", Icons.Filled.ShoppingCart),
        Tab("profile", "Профиль", Icons.Filled.Person)
    )

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (tab.route == "cart" && cart.isNotEmpty()) {
                                    BadgedBox(badge = { Badge { Text("${cart.sumOf { it.qty }}") } }) {
                                        Icon(tab.icon, tab.title)
                                    }
                                } else {
                                    Icon(tab.icon, tab.title)
                                }
                            },
                            label = { Text(tab.title) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = "catalog", modifier = Modifier.padding(pad)) {
            composable("catalog") { CatalogScreen(vm) { nav.navigate("part/$it") } }
            composable("favorites") { FavoritesScreen(vm) { nav.navigate("part/$it") } }
            composable("cart") { CartScreen(vm) { nav.navigate("orders") } }
            composable("profile") {
                ProfileScreen(
                    vm,
                    onOrders = { nav.navigate("orders") },
                    onAbout = { nav.navigate("about") },
                    onAdmin = { nav.navigate("admin") }
                )
            }
            composable("part/{id}") { e ->
                PartDetailScreen(vm, e.arguments?.getString("id").orEmpty()) { nav.popBackStack() }
            }
            composable("orders") { OrdersScreen(vm) { nav.popBackStack() } }
            composable("about") { AboutScreen { nav.popBackStack() } }
            composable("admin") { AdminScreen(vm) { nav.popBackStack() } }
        }
    }
}
