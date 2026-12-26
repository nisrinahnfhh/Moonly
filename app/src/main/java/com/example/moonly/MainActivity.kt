package com.example.moonly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moonly.model.LoginRequest
import com.example.moonly.ui.theme.MoonlyTheme
import com.example.moonly.util.ApiResult
import com.example.moonly.util.safeApiCall
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MoonlyApp).container
        setContent {
            MoonlyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TesKoneksi(container)
                }
            }
        }
    }
}

@Composable
private fun TesKoneksi(container: AppContainer) {
    val scope = rememberCoroutineScope()
    var hasil by remember { mutableStateOf("Belum dites") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Moonly",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = {
            scope.launch {
                hasil = "Memproses..."
                val login = safeApiCall {
                    container.api.login(LoginRequest("nana@moonly.com", "password123"))
                }
                hasil = when (login) {
                    is ApiResult.Success -> {
                        val data = login.data
                        container.tokenStore.saveSession(
                            data.accessToken, data.refreshToken, data.user.name, data.user.email
                        )
                        when (val siklus = safeApiCall { container.api.getCycles() }) {
                            is ApiResult.Success ->
                                "Login berhasil sebagai ${data.user.name}.\nJumlah siklus: ${siklus.data.size}"
                            is ApiResult.Error ->
                                "Login berhasil, tapi ambil siklus gagal:\n${siklus.message}"
                        }
                    }
                    is ApiResult.Error -> "Gagal: ${login.message}"
                }
            }
        }) {
            Text("Tes koneksi ke backend")
        }
        Spacer(Modifier.height(16.dp))
        Text(text = hasil, textAlign = TextAlign.Center)
    }
}