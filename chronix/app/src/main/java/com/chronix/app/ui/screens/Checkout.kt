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
import java.text.SimpleDateFormat
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Info
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.chronix.app.data.CartLine
import com.chronix.app.ui.components.WatchPhoto
import androidx.compose.foundation.layout.navigationBarsPadding
import kotlin.random.Random

private enum class Step { DELIVERY, PAYMENT, PROCESSING, CONFIRMED }

/** Récapitulatif figé au moment de la validation (le panier est vidé ensuite). */
internal data class Order(
    val number: String,
    val date: Date,
    val lines: List<CartLine>,
    val total: Int,
    val customer: String,
    val email: String,
    val address: String,
    val delivery: String,
    val payment: String,
    /** Retrait en boutique (Click & Collect), sinon null. */
    val pickup: Pickup? = null,
)

internal data class Pickup(val boutique: Boutique, val closed: Boolean)

internal data class Boutique(val name: String, val address: String)

private val boutiques = listOf(
    Boutique("Paris · Place Vendôme", "12 place Vendôme\n75001 Paris"),
    Boutique("Genève · Rue du Rhône", "48 rue du Rhône\n1204 Genève"),
    Boutique("Monaco · Place du Casino", "Place du Casino\n98000 Monaco"),
)

/** Message affiché quand la boutique de préférence est fermée (paramètre testeur). */
internal const val STORE_CLOSED_MESSAGE =
    "Votre boutique de préférence est indisponible à l'heure locale pour des raisons de fermeture qui nous sont inconnues à ce moment. " +
        "Il vous sera toutefois possible de récupérer votre commande demain."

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
    var boutique by rememberSaveable { mutableStateOf(0) }
    if (mode == 2 && !store.clickCollect) mode = 0

    // Paiement (jamais conservé)
    var card by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    var order by remember { mutableStateOf<Order?>(null) }
    BackHandler(step == Step.PAYMENT) { step = Step.DELIVERY }
    BackHandler(step == Step.CONFIRMED) { nav.goTop(Routes.HOME) }
    BackHandler(step == Step.PROCESSING) { }

    Column(Modifier.fillMaxSize().imePadding()) {
        if (step != Step.PROCESSING && step != Step.CONFIRMED) {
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
                        onButton = { showErrors = false; step = Step.PAYMENT },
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
                        Label(if (mode == 2) "Adresse de facturation" else "Adresse de livraison")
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
                        if (store.clickCollect) {
                            Spacer(Modifier.height(10.dp))
                            DeliveryOption("Click & Collect", "Retrait en boutique aujourd'hui, à partir de 17 h", "Offert", mode == 2) { mode = 2 }
                            AnimatedVisibility(mode == 2) {
                                Column(Modifier.padding(top = 20.dp)) {
                                    Label("Boutique de retrait")
                                    Spacer(Modifier.height(6.dp))
                                    boutiques.forEachIndexed { i, b ->
                                        Row(
                                            Modifier.fillMaxWidth().plainClick { boutique = i }.padding(vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(Modifier.size(14.dp).border(0.8.dp, if (i == boutique) Palette.Noir else Palette.Taupe, CircleShape), contentAlignment = Alignment.Center) {
                                                if (i == boutique) Box(Modifier.size(6.dp).background(Palette.Noir, CircleShape))
                                            }
                                            Spacer(Modifier.width(14.dp))
                                            Column {
                                                Text(b.name, style = Type.Body, color = Palette.Noir)
                                                Text(b.address.replace("\n", ", "), style = Type.Small, color = Palette.Taupe)
                                            }
                                        }
                                    }
                                }
                            }
                        }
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
                        onButton = { step = Step.PROCESSING },
                        total = total,
                        icon = Icons.Outlined.Lock,
                    ) {
                        Spacer(Modifier.height(8.dp))
                        Label("Paiement par carte bancaire")
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Visa", "Mastercard", "American Express", "CB").forEach { b ->
                                val on = digits.isNotEmpty() && (brand == b || (b == "CB" && brand == "Carte bancaire"))
                                Text(
                                    b.uppercase(),
                                    Modifier.border(if (on) 0.9.dp else 0.5.dp, if (on) Palette.Noir else Palette.Filet).padding(horizontal = 9.dp, vertical = 6.dp),
                                    style = Type.Label.copy(fontSize = Type.Label.fontSize * 0.8f),
                                    color = if (on) Palette.Noir else Palette.Taupe,
                                    maxLines = 1,
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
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
                                "Paiement chiffré et protégé par 3-D Secure. Vos données bancaires ne sont pas conservées.",
                                style = Type.Small, color = Palette.TaupeClair,
                            )
                        }
                        if (showErrors && !valid) {
                            Spacer(Modifier.height(18.dp))
                            Text("Vérifiez les informations de votre carte.", style = Type.Small, color = Palette.Refus)
                        }
                    }
                }
                Step.PROCESSING -> Processing {
                    val digits = card.filter { it.isDigit() }
                    order = Order(
                        number = "CHX-" + Calendar.getInstance().get(Calendar.YEAR) + "-" + Random.nextInt(100000, 999999),
                        date = Date(),
                        lines = store.lines,
                        total = store.subtotal,
                        customer = "$civility $first $last".trim().ifBlank { "—" },
                        email = email,
                        address = listOf(address, "$zip $city".trim(), "France").filter { it.isNotBlank() }.joinToString("\n"),
                        delivery = when (mode) { 0 -> "Transport sécurisé et assuré"; 1 -> "Rendez-vous en salon privé"; else -> "Click & Collect" },
                        pickup = if (mode == 2) Pickup(boutiques[boutique], closed = store.storeClosed) else null,
                        payment = if (digits.length >= 4) "${cardBrand(digits)} •••• ${digits.takeLast(4)}" else "Carte bancaire",
                    )
                    card = ""; cvc = ""; expiry = ""
                    store.clear()
                    step = Step.CONFIRMED
                }
                Step.CONFIRMED -> order?.let { Confirmed(it, deliveryMode = mode) { nav.goTop(Routes.HOME) } }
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
        Column(Modifier.background(Palette.Blanc).navigationBarsPadding()) {
            Hairline()
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 22.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("TOTAL TTC", style = Type.Label, color = Palette.Taupe, modifier = Modifier.weight(1f))
                    Text(formatPrice(total), style = Type.Price, color = Palette.Noir, maxLines = 1, softWrap = false)
                }
                Spacer(Modifier.height(12.dp))
                BlackButton(button, onButton, Modifier.fillMaxWidth())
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
    // L'aiguille tourne, puis se fige un instant (comme un vrai terminal de paiement) avant la confirmation.
    val hand = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        hand.animateTo(720f, tween(2400, easing = LinearEasing))
        hand.animateTo(810f, tween(450, easing = LinearEasing))
        delay(1600)
        onDone()
    }
    val angle = hand.value
    Column(Modifier.fillMaxSize().padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        // Petite horloge : une aiguille qui tourne
        Canvas(Modifier.size(34.dp)) {
            val c = center
            drawCircle(Palette.Noir, style = Stroke(1.4.dp.toPx()))
            val r = size.minDimension / 2 * 0.62f
            val a = Math.toRadians(angle - 90.0).toFloat()
            drawLine(Palette.Noir, c, Offset(c.x + r * kotlin.math.cos(a), c.y + r * kotlin.math.sin(a)), 1.4.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Palette.Noir, c, Offset(c.x, c.y - r * 0.6f), 1.4.dp.toPx(), cap = StrokeCap.Round)
        }
        Spacer(Modifier.height(18.dp))
        Text("Paiement en cours…", style = Type.Body, color = Palette.Taupe)
    }
}

@Composable
internal fun Confirmed(order: Order, deliveryMode: Int, onContinue: () -> Unit) {
    var notice by rememberSaveable { mutableStateOf(order.pickup?.closed == true) }
    if (notice) StoreClosedDialog { notice = false }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(900)) }
    val fmt = SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH)
    val eta = Calendar.getInstance().apply {
        time = order.date
        var n = 0
        while (n < 3) { add(Calendar.DAY_OF_MONTH, 1); if (get(Calendar.DAY_OF_WEEK) !in listOf(Calendar.SATURDAY, Calendar.SUNDAY)) n++ }
    }.time
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(Modifier.statusBarsPadding()) { Stepper(3) }
        Hairline()
        Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(72.dp)) {
                drawCircle(Palette.Noir, style = Stroke(1.5f))
                val s = size.minDimension
                val p = appear.value
                val a = Offset(s * 0.30f, s * 0.52f); val b = Offset(s * 0.44f, s * 0.66f); val c = Offset(s * 0.71f, s * 0.37f)
                val p1 = (p / 0.4f).coerceAtMost(1f); val p2 = ((p - 0.4f) / 0.6f).coerceIn(0f, 1f)
                drawLine(Palette.Noir, a, a + (b - a) * p1, 2.5f, cap = StrokeCap.Round)
                if (p2 > 0f) drawLine(Palette.Noir, b, b + (c - b) * p2, 2.5f, cap = StrokeCap.Round)
            }
            Spacer(Modifier.height(28.dp))
            Label("Commande confirmée")
            Spacer(Modifier.height(12.dp))
            Text("Merci pour votre commande", style = Type.Display, color = Palette.Noir, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text(
                "Votre paiement a été accepté. " + if (order.email.isNotBlank()) "Un e-mail de confirmation a été envoyé à ${order.email}." else "Un e-mail de confirmation vous sera adressé.",
                style = Type.Body, color = Palette.Taupe, textAlign = TextAlign.Center,
            )
            if (order.pickup?.closed == true) {
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth().border(0.8.dp, Palette.Noir).padding(18.dp)) {
                    Icon(Icons.Outlined.Info, null, tint = Palette.Noir, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(STORE_CLOSED_MESSAGE, style = Type.Small, color = Palette.Noir)
                }
            }
            Spacer(Modifier.height(28.dp))
            Column(Modifier.fillMaxWidth().background(Palette.Grege).padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Label("Numéro de commande")
                Spacer(Modifier.height(6.dp))
                Text(order.number, style = Type.Title, color = Palette.Noir)
            }
        }
        Column(Modifier.padding(horizontal = 28.dp)) {
            Label("Récapitulatif")
            Spacer(Modifier.height(10.dp))
            order.lines.forEach { line ->
                Hairline()
                Row(Modifier.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    WatchPhoto(line.watch.photos.first(), Modifier.size(width = 64.dp, height = 80.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(line.watch.brand.uppercase(), style = Type.Label.copy(fontSize = Type.Label.fontSize * 0.9f), color = Palette.Taupe)
                        Spacer(Modifier.height(3.dp))
                        Text(line.watch.name, style = Type.Name, color = Palette.Noir)
                        Text((line.watch.reference ?: line.watch.caseInfo) + if (line.quantity > 1) "  ×${line.quantity}" else "", style = Type.Small, color = Palette.Taupe)
                    }
                    Text(formatPrice(line.total), style = Type.Body, color = Palette.Noir)
                }
            }
            Hairline()
            Spacer(Modifier.height(10.dp))
            SummaryRow(if (order.pickup != null) "Retrait en boutique" else "Livraison", "Offert" + if (order.pickup != null) "" else "e")
            SummaryRow("Total payé TTC", formatPrice(order.total), strong = true)
            Spacer(Modifier.height(30.dp))
            Info("Date", fmt.format(order.date).replaceFirstChar { it.uppercase() })
            Info("Client", order.customer)
            Info("Paiement", order.payment)
            Info("Mode de remise", order.delivery)
            val pickup = order.pickup
            if (pickup != null) {
                val day = Calendar.getInstance().apply { time = order.date; if (pickup.closed) add(Calendar.DAY_OF_MONTH, 1) }.time
                Info(
                    "Retrait",
                    (if (pickup.closed) "Demain, " else "Aujourd'hui, ") + fmt.format(day) + (if (pickup.closed) ", à partir de 10 h" else ", à partir de 17 h"),
                )
                Info("Boutique", pickup.boutique.name + "\n" + pickup.boutique.address)
                Info("Facturation", order.address)
            } else {
                Info(
                    if (deliveryMode == 0) "Livraison estimée" else "Rendez-vous",
                    if (deliveryMode == 0) fmt.format(eta).replaceFirstChar { it.uppercase() } else "Un conseiller vous contactera sous 24 heures",
                )
                Info("Adresse", order.address)
            }
            Hairline()
            Spacer(Modifier.height(32.dp))
            BlackButton("Continuer mes achats", onContinue, Modifier.fillMaxWidth())
            Spacer(Modifier.height(28.dp))
            Text(
                "Vitrine de démonstration : aucun paiement réel n'a été effectué.",
                Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 24.dp),
                style = Type.Small.copy(fontSize = Type.Small.fontSize * 0.85f), color = Palette.TaupeClair, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StoreClosedDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().background(Palette.Blanc).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Label("Retrait en boutique")
            Spacer(Modifier.height(12.dp))
            Text("Boutique indisponible", style = Type.Title, color = Palette.Noir, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text(STORE_CLOSED_MESSAGE, style = Type.Body, color = Palette.Encre, textAlign = TextAlign.Center)
            Spacer(Modifier.height(26.dp))
            BlackButton("J'ai compris", onDismiss, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Info(label: String, value: String) {
    Hairline()
    Row(Modifier.fillMaxWidth().padding(vertical = 13.dp)) {
        Text(label, style = Type.Small, color = Palette.Taupe, modifier = Modifier.weight(0.4f))
        Text(value, style = Type.Body.copy(fontSize = Type.Small.fontSize * 1.05f), color = Palette.Noir, modifier = Modifier.weight(0.6f))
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
