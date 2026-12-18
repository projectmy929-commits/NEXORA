# NEXORA AI — Android wrapper

This repository contains a native Android WebView shell for the NEXORA GitHub Pages PWA.

## Build
The GitHub Actions workflow uses JDK 17, Android SDK Platform 36, Build Tools 35.0.0 and Gradle 8.11.1.

For a local debug build, install the Android SDK and Gradle 8.11.1, then run:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## App configuration
- Application ID: `com.nexora.ai`
- Minimum Android: 6.0 (API 23)
- Compile SDK: 36
- Target SDK: 36
- Hosted app: `https://projectmy929-commits.github.io/NEXORA/`
- JavaScript and DOM storage are enabled in WebView.
- Cleartext traffic and mixed content are disabled.

## Current Android limitations
- The wrapper currently does not request microphone or camera permissions and does not implement WebView media permission handling. Browser voice features should therefore be treated as unsupported in this Android build until this is implemented and tested.
- The wrapper requires internet to load the hosted app. Offline behavior is limited to assets already cached by the PWA service worker.
- A successful CI build does not prove that login, AI calls, file handling, voice, or installation work on a physical device. These need end-to-end device tests.

## Release signing
The Android workflow builds an unsigned AAB when no signing secrets are configured. To sign it, an authorized repository owner must add all four GitHub Actions repository secrets:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Do not commit a keystore or passwords to the repository or paste them into chat. The workflow validates that all four values are present, checks the keystore and alias, builds the release bundle, and verifies the signed AAB with `jarsigner`. If only some secrets are set, the workflow fails clearly rather than silently producing an unsigned artifact.

A Play Store release additionally requires the correct upload key, Play Console setup by an authorized adult account holder, privacy/data-safety declarations, and real-device QA.


## Voice and document/image upload

- Android now requests `RECORD_AUDIO` only when the user taps the microphone control.
- Speech-to-text uses the Android speech recognition service with Hindi (`hi-IN`) and English (India, `en-IN`) options. Recognized text is inserted into the chat box and is not sent until the user taps **Send**.
- AI replies can be read aloud using Android Text-to-Speech. Voice input and playback stop when the app moves to the background.
- The Android WebView now implements the file chooser used by PDF and image file inputs. It does not request camera access.
- Speech recognition availability and language packs depend on the Android device's installed speech services. The permission dialog, recognition, playback and file picker still require real-device QA.

## Current validation boundary

A successful GitHub Actions build confirms compilation and artifact generation, not microphone hardware, speech-service availability, login/OTP delivery, live AI responses, or PDF/image processing on a physical phone. Those require a signed-in test account, configured service credentials/providers and real-device testing.
