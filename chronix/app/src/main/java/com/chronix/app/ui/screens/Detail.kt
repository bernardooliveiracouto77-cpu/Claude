package com.chronix.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.Catalog
import com.chronix.app.data.Store
import com.chronix.app.data.formatPrice
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.GoldButton
import com.chronix.app.ui.components.GoldRule
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Overline
import com.chronix.app.ui.components.WatchImage
import com.chronix.app.ui.goTab
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type
import kotlinx.coroutines.delay

@Composable
fun DetailScreen(store: Store, nav: NavHostController, id: String) {
    val watch = Catalog.byId(id) ?: return
    var added by remember { mutableIntStateOf(0) }
    var showToast by remember { mutableStateOf(false) }
    LaunchedEffect(added) {
        if (added > 0) { showToast = true; delay(3200); showToast = false }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 120.dp)) {
            item {
                Box {
                    WatchImage(watch, Modifier.fillMaxWidth().aspectRatio(0.85f))
                    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(Palette.Ebene.copy(alpha = 0.85f)).plainClick { nav.popBackStack() }, contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Retour", tint = Palette.Ivoire, modifier = Modifier.size(20.dp))
                        }
                        Box(Modifier.clip(CircleShape).background(Palette.Ebene.copy(alpha = 0.85f)).padding(2.dp)) {
                            FavoriteToggle(store, watch, Palette.Ivoire)
                        }
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 28.dp)) {
                    Overline(watch.brand)
                    Spacer(Modifier.height(10.dp))
                    Text(watch.model, style = Type.Display.copy(fontSize = Type.Display.fontSize * 0.82f), color = Palette.Ivoire)
                    Spacer(Modifier.height(8.dp))
                    Text("Référence ${watch.reference}", style = Type.Small, color = Palette.Taupe)
                    Spacer(Modifier.height(18.dp))
                    Text(watch.tagline, style = Type.Italic, color = Palette.OrClair)
                    Spacer(Modifier.height(22.dp))
                    GoldRule()
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(formatPrice(watch.price), style = Type.Title, color = Palette.Ivoire)
                        Spacer(Modifier.width(10.dp))
                        Text("TTC · neuve", style = Type.Small, color = Palette.Taupe, modifier = Modifier.padding(bottom = 5.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Palette.Or))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (watch.limited) "Sur demande — pièce disponible en quantité très limitée" else "Disponible — expédition sous 48 heures",
                            style = Type.Small, color = Palette.TaupeClair,
                        )
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal = 24.dp)) {
                    Overline("L'histoire")
                    Spacer(Modifier.height(12.dp))
                    Text(watch.description, style = Type.Body, color = Palette.Ivoire.copy(alpha = 0.86f))
                    Spacer(Modifier.height(36.dp))
                    Overline("Caractéristiques")
                    Spacer(Modifier.height(10.dp))
                    watch.specs.forEach { spec ->
                        Hairline()
                        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                            Text(spec.label, style = Type.Small, color = Palette.Taupe, modifier = Modifier.weight(0.38f))
                            Text(spec.value, style = Type.Body.copy(fontSize = Type.Small.fontSize * 1.08f), color = Palette.Ivoire, modifier = Modifier.weight(0.62f))
                        }
                    }
                    Hairline()
                    Spacer(Modifier.height(32.dp))
                    Column(Modifier.fillMaxWidth().border(0.5.dp, Palette.Filet).padding(20.dp)) {
                        Assurance(Icons.Outlined.Verified, "Pièce neuve et authentique, garantie internationale du fabricant")
                        Spacer(Modifier.height(14.dp))
                        Assurance(Icons.Outlined.LocalShipping, "Livraison sécurisée et assurée offerte, ou retrait en salon privé")
                    }
                }
            }
            val similar = Catalog.watches.filter { it.category == watch.category && it.id != watch.id }.take(6)
            if (similar.isNotEmpty()) item {
                Spacer(Modifier.height(44.dp))
                Overline("Dans le même univers", Modifier.padding(horizontal = 24.dp))
                Spacer(Modifier.height(18.dp))
                LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(similar) { w -> WatchCard(store, w, Modifier.width(170.dp)) { nav.navigate(Routes.detail(w.id)) } }
                }
            }
        }

        // Barre d'achat fixe
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Palette.Ebene).navigationBarsPadding()) {
            Hairline()
            Row(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(watch.brand.uppercase(), style = Type.Label, color = Palette.Taupe, maxLines = 1)
                    Text(formatPrice(watch.price), style = Type.Price, color = Palette.Ivoire)
                }
                GoldButton("Ajouter au panier", { store.add(watch); added++ }, icon = Icons.Outlined.ShoppingBag)
            }
        }

        AnimatedVisibility(
            showToast, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 92.dp, start = 16.dp, end = 16.dp),
            enter = slideInVertically { it / 2 } + fadeIn(), exit = slideOutVertically { it / 2 } + fadeOut(),
        ) {
            Row(
                Modifier.fillMaxWidth().background(Palette.Ivoire).padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Check, null, tint = Palette.OrSombre, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(12.dp))
                Text("Ajoutée à votre panier", style = Type.Body, color = Palette.Encre, modifier = Modifier.weight(1f))
                Text("VOIR", style = Type.Button, color = Palette.OrSombre, modifier = Modifier.plainClick { nav.goTab(Routes.CART) }.padding(6.dp))
            }
        }
    }
}

@Composable
private fun Assurance(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Palette.Or, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(14.dp))
        Text(text, style = Type.Small, color = Palette.TaupeClair)
    }
}
