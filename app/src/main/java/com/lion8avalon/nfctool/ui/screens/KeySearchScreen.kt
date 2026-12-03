package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.nfc.toHex
import com.lion8avalon.nfctool.ui.theme.NeonGreen
import com.lion8avalon.nfctool.ui.theme.NeonRed

@Composable
fun KeySearchScreen(sectors: List<SectorResult>?) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "Підбір ключів",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
        )
        if (sectors.isNullOrEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Спершу прочитайте MIFARE Classic мітку на головному екрані — результати по ключах з'являться тут.")
            }
            return
        }
        val foundCount = sectors.count { it.keyAFound != null || it.keyBFound != null }
        Text(
            "Знайдено ключі для $foundCount з ${sectors.size} секторів",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
        LazyColumn {
            items(sectors) { sector ->
                Card(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Сектор ${sector.sectorIndex}", style = MaterialTheme.typography.titleMedium)
                        KeyLine("Key A", sector.keyAFound?.toHex())
                        KeyLine("Key B", sector.keyBFound?.toHex())
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyLine(label: String, value: String?) {
    val color = if (value != null) NeonGreen else NeonRed
    Text("$label: ${value ?: "не знайдено"}", color = color, style = MaterialTheme.typography.bodyMedium)
}
