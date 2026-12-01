package com.aido.app

import com.aido.app.data.ReminderPreview
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderPreviewTest {
    private val zone = ZoneId.of("Asia/Colombo")

    @Test
    fun everyEightHoursForTwoDaysGivesSixDosesFromTheSelectedStart() {
        val start = LocalDateTime.of(2026, 10, 10, 8, 0)
        val doses = ReminderPreview.intervalDoses(start, 8, 2, zone)
        assertEquals(6, doses.size)
        assertEquals(start, doses[0])
        assertEquals(LocalDateTime.of(2026, 10, 10, 16, 0), doses[1])
        assertEquals(LocalDateTime.of(2026, 10, 11, 0, 0), doses[2])
        assertEquals(LocalDateTime.of(2026, 10, 12, 0, 0), doses[5])
    }

    @Test
    fun previewFollowsTheChosenStartNotAnExample() {
        val doses = ReminderPreview.intervalDoses(LocalDateTime.of(2027, 1, 3, 21, 30), 12, 1, zone)
        assertEquals(listOf(LocalDateTime.of(2027, 1, 3, 21, 30), LocalDateTime.of(2027, 1, 4, 9, 30)), doses)
    }

    @Test
    fun invalidInputGivesNoDoses() {
        assertEquals(0, ReminderPreview.intervalDoses(LocalDateTime.now(), 0, 2, zone).size)
        assertEquals(0, ReminderPreview.intervalDoses(LocalDateTime.now(), 8, 0, zone).size)
    }
}
