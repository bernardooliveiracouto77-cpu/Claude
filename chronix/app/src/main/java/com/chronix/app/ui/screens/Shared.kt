package com.chronix.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.chronix.app.data.Store
import com.chronix.app.data.Watch
import com.chronix.app.data.formatPrice
import com.chronix.app.ui.LocalOpenMenu
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.WatchPhoto
import com.chronix.app.ui.components.Wordmark
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.goTop
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

/** En-tête blanc : menu (ou retour), nom au centre, panier. */
@Composable
fun Header(store: Store, nav: NavHostController, back: Boolean = false, title: String? = null) {
    val openMenu = LocalOpenMenu.current
    Column(Modifier.background(Palette.Blanc).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 10.dp)) {
            Box(
                Modifier.align(Alignment.CenterStart).size(44.dp).plainClick { if (back) nav.popBackStack() else openMenu() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (back) Icons.AutoMirrored.Outlined.ArrowBack else Icons.Outlined.Menu, if (back) "Retour" else "Menu", Modifier.size(24.dp), tint = Palette.Noir)
            }
            if (title == null) Wordmark(Modifier.align(Alignment.Center).plainClick { nav.goTop(Routes.HOME) })
            else Text(title.uppercase(), Modifier.align(Alignment.Center), style = Type.Button, color = Palette.Noir)
            Box(Modifier.align(Alignment.CenterEnd).size(44.dp).plainClick { nav.goTop(Routes.CART) }, contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.ShoppingBag, "Panier", Modifier.size(22.dp), tint = Palette.Noir)
                if (store.count > 0) {
                    Box(
                        Modifier.align(Alignment.Center).offset(x = 10.dp, y = (-9).dp).size(15.dp).background(Palette.Noir, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${store.count}", style = Type.Label.copy(fontSize = 8.5.sp, letterSpacing = 0.sp), color = Palette.Blanc)
                    }
                }
            }
        }
        Hairline()
    }
}

@Composable
fun FavoriteIcon(store: Store, watch: Watch, tint: Color = Palette.Taupe) {
    val fav = store.isFavorite(watch)
    Box(Modifier.size(40.dp).plainClick { store.toggleFavorite(watch) }, contentAlignment = Alignment.Center) {
        Icon(
            if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            if (fav) "Retirer des favoris" else "Ajouter aux favoris",
            Modifier.size(18.dp), tint = if (fav) Palette.Noir else tint,
        )
    }
}

/** Vignette produit : photo sur son fond, puis textes centrés. */
@Composable
fun WatchTile(store: Store, watch: Watch, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.plainClick(onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            WatchPhoto(watch.photos.first(), Modifier.fillMaxWidth().aspectRatio(0.8f), description = watch.title)
            Box(Modifier.align(Alignment.TopEnd)) { FavoriteIcon(store, watch) }
        }
        Spacer(Modifier.height(14.dp))
        Label(watch.collection)
        Spacer(Modifier.height(6.dp))
        Text(watch.name, style = Type.Name, color = Palette.Noir, textAlign = TextAlign.Center, maxLines = 2)
        Spacer(Modifier.height(3.dp))
        Text(watch.caseInfo.uppercase(), style = Type.Small.copy(fontSize = 10.5.sp, letterSpacing = 0.08.sp), color = Palette.TaupeClair)
        Spacer(Modifier.height(8.dp))
        Text(if (watch.onRequest) "Sur demande" else formatPrice(watch.price), style = Type.Small, color = Palette.Taupe)
    }
}

@Composable
fun SummaryRow(label: String, value: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = if (strong) Type.Name else Type.Body, color = if (strong) Palette.Noir else Palette.Taupe)
        Text(value, style = if (strong) Type.Price else Type.Body, color = Palette.Noir)
    }
}
