package rocks.gorjan.agent

import android.content.Context

/** Which character the user picked. Stored in the agent app's own preferences. */
object AgentSelection {
    private const val KEY_AGENT_ID = "agent_id"

    fun current(context: Context): Agent {
        val id = context.getSharedPreferences(AgentPrefs.NAME, Context.MODE_PRIVATE)
            .getString(KEY_AGENT_ID, null)
        return id?.let { Agent.getAgentById(it) } ?: Agent.DEFAULT
    }

    fun set(context: Context, agent: Agent) {
        context.getSharedPreferences(AgentPrefs.NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_AGENT_ID, agent.id).apply()
    }
}
