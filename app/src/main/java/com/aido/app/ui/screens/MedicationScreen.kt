package com.aido.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aido.app.AppViewModel
import com.aido.app.R
import com.aido.app.data.ScheduleStatus
import com.aido.app.data.ScheduledDose
import com.aido.app.data.dosesOn
import com.aido.app.ui.Fmt
import com.aido.app.ui.components.*
import com.aido.app.ui.theme.AidoColors
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
fun MedicationScreen(vm: AppViewModel, onAddSchedule: () -> Unit) {
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }
    var selectedEpoch by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selectedEpoch)
    val doses = remember(schedules, selected) {
        val nowForFilter = LocalDateTime.now()
        schedules.flatMap { it.dosesOn(selected) }
            .filter { it.status == ScheduleStatus.Pending || !it.dateTime.isBefore(nowForFilter.minusMinutes(10)) } // Hide active doses passed 10+ mins ago
            .sortedBy { it.dateTime }
    }
    val now = LocalDateTime.now()
    val nextDose: ScheduledDose? = if (selected == today)
        doses.firstOrNull { it.status == ScheduleStatus.Active && !it.dateTime.isBefore(now) } else doses.firstOrNull { it.status == ScheduleStatus.Active }
    // The clock pulses only when a confirmed dose is genuinely due within the next 15 minutes.
    val reminderActive = selected == today && nextDose != null && nextDose.dateTime.isBefore(now.plusMinutes(15))

    TabScreen {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Medication", Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
        }

        // week strip: two days before and after today (real calendar)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (-2L..2L).map { today.plusDays(it) }.forEach { d ->
                val isSel = d == selected
                Column(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .semantics { this.selected = isSel }
                        .clickable(role = Role.Tab) { selectedEpoch = d.toEpochDay() }
                        .heightIn(min = 72.dp).width(58.dp).padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(Fmt.weekdayShort(d), style = MaterialTheme.typography.bodyMedium, color = if (isSel) AidoColors.Navy else AidoColors.NavySoft)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.size(46.dp).clip(CircleShape)
                            .background(if (isSel) AidoColors.Royal else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(d.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge, color = if (isSel) Color.White else AidoColors.Navy)
                    }
                }
            }
        }

        AidoCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
            Box(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        if (selected == today) "Today\u2019s schedule" else Fmt.weekdayLong(selected),
                        style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 18.dp, bottom = 22.dp).fillMaxWidth(0.62f),
                    )
                    val shape = RoundedCornerShape(20.dp)
                    Row(
                        Modifier.fillMaxWidth().clip(shape)
                            .background(Brush.linearGradient(listOf(AidoColors.RoyalLight, AidoColors.RoyalDeep)))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(if (selected == today) "Next dose" else "First dose", color = Color.White.copy(0.92f), style = MaterialTheme.typography.titleSmall)
                            if (nextDose != null) {
                                Text(Fmt.time(nextDose.dateTime), color = Color.White, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp))
                                Text(
                                    "${nextDose.medicine} \u00B7 ${Fmt.tablets(nextDose.tablets)} \u00B7 Box ${nextDose.hopper.label}",
                                    color = Color.White, style = MaterialTheme.typography.bodyMedium,
                                )
                            } else {
                                Text("No confirmed dose", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
                AnimatedClock(
                    face = ClockFace.Medication, size = 104.dp, reminderActive = reminderActive,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-12).dp, y = (-6).dp),
                )
            }
        }

        if (doses.isEmpty()) {
            AidoCard { Text("No doses scheduled for this day.", style = MaterialTheme.typography.bodyLarge, color = AidoColors.NavySoft) }
        } else {
            Timeline(doses)
        }

        AidoButton("Add schedule", onAddSchedule, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Timeline(doses: List<ScheduledDose>) {
    Column(
        Modifier.fillMaxWidth().timelineRail(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        doses.forEach { d ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                val dot = when (d.status) {
                    ScheduleStatus.Active -> AidoColors.Royal
                    ScheduleStatus.Pending -> Color(0xFFFFA000)
                    ScheduleStatus.Incomplete -> AidoColors.Danger
                }
                Box(Modifier.padding(top = 26.dp).size(12.dp).clip(CircleShape).background(dot))
                Spacer(Modifier.width(10.dp))
                AidoCard(Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Fmt.time(d.dateTime), style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(78.dp))
                        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(AidoColors.InfoBg), contentAlignment = Alignment.Center) {
                            Icon3D(R.drawable.ic3d_capsule, 40.dp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.medicine, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            Text("${Fmt.tablets(d.tablets)} \u00B7 Box ${d.hopper.label}", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                        }
                        StatusBadge(
                            d.status.name,
                            when (d.status) {
                                ScheduleStatus.Active -> BadgeTone.Success
                                ScheduleStatus.Pending -> BadgeTone.Warning
                                ScheduleStatus.Incomplete -> BadgeTone.Danger
                            },
                        )
                    }
                    when (d.status) {
                        ScheduleStatus.Pending -> NoteStrip("Waiting for device confirmation.", AidoColors.WarnBg, AidoColors.Warn, Icons.Rounded.Schedule)
                        ScheduleStatus.Incomplete -> NoteStrip("The device could not save this schedule. Edit and save it again.", AidoColors.DangerBg, AidoColors.Danger, Icons.Rounded.ErrorOutline)
                        ScheduleStatus.Active -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteStrip(text: String, bg: Color, fg: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(bg).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = AidoColors.Navy)
    }
}

/** Vertical timeline rail behind the dots. */
private fun Modifier.timelineRail(): Modifier = this.drawBehind {
    val x = 6.dp.toPx()
    drawLine(
        color = AidoColors.Border, start = Offset(x, 30.dp.toPx()), end = Offset(x, size.height - 30.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
    )
}
