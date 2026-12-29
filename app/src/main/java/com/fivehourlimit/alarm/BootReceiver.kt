package com.fivehourlimit.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && AlarmStorage.isRunning(context)) {
            val endTimeMs = AlarmStorage.getEndTimeMs(context)
            if (endTimeMs > System.currentTimeMillis()) {
                AlarmScheduler.schedule(context, endTimeMs, AlarmStorage.isHeadsUpEnabled(context))
            } else {
                AlarmStorage.savePaused(context, 0L)
            }
        }
    }
}
