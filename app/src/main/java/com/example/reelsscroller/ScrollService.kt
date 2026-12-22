package com.example.reelsscroller

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ScrollService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastProgress = 0f
    private var sawNearEnd = false
    private var lastSwipeTime = 0L

    private val checker = object : Runnable {
        override fun run() {
            checkProgress()
            handler.postDelayed(this, 300)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(checker)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(checker)
        super.onDestroy()
    }

    private fun checkProgress() {
        val root = rootInActiveWindow ?: return
        if (root.packageName != "com.instagram.android") return

        val progress = findProgress(root)
        if (progress < 0f) return

        // Bar lagbhag poori bhar gayi
        if (progress > 0.9f) {
            sawNearEnd = true
        }

        // Bar wapas shuru par aa gayi, matlab reel repeat hui
        if (sawNearEnd && progress < 0.3f && lastProgress > 0.6f) {
            val now = System.currentTimeMillis()
            if (now - lastSwipeTime > 1500) {
                swipeUp()
                lastSwipeTime = now
            }
            sawNearEnd = false
        }

        lastProgress = progress
    }

    // Progress bar dhundta hai aur 0 se 1 ke beech ka number deta hai
    private fun findProgress(node: AccessibilityNodeInfo?): Float {
        if (node == null) return -1f

        val range = node.rangeInfo
        if (range != null) {
            val span = range.max - range.min
            if (span > 0f) {
                return (range.current - range.min) / span
            }
        }

        val className = node.className?.toString() ?: ""
        if (className.contains("ProgressBar") || className.contains("SeekBar")) {
            val r = node.rangeInfo
            if (r != null && r.max > r.min) {
                return (r.current - r.min) / (r.max - r.min)
            }
        }

        for (i in 0 until node.childCount) {
            val p = findProgress(node.getChild(i))
            if (p >= 0f) return p
        }
        return -1f
    }

    private fun swipeUp() {
        val bounds = Rect()
        rootInActiveWindow?.getBoundsInScreen(bounds)
        val w = if (bounds.width() > 0) bounds.width() else 1080
        val h = if (bounds.height() > 0) bounds.height() else 2200

        val path = Path().apply {
            moveTo(w / 2f, h * 0.75f)
            lineTo(w / 2f, h * 0.25f)
        }

        val stroke = GestureDescription.StrokeDescription(path, 0, 250)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }
}
