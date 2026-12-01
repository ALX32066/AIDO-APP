package com.aido.app.data

import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Next dose among schedules the device has CONFIRMED (Active). Pending schedules are not on the device yet,
 * so they never count as the upcoming dose.
 */
fun nextConfirmedDose(
    schedules: List<MedicationSchedule>,
    now: LocalDateTime,
    zone: ZoneId = ZoneId.systemDefault(),
    lookAheadDays: Int = 14,
): ScheduledDose? {
    val active = schedules.filter { it.status == ScheduleStatus.Active }
    for (offset in 0..lookAheadDays) {
        val date = now.toLocalDate().plusDays(offset.toLong())
        val next = active.flatMap { it.dosesOn(date, zone) }
            .filter { !it.dateTime.isBefore(now) }
            .minByOrNull { it.dateTime }
        if (next != null) return next
    }
    return null
}
