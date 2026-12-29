package com.fivehourlimit.alarm

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AlarmActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_alarm)

        val noteView = findViewById<TextView>(R.id.alarmNoteText)
        val note = AlarmStorage.getNote(this).trim()
        if (note.isNotEmpty()) {
            noteView.text = "Next up: $note"
            noteView.visibility = View.VISIBLE
        } else {
            noteView.visibility = View.GONE
        }

        findViewById<Button>(R.id.btnDismiss).setOnClickListener {
            stopAlarmService()
            AlarmStorage.savePaused(this, AlarmStorage.FIVE_HOURS_SEC)
            openMain()
        }

        findViewById<Button>(R.id.btnSnooze).setOnClickListener {
            stopAlarmService()
            val endMs = System.currentTimeMillis() + 5L * 60L * 1000L
            AlarmStorage.saveRunning(this, endMs, false)
            AlarmScheduler.schedule(this, endMs, false)
            openMain()
        }

        findViewById<Button>(R.id.btnNewCycle).setOnClickListener {
            stopAlarmService()
            val endMs = System.currentTimeMillis() + AlarmStorage.FIVE_HOURS_SEC * 1000L
            val headsUp = AlarmStorage.isHeadsUpEnabled(this)
            AlarmStorage.saveRunning(this, endMs, headsUp)
            AlarmScheduler.schedule(this, endMs, headsUp)
            openMain()
        }
    }

    private fun stopAlarmService() {
        stopService(Intent(this, AlarmForegroundService::class.java))
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        })
        finish()
    }
}
