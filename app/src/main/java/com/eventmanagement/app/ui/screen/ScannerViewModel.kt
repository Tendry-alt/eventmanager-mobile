package com.eventmanagement.app.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventmanagement.app.data.network.RetrofitClient
import com.eventmanagement.app.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import android.util.Log

class ScannerViewModel(private val context: Context) : ViewModel() {

    private val apiService get() = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(context)

    private val _scanResult = MutableStateFlow<String?>(null)
    val scanResult: StateFlow<String?> = _scanResult

    private val _isAuthorized = MutableStateFlow(false)
    val isAuthorized: StateFlow<Boolean> = _isAuthorized

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun validateTicket(qrData: String) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("ScannerViewModel", "=== VALIDATION TICKET ===")
            Log.d("ScannerViewModel", "QR Data: $qrData")

            try {
                val token = tokenManager.getToken().firstOrNull()
                val agentId = tokenManager.getUserId().firstOrNull()

                Log.d("ScannerViewModel", "Token présent: ${token != null}")
                Log.d("ScannerViewModel", "Agent ID: $agentId")

                if (token == null || agentId == null) {
                    Log.e("ScannerViewModel", "Token ou AgentId null")
                    _scanResult.value = "Utilisateur non authentifié"
                    _isAuthorized.value = false
                    _isLoading.value = false
                    return@launch
                }

                val requestBody = mapOf(
                    "qrCodeData" to qrData,
                    "agentId" to agentId.toString()
                )
                Log.d("ScannerViewModel", "Request body: $requestBody")

                val response = apiService.validateTicket("Bearer $token", requestBody)

                Log.d("ScannerViewModel", "Code réponse: ${response.code()}")

                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d("ScannerViewModel", "Response body: $body")

                    val authorized = body?.get("authorized") as? Boolean ?: false
                    val message = body?.get("message") as? String ?: "Validation terminée"

                    Log.d("ScannerViewModel", "Autorisé: $authorized")
                    Log.d("ScannerViewModel", "Message: $message")

                    _isAuthorized.value = authorized
                    _scanResult.value = message
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("ScannerViewModel", "Erreur HTTP ${response.code()}: $errorBody")
                    _isAuthorized.value = false
                    _scanResult.value = "Erreur serveur: ${response.code()}"
                }
            } catch (e: Exception) {
                Log.e("ScannerViewModel", "Exception: ${e.message}", e)
                _isAuthorized.value = false
                _scanResult.value = "Erreur: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun resetScan() {
        Log.d("ScannerViewModel", "Reset du scan")
        _scanResult.value = null
        _isAuthorized.value = false
    }
}