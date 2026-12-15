package com.chronix.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chronix.app.data.Store
import com.chronix.app.data.Watch
import com.chronix.app.data.formatPrice
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Overline
import com.chronix.app.ui.components.WatchImage
import com.chronix.app.ui.components.Wordmark
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

fun Modifier.plainClick(onClick: () -> Unit) = this.then(
    Modifier.clickable(MutableInteractionSource(), null, onClick = onClick),
)

@Composable
fun TopBar(title: String? = null, onBack: (() -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Column(Modifier.background(Palette.Ebene).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 12.dp)) {
            if (onBack != null) {
                Box(Modifier.align(Alignment.CenterStart).size(44.dp).plainClick(onBack), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Retour", tint = Palette.Ivoire, modifier = Modifier.size(22.dp))
                }
            }
            if (title == null) Wordmark(Modifier.align(Alignment.Center))
            else Text(title.uppercase(), Modifier.align(Alignment.Center), style = Type.Button, color = Palette.Ivoire)
            Box(Modifier.align(Alignment.CenterEnd)) { trailing() }
        }
        Hairline()
    }
}

@Composable
fun FavoriteToggle(store: Store, watch: Watch, tint: Color = Palette.Encre) {
    val fav = store.isFavorite(watch)
    Box(
        Modifier.size(40.dp).clickable(remember { MutableInteractionSource() }, null) { store.toggleFavorite(watch) },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            if (fav) "Retirer des favoris" else "Ajouter aux favoris",
            tint = if (fav) Palette.Or else tint, modifier = Modifier.size(20.dp),
        )
    }
}

/** Carte produit de la grille. */
@Composable
fun WatchCard(store: Store, watch: Watch, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.plainClick(onClick)) {
        Box {
            WatchImage(watch, Modifier.fillMaxWidth().aspectRatio(0.82f))
            Box(Modifier.align(Alignment.TopEnd)) { FavoriteToggle(store, watch, Palette.Taupe) }
            if (watch.limited) {
                Text(
                    "PIÈCE RARE", Modifier.align(Alignment.TopStart).padding(10.dp).background(Palette.Ebene).padding(horizontal = 7.dp, vertical = 4.dp),
                    style = Type.Label, color = Palette.OrClair,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Overline(watch.brand)
        Spacer(Modifier.height(4.dp))
        Text(watch.model, style = Type.Heading.copy(fontSize = Type.Heading.fontSize * 0.86f), color = Palette.Ivoire, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(6.dp))
        Text(formatPrice(watch.price), style = Type.Small, color = Palette.TaupeClair)
    }
}

@Composable
fun SummaryRow(label: String, value: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = if (strong) Type.Button else Type.Body, color = if (strong) Palette.Ivoire else Palette.TaupeClair)
        Text(value, style = if (strong) Type.Price.copy(fontSize = Type.Price.fontSize * 1.15f) else Type.Body, color = if (strong) Palette.OrClair else Palette.Ivoire)
    }
}
