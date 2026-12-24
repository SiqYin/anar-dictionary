package com.siqyin.anardictionary.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val tagName: String,
    val releaseName: String,
    val notes: String,
    val htmlUrl: String,
)

@Serializable
private data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val draft: Boolean = false,
    val prerelease: Boolean = false,
)

object SemVerComparator {

    fun parse(raw: String): List<Int> {
        val clean = raw.trim().removePrefix("v").removePrefix("V")
            .substringBefore('-').substringBefore('+')
        return clean.split('.').mapNotNull { it.trim().toIntOrNull() }
    }

    /** Returns true iff [remoteTag] is strictly newer than [currentVersion]. */
    fun isNewer(remoteTag: String, currentVersion: String): Boolean {
        val r = parse(remoteTag)
        val c = parse(currentVersion)
        if (r.isEmpty() || c.isEmpty()) return false
        val maxLen = maxOf(r.size, c.size)
        for (i in 0 until maxLen) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }

    /** True if the update dialog should pop automatically on launch. */
    fun shouldPrompt(remoteTag: String, currentVersion: String, skippedTag: String): Boolean {
        if (!isNewer(remoteTag, currentVersion)) return false
        val normRemote = remoteTag.trim().removePrefix("v").removePrefix("V")
        val normSkipped = skippedTag.trim().removePrefix("v").removePrefix("V")
        return normSkipped.isEmpty() || normRemote != normSkipped
    }
}

class AppUpdateChecker {

    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun checkLatest(currentVersion: String): Result<UpdateInfo?> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(LATEST_API_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "anar-dictionary/$currentVersion")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                }
                val dto = json.decodeFromString(GitHubReleaseDto.serializer(), resp.body?.string().orEmpty())
                if (dto.draft || dto.prerelease || dto.tagName.isBlank()) {
                    return@withContext Result.success(null)
                }
                if (SemVerComparator.isNewer(dto.tagName, currentVersion)) {
                    Result.success(
                        UpdateInfo(
                            tagName = dto.tagName,
                            releaseName = dto.name.ifBlank { dto.tagName },
                            notes = dto.body.take(800).trim(),
                            htmlUrl = LATEST_HTML_URL,
                        )
                    )
                } else {
                    Result.success(null)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val LATEST_API_URL = "https://api.github.com/repos/SiqYin/anar-dictionary/releases/latest"
        const val LATEST_HTML_URL = "https://github.com/SiqYin/anar-dictionary/releases/latest"
    }
}
