package com.chronix.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.Catalog
import com.chronix.app.data.Category
import com.chronix.app.data.Store
import com.chronix.app.data.formatPrice
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.GoldButton
import com.chronix.app.ui.components.GoldRule
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Monogram
import com.chronix.app.ui.components.Overline
import com.chronix.app.ui.components.SectionTitle
import com.chronix.app.ui.components.WatchImage
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(store: Store, nav: NavHostController) {
    Column(Modifier.fillMaxSize()) {
        TopBar()
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 40.dp)) {
            item { Hero(nav) }
            item {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Overline("Notre maison")
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "« Le temps est le seul luxe qui ne s'achète pas.\nNous en offrons la plus belle mesure. »",
                        style = Type.Italic.copy(fontSize = Type.Italic.fontSize * 1.1f), color = Palette.Ivoire, textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    GoldRule()
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "Chronix réunit une sélection de garde-temps neufs issus des plus grandes manufactures, " +
                            "choisis pour leur histoire, leur facture et leur caractère.",
                        style = Type.Body, color = Palette.TaupeClair, textAlign = TextAlign.Center,
                    )
                }
            }
            item {
                SectionTitle("Sélection", "Pièces d'exception", Modifier.padding(horizontal = 24.dp))
                Spacer(Modifier.height(24.dp))
            }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(Catalog.featured) { w ->
                        WatchCard(store, w, Modifier.width(210.dp)) { nav.navigate(Routes.detail(w.id)) }
                    }
                }
            }
            item {
                Spacer(Modifier.height(52.dp))
                SectionTitle("Univers", "Explorer par usage", Modifier.padding(horizontal = 24.dp))
                Spacer(Modifier.height(20.dp))
            }
            items(Category.entries.toList()) { cat ->
                val pieces = Catalog.watches.filter { it.category == cat }
                CategoryRow(cat.label, "${pieces.size} pièces · dès ${formatPrice(pieces.minOf { it.price })}") {
                    nav.navigate(Routes.catalog("cat:${cat.name}"))
                }
            }
            item {
                Spacer(Modifier.height(52.dp))
                Promises()
            }
            item {
                Spacer(Modifier.height(52.dp))
                SectionTitle("Manufactures", "Les Maisons", Modifier.padding(horizontal = 24.dp))
                Spacer(Modifier.height(20.dp))
                Brands(nav)
            }
            item { Footer() }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun Hero(nav: NavHostController) {
    val pager = rememberPagerState { Catalog.featured.size }
    LaunchedEffect(pager) {
        while (true) {
            delay(4500)
            pager.animateScrollToPage((pager.currentPage + 1) % Catalog.featured.size)
        }
    }
    Column {
        Box {
            HorizontalPager(pager, Modifier.fillMaxWidth().aspectRatio(0.92f)) { page ->
                val w = Catalog.featured[page]
                Box(Modifier.fillMaxSize().plainClick { nav.navigate(Routes.detail(w.id)) }) {
                    WatchImage(w, Modifier.fillMaxSize())
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(0.55f to Color.Transparent, 1f to Palette.Ebene),
                        ),
                    )
                    Column(Modifier.align(Alignment.BottomStart).padding(24.dp)) {
                        Overline(w.brand, color = Palette.OrClair)
                        Spacer(Modifier.height(6.dp))
                        Text(w.model, style = Type.Title, color = Palette.Ivoire)
                    }
                }
            }
            Row(Modifier.align(Alignment.BottomEnd).padding(28.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(Catalog.featured.size) {
                    Box(Modifier.size(width = if (it == pager.currentPage) 18.dp else 6.dp, height = 1.5.dp).background(if (it == pager.currentPage) Palette.Or else Palette.Taupe))
                }
            }
        }
        Column(Modifier.padding(horizontal = 24.dp).padding(top = 28.dp)) {
            Overline("Collection 2026")
            Spacer(Modifier.height(12.dp))
            Text("L'art du temps,\nà votre poignet.", style = Type.Display, color = Palette.Ivoire)
            Spacer(Modifier.height(24.dp))
            GoldButton("Découvrir la collection", { nav.navigate(Routes.catalog()) }, Modifier.fillMaxWidth(), icon = Icons.AutoMirrored.Outlined.ArrowForward)
        }
    }
}

@Composable
private fun CategoryRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(Modifier.plainClick(onClick).padding(horizontal = 24.dp)) {
        Hairline()
        Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = Type.Heading, color = Palette.Ivoire)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = Type.Small, color = Palette.Taupe)
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Palette.Or, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun Promises() {
    Column(
        Modifier.fillMaxWidth().background(Palette.Ebene2).padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Overline("Nos engagements")
        Spacer(Modifier.height(12.dp))
        Text("Le service d'une maison", style = Type.Title, color = Palette.Ivoire)
        Spacer(Modifier.height(28.dp))
        val items = listOf(
            Triple(Icons.Outlined.Verified, "Authenticité", "Pièces neuves, scellées, accompagnées de leurs papiers d'origine."),
            Triple(Icons.Outlined.WorkspacePremium, "Garantie internationale", "Garantie constructeur de deux à huit ans selon la maison."),
            Triple(Icons.Outlined.LocalShipping, "Livraison assurée", "Remise en main propre ou transport sécurisé, offert."),
            Triple(Icons.Outlined.Inventory2, "Écrin Chronix", "Chaque pièce est présentée dans son coffret et notre écrin signature."),
        )
        items.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { (icon, title, text) -> Promise(icon, title, text, Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Promise(icon: ImageVector, title: String, text: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(48.dp).border(0.6.dp, Palette.Or), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Palette.OrClair, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(title.uppercase(), style = Type.Label, color = Palette.Ivoire, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(text, style = Type.Small, color = Palette.Taupe, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Brands(nav: NavHostController) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        Catalog.brands.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { brand ->
                    val n = Catalog.watches.count { it.brand == brand }
                    Column(
                        Modifier.weight(1f).border(0.5.dp, Palette.Filet).plainClick { nav.navigate(Routes.catalog("brand:$brand")) }
                            .padding(vertical = 18.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(brand, style = Type.Heading.copy(fontSize = Type.Heading.fontSize * 0.82f), color = Palette.Ivoire, textAlign = TextAlign.Center, maxLines = 1)
                        Spacer(Modifier.height(4.dp))
                        Text(if (n > 1) "$n modèles" else "1 modèle", style = Type.Small, color = Palette.Taupe)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Footer() {
    Column(Modifier.fillMaxWidth().padding(top = 56.dp, start = 24.dp, end = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Monogram(size = 44.dp)
        Spacer(Modifier.height(18.dp))
        Text("Chronix", style = Type.Heading, color = Palette.Ivoire)
        Spacer(Modifier.height(6.dp))
        Text("Vitrine privée de démonstration", style = Type.Italic.copy(fontSize = Type.Italic.fontSize * 0.85f), color = Palette.OrClair)
        Spacer(Modifier.height(14.dp))
        Text(
            "Prix publics indicatifs en neuf, TTC. Aucune transaction réelle n'est effectuée sur cette application.",
            style = Type.Small, color = Palette.Taupe, textAlign = TextAlign.Center,
        )
    }
}
