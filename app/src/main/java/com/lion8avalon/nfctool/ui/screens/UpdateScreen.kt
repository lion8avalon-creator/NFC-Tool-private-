package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.BuildConfig
import com.lion8avalon.nfctool.update.UpdateUiState

@Composable
fun UpdateScreen(
    state: UpdateUiState,
    onCheck: () -> Unit,
    onDownload: () -> Unit,
    onInstall: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Оновлення додатку",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            "Поточна збірка: ${BuildConfig.BUILD_NUMBER}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(20.dp))

        when (state) {
            is UpdateUiState.Idle -> {
                Button(onClick = onCheck, modifier = Modifier.fillMaxWidth()) {
                    Text("Перевірити оновлення")
                }
            }
            is UpdateUiState.Checking -> {
                Row {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("  Перевірка...")
                }
            }
            is UpdateUiState.UpToDate -> {
                Text("Встановлено останню версію ✅")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onCheck, modifier = Modifier.fillMaxWidth()) {
                    Text("Перевірити ще раз")
                }
            }
            is UpdateUiState.Available -> {
                Text("Доступна нова збірка: ${state.info.releaseName}")
                if (state.info.releaseNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(state.info.releaseNotes, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDownload, modifier = Modifier.fillMaxWidth()) {
                    Text("Завантажити оновлення")
                }
            }
            is UpdateUiState.Downloading -> {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Завантаження...")
            }
            is UpdateUiState.ReadyToInstall -> {
                Text("Оновлення завантажено ✅")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onInstall, modifier = Modifier.fillMaxWidth()) {
                    Text("Встановити")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Якщо встановлення не почнеться — дозвольте \"Встановлення з невідомих джерел\" для NFC Tool у налаштуваннях телефону.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            is UpdateUiState.Error -> {
                Text("Помилка: ${state.message}", color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onCheck, modifier = Modifier.fillMaxWidth()) {
                    Text("Спробувати ще раз")
                }
            }
        }
    }
}
