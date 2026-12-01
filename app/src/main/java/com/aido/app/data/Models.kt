package com.aido.app.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

enum class Hopper(val label: String) { A("A"), B("B"), C("C") }

enum class ScheduleMode { Routine, Interval }

/** Pending = saved in the cloud, not yet acknowledged by the device. Active only after device confirmation. */
enum class ScheduleStatus { Pending, Active, Incomplete }

enum class DayPeriod(val label: String) {
    Morning("Morning"), Afternoon("Afternoon"), Evening("Evening")
}

enum class MealRelation(val label: String) {
    Before("Before meal"), After("After meal"), With("With meal")
}

data class RoutineSlot(
    val period: DayPeriod,
    val enabled: Boolean,
    val time: LocalTime,
    val meal: MealRelation,
)

data class ScheduleDraft(
    val hopper: Hopper,
    val medicineName: String,
    val tabletsPerDose: Int,
    val mode: ScheduleMode,
    val routineDurationDays: Int,
    val routineSlots: List<RoutineSlot>,
    val intervalDurationDays: Int,
    val intervalStart: LocalDateTime,
    val intervalHours: Int,
    val startDate: LocalDate,
) {
    val durationDays: Int get() = if (mode == ScheduleMode.Routine) routineDurationDays else intervalDurationDays
}

data class MedicationSchedule(
    val id: String,
    val version: Int,
    val status: ScheduleStatus,
    val draft: ScheduleDraft,
)

data class ScheduledDose(
    val scheduleId: String,
    val dateTime: LocalDateTime,
    val medicine: String,
    val tablets: Int,
    val hopper: Hopper,
    val status: ScheduleStatus,
)

/** All doses of this schedule that fall on [date] (device-local time). */
fun MedicationSchedule.dosesOn(date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): List<ScheduledDose> {
    val d = draft
    val times: List<LocalDateTime> = when (d.mode) {
        ScheduleMode.Routine -> {
            val last = d.startDate.plusDays(d.routineDurationDays.toLong())
            if (date.isBefore(d.startDate) || !date.isBefore(last)) emptyList()
            else d.routineSlots.filter { it.enabled }.map { date.atTime(it.time) }
        }
        ScheduleMode.Interval ->
            ReminderPreview.intervalDoses(d.intervalStart, d.intervalHours, d.intervalDurationDays, zone)
                .filter { it.toLocalDate() == date }
    }
    return times.map { ScheduledDose(id, it, d.medicineName, d.tabletsPerDose, d.hopper, status) }
}

/** Unknown values are null and must be shown as unavailable, never as zero. */
data class DeviceState(
    val online: Boolean,
    val batteryPercent: Int?,
    val roomTempC: Double?,
    val supplyLevel: Map<Hopper, Int?>,
)

data class TrendPoint(val time: LocalDateTime, val value: Int)

data class VitalReading(val time: LocalDateTime, val heartBpm: Int?, val spo2: Int?)

data class VitalsState(
    val heartTrend: List<TrendPoint>,
    val spo2Trend: List<TrendPoint>,
    val recent: List<VitalReading>,
) {
    val latestHeart: VitalReading? get() = recent.firstOrNull { it.heartBpm != null }
    val latestSpo2: VitalReading? get() = recent.firstOrNull { it.spo2 != null }
}

/** Dispensed != swallowed. These four meanings must stay distinct. */
enum class MedicineLogKind { Dispensed, Uncollected, Missed, Incomplete }

data class MedicineLogEntry(
    val id: String,
    val dateTime: LocalDateTime,
    val medicine: String,
    val hopper: Hopper,
    val kind: MedicineLogKind,
)

enum class DeviceLogKind { Online, Offline, ScheduleReceived, TemperatureError }

data class DeviceLogEntry(
    val id: String,
    val dateTime: LocalDateTime,
    val kind: DeviceLogKind,
    val detail: String,
)

data class WeeklySummary(
    val dispensed: Int,
    val missed: Int,
    val uncollected: Int,
    val incomplete: Int,
    /** Monday..Sunday, 0f..1f. */
    val perDayRate: List<Float>,
) {
    val total: Int get() = dispensed + missed + uncollected + incomplete
}

sealed interface SaveResult {
    data class Pending(val scheduleId: String, val version: Int) : SaveResult
    data class Error(val message: String) : SaveResult
}

data class ActionResult(val sent: Boolean, val message: String)

/** Lightweight JSON model sent to ESP32 microcontrollers over MQTT */
data class HardwareDosePayload(
    val hopper: String,
    val hour: Int,
    val minute: Int,
    val pills: Int,
)

/**
 * Mapper function: Extracts all active reminder slots across Box A, B, and C schedules,
 * converts times into 24-hour Ints (hour: 0-23, minute: 0-59), and produces
 * the lightweight hardware payload list for ESP32.
 */
fun mapToHardwarePayloads(drafts: List<ScheduleDraft>): List<HardwareDosePayload> {
    val payloads = mutableListOf<HardwareDosePayload>()
    for (d in drafts) {
        when (d.mode) {
            ScheduleMode.Routine -> {
                d.routineSlots.filter { it.enabled }.forEach { slot ->
                    payloads.add(
                        HardwareDosePayload(
                            hopper = d.hopper.label,
                            hour = slot.time.hour,
                            minute = slot.time.minute,
                            pills = d.tabletsPerDose,
                        )
                    )
                }
            }
            ScheduleMode.Interval -> {
                payloads.add(
                    HardwareDosePayload(
                        hopper = d.hopper.label,
                        hour = d.intervalStart.hour,
                        minute = d.intervalStart.minute,
                        pills = d.tabletsPerDose,
                    )
                )
            }
        }
    }
    return payloads
}
