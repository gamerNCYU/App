package com.example.a261109app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.a261109app.MainActivity
import com.example.a261109app.R
import com.example.a261109app.receiver.RestAlarmReceiver

object RestNotificationHelper {

    const val CHANNEL_ID = "rest_reminder_channel"
    const val NOTIFICATION_ID = 1001

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "無障礙健康休息提醒"
            val descriptionText = "定時提醒放鬆眼睛與手指手腕關節"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200) // 柔和雙震動
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showRestNotification(context: Context) {
        createNotificationChannel(context)

        // 開啟 App 直達視窗之 PendingIntent
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("NAVIGATE_TAB", "REST")
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 按鈕 1：【延後 10 分鐘】廣播 PendingIntent
        val postponeIntent = Intent(context, RestAlarmReceiver::class.java).apply {
            action = RestAlarmReceiver.ACTION_POSTPONE_REST
        }
        val postponePendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            postponeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 建構無障礙高優先級通知卡片
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🌱 該讓眼睛與手腕放鬆囉！")
            .setContentText("無罪惡感提醒：點擊進行 10 秒微伸展，或彈性延後。")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppPendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .addAction(
                R.mipmap.ic_launcher,
                "⏰ 延後 10 分鐘",
                postponePendingIntent
            )
            .addAction(
                R.mipmap.ic_launcher,
                "🧘 10 秒微放鬆",
                openAppPendingIntent
            )

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
            // Android 13+ 權限未開啟時保護
        }
    }

    fun dismissNotification(context: Context) {
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(NOTIFICATION_ID)
    }
}
