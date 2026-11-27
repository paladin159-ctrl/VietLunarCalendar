package com.vietlunar.calendar.updater

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.vietlunar.calendar.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File

data class ReleaseInfo(
    val versionTag: String,
    val releaseNotes: String,
    val apkDownloadUrl: String
)

object GitHubUpdater {
    private val client = OkHttpClient()

    suspend fun checkForUpdate(): ReleaseInfo? = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.github.com/repos/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases/latest"
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/vnd.github+json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val json = JSONObject(response.body?.string() ?: return@withContext null)
                val tagName = json.getString("tag_name").removePrefix("v")
                if (tagName != BuildConfig.VERSION_NAME) {
                    val assets = json.getJSONArray("assets")
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        if (asset.getString("name").endsWith(".apk")) {
                            return@withContext ReleaseInfo(
                                versionTag = tagName,
                                releaseNotes = json.optString("body", "Bản cập nhật mới từ GitHub"),
                                apkDownloadUrl = asset.getString("browser_download_url")
                            )
                        }
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun downloadAndInstallApk(context: Context, apkUrl: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(apkUrl).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val updateDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(updateDir, "LichAmViet-update.apk")
                response.body?.byteStream()?.use { input ->
                    apkFile.outputStream().use { output -> input.copyTo(output) }
                }
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(installIntent)
                true
            }
        } catch (e: Exception) {
            false
        }
    }
}
