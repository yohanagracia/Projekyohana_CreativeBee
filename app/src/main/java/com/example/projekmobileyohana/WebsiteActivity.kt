package com.example.projekmobileyohana

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class WebsiteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.title = "Website Creative Bee"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        webView.webViewClient = WebViewClient()

        webView.loadUrl("https://www.bing.com/search?q=creative+bee+by+carla")
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
