package com.m3.calculator

import android.content.Context

/** Conserve l'historique entre deux lancements de l'application. */
class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("m3_calculator", Context.MODE_PRIVATE)

    fun load(): List<HistoryEntry> = HistoryCodec.decode(prefs.getString(KEY, "") ?: "")

    fun save(entries: List<HistoryEntry>) {
        prefs.edit().putString(KEY, HistoryCodec.encode(entries)).apply()
    }

    private companion object {
        const val KEY = "history"
    }
}
