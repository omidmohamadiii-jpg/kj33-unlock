package com.kj33unlock.app.data

import com.kj33unlock.app.model.LogEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LogRepository {
    private val _entries = MutableStateFlow<List<LogEntry>>(emptyList())
    val entries: StateFlow<List<LogEntry>> = _entries.asStateFlow()

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    fun log(tag: String, message: String) {
        val entry = LogEntry(
            timestampMillis = System.currentTimeMillis(),
            tag = tag,
            message = message
        )
        _entries.update { current -> current + entry }
    }

    fun clear() {
        _entries.value = emptyList()
    }

    fun formatEntry(entry: LogEntry): String {
        val time = synchronized(timeFormat) {
            timeFormat.format(Date(entry.timestampMillis))
        }
        return "[$time] [${entry.tag}] ${entry.message}"
    }

    fun exportText(): String = _entries.value.joinToString("\n") { formatEntry(it) }
}
