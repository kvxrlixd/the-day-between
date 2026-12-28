# The Day Between

An offline Android app that helps people remember their days.

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3F5F73)
![Offline](https://img.shields.io/badge/offline-no%20internet-2F6F4E)
![License](https://img.shields.io/badge/license-GPL--3.0-C58A29)

## What it does

- **Quick daily check-in:** pick a mood (1 to 5) and write a line about today.
- **More detail when you want it:** fill out what you did, one thing to remember, a happy moment, a frustration, and a future plan.
- **Starred memories:** star a happy moment or something worth remembering. A past starred note shows up on the home screen so you can revisit it.
- **Past days and streaks:** look back through saved days, filter to starred entries, edit older notes, and track consecutive days.
- **4 am day cutoff:** writing late at night still counts for the day that just ended.
- **Light and dark themes:** large, readable text, warm paper light mode, dark slate night mode, and simple transitions.
- **Local autosave:** changes are saved to Room on your phone as you type.

## Privacy

- No server, account, analytics, or ads.
- The app has no `INTERNET` permission. The build fails if anything adds it (`checkDebugNoInternet` / `checkReleaseNoInternet`).
- Cloud backup is turned off (`android:allowBackup="false"`).
- Your keyboard is a separate app. Its voice typing may send speech online.

## Stack

- Jetpack Compose + Material 3 (no extra icon or chart libraries)
- Room (SQLite) with `Flow` queries and queued writes via Kotlin `Channel`
- `EntryViewModel` + `StateFlow`
- `DayClock` (`java.time`) with JUnit tests

## Build

Needs JDK 17 or newer and Android SDK 36.

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
bash gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## License

GPL-3.0. See [LICENSE](LICENSE).
