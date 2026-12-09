package com.pixelpushers.sonixa.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val latestVersionName: String,
        val releaseNotes: String,
        val downloadUrl: String
    ) : UpdateCheckResult()

    data class UpToDate(val currentVersionName: String) : UpdateCheckResult()

    data class Error(val message: String) : UpdateCheckResult()
}

object UpdateChecker {
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    suspend fun checkForUpdates(currentVersionName: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://api.github.com/repos/nitinjangra/sonixa/releases/latest")
                .header("User-Agent", "Sonixa-Android-App")
                .header("Accept", "application/vnd.github.v3+json")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                if (response.code == 404) {
                    return@withContext UpdateCheckResult.UpToDate(currentVersionName)
                }
                return@withContext UpdateCheckResult.Error("Server returned HTTP code ${response.code}.")
            }

            val bodyString = response.body.string()
            val json = JSONObject(bodyString)
            val tag = json.optString("tag_name", "").removePrefix("v").trim()
            val releaseNotes = json.optString("body", "No release notes specified.")
            val htmlUrl = json.optString("html_url", "https://github.com/nitinjangra/sonixa/releases")

            if (tag.isNotBlank() && isVersionNewer(tag, currentVersionName)) {
                UpdateCheckResult.UpdateAvailable(
                    latestVersionName = tag,
                    releaseNotes = releaseNotes,
                    downloadUrl = htmlUrl
                )
            } else {
                UpdateCheckResult.UpToDate(currentVersionName)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error("Network Error: ${e.localizedMessage ?: "Unable to connect to the internet. Please check your connection."}")
        }
    }

    private fun isVersionNewer(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
        for (i in 0 until minOf(latestParts.size, currentParts.size)) {
            if (latestParts[i] > currentParts[i]) return true
            if (latestParts[i] < currentParts[i]) return false
        }
        return latestParts.size > currentParts.size
    }
}
