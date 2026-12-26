package com.omnichat.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var webContainer: FrameLayout
    private lateinit var bottomNav: BottomNavigationView
    private val webViews = mutableMapOf<Int, WebView>()
    private var activeTabId: Int = R.id.nav_whatsapp

    private val desktopUserAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
    private val mobileUserAgent =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36"

    private val platformUrls = mapOf(
        R.id.nav_whatsapp to "https://whatsapp.com",
        R.id.nav_telegram to "https://telegram.org",
        R.id.nav_instagram to "https://instagram.com",
        R.id.nav_messenger to "https://messenger.com",
        R.id.nav_twitter to "https://x.com"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webContainer = findViewById(R.id.web_container)
        bottomNav = findViewById(R.id.bottom_nav)

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
        }

        switchTab(R.id.nav_whatsapp)

        bottomNav.setOnItemSelectedListener { item ->
            switchTab(item.itemId)
            true
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentWebView = webViews[activeTabId]
                if (currentWebView != null && currentWebView.canGoBack()) {
                    currentWebView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun switchTab(tabId: Int) {
        activeTabId = tabId
        val targetWebView = webViews.getOrPut(tabId) {
            createPlatformWebView(tabId).also { wv ->
                webContainer.addView(wv)
                wv.loadUrl(platformUrls[tabId] ?: "https://whatsapp.com")
            }
        }

        webViews.forEach { (id, wv) ->
            wv.visibility = if (id == tabId) View.VISIBLE else View.GONE
        }
        targetWebView.requestFocus()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createPlatformWebView(tabId: Int): WebView {
        return WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )

            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false

                userAgentString = if (tabId == R.id.nav_whatsapp || tabId == R.id.nav_messenger) {
                    desktopUserAgent
                } else {
                    mobileUserAgent
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    CookieManager.getInstance().flush()
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.grant(request.resources)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush()
    }
}
