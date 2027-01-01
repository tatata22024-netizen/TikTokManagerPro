
package com.tiktokmanager

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private var accountCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        accountCount = getPreferences(0)
            .getInt("account_count", 0)

        showAccounts()
    }

    private fun showAccounts() {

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
                    openTikTok(accountId)
                }
            }

            root.addView(button)
        }

        setContentView(root)
    }

    private fun openTikTok(accountId: Int) {

        val packages = listOf(
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill"
        )

        try {

            for (packageName in packages) {

                val launchIntent =
                    packageManager.getLaunchIntentForPackage(packageName)

                if (launchIntent != null) {

                    Toast.makeText(
                        this,
                        "فتح تطبيق TikTok للحساب $accountId",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(launchIntent)
                    return
                }
            }

            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.tiktok.com/")
            )

            startActivity(browserIntent)

            Toast.makeText(
                this,
                "لم يتم العثور على تطبيق TikTok",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "حدث خطأ: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onBackPressed() {
        showAccounts()
    }
}
