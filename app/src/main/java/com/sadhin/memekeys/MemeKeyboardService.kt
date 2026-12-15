package com.sadhin.memekeys

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** MemeKeys: a normal keyboard, every alphabet plays its own sound. */
class MemeKeyboardService : InputMethodService() {

    private var shift = false
    private var numbers = false

    override fun onCreateInputView(): View = buildKeyboard()

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(8), dp(6), dp(8))
            background = GradientDrawable().apply {
                colors = intArrayOf(0xFF1E1B4B.toInt(), 0xFF312E81.toInt())
                orientation = GradientDrawable.Orientation.TOP_BOTTOM
            }
        }
        val rows = if (numbers) listOf("1234567890", "-/:;()$&@\"", ".,?!'") 
                   else listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        rows.forEachIndexed { index, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            if (index == 2 && !numbers) line.addView(key("⇧", "SHIFT"), params(1.5f))
            for (ch in row) line.addView(key(ch.toString()), params(1f))
            if (index == 2) line.addView(key("⌫", "BACKSPACE"), params(1.5f))
            root.addView(line)
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key(if (numbers) "ABC" else "123", "NUMBERS"), params(1.6f))
        bottom.addView(key(",", ","), params(1f))
        bottom.addView(key("SPACE"), params(4.5f))
        bottom.addView(key(".", "."), params(1f))
        bottom.addView(key("⏎", "ENTER"), params(1.6f))
        root.addView(bottom)
        return root
    }

    private fun params(weight: Float) = LinearLayout.LayoutParams(0, dp(56), weight).apply {
        setMargins(dp(3), dp(3), dp(3), dp(3))
    }

    private fun key(label: String, id: String = label): TextView = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = if (label.length > 1) 14f else 19f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            cornerRadius = dp(12).toFloat()
            setColor(0x33FFFFFF)
            setStroke(dp(1), 0x55FFFFFF)
        }
        setOnClickListener { onKey(id) }
    }

    private fun onKey(key: String) {
        val ic = currentInputConnection ?: return
        when (key) {
            "SPACE" -> { ic.commitText(" ", 1); SoundStore.play(this, "SPACE") }
            "BACKSPACE" -> ic.deleteSurroundingText(1, 0)
            "ENTER" -> ic.commitText("\n", 1)
            "SHIFT" -> shift = !shift
            "NUMBERS" -> { numbers = !numbers; setInputView(buildKeyboard()) }
            else -> {
                val text = if (shift) key.uppercase() else key.lowercase()
                ic.commitText(text, 1)
                SoundStore.play(this, key)
                if (shift) shift = false
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
