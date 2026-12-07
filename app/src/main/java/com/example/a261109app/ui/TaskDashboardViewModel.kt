package com.example.a261109app.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.speech.tts.TextToSpeech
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
    val userMessage: String? = null,
    val isDeletionAlertEnabled: Boolean = true, // 是否啟用刪除防呆 AlertDialog 開關
    val taskPendingDeletion: TaskItem? = null // 等待確認刪除的任務物件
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
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    fun initTts(context: Context) {
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.TRADITIONAL_CHINESE
                    isTtsInitialized = true
                }
            }
        }
    }

    private fun speak(text: String, isEnabled: Boolean) {
        if (isEnabled && isTtsInitialized) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    private fun vibrateDevice(context: Context, isEnabled: Boolean) {
        if (!isEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(300)
            }
        } catch (_: Exception) {}
    }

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

    fun toggleDeletionAlertEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                isDeletionAlertEnabled = enabled,
                userMessage = if (enabled) "已啟用刪除防呆確認視窗" else "已停用刪除防呆確認視窗"
            )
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

    fun requestDeleteTask(taskId: String) {
        val currentTasks = _uiState.value.tasks
        val task = currentTasks.firstOrNull { it.id == taskId } ?: return

        if (_uiState.value.isDeletionAlertEnabled) {
            _uiState.update { it.copy(taskPendingDeletion = task) }
        } else {
            executeDeleteTask(task)
        }
    }

    fun deleteTask(taskId: String) {
        requestDeleteTask(taskId)
    }

    fun confirmDeleteTask() {
        val task = _uiState.value.taskPendingDeletion ?: return
        _uiState.update { it.copy(taskPendingDeletion = null) }
        executeDeleteTask(task)
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(taskPendingDeletion = null) }
    }

    private fun executeDeleteTask(task: TaskItem) {
        val currentTasks = _uiState.value.tasks
        val index = currentTasks.indexOfFirst { it.id == task.id }
        if (index == -1) return

        val updatedList = currentTasks.filterNot { it.id == task.id }
        val undoAction = UndoAction(
            task = task,
            originalIndex = index,
            actionType = ActionType.DELETED,
            message = "復原刪除：${task.title}"
        )

        _uiState.update { state ->
            state.copy(
                tasks = updatedList,
                lastUndoAction = undoAction,
                userMessage = "已刪除任務：${task.title}"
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
        try { tts?.stop() } catch (_: Exception) {}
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

    // 1. 眼睛休息 (非視覺語音與震動引導)
    fun startEyeRestGuide(context: Context, isSpeechEnabled: Boolean = true, isVibrationEnabled: Boolean = true) {
        initTts(context)
        relaxationJob?.cancel()
        try { tts?.stop() } catch (_: Exception) {}
        RestNotificationHelper.dismissNotification(context)

        relaxationJob = viewModelScope.launch {
            speak("開始眼睛閉眼休息。請閉上雙眼，放鬆眼部肌肉，聆聽引導。", isSpeechEnabled)
            vibrateDevice(context, isVibrationEnabled)

            for (sec in 15 downTo 1) {
                val instruction = when (sec) {
                    in 11..15 -> "第 1-5 秒：深呼吸，讓眼球完全放鬆，沉浸在黑暗中。"
                    in 6..10 -> "第 6-10 秒：想像遠方綠意，放鬆眉心與太陽穴。"
                    else -> "最後 5 秒：準備輕輕睜開雙眼，迎接清晰視野。"
                }

                if (sec == 10 || sec == 5) {
                    speak(instruction, isSpeechEnabled)
                    vibrateDevice(context, isVibrationEnabled)
                }

                _uiState.update { state ->
                    state.copy(
                        restTimerState = RestTimerState.EyeRestGuide(
                            secondsRemaining = sec,
                            stepInstruction = instruction,
                            isSpeechEnabled = isSpeechEnabled,
                            isVibrationEnabled = isVibrationEnabled
                        )
                    )
                }
                delay(1000L)
            }

            speak("眼睛休息時間到，雙眼已恢復清新。", isSpeechEnabled)
            vibrateDevice(context, isVibrationEnabled)

            _uiState.update { state ->
                state.copy(
                    restTimerState = RestTimerState.Idle,
                    restTimeRemainingMinutes = 20,
                    userMessage = "👁️ 眼睛休息已完成，雙眼恢復舒適清晰！"
                )
            }
        }
    }

    fun toggleEyeRestSpeech(enabled: Boolean) {
        _uiState.update { state ->
            val current = state.restTimerState
            if (current is RestTimerState.EyeRestGuide) {
                state.copy(restTimerState = current.copy(isSpeechEnabled = enabled))
            } else state
        }
    }

    fun toggleEyeRestVibration(enabled: Boolean) {
        _uiState.update { state ->
            val current = state.restTimerState
            if (current is RestTimerState.EyeRestGuide) {
                state.copy(restTimerState = current.copy(isVibrationEnabled = enabled))
            } else state
        }
    }

    // 2. 關節伸展 (視覺步驟化引導)
    private val stretchSteps = listOf(
        "第 1 步：頸部輕柔左右側彎（左右各 15 秒，舒緩頸椎僵硬）",
        "第 2 步：肩膀緩慢向後旋轉（放鬆僵硬肩胛骨肌肉）",
        "第 3 步：手腕與手指伸展甩動（舒緩手部關節與滑鼠手壓迫）"
    )

    fun startJointStretchGuide(context: Context? = null) {
        relaxationJob?.cancel()
        try { tts?.stop() } catch (_: Exception) {}
        context?.let { ctx -> RestNotificationHelper.dismissNotification(ctx) }

        relaxationJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    restTimerState = RestTimerState.JointStretchGuide(
                        currentStepIndex = 0,
                        secondsRemaining = 15,
                        isPaused = false
                    )
                )
            }

            while (true) {
                delay(1000L)
                val current = _uiState.value.restTimerState
                if (current is RestTimerState.JointStretchGuide && !current.isPaused) {
                    if (current.secondsRemaining > 1) {
                        _uiState.update {
                            it.copy(restTimerState = current.copy(secondsRemaining = current.secondsRemaining - 1))
                        }
                    } else {
                        if (current.currentStepIndex < stretchSteps.size - 1) {
                            _uiState.update {
                                it.copy(
                                    restTimerState = current.copy(
                                        currentStepIndex = current.currentStepIndex + 1,
                                        secondsRemaining = 15,
                                        isPaused = false
                                    )
                                )
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    restTimerState = RestTimerState.Idle,
                                    restTimeRemainingMinutes = 20,
                                    userMessage = "💪 關節伸展所有步驟已圓滿完成！"
                                )
                            }
                            break
                        }
                    }
                }
            }
        }
    }

    fun pauseJointStretchGuide() {
        _uiState.update { state ->
            val current = state.restTimerState
            if (current is RestTimerState.JointStretchGuide) {
                state.copy(restTimerState = current.copy(isPaused = true))
            } else state
        }
    }

    fun resumeJointStretchGuide() {
        _uiState.update { state ->
            val current = state.restTimerState
            if (current is RestTimerState.JointStretchGuide) {
                state.copy(restTimerState = current.copy(isPaused = false))
            } else state
        }
    }

    fun nextJointStretchStep() {
        val current = _uiState.value.restTimerState
        if (current is RestTimerState.JointStretchGuide) {
            if (current.currentStepIndex < stretchSteps.size - 1) {
                _uiState.update {
                    it.copy(
                        restTimerState = current.copy(
                            currentStepIndex = current.currentStepIndex + 1,
                            secondsRemaining = 15
                        )
                    )
                }
            } else {
                cancelRestGuide()
            }
        }
    }

    fun prevJointStretchStep() {
        val current = _uiState.value.restTimerState
        if (current is RestTimerState.JointStretchGuide) {
            if (current.currentStepIndex > 0) {
                _uiState.update {
                    it.copy(
                        restTimerState = current.copy(
                            currentStepIndex = current.currentStepIndex - 1,
                            secondsRemaining = 15
                        )
                    )
                }
            }
        }
    }

    fun cancelRestGuide() {
        relaxationJob?.cancel()
        try {
            tts?.stop()
        } catch (_: Exception) {}
        _uiState.update {
            it.copy(
                restTimerState = RestTimerState.Idle,
                userMessage = "已取消休息引導活動"
            )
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
                healthLogs = state.healthLogs.filterNot { id == it.id },
                userMessage = "已刪除該筆健康日誌"
            )
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
