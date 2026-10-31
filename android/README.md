# Viora for Android (native alpha foundation)

This is a native Android application foundation, not a WebView/TWA wrapper. Audio playback is built on [Android Media3](https://developer.android.com/media/media3), local media discovery uses Android MediaStore, and persistence currently uses Android SQLite. It uses Android MediaStore for local audio discovery, Media3 for phone playback, and an on-device SQLite store. It does not connect to the Windows Flask server or require MPV.

## Build prerequisites

- JDK 17 (Android Studio's bundled JBR is suitable)
- Gradle 8.13 available on `PATH`; this source archive currently has no Gradle wrapper scripts/JAR
- Android SDK Platform 36 and Build Tools installed

Open this `android/` folder in Android Studio and configure it to use the local Gradle 8.13 installation, or run `gradle :app:assembleDebug` from this folder. To build from PowerShell, run `./build-apk.ps1`. Install/run the `app` configuration on an Android 8+ device. The current development environment did not have Java, Gradle, adb, or Android SDK installed, so the APK is not yet built or device-verified.

## Current foundation

- Native Compose screens for Home, on-device Search, Library, and Settings
- MediaStore audio discovery with runtime permission request
- Media3 foreground playback service for background audio and media session controls
- Local SQLite schema for tracks, playlists, playlist tracks, favorites, history, and settings
- Basic interface mode selector shell; the complete four-layout switcher and Viora feature parity are still in progress

## Not implemented yet

Viora's Python discovery/agent backend, YouTube search and streaming, playlist import/providers, backup/restore, chart feeds, app-to-app data migration, and production artwork/branding are not ported yet. Android keeps its library and preferences on the phone; sync/import/export between the PC and phone will be an explicit later feature. Do not treat this alpha as release-ready.
