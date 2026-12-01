package com.aido.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aido.app.AppViewModel
import com.aido.app.R
import com.aido.app.data.TrendPoint
import com.aido.app.ui.Fmt
import com.aido.app.ui.components.*
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.LocalReduceMotion

@Composable
fun HealthScreen(vm: AppViewModel) {
    val vitals by vm.vitals.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val reduce = LocalReduceMotion.current

    TabScreen {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Health", Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
            if (vm.isDemo) DemoChip()
        }

        AidoCard(containerColor = AidoColors.InfoBg, borderColor = AidoColors.InfoBg, contentPadding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon3D(R.drawable.ic3d_health_chart, 40.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    if (vm.isDemo) {
                        Text("Sample readings \u00B7 Demo", style = MaterialTheme.typography.titleSmall)
                        Text("These are sample data for demonstration only.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                    } else {
                        Text("Device readings", style = MaterialTheme.typography.titleSmall)
                        Text("Values appear here when your device reports them.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                    }
                }
            }
        }

        SegmentedSelector(listOf("Heart rate", "SpO\u2082"), tab, { tab = it })

        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                if (reduce) ContentTransform(EnterTransition.None, ExitTransition.None)
                else (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 24 }) togetherWith fadeOut(tween(120))
            },
            label = "healthTab",
        ) { t ->
            val heart = t == 0
            val latest = if (heart) vitals?.latestHeart else vitals?.latestSpo2
            val value = if (heart) latest?.heartBpm?.toString() else latest?.spo2?.toString()
            val trend = (if (heart) vitals?.heartTrend else vitals?.spo2Trend).orEmpty()
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AidoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon3D(if (heart) R.drawable.ic3d_heart else R.drawable.ic3d_lungs, 96.dp)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(value ?: "\u2014", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 52.sp))
                                if (value != null) Text(if (heart) " BPM" else " %", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                            }
                            Text(
                                if (latest != null) "${if (vm.isDemo) "Sample reading" else "Latest reading"} \u00B7 ${Fmt.time(latest.time)}" else "No reading available",
                                style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft,
                            )
                        }
                    }
                }

                AidoCard {
                    SectionHeading(if (heart) "Heart rate trend" else "SpO\u2082 trend") { if (vm.isDemo) DemoChip(text = "Demo") }
                    Spacer(Modifier.height(10.dp))
                    if (trend.size >= 2) {
                        if (heart) TrendChart(trend, 30, 120, 30, "heart", AidoColors.Pink)
                        else TrendChart(trend, 88, 100, 4, "spo2", AidoColors.Royal)
                    } else {
                        Text("Not enough readings to show a trend.", style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft)
                    }
                }

                AidoCard {
                    SectionHeading("Recent readings") { if (vm.isDemo) DemoChip(text = "Demo") }
                    val recent = vitals?.recent.orEmpty()
                    if (recent.isEmpty()) {
                        Text("No readings yet.", style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft, modifier = Modifier.padding(top = 8.dp))
                    }
                    recent.forEach { r ->
                        Row(
                            Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFF7FAFF)).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(Fmt.time(r.time), Modifier.width(92.dp), style = MaterialTheme.typography.bodyMedium)
                            Icon3D(R.drawable.ic3d_heart, 26.dp)
                            Text(" ${r.heartBpm?.let { "$it BPM" } ?: "\u2014"}", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                            Icon3D(R.drawable.ic3d_lungs, 26.dp)
                            Text(" ${r.spo2?.let { "$it%" } ?: "\u2014"}", Modifier.width(64.dp), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AidoColors.InfoBg)
                        .clickable { tab = if (heart) 1 else 0 }.padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(if (heart) "View oxygen levels" else "View heart rate", color = AidoColors.Royal, style = MaterialTheme.typography.labelLarge)
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = AidoColors.Royal)
                }
            }
        }
    }
}

/** Line chart that draws itself in once per tab (remembered across recompositions and tab switches). */
@Composable
private fun TrendChart(points: List<TrendPoint>, yMin: Int, yMax: Int, yStep: Int, key: String, lineColor: Color = AidoColors.Pink) {
    val reduce = LocalReduceMotion.current
    var played by rememberSaveable(key) { androidx.compose.runtime.mutableStateOf(false) }
    val progress = remember { Animatable(if (played || reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!played && !reduce) progress.animateTo(1f, tween(900))
        played = true
    }
    val ticks = (yMin..yMax step yStep).toList()
    val line = lineColor
    Row(Modifier.fillMaxWidth().height(190.dp)) {
        Column(Modifier.fillMaxHeight().padding(bottom = 26.dp), verticalArrangement = Arrangement.SpaceBetween) {
            ticks.reversed().forEach { Text("$it", style = MaterialTheme.typography.labelMedium, color = AidoColors.NavySoft) }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Canvas(Modifier.fillMaxWidth().weight(1f)) {
                val w = size.width; val h = size.height
                fun y(v: Int) = h - (v - yMin).toFloat() / (yMax - yMin) * h
                fun x(i: Int) = i.toFloat() / (points.size - 1) * w
                ticks.forEach { t -> drawLine(AidoColors.Border, Offset(0f, y(t)), Offset(w, y(t)), 1.dp.toPx()) }
                points.indices.forEach { i -> drawLine(AidoColors.Border.copy(alpha = 0.6f), Offset(x(i), 0f), Offset(x(i), h), 1.dp.toPx()) }
                val path = Path().apply {
                    moveTo(x(0), y(points[0].value))
                    for (i in 1 until points.size) {
                        val mid = (x(i - 1) + x(i)) / 2f
                        cubicTo(mid, y(points[i - 1].value), mid, y(points[i].value), x(i), y(points[i].value))
                    }
                }
                val fill = Path().apply { addPath(path); lineTo(w, h); lineTo(0f, h); close() }
                clipRect(right = w * progress.value) {
                    drawPath(fill, Brush.verticalGradient(listOf(line.copy(alpha = 0.28f), Color.Transparent)))
                    drawPath(path, line, style = Stroke(width = 2.5.dp.toPx()))
                    points.indices.forEach { i ->
                        drawCircle(Color.White, 5.dp.toPx(), Offset(x(i), y(points[i].value)))
                        drawCircle(line, 5.dp.toPx(), Offset(x(i), y(points[i].value)), style = Stroke(2.dp.toPx()))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().height(26.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                points.forEachIndexed { i, p ->
                    val label = if (i == 0) java.time.format.DateTimeFormatter.ofPattern("MMM d", java.util.Locale.US).format(p.time) else p.time.dayOfMonth.toString()
                    Text(label, style = MaterialTheme.typography.labelSmall, color = AidoColors.NavySoft, maxLines = 1)
                }
            }
        }
    }
}
