package com.chronix.app.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class CartLine(val watch: Watch, val quantity: Int) {
    val total get() = watch.price * quantity
}

/** Panier et favoris, conservés entre deux lancements. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("chronix", Context.MODE_PRIVATE)

    private val quantities = mutableStateMapOf<String, Int>()
    val favorites = mutableStateListOf<String>()

    // ——— Paramètres testeur ———
    private var _clickCollect by mutableStateOf(prefs.getBoolean("clickCollect", false))
    private var _storeClosed by mutableStateOf(prefs.getBoolean("storeClosed", false))

    /** Propose le retrait en boutique le jour même pendant la commande. */
    var clickCollect: Boolean
        get() = _clickCollect
        set(v) { _clickCollect = v; prefs.edit().putBoolean("clickCollect", v).apply() }

    /** Simule une boutique fermée : le retrait est reporté au lendemain. */
    var storeClosed: Boolean
        get() = _storeClosed
        set(v) { _storeClosed = v; prefs.edit().putBoolean("storeClosed", v).apply() }

    init {
        prefs.getString("cart", "")!!.split(";").filter { it.contains("=") }.forEach {
            val (id, q) = it.split("=")
            if (Catalog.byId(id) != null) quantities[id] = q.toIntOrNull() ?: 1
        }
        favorites.addAll(prefs.getString("favorites", "")!!.split(";").filter { Catalog.byId(it) != null })
    }

    val lines: List<CartLine>
        get() = quantities.entries.mapNotNull { (id, q) -> Catalog.byId(id)?.let { CartLine(it, q) } }
            .sortedBy { it.watch.brand }

    val count get() = quantities.values.sum()
    val subtotal get() = lines.sumOf { it.total }

    fun add(watch: Watch) {
        quantities[watch.id] = (quantities[watch.id] ?: 0) + 1
        save()
    }

    fun setQuantity(watch: Watch, q: Int) {
        if (q <= 0) quantities.remove(watch.id) else quantities[watch.id] = q.coerceAtMost(5)
        save()
    }

    fun clear() {
        quantities.clear()
        save()
    }

    fun inCart(watch: Watch) = quantities.containsKey(watch.id)

    fun isFavorite(watch: Watch) = favorites.contains(watch.id)

    fun toggleFavorite(watch: Watch) {
        if (!favorites.remove(watch.id)) favorites.add(0, watch.id)
        save()
    }

    private fun save() {
        prefs.edit()
            .putString("cart", quantities.entries.joinToString(";") { "${it.key}=${it.value}" })
            .putString("favorites", favorites.joinToString(";"))
            .apply()
    }
}
