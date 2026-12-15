package com.chronix.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chronix.app.data.Store
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.screens.CartScreen
import com.chronix.app.ui.screens.CatalogScreen
import com.chronix.app.ui.screens.CheckoutScreen
import com.chronix.app.ui.screens.DetailScreen
import com.chronix.app.ui.screens.FavoritesScreen
import com.chronix.app.ui.screens.HomeScreen
import com.chronix.app.ui.screens.SplashScreen
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

object Routes {
    const val HOME = "home"
    const val CATALOG = "catalog?filter={filter}"
    const val DETAIL = "detail/{id}"
    const val FAVORITES = "favorites"
    const val CART = "cart"
    const val CHECKOUT = "checkout"

    fun catalog(filter: String = "") = "catalog?filter=$filter"
    fun detail(id: String) = "detail/$id"
}

private data class Tab(val route: String, val nav: String, val label: String, val icon: ImageVector)

@Composable
fun ChronixApp(store: Store, skipSplash: Boolean = false, start: String = Routes.HOME) {
    var splashDone by rememberSaveable { mutableStateOf(skipSplash) }
    val nav = rememberNavController()

    Box(Modifier.fillMaxSize().background(Palette.Ebene)) {
        val entry by nav.currentBackStackEntryAsState()
        val route = entry?.destination?.route
        val tabs = listOf(
            Tab(Routes.HOME, Routes.HOME, "Maison", Icons.Outlined.Watch),
            Tab(Routes.CATALOG, Routes.catalog(), "Collection", Icons.Outlined.GridView),
            Tab(Routes.FAVORITES, Routes.FAVORITES, "Favoris", Icons.Outlined.FavoriteBorder),
            Tab(Routes.CART, Routes.CART, "Panier", Icons.Outlined.ShoppingBag),
        )
        val showBar = tabs.any { it.route == route }

        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                NavHost(
                    nav, startDestination = start,
                    enterTransition = { fadeIn(tween(380)) },
                    exitTransition = { fadeOut(tween(260)) },
                    popEnterTransition = { fadeIn(tween(380)) },
                    popExitTransition = { fadeOut(tween(260)) },
                ) {
                    composable(Routes.HOME) { HomeScreen(store, nav) }
                    composable(
                        Routes.CATALOG,
                        arguments = listOf(navArgument("filter") { type = NavType.StringType; defaultValue = "" }),
                    ) { HomeAwareCatalog(store, nav, it.arguments?.getString("filter").orEmpty()) }
                    composable(Routes.DETAIL, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                        DetailScreen(store, nav, it.arguments?.getString("id").orEmpty())
                    }
                    composable(Routes.FAVORITES) { FavoritesScreen(store, nav) }
                    composable(Routes.CART) { CartScreen(store, nav) }
                    composable(Routes.CHECKOUT) { CheckoutScreen(store, nav) }
                }
            }
            AnimatedVisibility(showBar, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                BottomBar(tabs, route, store.count) { tab -> nav.goTab(tab.nav) }
            }
        }

        AnimatedVisibility(!splashDone, exit = fadeOut(tween(700))) {
            SplashScreen { splashDone = true }
        }
    }
}

@Composable
private fun HomeAwareCatalog(store: Store, nav: NavHostController, filter: String) {
    CatalogScreen(store, nav, filter)
}

fun NavHostController.goTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = false }
        launchSingleTop = true
    }
}

@Composable
private fun BottomBar(tabs: List<Tab>, current: String?, cartCount: Int, onTab: (Tab) -> Unit) {
    Column(Modifier.background(Palette.Ebene).navigationBarsPadding()) {
        Hairline()
        Row(Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            tabs.forEach { tab ->
                val selected = tab.route == current
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(remember { MutableInteractionSource() }, null) { onTab(tab) }
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box {
                        Icon(tab.icon, tab.label, Modifier.size(21.dp), tint = if (selected) Palette.OrClair else Palette.Taupe)
                        if (tab.route == Routes.CART && cartCount > 0) {
                            Box(
                                Modifier.offset(x = 12.dp, y = (-5).dp).size(16.dp).clip(CircleShape).background(Palette.Or),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("$cartCount", style = Type.Label.copy(fontSize = 9.sp, letterSpacing = 0.sp), color = Palette.Ebene)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(tab.label.uppercase(), style = Type.Label.copy(fontSize = 8.5.sp), color = if (selected) Palette.OrClair else Palette.Taupe)
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.size(width = 14.dp, height = 1.dp).background(if (selected) Palette.Or else Palette.Ebene))
                }
            }
        }
    }
}
