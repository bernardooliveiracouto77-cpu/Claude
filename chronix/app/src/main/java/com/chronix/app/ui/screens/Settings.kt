package com.chronix.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.chronix.app.data.Store
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type

@Composable
fun SettingsScreen(store: Store, nav: NavHostController) {
    Column(Modifier.fillMaxSize()) {
        Header(store, nav, back = true)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp).navigationBarsPadding()) {
            Spacer(Modifier.height(36.dp))
            Label("Chronix")
            Spacer(Modifier.height(10.dp))
            Text("Paramètres", style = Type.Display, color = Palette.Noir)
            Spacer(Modifier.height(40.dp))

            Label("Retrait en boutique")
            Spacer(Modifier.height(14.dp))
            Hairline()
            SettingRow(
                title = "Click & Collect",
                text = "Propose, lors de la commande, le retrait de vos achats en boutique le jour même.",
                checked = store.clickCollect,
            ) { store.clickCollect = it; if (!it) store.storeClosed = false }
            Hairline()
            SettingRow(
                title = "Boutique indisponible",
                text = if (store.clickCollect) "Simule la fermeture imprévue de votre boutique de préférence Heure Locale : le retrait est reporté au lendemain."
                else "Activez d'abord le Click & Collect.",
                checked = store.storeClosed,
                enabled = store.clickCollect,
            ) { store.storeClosed = it }
            Hairline()

            Spacer(Modifier.height(28.dp))
            Text(
                "Ces options s'appliquent immédiatement à vos prochaines commandes.",
                style = Type.Small, color = Palette.TaupeClair,
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SettingRow(title: String, text: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .then(if (enabled) Modifier.plainClick { onChange(!checked) } else Modifier)
            .semantics { role = Role.Switch; stateDescription = if (checked) "Activé" else "Désactivé" }
            .padding(vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.Name, color = Palette.Noir)
            Spacer(Modifier.height(4.dp))
            Text(text, style = Type.Small, color = Palette.Taupe)
        }
        Spacer(Modifier.width(20.dp))
        Toggle(checked)
    }
}

/** Interrupteur fin, noir et blanc. */
@Composable
private fun Toggle(checked: Boolean) {
    val x by animateDpAsState(if (checked) 20.dp else 0.dp, tween(220), label = "x")
    val track by animateColorAsState(if (checked) Palette.Noir else Palette.Blanc, tween(220), label = "t")
    val knob by animateColorAsState(if (checked) Palette.Blanc else Palette.Noir, tween(220), label = "k")
    Box(
        Modifier.width(46.dp).height(26.dp)
            .background(track, RoundedCornerShape(13.dp))
            .border(1.dp, Palette.Noir, RoundedCornerShape(13.dp))
            .padding(4.dp),
    ) {
        Box(Modifier.offset(x = x).size(18.dp).background(knob, CircleShape))
    }
}
