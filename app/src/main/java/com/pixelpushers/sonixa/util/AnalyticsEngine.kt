package com.pixelpushers.sonixa.util

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class AnalyticsEvent(
    val name: String,
    val timestamp: String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
    val details: String = ""
)

@Singleton
class AnalyticsEngine @Inject constructor(
    @ApplicationContext context: Context,
    private val localLogger: LocalLogger
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val eventsFile: File by lazy {
        File(context.filesDir, "Sonixa_Analytics_Log.txt")
    }

    private val _recentEvents = MutableStateFlow<List<AnalyticsEvent>>(emptyList())
    val recentEvents: StateFlow<List<AnalyticsEvent>> = _recentEvents.asStateFlow()

    init {
        loadEvents()
    }

    fun logEvent(name: String, details: String = "") {
        scope.launch {
            val event = AnalyticsEvent(name = name, details = details)
            val line = "[${event.timestamp}] [Analytics] ${event.name}: ${event.details}\n"
            try {
                eventsFile.appendText(line)
                localLogger.log("Analytics", "${event.name} -> ${event.details}")
                val current = _recentEvents.value.toMutableList()
                current.add(0, event)
                if (current.size > 50) current.removeAt(current.size - 1)
                _recentEvents.value = current
            } catch (_: Exception) {}
        }
    }

    private fun loadEvents() {
        scope.launch {
            try {
                if (eventsFile.exists()) {
                    val lines = eventsFile.readLines()
                    val loaded = lines.mapNotNull { line ->
                        if (line.startsWith("[")) {
                            val timeEnd = line.indexOf("]")
                            val time = if (timeEnd != -1) line.substring(1, timeEnd) else ""
                            val rest = if (timeEnd != -1) line.substring(timeEnd + 1).trim() else line
                            val nameEnd = rest.indexOf(":")
                            val name = if (nameEnd != -1) rest.substring(0, nameEnd).replace("[Analytics]", "").trim() else rest
                            val details = if (nameEnd != -1) rest.substring(nameEnd + 1).trim() else ""
                            AnalyticsEvent(name = name, timestamp = time, details = details)
                        } else null
                    }.reversed()
                    _recentEvents.value = loaded.take(50)
                }
            } catch (_: Exception) {}
        }
    }

    fun getAnalyticsLogs(): String {
        return try {
            if (eventsFile.exists()) eventsFile.readText() else "No analytics events recorded yet."
        } catch (e: Exception) {
            "Error reading analytics: ${e.message}"
        }
    }

    fun clearAnalytics() {
        try {
            if (eventsFile.exists()) eventsFile.delete()
            _recentEvents.value = emptyList()
        } catch (_: Exception) {}
    }
}
