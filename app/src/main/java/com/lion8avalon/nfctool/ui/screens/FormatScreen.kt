package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.ui.theme.NeonRed

@Composable
fun FormatScreen(
    sectors: List<SectorResult>?,
    isMifare: Boolean,
    onFormatNdef: () -> Unit,
    onFormatMifare: (List<SectorResult>) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Форматування мітки",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text("Очистити NDEF-вміст (безпечно для будь-якої NDEF-мітки):")
        Button(onClick = onFormatNdef, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text("Стерти NDEF")
        }

        if (isMifare && !sectors.isNullOrEmpty()) {
            Text(
                "Фабричне форматування MIFARE Classic — поверне стандартний ключ FFFFFFFFFFFF і очистить дані. " +
                    "Діє лише для секторів, ключ яких уже відомий з останнього читання.",
                color = NeonRed,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            Button(
                onClick = { onFormatMifare(sectors) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Фабричне форматування MIFARE Classic")
            }
        }
    }
}
