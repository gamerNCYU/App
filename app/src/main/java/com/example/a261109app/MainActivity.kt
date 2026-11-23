package com.example.a261109app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a261109app.model.AppTab
import com.example.a261109app.notification.RestNotificationHelper
import com.example.a261109app.ui.AccessibleTaskDashboardRoot
import com.example.a261109app.ui.TaskDashboardViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 建立通知頻道 (Option 1)
        RestNotificationHelper.createNotificationChannel(this)

        setContent {
            val viewModel: TaskDashboardViewModel = viewModel()

            // 若從通知點擊開啟，自動切換至休息引導分頁
            if (intent?.getStringExtra("NAVIGATE_TAB") == "REST") {
                viewModel.selectTab(AppTab.REST)
            }

            AccessibleTaskDashboardRoot(viewModel = viewModel)
        }
    }
}
