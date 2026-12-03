package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.nfc.SectorResult

@Composable
fun DumpEditorScreen(
    sectors: List<SectorResult>?,
    onWriteBack: (List<SectorResult>) -> Unit
) {
    if (sectors.isNullOrEmpty()) {
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = "Редактор дампу",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
            )
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Немає прочитаного дампу. Спершу прочитайте MIFARE Classic мітку на головній вкладці.")
            }
        }
        return
    }

    // Локальна редагована копія: sectorIndex -> blockIndex -> hex-рядок
    val editedBlocks = remember(sectors) {
        mutableStateOf(sectors.map { it.blocks.toMutableList() }.toMutableList())
    }

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "Редактор дампу",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
        )
        Text(
            "Зміни застосовуються лише до блоків із відомим ключем сектора; блок 0 сектора 0 (UID) не перезаписується.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(items = sectors) { sIndex, sector ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Сектор ${sector.sectorIndex}", style = MaterialTheme.typography.titleMedium)
                        // Абсолютний номер першого блоку сектора (MIFARE Classic 1K/4K: по 4 блоки на сектор).
                        val firstAbsoluteBlock = sector.sectorIndex * 4
                        sector.blocks.forEachIndexed { bIndex, _ ->
                            val value = editedBlocks.value[sIndex][bIndex]
                            val absoluteBlock = firstAbsoluteBlock + bIndex
                            val address = "0x%02X".format(absoluteBlock * 16)
                            OutlinedTextField(
                                value = value,
                                onValueChange = { new ->
                                    val copy = editedBlocks.value.map { it.toMutableList() }.toMutableList()
                                    copy[sIndex][bIndex] = new.uppercase().filter { ch -> ch.isDigit() || ch in 'A'..'F' }
                                    editedBlocks.value = copy
                                },
                                label = { Text("Блок $bIndex (№$absoluteBlock, $address)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                val result = sectors.mapIndexed { sIndex, sector ->
                    sector.copy(blocks = editedBlocks.value[sIndex].toList())
                }
                onWriteBack(result)
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Записати зміни на мітку")
        }
    }
}
