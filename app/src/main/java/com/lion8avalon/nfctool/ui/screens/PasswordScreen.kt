package com.lion8avalon.nfctool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lion8avalon.nfctool.nfc.ultralight.NtagChipType
import com.lion8avalon.nfctool.ui.theme.NeonRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordScreen(
    onSetPassword: (NtagChipType, String) -> Unit,
    onRemovePassword: (NtagChipType, String) -> Unit
) {
    var chip by remember { mutableStateOf(NtagChipType.NTAG213) }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Пароль NTAG",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            "Підтримується лише NTAG213/215/216 (EV1). Пароль — максимум 4 символи (решта обрізається).",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options = NtagChipType.entries
            options.forEachIndexed { index, item ->
                SegmentedButton(
                    selected = chip == item,
                    onClick = { chip = item },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                ) {
                    Text(item.label)
                }
            }
        }

        OutlinedTextField(
            value = password,
            onValueChange = { if (it.length <= 4) password = it },
            label = { Text("Пароль (до 4 символів)") },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )

        Button(
            onClick = { onSetPassword(chip, password) },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            enabled = password.isNotBlank()
        ) {
            Text("Встановити пароль")
        }

        Text(
            "Зняття пароля вимагає ввести поточний пароль для авторизації на мітці.",
            color = NeonRed,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
        )
        Button(
            onClick = { onRemovePassword(chip, password) },
            modifier = Modifier.fillMaxWidth(),
            enabled = password.isNotBlank()
        ) {
            Text("Зняти пароль")
        }
    }
}
