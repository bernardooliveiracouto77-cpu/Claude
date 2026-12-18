package com.chronix.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chronix.app.data.Catalog
import com.chronix.app.data.Store
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.Wordmark
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.screens.CartScreen
import com.chronix.app.ui.screens.CatalogScreen
import com.chronix.app.ui.screens.CheckoutScreen
import com.chronix.app.ui.screens.DetailScreen
import com.chronix.app.ui.screens.FavoritesScreen
import com.chronix.app.ui.screens.HomeScreen
import com.chronix.app.ui.screens.SettingsScreen
import com.chronix.app.ui.screens.SplashScreen
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val CATALOG = "catalog?filter={filter}"
    const val DETAIL = "detail/{id}"
    const val FAVORITES = "favorites"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val SETTINGS = "settings"

    fun catalog(filter: String = "") = "catalog?filter=$filter"
    fun detail(id: String) = "detail/$id"
}

/** Ouvre le menu latéral depuis n'importe quel écran. */
val LocalOpenMenu = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun ChronixApp(store: Store, skipSplash: Boolean = false, start: String = Routes.HOME) {
    var splashDone by rememberSaveable { mutableStateOf(skipSplash) }
    val nav = rememberNavController()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    fun go(route: String) {
        scope.launch { drawer.close() }
        nav.navigate(route) { popUpTo(Routes.HOME); launchSingleTop = true }
    }

    Box(Modifier.fillMaxSize().background(Palette.Blanc)) {
        ModalNavigationDrawer(
            drawerState = drawer,
            scrimColor = Color.Black.copy(alpha = 0.25f),
            drawerContent = { Menu(store, ::go) },
        ) {
            CompositionLocalProvider(LocalOpenMenu provides { scope.launch { drawer.open() } }) {
                NavHost(
                    nav, startDestination = start,
                    modifier = Modifier.background(Palette.Blanc),
                    enterTransition = { fadeIn(tween(350)) },
                    exitTransition = { fadeOut(tween(200)) },
                    popEnterTransition = { fadeIn(tween(350)) },
                    popExitTransition = { fadeOut(tween(200)) },
                ) {
                    composable(Routes.HOME) { HomeScreen(store, nav) }
                    composable(
                        Routes.CATALOG,
                        arguments = listOf(navArgument("filter") { type = NavType.StringType; defaultValue = "" }),
                    ) { CatalogScreen(store, nav, it.arguments?.getString("filter").orEmpty()) }
                    composable(Routes.DETAIL, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                        DetailScreen(store, nav, it.arguments?.getString("id").orEmpty())
                    }
                    composable(Routes.FAVORITES) { FavoritesScreen(store, nav) }
                    composable(Routes.CART) { CartScreen(store, nav) }
                    composable(Routes.CHECKOUT) { CheckoutScreen(store, nav) }
                    composable(Routes.SETTINGS) { SettingsScreen(store, nav) }
                }
            }
        }
        AnimatedVisibility(!splashDone, exit = fadeOut(tween(600))) {
            SplashScreen { splashDone = true }
        }
    }
}

@Composable
private fun Menu(store: Store, go: (String) -> Unit) {
    Column(
        Modifier.fillMaxHeight().width(300.dp).background(Palette.Blanc).verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 28.dp),
    ) {
        Spacer(Modifier.height(22.dp))
        Wordmark()
        Spacer(Modifier.height(36.dp))
        MenuItem("Accueil") { go(Routes.HOME) }
        MenuItem("Toutes les montres") { go(Routes.catalog()) }
        Spacer(Modifier.height(26.dp))
        Label("Maisons")
        Spacer(Modifier.height(8.dp))
        Catalog.brands.forEach { b -> MenuItem(b) { go(Routes.catalog("brand:$b")) } }
        Spacer(Modifier.height(26.dp))
        Label("Écriture")
        Spacer(Modifier.height(8.dp))
        MenuItem("Montblanc") { go(Routes.catalog("pens")) }
        Spacer(Modifier.height(26.dp))
        Hairline()
        Spacer(Modifier.height(16.dp))
        MenuItem("Favoris" + if (store.favorites.isNotEmpty()) " (${store.favorites.size})" else "") { go(Routes.FAVORITES) }
        MenuItem("Panier" + if (store.count > 0) " (${store.count})" else "") { go(Routes.CART) }
        MenuItem("Paramètres") { go(Routes.SETTINGS) }
    }
}

@Composable
private fun MenuItem(text: String, onClick: () -> Unit) {
    Text(text, Modifier.plainClick(onClick).padding(vertical = 11.dp), style = Type.Title.copy(fontSize = Type.Title.fontSize * 0.9f), color = Palette.Noir)
}

fun NavHostController.goTop(route: String) = navigate(route) { popUpTo(Routes.HOME); launchSingleTop = true }
