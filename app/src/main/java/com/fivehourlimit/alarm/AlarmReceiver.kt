package com.fivehourlimit.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            AlarmScheduler.ACTION_HEADS_UP_FIRE -> showHeadsUpNotification(context)
            AlarmScheduler.ACTION_ALARM_FIRE -> {
                AlarmStorage.savePaused(context, 0L)
                val serviceIntent = Intent(context, AlarmForegroundService::class.java)
                ContextCompat.startForegroundService(context, serviceIntent)
            }
        }
    }

    private fun showHeadsUpNotification(context: Context) {
        val channelId = "five_hour_heads_up"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "5-Minute Heads-Up",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }
        val note = AlarmStorage.getNote(context).trim()
        val body = if (note.isNotEmpty()) {
            "Resets in 5 minutes. Next up: $note"
        } else {
            "Your 5-hour limit resets in 5 minutes."
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("5 Minutes Until Limit Reset")
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify(2002, notification)
    }
}
