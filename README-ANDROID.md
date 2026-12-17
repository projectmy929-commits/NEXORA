# NEXORA Android APK

This repository now contains an Android WebView wrapper for the existing NEXORA GitHub Pages PWA.

## Build locally
Requirements: JDK 17, Android SDK Platform 35, Android Build Tools 35.0.0, and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions
Push to `android-apk-build` and the Android APK workflow builds a debug APK and uploads it as an artifact. The workflow can also be started manually from the Actions tab.

## Current scope
- Android package: `com.nexora.ai`
- Minimum Android: 6.0 (API 23)
- Target Android: API 35
- Loads the hosted NEXORA PWA.
- JavaScript and DOM storage are enabled for the existing web app.
- Cleartext traffic and mixed content are disabled.
- No microphone, camera, contacts, SMS, or location permissions are requested.

## Important
This wrapper does not make the existing starter replies into a real AI model. It requires internet to load the hosted app; offline support depends on the PWA cache. Debug APKs are for testing and are not Play Store release builds.
