# NEXORA AI — Android app

The Android package is a native WebView-based application shell. The web interface files (HTML, PWA manifest, service worker and icon) are packaged inside the APK and loaded from the app's local asset origin using AndroidX WebViewAssetLoader. Cloud authentication, AI calls, memory and search still require an internet connection and correctly configured service providers.

## Build
The GitHub Actions workflow uses JDK 17, Android SDK Platform 36, Build Tools 35.0.0 and Gradle 8.11.1.

For a local debug build, install Node.js 22, the Android SDK and Gradle 8.11.1, then run:

```bash
npm install
npm run build:supabase
gradle assembleDebug
```

The official Supabase JavaScript client is bundled locally for the Android WebView. This prevents the native app's authentication UI from depending on a live CDN import during startup. The GitHub Pages web version retains its CDN module fallback.

The Gradle task `syncNexoraWebAssets` packages the current root web files into `assets/www/` before Android resources are processed. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. When the upload keystore validates, CI also builds and verifies a stable-signature release APK at `app/build/outputs/apk/release/app-release.apk` and publishes it as the `NEXORA-signed-release-apk` artifact. Prefer that signed APK for installs and future in-place updates using the same signing key.

## App configuration
- Application ID: `com.nexora.ai`
- Minimum Android: 7.0 (API 24)
- Compile SDK: 36
- Target SDK: 36
- App shell: `https://appassets.androidplatform.net/assets/www/index.html`
- JavaScript and DOM storage are enabled in WebView.
- The Supabase JavaScript SDK is bundled as `assets/www/vendor/supabase.js` for the native Android app.
- Supabase auth sessions use persistent local storage with automatic token refresh.
- Cleartext traffic, mixed content and arbitrary file access are disabled.
- User-selected document content URIs are supported through the Android file chooser.
- Launcher icon and platform splash screen resources are included.

## Features and service requirements
- Email/password authentication and phone SMS OTP are wired to Supabase Auth. SMS delivery requires an adult account holder to configure an approved SMS provider and may incur charges.
- Conversation history and memory are stored in Supabase with user-scoped policies.
- AI replies require the server-side `AI_API_KEY` secret and compatible provider endpoint/model settings in the `nexora-chat` Edge Function. Never put provider keys in the client.
- Hindi/English speech recognition and text-to-speech use services installed on the Android device.
- PDF extraction, AI document analysis, image analysis and OCR use the web UI, network-loaded processing libraries and configured AI provider.
- Research Studio opens external web search. It does not automatically scrape, ingest or cite search results; paste source material into the workspace for AI analysis.

## Validation boundary
CI checks the static site, Android resources, application ID, permissions and presence of the bundled web assets. A green build is not proof of real SMS delivery, configured AI provider, cross-user RLS isolation, live PDF/image processing, speech-service availability or crash-free behavior on a physical phone. Those require authorized account configuration and end-to-end Samsung device tests.

## Release signing
To sign a release bundle, an authorized repository owner must configure all four GitHub Actions repository secrets:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Do not commit a keystore or passwords to the repository or paste them into chat. The workflow validates keystore decoding, distinguishes an invalid store password/keystore from a missing alias without logging secret values, then builds and verifies the signed AAB. A signing configuration failure does not block the debug APK.

A Play Store release additionally requires the correct upload key, Play Console setup by an authorized adult account holder, privacy/data-safety declarations and real-device QA.
