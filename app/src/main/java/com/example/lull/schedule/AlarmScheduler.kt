package com.example.lull.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.ZonedDateTime

class AlarmScheduler(private val context: Context) {

    fun scheduleNext(at: ZonedDateTime) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val triggerAtMillis = at.toInstant().toEpochMilli()
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent())
            } else {
                alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAtMillis, WINDOW_MS, pendingIntent())
            }
        } catch (e: SecurityException) {
            alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAtMillis, WINDOW_MS, pendingIntent())
        }
    }

    fun cancel() {
        context.getSystemService(AlarmManager::class.java).cancel(pendingIntent())
    }

    private fun pendingIntent(): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).setAction(ACTION_HANDLE_TRANSITION)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val ACTION_HANDLE_TRANSITION = "com.example.lull.ACTION_HANDLE_TRANSITION"
        private const val REQUEST_CODE = 1001
        private const val WINDOW_MS = 10 * 60 * 1000L
    }
}
