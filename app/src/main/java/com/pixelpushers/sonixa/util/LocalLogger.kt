package com.pixelpushers.sonixa.util

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalLogger @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val logFile: File by lazy {
        File(context.filesDir, "Sonixa_Debug_Log.txt")
    }

    private val crashFlagFile: File by lazy {
        File(context.filesDir, "app_crashed_flag.txt")
    }

    init {
        setupUncaughtExceptionHandler()
    }

    private fun setupUncaughtExceptionHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val logMessage = "\n--- CRASH at $timestamp ---\nThread: ${thread.name}\nMessage: ${throwable.message}\nStacktrace:\n${throwable.stackTraceToString()}\n"
            try {
                logFile.appendText(logMessage)
                crashFlagFile.writeText(timestamp)
            } catch (_: Exception) {}
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    fun hasCrashedOnLastRun(): Boolean {
        return try {
            if (crashFlagFile.exists()) {
                crashFlagFile.delete()
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun getLogDirectoryPath(): String {
        return context.filesDir.absolutePath
    }

    fun log(tag: String, message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = "[$timestamp] [$tag]: $message\n"
        try {
            logFile.appendText(entry)
            if (logFile.length() > 500_000) {
                val lines = logFile.readLines()
                if (lines.size > 200) {
                    logFile.writeText(lines.takeLast(100).joinToString("\n") + "\n")
                }
            }
        } catch (_: Exception) {}
    }

    fun getLogs(): String {
        return try {
            if (logFile.exists()) logFile.readText() else "No logs recorded yet."
        } catch (e: Exception) {
            "Error reading logs: ${e.message}"
        }
    }

    fun clearLogs() {
        try {
            if (logFile.exists()) logFile.delete()
        } catch (_: Exception) {}
    }

    fun analyzeLogs(): LogDiagnosticResult {
        val rawLogs = getLogs()
        if (rawLogs.startsWith("Error reading logs:")) {
            return LogDiagnosticResult(
                category = IssueCategory.NEEDS_DEVELOPER_ATTENTION,
                headline = "Log Analysis Unavailable ⚠️",
                summary = rawLogs,
                userActionRecommendation = "Unable to read the log file due to a file system or read error.",
                developerShareRecommendation = "Report this log reading error to the developer if the issue persists.",
                errorCount = 1,
                crashCount = 0,
                recentErrorDetails = listOf(rawLogs)
            )
        }

        if (rawLogs.isBlank() || rawLogs.startsWith("No logs recorded yet.")) {
            return LogDiagnosticResult(
                category = IssueCategory.ALL_SYSTEMS_NORMAL,
                headline = "No Logs Recorded Yet",
                summary = "Your debug log file is clean with no recorded events or errors.",
                userActionRecommendation = "No action required.",
                developerShareRecommendation = "Not necessary to share with developer.",
                errorCount = 0,
                crashCount = 0,
                recentErrorDetails = emptyList()
            )
        }

        val lines = rawLogs.lines()
        val crashLines = lines.filter { 
            val msg = it.substringAfter("]: ", it)
            msg.startsWith("--- CRASH at") || msg.startsWith("UncaughtException")
        }
        val playbackErrorLines = lines.filter { 
            val msg = it.substringAfter("]: ", it)
            msg.startsWith("Playback Error") || msg.startsWith("Scan failed") || msg.startsWith("Exception in playQueue")
        }
        val permissionIoErrorLines = lines.filter { 
            val msg = it.substringAfter("]: ", it)
            msg.startsWith("Permission denied") || msg.startsWith("FILE_NOT_FOUND") || msg.startsWith("ENOENT") || (msg.startsWith("Playback Error") && msg.contains("ERROR_CODE_IO_FILE_NOT_FOUND"))
        }

        val recentErrorDetails = lines.filter { line ->
            val msg = line.substringAfter("]: ", line)
            msg.startsWith("--- CRASH at") || 
            msg.startsWith("UncaughtException") || 
            msg.startsWith("Playback Error") || 
            msg.startsWith("Scan failed") || 
            msg.startsWith("Exception in playQueue") || 
            msg.startsWith("Permission denied") || 
            msg.startsWith("FILE_NOT_FOUND") || 
            msg.startsWith("ENOENT") || 
            (msg.startsWith("Playback Error") && msg.contains("ERROR_CODE_IO_FILE_NOT_FOUND"))
        }.takeLast(4)

        val crashCount = crashLines.size
        val errorCount = playbackErrorLines.size

        if (crashCount > 0) {
            return LogDiagnosticResult(
                category = IssueCategory.NEEDS_DEVELOPER_ATTENTION,
                headline = "Uncaught Crash Detected 🚨",
                summary = "Found $crashCount application crash log entry(s).",
                userActionRecommendation = "An unhandled crash occurred. You can continue using Sonixa normally or perform a library rescan.",
                developerShareRecommendation = "Yes, please share this log report with the developer so the unhandled exception can be fixed.",
                errorCount = errorCount,
                crashCount = crashCount,
                recentErrorDetails = recentErrorDetails
            )
        }

        if (permissionIoErrorLines.isNotEmpty()) {
            return LogDiagnosticResult(
                category = IssueCategory.NEEDS_USER_ATTENTION,
                headline = "Storage / File Access Issue 📁",
                summary = "Found ${permissionIoErrorLines.size} storage access or missing file error(s).",
                userActionRecommendation = "Check if storage permissions are granted in Android Settings, or verify that the audio file was not moved or deleted.",
                developerShareRecommendation = "Needs your attention first. Share with developer only if files exist in storage and permissions are granted.",
                errorCount = errorCount,
                crashCount = 0,
                recentErrorDetails = recentErrorDetails
            )
        }

        if (errorCount > 0) {
            return LogDiagnosticResult(
                category = IssueCategory.NEEDS_DEVELOPER_ATTENTION,
                headline = "Playback / Decoder Notice 🎧",
                summary = "Found $errorCount playback or decoder notice(s) in system logs.",
                userActionRecommendation = "Try rescanning your library from Settings / Music Scan or re-downloading the affected track.",
                developerShareRecommendation = "Yes, share this report with the developer if playback continues to fail after rescanning.",
                errorCount = errorCount,
                crashCount = 0,
                recentErrorDetails = recentErrorDetails
            )
        }

        return LogDiagnosticResult(
            category = IssueCategory.ALL_SYSTEMS_NORMAL,
            headline = "All Systems Healthy ✅",
            summary = "No crashes or playback errors found in recent logs (${lines.size} log lines evaluated).",
            userActionRecommendation = "Everything looks healthy! No action is needed.",
            developerShareRecommendation = "No issue to report to the developer.",
            errorCount = 0,
            crashCount = 0,
            recentErrorDetails = emptyList()
        )
    }
}

enum class IssueCategory {
    ALL_SYSTEMS_NORMAL,
    NEEDS_USER_ATTENTION,
    NEEDS_DEVELOPER_ATTENTION
}

data class LogDiagnosticResult(
    val category: IssueCategory,
    val headline: String,
    val summary: String,
    val userActionRecommendation: String,
    val developerShareRecommendation: String,
    val errorCount: Int,
    val crashCount: Int,
    val recentErrorDetails: List<String>
)
