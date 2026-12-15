package com.chronix.app

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.chronix.app.data.Catalog
import com.chronix.app.data.Store
import com.chronix.app.ui.components.WatchImage
import com.chronix.app.ui.theme.ChronixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Génère des captures dans build/screenshots pour relire le rendu sans appareil.
 * Lancer : gradle testDebugUnitTest --tests '*ScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun save(name: String) {
        val dir = File("build/screenshots").apply { mkdirs() }
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun screen(name: String, start: String, prepare: (Store) -> Unit = {}) {
        val store = Store(ApplicationProvider.getApplicationContext())
        prepare(store)
        rule.setContent { ChronixTheme { com.chronix.app.ui.ChronixApp(store, skipSplash = true, start = start) } }
        rule.mainClock.advanceTimeBy(1500)
        save(name)
    }

    @Test fun home() = screen("1_home", com.chronix.app.ui.Routes.HOME)
    @Test fun catalog() = screen("2_catalog", com.chronix.app.ui.Routes.CATALOG)
    @Test fun detail() {
        val store = Store(ApplicationProvider.getApplicationContext())
        rule.setContent {
            ChronixTheme {
                Box(Modifier.fillMaxSize().androidxBg()) {
                    com.chronix.app.ui.screens.DetailScreen(store, androidx.navigation.compose.rememberNavController(), "patek-nautilus-5811")
                }
            }
        }
        rule.mainClock.advanceTimeBy(1500)
        save("3_detail")
    }
    @Test fun cart() = screen("4_cart", com.chronix.app.ui.Routes.CART) {
        it.add(Catalog.byId("rolex-submariner-date")!!); it.add(Catalog.byId("cartier-tank-louis")!!)
    }
    @Test fun checkout() = screen("5_checkout", com.chronix.app.ui.Routes.CHECKOUT) {
        it.add(Catalog.byId("lange-1")!!)
    }
    @Test fun refused() {
        rule.setContent { ChronixTheme { androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().androidxBg()) { com.chronix.app.ui.screens.Refused(46_300, {}, {}) } } }
        rule.mainClock.advanceTimeBy(1500)
        save("6_refused")
    }

    @Test
    fun allWatches() {
        val ws = Catalog.watches
        rule.setContent {
            ChronixTheme {
                Column {
                    ws.chunked(5).forEach { row ->
                        Row { row.forEach { WatchImage(it, Modifier.size(80.dp, 96.dp)) } }
                    }
                }
            }
        }
        save("all_watches")
    }
}

private fun Modifier.androidxBg() = this.then(androidx.compose.ui.Modifier.background(com.chronix.app.ui.theme.Palette.Ebene))
