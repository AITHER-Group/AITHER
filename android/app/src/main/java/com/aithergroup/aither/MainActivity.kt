package com.aithergroup.aither

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

const val APP_URL = "https://aither-pi.vercel.app/app"
val Bg = Color(0xFF090A0D)
val Accent = Color(0xFF8B83FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AitherWebApp() }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Composable
    fun AitherWebApp() {
        var progress by remember { mutableIntStateOf(0) }
        var debug by remember { mutableStateOf("demarrage...") }
        var webView by remember { mutableStateOf<WebView?>(null) }
        var fileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
        var pendingPermission by remember { mutableStateOf<PermissionRequest?>(null) }

        val fileLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
            fileCallback?.onReceiveValue(uris)
            fileCallback = null
        }

        val audioLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) pendingPermission?.grant(pendingPermission?.resources)
            else pendingPermission?.deny()
            pendingPermission = null
        }

        BackHandler {
            val wv = webView
            if (wv != null && wv.canGoBack()) wv.goBack() else finish()
        }

        Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
            Text(debug, color = Accent, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = Accent,
                    trackColor = Bg
                )
            }
            AndroidView(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(0xFF090A0D.toInt())
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            mediaPlaybackRequiresUserGesture = false
                            cacheMode = WebSettings.LOAD_NO_CACHE
                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            allowFileAccess = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            setSupportZoom(false)
                            userAgentString = userAgentString + " AITHER-Android"
                        }
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                                debug = "chargement: " + url
                            }
                            override fun onPageFinished(view: WebView, url: String) {
                                view.evaluateJavascript(
                                    "document.title + ' | corps:' + document.body.innerHTML.length + ' | texte:' + document.body.innerText.slice(0,80)"
                                ) { r -> debug = "fini: " + url + "\n" + r }
                            }
                            override fun onReceivedError(view: WebView, req: WebResourceRequest, err: WebResourceError) {
                                if (req.isForMainFrame) debug = "ERREUR " + err.errorCode + " " + err.description + " " + req.url
                            }
                            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, err: android.net.http.SslError) {
                                debug = "ERREUR SSL " + err.primaryError + " " + err.url
                                handler.cancel()
                            }
                            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                val url = request.url.toString()
                                if (url.startsWith("http://") || url.startsWith("https://")) return false
                                return try {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    true
                                } catch (e: Exception) { true }
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(msg: ConsoleMessage): Boolean {
                                if (msg.messageLevel() == ConsoleMessage.MessageLevel.ERROR)
                                    debug = "JS ERREUR: " + msg.message() + " ligne " + msg.lineNumber()
                                return true
                            }
                            override fun onProgressChanged(view: WebView, newProgress: Int) {
                                progress = newProgress
                            }
                            override fun onShowFileChooser(
                                view: WebView,
                                callback: ValueCallback<Array<Uri>>,
                                params: FileChooserParams
                            ): Boolean {
                                fileCallback?.onReceiveValue(null)
                                fileCallback = callback
                                return try {
                                    fileLauncher.launch(params.createIntent())
                                    true
                                } catch (e: Exception) {
                                    fileCallback = null
                                    false
                                }
                            }
                            override fun onPermissionRequest(request: PermissionRequest) {
                                val needsAudio = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                                if (needsAudio &&
                                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO)
                                    != PackageManager.PERMISSION_GRANTED
                                ) {
                                    pendingPermission = request
                                    audioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } else {
                                    request.grant(request.resources)
                                }
                            }
                        }
                        webView = this
                        loadUrl(APP_URL)
                    }
                }
            )
        }
    }
}
