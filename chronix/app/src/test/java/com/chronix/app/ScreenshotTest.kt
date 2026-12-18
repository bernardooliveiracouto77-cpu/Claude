package com.chronix.app

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.chronix.app.data.Store
import com.chronix.app.ui.ChronixApp
import com.chronix.app.ui.Routes
import com.chronix.app.ui.screens.DetailScreen
import com.chronix.app.ui.screens.Confirmed
import com.chronix.app.ui.screens.Order
import com.chronix.app.ui.screens.Pickup
import com.chronix.app.ui.screens.Boutique
import com.chronix.app.data.CartLine
import com.chronix.app.data.Catalog
import com.chronix.app.ui.theme.ChronixTheme
import com.chronix.app.ui.theme.Palette
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

/**
 * Captures des écrans dans build/screenshots, pour relire le rendu sans appareil.
 * Lancer : gradle testDebugUnitTest --tests '*ScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun save(name: String) {
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        val dir = File("build/screenshots").apply { mkdirs() }
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun store() = Store(ApplicationProvider.getApplicationContext())

    private fun app(name: String, start: String, prepare: (Store) -> Unit = {}) {
        val s = store().also(prepare)
        rule.setContent { ChronixTheme { ChronixApp(s, skipSplash = true, start = start) } }
        save(name)
    }

    @Test fun home() = app("1_home", Routes.HOME)
    @Test fun catalog() = app("2_catalog", Routes.CATALOG)
    @Test fun cart() = app("4_cart", Routes.CART) {
        it.add(Catalog.byId("patek-5811-1g")!!); it.add(Catalog.byId("vc-tourbillon-acier")!!)
    }
    @Test fun checkout() = app("5_checkout", Routes.CHECKOUT) { it.add(Catalog.byId("patek-6119r")!!) }
    @Test fun settings() = app("7_settings", Routes.SETTINGS) { it.clickCollect = true; it.storeClosed = true }
    @Test fun pens() = app("8_pens", Routes.catalog("pens"))
    @Test fun pickupClosed() {
        rule.setContent { ChronixTheme { Box(Modifier.fillMaxSize().background(Palette.Blanc)) { Confirmed(Order("CHX-2026-731406", java.util.Date(), listOf(CartLine(Catalog.byId("montblanc-meisterstuck-classique")!!, 1)), 370, "M. Jean Dupont", "", "12 avenue Montaigne\n75008 Paris\nFrance", "Click & Collect", "Visa •••• 4242", Pickup(Boutique("Paris · Place Vendôme", "12 place Vendôme\n75001 Paris"), true)), 2) {} } } }
        save("9_pickup_closed")
    }
    @Test fun payment() {
        app("5b_payment_before", Routes.CHECKOUT) { it.add(Catalog.byId("patek-6300g")!!) }
        rule.onNodeWithText("CONTINUER VERS LE PAIEMENT", substring = true, ignoreCase = true).performClick()
        save("5b_payment")
    }

    @Test fun detail() {
        val s = store()
        rule.setContent { ChronixTheme { DetailScreen(s, rememberNavController(), "patek-5811-1g") } }
        save("3_detail")
    }

    @Test fun confirmed() {
        rule.setContent { ChronixTheme { Box(Modifier.fillMaxSize().background(Palette.Blanc)) { Confirmed(Order("CHX-2026-482917", java.util.Date(), listOf(CartLine(Catalog.byId("patek-5811-1g")!!, 1), CartLine(Catalog.byId("ap-16202st")!!, 1)), 115_500, "M. Jean Dupont", "jean.dupont@exemple.fr", "12 avenue Montaigne\n75008 Paris\nFrance", "Transport sécurisé et assuré", "Visa •••• 4242"), 0) {} } } }
        save("6_confirmed")
    }
}
