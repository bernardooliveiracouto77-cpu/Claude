package com.chronix.app.data

enum class Category { WATCH, PEN }

data class Spec(val label: String, val value: String)

data class Watch(
    val id: String,
    val brand: String,
    /** Collection telle que la maison la nomme (« Nautilus », « Royal Oak »…). */
    val collection: String,
    /** Nom du modèle dans la collection. */
    val name: String,
    /** Référence exacte, si elle est connue. */
    val reference: String?,
    /** Diamètre et matériau, façon fiche maison : « 41 mm · or gris ». */
    val caseInfo: String,
    val price: Int,
    /** Prix publié par la maison (false : estimation). */
    val officialPrice: Boolean,
    val description: String,
    val specs: List<Spec>,
    /** Fichiers de assets/photos, sans extension : la première est la vue de face. */
    val photos: List<String>,
    val onRequest: Boolean = false,
    val category: Category = Category.WATCH,
) {
    val isPen get() = category == Category.PEN
    val title get() = reference ?: name
}

fun formatPrice(euros: Int): String {
    val s = euros.toString().reversed().chunked(3).joinToString(" ").reversed()
    return "$s €"
}
