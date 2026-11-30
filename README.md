# NotePad Kotlin Android App

A clean Android notepad application built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room Database**.

## Features
- Create, edit, and delete notes with automatic save on back/done
- Pin important notes to the top of your list
- Instant real-time search across note titles and content
- Color-coded note cards with light/dark theme support
- Local offline persistence powered by Room

## Building the APK in Android Studio
1. Extract the ZIP archive and open the project folder in **Android Studio**.
2. Let Gradle sync dependencies.
3. Click **Build > Build Bundle(s) / APK(s) > Build APK(s)** (or run `./gradlew assembleDebug` in the terminal).
4. Locate your generated APK under `app/build/outputs/apk/debug/app-debug.apk`.
