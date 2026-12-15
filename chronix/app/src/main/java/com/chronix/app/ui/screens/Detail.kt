package com.chronix.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.Catalog
import com.chronix.app.data.Store
import com.chronix.app.data.Watch
import com.chronix.app.data.formatPrice
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.BlackButton
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.LineButton
import com.chronix.app.ui.components.RoundButton
import com.chronix.app.ui.components.WatchPhoto
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.goTop
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetailScreen(store: Store, nav: NavHostController, id: String) {
    val watch = Catalog.byId(id) ?: return
    val pager = rememberPagerState { watch.photos.size }
    var zoom by remember { mutableStateOf(false) }
    var priceInfo by remember { mutableStateOf(false) }
    var added by remember { mutableIntStateOf(0) }
    var toast by remember { mutableStateOf(false) }
    LaunchedEffect(added) { if (added > 0) { toast = true; delay(3000); toast = false } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Header(store, nav, back = true)
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 56.dp)) {
                item {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Label(watch.collection)
                        Spacer(Modifier.height(10.dp))
                        Text(watch.title, style = if (watch.title.length > 14) Type.Title else Type.Reference, color = Palette.Taupe, textAlign = TextAlign.Center)
                        if (watch.reference != null && watch.name != watch.collection) {
                            Spacer(Modifier.height(6.dp))
                            Text(watch.name, style = Type.Body, color = Palette.Encre, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (watch.onRequest) "Prix sur demande" else formatPrice(watch.price), style = Type.Price, color = Palette.Taupe)
                            Spacer(Modifier.width(10.dp))
                            RoundButton(Icons.Outlined.Info, "À propos du prix", { priceInfo = !priceInfo }, size = 30.dp)
                        }
                        AnimatedVisibility(priceInfo) {
                            Text(
                                when {
                                    watch.officialPrice -> "Prix public conseillé par la maison, TTC."
                                    watch.onRequest -> "Prix communiqué sur demande. Estimation indicative : ${formatPrice(watch.price)} TTC."
                                    else -> "Prix non publié par la maison : estimation indicative TTC."
                                },
                                Modifier.padding(top = 10.dp), style = Type.Small, color = Palette.TaupeClair, textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(26.dp))
                    HorizontalPager(pager, Modifier.fillMaxWidth().aspectRatio(0.8f)) { page ->
                        WatchPhoto(watch.photos[page], Modifier.fillMaxSize().plainClick { zoom = true }, description = watch.title)
                    }
                    if (watch.photos.size > 1) {
                        Spacer(Modifier.height(18.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            repeat(watch.photos.size) {
                                val on = it == pager.currentPage
                                Box(
                                    Modifier.padding(horizontal = 6.dp).size(8.dp)
                                        .then(if (on) Modifier.border(1.dp, Palette.Taupe, CircleShape) else Modifier.background(Palette.Taupe, CircleShape)),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        RoundButton(Icons.Outlined.ZoomIn, "Agrandir", { zoom = true }, size = 52.dp)
                    }
                }
                item {
                    Column(Modifier.padding(horizontal = 24.dp).padding(top = 34.dp)) {
                        BlackButton(if (watch.onRequest) "Réserver cette pièce" else "Ajouter au panier", { store.add(watch); added++ }, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        val fav = store.isFavorite(watch)
                        LineButton(
                            if (fav) "Dans vos favoris" else "Ajouter aux favoris", { store.toggleFavorite(watch) },
                            Modifier.fillMaxWidth(), icon = if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            if (watch.onRequest) "Présentation en salon privé, sur rendez-vous." else "Livraison sécurisée offerte · Garantie internationale du fabricant",
                            Modifier.fillMaxWidth(), style = Type.Small, color = Palette.TaupeClair, textAlign = TextAlign.Center,
                        )
                    }
                }
                item {
                    Column(Modifier.padding(horizontal = 24.dp).padding(top = 52.dp)) {
                        Text(watch.description, style = Type.Body.copy(fontSize = Type.Body.fontSize * 1.08f), color = Palette.Encre)
                        Spacer(Modifier.height(44.dp))
                        Label("Caractéristiques")
                        Spacer(Modifier.height(12.dp))
                        watch.specs.forEach { spec ->
                            Hairline()
                            Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                                Text(spec.label.uppercase(), style = Type.Label.copy(fontSize = Type.Label.fontSize * 0.9f), color = Palette.TaupeClair)
                                Spacer(Modifier.height(4.dp))
                                Text(spec.value, style = Type.Body, color = Palette.Noir)
                            }
                        }
                        Hairline()
                    }
                }
                val similar = Catalog.watches.filter { it.brand == watch.brand && it.id != watch.id }.take(6)
                if (similar.isNotEmpty()) item {
                    Spacer(Modifier.height(56.dp))
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Label("Vous pourriez aimer")
                        Spacer(Modifier.height(6.dp))
                        Text(watch.brand, style = Type.Title, color = Palette.Noir)
                    }
                    Spacer(Modifier.height(24.dp))
                    LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(similar, key = { it.id }) { w -> WatchTile(store, w, Modifier.width(170.dp)) { nav.navigate(Routes.detail(w.id)) } }
                    }
                }
            }
        }

        AnimatedVisibility(
            toast, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
            enter = fadeIn(), exit = fadeOut(),
        ) {
            Row(Modifier.fillMaxWidth().background(Palette.Noir).padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Ajoutée à votre panier", style = Type.Body, color = Palette.Blanc, modifier = Modifier.weight(1f))
                Text("VOIR", style = Type.Button, color = Palette.Blanc, modifier = Modifier.plainClick { nav.goTop(Routes.CART) }.padding(6.dp))
            }
        }

        AnimatedVisibility(zoom, enter = fadeIn(), exit = fadeOut()) {
            ZoomView(watch, pager.currentPage) { zoom = false }
        }
    }
}

/** Plein écran : pincer pour agrandir, glisser pour se déplacer. */
@Composable
private fun ZoomView(watch: Watch, page: Int, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    Box(Modifier.fillMaxSize().background(Palette.Blanc)) {
        WatchPhoto(
            watch.photos[page],
            Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, z, _ ->
                        scale = (scale * z).coerceIn(1f, 4f)
                        offset = if (scale == 1f) Offset.Zero else offset + pan
                    }
                }
                .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y),
            description = watch.title,
        )
        Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp)) {
            RoundButton(Icons.Outlined.Close, "Fermer", onClose, tint = Palette.Noir)
        }
    }
}
