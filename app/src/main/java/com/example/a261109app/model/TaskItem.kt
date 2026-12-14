package com.example.a261109app.model

import java.util.UUID

enum class AppTab(
    val title: String,
    val description: String
) {
    TASKS("任務看板", "檢視與語音建立工作與健康任務"),
    REST("休息引導", "無罪惡感彈性休息與放鬆引導"),
    LOG("健康日誌", "極簡單選表單與多日疲勞趨勢對比"),
    MAP("附近探索", "尋找附近的咖啡廳與運動場所"),
    SETTINGS("系統設定", "無障礙與防呆彈窗偏好設定")
}

enum class LogSubTab(val title: String) {
    INPUT_FORM("📋 今日紀錄"),
    TREND_CHART("📈 7天趨勢圖"),
    CARD_COMPARISON("📊 卡片對比")
}

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class HealthLogItem(
    val id: String = UUID.randomUUID().toString(),
    val note: String,
    val timestampFormatted: String
)

enum class JointStatus(val label: String, val level: Int) {
    COMFORTABLE("無不適 (輕鬆舒服)", 1),
    MILD_FATIGUE("微酸 (需要伸展)", 2),
    SORE_PAIN("腫痛 (需要休養)", 3)
}

enum class EyeStatus(val label: String, val level: Int) {
    CLEAR("雙眼清晰 (舒服自然)", 1),
    DRY_TIRED("眼肌酸澀 (需要溫敷)", 2),
    IRRITATED("乾澀刺痛 (需要休息)", 3)
}

enum class RelaxationStatus(val label: String) {
    NONE("今日尚未放鬆"),
    DONE_ONCE("完成 1 次 10秒微伸展"),
    DONE_MULTIPLE("完成 3 次以上微伸展")
}

data class FatigueLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val dateLabel: String,
    val jointStatus: JointStatus,
    val eyeStatus: EyeStatus,
    val relaxationStatus: RelaxationStatus,
    val totalFatigueScore: Int = jointStatus.level + eyeStatus.level,
    val timestamp: Long = System.currentTimeMillis()
)

enum class ActionType {
    DELETED,
    COMPLETED
}

data class UndoAction(
    val task: TaskItem,
    val originalIndex: Int,
    val actionType: ActionType,
    val message: String
)

sealed interface RestTimerState {
    data object Idle : RestTimerState
    data object PromptShown : RestTimerState
    data class EyeRestGuide(
        val secondsRemaining: Int,
        val stepInstruction: String,
        val isSpeechEnabled: Boolean = true,
        val isVibrationEnabled: Boolean = true
    ) : RestTimerState
    data class JointStretchGuide(
        val currentStepIndex: Int = 0,
        val secondsRemaining: Int = 15,
        val isPaused: Boolean = false
    ) : RestTimerState
}
