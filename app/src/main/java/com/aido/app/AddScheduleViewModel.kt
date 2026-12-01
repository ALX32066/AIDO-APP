package com.aido.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aido.app.data.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object ScheduleLimits {
    const val MinTablets = 1
    const val MaxTablets = 4
    const val MinDays = 1
    const val MaxDays = 30
    val IntervalHoursOptions = listOf(4, 6, 8, 12, 24)
}

sealed interface SaveUiState {
    data object Idle : SaveUiState
    data object Saving : SaveUiState
    /** Saved to the cloud. NOT active: waiting for the device to confirm. */
    data class Pending(val version: Int) : SaveUiState
    data class Error(val message: String) : SaveUiState
}

data class BoxConfig(
    val hopper: Hopper,
    val medicineName: String,
    val nameEdited: Boolean = false,
    val tablets: Int = 1,
    val mode: ScheduleMode = ScheduleMode.Routine,
    val routineDays: Int = 5,
    val intervalDays: Int = 2,
    val slots: List<RoutineSlot> = listOf(
        RoutineSlot(DayPeriod.Morning, true, LocalTime.of(8, 0), MealRelation.After),
        RoutineSlot(DayPeriod.Afternoon, false, LocalTime.of(13, 0), MealRelation.After),
        RoutineSlot(DayPeriod.Evening, true, LocalTime.of(20, 0), MealRelation.After),
    ),
    val intervalStart: LocalDateTime = LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0),
    val intervalHours: Int = 8,
) {
    val durationDays: Int get() = if (mode == ScheduleMode.Routine) routineDays else intervalDays
}

data class AddScheduleUiState(
    val currentHopper: Hopper = Hopper.A,
    val configs: Map<Hopper, BoxConfig> = mapOf(
        Hopper.A to BoxConfig(Hopper.A, runCatching { ServiceLocator.prefs.hopperMedicines.value[Hopper.A] }.getOrNull() ?: "Medicine A"),
        Hopper.B to BoxConfig(Hopper.B, runCatching { ServiceLocator.prefs.hopperMedicines.value[Hopper.B] }.getOrNull() ?: "Medicine B"),
        Hopper.C to BoxConfig(Hopper.C, runCatching { ServiceLocator.prefs.hopperMedicines.value[Hopper.C] }.getOrNull() ?: "Medicine C"),
    ),
    val validationError: String? = null,
    val save: SaveUiState = SaveUiState.Idle,
) {
    val currentConfig: BoxConfig get() = configs[currentHopper]!!
}

class AddScheduleViewModel(
    private val repo: AidoRepository,
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {

    private val _state = MutableStateFlow(AddScheduleUiState())
    val state: StateFlow<AddScheduleUiState> = _state.asStateFlow()

    private fun updateCurrent(block: (BoxConfig) -> BoxConfig) = _state.update { state ->
        val cur = state.currentConfig
        val nextCur = block(cur)
        state.copy(
            configs = state.configs + (state.currentHopper to nextCur),
            validationError = null,
            save = if (state.save is SaveUiState.Error) SaveUiState.Idle else state.save,
        )
    }

    fun setHopper(h: Hopper) = _state.update { it.copy(currentHopper = h, validationError = null) }
    fun setName(n: String) {
        updateCurrent { it.copy(medicineName = n, nameEdited = true) }
        repo.updateMedicineNameForHopper(_state.value.currentHopper, n)
    }
    fun clearName() {
        updateCurrent { it.copy(medicineName = "", nameEdited = true) }
        repo.updateMedicineNameForHopper(_state.value.currentHopper, "")
    }
    fun stepTablets(delta: Int) = updateCurrent {
        it.copy(tablets = (it.tablets + delta).coerceIn(ScheduleLimits.MinTablets, ScheduleLimits.MaxTablets))
    }
    fun setMode(m: ScheduleMode) = updateCurrent { it.copy(mode = m) }
    fun stepDuration(delta: Int) = updateCurrent {
        if (it.mode == ScheduleMode.Routine)
            it.copy(routineDays = (it.routineDays + delta).coerceIn(ScheduleLimits.MinDays, ScheduleLimits.MaxDays))
        else
            it.copy(intervalDays = (it.intervalDays + delta).coerceIn(ScheduleLimits.MinDays, ScheduleLimits.MaxDays))
    }
    fun toggleSlot(p: DayPeriod, enabled: Boolean) = updateCurrent { s ->
        s.copy(slots = s.slots.map { if (it.period == p) it.copy(enabled = enabled) else it })
    }
    fun setSlotTime(p: DayPeriod, t: LocalTime) = updateCurrent { s ->
        s.copy(slots = s.slots.map { if (it.period == p) it.copy(time = t) else it })
    }
    fun setSlotMeal(p: DayPeriod, m: MealRelation) = updateCurrent { s ->
        s.copy(slots = s.slots.map { if (it.period == p) it.copy(meal = m) else it })
    }
    fun setIntervalStart(v: LocalDateTime) = updateCurrent { it.copy(intervalStart = v) }
    fun setIntervalHours(h: Int) = updateCurrent { it.copy(intervalHours = h) }

    fun saveAll() {
        val s = _state.value
        if (s.save is SaveUiState.Saving || s.save is SaveUiState.Pending) return

        // Validate all 3 box configs
        for ((hopper, cfg) in s.configs) {
            if (cfg.medicineName.isBlank()) {
                _state.update { it.copy(currentHopper = hopper, validationError = "Enter medicine name for Box ${hopper.label}.") }
                return
            }
            if (cfg.mode == ScheduleMode.Routine && cfg.slots.none { it.enabled }) {
                _state.update { it.copy(currentHopper = hopper, validationError = "Turn on at least one reminder for Box ${hopper.label}.") }
                return
            }
        }

        _state.update { it.copy(save = SaveUiState.Saving, validationError = null) }

        val drafts = s.configs.values.map { cfg ->
            ScheduleDraft(
                hopper = cfg.hopper,
                medicineName = cfg.medicineName.trim(),
                tabletsPerDose = cfg.tablets,
                mode = cfg.mode,
                routineDurationDays = cfg.routineDays,
                routineSlots = cfg.slots,
                intervalDurationDays = cfg.intervalDays,
                intervalStart = cfg.intervalStart,
                intervalHours = cfg.intervalHours,
                startDate = today(),
            )
        }

        viewModelScope.launch {
            val results = runCatching { repo.saveSchedules(drafts) }
                .getOrElse { listOf(SaveResult.Error("Couldn\u2019t save. Please try again.")) }
            val hasError = results.any { it is SaveResult.Error }

            if (!hasError) {
                // Publish lightweight MQTT payload to ESP32: aido_box_01/schedules
                runCatching {
                    val hardwarePayloads = mapToHardwarePayloads(drafts)
                    ServiceLocator.mqttManager.publishSchedules(hardwarePayloads)
                }
            }

            _state.update {
                it.copy(
                    save = if (hasError) {
                        SaveUiState.Error("Couldn\u2019t save. Please try again.")
                    } else {
                        SaveUiState.Pending(1)
                    }
                )
            }
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AddScheduleViewModel(ServiceLocator.repo) as T
        }
    }
}
