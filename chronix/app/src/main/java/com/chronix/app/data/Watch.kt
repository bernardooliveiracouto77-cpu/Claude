package com.chronix.app.data

import androidx.compose.ui.graphics.Color

enum class Category(val label: String) {
    PLONGEE("Plongée"),
    CHRONOGRAPHE("Chronographes"),
    HABILLEE("Habillées"),
    SPORT_CHIC("Sport chic"),
    COMPLICATION("Grandes complications"),
    JOAILLERIE("Joaillerie"),
}

/** Forme du boîtier, pour le rendu dessiné. */
enum class CaseShape { ROUND, OCTAGON, CUSHION, RECTANGLE, SQUARE, TONNEAU }

/** Matériau du boîtier : dégradé du métal. */
enum class Metal(val light: Color, val mid: Color, val dark: Color) {
    STEEL(Color(0xFFF2F2F0), Color(0xFFB9BAB8), Color(0xFF6E6F6D)),
    WHITE_GOLD(Color(0xFFF7F6F2), Color(0xFFC9C7C1), Color(0xFF7C7A74)),
    PLATINUM(Color(0xFFF4F4F4), Color(0xFFC2C3C6), Color(0xFF75767A)),
    YELLOW_GOLD(Color(0xFFFFF1C4), Color(0xFFD9B566), Color(0xFF8A6526)),
    ROSE_GOLD(Color(0xFFFCE3D3), Color(0xFFD49C7E), Color(0xFF8C5640)),
    TITANIUM(Color(0xFFD9D8D5), Color(0xFF9A9894), Color(0xFF55534F)),
    CERAMIC(Color(0xFF5A5A5A), Color(0xFF242424), Color(0xFF0C0C0C)),
    ROLESOR(Color(0xFFF2F2F0), Color(0xFFB9BAB8), Color(0xFF6E6F6D)),
}

enum class Bezel { NONE, DIVER, GMT, TACHY, FLUTED, SCREWS, DIAMONDS }
enum class DialTexture { SUNBURST, GUILLOCHE, TAPISSERIE, EMBOSSED_LINES, SNOWFLAKE, PLAIN, SKELETON }
enum class Indices { BATON, ROMAN, ARABIC, DIVER, BREGUET, NONE }
enum class Strap { BRACELET, JUBILEE, LEATHER_BLACK, LEATHER_BROWN, RUBBER_BLACK, CANVAS }

/** Paramètres du rendu d'une montre quand aucune photo n'est fournie. */
data class WatchArt(
    val shape: CaseShape = CaseShape.ROUND,
    val metal: Metal = Metal.STEEL,
    val bezel: Bezel = Bezel.NONE,
    val bezelColors: Pair<Color, Color> = Color(0xFF111111) to Color(0xFF111111),
    val dial: Color = Color(0xFF111111),
    val texture: DialTexture = DialTexture.SUNBURST,
    val indices: Indices = Indices.BATON,
    val subdials: Int = 0,
    val date: Boolean = false,
    val hands: Color? = null,
    val seconds: Color? = null,
    val strap: Strap = Strap.BRACELET,
    val moonphase: Boolean = false,
)

data class Spec(val label: String, val value: String)

data class Watch(
    val id: String,
    val brand: String,
    val model: String,
    val reference: String,
    val price: Int,
    val category: Category,
    val tagline: String,
    val description: String,
    val specs: List<Spec>,
    val art: WatchArt,
    val limited: Boolean = false,
) {
    val fullName get() = "$brand $model"
}

fun formatPrice(euros: Int): String {
    val s = euros.toString().reversed().chunked(3).joinToString(" ").reversed()
    return "$s €"
}
