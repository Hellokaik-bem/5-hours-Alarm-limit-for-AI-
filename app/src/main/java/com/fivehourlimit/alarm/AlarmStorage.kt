package com.fivehourlimit.alarm

import android.content.Context

object AlarmStorage {
    private const val PREFS = "five_hour_limit_prefs"
    private const val KEY_END_TIME_MS = "end_time_ms"
    private const val KEY_REMAINING_SEC = "remaining_sec"
    private const val KEY_RUNNING = "running"
    private const val KEY_NOTE = "project_note"
    private const val KEY_HEADS_UP = "heads_up_enabled"

    const val FIVE_HOURS_SEC = 5L * 3600L
    const val DEFAULT_SCREENSHOT_SEC = 3L * 3600L

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun saveRunning(context: Context, endTimeMs: Long, headsUp: Boolean) {
        prefs(context).edit()
            .putLong(KEY_END_TIME_MS, endTimeMs)
            .putBoolean(KEY_RUNNING, true)
            .putBoolean(KEY_HEADS_UP, headsUp)
            .apply()
    }

    fun savePaused(context: Context, remainingSec: Long) {
        prefs(context).edit()
            .putLong(KEY_REMAINING_SEC, remainingSec.coerceAtLeast(0L))
            .putLong(KEY_END_TIME_MS, 0L)
            .putBoolean(KEY_RUNNING, false)
            .apply()
    }

    fun isRunning(context: Context): Boolean = prefs(context).getBoolean(KEY_RUNNING, false)

    fun getEndTimeMs(context: Context): Long = prefs(context).getLong(KEY_END_TIME_MS, 0L)

    fun getRemainingSec(context: Context): Long =
        prefs(context).getLong(KEY_REMAINING_SEC, DEFAULT_SCREENSHOT_SEC)

    fun isHeadsUpEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HEADS_UP, true)

    fun saveHeadsUpEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_HEADS_UP, enabled).apply()
    }

    fun saveNote(context: Context, note: String) {
        prefs(context).edit().putString(KEY_NOTE, note).apply()
    }

    fun getNote(context: Context): String = prefs(context).getString(KEY_NOTE, "") ?: ""
}
