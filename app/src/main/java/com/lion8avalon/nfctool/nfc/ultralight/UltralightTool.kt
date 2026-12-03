package com.lion8avalon.nfctool.nfc.ultralight

import android.nfc.tech.MifareUltralight
import com.lion8avalon.nfctool.nfc.toHex

data class PasswordOpResult(val success: Boolean, val message: String)

/**
 * Операції з MIFARE Ultralight / NTAG21x: читання сторінок пам'яті, встановлення
 * й зняття пароля (PWD_AUTH + конфігураційні сторінки CFG1/PWD/PACK).
 *
 * Пароль підтримується лише на чипах NTAG213/215/216 (EV1) — звичайний Ultralight
 * (MF0ICU1) і Ultralight C пароля PWD_AUTH такого формату не мають.
 */
object UltralightTool {

    /** Читає всю пам'ять сторінками по 4 байти, до [maxPages] або поки чіп не поверне помилку. */
    fun readAll(ultralight: MifareUltralight, maxPages: Int = 256): List<String> {
        val pages = mutableListOf<String>()
        var connected = false
        try {
            ultralight.connect()
            connected = true
            var offset = 0
            while (offset < maxPages) {
                val data = try {
                    ultralight.readPages(offset)
                } catch (e: Exception) {
                    break
                }
                for (i in 0 until 4) {
                    if (pages.size >= maxPages) break
                    pages.add(data.copyOfRange(i * 4, i * 4 + 4).toHex())
                }
                offset += 4
            }
        } catch (e: Exception) {
            // повертаємо те, що встигли прочитати
        } finally {
            if (connected) try { ultralight.close() } catch (_: Exception) {}
        }
        return pages
    }

    /** Аутентифікація поточним паролем (PWD_AUTH, команда 0x1B). Повертає PACK або null. */
    private fun pwdAuth(ultralight: MifareUltralight, password: ByteArray): ByteArray? {
        return try {
            val response = ultralight.transceive(byteArrayOf(0x1B, password[0], password[1], password[2], password[3]))
            if (response.size >= 2) response.copyOfRange(0, 2) else null
        } catch (e: Exception) {
            null
        }
    }

    /** Встановлює пароль: спершу пишемо PWD/PACK (поки авторизація ще не вимагається), потім вмикаємо AUTH0. */
    fun setPassword(ultralight: MifareUltralight, chip: NtagChipType, password: ByteArray): PasswordOpResult {
        var connected = false
        return try {
            ultralight.connect()
            connected = true

            val pwd4 = password.copyOf(4)
            ultralight.writePage(chip.pwdPage, pwd4)
            ultralight.writePage(chip.packPage, byteArrayOf(0x00, 0x00, 0x00, 0x00))

            // AUTH0 = перша сторінка користувацької пам'яті (4) — захищаємо все.
            val cfg1 = byteArrayOf(0x04, 0x00, 0x00, 0x00)
            ultralight.writePage(chip.cfg1Page, cfg1)

            PasswordOpResult(true, "Пароль встановлено для ${chip.label}")
        } catch (e: Exception) {
            PasswordOpResult(false, "Помилка встановлення пароля: ${e.message}")
        } finally {
            if (connected) try { ultralight.close() } catch (_: Exception) {}
        }
    }

    /** Знімає пароль: авторизується поточним паролем, потім вимикає AUTH0 (0xFF) і скидає PWD/PACK у дефолт. */
    fun removePassword(ultralight: MifareUltralight, chip: NtagChipType, currentPassword: ByteArray): PasswordOpResult {
        var connected = false
        return try {
            ultralight.connect()
            connected = true

            val pack = pwdAuth(ultralight, currentPassword.copyOf(4))
                ?: return PasswordOpResult(false, "Невірний пароль або мітка не відповіла")

            ultralight.writePage(chip.cfg1Page, byteArrayOf(0xFF.toByte(), 0x00, 0x00, 0x00))
            ultralight.writePage(chip.pwdPage, byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte()))
            ultralight.writePage(chip.packPage, byteArrayOf(0x00, 0x00, 0x00, 0x00))

            PasswordOpResult(true, "Пароль знято (PACK: ${pack.toHex()})")
        } catch (e: Exception) {
            PasswordOpResult(false, "Помилка зняття пароля: ${e.message}")
        } finally {
            if (connected) try { ultralight.close() } catch (_: Exception) {}
        }
    }
}
