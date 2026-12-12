package com.matrix.unfollower

import android.app.Activity
import android.os.Bundle
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import android.app.AlertDialog

class ControlsActivity : Activity() {
    private var status = "STOPPED"
    private var selected = 0
    private var progress = 0
    private lateinit var statusView: TextView
    private lateinit var progressView: TextView
    private val red = Color.rgb(190, 0, 25)
    private val prefs by lazy { getSharedPreferences("matrix", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18,18,18,18)
            setBackgroundColor(Color.rgb(18,18,18))
        }
        fun text(t: String, size: Float = 16f): TextView = TextView(this).apply {
            text = t; textSize = size; setTextColor(Color.WHITE); setPadding(4,10,4,10)
        }
        root.addView(text("MATRIX CONTROL PANEL", 23f))
        statusView = text("Status: $status")
        root.addView(statusView)
        progress = prefs.getInt("progress", 0)
        progressView = text("Confirmed actions: $progress")
        root.addView(progressView)

        fun btn(label: String, action: () -> Unit) {
            root.addView(Button(this).apply {
                text = label; setTextColor(Color.WHITE); setBackgroundColor(red)
                setOnClickListener { action() }
            }, LinearLayout.LayoutParams(-1,-2).apply { topMargin = 6 })
        }
        btn("START") { status = "READY — waiting for your action"; refresh() }
        btn("PAUSE") { status = "PAUSED"; refresh() }
        btn("RESUME") { status = "READY — waiting for your action"; refresh() }
        btn("STOP") { status = "STOPPED"; refresh() }
        btn("SCROLL DOWN") { MatrixAccessibilityService.instance?.scrollDown() ?: toast("Enable the accessibility service first.") }
        btn("SCROLL UP") { MatrixAccessibilityService.instance?.scrollUp() ?: toast("Enable the accessibility service first.") }
        btn("FIND VISIBLE FOLLOWING / UNFOLLOW LABELS") {
            val labels = MatrixAccessibilityService.instance?.visibleLabels()
            AlertDialog.Builder(this).setTitle("Visible labels")
                .setMessage(if (labels.isNullOrEmpty()) "No matching visible labels found. Open the relevant screen and try again." else labels.joinToString("\n"))
                .setPositiveButton("OK", null).show()
        }
        btn("SAVE CURRENT PROGRESS") { prefs.edit().putInt("progress", progress).apply(); toast("Progress saved on this device.") }
        btn("ADD ONE CONFIRMED ACTION") {
            AlertDialog.Builder(this).setTitle("Confirm progress")
                .setMessage("Have you personally completed and checked one account action?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Yes") { _, _ -> progress++; prefs.edit().putInt("progress", progress).apply(); refresh() }
                .show()
        }
        btn("COORDINATE SLOTS (25)") {
            val names = (1..25).joinToString("\n") { "Slot $it — reserved for your own notes" }
            AlertDialog.Builder(this).setTitle("25 local coordinate slots").setMessage(names).setPositiveButton("Close", null).show()
        }
        root.addView(text("\nNo automatic clicking loop. Any tap must be individually reviewed and confirmed by you.", 12f))
        setContentView(ScrollView(this).apply { addView(root) })
    }
    private fun refresh() { statusView.text = "Status: $status"; progressView.text = "Confirmed actions: $progress" }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
