package com.aido.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState

/** True when the user (or the system) asked for reduced motion. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Decorative loops run only while motion is allowed AND the screen is in the foreground (RESUMED). */
@Composable
fun rememberDecorativeMotionActive(): Boolean {
    val reduce = LocalReduceMotion.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    return !reduce && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
}

/** 0f..1f repeating phase. Stays at 0f (no running animation at all) while [active] is false. */
@Composable
fun rememberLoopPhase(active: Boolean, periodMillis: Int): State<Float> {
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(active, periodMillis) {
        if (!active) {
            phase.floatValue = 0f
            return@LaunchedEffect
        }
        val anim = Animatable(0f)
        anim.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing), RepeatMode.Restart),
        ) { phase.floatValue = value }
    }
    return phase
}
