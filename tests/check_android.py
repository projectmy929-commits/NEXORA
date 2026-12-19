from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
settings = (ROOT / "settings.gradle").read_text(encoding="utf-8")
gradle = (ROOT / "app/build.gradle").read_text(encoding="utf-8")
manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
main = (ROOT / "app/src/main/java/com/nexora/ai/MainActivity.kt").read_text(encoding="utf-8")
styles = (ROOT / "app/src/main/res/values/styles.xml").read_text(encoding="utf-8")
styles_v31 = (ROOT / "app/src/main/res/values-v31/styles.xml").read_text(encoding="utf-8")

assert "applicationId 'com.nexora.ai'" in gradle
assert "versionCode 3" in gradle
assert "versionName '1.2'" in gradle
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
assert "gradle assembleRelease" in workflow
assert "NEXORA-signed-release-apk" in workflow
assert "apksigner" in workflow
assert re.search(r"minSdk\s+24", gradle)
assert "androidx.webkit:webkit:1.18.0" in gradle
assert settings.count("maven-central.storage-download.googleapis.com/maven2/") == 2
assert "syncNexoraWebAssets" in gradle
assert "from(rootProject.file('vendor/supabase.js'))" in gradle
assert (ROOT / "package.json").is_file()
assert (ROOT / "web/supabase-entry.js").is_file()
package = (ROOT / "package.json").read_text(encoding="utf-8")
assert '"@supabase/supabase-js": "2.57.0"' in package
assert "npm run build:supabase" in (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
for asset in ("index.html", "manifest.webmanifest", "sw.js", "icon.svg"):
    assert f"include '{asset}'" in gradle, f"Missing bundled web asset: {asset}"

assert 'android:icon="@mipmap/ic_launcher"' in manifest
assert 'android:roundIcon="@mipmap/ic_launcher_round"' in manifest
assert 'android:theme="@style/AppTheme.Starting"' in manifest
assert 'android.permission.INTERNET' in manifest
assert 'android.permission.RECORD_AUDIO' in manifest
assert 'android:usesCleartextTraffic="false"' in manifest

assert "WebViewAssetLoader.Builder()" in main
assert 'addPathHandler("/assets/"' in main
assert "https://appassets.androidplatform.net/assets/www/index.html" in main
assert 'addJavascriptInterface(NexoraBridge(), "NexoraVoice")' in main
assert 'addJavascriptInterface(NexoraBrowserBridge(), "NexoraBrowser")' in main
assert "fun openSearch(query: String?)" in main
assert "SpeechRecognizer.createSpeechRecognizer(this)" in main
assert "TextToSpeech(this)" in main
assert "onShowFileChooser" in main
assert "allowFileAccess = false" in main
assert "allowContentAccess = true" in main

assert "AppTheme.Starting" in styles
assert "nexora_splash" in styles
assert "windowSplashScreenBackground" in styles_v31
assert "windowSplashScreenAnimatedIcon" in styles_v31

for path in (
    "app/src/main/res/values/colors.xml",
    "app/src/main/res/drawable/ic_nexora_logo.xml",
    "app/src/main/res/drawable/ic_nexora_foreground.xml",
    "app/src/main/res/drawable/nexora_splash.xml",
    "app/src/main/res/mipmap-anydpi/ic_launcher.xml",
    "app/src/main/res/mipmap-anydpi/ic_launcher_round.xml",
    "app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml",
    "app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml",
):
    assert (ROOT / path).is_file(), f"Missing Android resource: {path}"

print("PASS: Android configuration, asset packaging, icon, splash, native bridges and required permissions.")
