package rocks.gorjan.agent

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * The agent's own screen: permission to float, start and stop, which character, and the AI
 * service with its key. Built in code so it stays one file.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        setContentView(ScrollView(this).apply { addView(content) })
        build()
    }

    override fun onResume() {
        super.onResume()
        content.removeAllViews()
        build()
    }

    private fun build() {
        title(getString(R.string.app_name))

        if (!Settings.canDrawOverlays(this)) {
            text(getString(R.string.overlay_permission_text))
            button(getString(R.string.grant_overlay)) {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                )
            }
        } else {
            button(getString(R.string.start_agent)) {
                startForegroundService(Intent(this, AgentOverlayService::class.java))
            }
            button(getString(R.string.stop_agent)) {
                stopService(Intent(this, AgentOverlayService::class.java))
            }
        }

        title(getString(R.string.section_icons))
        text(getString(if (accessibilityOn()) R.string.icons_on else R.string.icons_off))
        button(getString(R.string.open_accessibility)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        title(getString(R.string.section_character))
        val agents = Agent.ALL_AGENTS
        val picker = Spinner(this)
        picker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, agents.map { it.name })
        picker.setSelection(agents.indexOf(AgentSelection.current(this)).coerceAtLeast(0))
        picker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                AgentSelection.set(this@MainActivity, agents[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        content.addView(picker)

        title(getString(R.string.section_ai))
        val providers = AiProvider.entries
        val providerPicker = Spinner(this)
        providerPicker.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, providers.map { it.label }
        )
        providerPicker.setSelection(providers.indexOf(AgentAiSettings.provider(this)).coerceAtLeast(0))
        providerPicker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                AgentAiSettings.setProvider(this@MainActivity, providers[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        content.addView(providerPicker)

        val keyField = EditText(this).apply {
            hint = getString(R.string.api_key_hint)
            setText(AgentAiSettings.apiKey(this@MainActivity, AgentAiSettings.provider(this@MainActivity)))
        }
        content.addView(keyField)
        button(getString(R.string.save_key)) {
            AgentAiSettings.setApiKey(this, AgentAiSettings.provider(this), keyField.text.toString())
            Toast.makeText(this, R.string.key_saved, Toast.LENGTH_SHORT).show()
        }

        val aiMode = CheckBox(this).apply {
            text = getString(R.string.send_to_ai)
            isChecked = AgentAiSettings.isAiModeChecked(this@MainActivity)
            setOnCheckedChangeListener { _, checked -> AgentAiSettings.setAiModeChecked(this@MainActivity, checked) }
        }
        content.addView(aiMode)
    }

    private fun accessibilityOn(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        return enabled.split(':').any { it.endsWith("/" + AgentAccessibilityService::class.java.name) || it.endsWith(packageName + "/.AgentAccessibilityService") }
    }

    private fun title(value: String) = TextView(this).apply {
        text = value
        textSize = 18f
        gravity = Gravity.START
        setPadding(0, (16 * resources.displayMetrics.density).toInt(), 0, 8)
    }.also { content.addView(it) }

    private fun text(value: String) = TextView(this).apply { text = value }.also { content.addView(it) }

    private fun button(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { onClick() }
    }.also { content.addView(it) }
}
