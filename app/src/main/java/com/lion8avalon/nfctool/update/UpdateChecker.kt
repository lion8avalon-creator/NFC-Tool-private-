package com.lion8avalon.nfctool.update

import com.lion8avalon.nfctool.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Перевірка оновлень через GitHub Releases API приватного репозиторію.
 * "Версією" вважається номер збірки CI (BuildConfig.BUILD_NUMBER = GITHUB_RUN_NUMBER),
 * що автоматично зростає з кожним пушем у main — без ручного бампу versionCode.
 * Доступ до приватного репо — через токен, вбудований у збірку на етапі CI (BuildConfig.UPDATE_TOKEN).
 */
object UpdateChecker {

    private const val OWNER = "lion8avalon-creator"
    private const val REPO = "NFC-Tool-private-"
    private const val API_URL = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"

    fun check(): UpdateResult {
        val token = BuildConfig.UPDATE_TOKEN
        if (token.isBlank()) {
            return UpdateResult.Error("Токен оновлення не вбудовано в цю збірку")
        }

        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                connectTimeout = 10_000
                readTimeout = 10_000
            }

            val code = connection.responseCode
            if (code != 200) {
                return UpdateResult.Error("GitHub відповів помилкою $code")
            }

            val body = connection.inputStream.bufferedReader().use(BufferedReader::readText)
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "")
            val remoteBuild = tagName.substringAfterLast("-").toIntOrNull()
                ?: return UpdateResult.Error("Не вдалось розпізнати версію релізу ($tagName)")

            if (remoteBuild <= BuildConfig.BUILD_NUMBER) {
                return UpdateResult.UpToDate
            }

            val assets: JSONArray = json.optJSONArray("assets") ?: JSONArray()
            var apkAssetUrl: String? = null
            var apkAssetName = "update.apk"
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name", "")
                if (name.endsWith(".apk")) {
                    apkAssetUrl = asset.optString("url")
                    apkAssetName = name
                    break
                }
            }
            if (apkAssetUrl == null) {
                return UpdateResult.Error("У релізі немає APK-файлу")
            }

            UpdateResult.Available(
                UpdateInfo(
                    buildNumber = remoteBuild,
                    releaseName = json.optString("name", tagName),
                    releaseNotes = json.optString("body", ""),
                    assetApiUrl = apkAssetUrl,
                    assetName = apkAssetName
                )
            )
        } catch (e: Exception) {
            UpdateResult.Error(e.message ?: "Невідома помилка мережі")
        } finally {
            connection?.disconnect()
        }
    }
}
