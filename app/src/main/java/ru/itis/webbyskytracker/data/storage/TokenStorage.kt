package ru.itis.webbyskytracker.data.storage

import android.content.Context
import android.content.SharedPreferences

object TokenStorage {
    private const val PREFS_NAME = "webbysky_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var accessToken: String?
        get() = prefs?.getString(KEY_ACCESS_TOKEN, null)
        set(value) {
            if (value != null) prefs?.edit()?.putString(KEY_ACCESS_TOKEN, value)?.apply()
            else prefs?.edit()?.remove(KEY_ACCESS_TOKEN)?.apply()
        }

    fun clear() {
        prefs?.edit()?.clear()?.apply()
    }
}
