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
import com.lion8avalon.nfctool.nfc.WifiAuthType
import com.lion8avalon.nfctool.nfc.WriteContent

private enum class GeneratorTab(val label: String) {
    TEXT("Текст"), URL("URL"), WIFI("Wi-Fi"), CONTACT("Контакт")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NdefGeneratorScreen(onWrite: (WriteContent) -> Unit) {
    var tab by remember { mutableStateOf(GeneratorTab.TEXT) }

    var text by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://") }
    var ssid by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Генератор NDEF-записів",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            GeneratorTab.entries.forEachIndexed { index, item ->
                SegmentedButton(
                    selected = tab == item,
                    onClick = { tab = item },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = GeneratorTab.entries.size)
                ) {
                    Text(item.label)
                }
            }
        }

        Column(modifier = Modifier.padding(top = 16.dp)) {
            when (tab) {
                GeneratorTab.TEXT -> {
                    OutlinedTextField(
                        value = text, onValueChange = { text = it },
                        label = { Text("Текст") }, modifier = Modifier.fillMaxWidth()
                    )
                }
                GeneratorTab.URL -> {
                    OutlinedTextField(
                        value = url, onValueChange = { url = it },
                        label = { Text("URL") }, modifier = Modifier.fillMaxWidth()
                    )
                }
                GeneratorTab.WIFI -> {
                    OutlinedTextField(
                        value = ssid, onValueChange = { ssid = it },
                        label = { Text("SSID мережі") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text("Пароль") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
                GeneratorTab.CONTACT -> {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("Ім'я") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone, onValueChange = { phone = it },
                        label = { Text("Телефон") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
            }
        }

        Button(
            onClick = {
                val content = when (tab) {
                    GeneratorTab.TEXT -> WriteContent.PlainText(text)
                    GeneratorTab.URL -> WriteContent.Url(url)
                    GeneratorTab.WIFI -> WriteContent.WifiCredentials(ssid, password, WifiAuthType.WPA2)
                    GeneratorTab.CONTACT -> WriteContent.Contact(name, phone.ifBlank { null }, email.ifBlank { null })
                }
                onWrite(content)
            },
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
        ) {
            Text("Піднести мітку й записати")
        }
    }
}
