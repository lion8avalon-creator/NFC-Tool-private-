package com.lion8avalon.nfctool.nfc.mifare

import android.nfc.tech.MifareClassic
import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.nfc.toHex

/**
 * Читання MIFARE Classic: спершу словникова атака (KeyDictionary) по кожному сектору,
 * потім читання блоків для секторів з відомим ключем.
 *
 * TODO (наступний етап): nested authentication attack для підбору невідомих ключів,
 * коли хоча б один ключ на карті вже відомий. Це вимагає власної реалізації
 * шифру Crypto1 поверх низькорівневих transceive-команд — суттєвий окремий модуль,
 * і працює не на всіх NFC-чипах телефонів (залежить від підтримки "raw" ISO14443-3 обміну).
 */
object MifareClassicReader {

    fun readAll(mifare: MifareClassic): Pair<List<SectorResult>, Boolean> {
        val results = mutableListOf<SectorResult>()
        var connected = false
        try {
            mifare.connect()
            connected = true
            val sectorCount = mifare.sectorCount
            for (sector in 0 until sectorCount) {
                val keyA = findWorkingKey(mifare, sector, useKeyA = true)
                val keyB = findWorkingKey(mifare, sector, useKeyA = false)

                val blocks = mutableListOf<String>()
                if (keyA != null || keyB != null) {
                    val firstBlock = mifare.sectorToBlock(sector)
                    val blockCount = mifare.getBlockCountInSector(sector)
                    for (b in 0 until blockCount) {
                        try {
                            val data = mifare.readBlock(firstBlock + b)
                            blocks.add(data.toHex())
                        } catch (e: Exception) {
                            blocks.add("??")
                        }
                    }
                }
                results.add(SectorResult(sector, keyA, keyB, blocks))
            }
        } catch (e: Exception) {
            // повертаємо те, що встигли прочитати
        } finally {
            if (connected) {
                try { mifare.close() } catch (_: Exception) {}
            }
        }
        val allKnown = results.isNotEmpty() && results.all { it.keyAFound != null || it.keyBFound != null }
        return results to allKnown
    }

    private fun findWorkingKey(mifare: MifareClassic, sector: Int, useKeyA: Boolean): ByteArray? {
        for (key in KeyDictionary.commonKeys) {
            try {
                val ok = if (useKeyA) {
                    mifare.authenticateSectorWithKeyA(sector, key)
                } else {
                    mifare.authenticateSectorWithKeyB(sector, key)
                }
                if (ok) return key
            } catch (e: Exception) {
                // пробуємо наступний ключ
            }
        }
        return null
    }
}
