package com.chronix.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.Catalog
import com.chronix.app.data.Store
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

private val sorts = listOf("Sélection", "Prix croissant", "Prix décroissant")

@Composable
fun CatalogScreen(store: Store, nav: NavHostController, initialFilter: String) {
    var brand by rememberSaveable { mutableStateOf(initialFilter.removePrefix("brand:").takeIf { initialFilter.startsWith("brand:") } ?: "") }
    var sort by rememberSaveable { mutableStateOf(if (initialFilter == "sort:desc") 2 else 0) }

    val pens = initialFilter == "pens"
    val source = if (pens) Catalog.pens else Catalog.timepieces
    val list = source.filter { pens || brand.isEmpty() || it.brand == brand }.let { l ->
        when (sort) {
            1 -> l.sortedBy { it.price }
            2 -> l.sortedByDescending { it.price }
            else -> l
        }
    }

    Column(Modifier.fillMaxSize()) {
        Header(store, nav, back = nav.previousBackStackEntry != null)
        LazyVerticalGrid(
            GridCells.Fixed(2),
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(36.dp),
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(Modifier.fillMaxWidth().padding(top = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Label(if (pens) "${list.size} instrument${if (list.size > 1) "s" else ""} d'écriture" else "${list.size} garde-temps")
                    Spacer(Modifier.height(10.dp))
                    Text(if (pens) "Écriture" else brand.ifEmpty { "Toutes les montres" }, style = Type.Display, color = Palette.Noir, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(26.dp))
                    if (!pens) LazyRow(horizontalArrangement = Arrangement.spacedBy(22.dp), contentPadding = PaddingValues(horizontal = 8.dp)) {
                        items(listOf("") + Catalog.brands) { b -> Tab(if (b.isEmpty()) "Toutes" else b, b == brand) { brand = b } }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "Trier : ${sorts[sort].lowercase()}",
                        Modifier.plainClick { sort = (sort + 1) % sorts.size }.padding(8.dp),
                        style = Type.Small, color = Palette.Taupe,
                    )
                }
            }
            items(list, key = { it.id }) { w -> WatchTile(store, w) { nav.navigate(Routes.detail(w.id)) } }
        }
    }
}

@Composable
private fun Tab(text: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.plainClick(onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text.uppercase(), style = Type.Label, color = if (selected) Palette.Noir else Palette.TaupeClair)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.width(22.dp).height(1.dp).background(if (selected) Palette.Noir else Palette.Blanc))
    }
}
