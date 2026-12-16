package com.example.a261109app

import com.example.a261109app.model.ActionType
import com.example.a261109app.model.AppTab
import com.example.a261109app.model.EyeStatus
import com.example.a261109app.model.JointStatus
import com.example.a261109app.model.LogSubTab
import com.example.a261109app.model.RelaxationStatus
import com.example.a261109app.model.RestTimerState
import com.example.a261109app.ui.MapSelectionState
import com.example.a261109app.ui.NearbyPlace
import com.example.a261109app.ui.TaskDashboardViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskDashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: TaskDashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TaskDashboardViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialTasksLoadedCorrectly() {
        val state = viewModel.uiState.value
        assertEquals(3, state.tasks.size)
        assertEquals(AppTab.TASKS, state.currentTab)
        assertEquals(LogSubTab.INPUT_FORM, state.selectedLogSubTab)
        assertTrue(state.isDeletionAlertEnabled)
        assertTrue(state.isHighContrastMode)
        assertNull(state.lastUndoAction)
        assertEquals(RestTimerState.Idle, state.restTimerState)
    }

    @Test
    fun selectTab_switchesCurrentTab() {
        viewModel.selectTab(AppTab.REST)
        assertEquals(AppTab.REST, viewModel.uiState.value.currentTab)

        viewModel.selectTab(AppTab.LOG)
        assertEquals(AppTab.LOG, viewModel.uiState.value.currentTab)

        viewModel.selectTab(AppTab.SETTINGS)
        assertEquals(AppTab.SETTINGS, viewModel.uiState.value.currentTab)
    }

    @Test
    fun selectLogSubTab_switchesSubTab() {
        assertEquals(LogSubTab.INPUT_FORM, viewModel.uiState.value.selectedLogSubTab)

        viewModel.selectLogSubTab(LogSubTab.CARD_COMPARISON)
        assertEquals(LogSubTab.CARD_COMPARISON, viewModel.uiState.value.selectedLogSubTab)

        viewModel.selectLogSubTab(LogSubTab.INPUT_FORM)
        assertEquals(LogSubTab.INPUT_FORM, viewModel.uiState.value.selectedLogSubTab)
    }

    @Test
    fun addTask_addsNewTaskAtTop() {
        viewModel.addTask("測試語音建立新任務")

        val state = viewModel.uiState.value
        assertEquals(4, state.tasks.size)
        assertEquals("測試語音建立新任務", state.tasks.first().title)
        assertEquals("已新增任務：測試語音建立新任務", state.userMessage)
    }

    @Test
    fun toggleTaskCompleted_updatesCompletionStatusWithoutUndo() {
        val targetId = viewModel.uiState.value.tasks.first().id
        viewModel.toggleTaskCompleted(targetId)

        val state = viewModel.uiState.value
        val updatedTask = state.tasks.first()
        assertTrue(updatedTask.isCompleted)
        assertNull(state.lastUndoAction)
    }

    @Test
    fun deleteTask_removesTaskAndCanUndo() {
        viewModel.toggleDeletionAlertEnabled(false)
        val initialSize = viewModel.uiState.value.tasks.size
        val targetTask = viewModel.uiState.value.tasks.first()

        viewModel.deleteTask(targetTask.id)

        val deletedState = viewModel.uiState.value
        assertEquals(initialSize - 1, deletedState.tasks.size)
        assertNotNull(deletedState.lastUndoAction)
        assertEquals(ActionType.DELETED, deletedState.lastUndoAction?.actionType)

        // 執行復原
        viewModel.undoLastAction()

        val restoredState = viewModel.uiState.value
        assertEquals(initialSize, restoredState.tasks.size)
        assertEquals(targetTask.title, restoredState.tasks.first().title)
        assertNull(restoredState.lastUndoAction)
    }

    @Test
    fun deletionAlertConfirmDialogFlow() {
        val targetTask = viewModel.uiState.value.tasks.first()

        // 請求刪除會彈出 Dialog
        viewModel.requestDeleteTask(targetTask.id)
        assertNotNull(viewModel.uiState.value.taskPendingDeletion)

        // 確認刪除
        viewModel.confirmDeleteTask()
        assertNull(viewModel.uiState.value.taskPendingDeletion)
        assertEquals(2, viewModel.uiState.value.tasks.size)
    }

    @Test
    fun toggleHighContrastMode_switchesModeState() {
        assertTrue(viewModel.uiState.value.isHighContrastMode)

        viewModel.toggleHighContrastMode()
        assertFalse(viewModel.uiState.value.isHighContrastMode)

        viewModel.toggleHighContrastMode()
        assertTrue(viewModel.uiState.value.isHighContrastMode)
    }

    @Test
    fun restTimerPostpone_updatesState() {
        viewModel.triggerRestTimerPrompt()
        assertEquals(RestTimerState.PromptShown, viewModel.uiState.value.restTimerState)

        viewModel.postponeRest(10)
        val state = viewModel.uiState.value
        assertEquals(RestTimerState.Idle, state.restTimerState)
        assertEquals(10, state.restTimeRemainingMinutes)
    }

    @Test
    fun fatigueSingleSelectFormSubmission_andTrendComparison() {
        viewModel.updateJointStatus(JointStatus.COMFORTABLE)
        viewModel.updateEyeStatus(EyeStatus.CLEAR)
        viewModel.updateRelaxationStatus(RelaxationStatus.DONE_MULTIPLE)

        viewModel.submitFatigueLog()

        val state = viewModel.uiState.value
        val latestLog = state.fatigueHistoryLogs.first()
        assertEquals(JointStatus.COMFORTABLE, latestLog.jointStatus)
        assertEquals(EyeStatus.CLEAR, latestLog.eyeStatus)
        assertEquals(RelaxationStatus.DONE_MULTIPLE, latestLog.relaxationStatus)

        val targetLog = state.fatigueHistoryLogs.last()
        viewModel.selectComparisonTargetLog(targetLog)
        assertEquals(targetLog.id, viewModel.uiState.value.comparisonTargetLog?.id)
    }

    @Test
    fun mapSelectionState_defaultStationOriginAndResetOriginFlow() {
        val station = NearbyPlace("station", "嘉義火車站", "交通樞紐", "嘉義市西區中山路528號", 23.4791, 120.4414, 4.3)
        val cafe = NearbyPlace("cafe1", "驛前咖啡館", "咖啡廳", "步行2分", 23.4785, 120.4405, 4.7)
        val park = NearbyPlace("park1", "檜意森活村散步區", "休閒公園", "林森東路1號", 23.4820, 120.4540, 4.6)

        val initial = MapSelectionState(origin = station)
        assertEquals(station.id, initial.origin.id)
        assertNull(initial.destination)

        val withCafe = initial.onPlaceTapped(cafe)
        assertEquals(station.id, withCafe.origin.id)
        assertEquals(cafe.id, withCafe.destination?.id)

        val withPark = withCafe.onPlaceTapped(park)
        assertEquals(station.id, withPark.origin.id)
        assertEquals(park.id, withPark.destination?.id)

        val selectingOrigin = withPark.toggleSelectingOrigin()
        assertTrue(selectingOrigin.isSelectingOrigin)

        val changedOrigin = selectingOrigin.onPlaceTapped(park)
        assertEquals(park.id, changedOrigin.origin.id)
        assertNull(changedOrigin.destination)
        assertFalse(changedOrigin.isSelectingOrigin)

        val reset = changedOrigin.resetToDefaultOrigin(station)
        assertEquals(station.id, reset.origin.id)
        assertNull(reset.destination)
    }
}
