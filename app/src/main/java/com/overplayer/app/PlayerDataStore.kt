package com.overplayer.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Small durable local store; no account or cloud service is required. */
class PlayerDataStore(context: Context) {
    private val prefs = context.getSharedPreferences("overplayer_library", Context.MODE_PRIVATE)

    fun favorites(): Set<Long> = prefs.getStringSet("favorites", emptySet())
        ?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()

    fun setFavorite(id: Long, favorite: Boolean) {
        val values = favorites().toMutableSet()
        if (favorite) values.add(id) else values.remove(id)
        prefs.edit().putStringSet("favorites", values.map { it.toString() }.toSet()).apply()
    }

    fun history(): List<Long> = prefs.getString("history", "[]")?.let { raw ->
        runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { array.getLong(it) }
        }.getOrDefault(emptyList())
    } ?: emptyList()

    fun addHistory(id: Long) {
        val updated = (listOf(id) + history().filterNot { it == id }).take(100)
        prefs.edit().putString("history", JSONArray(updated).toString()).apply()
    }

    fun playlists(): Map<String, List<Long>> {
        val raw = prefs.getString("playlists", "{}") ?: "{}"
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val arr = obj.optJSONArray(key) ?: JSONArray()
                    put(key, (0 until arr.length()).map { arr.getLong(it) })
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun savePlaylist(name: String, ids: List<Long>) {
        val all = playlists().toMutableMap()
        all[name] = ids.distinct()
        val obj = JSONObject()
        all.forEach { (key, values) -> obj.put(key, JSONArray(values)) }
        prefs.edit().putString("playlists", obj.toString()).apply()
    }

    fun deletePlaylist(name: String) {
        val all = playlists().toMutableMap().apply { remove(name) }
        val obj = JSONObject()
        all.forEach { (key, values) -> obj.put(key, JSONArray(values)) }
        prefs.edit().putString("playlists", obj.toString()).apply()
    }

    fun getString(key: String, fallback: String) = prefs.getString(key, fallback) ?: fallback
    fun putString(key: String, value: String) { prefs.edit().putString(key, value).apply() }
    fun getBoolean(key: String, fallback: Boolean = false) = prefs.getBoolean(key, fallback)
    fun putBoolean(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).apply() }
}
