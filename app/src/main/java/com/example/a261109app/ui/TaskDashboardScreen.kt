package com.example.a261109app.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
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
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import java.util.Locale

private data class ResponsiveSpec(
    val screenWidthDp: Dp
) {
    val isCompact: Boolean get() = screenWidthDp < 400.dp
    val isExpanded: Boolean get() = screenWidthDp >= 600.dp
    val screenHorizontalPadding: Dp
        get() = when {
            isCompact -> 16.dp
            isExpanded -> 24.dp
            else -> 20.dp
        }
    val sectionSpacing: Dp get() = if (isCompact) 16.dp else 20.dp
    val cardPadding: Dp get() = if (isCompact) 16.dp else 20.dp
    val maxContentWidth: Dp get() = 720.dp
    val headlineSize: TextUnit get() = if (isCompact) 20.sp else 24.sp
    val cardTitleSize: TextUnit get() = if (isCompact) 18.sp else 21.sp
    val bodySize: TextUnit get() = if (isCompact) 15.sp else 17.sp
    val captionSize: TextUnit get() = if (isCompact) 13.sp else 15.sp
    val buttonTextSize: TextUnit get() = if (isCompact) 16.sp else 18.sp
}

private val LocalResponsiveSpec = compositionLocalOf {
    ResponsiveSpec(screenWidthDp = 411.dp)
}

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
                "請於系統設定授予『麥克風權限』，才能使用語音輸入功能！",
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

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val responsiveSpec = remember(maxWidth) { ResponsiveSpec(screenWidthDp = maxWidth) }
        CompositionLocalProvider(LocalResponsiveSpec provides responsiveSpec) {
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = responsiveSpec.maxContentWidth)
                            .padding(horizontal = responsiveSpec.screenHorizontalPadding)
                    ) {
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

                            AppTab.MAP -> {
                                MapTabContent()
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
                            text = "刪除防呆確認",
                            fontSize = responsiveSpec.cardTitleSize,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    text = {
                        Text(
                            text = "確定要刪除任務「${task.title}」嗎？\n刪除後仍可透過下方通知一鍵復原。",
                            fontSize = responsiveSpec.bodySize,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 24.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmDelete()
                            },
                            modifier = Modifier.heightIn(min = 52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("確定刪除", fontSize = responsiveSpec.buttonTextSize, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDismissDelete()
                            },
                            modifier = Modifier.heightIn(min = 52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("取消", fontSize = responsiveSpec.buttonTextSize, fontWeight = FontWeight.Bold)
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                )
            }
        }
    }
}

data class NearbyPlace(
    val id: String,
    val name: String,
    val category: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double
)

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
            "系統語音介面無法啟動，已切換至 App 原生錄音模式！",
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
    var statusText by remember { mutableStateOf("正在聽您說話，請發聲...") }

    DisposableEffect(Unit) {
        var recognizer: SpeechRecognizer? = null
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            statusText = "請對著麥克風說話..."
                        }

                        override fun onBeginningOfSpeech() {
                            statusText = "正在接收您的聲音..."
                        }

                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            statusText = "正在辨識您的語音內容..."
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

    val spec = LocalResponsiveSpec.current
    Dialog(
        onDismissRequest = onErrorOrDismiss,
        properties = DialogProperties(
            dismissOnClickOutside = true,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(spec.cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Text(
                    text = statusText,
                    fontSize = spec.cardTitleSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = promptText,
                    fontSize = spec.bodySize,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Button(
                    onClick = onErrorOrDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("取消語音輸入", fontSize = spec.buttonTextSize, fontWeight = FontWeight.Bold)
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
    val spec = LocalResponsiveSpec.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(spec.sectionSpacing)
    ) {
        item {
            SpeechTaskCreationSection(
                voiceInputText = uiState.voiceInputText,
                onUpdateVoiceInput = onUpdateVoiceInput,
                onCommitVoiceTask = onCommitVoiceTask,
                onLaunchSpeech = onLaunchSpeech
            )
        }

        if (uiState.lastUndoAction != null) {
            item {
                ProminentUndoCard(
                    undoAction = uiState.lastUndoAction,
                    onUndo = onUndoLastAction,
                    onDismiss = onDismissUndo
                )
            }
        }

        item {
            Text(
                text = "今日核心任務",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = spec.cardTitleSize),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics {
                    contentDescription = "今日核心任務標題列表"
                }
            )
        }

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

/**
 * 分頁 2：彈性休息引導 (Rest & Stretch Tab Content - 儀表板設計)
 */
@Composable
fun RestTabContent(
    uiState: TaskDashboardUiState,
    onPostponeRest: (Int) -> Unit,
    onStartEyeRest: () -> Unit,
    onStartJointStretch: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spec.sectionSpacing),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        // 1. 休息時間資訊儀表板卡片
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "休息計時儀表板。下次休息提醒剩餘 ${uiState.restTimeRemainingMinutes} 分鐘"
                    },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spec.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "下次休息提醒",
                                fontSize = spec.bodySize,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${uiState.restTimeRemainingMinutes} 分鐘",
                                fontSize = if (spec.isCompact) 28.sp else 32.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "健康計時中",
                                fontSize = if (spec.isCompact) 13.sp else 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // 進度條 (與實際倒數同步，基準為 20 分鐘)
                    val progressRatio = (uiState.restTimeRemainingMinutes / 20f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Text(
                        text = "無罪惡感提醒：適時讓雙眼與手腕關節獲得休養",
                        fontSize = if (spec.isCompact) 14.sp else 15.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // 2. 眼睛放鬆活動卡片
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spec.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "眼睛放鬆",
                                fontSize = spec.cardTitleSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "語音與震動引導，無須觀看螢幕",
                                fontSize = if (spec.isCompact) 14.sp else 16.sp,
                                lineHeight = if (spec.isCompact) 20.sp else 22.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Button(
                        onClick = onStartEyeRest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .semantics {
                                contentDescription = "開始眼睛休息按鈕"
                                role = Role.Button
                            },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "開始眼睛休息",
                            fontSize = spec.buttonTextSize,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 3. 關節伸展活動卡片
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spec.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "關節伸展",
                                fontSize = spec.cardTitleSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "透過步驟化視覺引導活動身體",
                                fontSize = if (spec.isCompact) 14.sp else 16.sp,
                                lineHeight = if (spec.isCompact) 20.sp else 22.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Button(
                        onClick = onStartJointStretch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .semantics {
                                contentDescription = "開始關節伸展按鈕"
                                role = Role.Button
                            },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "開始關節伸展",
                            fontSize = spec.buttonTextSize,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 4. 延後休息設定卡片 (窄螢幕改為垂直堆疊，避免說明文字被右側按鈕擠壓成多行)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                if (spec.isExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spec.cardPadding),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "休息提醒設定",
                                fontSize = spec.cardTitleSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "需要更多專注時間？可彈性延後提醒",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }

                        Button(
                            onClick = { onPostponeRest(10) },
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .semantics {
                                    contentDescription = "彈性延後 10 分鐘休息按鈕"
                                    role = Role.Button
                                },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "延後 10 分鐘",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spec.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "休息提醒設定",
                                fontSize = spec.cardTitleSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "需要更多專注時間？可彈性延後提醒",
                                fontSize = if (spec.isCompact) 14.sp else 15.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }

                        Button(
                            onClick = { onPostponeRest(10) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .semantics {
                                    contentDescription = "彈性延後 10 分鐘休息按鈕"
                                    role = Role.Button
                                },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "延後 10 分鐘",
                                fontSize = spec.buttonTextSize,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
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
    val spec = LocalResponsiveSpec.current
    Dialog(
        onDismissRequest = onStop,
        properties = DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(spec.cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "眼睛閉眼休息中",
                    fontSize = if (spec.isCompact) 22.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "（閉上雙眼，不需看螢幕，請聆聽語音與感受震動）",
                    fontSize = spec.bodySize,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                LinearProgressIndicator(
                    progress = { guideState.secondsRemaining / 15f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Text(
                    text = "剩餘：${guideState.secondsRemaining} 秒",
                    fontSize = if (spec.isCompact) 32.sp else 36.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    softWrap = false
                )

                Text(
                    text = guideState.stepInstruction,
                    fontSize = if (spec.isCompact) 17.sp else 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "語音導引",
                            fontSize = spec.buttonTextSize,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = guideState.isSpeechEnabled,
                            onCheckedChange = onToggleSpeech,
                            modifier = Modifier.semantics { contentDescription = "語音導引開關" }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "震動提示",
                            fontSize = spec.buttonTextSize,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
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
                        .heightIn(min = 60.dp)
                        .semantics {
                            contentDescription = "結束眼睛休息按鈕"
                            role = Role.Button
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = "結束眼睛休息",
                        fontSize = spec.buttonTextSize,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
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

    val spec = LocalResponsiveSpec.current
    Dialog(
        onDismissRequest = onStop,
        properties = DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(spec.cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 標題與步驟分行顯示，避免擁擠
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "關節伸展引導",
                        fontSize = if (spec.isCompact) 20.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "步驟 ${guideState.currentStepIndex + 1} / 3",
                        fontSize = spec.bodySize,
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
                    fontSize = if (spec.isCompact) 26.sp else 28.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    softWrap = false
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = currentInstruction,
                        fontSize = spec.bodySize,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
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
                            .heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (guideState.isPaused) "繼續伸展" else "暫停伸展",
                            fontSize = spec.buttonTextSize,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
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
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text("上一步", fontSize = spec.buttonTextSize, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }

                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = if (guideState.currentStepIndex < 2) "下一步" else "完成",
                                fontSize = spec.buttonTextSize,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Button(
                    onClick = onStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("結束伸展回到首頁", fontSize = spec.buttonTextSize, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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
    val spec = LocalResponsiveSpec.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 當切換子頁籤 (包括點擊儲存紀錄後自動切換至歷史趨勢對比) 時，自動平滑置頂！
    LaunchedEffect(uiState.selectedLogSubTab) {
        listState.animateScrollToItem(0)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spec.sectionSpacing),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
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
                                .padding(spec.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "今日身體疲勞紀錄 (極簡單選)",
                                fontSize = spec.cardTitleSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            // 1. 手腕/手指關節狀態
                            Text(
                                text = "① 手腕與手指關節狀況：",
                                fontSize = spec.bodySize,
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
                                fontSize = spec.bodySize,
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
                                fontSize = spec.bodySize,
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
                                    .heightIn(min = 64.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "儲存今日疲勞紀錄",
                                    fontSize = spec.buttonTextSize,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            LogSubTab.TREND_CHART -> {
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
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(spec.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "卡片對比 (今日 vs 過往)",
                                fontSize = spec.cardTitleSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "選擇欲對比的歷史日期：",
                                fontSize = spec.bodySize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(uiState.fatigueHistoryLogs.drop(1)) { log ->
                                    val isSelected = uiState.comparisonTargetLog?.id == log.id
                                    Button(
                                        onClick = { onSelectComparisonTargetLog(log) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = log.dateLabel,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            val targetLog = uiState.comparisonTargetLog ?: uiState.fatigueHistoryLogs.getOrNull(1)
                            val todayLog = uiState.fatigueHistoryLogs.firstOrNull()

                            if (targetLog != null && todayLog != null) {
                                val scoreDiff = todayLog.totalFatigueScore - targetLog.totalFatigueScore
                                val (trendBadgeText, trendBadgeColor) = when {
                                    scoreDiff < 0 -> "疲勞降低 (身體改善)" to MaterialTheme.colorScheme.tertiary
                                    scoreDiff == 0 -> "疲勞持平" to MaterialTheme.colorScheme.primary
                                    else -> "疲勞加重 (請多放鬆)" to MaterialTheme.colorScheme.secondary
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
                                            fontSize = spec.cardTitleSize,
                                            fontWeight = FontWeight.Bold,
                                            color = trendBadgeColor,
                                            textAlign = TextAlign.Center
                                        )

                                        val lineFontSize = if (spec.isCompact) 15.sp else 16.sp
                                        if (spec.isExpanded) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Card(
                                                    modifier = Modifier.weight(1f),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                                    shape = RoundedCornerShape(16.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text("今日紀錄", fontSize = spec.bodySize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                        Text("關節狀況：${todayLog.jointStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("眼睛疲勞：${todayLog.eyeStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("放鬆感受：${todayLog.relaxationStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                    }
                                                }

                                                Card(
                                                    modifier = Modifier.weight(1f),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                                                    shape = RoundedCornerShape(16.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text(targetLog.dateLabel, fontSize = spec.bodySize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                        Text("關節狀況：${targetLog.jointStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("眼睛疲勞：${targetLog.eyeStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("放鬆感受：${targetLog.relaxationStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                                    shape = RoundedCornerShape(16.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text("今日紀錄", fontSize = spec.bodySize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                        Text("關節狀況：${todayLog.jointStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("眼睛疲勞：${todayLog.eyeStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("放鬆感受：${todayLog.relaxationStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                    }
                                                }

                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                                                    shape = RoundedCornerShape(16.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text(targetLog.dateLabel, fontSize = spec.bodySize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                        Text("關節狀況：${targetLog.jointStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("眼睛疲勞：${targetLog.eyeStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
                                                        Text("放鬆感受：${targetLog.relaxationStatus.label}", fontSize = lineFontSize, lineHeight = 22.sp)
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
}

/**
 * 系統設定頁面 (Settings Tab Content - 三行排版：標題 -> 操作開關/按鈕 -> 說明)
 */
@Composable
fun SettingsTabContent(
    uiState: TaskDashboardUiState,
    onToggleDeletionAlert: (Boolean) -> Unit,
    onToggleHighContrast: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spec.sectionSpacing),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        // 1. 刪除防呆確認設定卡片
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spec.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 第一行：標題
                    Text(
                        text = "刪除防呆確認彈窗",
                        fontSize = spec.cardTitleSize,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // 第二行：操作開關
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.isDeletionAlertEnabled) "目前狀態：已啟用" else "目前狀態：已停用",
                            fontSize = spec.bodySize,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = uiState.isDeletionAlertEnabled,
                            onCheckedChange = onToggleDeletionAlert,
                            modifier = Modifier.semantics {
                                contentDescription = "刪除防呆確認彈窗開關"
                            }
                        )
                    }

                    // 第三行：說明
                    Text(
                        text = "說明：刪除任務時會跳出確認視窗，避免誤刪；停用後點擊刪除將直接移除。",
                        fontSize = if (spec.isCompact) 14.sp else 16.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // 2. 無障礙色彩主題設定卡片
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spec.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 第一行：標題
                    Text(
                        text = "無障礙色彩主題",
                        fontSize = spec.cardTitleSize,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // 第二行：操作按鈕 (滿寬大按鈕)
                    Button(
                        onClick = onToggleHighContrast,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .semantics {
                                contentDescription = "切換無障礙色彩主題按鈕"
                                role = Role.Button
                            },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (uiState.isHighContrastMode) "切換為護眼暖色模式" else "切換為戶外高對比模式",
                            fontSize = spec.buttonTextSize,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 第三行：說明
                    Text(
                        text = "說明：目前為「${if (uiState.isHighContrastMode) "戶外高對比模式 (藍黑/天藍)" else "護眼暖色模式 (大地棕/燕麥白)"}」。",
                        fontSize = if (spec.isCompact) 14.sp else 16.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

internal data class MapSelectionState(
    val origin: NearbyPlace,
    val destination: NearbyPlace? = null,
    val isSelectingOrigin: Boolean = false
) {
    fun onPlaceTapped(place: NearbyPlace): MapSelectionState = when {
        isSelectingOrigin -> MapSelectionState(
            origin = place,
            destination = null,
            isSelectingOrigin = false
        )
        place.id == origin.id -> copy(destination = null)
        else -> copy(destination = place)
    }

    fun toggleSelectingOrigin(): MapSelectionState = copy(isSelectingOrigin = !isSelectingOrigin)

    fun resetToDefaultOrigin(defaultOrigin: NearbyPlace): MapSelectionState =
        MapSelectionState(origin = defaultOrigin, destination = null, isSelectingOrigin = false)
}

/**
 * 啟動 Google Maps 導航：有指定目的地時帶入起點與終點規劃路線，否則直接導航至起點
 */
private fun launchGoogleMapsNavigation(
    context: Context,
    origin: NearbyPlace,
    destination: NearbyPlace?
) {
    val mapsIntent = if (destination != null) {
        val dirUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&origin=${origin.latitude},${origin.longitude}&destination=${destination.latitude},${destination.longitude}&travelmode=walking"
        )
        Intent(Intent.ACTION_VIEW, dirUri).apply { setPackage("com.google.android.apps.maps") }
    } else {
        val navUri = Uri.parse("google.navigation:q=${origin.latitude},${origin.longitude}")
        Intent(Intent.ACTION_VIEW, navUri).apply { setPackage("com.google.android.apps.maps") }
    }

    try {
        if (mapsIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(mapsIntent)
        } else {
            val fallbackUri = if (destination != null) {
                Uri.parse(
                    "https://www.google.com/maps/dir/?api=1&origin=${origin.latitude},${origin.longitude}&destination=${destination.latitude},${destination.longitude}&travelmode=walking"
                )
            } else {
                Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${origin.latitude},${origin.longitude}")
            }
            context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
        }
    } catch (_: Exception) {
        Toast.makeText(context, "無法開啟地圖導航應用程式", Toast.LENGTH_SHORT).show()
    }
}

/**
 * 分頁 4：附近探索 (Map Tab Content - 起點預設為嘉義火車站，點選不同地點才亮出目的地圖標，可重設起點)
 */
@Composable
fun MapTabContent() {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val places = remember {
        listOf(
            NearbyPlace(
                id = "station",
                name = "嘉義火車站",
                category = "交通樞紐",
                address = "嘉義市西區中山路528號",
                latitude = 23.4791,
                longitude = 120.4414,
                rating = 4.3
            ),
            NearbyPlace(
                id = "cafe1",
                name = "驛前咖啡館",
                category = "咖啡廳",
                address = "嘉義火車站步行 2 分鐘",
                latitude = 23.4785,
                longitude = 120.4405,
                rating = 4.7
            ),
            NearbyPlace(
                id = "cafe2",
                name = "昭和J11咖啡館",
                category = "咖啡廳",
                address = "嘉義市東區公園街日式老宅咖啡",
                latitude = 23.4830,
                longitude = 120.4570,
                rating = 4.8
            ),
            NearbyPlace(
                id = "sport1",
                name = "嘉義市立體育場",
                category = "運動場所",
                address = "嘉義市東區體育路2號（適合慢跑與球類運動）",
                latitude = 23.4680,
                longitude = 120.4550,
                rating = 4.5
            ),
            NearbyPlace(
                id = "park1",
                name = "檜意森活村散步區",
                category = "休閒公園",
                address = "嘉義市東區林森東路1號（綠意盎然散步好去處）",
                latitude = 23.4820,
                longitude = 120.4540,
                rating = 4.6
            )
        )
    }

    val defaultOrigin = places.first()
    var selection by remember { mutableStateOf(MapSelectionState(origin = defaultOrigin)) }
    var isMapLoaded by remember { mutableStateOf(false) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(defaultOrigin.latitude, defaultOrigin.longitude),
            15.5f
        )
    }

    val hasLocationPermission = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    val focusCamera: (MapSelectionState) -> Unit = { state ->
        coroutineScope.launch {
            val originLatLng = LatLng(state.origin.latitude, state.origin.longitude)
            val dest = state.destination
            if (dest != null && dest.id != state.origin.id) {
                val destLatLng = LatLng(dest.latitude, dest.longitude)
                try {
                    val bounds = LatLngBounds.builder()
                        .include(originLatLng)
                        .include(destLatLng)
                        .build()
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 140))
                } catch (_: Exception) {
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(destLatLng, 16f))
                }
            } else {
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(originLatLng, 15.5f))
            }
        }
    }

    val chipLabelFor: (NearbyPlace) -> String = { place ->
        when (place.id) {
            selection.origin.id -> "起點·${place.name}"
            selection.destination?.id -> "終點·${place.name}"
            else -> place.name
        }
    }

    @Composable
    fun PlaceNavigationCard(modifier: Modifier = Modifier) {
        val activePlace = selection.destination ?: selection.origin
        val headerTitle = if (selection.destination != null) {
            "${selection.origin.name} → ${selection.destination!!.name}"
        } else {
            "起點：${selection.origin.name}"
        }
        val subtitleText = if (selection.destination != null) {
            "目的地：${selection.destination!!.address}"
        } else {
            "${selection.origin.address}（點選上方其他地點可顯示目的地圖標）"
        }

        Card(
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(if (spec.isCompact) 14.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selection.isSelectingOrigin) {
                    Text(
                        text = "請點選上方地點更換為新起點",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = headerTitle,
                        fontSize = if (spec.isCompact) 17.sp else 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (selection.origin.id != defaultOrigin.id) {
                        Surface(
                            onClick = {
                                val next = selection.resetToDefaultOrigin(defaultOrigin)
                                selection = next
                                focusCamera(next)
                            },
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "回火車站",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${activePlace.category} ★${activePlace.rating}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Text(
                    text = subtitleText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { launchGoogleMapsNavigation(context, selection.origin, selection.destination) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = if (selection.destination != null) {
                                    "從${selection.origin.name}直接導航至${selection.destination!!.name}"
                                } else {
                                    "直接導航至${selection.origin.name}"
                                }
                                role = Role.Button
                            },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "直接導航",
                            fontSize = spec.buttonTextSize,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    OutlinedButton(
                        onClick = { selection = selection.toggleSelectingOrigin() },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = if (selection.isSelectingOrigin) "取消重設起點" else "重設起點"
                                role = Role.Button
                            },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (selection.isSelectingOrigin) "取消重設" else "重設起點",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun NativeGoogleMapSurface(modifier: Modifier = Modifier) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = hasLocationPermission,
                    mapToolbarEnabled = true,
                    compassEnabled = true
                ),
                onMapLoaded = { isMapLoaded = true }
            ) {
                key("origin_${selection.origin.id}") {
                    Marker(
                        state = remember(selection.origin.id) {
                            MarkerState(position = LatLng(selection.origin.latitude, selection.origin.longitude))
                        },
                        title = "起點：${selection.origin.name}",
                        snippet = "${selection.origin.category} · ${selection.origin.address}",
                        icon = if (isMapLoaded) BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE) else null
                    )
                }

                selection.destination?.takeIf { it.id != selection.origin.id }?.let { dest ->
                    key("dest_${dest.id}") {
                        Marker(
                            state = remember(dest.id) {
                                MarkerState(position = LatLng(dest.latitude, dest.longitude))
                            },
                            title = "終點：${dest.name}",
                            snippet = "${dest.category} · ★${dest.rating}",
                            icon = if (isMapLoaded) BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED) else null
                        )
                    }
                }
            }
        }
    }

    if (spec.isExpanded) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NativeGoogleMapSurface(modifier = Modifier.weight(1.3f).fillMaxSize())

            Column(
                modifier = Modifier.weight(1f).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = places, key = { it.id }) { place ->
                        val isOrigin = selection.origin.id == place.id
                        val isDest = selection.destination?.id == place.id
                        Button(
                            onClick = {
                                val next = selection.onPlaceTapped(place)
                                selection = next
                                focusCamera(next)
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isOrigin -> MaterialTheme.colorScheme.primary
                                    isDest -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                contentColor = when {
                                    isOrigin -> MaterialTheme.colorScheme.onPrimary
                                    isDest -> MaterialTheme.colorScheme.onSecondary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            ),
                            border = if (isOrigin || isDest) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${chipLabelFor(place)}（${place.category}）",
                                fontSize = 15.sp,
                                fontWeight = if (isOrigin || isDest) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                PlaceNavigationCard()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = places, key = { it.id }) { place ->
                    val isOrigin = selection.origin.id == place.id
                    val isDest = selection.destination?.id == place.id
                    Button(
                        onClick = {
                            val next = selection.onPlaceTapped(place)
                            selection = next
                            focusCamera(next)
                        },
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isOrigin -> MaterialTheme.colorScheme.primary
                                isDest -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.surface
                            },
                            contentColor = when {
                                isOrigin -> MaterialTheme.colorScheme.onPrimary
                                isDest -> MaterialTheme.colorScheme.onSecondary
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        border = if (isOrigin || isDest) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chipLabelFor(place),
                            fontSize = 14.sp,
                            fontWeight = if (isOrigin || isDest) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            NativeGoogleMapSurface(modifier = Modifier.weight(1f))

            PlaceNavigationCard()
        }
    }
}

@Composable
fun LogSubTabSelector(
    selectedSubTab: LogSubTab,
    onSelectSubTab: (LogSubTab) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LogSubTab.entries.forEach { subTab ->
                val isSelected = selectedSubTab == subTab
                val parts = subTab.title.split(" ", limit = 2)
                Button(
                    onClick = { onSelectSubTab(subTab) },
                    modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    if (spec.isCompact && parts.size == 2) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(text = parts[0], fontSize = 16.sp)
                            Text(
                                text = parts[1],
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = subTab.title,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyFatigueHeatmapCard(logs: List<FatigueLogEntry>) {
    val spec = LocalResponsiveSpec.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column {
                Text(text = "12 月身體疲勞熱力日曆", fontSize = spec.cardTitleSize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "顏色越深代表當日疲勞指數越高，點擊方塊可檢視該日紀錄",
                    fontSize = if (spec.isCompact) 14.sp else 15.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach { day ->
                    Text(
                        text = day,
                        fontSize = if (spec.isCompact) 14.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            val daysInMonth = 31
            val startDayOffset = 1
            val totalCells = ((daysInMonth + startDayOffset + 6) / 7) * 7
            val context = LocalContext.current
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (week in 0 until (totalCells / 7)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (col in 0 until 7) {
                            val dayIndex = week * 7 + col - startDayOffset + 1
                            val isValidDay = dayIndex in 1..daysInMonth
                            if (isValidDay) {
                                val dateStr = String.format(Locale.getDefault(), "12/%02d", dayIndex)
                                val matchingLog = logs.firstOrNull { it.dateLabel.contains(dateStr) }
                                val score = matchingLog?.totalFatigueScore ?: when (dayIndex) {
                                    3 -> 5
                                    7 -> 4
                                    12 -> 2
                                    13 -> 6
                                    14 -> 4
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
                                            "12月${dayIndex}日紀錄：關節(${matchingLog.jointStatus.label.take(4)}), 眼睛(${matchingLog.eyeStatus.label.take(4)}), 總分${score}分"
                                        } else {
                                            "12月${dayIndex}日：無詳細日誌紀錄 (預估疲勞指數 ${score}分)"
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                                    color = cellColor,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 4.dp)) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayIndex",
                                                fontSize = 13.sp,
                                                lineHeight = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textColor,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            if (score > 0) {
                                                Text(
                                                    text = "${score}分",
                                                    fontSize = 10.sp,
                                                    lineHeight = 12.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = textColor,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("低疲勞 (2分)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), maxLines = 1, softWrap = false)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(16.dp).background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(4.dp)))
                }
                Text("高疲勞 (6分)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
fun AccessibleFatigueBarChart(
    logs: List<FatigueLogEntry>,
    selectedLogId: String?,
    onSelectLog: (FatigueLogEntry) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column {
                Text(text = "近 7 天疲勞指數趨勢圖", fontSize = spec.cardTitleSize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "柱體越低越輕鬆（點擊柱體可比對該日資料）",
                    fontSize = if (spec.isCompact) 14.sp else 15.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 176.dp),
                horizontalArrangement = Arrangement.spacedBy(if (spec.isCompact) 6.dp else 10.dp),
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
                        modifier = Modifier.weight(1f).clickable { onSelectLog(log) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "${log.totalFatigueScore}分",
                            fontSize = if (spec.isCompact) 12.sp else 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) barColor else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(barHeight).background(color = if (isSelected) barColor else barColor.copy(alpha = 0.55f), shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = log.dateLabel.takeLast(5),
                            fontSize = if (spec.isCompact) 11.sp else 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SingleSelectOptionCard(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = isSelected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.secondary))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = if (spec.isCompact) 16.sp else 18.sp,
                lineHeight = 22.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun AccessibleBottomNavigationBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Surface(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        NavigationBar(
            modifier = Modifier.fillMaxWidth().heightIn(min = if (spec.isCompact) 72.dp else 80.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = currentTab == tab
                val icon = when (tab) {
                    AppTab.TASKS -> Icons.AutoMirrored.Filled.List
                    AppTab.REST -> Icons.Default.Timer
                    AppTab.LOG -> Icons.Default.Edit
                    AppTab.MAP -> Icons.Default.Map
                    AppTab.SETTINGS -> Icons.Default.Settings
                }
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(if (spec.isCompact) 24.dp else 28.dp)
                        )
                    },
                    label = {
                        Text(
                            text = tab.title,
                            fontSize = if (spec.isCompact) 11.sp else 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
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

@Composable
fun SpeechTaskCreationSection(
    voiceInputText: String,
    onUpdateVoiceInput: (String) -> Unit,
    onCommitVoiceTask: () -> Unit,
    onLaunchSpeech: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onLaunchSpeech,
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(imageVector = Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "點擊語音建立任務",
                fontSize = if (spec.isCompact) 18.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = voiceInputText,
                onValueChange = onUpdateVoiceInput,
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                singleLine = true,
                placeholder = {
                    Text(
                        text = "或在此打字輸入任務...",
                        fontSize = if (spec.isCompact) 15.sp else 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = if (spec.isCompact) 16.sp else 18.sp),
                shape = RoundedCornerShape(16.dp)
            )
            Button(
                onClick = onCommitVoiceTask,
                enabled = voiceInputText.isNotBlank(),
                modifier = Modifier.size(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "確認新增", modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
fun ProminentUndoCard(
    undoAction: UndoAction,
    onUndo: () -> Unit,
    onDismiss: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "防呆提醒",
                    fontSize = spec.bodySize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "關閉提示", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(26.dp))
                }
            }
            Text(
                text = undoAction.message,
                fontSize = spec.bodySize,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onUndo,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "一鍵復原", fontSize = spec.buttonTextSize, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
fun AccessibleTaskCard(
    task: TaskItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "任務：${task.title}。狀態：${if (task.isCompleted) "已完成" else "未完成"}"
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (spec.isCompact) 14.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 左側勾選框 (大小適中，觸控範圍 >= 48dp)
            OutlinedButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .semantics {
                        contentDescription = if (task.isCompleted) "標示為未完成：${task.title}" else "標示為已完成：${task.title}"
                        role = Role.Button
                        stateDescription = if (task.isCompleted) "已完成" else "未完成"
                    },
                border = BorderStroke(
                    2.dp,
                    if (task.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (task.isCompleted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // 中間任務資訊 (靠左對齊，自動換行，包含狀態文字標示)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    fontSize = if (spec.isCompact) 16.sp else 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    lineHeight = if (spec.isCompact) 22.sp else 24.sp
                )

                if (task.isCompleted) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "已完成",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // 右側刪除按鈕 (柔和淡紅色背景，深紅色圖示，觸控範圍 >= 48dp)
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .semantics {
                        contentDescription = "刪除任務：${task.title}"
                        role = Role.Button
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun FlexibleRestPromptDialog(
    onPostpone: (Int) -> Unit,
    onStartGuide: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Dialog(
        onDismissRequest = { onPostpone(10) },
        properties = DialogProperties(
            dismissOnClickOutside = true,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(spec.cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "該讓眼睛與手腕放鬆囉",
                    fontSize = if (spec.isCompact) 20.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "這是一份無罪惡感、完全彈性的休息提示。選擇最適合您目前的步調：",
                    fontSize = spec.bodySize,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Button(
                        onClick = onStartGuide,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(text = "開始眼睛與關節放鬆", fontSize = spec.buttonTextSize, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = { onPostpone(10) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(text = "彈性延後 10 分鐘", fontSize = spec.buttonTextSize, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
fun AccessibleTopBar(
    isHighContrast: Boolean,
    currentTab: AppTab,
    restTimeMinutes: Int,
    onToggleHighContrast: () -> Unit,
    onOpenRestPrompt: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spec.screenHorizontalPadding, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "無障礙健康看板",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = if (spec.isCompact) 20.sp else 24.sp,
                        lineHeight = if (spec.isCompact) 26.sp else 30.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${currentTab.title} · ${if (isHighContrast) "戶外高對比" else "護眼暖色"}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (spec.isCompact) 13.sp else 15.sp,
                        lineHeight = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenRestPrompt,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "開啟休息提醒" },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(24.dp))
                }
                Button(
                    onClick = onToggleHighContrast,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics {
                            contentDescription = if (isHighContrast) "目前為戶外高對比模式，點擊切換為護眼暖色模式" else "目前為護眼暖色模式，點擊切換為戶外高對比模式"
                        },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = if (spec.isCompact) 12.dp else 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (isHighContrast) "戶外" else "暖色",
                        fontSize = if (spec.isCompact) 14.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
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
