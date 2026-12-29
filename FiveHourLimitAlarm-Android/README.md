# 5-Hour Limit Alarm (Native Android App)

Standalone native Kotlin Android app for tracking your ChatGPT / Codex 5-hour usage cooldown.
Uses Android `AlarmManager.setExactAndAllowWhileIdle`, a foreground alarm service on the system `USAGE_ALARM` audio stream, vibration, and a lock-screen ringing activity so it works even when the app is closed or your phone is locked.

## How to Build the `.apk`

### Option 1 — Zero Local Setup (GitHub Actions, ~2 min)
1. Create a free GitHub repository and upload/push all files from this folder (including `.github/workflows/build-apk.yml`).
2. Open the **Actions** tab → click **Build Android APK** → download the **FiveHourLimitAlarm-APK** artifact (`app-debug.apk`).
3. Transfer `app-debug.apk` to your Android phone and tap to install (allow *Install unknown apps* when prompted).

### Option 2 — Build Locally in Android Studio
1. Open this folder in **Android Studio** (Ladybug / Koala or newer).
2. Let Gradle sync finish.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Find the compiled APK at `app/build/outputs/apk/debug/app-debug.apk`.
