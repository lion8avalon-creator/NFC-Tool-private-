package com.lion8avalon.nfctool.update

/** Інформація про доступне оновлення, отримана з GitHub Releases API. */
data class UpdateInfo(
    val buildNumber: Int,
    val releaseName: String,
    val releaseNotes: String,
    val assetApiUrl: String,
    val assetName: String
)

/** Результат одноразової перевірки оновлення. */
sealed class UpdateResult {
    data class Available(val info: UpdateInfo) : UpdateResult()
    object UpToDate : UpdateResult()
    data class Error(val message: String) : UpdateResult()
}

/** Стан екрана "Оновлення" у в'юмоделі. */
sealed class UpdateUiState {
    object Idle : UpdateUiState()
    object Checking : UpdateUiState()
    object UpToDate : UpdateUiState()
    data class Available(val info: UpdateInfo) : UpdateUiState()
    object Downloading : UpdateUiState()
    object ReadyToInstall : UpdateUiState()
    data class Error(val message: String) : UpdateUiState()
}
