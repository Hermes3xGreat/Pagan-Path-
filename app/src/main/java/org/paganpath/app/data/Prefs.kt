package org.paganpath.app.data

import android.content.Context
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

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

    /** "seeker", "student" or "practitioner". */
    var rank: String
        get() = sp.getString("rank", "seeker")!!
        set(v) = sp.edit().putString("rank", v).apply()

    var doneSteps: Set<String>
        get() = sp.getStringSet("doneSteps", emptySet())!!.toSet()
        set(v) = sp.edit().putStringSet("doneSteps", v).apply()

    var pathHidden: Boolean
        get() = sp.getBoolean("pathHidden", false)
        set(v) = sp.edit().putBoolean("pathHidden", v).apply()

    var onboardedAt: Long
        get() = sp.getLong("onboardedAt", 0L)
        set(v) = sp.edit().putLong("onboardedAt", v).apply()

    /** Calendar events the user added themselves. */
    var userEvents: List<Festival>
        get() = runCatching {
            Json { ignoreUnknownKeys = true }.decodeFromString(ListSerializer(Festival.serializer()), sp.getString("userEvents", "[]")!!)
        }.getOrDefault(emptyList())
        set(v) = sp.edit().putString("userEvents", Json.encodeToString(ListSerializer(Festival.serializer()), v)).apply()

    /** Ids of built-in festivals the user has hidden from their calendar. */
    var hiddenFestivals: Set<String>
        get() = sp.getStringSet("hiddenFestivals", emptySet())!!.toSet()
        set(v) = sp.edit().putStringSet("hiddenFestivals", v).apply()

    var experience: Int
        get() = sp.getInt("experience", -1)
        set(v) = sp.edit().putInt("experience", v).apply()
}
