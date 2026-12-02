package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class ToolItem(
    val title: String,
    val description: String,
    val icon: ImageVector
)

private val tools = listOf(
    ToolItem("Клонування / дублікат", "Копіювання мітки на magic-тег (gen1a/gen2) зі зміною UID, або просто копія NDEF-вмісту", Icons.Filled.ContentCopy),
    ToolItem("Редактор дампу", "Перегляд і ручна правка секторів/блоків прочитаної картки", Icons.Filled.Edit),
    ToolItem("Підбір ключів", "Словникова атака по секторах MIFARE Classic", Icons.Filled.Key),
    ToolItem("Форматування мітки", "Очищення NDEF-вмісту або повне форматування картки", Icons.Filled.RestartAlt),
    ToolItem("Генератор NDEF-записів", "Текст, URL, Wi-Fi, контакт — створення мітки з нуля", Icons.Filled.Storage)
)

@Composable
fun ToolsScreen() {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "Інструменти",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
        )
        LazyColumn {
            items(tools) { tool ->
                Card(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)) {
                    ListItem(
                        headlineContent = { Text(tool.title) },
                        supportingContent = { Text(tool.description) },
                        leadingContent = { Icon(tool.icon, contentDescription = tool.title) }
                    )
                }
            }
        }
    }
}
