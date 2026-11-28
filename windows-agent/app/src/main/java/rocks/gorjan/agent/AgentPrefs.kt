package rocks.gorjan.agent

import android.content.Context

/** The agent app's own preferences: its settings, its position on screen, and the user's name. */
object AgentPrefs {
    const val NAME = "windows_agent_prefs"
    private const val KEY_USER_NAME = "user_name"

    fun userName(context: Context): String =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE).getString(KEY_USER_NAME, "") ?: ""

    fun setUserName(context: Context, name: String) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE).edit().putString(KEY_USER_NAME, name.trim()).apply()
    }
}

private const val SAFE_FLOAT_TAG = "AgentPrefs"

/** A float preference that tolerates an older version having stored it as another number type. */
fun android.content.SharedPreferences.getSafeFloat(key: String, defaultValue: Float): Float {
    return try {
        getFloat(key, defaultValue)
    } catch (e: ClassCastException) {
        val repaired = (all[key] as? Number)?.toFloat()
        if (repaired == null) {
            android.util.Log.w(SAFE_FLOAT_TAG, "Dropping $key: not usable as a Float")
            edit().remove(key).apply()
            defaultValue
        } else {
            edit().putFloat(key, repaired).apply()
            repaired
        }
    }
}
