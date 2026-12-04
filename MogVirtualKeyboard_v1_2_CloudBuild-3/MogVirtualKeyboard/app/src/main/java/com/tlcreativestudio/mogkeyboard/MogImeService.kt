package com.tlcreativestudio.mogkeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MogImeService : InputMethodService() {
    private lateinit var transliterator: Transliterator
    private var romanBuffer = StringBuilder()
    private var suggestionMode = false
    private lateinit var status: TextView
    private lateinit var preview: TextView
    private lateinit var suggestions: LinearLayout

    override fun onCreate() {
        super.onCreate()
        transliterator = Transliterator(this)
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 5, 4, 5)
            setBackgroundColor(Color.rgb(235, 237, 242))
        }
        status = TextView(this).apply {
            text = "MOG  •  " + if (suggestionMode) "SUGGEST" else "AUTO"
            textSize = 12f; setTextColor(Color.DKGRAY); gravity = Gravity.CENTER
        }
        preview = TextView(this).apply {
            textSize = 20f; setTextColor(Color.BLACK); gravity = Gravity.CENTER
            setPadding(4, 8, 4, 8); text = "Roman input preview"
        }
        suggestions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        root.addView(status, rowParams())
        root.addView(preview, rowParams())
        root.addView(suggestions, rowParams())
        listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").forEach { line ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            line.forEach { ch -> row.addView(key(ch.toString()) { typeChar(ch) }, keyParams()) }
            if (line.startsWith("z")) {
                row.addView(key("⌫") { backspace() }, keyParams())
            }
            root.addView(row, rowParams())
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key("⇄") { suggestionMode = !suggestionMode; refresh() }, keyParams(1f))
        bottom.addView(key("EN") { commitBuffer(raw = true) }, keyParams(1f))
        bottom.addView(key("space") { typeChar(' ') }, keyParams(4f))
        bottom.addView(key("↵") { commitBuffer(); currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)) }, keyParams(1f))
        root.addView(bottom, rowParams())
        refresh()
        return root
    }

    private fun rowParams() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun keyParams(weight: Float = 1f) = LinearLayout.LayoutParams(0, 48, weight).apply { setMargins(2, 2, 2, 2) }
    private fun key(label: String, action: () -> Unit) = Button(this).apply {
        text = label; textSize = if (label.length > 1) 12f else 18f
        isAllCaps = false; setPadding(0, 0, 0, 0)
        setOnClickListener { action() }
    }

    private fun typeChar(c: Char) {
        if (c == ' ') { commitBuffer(); currentInputConnection?.commitText(" ", 1); return }
        romanBuffer.append(c)
        updateComposing()
    }
    private fun updateComposing() {
        val raw = romanBuffer.toString()
        val converted = transliterator.convert(raw)
        currentInputConnection?.setComposingText(if (suggestionMode) raw else converted, 1)
        refresh()
    }
    private fun backspace() {
        if (romanBuffer.isNotEmpty()) {
            romanBuffer.deleteCharAt(romanBuffer.length - 1)
            updateComposing()
        } else currentInputConnection?.deleteSurroundingText(1, 0)
    }
    private fun commitBuffer(raw: Boolean = false) {
        if (romanBuffer.isNotEmpty()) {
            currentInputConnection?.commitText(if (raw) romanBuffer.toString() else transliterator.convert(romanBuffer.toString()), 1)
            romanBuffer.clear()
        }
        refresh()
    }
    private fun refresh() {
        if (!::preview.isInitialized) return
        status.text = "MOG  •  " + if (suggestionMode) "SUGGESTION MODE" else "AUTO MODE"
        preview.text = if (romanBuffer.isEmpty()) "Type Roman letters" else
            romanBuffer.toString() + "   →   " + transliterator.convert(romanBuffer.toString())
        suggestions.removeAllViews()
        if (romanBuffer.isNotEmpty()) {
            transliterator.suggestions(romanBuffer.toString()).forEach { pair ->
                suggestions.addView(TextView(this).apply {
                    text = pair.second; textSize = 18f; setTextColor(Color.BLACK)
                    setPadding(10, 8, 10, 8)
                    setOnClickListener {
                        currentInputConnection?.commitText(pair.second, 1)
                        romanBuffer.clear(); refresh()
                    }
                })
            }
        }
    }
}
