package com.lion8avalon.nfctool

import android.app.Application
import android.nfc.Tag
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lion8avalon.nfctool.data.db.AppDatabase
import com.lion8avalon.nfctool.data.db.entities.LogLevel
import com.lion8avalon.nfctool.data.repository.NfcRepository
import com.lion8avalon.nfctool.nfc.NfcManager
import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.nfc.TagInfo
import com.lion8avalon.nfctool.nfc.WriteContent
import com.lion8avalon.nfctool.nfc.ultralight.NtagChipType
import com.lion8avalon.nfctool.ui.LastOperationResult
import com.lion8avalon.nfctool.ui.NfcStatus
import com.lion8avalon.nfctool.ui.NfcUiState
import com.lion8avalon.nfctool.ui.PendingWrite
import com.lion8avalon.nfctool.ui.ScanMode
import com.lion8avalon.nfctool.ui.isRepeatable
import com.lion8avalon.nfctool.update.ApkDownloader
import com.lion8avalon.nfctool.update.ApkInstaller
import com.lion8avalon.nfctool.update.UpdateChecker
import com.lion8avalon.nfctool.update.UpdateResult
import com.lion8avalon.nfctool.update.UpdateUiState
import java.io.File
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

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()
    private var downloadedApkFile: File? = null

    private val _nfcStatus = MutableStateFlow(NfcStatus())
    val nfcStatus: StateFlow<NfcStatus> = _nfcStatus.asStateFlow()

    fun updateNfcStatus(available: Boolean, enabled: Boolean) {
        _nfcStatus.value = NfcStatus(available, enabled)
    }

    val scans = repository.observeScans()
    val log = repository.observeLog()

    private var pendingWrite: PendingWrite? = null
    private var pendingLabel: String? = null

    init {
        // Тиха перевірка оновлень при старті — користувач побачить результат,
        // якщо зайде на вкладку "Інструменти" > "Оновлення додатку".
        checkForUpdate()
    }

    fun checkForUpdate() {
        _updateState.value = UpdateUiState.Checking
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { UpdateChecker.check() }
            _updateState.value = when (result) {
                is UpdateResult.Available -> UpdateUiState.Available(result.info)
                is UpdateResult.UpToDate -> UpdateUiState.UpToDate
                is UpdateResult.Error -> UpdateUiState.Error(result.message)
            }
        }
    }

    fun downloadUpdate() {
        val current = _updateState.value
        if (current !is UpdateUiState.Available) return
        _updateState.value = UpdateUiState.Downloading
        viewModelScope.launch {
            val destFile = File(getApplication<Application>().cacheDir, "nfc-tool-update.apk")
            val ok = withContext(Dispatchers.IO) { ApkDownloader.download(current.info, destFile) }
            _updateState.value = if (ok) {
                downloadedApkFile = destFile
                UpdateUiState.ReadyToInstall
            } else {
                UpdateUiState.Error("Не вдалось завантажити оновлення")
            }
        }
    }

    fun installUpdate() {
        val file = downloadedApkFile ?: return
        ApkInstaller.install(getApplication(), file)
    }

    fun startReading() {
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.READING,
            operationLabel = "Піднесіть мітку до телефону...",
            lastResult = null
        )
    }

    /** Старий простий запуск запису (використовується кнопкою "Записати" на головному екрані). */
    fun startWriting(text: String) {
        startWriteContent(WriteContent.PlainText(text))
    }

    fun startWriteContent(content: WriteContent) {
        pendingWrite = PendingWrite.Content(content)
        pendingLabel = "Піднесіть мітку для запису..."
        _uiState.value = _uiState.value.copy(mode = ScanMode.WRITING, operationLabel = pendingLabel, lastResult = null)
    }

    /** Клонування: джерело вже прочитане (lastResult). Чекаємо тег-ціль. */
    fun startClone() {
        val last = _uiState.value.lastResult?.tagInfo ?: return
        pendingWrite = PendingWrite.CloneSource(last, _uiState.value.lastResult?.sectors)
        pendingLabel = "Піднесіть мітку-ЦІЛЬ для копіювання..."
        _uiState.value = _uiState.value.copy(mode = ScanMode.WRITING, operationLabel = pendingLabel, lastResult = null)
    }

    /** Запис відредагованого дампу назад на тег (той самий, з якого читали). */
    fun startWriteDumpEdits(sectors: List<SectorResult>) {
        pendingWrite = PendingWrite.DumpEdits(sectors)
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.WRITING,
            operationLabel = "Піднесіть мітку для запису змін...",
            lastResult = null
        )
    }

    fun startFormatNdef() {
        pendingWrite = PendingWrite.FormatNdef
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.WRITING,
            operationLabel = "Піднесіть мітку для форматування NDEF...",
            lastResult = null
        )
    }

    fun startFormatMifare(sectors: List<SectorResult>) {
        pendingWrite = PendingWrite.FormatMifare(sectors)
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.WRITING,
            operationLabel = "Піднесіть ту саму картку для форматування...",
            lastResult = null
        )
    }

    fun startLockNdef() {
        pendingWrite = PendingWrite.LockNdef
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.WRITING,
            operationLabel = "Піднесіть мітку для блокування (НЕЗВОРОТНО)...",
            lastResult = null
        )
    }

    fun startSetUltralightPassword(chip: NtagChipType, password: String) {
        pendingWrite = PendingWrite.SetUltralightPassword(chip, password.toByteArray(Charsets.UTF_8))
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.WRITING,
            operationLabel = "Піднесіть ${chip.label} для встановлення пароля...",
            lastResult = null
        )
    }

    fun startRemoveUltralightPassword(chip: NtagChipType, currentPassword: String) {
        pendingWrite = PendingWrite.RemoveUltralightPassword(chip, currentPassword.toByteArray(Charsets.UTF_8))
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.WRITING,
            operationLabel = "Піднесіть ${chip.label} для зняття пароля...",
            lastResult = null
        )
    }

    fun startRawCommand(hex: String) {
        pendingWrite = PendingWrite.RawCommand(hex)
        _uiState.value = _uiState.value.copy(
            mode = ScanMode.WRITING,
            operationLabel = "Піднесіть мітку для надсилання команди...",
            lastResult = null
        )
    }

    fun toggleRepeat(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(repeatEnabled = enabled)
    }

    fun cancelScan() {
        pendingWrite = null
        pendingLabel = null
        _uiState.value = _uiState.value.copy(mode = ScanMode.NONE, operationLabel = null)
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
        val ultralightPages = if (!info.isMifareClassic && info.techList.any { it.contains("Ultralight") }) {
            withContext(Dispatchers.IO) { nfcManager.readUltralightFull(tag) }
        } else null

        repository.saveScan(info, sectors)
        repository.log(
            LogLevel.SUCCESS, "READ",
            "Прочитано тег: ${info.techList.joinToString(", ")}" +
                (if (info.isMifareClassic) "; секторів: ${info.mifareSectorCount}" else "") +
                (if (ultralightPages != null) "; сторінок: ${ultralightPages.size}" else ""),
            info.uidHex
        )

        _uiState.value = _uiState.value.copy(
            mode = ScanMode.NONE,
            operationLabel = null,
            lastResult = LastOperationResult(
                success = true,
                tagInfo = info,
                sectors = sectors,
                ultralightPages = ultralightPages,
                message = "Мітку прочитано (UID ${info.uidHex})"
            ),
            totalScanned = _uiState.value.totalScanned + 1
        )
    }

    private suspend fun handleWrite(nfcManager: NfcManager, tag: Tag) {
        when (val pending = pendingWrite) {
            is PendingWrite.Content -> {
                val ok = withContext(Dispatchers.IO) { nfcManager.writeContent(tag, pending.content) }
                finishWrite(nfcManager, tag, ok, if (ok) "Запис успішний" else "Помилка запису — мітка не підтримує NDEF або лише для читання", "WRITE")
            }
            is PendingWrite.FormatNdef -> {
                val ok = withContext(Dispatchers.IO) { nfcManager.formatNdef(tag) }
                finishWrite(nfcManager, tag, ok, if (ok) "NDEF-вміст стерто" else "Не вдалось відформатувати", "FORMAT")
            }
            is PendingWrite.FormatMifare -> {
                val summary = withContext(Dispatchers.IO) { nfcManager.formatMifareFactory(tag, pending.sectors) }
                val ok = summary != null && summary.blocksWritten > 0
                finishWrite(
                    nfcManager, tag, ok,
                    if (summary != null) "Відформатовано блоків: ${summary.blocksWritten}, пропущено секторів: ${summary.sectorsSkipped}, помилок: ${summary.blocksFailed}"
                    else "Це не MIFARE Classic",
                    "FORMAT"
                )
            }
            is PendingWrite.DumpEdits -> {
                val summary = withContext(Dispatchers.IO) { nfcManager.writeMifareDump(tag, pending.sectors) }
                val ok = summary != null && summary.blocksWritten > 0
                finishWrite(
                    nfcManager, tag, ok,
                    if (summary != null) "Записано блоків: ${summary.blocksWritten}, пропущено секторів: ${summary.sectorsSkipped}, помилок: ${summary.blocksFailed}"
                    else "Це не MIFARE Classic",
                    "WRITE"
                )
            }
            is PendingWrite.CloneSource -> {
                val source = pending.sourceInfo
                if (source.isNdef && source.rawNdefBytes != null) {
                    val ok = withContext(Dispatchers.IO) {
                        val msg = android.nfc.NdefMessage(source.rawNdefBytes)
                        nfcManager.writeNdefMessage(tag, msg)
                    }
                    finishWrite(nfcManager, tag, ok, if (ok) "Копію NDEF записано" else "Не вдалось записати копію", "CLONE")
                } else if (pending.sourceSectors != null) {
                    val summary = withContext(Dispatchers.IO) { nfcManager.writeMifareDump(tag, pending.sourceSectors) }
                    val ok = summary != null && summary.blocksWritten > 0
                    finishWrite(
                        nfcManager, tag, ok,
                        if (summary != null) "Клоновано блоків: ${summary.blocksWritten} (UID лишається власним — зміна UID підтримується лише на magic-тегах)"
                        else "Не вдалось прочитати цільовий тег як MIFARE",
                        "CLONE"
                    )
                } else {
                    finishWrite(nfcManager, tag, false, "Немає даних джерела для клонування", "CLONE")
                }
            }
            is PendingWrite.LockNdef -> {
                val ok = withContext(Dispatchers.IO) { nfcManager.lockNdef(tag) }
                finishWrite(nfcManager, tag, ok, if (ok) "Мітку заблоковано (тільки читання)" else "Не вдалось заблокувати — мітка вже заблокована або не підтримує lock", "LOCK")
            }
            is PendingWrite.SetUltralightPassword -> {
                val result = withContext(Dispatchers.IO) { nfcManager.setUltralightPassword(tag, pending.chip, pending.password) }
                finishWrite(nfcManager, tag, result.success, result.message, "PASSWORD")
            }
            is PendingWrite.RemoveUltralightPassword -> {
                val result = withContext(Dispatchers.IO) { nfcManager.removeUltralightPassword(tag, pending.chip, pending.currentPassword) }
                finishWrite(nfcManager, tag, result.success, result.message, "PASSWORD")
            }
            is PendingWrite.RawCommand -> {
                val response = withContext(Dispatchers.IO) { nfcManager.sendRawCommand(tag, pending.hex) }
                finishWrite(
                    nfcManager, tag, response != null,
                    if (response != null) "Відповідь: $response" else "Немає відповіді або мітка не підтримує NfcA",
                    "RAW"
                )
            }
            null -> Unit
        }

        val repeat = _uiState.value.repeatEnabled && pendingWrite?.isRepeatable() == true
        if (!repeat) {
            pendingWrite = null
            pendingLabel = null
        } else {
            _uiState.value = _uiState.value.copy(mode = ScanMode.WRITING, operationLabel = pendingLabel)
        }
    }

    private suspend fun finishWrite(nfcManager: NfcManager, tag: Tag, ok: Boolean, message: String, operation: String) {
        val info: TagInfo = withContext(Dispatchers.IO) { nfcManager.readBasicInfo(tag) }
        repository.log(if (ok) LogLevel.SUCCESS else LogLevel.ERROR, operation, message, info.uidHex)

        _uiState.value = _uiState.value.copy(
            mode = ScanMode.NONE,
            operationLabel = null,
            lastResult = LastOperationResult(success = ok, tagInfo = info, message = message),
            totalWritten = if (ok) _uiState.value.totalWritten + 1 else _uiState.value.totalWritten
        )
    }
}
