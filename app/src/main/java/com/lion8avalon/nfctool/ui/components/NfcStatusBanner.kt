package com.lion8avalon.nfctool.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.ui.NfcStatus
import com.lion8avalon.nfctool.ui.theme.NeonRed

/** Банер над вмістом, якщо NFC відсутній на пристрої або просто вимкнутий. */
@Composable
fun NfcStatusBanner(status: NfcStatus) {
    if (status.available && status.enabled) return

    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = NeonRed.copy(alpha = 0.14f))
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = NeonRed)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!status.available) {
                    Text(
                        "На цьому пристрої не знайдено модуль NFC — читання/запис міток недоступні.",
                        color = NeonRed,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text(
                        "NFC вимкнено. Увімкніть його в налаштуваннях, щоб користуватись додатком.",
                        color = NeonRed,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = {
                        context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
                    }) {
                        Text("Відкрити налаштування NFC")
                    }
                }
            }
        }
    }
}
