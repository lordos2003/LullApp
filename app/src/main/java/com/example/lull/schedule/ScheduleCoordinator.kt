package com.example.lull.schedule

import android.content.Context
import com.example.lull.LullApp
import com.example.lull.data.ScheduleRule
import com.example.lull.domain.RingerMode
import com.example.lull.domain.desiredMode
import com.example.lull.domain.isCovered
import com.example.lull.domain.nextBoundary
import com.example.lull.ringer.RingerModeController
import java.time.ZonedDateTime

class ScheduleCoordinator(context: Context) {

    private val repository = (context.applicationContext as LullApp).container.ruleRepository
    private val ringer = RingerModeController(context)
    private val alarmScheduler = AlarmScheduler(context)

    suspend fun resync(applyCoveredModeNow: Boolean) {
        val rules = repository.getEnabled()
        val now = ZonedDateTime.now()
        if (applyCoveredModeNow && isCovered(rules, now)) {
            ringer.apply(RingerMode.VIBRATE)
        }
        scheduleNext(rules, now)
    }

    suspend fun handleAlarm() {
        val rules = repository.getEnabled()
        val now = ZonedDateTime.now()
        ringer.apply(desiredMode(rules, now))
        scheduleNext(rules, now)
    }

    private fun scheduleNext(rules: List<ScheduleRule>, now: ZonedDateTime) {
        val next = nextBoundary(rules, now)
        if (next == null) alarmScheduler.cancel() else alarmScheduler.scheduleNext(next)
    }
}
