package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.ui.NfcUiState
import com.lion8avalon.nfctool.ui.ScanMode
import com.lion8avalon.nfctool.ui.components.ScanButton
import com.lion8avalon.nfctool.ui.theme.NeonCyan
import com.lion8avalon.nfctool.ui.theme.NeonPurple
import com.lion8avalon.nfctool.ui.theme.NeonRed

@Composable
fun HomeScreen(
    state: NfcUiState,
    onRead: () -> Unit,
    onWrite: () -> Unit,
    onCancel: () -> Unit,
    onToggleRepeat: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "NFC Tool",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ScanButton(
                label = "Читати",
                icon = Icons.Filled.Nfc,
                color = NeonCyan,
                active = state.mode == ScanMode.READING,
                onClick = { if (state.mode == ScanMode.READING) onCancel() else onRead() }
            )
            ScanButton(
                label = "Записати",
                icon = Icons.Filled.Edit,
                color = NeonPurple,
                active = state.mode == ScanMode.WRITING,
                onClick = { if (state.mode == ScanMode.WRITING) onCancel() else onWrite() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        state.operationLabel?.let { label ->
            val color = if (state.mode == ScanMode.WRITING) NeonPurple else NeonCyan
            Text(label, color = color)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatTile("Скановано", state.totalScanned.toString())
            StatTile("Записано", state.totalWritten.toString())
            StatTile("У базі", state.totalInDb.toString())
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Копіювати багато разів", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = state.repeatEnabled, onCheckedChange = onToggleRepeat)
        }

        Spacer(modifier = Modifier.height(16.dp))

        state.lastResult?.let { result ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (result.success)
                        MaterialTheme.colorScheme.surface
                    else
                        NeonRed.copy(alpha = 0.12f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = result.message,
                        fontWeight = FontWeight.Medium,
                        color = if (result.success) MaterialTheme.colorScheme.onSurface else NeonRed
                    )
                    result.tagInfo?.let { info ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("UID: ${info.uidHex}", style = MaterialTheme.typography.bodyMedium)
                        info.atqa?.let { Text("ATQA: $it", style = MaterialTheme.typography.bodyMedium) }
                        info.sak?.let { Text("SAK: $it", style = MaterialTheme.typography.bodyMedium) }
                        Text("Технології: ${info.techList.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium)
                        if (info.isMifareClassic) {
                            Text("MIFARE Classic, секторів: ${info.mifareSectorCount}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (info.ndefRecords.isNotEmpty()) {
                            Text("NDEF: ${info.ndefRecords.joinToString(" | ")}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    result.sectors?.let { sectors ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Ключі знайдено для ${sectors.count { it.keyAFound != null || it.keyBFound != null }} з ${sectors.size} секторів",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
