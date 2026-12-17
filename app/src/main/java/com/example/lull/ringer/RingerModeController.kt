package com.example.lull.ringer

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import android.util.Log
import com.example.lull.domain.RingerMode

enum class ApplyResult { OK, NO_DND_ACCESS, ERROR }

class RingerModeController(private val context: Context) {

    private val prefs = context.getSharedPreferences("ringer", Context.MODE_PRIVATE)

    fun hasDndAccess(): Boolean =
        context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted

    fun canWriteSettings(): Boolean = Settings.System.canWrite(context)

    fun apply(mode: RingerMode): ApplyResult {
        if (!hasDndAccess()) {
            Log.i(TAG, "apply($mode) -> NO_DND_ACCESS")
            return ApplyResult.NO_DND_ACCESS
        }
        return try {
            val audioManager = context.getSystemService(AudioManager::class.java)
            audioManager.ringerMode = when (mode) {
                RingerMode.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
                RingerMode.NORMAL -> AudioManager.RINGER_MODE_NORMAL
            }
            val canWrite = canWriteSettings()
            if (canWrite) applyVibrateWhenRinging(mode)
            Log.i(TAG, "apply($mode) -> OK, canWriteSettings=$canWrite")
            ApplyResult.OK
        } catch (e: SecurityException) {
            Log.w(TAG, "apply($mode) -> ERROR", e)
            ApplyResult.ERROR
        }
    }

    private fun applyVibrateWhenRinging(mode: RingerMode) {
        val resolver = context.contentResolver
        when (mode) {
            RingerMode.VIBRATE -> {
                if (!prefs.contains(KEY_VIBRATE_WHEN_RINGING_BEFORE)) {
                    val current = Settings.System.getInt(resolver, Settings.System.VIBRATE_WHEN_RINGING, 1)
                    prefs.edit().putInt(KEY_VIBRATE_WHEN_RINGING_BEFORE, current).apply()
                }
                val ok = Settings.System.putInt(resolver, Settings.System.VIBRATE_WHEN_RINGING, 1)
                Log.i(TAG, "vibrate_when_ringing := 1 (ok=$ok)")
            }

            RingerMode.NORMAL -> {
                if (prefs.contains(KEY_VIBRATE_WHEN_RINGING_BEFORE)) {
                    val previous = prefs.getInt(KEY_VIBRATE_WHEN_RINGING_BEFORE, 1)
                    val ok = Settings.System.putInt(resolver, Settings.System.VIBRATE_WHEN_RINGING, previous)
                    prefs.edit().remove(KEY_VIBRATE_WHEN_RINGING_BEFORE).apply()
                    Log.i(TAG, "vibrate_when_ringing := $previous (ok=$ok)")
                }
            }
        }
    }

    companion object {
        private const val TAG = "Lull"
        private const val KEY_VIBRATE_WHEN_RINGING_BEFORE = "vibrate_when_ringing_before"
    }
}
