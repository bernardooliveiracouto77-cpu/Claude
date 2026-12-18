package com.chronix.app.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

/** Photo décodée et couleur de son fond (prélevée dans le coin), pour que l'écrin se confonde avec la photo. */
class Photo(val bitmap: ImageBitmap, val background: Color)

private val cache = LruCache<String, Photo>(40)

fun loadPhoto(context: Context, name: String): Photo? {
    cache.get(name)?.let { return it }
    val bmp = runCatching {
        context.assets.open("photos/$name.jpg").use { BitmapFactory.decodeStream(it) }
    }.getOrNull() ?: return null
    val photo = Photo(bmp.asImageBitmap(), Color.White)
    cache.put(name, photo)
    return photo
}

@Composable
fun rememberPhoto(name: String): Photo? {
    val context = LocalContext.current
    return remember(name) { loadPhoto(context, name) }
}

/** Photo sur son propre fond, centrée. */
@Composable
fun WatchPhoto(name: String, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit, description: String? = null) {
    val photo = rememberPhoto(name)
    Box(modifier.background(Palette.Blanc), contentAlignment = Alignment.Center) {
        if (photo != null) Image(photo.bitmap, description, Modifier.fillMaxSize(), contentScale = contentScale)
        else androidx.compose.material3.Text("PHOTO À VENIR", style = Type.Label, color = Palette.TaupeClair)
    }
}

fun Modifier.plainClick(onClick: () -> Unit) = this.then(
    Modifier.clickable(MutableInteractionSource(), null, onClick = onClick),
)

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(0.6.dp).background(Palette.Filet))
}

@Composable
fun Label(text: String, modifier: Modifier = Modifier, color: Color = Palette.Taupe) {
    Text(text.uppercase(), modifier, style = Type.Label, color = color)
}

/** Bouton principal : aplat noir, capitales blanches. */
@Composable
fun BlackButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier
            .height(52.dp)
            .background(if (enabled) Palette.Noir else Palette.Filet)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text.uppercase(), style = Type.Button, color = if (enabled) Palette.Blanc else Palette.Taupe)
    }
}

/** Bouton secondaire : filet noir fin. */
@Composable
fun LineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier
            .height(52.dp)
            .border(0.8.dp, Palette.Noir)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp), tint = Palette.Noir)
            Spacer(Modifier.width(10.dp))
        }
        Text(text.uppercase(), style = Type.Button, color = Palette.Noir)
    }
}

/** Lien éditorial : trait fin puis texte, comme sur les sites des maisons. */
@Composable
fun LineLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Palette.Noir) {
    Row(modifier.plainClick(onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(36.dp).height(0.8.dp).background(color))
        Spacer(Modifier.width(14.dp))
        Text(text, style = Type.Name.copy(fontSize = Type.Small.fontSize * 1.1f), color = color)
    }
}

/** Bouton rond gris clair (zoom, favoris). */
@Composable
fun RoundButton(icon: ImageVector, description: String, onClick: () -> Unit, size: Dp = 48.dp, tint: Color = Palette.Taupe) {
    Box(
        Modifier.size(size).background(Palette.Grege, androidx.compose.foundation.shape.CircleShape).plainClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, Modifier.size(size * 0.42f), tint = tint)
    }
}

@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    Text("CHRONIX", modifier, style = Type.Wordmark, color = Palette.Noir)
}
