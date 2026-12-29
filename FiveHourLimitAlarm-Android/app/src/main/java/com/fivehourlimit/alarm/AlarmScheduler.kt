package com.fivehourlimit.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object AlarmScheduler {
    const val ACTION_ALARM_FIRE = "com.fivehourlimit.alarm.ACTION_ALARM_FIRE"
    const val ACTION_HEADS_UP_FIRE = "com.fivehourlimit.alarm.ACTION_HEADS_UP_FIRE"

    private const val REQ_MAIN = 1001
    private const val REQ_HEADS_UP = 1002

    fun schedule(context: Context, triggerAtMillis: Long, headsUpEnabled: Boolean) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancel(context)

        val mainPi = pendingIntent(context, ACTION_ALARM_FIRE, REQ_MAIN)
        setExact(alarmManager, triggerAtMillis, mainPi)

        val headsUpAt = triggerAtMillis - 5L * 60L * 1000L
        if (headsUpEnabled && headsUpAt > System.currentTimeMillis() + 5_000L) {
            val headsUpPi = pendingIntent(context, ACTION_HEADS_UP_FIRE, REQ_HEADS_UP)
            setExact(alarmManager, headsUpAt, headsUpPi)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, ACTION_ALARM_FIRE, REQ_MAIN))
        alarmManager.cancel(pendingIntent(context, ACTION_HEADS_UP_FIRE, REQ_HEADS_UP))
    }

    private fun setExact(alarmManager: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun pendingIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
