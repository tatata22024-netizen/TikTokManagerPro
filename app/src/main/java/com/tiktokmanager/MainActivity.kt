
package com.tiktokmanager

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import org.json.JSONArray

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private val accounts = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadAccounts()
        showAccounts()
    }

    private fun loadAccounts() {
        val data = getPreferences(0)
            .getString("accounts", "[]") ?: "[]"

        val array = JSONArray(data)
        accounts.clear()

        for (i in 0 until array.length()) {
            accounts.add(array.getString(i))
        }
    }

    private fun saveAccounts() {
        val array = JSONArray()
        accounts.forEach { array.put(it) }

        getPreferences(0).edit()
            .putString("accounts", array.toString())
            .apply()
    }

    private fun showAccounts() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 20)
        }

        val title = TextView(this).apply {
            text = "TikTok Manager Pro"
            textSize = 26f
            gravity = Gravity.CENTER
            setPadding(0, 15, 0, 25)
        }
        root.addView(title)

        val add = Button(this).apply {
            text = "+ إضافة حساب"
            setOnClickListener { addAccount() }
        }
        root.addView(add)

        val users = Button(this).apply {
            text = "إدارة مستخدمي أندرويد"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_SETTINGS)
                )
                Toast.makeText(
                    this@MainActivity,
                    "من الإعدادات ابحث عن المستخدمون المتعددون",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        root.addView(users)

        val note = TextView(this).apply {
            text = "ملاحظة: كل حساب يحتاج إلى ملف مستخدم أندرويد مستقل وتثبيت TikTok وتسجيل الدخول داخله."
            textSize = 14f
            setPadding(8, 15, 8, 15)
        }
        root.addView(note)

        accounts.forEachIndexed { index, name ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(8, 8, 8, 8)
            }

            val label = TextView(this).apply {
                text = "الحساب ${index + 1}: $name"
                textSize = 18f
            }
            item.addView(label)

            val open = Button(this).apply {
                text = "فتح TikTok"
                setOnClickListener { openTikTok() }
            }
            item.addView(open)

            val rename = Button(this).apply {
                text = "تغيير الاسم"
                setOnClickListener { renameAccount(index) }
            }
            item.addView(rename)

            val delete = Button(this).apply {
                text = "حذف من القائمة"
                setOnClickListener {
                    accounts.removeAt(index)
                    saveAccounts()
                    showAccounts()
                }
            }
            item.addView(delete)

            root.addView(item)
        }

        setContentView(root)
    }

    private fun addAccount() {
        val input = EditText(this).apply {
            hint = "اسم الحساب أو المستخدم"
        }

        AlertDialogBuilder(input) {
            val name = input.text.toString().trim()
            if (name.isNotEmpty()) {
                accounts.add(name)
                saveAccounts()
                showAccounts()
            }
        }
    }

    private fun renameAccount(index: Int) {
        val input = EditText(this).apply {
            setText(accounts[index])
        }

        AlertDialogBuilder(input) {
            val name = input.text.toString().trim()
            if (name.isNotEmpty()) {
                accounts[index] = name
                saveAccounts()
                showAccounts()
            }
        }
    }

    private fun AlertDialogBuilder(
        input: EditText,
        onSave: () -> Unit
    ) {
        android.app.AlertDialog.Builder(this)
            .setTitle("اسم الحساب")
            .setView(input)
            .setPositiveButton("حفظ") { _, _ -> onSave() }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun openTikTok() {
        val packages = listOf(
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill"
        )

        for (packageName in packages) {
            val launch = packageManager
                .getLaunchIntentForPackage(packageName)

            if (launch != null) {
                startActivity(launch)
                return
            }
        }

        startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.tiktok.com/")
            )
        )
    }
}
