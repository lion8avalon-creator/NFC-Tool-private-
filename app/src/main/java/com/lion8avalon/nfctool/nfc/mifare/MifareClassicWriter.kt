package com.lion8avalon.nfctool.nfc.mifare

import android.nfc.tech.MifareClassic
import com.lion8avalon.nfctool.nfc.SectorResult

data class WriteSummary(val blocksWritten: Int, val blocksFailed: Int, val sectorsSkipped: Int)

/**
 * Запис дампу (прочитаних раніше секторів) на картку — для "Редактора дампу" і "Клонування".
 *
 * Обмеження: UID і блок 0 сектора 0 на звичайних (не magic/gen1a/gen2) картках незмінні —
 * апаратно захищені виробником, стандартний Android NFC API не дає їх перезаписати.
 * Тому дублікат матиме той самий вміст даних, але інший UID (якщо тег не magic).
 */
object MifareClassicWriter {

    private val FACTORY_KEY = KeyDictionary.commonKeys.first() // FFFFFFFFFFFF

    /** Записує сектори з [sectors] (отримані раніше читанням) на [mifare] — тег має бути того ж типу. */
    fun writeDump(mifare: MifareClassic, sectors: List<SectorResult>): WriteSummary {
        var written = 0
        var failed = 0
        var skipped = 0
        var connected = false
        try {
            mifare.connect()
            connected = true

            for (sector in sectors) {
                val key = sector.keyAFound ?: sector.keyBFound
                if (key == null) {
                    skipped++
                    continue
                }
                val authOk = try {
                    if (sector.keyAFound != null) mifare.authenticateSectorWithKeyA(sector.sectorIndex, key)
                    else mifare.authenticateSectorWithKeyB(sector.sectorIndex, key)
                } catch (e: Exception) {
                    false
                }
                if (!authOk) {
                    skipped++
                    continue
                }

                val firstBlock = mifare.sectorToBlock(sector.sectorIndex)
                val blockCount = mifare.getBlockCountInSector(sector.sectorIndex)

                for (b in 0 until blockCount) {
                    val isSectorZeroBlockZero = sector.sectorIndex == 0 && b == 0
                    val isTrailer = b == blockCount - 1
                    if (isSectorZeroBlockZero) continue // UID-блок: апаратно захищений на звичайних тегах

                    val hex = sector.blocks.getOrNull(b) ?: continue
                    if (hex == "??") continue

                    val blockBytes = try {
                        hexToBytes(if (isTrailer) rebuildTrailer(hex, sector) else hex)
                    } catch (e: Exception) {
                        failed++
                        continue
                    }

                    try {
                        mifare.writeBlock(firstBlock + b, blockBytes)
                        written++
                    } catch (e: Exception) {
                        failed++
                    }
                }
            }
        } catch (e: Exception) {
            // повертаємо те, що встигли
        } finally {
            if (connected) try { mifare.close() } catch (_: Exception) {}
        }
        return WriteSummary(written, failed, skipped)
    }

    /**
     * Приводить сектори до заводського стану: дефолтний ключ FF..FF, стандартні біти доступу,
     * дані (крім UID-блока) обнуляються. Працює лише для секторів з уже відомим ключем.
     */
    fun formatFactory(mifare: MifareClassic, sectors: List<SectorResult>): WriteSummary {
        var written = 0
        var failed = 0
        var skipped = 0
        var connected = false
        try {
            mifare.connect()
            connected = true

            for (sector in sectors) {
                val key = sector.keyAFound ?: sector.keyBFound ?: continue
                val authOk = try {
                    if (sector.keyAFound != null) mifare.authenticateSectorWithKeyA(sector.sectorIndex, key)
                    else mifare.authenticateSectorWithKeyB(sector.sectorIndex, key)
                } catch (e: Exception) { false }
                if (!authOk) { skipped++; continue }

                val firstBlock = mifare.sectorToBlock(sector.sectorIndex)
                val blockCount = mifare.getBlockCountInSector(sector.sectorIndex)
                val trailer = FACTORY_KEY + byteArrayOf(0xFF.toByte(), 0x07, 0x80.toByte(), 0x69) + FACTORY_KEY

                for (b in 0 until blockCount) {
                    if (sector.sectorIndex == 0 && b == 0) continue
                    val isTrailer = b == blockCount - 1
                    val data = if (isTrailer) trailer else ByteArray(16)
                    try {
                        mifare.writeBlock(firstBlock + b, data)
                        written++
                    } catch (e: Exception) {
                        failed++
                    }
                }
            }
        } catch (e: Exception) {
        } finally {
            if (connected) try { mifare.close() } catch (_: Exception) {}
        }
        return WriteSummary(written, failed, skipped)
    }

    /** Трейлер-блок: keyA (нечитний при дампі) і keyB підставляємо з знайдених ключів, access bits лишаємо як прочитані. */
    private fun rebuildTrailer(readHex: String, sector: SectorResult): String {
        val readBytes = hexToBytes(readHex)
        val keyA = sector.keyAFound ?: FACTORY_KEY
        val accessBits = readBytes.copyOfRange(6, 10) // 3 байти access bits + 1 байт GPB — як прочитано, довіряємо
        val keyB = sector.keyBFound ?: readBytes.copyOfRange(10, 16)
        return (keyA + accessBits + keyB).toHexLocal()
    }

    private fun hexToBytes(hex: String): ByteArray =
        ByteArray(hex.length / 2) { i ->
            ((Character.digit(hex[i * 2], 16) shl 4) + Character.digit(hex[i * 2 + 1], 16)).toByte()
        }

    private fun ByteArray.toHexLocal(): String = joinToString("") { "%02X".format(it) }
}
