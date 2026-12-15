package com.chronix.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.CartLine
import com.chronix.app.data.Catalog
import com.chronix.app.data.Store
import com.chronix.app.data.formatPrice
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.BlackButton
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.LineLink
import com.chronix.app.ui.components.WatchPhoto
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

@Composable
fun CartScreen(store: Store, nav: NavHostController) {
    val lines = store.lines
    Column(Modifier.fillMaxSize()) {
        Header(store, nav, back = nav.previousBackStackEntry != null, title = "Panier")
        if (lines.isEmpty()) {
            EmptyState("Votre panier est vide", "Découvrez les pièces des trois maisons.", "Voir toutes les montres") { nav.navigate(Routes.catalog()) }
            return@Column
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)) {
            item {
                Label("${store.count} pièce${if (store.count > 1) "s" else ""}")
                Spacer(Modifier.height(14.dp))
            }
            items(lines, key = { it.watch.id }) { line -> CartItem(store, line) { nav.navigate(Routes.detail(line.watch.id)) } }
            item {
                Hairline()
                Spacer(Modifier.height(20.dp))
                SummaryRow("Sous-total", formatPrice(store.subtotal))
                SummaryRow("Livraison sécurisée et assurée", "Offerte")
                Spacer(Modifier.height(8.dp))
                Hairline()
                Spacer(Modifier.height(8.dp))
                SummaryRow("Total TTC", formatPrice(store.subtotal), strong = true)
                Text("Dont TVA 20 % : ${formatPrice(store.subtotal / 6)}", style = Type.Small, color = Palette.TaupeClair)
            }
        }
        Column(Modifier.background(Palette.Blanc).navigationBarsPadding()) {
            Hairline()
            BlackButton("Passer commande", { nav.navigate(Routes.CHECKOUT) }, Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 22.dp))
        }
    }
}

@Composable
private fun CartItem(store: Store, line: CartLine, onOpen: () -> Unit) {
    val w = line.watch
    Column {
        Hairline()
        Row(Modifier.padding(vertical = 18.dp)) {
            WatchPhoto(w.photos.first(), Modifier.size(width = 92.dp, height = 115.dp).plainClick(onOpen))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Label(w.brand)
                Spacer(Modifier.height(5.dp))
                Text(if (w.name.startsWith(w.collection)) w.name else "${w.collection} ${w.name}", style = Type.Name, color = Palette.Noir, modifier = Modifier.plainClick(onOpen))
                Text(w.reference ?: w.caseInfo, style = Type.Small, color = Palette.Taupe)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.border(0.6.dp, Palette.Filet), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(32.dp).plainClick { store.setQuantity(w, line.quantity - 1) }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Remove, "Retirer un", Modifier.size(13.dp), tint = Palette.Noir)
                        }
                        Text("${line.quantity}", style = Type.Body, color = Palette.Noir, modifier = Modifier.width(20.dp), textAlign = TextAlign.Center)
                        Box(Modifier.size(32.dp).plainClick { store.setQuantity(w, line.quantity + 1) }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Add, "Ajouter un", Modifier.size(13.dp), tint = Palette.Noir)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(formatPrice(line.total), style = Type.Body, color = Palette.Noir)
                }
                Spacer(Modifier.height(6.dp))
                Text("Retirer", style = Type.Small, color = Palette.Taupe, modifier = Modifier.plainClick { store.setQuantity(w, 0) }.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
fun EmptyState(title: String, text: String, action: String, onAction: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(title, style = Type.Display, color = Palette.Noir, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Text(text, style = Type.Body, color = Palette.Taupe, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        LineLink(action, onAction)
    }
}

@Composable
fun FavoritesScreen(store: Store, nav: NavHostController) {
    val favs = store.favorites.mapNotNull { Catalog.byId(it) }
    Column(Modifier.fillMaxSize()) {
        Header(store, nav, back = nav.previousBackStackEntry != null, title = "Favoris")
        if (favs.isEmpty()) {
            EmptyState("Aucun favori", "Touchez le cœur d'une montre pour la retrouver ici.", "Voir toutes les montres") { nav.navigate(Routes.catalog()) }
            return@Column
        }
        LazyVerticalGrid(
            GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(36.dp),
        ) {
            items(favs, key = { it.id }) { w -> WatchTile(store, w) { nav.navigate(Routes.detail(w.id)) } }
        }
    }
}
