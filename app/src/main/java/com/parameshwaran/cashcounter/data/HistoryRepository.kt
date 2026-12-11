package com.parameshwaran.cashcounter.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val id: Long,
    val timestamp: Long,
    val counts: Map<String, Int>,
    val total: Long,
    val memo: String,
)

/** Keeps saved counts for the last 24 hours in SharedPreferences as JSON. */
class HistoryRepository(context: Context) {

    private val prefs = context.getSharedPreferences("cash_counter", Context.MODE_PRIVATE)

    fun load(now: Long = System.currentTimeMillis()): List<HistoryEntry> {
        val all = parse(prefs.getString(KEY, "[]") ?: "[]")
        val fresh = all.filter { now - it.timestamp < DAY_MS }
        if (fresh.size != all.size) write(fresh)
        return fresh.sortedByDescending { it.timestamp }
    }

    fun add(entry: HistoryEntry): List<HistoryEntry> {
        val list = load() + entry
        write(list)
        return list.sortedByDescending { it.timestamp }
    }

    fun delete(id: Long): List<HistoryEntry> {
        val list = load().filterNot { it.id == id }
        write(list)
        return list
    }

    private fun write(list: List<HistoryEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id)
                put("timestamp", e.timestamp)
                put("total", e.total)
                put("memo", e.memo)
                put("counts", JSONObject().apply { e.counts.forEach { (k, v) -> put(k, v) } })
            })
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private fun parse(json: String): List<HistoryEntry> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val c = o.getJSONObject("counts")
            HistoryEntry(
                id = o.getLong("id"),
                timestamp = o.getLong("timestamp"),
                counts = c.keys().asSequence().associateWith { c.getInt(it) },
                total = o.getLong("total"),
                memo = o.optString("memo", ""),
            )
        }
    }.getOrDefault(emptyList())

    companion object {
        private const val KEY = "history"
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
