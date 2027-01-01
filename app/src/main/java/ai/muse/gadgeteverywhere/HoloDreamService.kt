package ai.muse.gadgeteverywhere

import android.annotation.SuppressLint
import android.graphics.Color
import android.service.dreams.DreamService
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

/** Charging / Dock Screen Saver (Daydream) showing HoloTV AIO at full brightness. */
class HoloDreamService : DreamService() {
    companion object {
        private const val LAN_URL = "http://192.168.0.64:18080/?scene=transparent-tv&kiosk=1"
        private const val TAILSCALE_URL = "http://100.116.40.44:18080/?scene=transparent-tv&kiosk=1"
    }

    private var webView: WebView? = null
    private var triedFallback = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        isScreenBright = true

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?,
                ) {
                    if (request?.isForMainFrame == true && !triedFallback) {
                        triedFallback = true
                        view?.loadUrl(TAILSCALE_URL)
                    }
                }
            }
        }
        setContentView(webView)
        webView?.loadUrl(LAN_URL)
    }

    override fun onDetachedFromWindow() {
        webView?.destroy()
        webView = null
        super.onDetachedFromWindow()
    }
}
