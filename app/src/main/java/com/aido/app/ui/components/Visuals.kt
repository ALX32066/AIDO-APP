package com.aido.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.aido.app.R
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.LocalReduceMotion
import com.aido.app.ui.theme.rememberDecorativeMotionActive
import com.aido.app.ui.theme.rememberLoopPhase
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Decorative 3D image. Hidden from screen readers. */
@Composable
fun Icon3D(res: Int, size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(res),
        contentDescription = null,
        modifier = modifier.size(size).clearAndSetSemantics { },
        contentScale = ContentScale.Fit,
    )
}

/**
 * Gently floating 3D capsule. It only floats and rotates slightly; it never implies that a dose was
 * dispensed or taken. Stops entirely when motion is reduced or the screen is not in the foreground.
 */
@Composable
fun FloatingCapsule(size: Dp, modifier: Modifier = Modifier, baseRotation: Float = 0f) {
    val active = rememberDecorativeMotionActive()
    val phase = rememberLoopPhase(active, periodMillis = 5200)
    Box(modifier.size(size)) {
        Canvas(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.62f)
                .height(size * 0.10f)
                .graphicsLayer {
                    val s = 1f - 0.10f * sin(phase.value * 2f * PI.toFloat())
                    scaleX = s; scaleY = s
                    alpha = 0.85f + 0.15f * sin(phase.value * 2f * PI.toFloat())
                }
        ) {
            drawOval(
                brush = Brush.radialGradient(listOf(Color(0x440A2A6B), Color.Transparent)),
                size = Size(this.size.width, this.size.height),
            )
        }
        Icon3D(
            R.drawable.ic3d_capsule, size,
            Modifier.graphicsLayer {
                val t = phase.value * 2f * PI.toFloat()
                translationY = -sin(t) * 6.dp.toPx()
                rotationZ = baseRotation + sin(t + 1f) * 3f
            },
        )
    }
}

enum class ClockFace(
    val res: Int,
    val hubX: Float, val hubY: Float,
    val hourLen: Float, val minuteLen: Float,
    val thickness: Float, val hubRadius: Float,
) {
    Medication(R.drawable.clock_med_face, 0.482f, 0.4805f, 0.165f, 0.205f, 0.027f, 0.034f),
    Alarm(R.drawable.clock_alarm_face, 0.474f, 0.505f, 0.150f, 0.195f, 0.027f, 0.034f),
}

/**
 * Real clock: the face is a separate 3D layer and the hands are drawn on top and move around the hub.
 * The whole clock never spins. [reminderActive] adds a soft pulse ring and should be true only while a
 * dose is genuinely due.
 */
@Composable
fun AnimatedClock(
    face: ClockFace,
    size: Dp,
    modifier: Modifier = Modifier,
    reminderActive: Boolean = false,
) {
    val reduce = LocalReduceMotion.current
    val resumed = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value.isAtLeast(Lifecycle.State.RESUMED)
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(resumed, reduce) {
        while (resumed) {
            now = LocalTime.now()
            // Smooth second-by-second movement normally; one calm update per minute when motion is reduced.
            delay(if (reduce) 60_000L else 1_000L)
        }
    }
    val pulseActive = reminderActive && rememberDecorativeMotionActive()
    val pulse = rememberLoopPhase(pulseActive, periodMillis = 2400)

    val seconds = if (reduce) 0f else now.second.toFloat()
    val minuteAngle = (now.minute + seconds / 60f) * 6f
    val hourAngle = ((now.hour % 12) + now.minute / 60f) * 30f

    Box(modifier.size(size)) {
        if (pulseActive) {
            Canvas(Modifier.fillMaxSize()) {
                val p = pulse.value
                val r = this.size.minDimension * (0.40f + 0.16f * p)
                drawCircle(
                    color = AidoColors.Royal.copy(alpha = 0.35f * (1f - p)),
                    radius = r,
                    center = Offset(this.size.width * face.hubX, this.size.height * face.hubY),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }
        Icon3D(face.res, size)
        Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
            val w = this.size.width
            val c = Offset(w * face.hubX, this.size.height * face.hubY)
            val stroke = face.thickness * w
            fun tip(angleDeg: Float, len: Float): Offset {
                val rad = Math.toRadians((angleDeg - 90f).toDouble())
                return Offset(c.x + (cos(rad) * len * w).toFloat(), c.y + (sin(rad) * len * w).toFloat())
            }
            val hourTip = tip(hourAngle, face.hourLen)
            val minuteTip = tip(minuteAngle, face.minuteLen)
            val shadowShift = Offset(0.8.dp.toPx(), 1.6.dp.toPx())
            val shadow = Color(0x330A2A6B)
            drawLine(shadow, c + shadowShift, hourTip + shadowShift, stroke, StrokeCap.Round)
            drawLine(shadow, c + shadowShift, minuteTip + shadowShift, stroke, StrokeCap.Round)
            val handBrush = Brush.linearGradient(listOf(AidoColors.RoyalLight, AidoColors.RoyalDeep))
            drawLine(handBrush, c, hourTip, stroke, StrokeCap.Round)
            drawLine(handBrush, c, minuteTip, stroke, StrokeCap.Round)
            drawCircle(
                brush = Brush.radialGradient(listOf(AidoColors.RoyalLight, AidoColors.RoyalDeep), center = c - Offset(stroke * 0.3f, stroke * 0.3f), radius = face.hubRadius * w * 1.4f),
                radius = face.hubRadius * w, center = c,
            )
        }
    }
}

/** AIDO App official logo mark component. */
@Composable
fun LogoMark(size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_app_logo_transparent),
        contentDescription = "AIDO Logo",
        modifier = modifier.size(size).clearAndSetSemantics { },
        contentScale = ContentScale.Fit,
    )
}
