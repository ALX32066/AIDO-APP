package com.aido.app.data

import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DemoAidoRepository(
    private val clock: Clock = Clock.systemDefaultZone(),
    private val saveDelayMs: Long = 900,
) : AidoRepository {

    override val isDemo = true

    private val today: LocalDate = LocalDate.now(clock)

    private fun routine(
        id: String, hopper: Hopper, name: String, period: DayPeriod, time: LocalTime, status: ScheduleStatus,
    ): MedicationSchedule {
        val slots = DayPeriod.entries.map {
            RoutineSlot(it, enabled = it == period, time = if (it == period) time else defaultTime(it), meal = MealRelation.After)
        }
        return MedicationSchedule(
            id = id, version = 1, status = status,
            draft = ScheduleDraft(
                hopper = hopper, medicineName = name, tabletsPerDose = 1, mode = ScheduleMode.Routine,
                routineDurationDays = 5, routineSlots = slots,
                intervalDurationDays = 2, intervalStart = today.atTime(8, 0), intervalHours = 8,
                startDate = today,
            ),
        )
    }

    private fun defaultTime(p: DayPeriod) = when (p) {
        DayPeriod.Morning -> LocalTime.of(8, 0)
        DayPeriod.Afternoon -> LocalTime.of(13, 0)
        DayPeriod.Evening -> LocalTime.of(20, 0)
    }

    private val _schedules = MutableStateFlow(
        listOf(
            routine("demo-a", Hopper.A, "Medicine A", DayPeriod.Morning, LocalTime.of(8, 0), ScheduleStatus.Active),
            routine("demo-b", Hopper.B, "Medicine B", DayPeriod.Afternoon, LocalTime.of(13, 0), ScheduleStatus.Active),
            routine("demo-c", Hopper.C, "Medicine C", DayPeriod.Evening, LocalTime.of(20, 0), ScheduleStatus.Pending),
        )
    )
    override val schedules: StateFlow<List<MedicationSchedule>> = _schedules.asStateFlow()

    private val _device = MutableStateFlow(
        DeviceState(online = false, batteryPercent = 88, roomTempC = 22.5, supplyLevel = mapOf(Hopper.A to 90, Hopper.B to 55, Hopper.C to 18))
    )
    override val device: StateFlow<DeviceState> = _device.asStateFlow()

    override val vitals: StateFlow<VitalsState?> = MutableStateFlow<VitalsState?>(
        VitalsState(
            heartTrend = listOf(60, 72, 70, 76, 88, 90, 85).mapIndexed { i, v ->
                TrendPoint(today.minusDays((6 - i).toLong()).atTime(9, 30), v)
            },
            spo2Trend = listOf(96, 97, 97, 98, 97, 98, 98).mapIndexed { i, v ->
                TrendPoint(today.minusDays((6 - i).toLong()).atTime(9, 30), v)
            },
            recent = listOf(
                VitalReading(today.atTime(9, 30), 72, 98),
                VitalReading(today.atTime(8, 30), 70, 97),
            ),
        )
    ).asStateFlow()

    private val _medicineLog = MutableStateFlow(
        listOf(
            MedicineLogEntry("l1", today.atTime(8, 0), "Medicine A", Hopper.A, MedicineLogKind.Dispensed),
            MedicineLogEntry("l2", today.atTime(13, 0), "Medicine B", Hopper.B, MedicineLogKind.Uncollected),
            MedicineLogEntry("l3", today.atTime(20, 0), "Medicine C", Hopper.C, MedicineLogKind.Incomplete),
        )
    )
    override val medicineLog: StateFlow<List<MedicineLogEntry>> = _medicineLog.asStateFlow()

    override val deviceLog: StateFlow<List<DeviceLogEntry>> = MutableStateFlow(
        listOf(
            DeviceLogEntry("d1", today.atTime(9, 41), DeviceLogKind.Offline, "Device went offline. Saved schedules keep running."),
            DeviceLogEntry("d2", today.atTime(7, 55), DeviceLogKind.ScheduleReceived, "Device saved the latest schedule."),
            DeviceLogEntry("d3", today.atTime(7, 0), DeviceLogKind.Online, "Device came online."),
        )
    ).asStateFlow()

    private val _weekly = MutableStateFlow<WeeklySummary?>(
        WeeklySummary(24, 1, 1, 2, listOf(1f, 0.6f, 0.9f, 1f, 0.95f, 0.65f, 0.85f))
    )
    override val weekly: StateFlow<WeeklySummary?> = _weekly.asStateFlow()

    private var counter = 0

    override suspend fun saveSchedule(draft: ScheduleDraft): SaveResult {
        delay(saveDelayMs)
        counter += 1
        val id = "demo-new-$counter"
        _schedules.update { it + MedicationSchedule(id, version = 1, status = ScheduleStatus.Pending, draft = draft) }
        return SaveResult.Pending(id, 1)
    }

    override suspend fun saveSchedules(drafts: List<ScheduleDraft>): List<SaveResult> {
        delay(saveDelayMs)
        val results = mutableListOf<SaveResult>()
        // Replace all existing schedules with the new ones, so old tiles disappear.
        _schedules.update { _ ->
            val updated = mutableListOf<MedicationSchedule>()
            for (draft in drafts) {
                counter += 1
                val id = "demo-new-$counter"
                updated.add(MedicationSchedule(id, version = 1, status = ScheduleStatus.Pending, draft = draft))
                results.add(SaveResult.Pending(id, 1))
            }
            updated
        }
        return results
    }

    override suspend fun sendEmergency(isTest: Boolean): ActionResult {
        delay(400)
        return ActionResult(
            sent = false,
            message = if (isTest) "Demo mode: no test alert was sent." else "Demo mode: no real alert was sent.",
        )
    }

    override fun updateMedicineNameForHopper(hopper: Hopper, newName: String) {
        _schedules.update { list ->
            list.map { sched ->
                if (sched.draft.hopper == hopper) {
                    sched.copy(draft = sched.draft.copy(medicineName = newName))
                } else sched
            }
        }
    }

    override fun setDeviceOnline(online: Boolean) {
        _device.update { it.copy(online = online) }
    }

    override fun setRoomTemperature(tempC: Double) {
        _device.update { it.copy(roomTempC = tempC) }
    }

    override fun updateDeviceTelemetry(online: Boolean, batteryPercent: Int?, roomTempC: Double?) {
        _device.update { cur ->
            cur.copy(
                online = online,
                batteryPercent = batteryPercent ?: cur.batteryPercent,
                roomTempC = roomTempC ?: cur.roomTempC
            )
        }
    }

    override fun markSchedulesActive() {
        _schedules.update { list ->
            list.map { sched ->
                if (sched.status == ScheduleStatus.Pending) sched.copy(status = ScheduleStatus.Active)
                else sched
            }
        }
    }

    override fun onMedicineDispensed(hopperLabel: String) {
        val h = Hopper.entries.firstOrNull { it.label.equals(hopperLabel, ignoreCase = true) } ?: Hopper.A
        _device.update { cur ->
            val curLevel = cur.supplyLevel[h] ?: 50
            val newLevel = (curLevel - 5).coerceAtLeast(0)
            cur.copy(supplyLevel = cur.supplyLevel + (h to newLevel))
        }
        val medName = _schedules.value.firstOrNull { it.draft.hopper == h }?.draft?.medicineName ?: "Medicine ${h.label}"
        val newLog = MedicineLogEntry(
            id = "log-${System.currentTimeMillis()}",
            dateTime = LocalDateTime.now(),
            medicine = medName,
            hopper = h,
            kind = MedicineLogKind.Dispensed
        )
        _medicineLog.update { listOf(newLog) + it }
        _weekly.update { w -> if (w != null) w.copy(dispensed = w.dispensed + 1) else w }
    }

    override fun onMedicineIncomplete(hopperLabel: String) {
        val h = Hopper.entries.firstOrNull { it.label.equals(hopperLabel, ignoreCase = true) } ?: Hopper.A
        val medName = _schedules.value.firstOrNull { it.draft.hopper == h }?.draft?.medicineName ?: "Medicine ${h.label}"
        val newLog = MedicineLogEntry(
            id = "log-${System.currentTimeMillis()}",
            dateTime = LocalDateTime.now(),
            medicine = medName,
            hopper = h,
            kind = MedicineLogKind.Incomplete
        )
        _medicineLog.update { listOf(newLog) + it }
        _weekly.update { w -> if (w != null) w.copy(incomplete = w.incomplete + 1) else w }
    }

    override fun onMedicineUncollected(hopperLabel: String) {
        _medicineLog.update { logs ->
            val latestDispensed = logs.firstOrNull { it.kind == MedicineLogKind.Dispensed }
            if (latestDispensed != null) {
                logs.map {
                    if (it.id == latestDispensed.id) it.copy(kind = MedicineLogKind.Uncollected) else it
                }
            } else logs
        }
        _weekly.update { w -> if (w != null) w.copy(uncollected = w.uncollected + 1, dispensed = (w.dispensed - 1).coerceAtLeast(0)) else w }
    }
}
