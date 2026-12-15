package com.chronix.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.chronix.app.R

/** Blanc, noir et un gris chaud discret. Rien d'autre. */
object Palette {
    val Blanc = Color(0xFFFFFFFF)
    val Grege = Color(0xFFF5F3F0)      // fonds secondaires, boutons ronds
    val Filet = Color(0xFFE7E3DE)      // séparateurs
    val Noir = Color(0xFF141414)
    val Encre = Color(0xFF2A2724)
    val Taupe = Color(0xFF8A7E72)      // libellés, références, prix
    val TaupeClair = Color(0xFFB3A99F)
    val Refus = Color(0xFF8E3B33)
}

@OptIn(ExperimentalTextApi::class)
private fun jost(weight: Int) = Font(
    R.font.jost, FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Sans = FontFamily(jost(200), jost(300), jost(400), jost(500))

object Type {
    /** Grande référence, très fine : « 5811/1G-001 ». */
    val Reference = TextStyle(fontFamily = Sans, fontWeight = FontWeight(200), fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = 0.04.em)
    val Display = TextStyle(fontFamily = Sans, fontWeight = FontWeight(200), fontSize = 30.sp, lineHeight = 38.sp, letterSpacing = 0.01.em)
    val Title = TextStyle(fontFamily = Sans, fontWeight = FontWeight(300), fontSize = 21.sp, lineHeight = 28.sp, letterSpacing = 0.01.em)
    val Name = TextStyle(fontFamily = Sans, fontWeight = FontWeight(400), fontSize = 15.sp, lineHeight = 21.sp)
    val Price = TextStyle(fontFamily = Sans, fontWeight = FontWeight(300), fontSize = 19.sp, letterSpacing = 0.02.em)
    val Body = TextStyle(fontFamily = Sans, fontWeight = FontWeight(300), fontSize = 14.sp, lineHeight = 23.sp, letterSpacing = 0.01.em)
    val Small = TextStyle(fontFamily = Sans, fontWeight = FontWeight(300), fontSize = 12.5.sp, lineHeight = 18.sp, letterSpacing = 0.02.em)
    /** Capitales espacées : collections, rubriques. */
    val Label = TextStyle(fontFamily = Sans, fontWeight = FontWeight(400), fontSize = 11.sp, letterSpacing = 0.16.em)
    val Button = TextStyle(fontFamily = Sans, fontWeight = FontWeight(400), fontSize = 11.5.sp, letterSpacing = 0.2.em)
    val Wordmark = TextStyle(fontFamily = Sans, fontWeight = FontWeight(300), fontSize = 17.sp, letterSpacing = 0.5.em)
}

@Composable
fun ChronixTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.Noir,
            onPrimary = Palette.Blanc,
            background = Palette.Blanc,
            onBackground = Palette.Noir,
            surface = Palette.Blanc,
            onSurface = Palette.Noir,
            surfaceVariant = Palette.Grege,
            onSurfaceVariant = Palette.Taupe,
            outline = Palette.Filet,
            error = Palette.Refus,
        ),
        content = content,
    )
}
