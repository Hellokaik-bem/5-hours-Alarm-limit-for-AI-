package com.fivehourlimit.alarm

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var countdownText: TextView
    private lateinit var statusText: TextView
    private lateinit var unlockTimeText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnStartPause: Button
    private lateinit var headsUpSwitch: SwitchMaterial
    private lateinit var noteInput: EditText

    private val handler = Handler(Looper.getMainLooper())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private var remainingSec: Long = AlarmStorage.DEFAULT_SCREENSHOT_SEC
    private var isRunning: Boolean = false
    private var endTimeMs: Long = 0L

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* User chose notification preference */ }

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                val left = ((endTimeMs - System.currentTimeMillis()) + 999L) / 1000L
                if (left <= 0L) {
                    remainingSec = 0L
                    isRunning = false
                } else {
                    remainingSec = left
                }
            }
            render()
            handler.postDelayed(this, 500L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        countdownText = findViewById(R.id.countdownText)
        statusText = findViewById(R.id.statusText)
        unlockTimeText = findViewById(R.id.unlockTimeText)
        progressBar = findViewById(R.id.progressBar)
        btnStartPause = findViewById(R.id.btnStartPause)
        headsUpSwitch = findViewById(R.id.headsUpSwitch)
        noteInput = findViewById(R.id.noteInput)

        requestNotificationPermissionIfNeeded()
        restoreState()
        wireControls()
        render()
    }

    override fun onResume() {
        super.onResume()
        restoreState()
        handler.removeCallbacks(tickRunnable)
        handler.post(tickRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tickRunnable)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun restoreState() {
        headsUpSwitch.isChecked = AlarmStorage.isHeadsUpEnabled(this)
        val savedNote = AlarmStorage.getNote(this)
        if (noteInput.text.toString() != savedNote) {
            noteInput.setText(savedNote)
        }
        if (AlarmStorage.isRunning(this)) {
            endTimeMs = AlarmStorage.getEndTimeMs(this)
            val left = ((endTimeMs - System.currentTimeMillis()) + 999L) / 1000L
            if (left > 0L) {
                isRunning = true
                remainingSec = left
                return
            }
        }
        isRunning = false
        endTimeMs = 0L
        remainingSec = AlarmStorage.getRemainingSec(this).coerceAtLeast(0L)
    }

    private fun wireControls() {
        btnStartPause.setOnClickListener {
            if (isRunning) pauseTimer() else startTimer()
        }

        findViewById<Button>(R.id.btnReset).setOnClickListener {
            setPreset(AlarmStorage.DEFAULT_SCREENSHOT_SEC, autoStart = false)
            Toast.makeText(this, "Reset to 3h 00m", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnMinus15).setOnClickListener { nudge(-900L) }
        findViewById<Button>(R.id.btnMinus5).setOnClickListener { nudge(-300L) }
        findViewById<Button>(R.id.btnMinus1).setOnClickListener { nudge(-60L) }
        findViewById<Button>(R.id.btnPlus1).setOnClickListener { nudge(60L) }
        findViewById<Button>(R.id.btnPlus5).setOnClickListener { nudge(300L) }
        findViewById<Button>(R.id.btnPlus15).setOnClickListener { nudge(900L) }

        findViewById<Button>(R.id.btnPreset3h).setOnClickListener {
            setPreset(AlarmStorage.DEFAULT_SCREENSHOT_SEC, autoStart = false)
        }
        findViewById<Button>(R.id.btnPreset5h).setOnClickListener {
            setPreset(AlarmStorage.FIVE_HOURS_SEC, autoStart = false)
        }
        findViewById<Button>(R.id.btnPreset1h).setOnClickListener {
            setPreset(3600L, autoStart = false)
        }
        findViewById<Button>(R.id.btnPresetTest5s).setOnClickListener {
            setPreset(5L, autoStart = true)
            Toast.makeText(this, "Test alarm armed for 5 seconds", Toast.LENGTH_SHORT).show()
        }

        headsUpSwitch.setOnCheckedChangeListener { _, isChecked ->
            AlarmStorage.saveHeadsUpEnabled(this, isChecked)
            if (isRunning && endTimeMs > System.currentTimeMillis()) {
                AlarmScheduler.schedule(this, endTimeMs, isChecked)
            }
        }

        noteInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                AlarmStorage.saveNote(this@MainActivity, s?.toString() ?: "")
            }
        })
    }

    private fun startTimer() {
        if (remainingSec <= 0L) remainingSec = AlarmStorage.DEFAULT_SCREENSHOT_SEC
        endTimeMs = System.currentTimeMillis() + remainingSec * 1000L
        isRunning = true
        val headsUp = headsUpSwitch.isChecked
        AlarmStorage.saveRunning(this, endTimeMs, headsUp)
        AlarmScheduler.schedule(this, endTimeMs, headsUp)
        render()
        Toast.makeText(this, "Alarm set for ${timeFormat.format(Date(endTimeMs))}", Toast.LENGTH_SHORT).show()
    }

    private fun pauseTimer() {
        if (isRunning) {
            remainingSec = (((endTimeMs - System.currentTimeMillis()) + 999L) / 1000L).coerceAtLeast(0L)
        }
        isRunning = false
        endTimeMs = 0L
        AlarmScheduler.cancel(this)
        AlarmStorage.savePaused(this, remainingSec)
        render()
    }

    private fun setPreset(seconds: Long, autoStart: Boolean) {
        AlarmScheduler.cancel(this)
        isRunning = false
        endTimeMs = 0L
        remainingSec = seconds
        AlarmStorage.savePaused(this, remainingSec)
        if (autoStart) startTimer() else render()
    }

    private fun nudge(deltaSec: Long) {
        remainingSec = (remainingSec + deltaSec).coerceIn(5L, 24L * 3600L)
        if (isRunning) {
            endTimeMs = System.currentTimeMillis() + remainingSec * 1000L
            AlarmStorage.saveRunning(this, endTimeMs, headsUpSwitch.isChecked)
            AlarmScheduler.schedule(this, endTimeMs, headsUpSwitch.isChecked)
        } else {
            AlarmStorage.savePaused(this, remainingSec)
        }
        render()
    }

    private fun render() {
        val h = remainingSec / 3600L
        val m = (remainingSec % 3600L) / 60L
        val s = remainingSec % 60L
        countdownText.text = String.format(Locale.US, "%02d:%02d:%02d", h, m, s)

        val targetMs = if (isRunning) endTimeMs else System.currentTimeMillis() + remainingSec * 1000L
        unlockTimeText.text = "Unlocks at ${timeFormat.format(Date(targetMs))}"

        val refSec = maxOf(AlarmStorage.FIVE_HOURS_SEC, remainingSec)
        val elapsedPct = (((refSec - remainingSec) * 100L) / refSec).toInt().coerceIn(0, 100)
        progressBar.progress = elapsedPct

        if (isRunning) {
            statusText.text = "ALARM ARMED • WORKS WHEN LOCKED"
            btnStartPause.text = "Pause Alarm"
        } else {
            statusText.text = if (remainingSec == 0L) "LIMIT RESET" else "PAUSED / READY"
            btnStartPause.text = "Start Alarm"
        }
    }
}
