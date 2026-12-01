package com.aido.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aido.app.AddScheduleViewModel
import com.aido.app.AppViewModel
import com.aido.app.R
import com.aido.app.SaveUiState
import com.aido.app.ScheduleLimits
import com.aido.app.data.DayPeriod
import com.aido.app.data.Hopper
import com.aido.app.data.MealRelation
import com.aido.app.data.ReminderPreview
import com.aido.app.data.RoutineSlot
import com.aido.app.data.ScheduleMode
import com.aido.app.ui.Fmt
import com.aido.app.ui.components.*
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.LocalReduceMotion
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.delay

@Composable
fun AddScheduleScreen(appVm: AppViewModel, vm: AddScheduleViewModel, onBack: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val device by appVm.device.collectAsStateWithLifecycle()
    val reduce = LocalReduceMotion.current
    val offline = !device.online

    // After a Pending save, show the Pending state briefly, then return. Never claims Active.
    LaunchedEffect(s.save) {
        if (s.save is SaveUiState.Pending) { delay(1400); onBack() }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // header
            Box(Modifier.fillMaxWidth().heightIn(min = 104.dp)) {
                Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = AidoColors.Navy)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Add schedule", style = MaterialTheme.typography.headlineMedium)
                }
                AnimatedClock(
                    ClockFace.Alarm, 100.dp,
                    Modifier.align(Alignment.TopEnd),
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(0.72f)) {
                    FieldLabel("Medicine box")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Hopper.entries.forEach { h ->
                            HopperChip(h.label, h == s.currentHopper, Modifier.weight(1f)) { vm.setHopper(h) }
                        }
                    }
                }
                if (appVm.isDemo) Text("Demo preview", Modifier.weight(0.28f).padding(start = 8.dp), style = MaterialTheme.typography.labelMedium, color = AidoColors.NavySoft)
            }

            AnimatedContent(
                targetState = s.currentHopper,
                transitionSpec = {
                    if (reduce) ContentTransform(EnterTransition.None, ExitTransition.None)
                    else fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                },
                label = "hopperContent",
            ) { hopper ->
                val cfg = s.configs[hopper]!!
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column {
                        FieldLabel("Medicine name")
                        AidoTextField(
                            cfg.medicineName, vm::setName, placeholder = "e.g. Medicine ${hopper.label}",
                            onClear = vm::clearName, errorText = s.validationError?.takeIf { it.contains("name") },
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FieldLabel("Tablets per dose", Modifier.weight(1f))
                        Stepper(
                            "${cfg.tablets}", "tablets per dose", { vm.stepTablets(-1) }, { vm.stepTablets(1) },
                            cfg.tablets > ScheduleLimits.MinTablets, cfg.tablets < ScheduleLimits.MaxTablets,
                        )
                    }

                    SegmentedSelector(listOf("Routine", "Interval"), if (cfg.mode == ScheduleMode.Routine) 0 else 1, {
                        vm.setMode(if (it == 0) ScheduleMode.Routine else ScheduleMode.Interval)
                    })

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FieldLabel("Duration", Modifier.weight(1f))
                        Stepper(
                            Fmt.days(cfg.durationDays), "duration", { vm.stepDuration(-1) }, { vm.stepDuration(1) },
                            cfg.durationDays > ScheduleLimits.MinDays, cfg.durationDays < ScheduleLimits.MaxDays, valueMinWidth = 84.dp,
                        )
                    }

                    AnimatedContent(
                        targetState = cfg.mode,
                        transitionSpec = {
                            if (reduce) ContentTransform(EnterTransition.None, ExitTransition.None)
                            else (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 24 }) togetherWith fadeOut(tween(120))
                        },
                        label = "scheduleMode",
                    ) { mode ->
                        if (mode == ScheduleMode.Routine) RoutineSection(cfg.slots, cfg.routineDays, vm)
                        else IntervalSection(cfg.intervalStart, cfg.intervalHours, cfg.intervalDays, vm)
                    }
                }
            }

            // info + offline strips
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AidoColors.Field).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Info, null, tint = AidoColors.Royal)
                Spacer(Modifier.width(10.dp))
                Text("Active after device confirmation", style = MaterialTheme.typography.bodyMedium)
            }
            if (offline) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AidoColors.WarnBg).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFFFB020)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PriorityHigh, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Device offline", style = MaterialTheme.typography.titleSmall, color = AidoColors.Warn)
                        Text("Schedule will remain pending until confirmed.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // sticky save area (replaces the main bottom navigation on this focused form)
        Surface(color = Color.White.copy(alpha = 0.96f), shadowElevation = 12.dp) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
                val err = s.validationError ?: (s.save as? SaveUiState.Error)?.message
                if (err != null) {
                    Text(err, color = AidoColors.Danger, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
                }
                AidoButton(
                    text = if (offline) "Save all 3 as pending" else "Save all 3 schedules",
                    onClick = vm::saveAll,
                    icon = if (offline) Icons.Rounded.CloudUpload else Icons.Rounded.EventAvailable,
                    state = when (s.save) {
                        SaveUiState.Idle -> ButtonUiState.Idle
                        SaveUiState.Saving -> ButtonUiState.Saving
                        is SaveUiState.Pending -> ButtonUiState.Pending
                        is SaveUiState.Error -> ButtonUiState.Error
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.padding(bottom = 6.dp), style = MaterialTheme.typography.titleSmall)
}

@Composable
private fun HopperChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.heightIn(min = 52.dp).clip(shape)
            .then(
                if (selected) Modifier.background(Brush.verticalGradient(listOf(AidoColors.RoyalLight, AidoColors.Royal)))
                else Modifier.background(Color.White).border(1.dp, AidoColors.Border, shape)
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) Color.White else AidoColors.Navy, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun PickerChip(text: String, icon: ImageVector, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier.heightIn(min = 48.dp).clip(shape).background(Color.White).border(1.dp, AidoColors.Border, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val alpha = if (enabled) 1f else 0.4f
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = AidoColors.Navy.copy(alpha = alpha), maxLines = 1)
        Icon(icon, null, tint = AidoColors.NavySoft.copy(alpha = alpha), modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoutineSection(slots: List<RoutineSlot>, days: Int, vm: AddScheduleViewModel) {
    var timeFor by remember { mutableStateOf<DayPeriod?>(null) }
    AidoCard {
        Text("Daily reminders", style = MaterialTheme.typography.titleMedium)
        slots.forEachIndexed { i, slot ->
            if (i > 0) Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(1.dp).background(AidoColors.Border))
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(if (slot.period == DayPeriod.Evening) AidoColors.InfoBg else Color(0xFFFFF3DC)), contentAlignment = Alignment.Center) {
                        Icon3D(if (slot.period == DayPeriod.Evening) R.drawable.ic3d_moon else R.drawable.ic3d_sun, 30.dp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(slot.period.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.widthIn96())
                    AidoSwitch(slot.enabled, { vm.toggleSlot(slot.period, it) }, "${slot.period.label} reminder")
                }
                PickerChip(Fmt.time(slot.time), Icons.Rounded.Schedule, enabled = slot.enabled) { timeFor = slot.period }
                MealDropdown(slot.meal, slot.enabled) { vm.setSlotMeal(slot.period, it) }
            }
        }
        val count = ReminderPreview.routineRemindersPerDay(slots)
        Row(
            Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AidoColors.InfoBg).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.CalendarMonth, null, tint = AidoColors.Royal)
            Spacer(Modifier.width(10.dp))
            Text(
                if (count == 0) "No reminders turned on" else "${if (count == 1) "1 reminder" else "$count reminders"} per day \u00B7 ${Fmt.days(days)}",
                style = MaterialTheme.typography.bodyLarge,
                color = if (count == 0) AidoColors.Danger else AidoColors.Navy,
            )
        }
    }
    timeFor?.let { p ->
        AidoTimePickerDialog(slots.first { it.period == p }.time, { vm.setSlotTime(p, it); timeFor = null }, { timeFor = null })
    }
}

private fun Modifier.widthIn96(): Modifier = this.then(Modifier.width(92.dp))

@Composable
private fun MealDropdown(meal: MealRelation, enabled: Boolean, onSelect: (MealRelation) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        PickerChip(meal.label, Icons.Rounded.KeyboardArrowDown, enabled) { open = true }
        DropdownMenu(open, { open = false }) {
            MealRelation.entries.forEach { m ->
                DropdownMenuItem(
                    text = { Text(m.label) },
                    leadingIcon = { Icon(Icons.Rounded.Restaurant, null, tint = AidoColors.Royal) },
                    onClick = { onSelect(m); open = false },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IntervalSection(start: LocalDateTime, hours: Int, days: Int, vm: AddScheduleViewModel) {
    var step by remember { mutableIntStateOf(0) } // 0 none, 1 date, 2 time
    var pickedDate by remember { mutableStateOf(start.toLocalDate()) }
    var repeatOpen by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AidoCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CalendarMonth, null, tint = AidoColors.NavySoft)
                Spacer(Modifier.width(10.dp))
                Text("First dose", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                PickerChip(Fmt.dayMonthTime(start), Icons.Rounded.Schedule) { pickedDate = start.toLocalDate(); step = 1 }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Repeat, null, tint = AidoColors.NavySoft)
                Spacer(Modifier.width(10.dp))
                Text("Repeat every", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                Box {
                    PickerChip("$hours hours", Icons.Rounded.KeyboardArrowDown) { repeatOpen = true }
                    DropdownMenu(repeatOpen, { repeatOpen = false }) {
                        ScheduleLimits.IntervalHoursOptions.forEach { h ->
                            DropdownMenuItem(text = { Text("$h hours") }, onClick = { vm.setIntervalHours(h); repeatOpen = false })
                        }
                    }
                }
            }
        }

        // Preview is computed from the real start time, interval and duration.
        val doses = remember(start, hours, days) { ReminderPreview.intervalDoses(start, hours, days) }
        AidoCard {
            Text("Reminder preview", style = MaterialTheme.typography.titleMedium)
            doses.take(3).forEachIndexed { i, d ->
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(AidoColors.Field), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(Fmt.dayMonthTime(d), style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (doses.size > 3) {
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(AidoColors.Field), contentAlignment = Alignment.Center) {
                        Text("\u00B7\u00B7\u00B7", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("+ ${doses.size - 3} more", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }

    if (step == 1) {
        val state = rememberDatePickerState(initialSelectedDateMillis = pickedDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { step = 0 },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { pickedDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    step = 2
                }) { Text("Next") }
            },
            dismissButton = { TextButton(onClick = { step = 0 }) { Text("Cancel") } },
        ) { DatePicker(state) }
    }
    if (step == 2) {
        AidoTimePickerDialog(start.toLocalTime(), { t -> vm.setIntervalStart(pickedDate.atTime(t)); step = 0 }, { step = 0 })
    }
}
