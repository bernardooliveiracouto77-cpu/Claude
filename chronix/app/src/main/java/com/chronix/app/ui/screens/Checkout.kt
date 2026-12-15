package com.chronix.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.navigation.NavHostController
import com.chronix.app.data.Store
import com.chronix.app.data.formatPrice
import com.chronix.app.ui.Routes
import com.chronix.app.ui.components.BlackButton
import com.chronix.app.ui.components.Hairline
import com.chronix.app.ui.components.Label
import com.chronix.app.ui.components.LineButton
import com.chronix.app.ui.components.plainClick
import com.chronix.app.ui.goTop
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Sans
import com.chronix.app.ui.theme.Type
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.random.Random

private enum class Step { DELIVERY, PAYMENT, PROCESSING, REFUSED }

@Composable
fun CheckoutScreen(store: Store, nav: NavHostController) {
    var step by rememberSaveable { mutableStateOf(Step.DELIVERY) }
    val total = store.subtotal

    // Livraison
    var civility by rememberSaveable { mutableStateOf("Monsieur") }
    var first by rememberSaveable { mutableStateOf("") }
    var last by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var zip by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableStateOf(0) }

    // Paiement (jamais conservé)
    var card by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    BackHandler(step == Step.PAYMENT || step == Step.REFUSED) {
        step = Step.DELIVERY.takeIf { step == Step.PAYMENT } ?: Step.PAYMENT
    }
    BackHandler(step == Step.PROCESSING) { }

    Column(Modifier.fillMaxSize().imePadding()) {
        if (step != Step.PROCESSING && step != Step.REFUSED) {
            CheckoutBar { if (step == Step.PAYMENT) step = Step.DELIVERY else nav.popBackStack() }
            Stepper(if (step == Step.DELIVERY) 0 else 1)
        }
        AnimatedContent(step, label = "step", transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(250)) }) { s ->
            when (s) {
                Step.DELIVERY -> {
                    val valid = first.isNotBlank() && last.isNotBlank() && email.contains("@") && email.contains(".") &&
                        phone.filter { it.isDigit() }.length >= 9 && address.isNotBlank() && zip.length >= 4 && city.isNotBlank()
                    FormPage(
                        button = "Continuer vers le paiement",
                        onButton = { if (valid) { showErrors = false; step = Step.PAYMENT } else showErrors = true },
                        total = total,
                    ) {
                        Label("Vos coordonnées")
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Monsieur", "Madame").forEach { c ->
                                Choice(c, c == civility) { civility = c }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Field("Prénom", first, { first = it }, Modifier.weight(1f), error = showErrors && first.isBlank(), caps = KeyboardCapitalization.Words)
                            Field("Nom", last, { last = it }, Modifier.weight(1f), error = showErrors && last.isBlank(), caps = KeyboardCapitalization.Words)
                        }
                        Field("Adresse e-mail", email, { email = it.trim() }, error = showErrors && !(email.contains("@") && email.contains(".")), keyboard = KeyboardType.Email)
                        Field("Téléphone", phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18) }, error = showErrors && phone.filter { it.isDigit() }.length < 9, keyboard = KeyboardType.Phone)
                        Spacer(Modifier.height(26.dp))
                        Label("Adresse de livraison")
                        Field("Adresse", address, { address = it }, error = showErrors && address.isBlank(), caps = KeyboardCapitalization.Words)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Field("Code postal", zip, { zip = it.filter { c -> c.isLetterOrDigit() }.take(8) }, Modifier.weight(0.4f), error = showErrors && zip.length < 4, keyboard = KeyboardType.Number)
                            Field("Ville", city, { city = it }, Modifier.weight(0.6f), error = showErrors && city.isBlank(), caps = KeyboardCapitalization.Words)
                        }
                        Field("Pays", "France", {}, readOnly = true)
                        Spacer(Modifier.height(26.dp))
                        Label("Mode de remise")
                        Spacer(Modifier.height(12.dp))
                        DeliveryOption("Transport sécurisé et assuré", "Remise contre signature sous 48 à 72 heures", "Offert", mode == 0) { mode = 0 }
                        Spacer(Modifier.height(10.dp))
                        DeliveryOption("Rendez-vous en salon privé", "Présentation de la pièce par un conseiller, sur rendez-vous", "Offert", mode == 1) { mode = 1 }
                        if (showErrors && !valid) {
                            Spacer(Modifier.height(18.dp))
                            Text("Merci de compléter les champs indiqués.", style = Type.Small, color = Palette.Refus)
                        }
                    }
                }
                Step.PAYMENT -> {
                    val digits = card.filter { it.isDigit() }
                    val brand = cardBrand(digits)
                    val expOk = expiryValid(expiry)
                    val valid = digits.length in 15..16 && holder.isNotBlank() && expOk && cvc.length in 3..4
                    FormPage(
                        button = "Payer ${formatPrice(total)}",
                        onButton = { if (valid) step = Step.PROCESSING else showErrors = true },
                        total = total,
                        icon = Icons.Outlined.Lock,
                    ) {
                        CardPreview(digits, holder, expiry, brand)
                        Spacer(Modifier.height(26.dp))
                        Label("Carte bancaire")
                        CardField(card, { card = it }, error = showErrors && digits.length !in 15..16)
                        Field("Titulaire de la carte", holder, { holder = it.uppercase() }, error = showErrors && holder.isBlank(), caps = KeyboardCapitalization.Characters)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Field("Expiration (MM/AA)", expiry, { expiry = formatExpiry(it) }, Modifier.weight(1f), error = showErrors && !expOk, keyboard = KeyboardType.Number)
                            Field("Cryptogramme", cvc, { cvc = it.filter { c -> c.isDigit() }.take(4) }, Modifier.weight(1f), error = showErrors && cvc.length !in 3..4, keyboard = KeyboardType.NumberPassword)
                        }
                        Spacer(Modifier.height(22.dp))
                        Row(Modifier.fillMaxWidth().border(0.5.dp, Palette.Filet).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lock, null, tint = Palette.Noir, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Paiement chiffré et protégé par 3-D Secure. Livraison à $first $last, $city.",
                                style = Type.Small, color = Palette.TaupeClair,
                            )
                        }
                        if (showErrors && !valid) {
                            Spacer(Modifier.height(18.dp))
                            Text("Vérifiez les informations de votre carte.", style = Type.Small, color = Palette.Refus)
                        }
                    }
                }
                Step.PROCESSING -> Processing { step = Step.REFUSED }
                Step.REFUSED -> Refused(
                    total = total,
                    onRetry = { card = ""; cvc = ""; expiry = ""; showErrors = false; step = Step.PAYMENT },
                    onCart = { nav.goTop(Routes.CART) },
                )
            }
        }
    }
}

@Composable
private fun Stepper(current: Int) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf("Livraison", "Paiement", "Confirmation").forEachIndexed { i, label ->
            val on = i <= current
            Box(
                Modifier.size(22.dp).then(if (on) Modifier.background(Palette.Noir) else Modifier.border(0.6.dp, Palette.Taupe)),
                contentAlignment = Alignment.Center,
            ) {
                if (i < current) Icon(Icons.Outlined.Check, null, tint = Palette.Blanc, modifier = Modifier.size(13.dp))
                else Text("${i + 1}", style = Type.Label.copy(letterSpacing = 0.em), color = if (on) Palette.Blanc else Palette.Taupe)
            }
            Spacer(Modifier.width(8.dp))
            Text(label.uppercase(), style = Type.Label.copy(letterSpacing = 0.12.em), color = if (on) Palette.Noir else Palette.Taupe)
            if (i < 2) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f).height(0.6.dp).background(Palette.Filet))
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun FormPage(
    button: String,
    onButton: () -> Unit,
    total: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 12.dp)) {
            content()
            Spacer(Modifier.height(30.dp))
        }
        Column(Modifier.background(Palette.Blanc)) {
            Hairline()
            Row(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TOTAL TTC", style = Type.Label, color = Palette.Taupe)
                    Text(formatPrice(total), style = Type.Price, color = Palette.Noir)
                }
                BlackButton(button, onButton)
            }
        }
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label.uppercase(),
        Modifier
            .then(if (selected) Modifier.background(Palette.Noir) else Modifier.border(0.6.dp, Palette.Filet))
            .plainClick(onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        style = Type.Label, color = if (selected) Palette.Blanc else Palette.TaupeClair,
    )
}

@Composable
private fun DeliveryOption(title: String, text: String, price: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().border(if (selected) 0.9.dp else 0.5.dp, if (selected) Palette.Noir else Palette.Filet).plainClick(onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(16.dp).border(0.8.dp, if (selected) Palette.Noir else Palette.Taupe), contentAlignment = Alignment.Center) {
            if (selected) Box(Modifier.size(8.dp).background(Palette.Noir))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.Body, color = Palette.Noir)
            Text(text, style = Type.Small, color = Palette.Taupe)
        }
        Text(price, style = Type.Small, color = Palette.Noir)
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text,
    caps: KeyboardCapitalization = KeyboardCapitalization.None,
    readOnly: Boolean = false,
) {
    Column(modifier.fillMaxWidth().padding(top = 18.dp)) {
        Text(label.uppercase(), style = Type.Label, color = if (error) Palette.Refus else Palette.Taupe)
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            value, onChange,
            Modifier.fillMaxWidth().padding(vertical = 6.dp),
            readOnly = readOnly,
            singleLine = true,
            textStyle = Type.Body.copy(fontFamily = Sans, color = if (readOnly) Palette.TaupeClair else Palette.Noir, fontSize = Type.Body.fontSize * 1.1f),
            cursorBrush = SolidColor(Palette.Noir),
            keyboardOptions = KeyboardOptions(capitalization = caps, keyboardType = keyboard),
        )
        Box(Modifier.fillMaxWidth().height(if (error) 1.dp else 0.6.dp).background(if (error) Palette.Refus else Palette.TaupeClair))
    }
}

@Composable
private fun CardField(value: String, onChange: (String) -> Unit, error: Boolean) {
    var tfv by remember { mutableStateOf(TextFieldValue(value)) }
    Column(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        Text("NUMÉRO DE CARTE", style = Type.Label, color = if (error) Palette.Refus else Palette.Taupe)
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            tfv,
            { new ->
                val digits = new.text.filter { it.isDigit() }.take(16)
                val formatted = digits.chunked(4).joinToString(" ")
                tfv = TextFieldValue(formatted, TextRange(formatted.length))
                onChange(formatted)
            },
            Modifier.fillMaxWidth().padding(vertical = 6.dp),
            singleLine = true,
            textStyle = Type.Body.copy(color = Palette.Noir, fontSize = Type.Body.fontSize * 1.15f, letterSpacing = 0.08.em),
            cursorBrush = SolidColor(Palette.Noir),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Box(Modifier.fillMaxWidth().height(if (error) 1.dp else 0.6.dp).background(if (error) Palette.Refus else Palette.TaupeClair))
    }
}

/** Aperçu de la carte façon carte métal noire. */
@Composable
private fun CardPreview(digits: String, holder: String, expiry: String, brand: String) {
    val masked = (digits + "•".repeat((16 - digits.length).coerceAtLeast(0))).chunked(4).joinToString("  ")
    Box(
        Modifier.fillMaxWidth().aspectRatio(1.586f)
            .background(Brush.linearGradient(listOf(Color(0xFF2A2622), Color(0xFF0E0D0C), Color(0xFF1F1B17))))
            
            .padding(22.dp),
    ) {
        Text("CHRONIX", Modifier.align(Alignment.TopStart), style = Type.Button.copy(letterSpacing = 0.4.em), color = Palette.Blanc)
        Text(brand.uppercase(), Modifier.align(Alignment.TopEnd), style = Type.Label, color = Palette.TaupeClair)
        Canvas(Modifier.align(Alignment.CenterStart).size(width = 44.dp, height = 32.dp)) {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFFE6CF9E), Color(0xFFA88A55), Color(0xFFD9C08A))), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f))
            val w = size.width; val h = size.height
            drawLine(Color(0x55000000), Offset(w * 0.33f, 0f), Offset(w * 0.33f, h), 1.5f)
            drawLine(Color(0x55000000), Offset(w * 0.66f, 0f), Offset(w * 0.66f, h), 1.5f)
            drawLine(Color(0x55000000), Offset(0f, h / 2), Offset(w, h / 2), 1.5f)
        }
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(masked, style = Type.Title.copy(letterSpacing = 0.06.em), color = Palette.Blanc)
            Spacer(Modifier.height(10.dp))
            Row {
                Text(holder.ifBlank { "TITULAIRE" }, style = Type.Label, color = Palette.TaupeClair, modifier = Modifier.weight(1f), maxLines = 1)
                Text(expiry.ifBlank { "MM/AA" }, style = Type.Label, color = Palette.TaupeClair)
            }
        }
    }
}

private fun cardBrand(d: String) = when {
    d.startsWith("4") -> "Visa"
    d.length >= 2 && d.take(2).toInt() in 51..55 -> "Mastercard"
    d.length >= 4 && d.take(4).toInt() in 2221..2720 -> "Mastercard"
    d.startsWith("34") || d.startsWith("37") -> "American Express"
    else -> "Carte bancaire"
}

private fun formatExpiry(raw: String): String {
    val d = raw.filter { it.isDigit() }.take(4)
    return if (d.length > 2) d.take(2) + "/" + d.drop(2) else d
}

private fun expiryValid(e: String): Boolean {
    if (!Regex("""\d{2}/\d{2}""").matches(e)) return false
    val m = e.take(2).toInt(); val y = 2000 + e.takeLast(2).toInt()
    if (m !in 1..12) return false
    val now = Calendar.getInstance()
    val cy = now.get(Calendar.YEAR); val cm = now.get(Calendar.MONTH) + 1
    return y > cy || (y == cy && m >= cm)
}

@Composable
private fun Processing(onDone: () -> Unit) {
    val steps = listOf(
        "Connexion sécurisée à votre banque",
        "Authentification 3-D Secure",
        "Demande d'autorisation",
    )
    var current by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        for (i in steps.indices) { current = i; delay(1400) }
        delay(500)
        onDone()
    }
    val spin = rememberInfiniteTransition(label = "spin")
    val angle by spin.animateFloat(0f, 360f, infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart), label = "a")
    Column(Modifier.fillMaxSize().padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Canvas(Modifier.size(84.dp)) {
            drawCircle(Palette.Filet, style = Stroke(1.5f))
            drawArc(Palette.Noir, angle, 70f, false, style = Stroke(3f, cap = StrokeCap.Round))
            // Petite aiguille au centre
            val c = center
            val r = size.minDimension / 2 * 0.55f
            val a = Math.toRadians(angle * 2.0 - 90).toFloat()
            drawLine(Palette.Noir, c, Offset(c.x + r * kotlin.math.cos(a), c.y + r * kotlin.math.sin(a)), 2f, cap = StrokeCap.Round)
            drawCircle(Palette.Noir, 4f, c)
        }
        Spacer(Modifier.height(40.dp))
        Text("Traitement de votre paiement", style = Type.Title, color = Palette.Noir, textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        steps.forEachIndexed { i, label ->
            Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                    when {
                        i < current -> Icon(Icons.Outlined.Check, null, tint = Palette.Noir, modifier = Modifier.size(14.dp))
                        i == current -> Box(Modifier.size(6.dp).background(Palette.Noir))
                        else -> Box(Modifier.size(5.dp).border(0.6.dp, Palette.Taupe))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(label, style = Type.Body, color = if (i <= current) Palette.Noir else Palette.Taupe)
            }
        }
        Spacer(Modifier.height(36.dp))
        Text("Merci de ne pas quitter cette page.", style = Type.Small, color = Palette.Taupe)
    }
}

@Composable
internal fun Refused(total: Int, onRetry: () -> Unit, onCart: () -> Unit) {
    val ref = remember { "CHX-" + Random.nextInt(100000, 999999) }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(900)) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(86.dp)) {
            drawCircle(Palette.Refus.copy(alpha = 0.25f))
            drawCircle(Color(0xFFC0675A), style = Stroke(2f))
            val p = appear.value
            val s = size.minDimension
            drawLine(Color(0xFFE6B3A8), Offset(s * 0.35f, s * 0.35f), Offset(s * (0.35f + 0.3f * p), s * (0.35f + 0.3f * p)), 3f, cap = StrokeCap.Round)
            drawLine(Color(0xFFE6B3A8), Offset(s * 0.65f, s * 0.35f), Offset(s * (0.65f - 0.3f * p), s * (0.35f + 0.3f * p)), 3f, cap = StrokeCap.Round)
        }
        Spacer(Modifier.height(32.dp))
        Label("Transaction non aboutie", color = Palette.Refus)
        Spacer(Modifier.height(12.dp))
        Text("Paiement refusé", style = Type.Display.copy(fontSize = Type.Display.fontSize * 0.85f), color = Palette.Noir, textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        Hairline(Modifier.width(40.dp))
        Spacer(Modifier.height(18.dp))
        Text(
            "Votre établissement bancaire n'a pas autorisé ce paiement de ${formatPrice(total)}.",
            style = Type.Body, color = Palette.TaupeClair, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Column(Modifier.fillMaxWidth().border(0.5.dp, Palette.Filet).padding(20.dp)) {
            SummaryRow("Référence", ref)
            SummaryRow("Motif", "Code 05 — ne pas honorer")
            SummaryRow("Montant débité", "0 €")
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Aucun montant n'a été prélevé et votre panier est conservé. Vous pouvez réessayer avec une autre carte ou contacter votre banque.",
            style = Type.Small, color = Palette.Taupe, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        BlackButton("Réessayer avec une autre carte", onRetry, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        LineButton("Retour au panier", onCart, Modifier.fillMaxWidth())
        Spacer(Modifier.height(36.dp))
        Text(
            "Vitrine de démonstration : tous les paiements sont volontairement refusés.",
            style = Type.Small.copy(fontSize = Type.Small.fontSize * 0.8f), color = Palette.TaupeClair, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CheckoutBar(onBack: () -> Unit) {
    Column(Modifier.background(Palette.Blanc).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 10.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(44.dp).plainClick(onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Retour", Modifier.size(24.dp), tint = Palette.Noir)
            }
            Text("COMMANDE", Modifier.align(Alignment.Center), style = Type.Button, color = Palette.Noir)
            Icon(Icons.Outlined.Lock, "Paiement sécurisé", Modifier.align(Alignment.CenterEnd).padding(12.dp).size(18.dp), tint = Palette.Taupe)
        }
        Hairline()
    }
}
