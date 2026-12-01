package com.aido.app.data

import java.time.LocalDateTime
import java.time.ZoneId

object ReminderPreview {
    /**
     * Dose times for interval mode: [start], then every [intervalHours], while strictly before
     * start + [durationDays]. Calculated in [zone] so local clock rules (DST) are respected.
     */
    fun intervalDoses(
        start: LocalDateTime,
        intervalHours: Int,
        durationDays: Int,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<LocalDateTime> {
        if (intervalHours <= 0 || durationDays <= 0) return emptyList()
        val out = ArrayList<LocalDateTime>()
        var t = start.atZone(zone)
        val end = t.plusDays(durationDays.toLong())
        while (t.isBefore(end)) {
            out += t.toLocalDateTime()
            t = t.plusHours(intervalHours.toLong())
        }
        return out
    }

    fun routineRemindersPerDay(slots: List<RoutineSlot>): Int = slots.count { it.enabled }
}
