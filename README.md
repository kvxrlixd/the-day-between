# The Day Between

A daily journal app for Android.

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3F5F73)
![License](https://img.shields.io/badge/license-GPL--3.0-C58A29)

## Features

- **Live sky banner:** shows your current local time and time zone with minimal animated sky scenes (Dawn, Sun, Dusk, Night moon, Cloudy, Rain, Thunderstorm). Auto-switches by time of day, or tap it to pick one manually.
- **Today:** mood picker (1 to 5), quick note box, task reminders card, optional 7-day mood strip, daily writing prompt, On this day, and starred notes from earlier.
- **Task reminders:** create custom reminders with title, note, time, and repeat schedule (Once, Daily, Weekdays). Notifications include **Snooze 15m** and **Done** actions.
- **Full entry view:** five prompts (what I did, one thing to remember, a happy moment, a frustration, a future plan), star toggles, word count, copy, delete, and Undo snackbar after deleting.
- **History:** search across all entries, filter by starred or mood, and switch between list view and a color-coded month calendar.
- **Insights:** average mood, best streak, monthly count, total words, 14-day mood trend chart, mood breakdown bars, Year in Pixels (12-month Canvas grid), and best day of the week.
- **Daily check-in reminder:** 8:00 pm notification in your local time zone with **Snooze 1h** and quick mood actions (**Okay** / **Great**).
- **App lock:** custom-length PIN (4 to 12 digits), alphanumeric password, or native fingerprint/face unlock (`BiometricPrompt`), with PBKDF2WithHmacSHA256 hashing, progressive lockout, auto-lock timeout, and optional screenshot/preview blocking (`FLAG_SECURE`).
- **Backups:** auto-backup to a chosen folder, manual JSON backup/restore, and readable `.txt` export.
- **Appearance:** smooth animated System / Light / Dark themes, text size scale (Small to XL), customizable day cutoff hour (Midnight to 5 am), and 24-hour time option.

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
