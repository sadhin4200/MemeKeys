package com.sadhin.memekeys

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** MemeKeys setup: enable keyboard, assign a meme sound to every alphabet. */
class MainActivity : Activity() {

    private var pendingLetter: String? = null
    private lateinit var listLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = GradientDrawable().apply {
                colors = intArrayOf(0xFF1E1B4B.toInt(), 0xFF4C1D95.toInt())
                orientation = GradientDrawable.Orientation.TL_BR
            }
        }
        root.addView(label("MemeKeys", 40f, true, 0xFFFACC15.toInt()))
        root.addView(label("Every alphabet, its own meme sound", 16f, false, Color.WHITE))
        root.addView(button("Enable MemeKeys Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(button("Switch Keyboard") {
            getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
        })
        root.addView(label("Tap a letter to assign its sound", 15f, true, 0xFFE9D5FF.toInt()))
        listLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(listLayout) },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(label("Developer: MD SADIQUL ISLAM", 12f, false, 0xFFC4B5FD.toInt()))
        setContentView(root)
        refreshList()
    }

    private fun refreshList() {
        listLayout.removeAllViews()
        for (letter in 'A'..'Z') {
            val name = letter.toString()
            val has = SoundStore.uriFor(this, name) != null
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(6), dp(10), dp(6))
            }
            row.addView(label(name, 22f, true, Color.WHITE),
                LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.WRAP_CONTENT))
            row.addView(label(if (has) "Meme sound set" else "Default note", 14f, false, 0xFFDDD6FE.toInt()),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(smallButton("▶") { SoundStore.play(this, name) })
            row.addView(smallButton(if (has) "Change" else "Assign") { pickSound(name) })
            if (has) row.addView(smallButton("Clear") {
                SoundStore.setUri(this, name, null); refreshList()
            })
            listLayout.addView(row)
        }
    }

    private fun pickSound(letter: String) {
        pendingLetter = letter
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, 42)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val letter = pendingLetter ?: return
        val uri: Uri = data?.data ?: return
        if (requestCode == 42 && resultCode == RESULT_OK) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            SoundStore.setUri(this, letter, uri.toString())
            SoundStore.play(this, letter)
            refreshList()
        }
        pendingLetter = null
    }

    private fun label(text: String, size: Float, bold: Boolean, color: Int) = TextView(this).apply {
        this.text = text; textSize = size; gravity = Gravity.CENTER; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(5), 0, dp(5))
    }

    private fun button(text: String, onClick: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 16f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            cornerRadius = dp(28).toFloat()
            colors = intArrayOf(0xFF7C3AED.toInt(), 0xFFDB2777.toInt())
            orientation = GradientDrawable.Orientation.LEFT_RIGHT
        }
        val p = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        p.setMargins(0, dp(8), 0, dp(8)); layoutParams = p
        setOnClickListener { onClick() }
    }

    private fun smallButton(text: String, onClick: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 13f; setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            cornerRadius = dp(18).toFloat(); setColor(0x44FFFFFF)
        }
        setOnClickListener { onClick() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
