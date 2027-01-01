package com.tiktokmanager

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private var accountCount = 0
    private var currentWebView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        accountCount = getPreferences(0)
            .getInt("account_count", 0)

        showAccounts()
    }

    private fun showAccounts() {
        currentWebView?.destroy()
        currentWebView = null

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 30, 20, 20)
        }

        val title = TextView(this).apply {
            text = "TikTok Manager Pro"
            textSize = 25f
            setPadding(0, 10, 0, 25)
        }

        root.addView(title)

        val addButton = Button(this).apply {
            text = "+ إضافة حساب جديد"
            setOnClickListener {
                if (accountCount >= 100) {
                    Toast.makeText(
                        this@MainActivity,
                        "وصلت إلى الحد الأقصى",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    accountCount++
                    getPreferences(0).edit()
                        .putInt("account_count", accountCount)
                        .apply()
                    showAccounts()
                }
            }
        }

        root.addView(addButton)

        for (i in 1..accountCount) {
            val accountId = i

            val button = Button(this).apply {
                text = "فتح حساب TikTok $accountId"
                setOnClickListener {
                    openAccount(accountId)
                }
            }

            root.addView(button)
        }

        setContentView(root)
    }

    private fun openAccount(id: Int) {
        try {
            currentWebView?.let {
                root.removeView(it)
                it.destroy()
            }

            val profileName = "tiktok_account_$id"

            val profile = ProfileStore.getInstance()
                .getOrCreateProfile(profileName)

            val webView = WebView(this)

            WebViewCompat.setProfile(webView, profileName)

            webView.settings.javaScriptEnabled = true
            webView.settings.domStorageEnabled = true
            webView.settings.loadsImagesAutomatically = true

            webView.webViewClient = WebViewClient()

            val backButton = Button(this).apply {
                text = "العودة إلى الحسابات"
                setOnClickListener {
                    showAccounts()
                }
            }

            root.removeAllViews()
            root.addView(backButton)

            root.addView(
                webView,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            )

            currentWebView = webView
            webView.loadUrl("https://www.tiktok.com/")

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "حدث خطأ: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onBackPressed() {
        val webView = currentWebView

        if (webView != null && webView.canGoBack()) {
            webView.goBack()
        } else {
            showAccounts()
        }
    }
}
