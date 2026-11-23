package com.example.a261109app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a261109app.model.ActionType
import com.example.a261109app.model.AppTab
import com.example.a261109app.model.EyeStatus
import com.example.a261109app.model.FatigueLogEntry
import com.example.a261109app.model.HealthLogItem
import com.example.a261109app.model.JointStatus
import com.example.a261109app.model.LogSubTab
import com.example.a261109app.model.RelaxationStatus
import com.example.a261109app.model.RestTimerState
import com.example.a261109app.model.TaskItem
import com.example.a261109app.model.UndoAction
import com.example.a261109app.notification.RestNotificationHelper
import com.example.a261109app.receiver.RestAlarmScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TaskDashboardUiState(
    val currentTab: AppTab = AppTab.TASKS,
    val selectedLogSubTab: LogSubTab = LogSubTab.INPUT_FORM,
    val tasks: List<TaskItem> = emptyList(),
    val healthLogs: List<HealthLogItem> = emptyList(),
    val fatigueHistoryLogs: List<FatigueLogEntry> = emptyList(),
    val selectedJointStatus: JointStatus = JointStatus.MILD_FATIGUE,
    val selectedEyeStatus: EyeStatus = EyeStatus.DRY_TIRED,
    val selectedRelaxationStatus: RelaxationStatus = RelaxationStatus.DONE_ONCE,
    val comparisonTargetLog: FatigueLogEntry? = null,
    val lastUndoAction: UndoAction? = null,
    val isHighContrastMode: Boolean = true, // 預設 WCAG AAA 高對比模式
    val restTimerState: RestTimerState = RestTimerState.Idle,
    val restTimeRemainingMinutes: Int = 20,
    val voiceInputText: String = "",
    val healthLogInputText: String = "",
    val userMessage: String? = null
)

class TaskDashboardViewModel : ViewModel() {

    private val sampleFatigueLogs = listOf(
        FatigueLogEntry(
            dateLabel = "今日 11/09",
            jointStatus = JointStatus.MILD_FATIGUE,
            eyeStatus = EyeStatus.DRY_TIRED,
            relaxationStatus = RelaxationStatus.DONE_ONCE
        ),
        FatigueLogEntry(
            dateLabel = "昨日 11/08",
            jointStatus = JointStatus.SORE_PAIN,
            eyeStatus = EyeStatus.IRRITATED,
            relaxationStatus = RelaxationStatus.NONE
        ),
        FatigueLogEntry(
            dateLabel = "前日 11/07",
            jointStatus = JointStatus.COMFORTABLE,
            eyeStatus = EyeStatus.CLEAR,
            relaxationStatus = RelaxationStatus.DONE_MULTIPLE
        ),
        FatigueLogEntry(
            dateLabel = "上週三 11/02",
            jointStatus = JointStatus.SORE_PAIN,
            eyeStatus = EyeStatus.DRY_TIRED,
            relaxationStatus = RelaxationStatus.NONE
        )
    )

    private val _uiState = MutableStateFlow(
        TaskDashboardUiState(
            tasks = listOf(
                TaskItem(title = "完成關節放鬆操 5 分鐘", isCompleted = false),
                TaskItem(title = "眼部溫熱敷 10 分鐘", isCompleted = true),
                TaskItem(title = "用語音確認今日工作清單", isCompleted = false)
            ),
            healthLogs = listOf(
                HealthLogItem(
                    note = "今日右手腕關節微痠，已做 10 秒伸展放鬆",
                    timestampFormatted = "11/09 10:30"
                ),
                HealthLogItem(
                    note = "眼睛疲勞度 3 顆星，適度溫敷",
                    timestampFormatted = "11/09 09:15"
                )
            ),
            fatigueHistoryLogs = sampleFatigueLogs,
            comparisonTargetLog = sampleFatigueLogs.getOrNull(1)
        )
    )
    val uiState: StateFlow<TaskDashboardUiState> = _uiState.asStateFlow()

    private var relaxationJob: Job? = null

    fun selectTab(tab: AppTab) {
        _uiState.update { state ->
            state.copy(
                currentTab = tab,
                userMessage = null
            )
        }
    }

    fun selectLogSubTab(subTab: LogSubTab) {
        _uiState.update { state ->
            state.copy(selectedLogSubTab = subTab)
        }
    }

    fun updateJointStatus(status: JointStatus) {
        _uiState.update { it.copy(selectedJointStatus = status) }
    }

    fun updateEyeStatus(status: EyeStatus) {
        _uiState.update { it.copy(selectedEyeStatus = status) }
    }

    fun updateRelaxationStatus(status: RelaxationStatus) {
        _uiState.update { it.copy(selectedRelaxationStatus = status) }
    }

    fun submitFatigueLog() {
        val sdf = SimpleDateFormat("MM/dd", Locale.getDefault())
        val dateLabel = "今日 ${sdf.format(Date())}"

        val newEntry = FatigueLogEntry(
            dateLabel = dateLabel,
            jointStatus = _uiState.value.selectedJointStatus,
            eyeStatus = _uiState.value.selectedEyeStatus,
            relaxationStatus = _uiState.value.selectedRelaxationStatus
        )

        _uiState.update { state ->
            val updatedHistory = listOf(newEntry) + state.fatigueHistoryLogs
            state.copy(
                fatigueHistoryLogs = updatedHistory,
                selectedLogSubTab = LogSubTab.CARD_COMPARISON, // 儲存紀錄後自動切換至卡片對比頁籤
                userMessage = "已儲存今日疲勞日誌紀錄！"
            )
        }
    }

    fun selectComparisonTargetLog(entry: FatigueLogEntry) {
        _uiState.update { state ->
            state.copy(
                comparisonTargetLog = entry,
                userMessage = "切換對比日期為：${entry.dateLabel}"
            )
        }
    }

    fun addTask(rawTitle: String) {
        val trimmed = rawTitle.trim()
        if (trimmed.isEmpty()) return

        val newTask = TaskItem(title = trimmed)
        _uiState.update { state ->
            state.copy(
                tasks = listOf(newTask) + state.tasks,
                userMessage = "已新增任務：$trimmed"
            )
        }
    }

    fun toggleTaskCompleted(taskId: String) {
        val currentTasks = _uiState.value.tasks
        val index = currentTasks.indexOfFirst { it.id == taskId }
        if (index == -1) return

        val oldTask = currentTasks[index]
        val updatedTask = oldTask.copy(isCompleted = !oldTask.isCompleted)

        val updatedList = currentTasks.toMutableList()
        updatedList[index] = updatedTask

        val actionMsg = if (updatedTask.isCompleted) "已標示完成：${oldTask.title}" else "已取消完成：${oldTask.title}"
        val undoAction = UndoAction(
            task = oldTask,
            originalIndex = index,
            actionType = ActionType.COMPLETED,
            message = "復原任務狀態：${oldTask.title}"
        )

        _uiState.update { state ->
            state.copy(
                tasks = updatedList,
                lastUndoAction = undoAction,
                userMessage = actionMsg
            )
        }
    }

    fun deleteTask(taskId: String) {
        val currentTasks = _uiState.value.tasks
        val index = currentTasks.indexOfFirst { it.id == taskId }
        if (index == -1) return

        val deletedTask = currentTasks[index]
        val updatedList = currentTasks.filterNot { it.id == taskId }

        val undoAction = UndoAction(
            task = deletedTask,
            originalIndex = index,
            actionType = ActionType.DELETED,
            message = "復原刪除：${deletedTask.title}"
        )

        _uiState.update { state ->
            state.copy(
                tasks = updatedList,
                lastUndoAction = undoAction,
                userMessage = "已刪除任務：${deletedTask.title}"
            )
        }
    }

    fun undoLastAction() {
        val undoAction = _uiState.value.lastUndoAction ?: return
        val currentTasks = _uiState.value.tasks.toMutableList()

        when (undoAction.actionType) {
            ActionType.DELETED -> {
                val targetIndex = undoAction.originalIndex.coerceIn(0, currentTasks.size)
                currentTasks.add(targetIndex, undoAction.task)
            }
            ActionType.COMPLETED -> {
                val index = currentTasks.indexOfFirst { it.id == undoAction.task.id }
                if (index != -1) {
                    currentTasks[index] = undoAction.task
                } else {
                    val targetIndex = undoAction.originalIndex.coerceIn(0, currentTasks.size)
                    currentTasks.add(targetIndex, undoAction.task)
                }
            }
        }

        _uiState.update { state ->
            state.copy(
                tasks = currentTasks,
                lastUndoAction = null,
                userMessage = "已成功復原：${undoAction.task.title}"
            )
        }
    }

    fun dismissUndo() {
        _uiState.update { it.copy(lastUndoAction = null) }
    }

    fun toggleHighContrastMode() {
        _uiState.update { state ->
            val nextMode = !state.isHighContrastMode
            state.copy(
                isHighContrastMode = nextMode,
                userMessage = if (nextMode) "已切換為 WCAG AAA 高對比模式" else "已切換為標準配色模式"
            )
        }
    }

    fun triggerRestTimerPrompt() {
        _uiState.update { it.copy(restTimerState = RestTimerState.PromptShown) }
    }

    fun postponeRest(minutes: Int = 10, context: Context? = null) {
        relaxationJob?.cancel()
        context?.let { ctx ->
            RestAlarmScheduler.scheduleRestAlarm(ctx, minutes)
            RestNotificationHelper.dismissNotification(ctx)
        }
        _uiState.update { state ->
            state.copy(
                restTimerState = RestTimerState.Idle,
                restTimeRemainingMinutes = minutes,
                userMessage = "已為您彈性延後 $minutes 分鐘，系統背景提醒已註冊"
            )
        }
    }

    fun start10SecondRelaxationGuide(context: Context? = null) {
        relaxationJob?.cancel()
        context?.let { ctx ->
            RestNotificationHelper.dismissNotification(ctx)
        }
        relaxationJob = viewModelScope.launch {
            for (sec in 10 downTo 1) {
                val instruction = when (sec) {
                    in 8..10 -> "第 1-3 秒：雙眼平視閉上，做一次深呼吸..."
                    in 4..7 -> "第 4-7 秒：順時針轉動眼球兩圈，張開雙手伸展關節..."
                    else -> "第 8-10 秒：放鬆手腕輕輕甩動，深吐氣準備回到工作！"
                }

                _uiState.update { state ->
                    state.copy(
                        restTimerState = RestTimerState.RelaxingGuide(
                            secondsRemaining = sec,
                            stepTitle = "10 秒眼球放鬆 / 關節伸展引導",
                            stepInstruction = instruction
                        )
                    )
                }
                delay(1000L)
            }

            _uiState.update { state ->
                state.copy(
                    restTimerState = RestTimerState.Idle,
                    restTimeRemainingMinutes = 20,
                    userMessage = "太棒了！10 秒放鬆引導已完成，身心更加舒暢"
                )
            }
        }
    }

    fun updateVoiceInputText(text: String) {
        _uiState.update { it.copy(voiceInputText = text) }
    }

    fun commitVoiceTask() {
        val text = _uiState.value.voiceInputText
        if (text.isNotBlank()) {
            addTask(text)
            _uiState.update { it.copy(voiceInputText = "") }
        }
    }

    fun updateHealthLogInputText(text: String) {
        _uiState.update { it.copy(healthLogInputText = text) }
    }

    fun addHealthLog(note: String) {
        val trimmed = note.trim()
        if (trimmed.isEmpty()) return

        val sdf = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
        val newLog = HealthLogItem(
            note = trimmed,
            timestampFormatted = sdf.format(Date())
        )

        _uiState.update { state ->
            state.copy(
                healthLogs = listOf(newLog) + state.healthLogs,
                healthLogInputText = "",
                userMessage = "已新增疲勞健康日誌：$trimmed"
            )
        }
    }

    fun deleteHealthLog(id: String) {
        _uiState.update { state ->
            state.copy(
                healthLogs = state.healthLogs.filterNot { it.id == id },
                userMessage = "已刪除該筆健康日誌"
            )
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
