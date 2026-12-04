package com.tlcreativestudio.mogkeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
        }
        root.addView(TextView(this).apply {
            text = "MOG VIRTUAL KEYBOARD\nExperimental Version 1.0"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "\nRoman → Burmese/Arakanese Unicode\n\n1. Enable the keyboard in Android Settings.\n2. Select Mog Virtual Keyboard as your input method.\n3. Add your verified Romanization rules to the mapping database.\n"
            textSize = 16f
        })
        root.addView(Button(this).apply {
            text = "Enable Mog Keyboard"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Choose Mog Keyboard"
            setOnClickListener {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        })
        root.addView(TextView(this).apply {
            text = "\nMapping files are documented in the project folder. This prototype intentionally contains no guessed Mog spellings."
            textSize = 13f
        })
        setContentView(root)
    }
}
