# The Day Between

A daily journal app for Android.

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3F5F73)
![License](https://img.shields.io/badge/license-GPL--3.0-C58A29)

## Features

- **Today:** mood picker (1 to 5), quick note box, optional 7-day mood strip, daily writing prompt, **On this day** (1 year or 1 month ago), and starred notes from earlier.
- **Full entry view:** five prompts (what I did, one thing to remember, a happy moment, a frustration, a future plan), star toggles, word count, copy, delete, and **Undo** snackbar after deleting.
- **History:** search across all entries, filter by starred or mood, and switch between list view and a color-coded month calendar.
- **Insights:** average mood, best streak, monthly count, total words, 14-day mood trend chart, mood breakdown bars, **Year in Pixels** (12-month color grid), and best day of the week.
- **Daily reminder:** 8:00 pm notification in your local time zone with **Snooze 1h** and quick mood actions (**Okay** / **Great**) right on the notification. Customizable time and "skip if already logged" option in Settings.
- **App lock:** optional custom-length PIN (4 to 12 digits), password, or fingerprint/face unlock hashed with PBKDF2WithHmacSHA256, progressive brute-force lockout (30s / 5m / 1h), configurable auto-lock timeout, **Lock now**, and an option to block screenshots and hide recent-app previews (`FLAG_SECURE`).
- **Backups:** auto-backup to a chosen folder, manual JSON backup/restore, and readable `.txt` export.
- **Appearance:** System, Light, and Dark themes, text size scale (Small to XL), customizable day cutoff hour (Midnight to 5 am), and 24-hour time option.

## Privacy

All notes stay on your phone in a local Room database. There are no accounts, servers, analytics, or ads, and the app does not request the `INTERNET` permission (enforced by a Gradle check at build time).

## Build

Needs JDK 17 or newer and Android SDK 36.

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
bash gradlew testDebugUnitTest assembleDebug --no-daemon
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## License

GPL-3.0. See [LICENSE](LICENSE).
