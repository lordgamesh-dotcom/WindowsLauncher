package rocks.gorjan.agent

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Finds the phone's clickable icons on screen, so the agent knows where it can play.
 *
 * It keeps only the rectangles of clickable items. It reads nothing typed, sends nothing out,
 * and ignores this app's own windows. The overlay reads [icons] to decide where to go.
 */
class AgentAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // The launcher's dock and its app grid live in windows of their own, so read every
        // window on screen rather than only the active one.
        val found = mutableListOf<Rect>()
        for (window in windows.orEmpty()) {
            val root = window.root ?: continue
            if (root.packageName != packageName) collect(root, found, depth = 0)
            root.recycle()
        }
        icons = found.take(MAX_ICONS)
    }

    private fun collect(node: AccessibilityNodeInfo, out: MutableList<Rect>, depth: Int) {
        if (depth > MAX_DEPTH || out.size >= MAX_ICONS) return
        if (node.isClickable || node.isLongClickable) {
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            val size = minOf(bounds.width(), bounds.height())
            val big = maxOf(bounds.width(), bounds.height())
            // Icon-sized: not a hairline divider, not the whole screen.
            if (size in MIN_ICON..MAX_ICON && big <= MAX_ICON * 2) out.add(bounds)
        }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                collect(child, out, depth + 1)
                child.recycle()
            }
        }
    }

    override fun onInterrupt() = Unit

    companion object {
        /** The latest icon rectangles on screen. Read by the overlay service. */
        @Volatile
        var icons: List<Rect> = emptyList()

        private const val MAX_ICONS = 120
        private const val MAX_DEPTH = 25
        private const val MIN_ICON = 60
        private const val MAX_ICON = 320
    }
}
