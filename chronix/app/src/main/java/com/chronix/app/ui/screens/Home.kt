package com.chronix.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.AP
import com.chronix.app.data.Catalog
import com.chronix.app.data.PATEK
import com.chronix.app.data.Store
import com.chronix.app.data.VC
import com.chronix.app.data.MONTBLANC
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.LineLink
import com.chronix.app.ui.components.WatchPhoto
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

@Composable
fun HomeScreen(store: Store, nav: NavHostController) {
    Column(Modifier.fillMaxSize()) {
        Header(store, nav)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 48.dp)) {
            item {
                Editorial(
                    photo = "ap-royal-oak-qp", ratio = 0.756f,
                    label = "Nouveauté · Audemars Piguet",
                    title = "Royal Oak\nQuantième Perpétuel",
                    text = "Le calibre 7138 fait son entrée dans la collection, sous un cadran bleu ton sur ton.",
                    link = "Découvrir",
                ) { nav.navigate(Routes.detail("ap-royal-oak-qp")) }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Label("Chronix")
                    Spacer(Modifier.height(14.dp))
                    Text("Trois maisons,\nune même exigence.", style = Type.Display, color = Palette.Noir, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "Patek Philippe, Audemars Piguet et Vacheron Constantin. Des pièces neuves, choisies une à une.",
                        style = Type.Body, color = Palette.Taupe, textAlign = TextAlign.Center,
                    )
                }
            }
            item { BrandSection(store, nav, PATEK) }
            item {
                Spacer(Modifier.height(64.dp))
                Editorial(
                    photo = "vc-celestia", ratio = 0.8f,
                    label = "Pièces d'exception · Vacheron Constantin",
                    title = "Les Cabinotiers\nCelestia",
                    text = "Vingt-trois complications astronomiques et trois semaines de réserve de marche. Présentée en salon privé, sur rendez-vous.",
                    link = "Découvrir",
                ) { nav.navigate(Routes.detail("vc-celestia")) }
            }
            item { Spacer(Modifier.height(64.dp)); BrandSection(store, nav, AP) }
            item { Spacer(Modifier.height(64.dp)); BrandSection(store, nav, VC) }
            item { Spacer(Modifier.height(64.dp)); BrandSection(store, nav, MONTBLANC) }
            item { Footer() }
        }
    }
}

@Composable
private fun Editorial(photo: String, ratio: Float, label: String, title: String, text: String, link: String, onClick: () -> Unit) {
    Column {
        WatchPhoto(photo, Modifier.fillMaxWidth().aspectRatio(ratio).plainClick(onClick), contentScale = ContentScale.Crop)
        Column(Modifier.padding(horizontal = 28.dp).padding(top = 26.dp)) {
            Label(label)
            Spacer(Modifier.height(12.dp))
            Text(title, style = Type.Display, color = Palette.Noir)
            Spacer(Modifier.height(12.dp))
            Text(text, style = Type.Body, color = Palette.Taupe)
            Spacer(Modifier.height(14.dp))
            LineLink(link, onClick)
        }
    }
}

@Composable
private fun BrandSection(store: Store, nav: NavHostController, brand: String) {
    val pieces = Catalog.watches.filter { it.brand == brand }
    val pens = pieces.all { it.isPen }
    Column {
        Hairline(Modifier.padding(horizontal = 28.dp))
        Spacer(Modifier.height(40.dp))
        Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Label(if (pens) "Écriture" else "${pieces.size} garde-temps")
            Spacer(Modifier.height(10.dp))
            Text(brand, style = Type.Display, color = Palette.Noir, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(28.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 28.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            items(pieces, key = { it.id }) { w ->
                WatchTile(store, w, Modifier.width(196.dp)) { nav.navigate(Routes.detail(w.id)) }
            }
        }
        Spacer(Modifier.height(18.dp))
        if (pens) LineLink("Tous les instruments d'écriture", { nav.navigate(Routes.catalog("pens")) }, Modifier.padding(horizontal = 28.dp))
        else LineLink("Toutes les montres $brand", { nav.navigate(Routes.catalog("brand:$brand")) }, Modifier.padding(horizontal = 28.dp))
    }
}

@Composable
private fun Footer() {
    Column(
        Modifier.fillMaxWidth().padding(top = 72.dp, start = 32.dp, end = 32.dp).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Hairline()
        Spacer(Modifier.height(28.dp))
        Text("CHRONIX", style = Type.Wordmark.copy(fontSize = Type.Wordmark.fontSize * 0.8f), color = Palette.Noir)
        Spacer(Modifier.height(14.dp))
        Text(
            "Vitrine privée de démonstration. Prix TTC : prix publics pour Patek Philippe, estimations pour les autres maisons. " +
                "Aucune transaction n'est réalisée.",
            style = Type.Small, color = Palette.TaupeClair, textAlign = TextAlign.Center,
        )
    }
}
