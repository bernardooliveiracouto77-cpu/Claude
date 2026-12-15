package com.chronix.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.chronix.app.data.Watch
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

/** Couleur de l'écrin sur lequel les montres sont présentées. */
val StageColor = Color(0xFFF1EBE0)

private val photoCache = HashMap<String, ImageBitmap?>()

/**
 * Photo de la montre si un fichier `assets/photos/<id>.jpg|png|webp` existe,
 * sinon rendu dessiné.
 */
@Composable
fun WatchImage(watch: Watch, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val photo = remember(watch.id) {
        photoCache.getOrPut(watch.id) {
            val files = context.assets.list("photos").orEmpty()
            val name = listOf("jpg", "jpeg", "png", "webp").map { "${watch.id}.$it" }.firstOrNull { it in files }
            name?.let {
                context.assets.open("photos/$it").use { input ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = 1 }
                    BitmapFactory.decodeStream(input, null, opts)?.asImageBitmap()
                }
            }
        }
    }
    Box(
        modifier.background(Brush.radialGradient(listOf(Color(0xFFFBF8F2), StageColor, Color(0xFFE2D8C7)))),
        contentAlignment = Alignment.Center,
    ) {
        if (photo != null) {
            Image(photo, watch.fullName, Modifier.fillMaxSize().padding(8.dp), contentScale = ContentScale.Fit)
        } else {
            WatchArtwork(watch.art, Modifier.fillMaxSize(), StageColor)
        }
    }
}

@Composable
fun GoldRule(modifier: Modifier = Modifier, width: Dp = 40.dp) {
    Box(modifier.width(width).height(1.dp).background(Palette.Or))
}

@Composable
fun Hairline(modifier: Modifier = Modifier, color: Color = Palette.Filet) {
    Box(modifier.fillMaxWidth().height(0.5.dp).background(color))
}

@Composable
fun Overline(text: String, modifier: Modifier = Modifier, color: Color = Palette.Or) {
    Text(text.uppercase(), modifier, style = Type.Label, color = color)
}

@Composable
fun SectionTitle(overline: String, title: String, modifier: Modifier = Modifier, center: Boolean = false) {
    Column(modifier, horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start) {
        Overline(overline)
        Spacer(Modifier.height(10.dp))
        Text(title, style = Type.Title, color = Palette.Ivoire, textAlign = if (center) TextAlign.Center else TextAlign.Start)
    }
}

@Composable
private fun pressScale(source: MutableInteractionSource): Float {
    val pressed by source.collectIsPressedAsState()
    val v by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    return v
}

/** Bouton principal : aplat or, texte noir en capitales espacées. */
@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val source = remember { MutableInteractionSource() }
    val bg by animateColorAsState(if (enabled) Palette.Or else Palette.Ebene3, label = "bg")
    Row(
        modifier
            .scale(pressScale(source))
            .height(54.dp)
            .background(bg)
            .clickable(source, null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp), tint = if (enabled) Palette.Ebene else Palette.Taupe)
            Spacer(Modifier.width(10.dp))
        }
        Text(text.uppercase(), style = Type.Button, color = if (enabled) Palette.Ebene else Palette.Taupe)
    }
}

/** Bouton secondaire : filet or, texte ivoire. */
@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .scale(pressScale(source))
            .height(54.dp)
            .border(0.8.dp, Palette.Or)
            .clickable(source, null, onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp), tint = Palette.OrClair)
            Spacer(Modifier.width(10.dp))
        }
        Text(text.uppercase(), style = Type.Button, color = Palette.OrClair)
    }
}

/** Écusson Chronix : monogramme dans un double filet. */
@Composable
fun Monogram(modifier: Modifier = Modifier, size: Dp = 56.dp) {
    Box(modifier.size(size).border(0.8.dp, Palette.Or).padding(3.dp).border(0.5.dp, Palette.Filet), contentAlignment = Alignment.Center) {
        Text("C", style = Type.Title.copy(fontSize = Type.Title.fontSize * (size.value / 56f)), color = Palette.OrClair)
    }
}

@Composable
fun Wordmark(modifier: Modifier = Modifier, color: Color = Palette.Ivoire) {
    Text("CHRONIX", modifier, style = Type.Heading.copy(letterSpacing = 0.45.em), color = color)
}
