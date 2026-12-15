# SoundHabit

SoundHabit is an Android app that records audio-device connection sessions and summarizes connection time by day, week, and month.

## Features

- Monitor Bluetooth, wired, and USB audio-device connections.
- Save completed sessions locally with Room.
- Browse daily history, calendar totals, and weekly/monthly summaries.
- Show a weekly usage chart on the dashboard and history.
- Send periodic break reminders while a connection remains active.

Connection monitoring indicates an audio-device connection, not that audio is playing. The media-volume percentage is Android's media-stream setting; it is not measured sound pressure (dB). Bluetooth device labels come from Android and may be inaccurate.

## Requirements

- Android Studio with Android SDK Platform 37 and Java 11 configured.
- Android 8.0 (API 26) or later.

## Build and run

Open this folder in Android Studio, sync Gradle, select a device or emulator, and run the `app` configuration.

Build a debug APK in PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. A copy of the current debug APK is in `release/SoundHabit-debug.apk`.

## Install

Copy the APK to your Android device and open it. Android may ask you to allow installs from that file app. The debug APK is for testing and is not a Play Store release build.

## Project layout

- `app/src/main/java/com/example/eartracker/data` — Room storage and repository.
- `.../monitoring`, `.../service`, `.../receiver` — device monitoring, sessions, service, and reboot handling.
- `.../stats` — daily and period calculations.
- `.../ui` — Jetpack Compose screens and theme.

## Permissions and data

Bluetooth connection access lets the app observe connected audio devices. Notification access is requested where Android requires it. Session data is stored in the app's local database; this project does not upload it to a server. Background behavior can depend on Android and manufacturer battery settings. The monitoring service uses an ongoing foreground notification, which can be managed in Android notification settings.

## Current limits

This is a personal prototype, not a medical or hearing-safety product. It does not measure acoustic loudness, guarantee headphone-versus-speaker classification, or confirm playback.
