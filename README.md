# The Day Between

A daily journal app for Android.

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3F5F73)
![License](https://img.shields.io/badge/license-GPL--3.0-C58A29)

## Features

- **Today screen:** quick mood picker (1 to 5), a one-line note box, optional 7-day mood strip, daily writing prompt, and past starred notes.
- **Full entry view:** five prompts (what I did, one thing to remember, a happy moment, a frustration, a future plan), star toggles, word count, copy, and delete.
- **History:** search across all entries, filter by starred or mood, and switch between list view and a color-coded month calendar.
- **Insights:** average mood, best streak, monthly count, total words, 14-day mood trend chart, mood breakdown bars, and best day of the week.
- **Daily reminder:** sends a notification at 8:00 pm in your local time zone by default. You can change the time, skip days you already logged, or test it from Settings.
- **Backup & restore:** export or import JSON backups and save a plain text (.txt) copy of your journal.
- **Appearance:** System, Light, and Dark themes, optional 24-hour time, and customizable home screen cards.
- **4 am day cutoff:** late-night entries still count for the day that just ended.

## Privacy

All notes are stored locally on your phone with Room. There are no accounts, servers, analytics, or ads, and the app does not request the `INTERNET` permission (enforced by a Gradle check at build time).

## Build

Needs JDK 17 or newer and Android SDK 36.

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
bash gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## License

GPL-3.0. See [LICENSE](LICENSE).
