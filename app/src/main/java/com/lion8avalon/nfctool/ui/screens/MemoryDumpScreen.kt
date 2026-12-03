package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MemoryDumpScreen(pages: List<String>?) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "Зчитати пам'ять",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
        )
        if (pages.isNullOrEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Спершу прочитайте MIFARE Ultralight/NTAG мітку на головному екрані.")
            }
            return
        }
        Text(
            "Сторінок: ${pages.size} (по 4 байти)",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)) {
            Text("Стор.", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 12.dp))
            Text("Адреса", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 12.dp))
            Text("Дані", style = MaterialTheme.typography.labelMedium)
        }
        Divider()
        LazyColumn {
            itemsIndexed(items = pages) { index, hex ->
                val address = "0x%02X".format(index * 4)
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text("#$index", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 12.dp))
                    Text(address, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 12.dp))
                    Text(hex, style = MaterialTheme.typography.bodyMedium)
                }
                Divider()
            }
        }
    }
}
