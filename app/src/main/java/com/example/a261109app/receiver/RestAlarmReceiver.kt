package com.example.a261109app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.a261109app.notification.RestNotificationHelper

class RestAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TRIGGER_REST_ALARM = "com.example.a261109app.ACTION_TRIGGER_REST_ALARM"
        const val ACTION_POSTPONE_REST = "com.example.a261109app.ACTION_POSTPONE_REST"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        when (intent.action) {
            ACTION_TRIGGER_REST_ALARM -> {
                RestNotificationHelper.showRestNotification(context)
            }

            ACTION_POSTPONE_REST -> {
                RestNotificationHelper.dismissNotification(context)
                RestAlarmScheduler.scheduleRestAlarm(context, delayMinutes = 10)
                Toast.makeText(context, "已為您彈性延後 10 分鐘，請適時放鬆身心！", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
