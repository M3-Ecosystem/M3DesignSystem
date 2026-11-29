package com.m3.calculator

data class HistoryEntry(val expression: String, val result: String)

/** Encodage texte de l'historique (séparateurs de contrôle, absents des expressions). */
object HistoryCodec {
    private const val ENTRY_SEPARATOR = '\u001E'
    private const val FIELD_SEPARATOR = '\u001F'

    fun encode(entries: List<HistoryEntry>): String =
        entries.joinToString(ENTRY_SEPARATOR.toString()) { it.expression + FIELD_SEPARATOR + it.result }

    fun decode(text: String): List<HistoryEntry> {
        if (text.isEmpty()) return emptyList()
        return text.split(ENTRY_SEPARATOR).mapNotNull { line ->
            val parts = line.split(FIELD_SEPARATOR)
            if (parts.size == 2) HistoryEntry(parts[0], parts[1]) else null
        }
    }
}
