package ai.muse.gadgeteverywhere

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

/** Fullscreen HoloCubic AIO / Home Gadget Hub WebView inside the native Muse app. */
class HoloTvActivity : Activity() {
    companion object {
        private const val LAN_URL = "http://192.168.0.64:18080/?scene=transparent-tv&kiosk=1"
        private const val TAILSCALE_URL = "http://100.116.40.44:18080/?scene=transparent-tv&kiosk=1"
    }

    private lateinit var webView: WebView
    private var triedFallback = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.apply { screenBrightness = 0.9f }
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )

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
        webView.loadUrl(LAN_URL)
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
