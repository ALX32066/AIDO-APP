package com.aido.app.data

import kotlinx.coroutines.flow.StateFlow

/**
 * The only thing the UI knows about data. Swap [DemoAidoRepository] for a Firebase-backed
 * implementation without touching any screen.
 */
interface AidoRepository {
    /** True when every value comes from sample data. The UI labels it as demo. */
    val isDemo: Boolean
    val schedules: StateFlow<List<MedicationSchedule>>
    val device: StateFlow<DeviceState>
    /** null = nothing reported yet (unavailable). */
    val vitals: StateFlow<VitalsState?>
    val medicineLog: StateFlow<List<MedicineLogEntry>>
    val deviceLog: StateFlow<List<DeviceLogEntry>>
    val weekly: StateFlow<WeeklySummary?>

    /** Saves the schedule as Pending. It becomes Active only when the device acknowledges that version. */
    suspend fun saveSchedule(draft: ScheduleDraft): SaveResult

    /** Saves multiple schedules at once (e.g. for all 3 boxes). */
    suspend fun saveSchedules(drafts: List<ScheduleDraft>): List<SaveResult>

    suspend fun sendEmergency(isTest: Boolean): ActionResult

    fun updateMedicineNameForHopper(hopper: Hopper, newName: String)

    fun setDeviceOnline(online: Boolean)
    fun setRoomTemperature(tempC: Double)
    fun updateDeviceTelemetry(online: Boolean, batteryPercent: Int?, roomTempC: Double?)
    fun markSchedulesActive()
    fun onMedicineDispensed(hopperLabel: String)
    fun onMedicineIncomplete(hopperLabel: String)
    fun onMedicineUncollected(hopperLabel: String)
}
