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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Lock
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
import com.chronix.app.ui.components.GoldButton
import com.chronix.app.ui.components.GoldRule
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Monogram
import com.chronix.app.ui.components.OutlineButton
import com.chronix.app.ui.components.Overline
import com.chronix.app.ui.components.WatchImage
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

@Composable
fun CartScreen(store: Store, nav: NavHostController) {
    val lines = store.lines
    Column(Modifier.fillMaxSize()) {
        TopBar("Votre panier")
        if (lines.isEmpty()) {
            EmptyState(
                "Votre panier est vide",
                "Parcourez la collection pour y déposer la pièce qui vous ressemble.",
                "Découvrir la collection",
            ) { nav.navigate(Routes.catalog()) }
            return@Column
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp)) {
            item {
                Overline("${store.count} pièce${if (store.count > 1) "s" else ""}")
                Spacer(Modifier.height(16.dp))
            }
            items(lines, key = { it.watch.id }) { line ->
                CartItem(store, line) { nav.navigate(Routes.detail(line.watch.id)) }
            }
            item {
                Hairline()
                Spacer(Modifier.height(24.dp))
                SummaryRow("Sous-total", formatPrice(store.subtotal))
                SummaryRow("Livraison sécurisée", "Offerte")
                SummaryRow("Assurance transport", "Incluse")
                SummaryRow("Écrin & certificat", "Inclus")
                Spacer(Modifier.height(10.dp))
                Hairline()
                Spacer(Modifier.height(10.dp))
                SummaryRow("Total TTC", formatPrice(store.subtotal), strong = true)
                Spacer(Modifier.height(4.dp))
                Text("Dont TVA 20 % : ${formatPrice(store.subtotal / 6)}", style = Type.Small, color = Palette.Taupe)
            }
        }
        Column(Modifier.background(Palette.Ebene)) {
            Hairline()
            GoldButton(
                "Procéder au paiement", { nav.navigate(Routes.CHECKOUT) },
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), icon = Icons.Outlined.Lock,
            )
        }
    }
}

@Composable
private fun CartItem(store: Store, line: CartLine, onOpen: () -> Unit) {
    val w = line.watch
    Column {
        Hairline()
        Row(Modifier.padding(vertical = 18.dp)) {
            WatchImage(w, Modifier.size(width = 96.dp, height = 116.dp).plainClick(onOpen))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Overline(w.brand)
                Spacer(Modifier.height(4.dp))
                Text(w.model, style = Type.Heading.copy(fontSize = Type.Heading.fontSize * 0.86f), color = Palette.Ivoire, modifier = Modifier.plainClick(onOpen))
                Text("Réf. ${w.reference}", style = Type.Small, color = Palette.Taupe)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.border(0.6.dp, Palette.Filet), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(34.dp).plainClick { store.setQuantity(w, line.quantity - 1) }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Remove, "Retirer un", tint = Palette.OrClair, modifier = Modifier.size(14.dp))
                        }
                        Text("${line.quantity}", style = Type.Body, color = Palette.Ivoire, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                        Box(Modifier.size(34.dp).plainClick { store.setQuantity(w, line.quantity + 1) }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Add, "Ajouter un", tint = Palette.OrClair, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(formatPrice(line.total), style = Type.Price.copy(fontSize = Type.Price.fontSize * 0.9f), color = Palette.Ivoire)
                }
                Spacer(Modifier.height(8.dp))
                Text("RETIRER", style = Type.Label, color = Palette.Taupe, modifier = Modifier.plainClick { store.setQuantity(w, 0) }.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
fun EmptyState(title: String, text: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Monogram(size = 52.dp)
        Spacer(Modifier.height(28.dp))
        Text(title, style = Type.Title, color = Palette.Ivoire, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        GoldRule()
        Spacer(Modifier.height(14.dp))
        Text(text, style = Type.Body, color = Palette.TaupeClair, textAlign = TextAlign.Center)
        Spacer(Modifier.height(30.dp))
        OutlineButton(action, onAction, icon = Icons.AutoMirrored.Outlined.ArrowForward)
    }
}

@Composable
fun FavoritesScreen(store: Store, nav: NavHostController) {
    val favs = store.favorites.mapNotNull { Catalog.byId(it) }
    Column(Modifier.fillMaxSize()) {
        TopBar("Vos favoris")
        if (favs.isEmpty()) {
            EmptyState(
                "Aucun favori pour l'instant",
                "Touchez le cœur d'une montre pour la garder ici et y revenir à loisir.",
                "Parcourir la collection",
            ) { nav.navigate(Routes.catalog()) }
            return@Column
        }
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
            contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(30.dp),
        ) {
            items(favs.size, key = { favs[it].id }) { i ->
                WatchCard(store, favs[i]) { nav.navigate(Routes.detail(favs[i].id)) }
            }
        }
    }
}
