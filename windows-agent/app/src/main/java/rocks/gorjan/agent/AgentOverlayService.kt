package rocks.gorjan.agent

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast

/**
 * Keeps the desktop agent floating over every other app, on top of the phone's normal screen.
 *
 * It runs as a foreground service, because a window drawn over other apps is only allowed to
 * stay while the user can see that something is running (the notification says so), and it
 * needs the "display over other apps" permission, which only the user can grant.
 */
class AgentOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var root: FrameLayout? = null
    private var agentView: AgentView? = null
    private var chat: AgentChatPanel? = null
    private var chatParams: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startAsForeground()
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, R.string.overlay_permission_missing, Toast.LENGTH_LONG).show()
            stopSelf()
            return
        }
        showAgent()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        agentView?.savePosition()
        agentView?.destroy()
        chat?.let { windowManager?.removeView(it) }
        root?.let { windowManager?.removeView(it) }
        root = null
        agentView = null
        chat = null
        super.onDestroy()
    }

    private fun showAgent() {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val view = AgentView(this).apply {
            setCurrentAgent(AgentSelection.current(this@AgentOverlayService))
            // The agent's own default placement assumes a full-screen parent. Here the
            // window is only as big as the agent, so start it in the window's corner and
            // let a saved position (set by the user dragging it) take over.
            x = 0f
            y = 0f
            restorePosition()
            onAgentTapped = { _, _, _, _, _ -> toggleChat() }
            onAgentLongPress = { _, _, _ ->
                Toast.makeText(this@AgentOverlayService, R.string.agent_hint, Toast.LENGTH_SHORT).show()
            }
        }
        agentView = view

        val holder = FrameLayout(this).apply { addView(view) }
        root = holder
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        wm.addView(holder, params)
    }

    /**
     * The chat is its own window, placed beside the agent each time it opens. It takes focus
     * only while it is open, because the text box needs the keyboard; closing it gives focus
     * back to whatever app the user was in.
     */
    private fun toggleChat() {
        if (chat != null) {
            closeChat()
        } else {
            openChat()
        }
    }

    private fun openChat() {
        val view = agentView ?: return
        val wm = windowManager ?: return
        val location = IntArray(2)
        view.getLocationOnScreen(location)

        val panel = AgentChatPanel(this) { question -> ask(question) }
        chat = panel
        chatParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = location[0] + view.width
            y = location[1]
        }
        panel.setOpen(true)
        wm.addView(panel, chatParams)
    }

    private fun closeChat() {
        val panel = chat ?: return
        windowManager?.removeView(panel)
        chat = null
        chatParams = null
    }

    private fun ask(question: String) {
        val panel = chat ?: return
        val agent = agentView?.getCurrentAgent() ?: Agent.DEFAULT
        panel.showReply(getString(R.string.thinking))
        AgentAiService.ask(
            this,
            agent,
            question,
            onReply = { reply -> panel.showReply(reply) },
            onError = { message -> panel.showReply(message) }
        )
    }

    private fun startAsForeground() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.app_name), NotificationManager.IMPORTANCE_MIN)
        )
        val notification: Notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.agent_running))
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        private const val CHANNEL_ID = "windows_agent"
        private const val NOTIFICATION_ID = 1
    }
}
