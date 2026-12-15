package com.chronix.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.chronix.app.R

// Palette : noir d'ébène, ivoire, or antique. Aucune touche de bleu.
object Palette {
    val Ebene = Color(0xFF0B0A09)
    val Ebene2 = Color(0xFF141210)
    val Ebene3 = Color(0xFF1D1A17)
    val Ivoire = Color(0xFFF4EFE6)
    val Parchemin = Color(0xFFE9E1D3)
    val Encre = Color(0xFF1A1714)
    val Taupe = Color(0xFF8A8073)
    val TaupeClair = Color(0xFFB5AB9C)
    val Or = Color(0xFFB39264)
    val OrClair = Color(0xFFD9C29A)
    val OrSombre = Color(0xFF7D6440)
    val Filet = Color(0x33B39264)
    val Bordeaux = Color(0xFF7A2A2A)
}

@OptIn(ExperimentalTextApi::class)
private fun cormorant(weight: Int, italic: Boolean = false) = Font(
    if (italic) R.font.cormorant_italic else R.font.cormorant,
    FontWeight(weight),
    if (italic) FontStyle.Italic else FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

@OptIn(ExperimentalTextApi::class)
private fun jost(weight: Int) = Font(
    R.font.jost, FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Serif = FontFamily(
    cormorant(300), cormorant(400), cormorant(500), cormorant(600),
    cormorant(300, true), cormorant(400, true), cormorant(500, true),
)
val Sans = FontFamily(jost(300), jost(400), jost(500))

object Type {
    val Display = TextStyle(fontFamily = Serif, fontWeight = FontWeight(300), fontSize = 44.sp, lineHeight = 46.sp, letterSpacing = 0.01.em)
    val Title = TextStyle(fontFamily = Serif, fontWeight = FontWeight(400), fontSize = 30.sp, lineHeight = 34.sp)
    val Heading = TextStyle(fontFamily = Serif, fontWeight = FontWeight(500), fontSize = 22.sp, lineHeight = 26.sp)
    val Italic = TextStyle(fontFamily = Serif, fontWeight = FontWeight(400), fontStyle = FontStyle.Italic, fontSize = 19.sp, lineHeight = 25.sp)
    val Price = TextStyle(fontFamily = Serif, fontWeight = FontWeight(500), fontSize = 20.sp, letterSpacing = 0.02.em)
    val Body = TextStyle(fontFamily = Sans, fontWeight = FontWeight(300), fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.01.em)
    val Label = TextStyle(fontFamily = Sans, fontWeight = FontWeight(400), fontSize = 10.5.sp, letterSpacing = 0.22.em)
    val Small = TextStyle(fontFamily = Sans, fontWeight = FontWeight(300), fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.02.em)
    val Button = TextStyle(fontFamily = Sans, fontWeight = FontWeight(500), fontSize = 11.5.sp, letterSpacing = 0.24.em)
}

@Composable
fun ChronixTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Palette.Or,
            onPrimary = Palette.Ebene,
            secondary = Palette.OrClair,
            background = Palette.Ebene,
            onBackground = Palette.Ivoire,
            surface = Palette.Ebene2,
            onSurface = Palette.Ivoire,
            surfaceVariant = Palette.Ebene3,
            onSurfaceVariant = Palette.TaupeClair,
            outline = Palette.Filet,
            error = Palette.Bordeaux,
        ),
        content = content,
    )
}
