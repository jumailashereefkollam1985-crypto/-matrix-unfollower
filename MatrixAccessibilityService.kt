package com.matrix.unfollower

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class MatrixAccessibilityService : AccessibilityService() {
    companion object { var instance: MatrixAccessibilityService? = null }
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    override fun onDestroy() { if (instance === this) instance = null; super.onDestroy() }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun visibleLabels(): List<String> {
        val root = rootInActiveWindow ?: return emptyList()
        val found = mutableListOf<String>()
        collect(root, found)
        return found.distinct().take(30)
    }
    private fun collect(node: AccessibilityNodeInfo?, out: MutableList<String>) {
        if (node == null) return
        val label = (node.text ?: node.contentDescription)?.toString()?.trim().orEmpty()
        if (label.isNotBlank() && listOf("follow", "following", "unfollow", "remove").any { label.contains(it, true) }) out.add(label)
        for (i in 0 until node.childCount) collect(node.getChild(i), out)
    }
    fun scrollDown() = swipe(0.5f, 0.78f, 0.5f, 0.28f)
    fun scrollUp() = swipe(0.5f, 0.28f, 0.5f, 0.78f)
    private fun swipe(x1: Float, y1: Float, x2: Float, y2: Float) {
        val dm = resources.displayMetrics
        val path = Path().apply { moveTo(dm.widthPixels*x1, dm.heightPixels*y1); lineTo(dm.widthPixels*x2, dm.heightPixels*y2) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 350)).build()
        dispatchGesture(gesture, null, null)
    }
}
