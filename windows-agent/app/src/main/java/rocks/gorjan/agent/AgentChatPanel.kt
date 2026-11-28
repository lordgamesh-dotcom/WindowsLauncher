package rocks.gorjan.agent

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * The speech panel under the agent: the last reply, and a box to ask the next question.
 * Hidden until the agent is tapped.
 */
class AgentChatPanel(
    context: Context,
    private val onAsk: (String) -> Unit,
    private val onListen: () -> Unit = {}
) : LinearLayout(context) {

    private val reply = TextView(context).apply {
        textSize = 14f
        setTextColor(0xFF000000.toInt())
        setBackgroundColor(0xFFFFFFE1.toInt())
        setPadding(dp(8), dp(6), dp(8), dp(6))
    }
    private val input = EditText(context).apply {
        hint = context.getString(R.string.ask_hint)
        textSize = 14f
        imeOptions = EditorInfo.IME_ACTION_SEND
        setSingleLine(true)
        setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                send()
                true
            } else {
                false
            }
        }
    }
    private val send = Button(context).apply {
        text = context.getString(R.string.send)
        setOnClickListener { send() }
    }
    private val listen = Button(context).apply {
        text = context.getString(R.string.speak)
        setOnClickListener { onListen() }
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(0xFFFFFFFF.toInt())
        setPadding(dp(6), dp(6), dp(6), dp(6))
        val scroll = ScrollView(context).apply { addView(reply) }
        addView(scroll, LayoutParams(dp(260), dp(160)))
        addView(input, LayoutParams(dp(260), LayoutParams.WRAP_CONTENT))
        addView(send, LayoutParams(dp(260), LayoutParams.WRAP_CONTENT))
        addView(listen, LayoutParams(dp(260), LayoutParams.WRAP_CONTENT))
        gravity = Gravity.START
        visibility = View.GONE
    }

    fun isOpen(): Boolean = visibility == View.VISIBLE

    fun setOpen(open: Boolean) {
        visibility = if (open) View.VISIBLE else View.GONE
        if (open) input.requestFocus()
    }

    fun showReply(text: String) {
        reply.text = text
    }

    private fun send() {
        val question = input.text.toString().trim()
        if (question.isEmpty()) return
        input.setText("")
        onAsk(question)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
