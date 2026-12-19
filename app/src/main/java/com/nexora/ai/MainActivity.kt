package com.nexora.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeechLanguage = "hi-IN"
    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null

    companion object {
        private const val TRUSTED_HOST = "projectmy929-commits.github.io"
        private const val AUDIO_PERMISSION_REQUEST = 4101
        private const val FILE_CHOOSER_REQUEST = 4102
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        CookieManagerCompat.acceptCookies()
        textToSpeech = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }

        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                allowFileAccess = false
                // WebView needs content URI access for files explicitly selected by the user.
                allowContentAccess = true
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                mediaPlaybackRequiresUserGesture = true
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    if (uri.scheme == "https" && uri.host == TRUSTED_HOST && (uri.path == "/NEXORA" || uri.path?.startsWith("/NEXORA/") == true)) return false
                    if (uri.scheme == "https" || uri.scheme == "http") {
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    }
                    return true
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    view: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?
                ): Boolean {
                    if (callback == null || params == null) return false
                    fileChooserCallback?.onReceiveValue(null)
                    fileChooserCallback = callback
                    return try {
                        startActivityForResult(params.createIntent(), FILE_CHOOSER_REQUEST)
                        true
                    } catch (_: Exception) {
                        fileChooserCallback = null
                        callback.onReceiveValue(null)
                        false
                    }
                }
            }
            addJavascriptInterface(NexoraVoiceBridge(), "NexoraVoice")
        }

        setContentView(webView)
        if (savedInstanceState == null) {
            webView.loadUrl("https://projectmy929-commits.github.io/NEXORA/")
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun startSpeechRecognition(languageTag: String) {
        pendingSpeechLanguage = if (languageTag == "en-IN") "en-IN" else "hi-IN"
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), AUDIO_PERMISSION_REQUEST)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            dispatchVoiceStatus("इस डिवाइस पर Speech Recognition उपलब्ध नहीं है।")
            return
        }

        runCatching {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) =
                        dispatchVoiceStatus("सुन रहा हूँ… अब बोलें।")

                    override fun onBeginningOfSpeech() =
                        dispatchVoiceStatus("आपकी आवाज़ सुन रहा हूँ…")

                    override fun onEndOfSpeech() =
                        dispatchVoiceStatus("आवाज़ समझी जा रही है…")

                    override fun onResults(results: Bundle?) {
                        val spoken = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            .orEmpty()
                        if (spoken.isNotBlank()) {
                            dispatchVoiceResult(spoken)
                            dispatchVoiceStatus("आवाज़ का टेक्स्ट तैयार है। Send दबाकर भेजें।")
                        } else {
                            dispatchVoiceStatus("आवाज़ समझ नहीं आई। फिर कोशिश करें।")
                        }
                    }

                    override fun onError(error: Int) {
                        dispatchVoiceStatus("Voice recognition error ($error). दोबारा कोशिश करें।")
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onPartialResults(partialResults: Bundle?) = Unit
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, pendingSpeechLanguage)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, pendingSpeechLanguage)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_PROMPT, if (pendingSpeechLanguage == "en-IN") "Speak your message" else "अपना संदेश बोलें")
            }
            dispatchVoiceStatus("माइक्रोफोन शुरू हो रहा है…")
            speechRecognizer?.startListening(intent)
        }.onFailure {
            dispatchVoiceStatus("Voice शुरू नहीं हो पाया: ${it.message ?: "unknown error"}")
        }
    }

    private fun stopSpeechRecognition() {
        runCatching { speechRecognizer?.stopListening() }
        dispatchVoiceStatus("Voice input रोका गया।")
    }

    private fun speakText(text: String, languageTag: String) {
        if (!ttsReady || text.isBlank()) {
            dispatchVoiceStatus("Text-to-Speech अभी तैयार नहीं है।")
            return
        }
        val locale = if (languageTag == "en-IN") Locale("en", "IN") else Locale("hi", "IN")
        val languageResult = textToSpeech?.setLanguage(locale) ?: TextToSpeech.ERROR
        if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            dispatchVoiceStatus("चुनी गई आवाज़ इस डिवाइस पर उपलब्ध नहीं है।")
            return
        }
        textToSpeech?.stop()
        val chunks = text.take(12000).chunked(3000)
        chunks.forEachIndexed { index, chunk ->
            textToSpeech?.speak(
                chunk,
                if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                "nexora-tts-$index"
            )
        }
        dispatchVoiceStatus("जवाब डिवाइस पर पढ़ा जा रहा है।")
    }

    private fun dispatchVoiceStatus(message: String) {
        if (!this::webView.isInitialized) return
        runOnUiThread {
            webView.evaluateJavascript(
                "window.nexoraVoiceStatus && window.nexoraVoiceStatus(${JSONObject.quote(message)})",
                null
            )
        }
    }

    private fun dispatchVoiceResult(text: String) {
        if (!this::webView.isInitialized) return
        runOnUiThread {
            webView.evaluateJavascript(
                "window.nexoraVoiceResult && window.nexoraVoiceResult(${JSONObject.quote(text)})",
                null
            )
        }
    }

    private inner class NexoraVoiceBridge {
        @JavascriptInterface
        fun startListening(languageTag: String?) {
            runOnUiThread { startSpeechRecognition(languageTag ?: "hi-IN") }
        }

        @JavascriptInterface
        fun stopListening() {
            runOnUiThread { stopSpeechRecognition() }
        }

        @JavascriptInterface
        fun speak(text: String?, languageTag: String?) {
            runOnUiThread { speakText(text.orEmpty(), languageTag ?: "hi-IN") }
        }

        @JavascriptInterface
        fun stopSpeaking() {
            runOnUiThread {
                textToSpeech?.stop()
                dispatchVoiceStatus("आवाज़ रोक दी गई।")
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == AUDIO_PERMISSION_REQUEST) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
                startSpeechRecognition(pendingSpeechLanguage)
            } else {
                dispatchVoiceStatus("Microphone permission नहीं मिली। Android Settings में अनुमति दें।")
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == FILE_CHOOSER_REQUEST) {
            val callback = fileChooserCallback
            fileChooserCallback = null
            callback?.onReceiveValue(
                if (resultCode == RESULT_OK) WebChromeClient.FileChooserParams.parseResult(resultCode, data)
                else null
            )
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onPause() {
        speechRecognizer?.cancel()
        textToSpeech?.stop()
        super.onPause()
    }

    override fun onDestroy() {
        fileChooserCallback?.onReceiveValue(null)
        fileChooserCallback = null
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        if (this::webView.isInitialized) {
            webView.stopLoading()
            webView.removeJavascriptInterface("NexoraVoice")
            webView.destroy()
        }
        super.onDestroy()
    }

    private object CookieManagerCompat {
        fun acceptCookies() {
            android.webkit.CookieManager.getInstance().setAcceptCookie(true)
        }
    }
}
