# Pinpoint — English UI build

This source tree is an English-language UI translation of the upstream Pinpoint project.

- The UI labels, dialogs, accessibility descriptions, notifications, progress messages, file-preview messages, and permission/error messages in `app/src/main` have been translated to English.
- Search, indexing, filesystem access, database behavior, permissions, and other application logic have not intentionally been changed.
- This is an English-only source build. It does not add an in-app language switcher; the interface remains English regardless of the Android system language.
- The original English project documentation is in `README.en.md`.

## Build on Windows

1. Install Android Studio and allow it to install the Android SDK platform required by the project (API 35) and the Android SDK Build-Tools.
2. Open this project folder in Android Studio and allow Gradle sync to complete.
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

Alternatively, from PowerShell in the project root, run:

```powershell
.\gradlew.bat :app:assembleDebug
```

The debug APK will be created at:

```text
app\build\outputs\apk\debug\app-debug.apk
```

The debug build uses the application ID `com.yyzm.pinpoint.debug`, so it can be installed alongside the official `com.yyzm.pinpoint` release.
