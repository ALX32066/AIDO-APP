package com.aido.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aido.app.AppViewModel
import com.aido.app.R
import com.aido.app.data.DeviceLogKind
import com.aido.app.data.MedicineLogEntry
import com.aido.app.data.MedicineLogKind
import com.aido.app.data.WeeklySummary
import com.aido.app.ui.Fmt
import com.aido.app.ui.components.*
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.LocalReduceMotion
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(vm: AppViewModel) {
    val medicine by vm.medicineLog.collectAsStateWithLifecycle()
    val device by vm.deviceLog.collectAsStateWithLifecycle()
    val weekly by vm.weekly.collectAsStateWithLifecycle()
    val reduce = LocalReduceMotion.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var dayEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val date = LocalDate.ofEpochDay(dayEpoch)

    TabScreen {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("History", style = MaterialTheme.typography.headlineLarge)
                Text("Medicine log & device events", style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Normal), color = AidoColors.NavySoft)
            }
            Icon3D(R.drawable.ic3d_history_clock, 130.dp)
        }
        SegmentedSelector(listOf("Medicine", "Device"), tab, { tab = it })

        AidoCard(onClick = { picking = true }, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CalendarMonth, null, tint = AidoColors.Navy)
                Spacer(Modifier.width(12.dp))
                Text(Fmt.dayMonthYear(date), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Icon(Icons.Rounded.KeyboardArrowDown, "Choose date", tint = AidoColors.Navy)
            }
        }

        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                if (reduce) ContentTransform(EnterTransition.None, ExitTransition.None)
                else (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 24 }) togetherWith fadeOut(tween(120))
            },
            label = "historyTab",
        ) { t ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (t == 0) {
                    val rows = medicine.filter { it.dateTime.toLocalDate() == date }.sortedBy { it.dateTime }
                    if (rows.isEmpty()) {
                        AidoCard { Text("No medicine records for this date.", style = MaterialTheme.typography.bodyLarge, color = AidoColors.NavySoft) }
                    } else {
                        AidoCard(contentPadding = PaddingValues(vertical = 4.dp)) { rows.forEach { MedicineRow(it) } }
                    }
                    weekly?.let { WeeklyCard(it, vm.isDemo) }
                } else {
                    val rows = device.filter { it.dateTime.toLocalDate() == date }.sortedByDescending { it.dateTime }
                    if (rows.isEmpty()) {
                        AidoCard { Text("No device events for this date.", style = MaterialTheme.typography.bodyLarge, color = AidoColors.NavySoft) }
                    } else {
                        AidoCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                            rows.forEach { e ->
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(Fmt.time(e.dateTime), style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                                        Text(e.detail, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    StatusBadge(
                                        when (e.kind) {
                                            DeviceLogKind.Online -> "Online"
                                            DeviceLogKind.Offline -> "Offline"
                                            DeviceLogKind.ScheduleReceived -> "Saved"
                                            DeviceLogKind.TemperatureError -> "Sensor"
                                        },
                                        when (e.kind) {
                                            DeviceLogKind.Online, DeviceLogKind.ScheduleReceived -> BadgeTone.Success
                                            DeviceLogKind.Offline -> BadgeTone.Warning
                                            DeviceLogKind.TemperatureError -> BadgeTone.Danger
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (picking) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dayEpoch = java.time.Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay() }
                    picking = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancel") } },
        ) { DatePicker(state) }
    }
}

private fun kindStyle(k: MedicineLogKind): Triple<String, BadgeTone, String> = when (k) {
    MedicineLogKind.Dispensed -> Triple("Dispensed", BadgeTone.Success, "Tablets were released to the tray.")
    MedicineLogKind.Uncollected -> Triple("Uncollected", BadgeTone.Warning, "Tablets were left in the tray and safely retracted.")
    MedicineLogKind.Missed -> Triple("Missed", BadgeTone.Danger, "No dose was released at this time.")
    MedicineLogKind.Incomplete -> Triple("Incomplete", BadgeTone.Danger, "Drop failure: Check medication supply.")
}

@Composable
private fun MedicineRow(e: MedicineLogEntry) {
    var open by rememberSaveable(e.id) { mutableStateOf(false) }
    val (label, tone, detail) = kindStyle(e.kind)
    Column(Modifier.clickable { open = !open }.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn48()) {
            Icon3D(R.drawable.ic3d_capsule, 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(Fmt.time(e.dateTime), style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                Text(e.medicine, style = MaterialTheme.typography.titleMedium)
            }
            StatusBadge(label, tone)
            Icon(if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, if (open) "Hide details" else "Show details", tint = AidoColors.NavySoft)
        }
        AnimatedVisibility(open, enter = expandVertically(tween(200)) + fadeIn(tween(200)), exit = shrinkVertically(tween(160)) + fadeOut(tween(120))) {
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft, modifier = Modifier.padding(top = 8.dp, start = 50.dp))
        }
    }
}

private fun Modifier.heightIn48(): Modifier = this.then(Modifier.height(52.dp))

@Composable
private fun WeeklyCard(w: WeeklySummary, demo: Boolean) {
    val reduce = LocalReduceMotion.current
    var played by rememberSaveable { mutableStateOf(false) }
    val progress by animateFloatAsState(if (played || reduce) 1f else 0f, tween(if (reduce) 0 else 800), label = "weeklyIn")
    LaunchedEffect(Unit) { played = true }
    val rate = if (w.total == 0) 0f else w.dispensed.toFloat() / w.total

    AidoCard {
        SectionHeading("Weekly summary") { if (demo) Text("Demo data", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft) }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(140.dp)) {
                    val stroke = 14.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(AidoColors.Royal.copy(alpha = 0.12f), 0f, 360f, false, topLeft = androidx.compose.ui.geometry.Offset(inset, inset), size = arcSize, style = Stroke(stroke))
                    drawArc(AidoColors.Royal, -90f, 360f * rate * progress, false, topLeft = androidx.compose.ui.geometry.Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${w.dispensed} / ${w.total}", style = MaterialTheme.typography.titleLarge)
                    Text("Dispensed", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Legend(AidoColors.LegendDispensed, w.dispensed, "Dispensed")
                Legend(AidoColors.LegendMissed, w.missed, "Missed")
                Legend(AidoColors.LegendUncollected, w.uncollected, "Uncollected")
                Legend(AidoColors.LegendIncomplete, w.incomplete, "Incomplete")
            }
        }
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Info, null, tint = AidoColors.NavySoft, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text("Dispensing does not confirm intake.", style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            w.perDayRate.forEachIndexed { i, r ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.width(30.dp).height((56.dp * r.coerceIn(0.1f, 1f)) * progress)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (r >= 0.85f) AidoColors.Royal else AidoColors.RoyalLight.copy(alpha = 0.4f))
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(names.getOrElse(i) { "" }, style = MaterialTheme.typography.labelSmall, color = AidoColors.NavySoft)
                }
            }
        }
    }
}

@Composable
private fun Legend(color: Color, count: Int, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text("$count", Modifier.width(28.dp), style = MaterialTheme.typography.titleSmall)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft)
    }
}
