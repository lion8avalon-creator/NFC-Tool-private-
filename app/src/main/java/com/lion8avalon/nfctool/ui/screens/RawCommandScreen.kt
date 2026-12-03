package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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

@Composable
fun RawCommandScreen(onSend: (String) -> Unit) {
    var hex by remember { mutableStateOf("30 00") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Розширені команди NFC",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            "Надсилає довільну hex-команду тегу напряму (ISO14443-3A transceive). " +
                "Приклад: \"30 00\" — READ блоку 0. Працює лише з тегами, що підтримують NfcA.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        OutlinedTextField(
            value = hex,
            onValueChange = { hex = it },
            label = { Text("Команда (hex)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onSend(hex) },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Піднести мітку й надіслати")
        }
    }
}
