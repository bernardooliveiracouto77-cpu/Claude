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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.Catalog
import com.chronix.app.data.Category
import com.chronix.app.data.Store
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.Overline
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

private enum class Sort(val label: String) { SELECTION("Sélection"), PRICE_UP("Prix croissant"), PRICE_DOWN("Prix décroissant"), BRAND("Maison A → Z") }

@Composable
fun CatalogScreen(store: Store, nav: NavHostController, initialFilter: String) {
    var filter by rememberSaveable { mutableStateOf(initialFilter) }
    var sort by rememberSaveable { mutableStateOf(Sort.SELECTION) }

    val list = Catalog.watches
        .filter {
            when {
                filter.startsWith("cat:") -> it.category.name == filter.removePrefix("cat:")
                filter.startsWith("brand:") -> it.brand == filter.removePrefix("brand:")
                else -> true
            }
        }
        .let { l ->
            when (sort) {
                Sort.SELECTION -> l
                Sort.PRICE_UP -> l.sortedBy { it.price }
                Sort.PRICE_DOWN -> l.sortedByDescending { it.price }
                Sort.BRAND -> l.sortedBy { it.brand }
            }
        }

    val heading = when {
        filter.startsWith("cat:") -> Category.valueOf(filter.removePrefix("cat:")).label
        filter.startsWith("brand:") -> filter.removePrefix("brand:")
        else -> "La Collection"
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = if (initialFilter.isNotEmpty()) ({ nav.popBackStack() }) else null)
        LazyVerticalGrid(
            GridCells.Fixed(2),
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(30.dp),
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(Modifier.padding(top = 28.dp)) {
                    Overline("${list.size} garde-temps")
                    Spacer(Modifier.height(10.dp))
                    Text(heading, style = Type.Display.copy(fontSize = Type.Display.fontSize * 0.85f), color = Palette.Ivoire)
                    Spacer(Modifier.height(22.dp))
                    val chips = listOf("" to "Tout") + Category.entries.map { "cat:${it.name}" to it.label } +
                        (if (filter.startsWith("brand:")) listOf(filter to filter.removePrefix("brand:")) else emptyList())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(chips) { (key, label) ->
                            val on = key == filter
                            Text(
                                label.uppercase(),
                                Modifier
                                    .then(if (on) Modifier.background(Palette.Or) else Modifier.border(0.6.dp, Palette.Filet))
                                    .plainClick { filter = key }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                style = Type.Label, color = if (on) Palette.Ebene else Palette.TaupeClair,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.plainClick { sort = Sort.entries[(sort.ordinal + 1) % Sort.entries.size] }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.SwapVert, null, tint = Palette.Or, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("TRIER : ${sort.label.uppercase()}", style = Type.Label, color = Palette.OrClair)
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
            items(list, key = { it.id }) { w ->
                WatchCard(store, w) { nav.navigate(Routes.detail(w.id)) }
            }
            if (list.isEmpty()) item(span = { GridItemSpan(2) }) {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("Aucune pièce dans cette sélection.", style = Type.Italic, color = Palette.Taupe)
                }
            }
        }
    }
}
