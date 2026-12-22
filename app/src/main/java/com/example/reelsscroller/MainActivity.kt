package com.example.reelsscroller

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val description = TextView(this).apply {
            this.text = "1. Neeche button dabao.\n2. Reels Scroller ko chalu karo.\n3. Instagram Reels kholo. Ye apne aap scroll karega."
            textSize = 18f
        }

        val button = Button(this).apply {
            text = "Accessibility Settings kholo"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        layout.addView(description)
        layout.addView(button)
        setContentView(layout)
    }
}
