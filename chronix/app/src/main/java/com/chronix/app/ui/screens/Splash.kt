package com.chronix.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.chronix.app.ui.components.Monogram
import com.chronix.app.ui.theme.Palette
import com.chronix.app.ui.theme.Type
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val mono = remember { Animatable(0f) }
    val word = remember { Animatable(0f) }
    val line = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { mono.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
        delay(450)
        launch { word.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
        delay(500)
        line.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        delay(700)
        onDone()
    }
    Box(Modifier.fillMaxSize().background(Palette.Ebene), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Monogram(Modifier.alpha(mono.value), size = 64.dp)
            Spacer(Modifier.height(36.dp))
            Text(
                "CHRONIX",
                Modifier.alpha(word.value),
                style = Type.Display.copy(letterSpacing = (0.25f + 0.25f * word.value).em, fontSize = Type.Display.fontSize * 0.8f),
                color = Palette.Ivoire,
            )
            Spacer(Modifier.height(18.dp))
            Box(Modifier.width(120.dp * line.value).height(0.8.dp).background(Palette.Or))
            Spacer(Modifier.height(18.dp))
            Text("Maison de haute horlogerie", Modifier.alpha(line.value), style = Type.Italic, color = Palette.OrClair)
        }
    }
}
