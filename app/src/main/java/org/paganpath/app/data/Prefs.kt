package org.paganpath.app.data

import android.content.Context

/** Small wrapper around SharedPreferences for onboarding results. */
class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("paganpath", Context.MODE_PRIVATE)

    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()

    /** Tradition ids ordered from best to weakest match. */
    var ranking: List<String>
        get() = sp.getString("ranking", "")!!.split(',').filter { it.isNotBlank() }
        set(v) = sp.edit().putString("ranking", v.joinToString(",")).apply()

    var introSeen: Boolean
        get() = sp.getBoolean("introSeen", false)
        set(v) = sp.edit().putBoolean("introSeen", v).apply()

    var experience: Int
        get() = sp.getInt("experience", -1)
        set(v) = sp.edit().putInt("experience", v).apply()
}
