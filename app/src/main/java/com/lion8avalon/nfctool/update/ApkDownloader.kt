package com.lion8avalon.nfctool.update

import com.lion8avalon.nfctool.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/** Завантажує APK-ассет приватного релізу через GitHub API. */
object ApkDownloader {

    fun download(info: UpdateInfo, destFile: File): Boolean {
        var connection: HttpURLConnection? = null
        return try {
            connection = openAssetConnection(info.assetApiUrl, withAuth = true)
            var responseCode = connection.responseCode

            // GitHub API на запит ассету приватного релізу віддає 302 на підписаний
            // тимчасовий URL (вже без потреби в токені) — переходимо вручну.
            if (responseCode in 300..399) {
                val location = connection.getHeaderField("Location")
                connection.disconnect()
                if (location == null) return false
                connection = openAssetConnection(location, withAuth = false)
                responseCode = connection.responseCode
            }

            if (responseCode != 200) {
                connection.disconnect()
                return false
            }

            destFile.parentFile?.mkdirs()
            connection.inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            connection.disconnect()
            destFile.exists() && destFile.length() > 0
        } catch (e: Exception) {
            connection?.disconnect()
            false
        }
    }

    private fun openAssetConnection(url: String, withAuth: Boolean): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            if (withAuth) {
                setRequestProperty("Authorization", "Bearer ${BuildConfig.UPDATE_TOKEN}")
            }
            setRequestProperty("Accept", "application/octet-stream")
            connectTimeout = 15_000
            readTimeout = 30_000
        }
    }
}
