package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lion8avalon.nfctool.MainViewModel
import com.lion8avalon.nfctool.ui.theme.NeonCyan
import com.lion8avalon.nfctool.update.UpdateUiState

private data class ToolItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String
)

private val tools = listOf(
    ToolItem("Підбір ключів", "Деталі ключів MIFARE Classic з останнього читання", Icons.Filled.Key, "keys"),
    ToolItem("Редактор дампу", "Перегляд і ручна правка секторів/блоків прочитаної картки", Icons.Filled.Edit, "dump"),
    ToolItem("Клонування / дублікат", "Копіювання останньої прочитаної мітки на іншу", Icons.Filled.ContentCopy, "clone"),
    ToolItem("Форматування мітки", "Очищення NDEF-вмісту або фабричне форматування MIFARE", Icons.Filled.RestartAlt, "format"),
    ToolItem("Генератор NDEF-записів", "Текст, URL, Wi-Fi, контакт — створення мітки з нуля", Icons.Filled.Storage, "generator"),
    ToolItem("Зчитати пам'ять", "Повний дамп сторінок MIFARE Ultralight/NTAG", Icons.Filled.Memory, "memory"),
    ToolItem("Пароль NTAG", "Встановити або зняти пароль (NTAG213/215/216)", Icons.Filled.Password, "password"),
    ToolItem("Розширені команди NFC", "Надсилання довільної hex-команди тегу напряму", Icons.Filled.Terminal, "raw"),
    ToolItem("Оновлення додатку", "Перевірити та встановити нову версію з GitHub", Icons.Filled.SystemUpdate, "update")
)

@Composable
fun ToolsScreen(viewModel: MainViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            val updateState by viewModel.updateState.collectAsState()
            ToolsListScreen(
                updateState = updateState,
                onOpen = { route -> navController.navigate(route) }
            )
        }
        composable("keys") {
            val uiState by viewModel.uiState.collectAsState()
            KeySearchScreen(sectors = uiState.lastResult?.sectors)
        }
        composable("dump") {
            val uiState by viewModel.uiState.collectAsState()
            DumpEditorScreen(
                sectors = uiState.lastResult?.sectors,
                onWriteBack = { edited -> viewModel.startWriteDumpEdits(edited) }
            )
        }
        composable("clone") {
            val uiState by viewModel.uiState.collectAsState()
            CloneScreen(
                sourceInfo = uiState.lastResult?.tagInfo,
                onStartClone = { viewModel.startClone() },
                onCancel = { viewModel.cancelScan() },
                operationLabel = uiState.operationLabel
            )
        }
        composable("format") {
            val uiState by viewModel.uiState.collectAsState()
            FormatScreen(
                sectors = uiState.lastResult?.sectors,
                isMifare = uiState.lastResult?.tagInfo?.isMifareClassic == true,
                onFormatNdef = { viewModel.startFormatNdef() },
                onFormatMifare = { sectors -> viewModel.startFormatMifare(sectors) },
                onLockNdef = { viewModel.startLockNdef() }
            )
        }
        composable("generator") {
            NdefGeneratorScreen(onWrite = { content -> viewModel.startWriteContent(content) })
        }
        composable("memory") {
            val uiState by viewModel.uiState.collectAsState()
            MemoryDumpScreen(pages = uiState.lastResult?.ultralightPages)
        }
        composable("password") {
            PasswordScreen(
                onSetPassword = { chip, pwd -> viewModel.startSetUltralightPassword(chip, pwd) },
                onRemovePassword = { chip, pwd -> viewModel.startRemoveUltralightPassword(chip, pwd) }
            )
        }
        composable("raw") {
            RawCommandScreen(onSend = { hex -> viewModel.startRawCommand(hex) })
        }
        composable("update") {
            val updateState by viewModel.updateState.collectAsState()
            UpdateScreen(
                state = updateState,
                onCheck = { viewModel.checkForUpdate() },
                onDownload = { viewModel.downloadUpdate() },
                onInstall = { viewModel.installUpdate() }
            )
        }
    }
}

@Composable
private fun ToolsListScreen(updateState: UpdateUiState, onOpen: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "Інструменти",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
        )
        if (updateState is UpdateUiState.Available) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = NeonCyan.copy(alpha = 0.12f))
            ) {
                ListItem(
                    headlineContent = { Text("Доступне оновлення: ${updateState.info.releaseName}") },
                    supportingContent = { Text("Натисніть, щоб перейти до завантаження") },
                    leadingContent = { Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = NeonCyan) },
                    modifier = Modifier.clickable { onOpen("update") }
                )
            }
        }
        LazyColumn {
            items(tools) { tool ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    ListItem(
                        headlineContent = { Text(tool.title) },
                        supportingContent = { Text(tool.description) },
                        leadingContent = { Icon(tool.icon, contentDescription = tool.title) },
                        modifier = Modifier.clickable { onOpen(tool.route) }
                    )
                }
            }
        }
    }
}
