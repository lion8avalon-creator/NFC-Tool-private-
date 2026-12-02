package com.lion8avalon.nfctool

import android.app.Application
import android.nfc.Tag
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lion8avalon.nfctool.data.db.AppDatabase
import com.lion8avalon.nfctool.data.db.entities.LogLevel
import com.lion8avalon.nfctool.data.repository.NfcRepository
import com.lion8avalon.nfctool.nfc.NfcManager
import com.lion8avalon.nfctool.nfc.TagInfo
import com.lion8avalon.nfctool.ui.LastOperationResult
import com.lion8avalon.nfctool.ui.NfcUiState
import com.lion8avalon.nfctool.ui.ScanMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = NfcRepository(db)

    private val _uiState = MutableStateFlow(NfcUiState())
    val uiState: StateFlow<NfcUiState> = _uiState.asStateFlow()

    val scans = repository.observeScans()
    val log = repository.observeLog()

    private var pendingWriteText: String? = null

    fun startReading() {
        _uiState.value = _uiState.value.copy(mode = ScanMode.READING, lastResult = null)
    }

    fun startWriting(text: String) {
        pendingWriteText = text
        _uiState.value = _uiState.value.copy(mode = ScanMode.WRITING, lastResult = null)
    }

    fun cancelScan() {
        _uiState.value = _uiState.value.copy(mode = ScanMode.NONE)
    }

    /** Викликається з Activity, коли прийшов Intent із тегом. */
    fun onTagDiscovered(nfcManager: NfcManager, tag: Tag) {
        val mode = _uiState.value.mode
        if (mode == ScanMode.NONE) return

        viewModelScope.launch {
            when (mode) {
                ScanMode.READING -> handleRead(nfcManager, tag)
                ScanMode.WRITING -> handleWrite(nfcManager, tag)
                ScanMode.NONE -> Unit
            }
        }
    }

    private suspend fun handleRead(nfcManager: NfcManager, tag: Tag) {
        val info = withContext(Dispatchers.IO) { nfcManager.readBasicInfo(tag) }
        val sectors = if (info.isMifareClassic) {
            withContext(Dispatchers.IO) { nfcManager.readMifareClassicFull(tag)?.first }
        } else null

        repository.saveScan(info, sectors)
        repository.log(
            LogLevel.SUCCESS, "READ",
            "Прочитано тег: ${info.techList.joinToString(", ")}" +
                if (info.isMifareClassic) "; секторів: ${info.mifareSectorCount}" else "",
            info.uidHex
        )

        _uiState.value = _uiState.value.copy(
            mode = ScanMode.NONE,
            lastResult = LastOperationResult(
                success = true,
                tagInfo = info,
                sectors = sectors,
                message = "Мітку прочитано (UID ${info.uidHex})"
            ),
            totalScanned = _uiState.value.totalScanned + 1
        )
    }

    private suspend fun handleWrite(nfcManager: NfcManager, tag: Tag) {
        val text = pendingWriteText ?: ""
        val ok = withContext(Dispatchers.IO) { nfcManager.writeNdefText(tag, text) }
        val info: TagInfo = withContext(Dispatchers.IO) { nfcManager.readBasicInfo(tag) }

        repository.log(
            if (ok) LogLevel.SUCCESS else LogLevel.ERROR,
            "WRITE",
            if (ok) "Запис успішний" else "Не вдалось записати — мітка не підтримує NDEF або лише для читання",
            info.uidHex
        )

        _uiState.value = _uiState.value.copy(
            mode = ScanMode.NONE,
            lastResult = LastOperationResult(
                success = ok,
                tagInfo = info,
                message = if (ok) "Запис успішний" else "Помилка запису"
            ),
            totalWritten = if (ok) _uiState.value.totalWritten + 1 else _uiState.value.totalWritten
        )
    }
}
