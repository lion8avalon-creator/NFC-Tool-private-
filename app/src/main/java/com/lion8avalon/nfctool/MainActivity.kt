package com.lion8avalon.nfctool

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.lion8avalon.nfctool.nfc.NfcManager
import com.lion8avalon.nfctool.ui.navigation.AppNavigation
import com.lion8avalon.nfctool.ui.theme.NfcToolTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private lateinit var nfcManager: NfcManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        nfcManager = NfcManager(this)

        setContent {
            NfcToolTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        viewModel = viewModel,
                        onRead = { viewModel.startReading() },
                        onWrite = { viewModel.startWriting("Створено NFC Tool") },
                        onCancel = { viewModel.cancelScan() }
                    )
                }
            }
        }

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        nfcManager.enableForegroundDispatch()
        viewModel.updateNfcStatus(nfcManager.isNfcAvailable, nfcManager.isNfcEnabled)
    }

    override fun onPause() {
        super.onPause()
        nfcManager.disableForegroundDispatch()
    }

    private fun handleIntent(intent: Intent) {
        val tag = NfcManager.tagFromIntent(intent) ?: return
        viewModel.onTagDiscovered(nfcManager, tag)
    }
}
