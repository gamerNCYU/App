package com.example.a261109app.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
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
import com.example.a261109app.ui.theme.AccessibleAppTheme
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AccessibleTaskDashboardRoot(
    viewModel: TaskDashboardViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    AccessibleAppTheme(isHighContrastOutdoorMode = uiState.isHighContrastMode) {
        TaskDashboardScreen(
            uiState = uiState,
            onSelectTab = viewModel::selectTab,
            onSelectLogSubTab = viewModel::selectLogSubTab,
            onToggleDeletionAlert = viewModel::toggleDeletionAlertEnabled,
            onAddTask = viewModel::addTask,
            onToggleTask = viewModel::toggleTaskCompleted,
            onDeleteTask = viewModel::requestDeleteTask,
            onConfirmDelete = viewModel::confirmDeleteTask,
            onDismissDelete = viewModel::dismissDeleteDialog,
            onUndoLastAction = viewModel::undoLastAction,
            onDismissUndo = viewModel::dismissUndo,
            onToggleHighContrast = viewModel::toggleHighContrastMode,
            onTriggerRestPrompt = viewModel::triggerRestTimerPrompt,
            onPostponeRest = { mins -> viewModel.postponeRest(mins, context) },
            onStartEyeRest = { viewModel.startEyeRestGuide(context) },
            onStartJointStretch = { viewModel.startJointStretchGuide(context) },
            onToggleEyeRestSpeech = viewModel::toggleEyeRestSpeech,
            onToggleEyeRestVibration = viewModel::toggleEyeRestVibration,
            onPauseJointStretch = viewModel::pauseJointStretchGuide,
            onResumeJointStretch = viewModel::resumeJointStretchGuide,
            onNextJointStretch = viewModel::nextJointStretchStep,
            onPrevJointStretch = viewModel::prevJointStretchStep,
            onCancelRestGuide = viewModel::cancelRestGuide,
            onUpdateVoiceInput = viewModel::updateVoiceInputText,
            onCommitVoiceTask = viewModel::commitVoiceTask,
            onUpdateHealthLogInput = viewModel::updateHealthLogInputText,
            onAddHealthLog = viewModel::addHealthLog,
            onDeleteHealthLog = viewModel::deleteHealthLog,
            onUpdateJointStatus = viewModel::updateJointStatus,
            onUpdateEyeStatus = viewModel::updateEyeStatus,
            onUpdateRelaxationStatus = viewModel::updateRelaxationStatus,
            onSubmitFatigueLog = viewModel::submitFatigueLog,
            onSelectComparisonTargetLog = viewModel::selectComparisonTargetLog,
            onClearUserMessage = viewModel::clearUserMessage
        )
    }
}

@Composable
fun TaskDashboardScreen(
    uiState: TaskDashboardUiState,
    onSelectTab: (AppTab) -> Unit,
    onSelectLogSubTab: (LogSubTab) -> Unit,
    onToggleDeletionAlert: (Boolean) -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onUndoLastAction: () -> Unit,
    onDismissUndo: () -> Unit,
    onToggleHighContrast: () -> Unit,
    onTriggerRestPrompt: () -> Unit,
    onPostponeRest: (Int) -> Unit,
    onStartEyeRest: () -> Unit,
    onStartJointStretch: () -> Unit,
    onToggleEyeRestSpeech: (Boolean) -> Unit,
    onToggleEyeRestVibration: (Boolean) -> Unit,
    onPauseJointStretch: () -> Unit,
    onResumeJointStretch: () -> Unit,
    onNextJointStretch: () -> Unit,
    onPrevJointStretch: () -> Unit,
    onCancelRestGuide: () -> Unit,
    onUpdateVoiceInput: (String) -> Unit,
    onCommitVoiceTask: () -> Unit,
    onUpdateHealthLogInput: (String) -> Unit,
    onAddHealthLog: (String) -> Unit,
    onDeleteHealthLog: (String) -> Unit,
    onUpdateJointStatus: (JointStatus) -> Unit,
    onUpdateEyeStatus: (EyeStatus) -> Unit,
    onUpdateRelaxationStatus: (RelaxationStatus) -> Unit,
    onSubmitFatigueLog: () -> Unit,
    onSelectComparisonTargetLog: (FatigueLogEntry) -> Unit,
    onClearUserMessage: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingSpeechTarget by remember { mutableStateOf<SpeechTarget?>(null) }
    var isListeningInApp by remember { mutableStateOf(false) }
    var speechListeningPrompt by remember { mutableStateOf("") }

    // 使用 Snackbar 代替 Toast，訊息提示自動漂浮在底部導覽列「上方」，絕對不會遮擋功能列！
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            onClearUserMessage()
        }
    }

    // Android 13+ 通知權限檢查 Launcher
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "若開啟通知權限，可於背景接收定時休息提醒！", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasNotificationPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasNotificationPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // 1. 麥克風動態權限 Request Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingSpeechTarget?.let { target ->
                startSpeechFlow(
                    context = context,
                    promptText = target.prompt,
                    onDirectListeningStart = {
                        isListeningInApp = true
                        speechListeningPrompt = target.prompt
                    },
                    onIntentLaunch = target.launcher
                )
            }
        } else {
            Toast.makeText(
                context,
                "⚠️ 請於系統設定授予『麥克風權限』，才能使用語音輸入功能！",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // 2. 系統內建語音辨識 Launcher (Intent)
    val taskSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                onAddTask(spokenText)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            } else {
                isListeningInApp = true
                speechListeningPrompt = "請說出任務標題..."
            }
        } else {
            isListeningInApp = true
            speechListeningPrompt = "請對著麥克風說話..."
        }
    }

    // 3. 觸發語音辨識之 Helper 處理函式
    val requestSpeechInput: (String, () -> Unit) -> Unit = { prompt, onIntentLaunch ->
        val currentTarget = SpeechTarget(prompt, onIntentLaunch)
        pendingSpeechTarget = currentTarget

        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            startSpeechFlow(
                context = context,
                promptText = prompt,
                onDirectListeningStart = {
                    isListeningInApp = true
                    speechListeningPrompt = prompt
                },
                onIntentLaunch = onIntentLaunch
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 12.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        topBar = {
            AccessibleTopBar(
                isHighContrast = uiState.isHighContrastMode,
                currentTab = uiState.currentTab,
                restTimeMinutes = uiState.restTimeRemainingMinutes,
                onToggleHighContrast = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleHighContrast()
                },
                onOpenRestPrompt = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTriggerRestPrompt()
                }
            )
        },
        bottomBar = {
            AccessibleBottomNavigationBar(
                currentTab = uiState.currentTab,
                onSelectTab = { tab ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSelectTab(tab)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            when (uiState.currentTab) {
                AppTab.TASKS -> {
                    TasksTabContent(
                        uiState = uiState,
                        onToggleTask = onToggleTask,
                        onDeleteTask = onDeleteTask,
                        onUndoLastAction = onUndoLastAction,
                        onDismissUndo = onDismissUndo,
                        onUpdateVoiceInput = onUpdateVoiceInput,
                        onCommitVoiceTask = onCommitVoiceTask,
                        onLaunchSpeech = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            requestSpeechInput("請對著麥克風說出要建立的任務標題...") {
                                launchSpeechIntent(context, taskSpeechLauncher, "請說出任務內容...")
                            }
                        }
                    )
                }

                AppTab.REST -> {
                    RestTabContent(
                        uiState = uiState,
                        onPostponeRest = onPostponeRest,
                        onStartEyeRest = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStartEyeRest()
                        },
                        onStartJointStretch = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStartJointStretch()
                        }
                    )
                }

                AppTab.LOG -> {
                    FatigueLogAndComparisonTabContent(
                        uiState = uiState,
                        onSelectLogSubTab = onSelectLogSubTab,
                        onUpdateJointStatus = onUpdateJointStatus,
                        onUpdateEyeStatus = onUpdateEyeStatus,
                        onUpdateRelaxationStatus = onUpdateRelaxationStatus,
                        onSubmitFatigueLog = onSubmitFatigueLog,
                        onSelectComparisonTargetLog = onSelectComparisonTargetLog
                    )
                }

                AppTab.SETTINGS -> {
                    SettingsTabContent(
                        uiState = uiState,
                        onToggleDeletionAlert = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleDeletionAlert(enabled)
                        },
                        onToggleHighContrast = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleHighContrast()
                        }
                    )
                }
            }
        }
    }

    // 4. App 內建原生語音 Listening 懸浮對話框
    if (isListeningInApp) {
        InAppSpeechListeningDialog(
            promptText = speechListeningPrompt,
            onResultReceived = { spokenText ->
                isListeningInApp = false
                onAddTask(spokenText)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onErrorOrDismiss = {
                isListeningInApp = false
            }
        )
    }

    // 5. 休息引導彈窗 (眼睛休息非視覺導引 or 關節伸展視覺導引)
    when (val restState = uiState.restTimerState) {
        RestTimerState.PromptShown -> {
            FlexibleRestPromptDialog(
                onPostpone = { minutes ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPostponeRest(minutes)
                },
                onStartGuide = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStartEyeRest()
                }
            )
        }

        is RestTimerState.EyeRestGuide -> {
            EyeRestGuideDialog(
                guideState = restState,
                onToggleSpeech = onToggleEyeRestSpeech,
                onToggleVibration = onToggleEyeRestVibration,
                onStop = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCancelRestGuide()
                }
            )
        }

        is RestTimerState.JointStretchGuide -> {
            JointStretchGuideDialog(
                guideState = restState,
                onPause = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPauseJointStretch()
                },
                onResume = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onResumeJointStretch()
                },
                onNext = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onNextJointStretch()
                },
                onPrev = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPrevJointStretch()
                },
                onStop = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCancelRestGuide()
                }
            )
        }

        RestTimerState.Idle -> { /* 不顯示 */ }
    }

    // 6. 刪除防呆確認 AlertDialog
    uiState.taskPendingDeletion?.let { task ->
        AlertDialog(
            onDismissRequest = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onDismissDelete()
            },
            title = {
                Text(
                    text = "⚠️ 刪除防呆確認",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Text(
                    text = "確定要刪除任務「${task.title}」嗎？\n刪除後仍可透過下方通知一鍵復原。",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 26.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirmDelete()
                    },
                    modifier = Modifier.heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("確定刪除", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDismissDelete()
                    },
                    modifier = Modifier.heightIn(min = 56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("取消", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        )
    }
}

private data class SpeechTarget(
    val prompt: String,
    val launcher: () -> Unit
)

/**
 * 語音流程啟動判斷
 */
private fun startSpeechFlow(
    context: Context,
    promptText: String,
    onDirectListeningStart: () -> Unit,
    onIntentLaunch: () -> Unit
) {
    if (SpeechRecognizer.isRecognitionAvailable(context)) {
        try {
            onIntentLaunch()
        } catch (_: Exception) {
            onDirectListeningStart()
        }
    } else {
        onDirectListeningStart()
    }
}

/**
 * 啟動系統標準 Speech Intent
 */
private fun launchSpeechIntent(
    context: Context,
    launcher: ActivityResultLauncher<Intent>,
    promptText: String
) {
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-TW")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "zh-TW")
        putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf("zh-TW", "cmn-Hant-TW", "zh-CN", "en-US"))
        putExtra(RecognizerIntent.EXTRA_PROMPT, promptText)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
    }
    try {
        launcher.launch(intent)
    } catch (_: Exception) {
        Toast.makeText(
            context,
            "⚠️ 系統語音介面無法啟動，已切換至 App 原生錄音模式！",
            Toast.LENGTH_LONG
        ).show()
    }
}

/**
 * App 內建原生語音 Listening 對話框 (Native SpeechRecognizer Listener)
 */
@Composable
fun InAppSpeechListeningDialog(
    promptText: String,
    onResultReceived: (String) -> Unit,
    onErrorOrDismiss: () -> Unit
) {
    val context = LocalContext.current
    var statusText by remember { mutableStateOf("🎤 正在聽您說話，請發聲...") }

    DisposableEffect(Unit) {
        var recognizer: SpeechRecognizer? = null
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            statusText = "🎤 請對著麥克風說話..."
                        }

                        override fun onBeginningOfSpeech() {
                            statusText = "🎙️ 正在接收您的聲音..."
                        }

                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            statusText = "⏳ 正在辨識您的語音內容..."
                        }

                        override fun onError(error: Int) {
                            val msg = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "錄音硬體忙碌中，請檢查麥克風權限或重試"
                                SpeechRecognizer.ERROR_NO_MATCH -> "未聽清聲音內容，請確認麥克風音量後再試一次！"
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "等待聲音逾時，請重新點擊麥克風！"
                                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "網路逾時，請連接網路或安裝離線中文語音套件！"
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "缺少麥克風存取權限，請於系統設定開啟！"
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "語音辨識器繁忙，請稍後再試"
                                else -> "語音辨識未能成功 ($error)，請用打字輸入"
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            onErrorOrDismiss()
                        }

                        override fun onResults(results: Bundle?) {
                            val spoken = results
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                            if (!spoken.isNullOrBlank()) {
                                onResultReceived(spoken)
                            } else {
                                Toast.makeText(context, "未能識別聲音內容，請重新說一次", Toast.LENGTH_SHORT).show()
                                onErrorOrDismiss()
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {}
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })

                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-TW")
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "zh-TW")
                        putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf("zh-TW", "cmn-Hant-TW", "zh-CN"))
                    }
                    startListening(intent)
                }
            } else {
                Toast.makeText(context, "您的裝置未安裝 Google 語音辨識服務", Toast.LENGTH_LONG).show()
                onErrorOrDismiss()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "語音服務啟動失敗：${e.localizedMessage}", Toast.LENGTH_LONG).show()
            onErrorOrDismiss()
        }

        onDispose {
            try {
                recognizer?.stopListening()
                recognizer?.destroy()
            } catch (_: Exception) {}
        }
    }

    Dialog(
        onDismissRequest = onErrorOrDismiss,
        properties = DialogProperties(dismissOnClickOutside = true, dismissOnBackPress = true)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Text(
                    text = statusText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = promptText,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onErrorOrDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("取消語音輸入", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * 分頁 1：任務看板 (Tasks Tab Content)
 */
@Composable
fun TasksTabContent(
    uiState: TaskDashboardUiState,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onUndoLastAction: () -> Unit,
    onDismissUndo: () -> Unit,
    onUpdateVoiceInput: (String) -> Unit,
    onCommitVoiceTask: () -> Unit,
    onLaunchSpeech: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SpeechTaskCreationSection(
            voiceInputText = uiState.voiceInputText,
            onUpdateVoiceInput = onUpdateVoiceInput,
            onCommitVoiceTask = onCommitVoiceTask,
            onLaunchSpeech = onLaunchSpeech
        )

        AnimatedVisibility(
            visible = uiState.lastUndoAction != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            uiState.lastUndoAction?.let { undoAction ->
                ProminentUndoCard(
                    undoAction = undoAction,
                    onUndo = onUndoLastAction,
                    onDismiss = onDismissUndo
                )
            }
        }

        Text(
            text = "今日核心任務",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics {
                contentDescription = "今日核心任務標題列表"
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(
                items = uiState.tasks,
                key = { it.id }
            ) { task ->
                AccessibleTaskCard(
                    task = task,
                    onToggle = { onToggleTask(task.id) },
                    onDelete = { onDeleteTask(task.id) }
                )
            }
        }
    }
}

/**
 * 分頁 2：彈性休息引導 (Rest & Stretch Tab Content) - 拆分眼睛休息與關節伸展獨立入口
 */
@Composable
fun RestTabContent(
    uiState: TaskDashboardUiState,
    onPostponeRest: (Int) -> Unit,
    onStartEyeRest: () -> Unit,
    onStartJointStretch: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "休息提醒狀態卡片。目前剩餘 ${uiState.restTimeRemainingMinutes} 分鐘"
                    },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "🌱 彈性休息與健康引導",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "無罪惡感提醒：適時讓雙眼與手腕關節獲得休養",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
                    ) {
                        Text(
                            text = "⏱️ 下次休息提醒：剩餘 ${uiState.restTimeRemainingMinutes} 分鐘",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. 眼睛休息按鈕 (非視覺語音與震動引導)
                Button(
                    onClick = onStartEyeRest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .semantics {
                            contentDescription = "啟動眼睛休息按鈕。支援語音與震動非視覺引導，閉眼即可完成"
                            role = Role.Button
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "👁️ 啟動眼睛休息 (語音與震動非視覺引導)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 2. 關節伸展按鈕 (步驟化視覺引導)
                Button(
                    onClick = onStartJointStretch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .semantics {
                            contentDescription = "啟動關節伸展按鈕。支援步驟化視覺引導"
                            role = Role.Button
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "💪 啟動關節伸展 (步驟化視覺引導)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 3. 彈性延後 10 分鐘
                Button(
                    onClick = { onPostponeRest(10) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .semantics {
                            contentDescription = "彈性延後 10 分鐘休息按鈕"
                            role = Role.Button
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "⏰ 彈性延後 10 分鐘休息",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * 眼睛休息引導彈窗 (非視覺語音與震動引導)
 */
@Composable
fun EyeRestGuideDialog(
    guideState: RestTimerState.EyeRestGuide,
    onToggleSpeech: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onStop: () -> Unit
) {
    Dialog(
        onDismissRequest = onStop,
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = true)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "👁️ 眼睛閉眼休息中",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "（閉上雙眼，不需看螢幕，請聆聽語音與感受震動）",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                LinearProgressIndicator(
                    progress = { guideState.secondsRemaining / 15f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Text(
                    text = "剩餘：${guideState.secondsRemaining} 秒",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary
                )

                Text(
                    text = guideState.stepInstruction,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔊 語音導引", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = guideState.isSpeechEnabled,
                            onCheckedChange = onToggleSpeech,
                            modifier = Modifier.semantics { contentDescription = "語音導引開關" }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📳 震動提示", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = guideState.isVibrationEnabled,
                            onCheckedChange = onToggleVibration,
                            modifier = Modifier.semantics { contentDescription = "震動提示開關" }
                        )
                    }
                }

                Button(
                    onClick = onStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .semantics {
                            contentDescription = "結束眼睛休息按鈕"
                            role = Role.Button
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "結束眼睛休息",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * 關節伸展引導彈窗 (步驟化視覺引導)
 */
@Composable
fun JointStretchGuideDialog(
    guideState: RestTimerState.JointStretchGuide,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onStop: () -> Unit
) {
    val stretchSteps = listOf(
        "第 1 步：頸部輕柔左右側彎（左右各 15 秒，舒緩頸椎僵硬）",
        "第 2 步：肩膀緩慢向後旋轉（放鬆僵硬肩胛骨肌肉）",
        "第 3 步：手腕與手指伸展甩動（舒緩手部關節與滑鼠手壓迫）"
    )

    val currentInstruction = stretchSteps.getOrElse(guideState.currentStepIndex) { "伸展完成" }

    Dialog(
        onDismissRequest = onStop,
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = true)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 標題與步驟分行顯示，避免擁擠
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "💪 關節伸展引導",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "步驟 ${guideState.currentStepIndex + 1} / 3",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }

                LinearProgressIndicator(
                    progress = { guideState.secondsRemaining / 15f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Text(
                    text = "剩餘 ${guideState.secondsRemaining} 秒",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = currentInstruction,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // 兩層式按鈕佈局：避免三個按鈕擠在同一行造成文字垂直換行
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = if (guideState.isPaused) onResume else onPause,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (guideState.isPaused) "▶ 繼續伸展" else "⏸ 暫停伸展",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPrev,
                            enabled = guideState.currentStepIndex > 0,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("⬅️ 上一步", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (guideState.currentStepIndex < 2) "下一步 ➡️" else "完成 ✔️",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Button(
                    onClick = onStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("結束伸展回到首頁", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}



/**
 * 分頁 3：健康日誌與比較 (Health Log & Comparison Tab Content)
 */
@Composable
fun FatigueLogAndComparisonTabContent(
    uiState: TaskDashboardUiState,
    onSelectLogSubTab: (LogSubTab) -> Unit,
    onUpdateJointStatus: (JointStatus) -> Unit,
    onUpdateEyeStatus: (EyeStatus) -> Unit,
    onUpdateRelaxationStatus: (RelaxationStatus) -> Unit,
    onSubmitFatigueLog: () -> Unit,
    onSelectComparisonTargetLog: (FatigueLogEntry) -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 當切換子頁籤 (包括點擊儲存紀錄後自動切換至歷史趨勢對比) 時，自動平滑置頂！
    LaunchedEffect(uiState.selectedLogSubTab) {
        listState.animateScrollToItem(0)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // 標題下方大字體 3 大子頁籤切換控制列 (單獨顯示，不堆疊)
        item {
            LogSubTabSelector(
                selectedSubTab = uiState.selectedLogSubTab,
                onSelectSubTab = onSelectLogSubTab
            )
        }

        // 根據選取的子頁籤，只顯示「對應」頁面內容，避免多卡片堆疊造成版面擁擠
        when (uiState.selectedLogSubTab) {
            LogSubTab.INPUT_FORM -> {
                // 子頁籤 1：【今日紀錄】(極簡單選表單)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Text(
                                text = "📋 今日身體疲勞紀錄 (極簡單選)",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            // 1. 手腕/手指關節狀態
                            Text(
                                text = "① 手腕與手指關節狀況：",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                JointStatus.entries.forEach { status ->
                                    SingleSelectOptionCard(
                                        label = status.label,
                                        isSelected = uiState.selectedJointStatus == status,
                                        onClick = { onUpdateJointStatus(status) }
                                    )
                                }
                            }

                            // 2. 眼睛疲勞程度
                            Text(
                                text = "② 眼睛疲勞程度：",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                EyeStatus.entries.forEach { status ->
                                    SingleSelectOptionCard(
                                        label = status.label,
                                        isSelected = uiState.selectedEyeStatus == status,
                                        onClick = { onUpdateEyeStatus(status) }
                                    )
                                }
                            }

                            // 3. 今日放鬆次數
                            Text(
                                text = "③ 今日伸展放鬆感受：",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                RelaxationStatus.entries.forEach { status ->
                                    SingleSelectOptionCard(
                                        label = status.label,
                                        isSelected = uiState.selectedRelaxationStatus == status,
                                        onClick = { onUpdateRelaxationStatus(status) }
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    onSubmitFatigueLog()
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(0)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 72.dp)
                                    .semantics {
                                        contentDescription = "儲存今日疲勞日誌紀錄按鈕"
                                        role = Role.Button
                                    },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(text = "💾 儲存今日疲勞紀錄", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            LogSubTab.TREND_CHART -> {
                // 子頁籤 2：【7天趨勢圖】(極簡視覺柱狀圖表 + 當月熱力圖)
                item {
                    AccessibleFatigueBarChart(
                        logs = uiState.fatigueHistoryLogs,
                        selectedLogId = uiState.comparisonTargetLog?.id,
                        onSelectLog = onSelectComparisonTargetLog
                    )
                }

                item {
                    MonthlyFatigueHeatmapCard(logs = uiState.fatigueHistoryLogs)
                }
            }

            LogSubTab.CARD_COMPARISON -> {
                // 子頁籤 3：【卡片對比】(左右雙卡片獨立頁面)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Text(
                                text = "📊 左右卡片對比 (今日 vs 過往)",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            // 快選對比日期按鈕列
                            Text(
                                text = "選擇欲對比的歷史日期：",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(uiState.fatigueHistoryLogs.drop(1)) { log ->
                                    val isSelected = uiState.comparisonTargetLog?.id == log.id
                                    Button(
                                        onClick = { onSelectComparisonTargetLog(log) },
                                        modifier = Modifier
                                            .heightIn(min = 52.dp)
                                            .semantics {
                                                contentDescription = "對比日期：${log.dateLabel}。目前${if (isSelected) "已選取" else "未選取"}"
                                                role = Role.Button
                                            },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(log.dateLabel, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // 左右對比視圖 (Side-by-Side Comparison)
                            val targetLog = uiState.comparisonTargetLog ?: uiState.fatigueHistoryLogs.getOrNull(1)
                            val todayLog = uiState.fatigueHistoryLogs.firstOrNull()

                            if (targetLog != null && todayLog != null) {
                                val scoreDiff = todayLog.totalFatigueScore - targetLog.totalFatigueScore
                                val (trendBadgeText, trendBadgeColor) = when {
                                    scoreDiff < 0 -> "🟢 疲勞降低 (身體改善)" to MaterialTheme.colorScheme.tertiary
                                    scoreDiff == 0 -> "⚪ 疲勞持平" to MaterialTheme.colorScheme.primary
                                    else -> "🟠 疲勞加重 (請多放鬆)" to MaterialTheme.colorScheme.secondary
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = trendBadgeText,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = trendBadgeColor
                                        )

                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            // 上卡片：今日狀況
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surface
                                                ),
                                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                                shape = RoundedCornerShape(16.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text("今日紀錄", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                    Text("關節狀況：${todayLog.jointStatus.label}", fontSize = 16.sp)
                                                    Text("眼睛疲勞：${todayLog.eyeStatus.label}", fontSize = 16.sp)
                                                    Text("放鬆感受：${todayLog.relaxationStatus.label}", fontSize = 16.sp)
                                                }
                                            }

                                            // 下卡片：選擇之過往日期
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surface
                                                ),
                                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                                                shape = RoundedCornerShape(16.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(targetLog.dateLabel, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                    Text("關節狀況：${targetLog.jointStatus.label}", fontSize = 16.sp)
                                                    Text("眼睛疲勞：${targetLog.eyeStatus.label}", fontSize = 16.sp)
                                                    Text("放鬆感受：${targetLog.relaxationStatus.label}", fontSize = 16.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 分頁 4：系統設定 (Settings Tab Content)
 */
@Composable
fun SettingsTabContent(
    uiState: TaskDashboardUiState,
    onToggleDeletionAlert: (Boolean) -> Unit,
    onToggleHighContrast: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // 1. 刪除防呆確認開關設定卡片
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🔔 刪除防呆確認彈窗",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (uiState.isDeletionAlertEnabled) "已啟用：刪除任務時會跳出確認視窗" else "已停用：點擊刪除將直接移除",
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Switch(
                        checked = uiState.isDeletionAlertEnabled,
                        onCheckedChange = onToggleDeletionAlert,
                        modifier = Modifier.semantics {
                            contentDescription = "刪除防呆確認彈窗開關。目前${if (uiState.isDeletionAlertEnabled) "已開啟" else "已關閉"}"
                        }
                    )
                }
            }
        }

        // 2. 無障礙色彩主題設定卡片
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🌓 無障礙色彩主題",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (uiState.isHighContrastMode) "戶外高對比模式 (藍黑/天藍)" else "護眼暖色模式 (大地棕/燕麥白)",
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }

                    Button(
                        onClick = onToggleHighContrast,
                        modifier = Modifier
                            .heightIn(min = 64.dp)
                            .semantics {
                                contentDescription = "切換無障礙色彩主題按鈕"
                                role = Role.Button
                            },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (uiState.isHighContrastMode) "切換暖色" else "切換高對比",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * 子頁籤控制列 (LogSubTabSelector - 3大子頁籤)
 */
@Composable
fun LogSubTabSelector(
    selectedSubTab: LogSubTab,
    onSelectSubTab: (LogSubTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LogSubTab.entries.forEach { subTab ->
                val isSelected = selectedSubTab == subTab
                Button(
                    onClick = { onSelectSubTab(subTab) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .semantics {
                            contentDescription = "子頁籤：${subTab.title}。目前${if (isSelected) "已選取" else "未選取"}"
                            role = Role.Tab
                            stateDescription = if (isSelected) "已選取" else "未選取"
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = subTab.title,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * 當月疲勞程度熱力圖卡片 (Monthly Fatigue Heatmap Card)
 */
@Composable
fun MonthlyFatigueHeatmapCard(
    logs: List<FatigueLogEntry>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "🗓️ 11 月身體疲勞熱力日曆",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "顏色越深代表當日疲勞指數越高，點擊方塊可檢視該日紀錄",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }

            // 星期標題列 (一 二 三 四 五 六 日)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach { day ->
                    Text(
                        text = day,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 模擬 11 月份 30 天的日曆網格 (每行 7 天)
            val daysInMonth = 30
            val startDayOffset = 5 // 11月1日為星期五 (0=一...4=五)
            val totalCells = ((daysInMonth + startDayOffset + 6) / 7) * 7

            val context = LocalContext.current

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (week in 0 until (totalCells / 7)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0 until 7) {
                            val dayIndex = week * 7 + col - startDayOffset + 1
                            val isValidDay = dayIndex in 1..daysInMonth

                            if (isValidDay) {
                                val dateStr = String.format(Locale.getDefault(), "11/%02d", dayIndex)
                                val matchingLog = logs.firstOrNull { it.dateLabel.contains(dateStr) }
                                val score = matchingLog?.totalFatigueScore ?: when (dayIndex) {
                                    2 -> 5
                                    7 -> 2
                                    8 -> 6
                                    9 -> 4
                                    23 -> 4
                                    else -> 0
                                }

                                val cellColor = when {
                                    score == 0 -> MaterialTheme.colorScheme.surfaceVariant
                                    score <= 2 -> MaterialTheme.colorScheme.tertiaryContainer
                                    score <= 4 -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.errorContainer
                                }

                                val textColor = when {
                                    score == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                                    score <= 2 -> MaterialTheme.colorScheme.onTertiaryContainer
                                    score <= 4 -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onErrorContainer
                                }

                                Surface(
                                    onClick = {
                                        val msg = if (matchingLog != null) {
                                            "11月${dayIndex}日紀錄：關節(${matchingLog.jointStatus.label.take(4)}), 眼睛(${matchingLog.eyeStatus.label.take(4)}), 總分${score}分"
                                        } else {
                                            "11月${dayIndex}日：無詳細日誌紀錄 (預估疲勞指數 ${score}分)"
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .semantics {
                                            contentDescription = "11月${dayIndex}日，疲勞指數${score}分"
                                            role = Role.Button
                                        },
                                    color = cellColor,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayIndex",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textColor
                                            )
                                            if (score > 0) {
                                                Text(
                                                    text = "${score}分",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = textColor
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(38.dp))
                            }
                        }
                    }
                }
            }

            // 熱力圖圖例 (Legend)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("低疲勞 (2分)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(4.dp)))
                }
                Text("高疲勞 (6分)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            }
        }
    }
}

/**
 * 近 7 天極簡無障礙疲勞指數柱狀圖 (7-Day Accessible Fatigue Bar Chart)
 */
@Composable
fun AccessibleFatigueBarChart(
    logs: List<FatigueLogEntry>,
    selectedLogId: String?,
    onSelectLog: (FatigueLogEntry) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "📈 近 7 天疲勞指數趨勢圖",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "柱體越低越輕鬆（點擊柱體可比對該日資料）",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val chartData = logs.take(7).reversed()
                val maxScore = 6f

                chartData.forEach { log ->
                    val isSelected = selectedLogId == log.id
                    val barRatio = (log.totalFatigueScore / maxScore).coerceIn(0.25f, 1.0f)
                    val barHeight = 110.dp * barRatio

                    val barColor = when {
                        log.totalFatigueScore <= 2 -> MaterialTheme.colorScheme.tertiary
                        log.totalFatigueScore <= 4 -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.error
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectLog(log) }
                            .semantics {
                                contentDescription = "${log.dateLabel}，疲勞總指數 ${log.totalFatigueScore} 分。${if (isSelected) "目前選取比對中" else "點擊進行比對"}"
                                role = Role.Button
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "${log.totalFatigueScore}分",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) barColor else MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(barHeight)
                                .background(
                                    color = if (isSelected) barColor else barColor.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = log.dateLabel.takeLast(5),
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * 單選表單選項卡片 (Touch Target >= 64dp)
 */
@Composable
fun SingleSelectOptionCard(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .semantics {
                contentDescription = "選項：$label。目前${if (isSelected) "已選擇" else "未選擇"}"
                role = Role.RadioButton
                stateDescription = if (isSelected) "已選擇" else "未選擇"
            },
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            2.dp,
            if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.secondary
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * 底部無障礙導覽列 (Bottom Navigation Bar - 4大分頁)
 */
@Composable
fun AccessibleBottomNavigationBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 90.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = currentTab == tab
                val icon = when (tab) {
                    AppTab.TASKS -> Icons.AutoMirrored.Filled.List
                    AppTab.REST -> Icons.Default.Timer
                    AppTab.LOG -> Icons.Default.Edit
                    AppTab.SETTINGS -> Icons.Default.Settings
                }

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 64.dp, minHeight = 64.dp)
                        .semantics {
                            contentDescription = "分頁按鈕：${tab.title}。${tab.description}。目前${if (isSelected) "已選取" else "未選取"}"
                            role = Role.Button
                            stateDescription = if (isSelected) "已選取" else "未選取"
                        },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    },
                    label = {
                        Text(
                            text = tab.title,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                        selectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.secondary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

/**
 * 語音任務建立元件
 */
@Composable
fun SpeechTaskCreationSection(
    voiceInputText: String,
    onUpdateVoiceInput: (String) -> Unit,
    onCommitVoiceTask: () -> Unit,
    onLaunchSpeech: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = onLaunchSpeech,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .semantics {
                    contentDescription = "超大麥克風按鈕。點擊啟動語音辨識建立任務"
                    role = Role.Button
                },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "🎤 點擊語音建立任務",
                style = MaterialTheme.typography.titleLarge,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = voiceInputText,
                onValueChange = onUpdateVoiceInput,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .semantics {
                        contentDescription = "輸入新任務名稱文字框"
                    },
                placeholder = {
                    Text(
                        text = "或在此打字輸入任務...",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Button(
                onClick = onCommitVoiceTask,
                enabled = voiceInputText.isNotBlank(),
                modifier = Modifier
                    .defaultMinSize(minWidth = 64.dp, minHeight = 64.dp)
                    .semantics {
                        contentDescription = "手動新增任務按鈕"
                        role = Role.Button
                    },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "確認新增",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

/**
 * 醒目單鍵復原 (Undo) 卡片
 */
@Composable
fun ProminentUndoCard(
    undoAction: UndoAction,
    onUndo: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "復原通知：${undoAction.message}。可點擊下方一鍵復原按鈕恢復"
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 第一行：標題與關閉按鈕
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚠️ 防呆提醒",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics {
                            contentDescription = "關閉復原提示按鈕"
                            role = Role.Button
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "關閉提示",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // 第二行：訊息內容 (獨佔一行，不被壓縮)
            Text(
                text = undoAction.message,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            // 第三行：超大滿寬一鍵復原按鈕 (Touch Target >= 64dp)
            Button(
                onClick = onUndo,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .semantics {
                        contentDescription = "一鍵復原上一步動作按鈕"
                        role = Role.Button
                    },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "↺ 一鍵復原",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

/**
 * 任務卡片
 */
@Composable
fun AccessibleTaskCard(
    task: TaskItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .semantics {
                contentDescription = "任務內容：${task.title}。狀態：${if (task.isCompleted) "已完成" else "未完成"}"
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(64.dp)
                    .semantics {
                        contentDescription = if (task.isCompleted) "標示為未完成：${task.title}" else "標示為已完成：${task.title}"
                        role = Role.Button
                        stateDescription = if (task.isCompleted) "已完成" else "未完成"
                    },
                border = BorderStroke(
                    2.dp,
                    if (task.isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (task.isCompleted) MaterialTheme.colorScheme.tertiaryContainer else Color.Transparent
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = task.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (task.isCompleted) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .semantics {
                        contentDescription = "刪除任務：${task.title}"
                        role = Role.Button
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "刪除",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

/**
 * 彈性休息引導視窗
 */
@Composable
fun FlexibleRestPromptDialog(
    onPostpone: (Int) -> Unit,
    onStartGuide: () -> Unit
) {
    Dialog(
        onDismissRequest = { onPostpone(10) },
        properties = DialogProperties(dismissOnClickOutside = true, dismissOnBackPress = true)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "🌱 該讓眼睛與手腕放鬆囉",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "這是一份無罪惡感、完全彈性的休息提示。選擇最適合您目前的步調：",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Button(
                        onClick = onStartGuide,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp)
                            .semantics {
                                contentDescription = "進行眼睛休息與關節伸展引導按鈕"
                                role = Role.Button
                            },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "👁️ 開始眼睛與關節放鬆",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { onPostpone(10) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp)
                            .semantics {
                                contentDescription = "彈性延後 10 分鐘按鈕"
                                role = Role.Button
                            },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "⏰ 彈性延後 10 分鐘",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * 頁面頂部列 (套用 statusBarsPadding 避開系統狀態列與鏡頭挖孔)
 */
@Composable
fun AccessibleTopBar(
    isHighContrast: Boolean,
    currentTab: AppTab,
    restTimeMinutes: Int,
    onToggleHighContrast: () -> Unit,
    onOpenRestPrompt: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "無障礙健康看板",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${currentTab.title} | ${if (isHighContrast) "戶外高對比" else "護眼暖色"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onOpenRestPrompt,
                    modifier = Modifier
                        .heightIn(min = 64.dp)
                        .semantics {
                            contentDescription = "休息引導按鈕，目前設定剩餘 $restTimeMinutes 分鐘提醒"
                            role = Role.Button
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Button(
                    onClick = onToggleHighContrast,
                    modifier = Modifier
                        .heightIn(min = 64.dp)
                        .semantics {
                            contentDescription = if (isHighContrast) "切換為護眼暖色主題" else "切換為戶外高對比主題"
                            role = Role.Button
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (isHighContrast) "戶外模" else "暖色模",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskDashboardPreview() {
    val sampleTasks = listOf(
        TaskItem(title = "完成關節放鬆操 5 分鐘", isCompleted = false),
        TaskItem(title = "眼部溫熱敷 10 分鐘", isCompleted = true)
    )
    val sampleUiState = TaskDashboardUiState(
        currentTab = AppTab.TASKS,
        tasks = sampleTasks,
        lastUndoAction = UndoAction(
            task = sampleTasks[0],
            originalIndex = 0,
            actionType = ActionType.DELETED,
            message = "復原刪除：完成關節放鬆操 5 分鐘"
        ),
        isHighContrastMode = true
    )

    AccessibleAppTheme(isHighContrastOutdoorMode = true) {
        TaskDashboardScreen(
            uiState = sampleUiState,
            onSelectTab = {},
            onSelectLogSubTab = {},
            onToggleDeletionAlert = {},
            onAddTask = {},
            onToggleTask = {},
            onDeleteTask = { _ -> },
            onConfirmDelete = {},
            onDismissDelete = {},
            onUndoLastAction = {},
            onDismissUndo = {},
            onToggleHighContrast = {},
            onTriggerRestPrompt = {},
            onPostponeRest = {},
            onStartEyeRest = {},
            onStartJointStretch = {},
            onToggleEyeRestSpeech = {},
            onToggleEyeRestVibration = {},
            onPauseJointStretch = {},
            onResumeJointStretch = {},
            onNextJointStretch = {},
            onPrevJointStretch = {},
            onCancelRestGuide = {},
            onUpdateVoiceInput = {},
            onCommitVoiceTask = {},
            onUpdateHealthLogInput = {},
            onAddHealthLog = {},
            onDeleteHealthLog = {},
            onUpdateJointStatus = {},
            onUpdateEyeStatus = {},
            onUpdateRelaxationStatus = {},
            onSubmitFatigueLog = {},
            onSelectComparisonTargetLog = {},
            onClearUserMessage = {}
        )
    }
}
