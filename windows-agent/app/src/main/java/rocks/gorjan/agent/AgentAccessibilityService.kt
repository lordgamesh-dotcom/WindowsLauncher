package rocks.gorjan.agent

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.accessibilityservice.GestureDescription.StrokeDescription
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Point
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** A clickable item on screen, and its name. */
data class Icon(val rect: Rect, val label: String)

/**
 * Finds the phone's clickable icons on screen, so the agent knows where it can play.
 *
 * It keeps only the rectangles of clickable items. It reads nothing typed, sends nothing out,
 * and ignores this app's own windows. The overlay reads [icons] to decide where to go.
 */
class AgentAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // The launcher's dock and its app grid live in windows of their own, so read every
        // window on screen rather than only the active one.
        val found = mutableListOf<Icon>()
        for (window in windows.orEmpty()) {
            val root = window.root ?: continue
            if (root.packageName != packageName) collect(root, found, depth = 0)
            root.recycle()
        }
        icons = found.take(MAX_ICONS)
    }

    private fun collect(node: AccessibilityNodeInfo, out: MutableList<Icon>, depth: Int) {
        if (depth > MAX_DEPTH || out.size >= MAX_ICONS) return
        if (node.isClickable || node.isLongClickable) {
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            val size = minOf(bounds.width(), bounds.height())
            val big = maxOf(bounds.width(), bounds.height())
            // Icon-sized: not a hairline divider, not the whole screen.
            if (size in MIN_ICON..MAX_ICON && big <= MAX_ICON * 2) out.add(Icon(bounds, labelOf(node, 0) ?: ""))
        }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                collect(child, out, depth + 1)
                child.recycle()
            }
        }
    }

    /** The item's name: its own text or description, or the first one found just inside it. */
    private fun labelOf(node: AccessibilityNodeInfo, depth: Int): String? {
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let { return it }
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { return it }
        if (depth >= 2) return null
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = labelOf(child, depth + 1)
            child.recycle()
            if (found != null) return found
        }
        return null
    }

    /**
     * Presses and holds an icon, drags it to [to], and lets go. A press that moves at once is
     * not a long press to a launcher, so the hold comes first, as its own gesture.
     */
    fun dragIcon(from: Rect, to: Point, onDone: (Boolean) -> Unit) {
        val fx = from.exactCenterX()
        val fy = from.exactCenterY()
        val hold = StrokeDescription(Path().apply { moveTo(fx, fy); lineTo(fx + 1f, fy) }, 0, HOLD_MS, true)
        val holdGesture = GestureDescription.Builder().addStroke(hold).build()
        dispatchGesture(holdGesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                val move = hold.continueStroke(
                    Path().apply { moveTo(fx + 1f, fy); lineTo(to.x.toFloat(), to.y.toFloat()) },
                    0, MOVE_MS, false
                )
                dispatchGesture(GestureDescription.Builder().addStroke(move).build(),
                    object : GestureResultCallback() {
                        override fun onCompleted(gestureDescription: GestureDescription?) = onDone(true)
                        override fun onCancelled(gestureDescription: GestureDescription?) = onDone(false)
                    }, null)
            }
            override fun onCancelled(gestureDescription: GestureDescription?) = onDone(false)
        }, null)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        /** The latest icon rectangles on screen. Read by the overlay service. */
        @Volatile
        var icons: List<Icon> = emptyList()

        /** The running service, so the overlay can ask it to drag an icon. */
        @Volatile
        var instance: AgentAccessibilityService? = null

        private const val HOLD_MS = 700L
        private const val MOVE_MS = 900L

        private const val MAX_ICONS = 120
        private const val MAX_DEPTH = 25
        private const val MIN_ICON = 60
        private const val MAX_ICON = 320
    }
}
