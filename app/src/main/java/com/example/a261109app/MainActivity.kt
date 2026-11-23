package com.example.a261109app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a261109app.ui.AccessibleTaskDashboardRoot
import com.example.a261109app.ui.TaskDashboardViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TaskDashboardViewModel = viewModel()
            AccessibleTaskDashboardRoot(viewModel = viewModel)
        }
    }
}
