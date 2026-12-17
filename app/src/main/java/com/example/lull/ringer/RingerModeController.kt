package com.example.lull.ringer

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import com.example.lull.domain.RingerMode

enum class ApplyResult { OK, NO_DND_ACCESS, ERROR }

class RingerModeController(private val context: Context) {

    fun hasDndAccess(): Boolean =
        context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted

    fun apply(mode: RingerMode): ApplyResult {
        if (!hasDndAccess()) return ApplyResult.NO_DND_ACCESS
        return try {
            val audioManager = context.getSystemService(AudioManager::class.java)
            audioManager.ringerMode = when (mode) {
                RingerMode.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
                RingerMode.NORMAL -> AudioManager.RINGER_MODE_NORMAL
            }
            ApplyResult.OK
        } catch (e: SecurityException) {
            ApplyResult.ERROR
        }
    }
}
