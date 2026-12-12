package com.matrix.unfollower

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private val red = Color.rgb(190, 0, 25)
    private val white = Color.WHITE
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(18,18,18))
        }
        val title = TextView(this).apply {
            text = "MATRIX UNFOLLOWER"
            textSize = 25f; setTextColor(white); gravity = Gravity.CENTER
            setPadding(8, 18, 8, 22)
        }
        layout.addView(title)
        val subtitle = TextView(this).apply {
            text = "USER-CONTROLLED ACCOUNT MANAGER"
            textSize = 12f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        layout.addView(subtitle)
        fun button(label: String, action: () -> Unit) {
            val b = Button(this).apply {
                text = label; setTextColor(white); setBackgroundColor(red)
                textSize = 14f
            }
            layout.addView(b, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
            b.setOnClickListener { action() }
        }
        button("ENABLE ACCESSIBILITY SERVICE") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        button("OPEN CONTROL PANEL") {
            startActivity(Intent(this, ControlsActivity::class.java))
        }
        val note = TextView(this).apply {
            text = "\nPrivacy: This app does not ask for or store Instagram passwords. It does not run unattended bulk-unfollow actions. Review each action yourself."
            setTextColor(Color.LTGRAY); textSize = 13f
        }
        layout.addView(note)
        setContentView(ScrollView(this).apply { addView(layout) })
    }
}
