package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.nfc.TagInfo
import com.lion8avalon.nfctool.ui.theme.NeonPurple

@Composable
fun CloneScreen(
    sourceInfo: TagInfo?,
    onStartClone: () -> Unit,
    onCancel: () -> Unit,
    operationLabel: String?
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Клонування / дублікат",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (sourceInfo == null) {
            Text("Спершу прочитайте мітку-джерело кнопкою \"Читати\" на головному екрані — вона стане джерелом для копіювання.")
            return
        }

        Text("Джерело: UID ${sourceInfo.uidHex}")
        Text("Технології: ${sourceInfo.techList.joinToString(", ")}")
        if (sourceInfo.isMifareClassic) Text("MIFARE Classic, секторів: ${sourceInfo.mifareSectorCount}")
        if (sourceInfo.isNdef) Text("NDEF-тег — буде скопійовано точний вміст повідомлення")

        Text(
            "Зверніть увагу: UID незмінний на звичайних тегах (апаратний захист виробника). " +
                "Копіюється лише вміст (NDEF-повідомлення або дані MIFARE-секторів з відомими ключами).",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        operationLabel?.let {
            Text(it, color = NeonPurple, modifier = Modifier.padding(bottom = 12.dp))
        }

        if (operationLabel != null) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("Скасувати")
            }
        } else {
            Button(onClick = onStartClone, modifier = Modifier.fillMaxWidth()) {
                Text("Почати клонування на нову мітку")
            }
        }
    }
}
