package com.lion8avalon.nfctool.ui

import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.nfc.TagInfo
import com.lion8avalon.nfctool.nfc.WriteContent
import com.lion8avalon.nfctool.nfc.ultralight.NtagChipType

/** Що саме робити, коли в режимі WRITING прийде тег. */
sealed class PendingWrite {
    data class Content(val content: WriteContent) : PendingWrite()
    data class CloneSource(val sourceInfo: TagInfo, val sourceSectors: List<SectorResult>?) : PendingWrite()
    data class DumpEdits(val sectors: List<SectorResult>) : PendingWrite()
    object FormatNdef : PendingWrite()
    data class FormatMifare(val sectors: List<SectorResult>) : PendingWrite()
    object LockNdef : PendingWrite()
    data class SetUltralightPassword(val chip: NtagChipType, val password: ByteArray) : PendingWrite()
    data class RemoveUltralightPassword(val chip: NtagChipType, val currentPassword: ByteArray) : PendingWrite()
    data class RawCommand(val hex: String) : PendingWrite()
}

/** Чи можна повторити цю операцію на наступній мітці автоматично ("Копіювати багато разів"). */
fun PendingWrite.isRepeatable(): Boolean =
    this is PendingWrite.Content || this is PendingWrite.CloneSource
