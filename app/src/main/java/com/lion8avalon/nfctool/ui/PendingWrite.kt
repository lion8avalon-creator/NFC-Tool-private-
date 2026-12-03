package com.lion8avalon.nfctool.ui

import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.nfc.TagInfo
import com.lion8avalon.nfctool.nfc.WriteContent

/** Що саме робити, коли в режимі WRITING прийде тег. */
sealed class PendingWrite {
    data class Content(val content: WriteContent) : PendingWrite()
    data class CloneSource(val sourceInfo: TagInfo, val sourceSectors: List<SectorResult>?) : PendingWrite()
    data class DumpEdits(val sectors: List<SectorResult>) : PendingWrite()
    object FormatNdef : PendingWrite()
    data class FormatMifare(val sectors: List<SectorResult>) : PendingWrite()
}
