package com.lion8avalon.nfctool.nfc.mifare

/**
 * Словник найпоширеніших ключів MIFARE Classic (заводські/дефолтні/публічно відомі з витоків).
 * Використовується для dictionary-атаки: перебір відомих ключів по кожному сектору
 * через штатний MifareClassic.authenticateSectorWithKeyA/B.
 *
 * Це НЕ криптографічна атака — лише перевірка типових/невідомих користувачем ключів.
 * Повноцінний nested/darkside crypto1-злом ключів, яких немає в жодному словнику,
 * вимагає окремої реалізації шифру Crypto1 і підтримується не на всіх чипах NFC телефонів.
 */
object KeyDictionary {
    val commonKeys: List<ByteArray> = listOf(
        "FFFFFFFFFFFF", // заводський дефолт
        "A0A1A2A3A4A5", // MAD (MIFARE Application Directory)
        "D3F7D3F7D3F7", // NDEF (MIFARE Classic as NDEF)
        "000000000000",
        "B0B1B2B3B4B5",
        "4D3A99C351DD",
        "1A982C7E459A",
        "AABBCCDDEEFF",
        "714C5C886E97",
        "587EE5F9350F",
        "A22AE129C013",
        "5C8FF9990DA2",
        "A64598A77478",
        "D3F7D3F7D3F7",
        "000000000001",
        "FFFFFFFFFFFF"
    ).distinct().map { hexToBytes(it) }

    private fun hexToBytes(hex: String): ByteArray =
        ByteArray(hex.length / 2) { i ->
            ((Character.digit(hex[i * 2], 16) shl 4) + Character.digit(hex[i * 2 + 1], 16)).toByte()
        }
}
