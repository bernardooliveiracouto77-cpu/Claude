package com.chronix.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import com.chronix.app.ui.components.Wordmark
import com.chronix.app.ui.theme.Palette
import kotlinx.coroutines.delay

/** Écran d'ouverture : le nom seul, sur blanc. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        a.animateTo(1f, tween(900))
        delay(500)
        onDone()
    }
    Box(Modifier.fillMaxSize().background(Palette.Blanc), contentAlignment = Alignment.Center) {
        Wordmark(Modifier.alpha(a.value))
    }
}
