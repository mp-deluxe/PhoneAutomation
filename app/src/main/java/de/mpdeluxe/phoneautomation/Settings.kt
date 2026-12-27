package de.mpdeluxe.phoneautomation

import android.content.Context
import android.content.SharedPreferences
import android.text.format.DateFormat
import java.util.Date

/** Gespeicherte Einstellungen und die zuletzt gemeldete Statuszeile. */
class Settings(private val context: Context) {

    val prefs: SharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) = prefs.edit().putBoolean("enabled", value).apply()

    var deviceAddress: String?
        get() = prefs.getString("deviceAddress", null)
        set(value) = prefs.edit().putString("deviceAddress", value).apply()

    val status: String
        get() = prefs.getString(KEY_STATUS, null) ?: context.getString(R.string.status_none)

    fun reportStatus(message: String) {
        val time = DateFormat.getTimeFormat(context).format(Date())
        val line = context.getString(R.string.status_format, time, message)
        prefs.edit().putString(KEY_STATUS, line).apply()
    }

    companion object {
        const val KEY_STATUS = "status"
    }
}
