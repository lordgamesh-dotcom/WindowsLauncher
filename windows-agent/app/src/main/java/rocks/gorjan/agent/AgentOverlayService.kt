package rocks.gorjan.agent

import android.app.Notification
import android.content.pm.PackageManager
import android.graphics.Point
import android.speech.RecognitionListener
import android.speech.RecognitionService
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.Bundle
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
import kotlin.math.cos
import kotlin.math.sqrt
import kotlin.math.sin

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
    private var windowParams: WindowManager.LayoutParams? = null

    private val handler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var lastDrag: Pair<Rect, Point>? = null
    private var playingIcon: Rect? = null
    private var playAngle = 0.0
    private var playStartedAt = 0L

    /** Every so often, look for an icon close to the agent and go and play beside it. */
    private val scanRunnable = object : Runnable {
        override fun run() {
            scanForIcon()
            handler.postDelayed(this, SCAN_EVERY_MS)
        }
    }

    /** Circles the icon it is playing with. One step per frame. */
    private val playRunnable = object : Runnable {
        override fun run() {
            stepPlay()
            if (playingIcon != null) handler.postDelayed(this, FRAME_MS)
        }
    }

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
        handler.post(scanRunnable)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        playingIcon = null
        agentView?.savePosition()
        agentView?.destroy()
        recognizer?.destroy()
        recognizer = null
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
            // The agent sits in the window's corner; the window itself is what moves on screen.
            x = 0f
            y = 0f
            onAgentTapped = { _, _, _, _, _ -> toggleChat() }
            onAgentLongPress = { _, _, _ ->
                Toast.makeText(this@AgentOverlayService, R.string.agent_hint, Toast.LENGTH_SHORT).show()
            }
            onWindowDragged = { left, top ->
                // Dragging takes the agent off the icon; it stops playing until it finds another.
                stopPlay()
                moveWindow(left, top)
            }
        }
        agentView = view

        val holder = FrameLayout(this).apply { addView(view) }
        root = holder
        val prefs = getSharedPreferences(AgentPrefs.NAME, Context.MODE_PRIVATE)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.getInt(KEY_WINDOW_X, 40)
            y = prefs.getInt(KEY_WINDOW_Y, 120)
        }
        windowParams = params
        wm.addView(holder, params)
    }

    private fun distance(ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = ax - bx
        val dy = ay - by
        return sqrt(dx * dx + dy * dy)
    }

    private fun scanForIcon() {
        if (playingIcon != null) return
        val params = windowParams ?: return
        val view = agentView ?: return
        val cx = params.x + view.width / 2f
        val cy = params.y + view.height / 2f
        val nearest = AgentAccessibilityService.icons.map { it.rect }
            .minByOrNull { distance(it.exactCenterX(), it.exactCenterY(), cx, cy) } ?: return
        if (distance(nearest.exactCenterX(), nearest.exactCenterY(), cx, cy) <= NEAR_ICON_PX) {
            startPlay(nearest)
        }
    }

    private fun startPlay(icon: Rect) {
        playingIcon = icon
        playAngle = 0.0
        playStartedAt = SystemClock.uptimeMillis()
        handler.post(playRunnable)
    }

    private fun stopPlay() {
        if (playingIcon == null) return
        playingIcon = null
        handler.removeCallbacks(playRunnable)
        windowParams?.let { moveWindow(it.x, it.y, save = true) }
    }

    private fun stepPlay() {
        val icon = playingIcon ?: return
        val view = agentView ?: return
        if (SystemClock.uptimeMillis() - playStartedAt > PLAY_FOR_MS) {
            stopPlay()
            return
        }
        playAngle += ORBIT_STEP
        val radius = maxOf(icon.width(), icon.height()) / 2.0 + ORBIT_GAP_PX
        val cx = icon.exactCenterX() + cos(playAngle) * radius
        val cy = icon.exactCenterY() + sin(playAngle) * radius
        moveWindow((cx - view.width / 2).toInt(), (cy - view.height / 2).toInt(), save = false)
    }

    /** Moves the window that holds the agent, and the chat beside it if it is open. */
    private fun moveWindow(left: Int, top: Int, save: Boolean = true) {
        val params = windowParams ?: return
        params.x = left
        params.y = top
        root?.let { windowManager?.updateViewLayout(it, params) }
        chatParams?.let { chatParams ->
            chatParams.x = left + (agentView?.width ?: 0)
            chatParams.y = top
            chat?.let { windowManager?.updateViewLayout(it, chatParams) }
        }
        if (save) {
            getSharedPreferences(AgentPrefs.NAME, Context.MODE_PRIVATE).edit()
                .putInt(KEY_WINDOW_X, left).putInt(KEY_WINDOW_Y, top).apply()
        }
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

        val panel = AgentChatPanel(this, { question -> handleCommand(question) }, { startListening() })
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

    /** Starts listening for one spoken command. The result comes back through [handleCommand]. */
    private fun startListening() {
        val panel = chat ?: return
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            panel.showReply(getString(R.string.mic_permission_needed))
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            panel.showReply(getString(R.string.no_speech_service))
            return
        }
        recognizer?.destroy()
        val engine = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer = engine
        engine.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (heard.isNullOrBlank()) panel.showReply(getString(R.string.heard_nothing)) else handleCommand(heard)
            }
            override fun onError(error: Int) = panel.showReply(getString(R.string.heard_nothing))
            override fun onReadyForSpeech(params: Bundle?) = panel.showReply(getString(R.string.listening))
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        engine.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        )
    }

    /**
     * Understands the few things the agent does on its own, and sends anything else to the AI.
     * "brinca" plays beside the nearest icon, "para" stops, "pega o <nome>" drags that icon
     * out of its place, "devolve" puts it back, "volta" goes back to the corner.
     */
    private fun handleCommand(text: String) {
        val said = text.lowercase().trim()
        val panel = chat ?: return
        panel.showReply("“$text”")
        when {
            said.contains("devolv") -> returnIcon()
            said.startsWith("pega") || said.startsWith("pegue") || said.startsWith("arrasta") ->
                dragIconNamed(said.substringAfter(" ").replace(Regex("\\b(o|a|do|da|icone|ícone|app)\\b"), "").trim())
            said.contains("brinca") -> playNearest()
            said.startsWith("para") || said.contains("pare") -> stopPlay()
            said.startsWith("volta") || said.contains("vem pra") -> goToCorner()
            else -> ask(text)
        }
    }

    private fun playNearest() {
        val view = agentView ?: return
        val params = windowParams ?: return
        val cx = params.x + view.width / 2f
        val cy = params.y + view.height / 2f
        val nearest = AgentAccessibilityService.icons
            .minByOrNull { distance(it.rect.exactCenterX(), it.rect.exactCenterY(), cx, cy) }
        if (nearest == null) {
            chat?.showReply(getString(R.string.no_icons_seen))
        } else {
            chat?.showReply(getString(R.string.playing_with, nearest.label))
            startPlay(nearest.rect)
        }
    }

    private fun goToCorner() {
        stopPlay()
        moveWindow(40, 120)
    }

    /** Drags the icon whose name matches out of its place, to a free spot, and remembers it. */
    private fun dragIconNamed(name: String) {
        val service = AgentAccessibilityService.instance
        val panel = chat ?: return
        if (service == null) {
            panel.showReply(getString(R.string.accessibility_needed))
            return
        }
        val icon = AgentAccessibilityService.icons.firstOrNull { it.label.lowercase().contains(name) }
        if (icon == null || name.isBlank()) {
            panel.showReply(getString(R.string.icon_not_found, name))
            return
        }
        stopPlay()
        val target = freeSpot(icon.rect) ?: run {
            panel.showReply(getString(R.string.no_free_spot))
            return
        }
        val origin = Rect(icon.rect)
        panel.showReply(getString(R.string.dragging, icon.label))
        service.dragIcon(icon.rect, target) { ok ->
            if (ok) {
                lastDrag = origin to target
                panel.showReply(getString(R.string.dragged, icon.label))
            } else {
                panel.showReply(getString(R.string.drag_failed))
            }
        }
    }

    private fun returnIcon() {
        val service = AgentAccessibilityService.instance ?: return
        val (origin, placedAt) = lastDrag ?: run {
            chat?.showReply(getString(R.string.nothing_to_return))
            return
        }
        val placed = Rect(placedAt.x - 40, placedAt.y - 40, placedAt.x + 40, placedAt.y + 40)
        chat?.showReply(getString(R.string.returning))
        service.dragIcon(placed, Point(origin.centerX(), origin.centerY())) { ok ->
            chat?.showReply(if (ok) getString(R.string.returned) else getString(R.string.drag_failed))
            if (ok) lastDrag = null
        }
    }

    /** A point on screen away from every icon and away from the agent, for the icon to be dropped on. */
    private fun freeSpot(avoid: Rect): Point? {
        val metrics = resources.displayMetrics
        val icons = AgentAccessibilityService.icons.map { it.rect }
        for (y in 220 until metrics.heightPixels - 260 step 140) {
            for (x in 120 until metrics.widthPixels - 120 step 140) {
                val p = Point(x, y)
                val clear = icons.none { Rect(it).apply { inset(-90, -90) }.contains(p.x, p.y) } &&
                    !Rect(avoid).apply { inset(-90, -90) }.contains(p.x, p.y)
                if (clear) return p
            }
        }
        return null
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
        private const val KEY_WINDOW_X = "window_x"
        private const val KEY_WINDOW_Y = "window_y"
        private const val SCAN_EVERY_MS = 400L
        private const val FRAME_MS = 33L
        private const val NEAR_ICON_PX = 200f
        private const val PLAY_FOR_MS = 45_000L
        private const val ORBIT_STEP = 0.09
        private const val ORBIT_GAP_PX = 36.0
    }
}
