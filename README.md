# Py-Calc

A simple, native Android calculator written in **Java**. No Kotlin source and no third-party UI libraries.

## Features

- Addition, subtraction, multiplication and division
- Decimal input, sign toggle and percentage
- Clear and backspace controls
- Dark interface built with Android's native views
- Minimum Android version: Android 6.0 (API 23)

## Build an APK

The GitHub Actions workflow builds a debug APK automatically when code is pushed to `main`.

1. Open the **Actions** tab.
2. Select **Build Android APK**.
3. Wait for the workflow to finish.
4. Download the `py-calc-debug-apk` artifact from the run.

## Build locally

Use Android Studio or another Android build environment with Android SDK 35 and Gradle 8.9:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`
