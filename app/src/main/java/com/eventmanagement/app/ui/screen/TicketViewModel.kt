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
import com.google.gson.JsonParser

class TicketViewModel(private val context: Context) : ViewModel() {

    private val apiService get() = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(context)

    private val _qrCode = MutableStateFlow<String?>(null)
    val qrCode: StateFlow<String?> = _qrCode

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun generateTicket(eventId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                Log.d("TicketViewModel", "=== GENERATION TICKET ===")
                Log.d("TicketViewModel", "Event ID: $eventId")

                val token = tokenManager.getToken().firstOrNull()
                val userId = tokenManager.getUserId().firstOrNull()

                Log.d("TicketViewModel", "Token présent: ${token != null}")
                Log.d("TicketViewModel", "UserId: $userId")

                if (token == null || userId == null) {
                    Log.e("TicketViewModel", "Token ou userId null")
                    _errorMessage.value = "Utilisateur non authentifié"
                    _isLoading.value = false
                    return@launch
                }

                val requestBody = mapOf("eventId" to eventId, "userId" to userId)
                Log.d("TicketViewModel", "Request body: $requestBody")

                val response = apiService.generateTicket("Bearer $token", requestBody)

                Log.d("TicketViewModel", "Code réponse: ${response.code()}")

                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d("TicketViewModel", "Response body: $body")

                    val qr = body?.get("qrCode") as? String

                    if (qr != null) {
                        _qrCode.value = qr
                        Log.d("TicketViewModel", "QR Code reçu avec succès")
                    } else {
                        Log.e("TicketViewModel", "QR Code est null")
                        _errorMessage.value = "QR Code non reçu"
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("TicketViewModel", "Erreur HTTP ${response.code()}: $errorBody")

                    // Vérifier si c'est une erreur de capacité
                    if (response.code() == 400 && errorBody != null) {
                        try {
                            val jsonElement = JsonParser.parseString(errorBody)
                            val error = jsonElement.asJsonObject.get("error")?.asString
                            if (error == "EVENT_FULL") {
                                _errorMessage.value = "❌ Événement complet !"
                            } else {
                                _errorMessage.value = "Erreur: ${response.code()}"
                            }
                        } catch (e: Exception) {
                            _errorMessage.value = "Erreur: ${response.code()}"
                        }
                    } else {
                        _errorMessage.value = "Erreur serveur: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                Log.e("TicketViewModel", "Exception: ${e.message}", e)
                _errorMessage.value = "Erreur: ${e.message}"
            }
            _isLoading.value = false
        }
    }
}