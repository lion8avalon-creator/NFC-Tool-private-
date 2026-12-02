package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.data.db.entities.ScanRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DatabaseScreen(records: List<ScanRecord>) {
    var query by remember { mutableStateOf("") }
    val filtered = if (query.isBlank()) records else records.filter {
        it.uidHex.contains(query, ignoreCase = true) || (it.label?.contains(query, ignoreCase = true) == true)
    }
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "База",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Пошук за UID або назвою") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
        LazyColumn {
            items(filtered) { record ->
                Card(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp, horizontal = 8.dp)) {
                    ListItem(
                        headlineContent = { Text(record.label ?: record.uidHex) },
                        supportingContent = {
                            Text(
                                "${record.techList} • ${formatter.format(Date(record.createdAt))}" +
                                    if (record.isMifareClassic) " • MIFARE (${record.mifareSectorCount} сект.)" else ""
                            )
                        }
                    )
                }
            }
        }
    }
}
