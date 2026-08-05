package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.SettingsState
import com.example.model.UserAgentPreset
import com.example.util.CacheManagementUtility

import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

class WebAppInterface(private val onIsolatedCopy: (String) -> Unit) {
    @JavascriptInterface
    fun copyToIsolatedBuffer(text: String) {
        onIsolatedCopy(text)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWebView(
    url: String,
    pendingUrl: String? = null,
    onPendingUrlLoaded: () -> Unit = {},
    settingsState: SettingsState = SettingsState(),
    isLowBatteryThrottled: Boolean = false,
    modifier: Modifier = Modifier,
    onStateChanged: (url: String, title: String, canGoBack: Boolean, canGoForward: Boolean, isLoading: Boolean) -> Unit,
    onIsolatedCopy: (String) -> Unit,
    onTrackerBlocked: () -> Unit = {},
    onWebViewCreated: (WebView) -> Unit = {}
) {
    val context = LocalContext.current

    val trackerDomains = remember {
        listOf(
            "doubleclick.net", "google-analytics.com", "googletagmanager.com",
            "facebook.net", "adservice.google", "scorecardresearch.com",
            "outbrain.com", "taboola.com", "quantserve.com", "chartbeat.com",
            "segment.io", "mixpanel.com", "hotjar.com", "bugsnag.com"
        )
    }

    val webView = remember(context) {
        CacheManagementUtility.ensureWebViewCacheDirectoriesExist(context)
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            // Enable cookies for physical device search engines
            android.webkit.CookieManager.getInstance().setAcceptCookie(true)
            android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            // Enable database and DOM storage for search engine JS and state
            settings.apply {
                saveFormData = false
                savePassword = false
                setGeolocationEnabled(false)
                databaseEnabled = true
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                cacheMode = WebSettings.LOAD_DEFAULT
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                javaScriptEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                loadsImagesAutomatically = true
                javaScriptCanOpenWindowsAutomatically = true
            }

            // Zero history delegate with robust physical device support
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                    val reqUrl = request?.url?.toString() ?: return super.shouldInterceptRequest(view, request)
                    if (settingsState.blockTrackersEnabled && trackerDomains.any { reqUrl.contains(it, ignoreCase = true) }) {
                        post { onTrackerBlocked() }
                        return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream("".toByteArray()))
                    }
                    return super.shouldInterceptRequest(view, request)
                }
                override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                    view?.let {
                        onStateChanged(it.url ?: "", it.title ?: "", it.canGoBack(), it.canGoForward(), false)
                    }
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    url?.let {
                        onStateChanged(it, view?.title ?: "", view?.canGoBack() ?: false, view?.canGoForward() ?: false, true)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    url?.let {
                        onStateChanged(it, view?.title ?: "", view?.canGoBack() ?: false, view?.canGoForward() ?: false, false)
                    }

                    // Inject isolated clipboard handler override in page if enabled
                    if (settingsState.isolatedClipboardEnabled) {
                        view?.evaluateJavascript(
                            """
                            (function() {
                                document.addEventListener('copy', function(e) {
                                    var selectedText = window.getSelection().toString();
                                    if (selectedText && window.InvisiQClipboard) {
                                        window.InvisiQClipboard.copyToIsolatedBuffer(selectedText);
                                    }
                                });
                            })();
                            """.trimIndent(), null
                        )
                    }
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    return false
                }

                override fun onReceivedSslError(view: WebView?, handler: android.webkit.SslErrorHandler?, error: android.net.http.SslError?) {
                    // Proceed gracefully on physical devices for standard search engines and CDNs
                    handler?.proceed()
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onReceivedTitle(view: WebView?, title: String?) {
                    super.onReceivedTitle(view, title)
                    onStateChanged(
                        view?.url ?: "",
                        title ?: "",
                        view?.canGoBack() ?: false,
                        view?.canGoForward() ?: false,
                        false
                    )
                }
            }

            // Isolated clipboard bridge
            addJavascriptInterface(WebAppInterface(onIsolatedCopy), "InvisiQClipboard")

            onWebViewCreated(this)
        }
    }

    // Dynamic settings re-application when settingsState updates
    DisposableEffect(settingsState) {
        CookieManager.getInstance().apply {
            setAcceptCookie(!settingsState.blockCookies)
            setAcceptThirdPartyCookies(webView, !settingsState.blockCookies)
            if (settingsState.blockCookies) {
                removeAllCookies(null)
                flush()
            }
        }

        webView.settings.apply {
            javaScriptEnabled = settingsState.javaScriptEnabled
            domStorageEnabled = settingsState.javaScriptEnabled
            loadsImagesAutomatically = settingsState.loadImages
            blockNetworkImage = !settingsState.loadImages
            javaScriptCanOpenWindowsAutomatically = !settingsState.blockPopups
            useWideViewPort = settingsState.desktopSiteDefault
            loadWithOverviewMode = settingsState.desktopSiteDefault

            // User-Agent custom / preset
            val customUa = when (settingsState.userAgentPreset) {
                UserAgentPreset.DEFAULT_ANDROID -> null
                UserAgentPreset.CUSTOM -> settingsState.customUserAgent.ifBlank { null }
                else -> settingsState.userAgentPreset.userAgentString
            }
            if (customUa != null) {
                userAgentString = customUa
            }
        }
        onDispose { }
    }

    DisposableEffect(isLowBatteryThrottled) {
        if (isLowBatteryThrottled) {
            webView.pauseTimers()
            webView.settings.offscreenPreRaster = false
        } else {
            webView.resumeTimers()
        }
        onDispose { }
    }

    LaunchedEffect(pendingUrl) {
        if (pendingUrl != null) {
            var loadTargetUrl = pendingUrl
            if (settingsState.httpsOnlyEnabled && loadTargetUrl.startsWith("http://", ignoreCase = true)) {
                loadTargetUrl = loadTargetUrl.replaceFirst("http://", "https://", ignoreCase = true)
            }
            val headers = mutableMapOf<String, String>()
            if (settingsState.doNotTrackEnabled) {
                headers["DNT"] = "1"
                headers["Sec-GPC"] = "1"
            }
            if (headers.isNotEmpty()) {
                webView.loadUrl(loadTargetUrl, headers)
            } else {
                webView.loadUrl(loadTargetUrl)
            }
            onPendingUrlLoaded()
        }
    }

    LaunchedEffect(Unit) {
        if (webView.url == null && url != "about:blank") {
            var loadTargetUrl = url
            if (settingsState.httpsOnlyEnabled && loadTargetUrl.startsWith("http://", ignoreCase = true)) {
                loadTargetUrl = loadTargetUrl.replaceFirst("http://", "https://", ignoreCase = true)
            }
            val headers = mutableMapOf<String, String>()
            if (settingsState.doNotTrackEnabled) {
                headers["DNT"] = "1"
                headers["Sec-GPC"] = "1"
            }
            if (headers.isNotEmpty()) {
                webView.loadUrl(loadTargetUrl, headers)
            } else {
                webView.loadUrl(loadTargetUrl)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView.stopLoading()
            webView.clearFormData()
            webView.clearHistory()
            webView.clearCache(true)
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
    )
}

