package com.aido.app

import com.aido.app.data.DemoAidoRepository
import com.aido.app.data.ScheduleMode
import com.aido.app.data.ScheduleStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddScheduleViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun doubleTapSavesOnlyOnceAndEndsPendingNeverActive() = runTest(dispatcher) {
        val repo = DemoAidoRepository(saveDelayMs = 0)
        val before = repo.schedules.value.size
        val vm = AddScheduleViewModel(repo)
        vm.saveAll(); vm.saveAll(); vm.saveAll()
        advanceUntilIdle()
        val added = repo.schedules.value.drop(before)
        assertEquals(3, added.size)
        assertEquals(ScheduleStatus.Pending, added.first().status)
        assertTrue(vm.state.value.save is SaveUiState.Pending)
    }

    @Test
    fun savingIsBlockedWhenNoReminderIsOn() = runTest(dispatcher) {
        val repo = DemoAidoRepository(saveDelayMs = 0)
        val before = repo.schedules.value.size
        val vm = AddScheduleViewModel(repo)
        vm.toggleSlot(com.aido.app.data.DayPeriod.Morning, false)
        vm.toggleSlot(com.aido.app.data.DayPeriod.Evening, false)
        vm.saveAll(); advanceUntilIdle()
        assertEquals(before, repo.schedules.value.size)
        assertTrue(vm.state.value.validationError != null)
    }

    @Test
    fun switchingModeKeepsEveryFormValue() = runTest(dispatcher) {
        val vm = AddScheduleViewModel(DemoAidoRepository(saveDelayMs = 0))
        vm.setName("Aspirin"); vm.stepTablets(1); vm.stepDuration(2); vm.setIntervalHours(6)
        vm.setMode(ScheduleMode.Interval); vm.stepDuration(1)
        vm.setMode(ScheduleMode.Routine)
        val cfg = vm.state.value.currentConfig
        assertEquals("Aspirin", cfg.medicineName)
        assertEquals(2, cfg.tablets)
        assertEquals(7, cfg.routineDays)
        assertEquals(3, cfg.intervalDays)
        assertEquals(6, cfg.intervalHours)
    }
}
