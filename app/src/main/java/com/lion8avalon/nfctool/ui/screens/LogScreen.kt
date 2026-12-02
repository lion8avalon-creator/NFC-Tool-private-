package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.data.db.entities.LogEntry
import com.lion8avalon.nfctool.data.db.entities.LogLevel
import com.lion8avalon.nfctool.ui.theme.NeonCyan
import com.lion8avalon.nfctool.ui.theme.NeonGreen
import com.lion8avalon.nfctool.ui.theme.NeonRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogScreen(entries: List<LogEntry>) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "Лог",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
        )
        LazyColumn {
            items(entries) { entry ->
                val color = when (entry.level) {
                    LogLevel.SUCCESS -> NeonGreen
                    LogLevel.ERROR -> NeonRed
                    LogLevel.WARNING -> NeonCyan
                    LogLevel.INFO -> MaterialTheme.colorScheme.onSurface
                }
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)) {
                    Row {
                        Text("[${formatter.format(Date(entry.timestamp))}] ", style = MaterialTheme.typography.bodyMedium)
                        Text(entry.operation, color = color, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(entry.message, style = MaterialTheme.typography.bodyMedium)
                    entry.uidHex?.let { Text("UID: $it", style = MaterialTheme.typography.labelSmall) }
                }
                Divider()
            }
        }
    }
}
