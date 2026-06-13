package com.eventmanagement.app.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventmanagement.app.data.network.RetrofitClient
import kotlinx.coroutines.launch
import android.util.Log

class RegisterViewModel(private val context: Context) : ViewModel() {

    private val apiService get() = RetrofitClient.getApiService()

    fun register(email: String, password: String, serverIp: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d("RegisterViewModel", "=== DEBUT INSCRIPTION ===")
                Log.d("RegisterViewModel", "Email: $email")
                Log.d("RegisterViewModel", "Server IP configurée: $serverIp")

                val requestBody = mapOf(
                    "email" to email,
                    "password" to password,
                    "role" to "user",
                    "serverIp" to serverIp
                )
                Log.d("RegisterViewModel", "Request body: $requestBody")

                val response = apiService.register(requestBody)

                Log.d("RegisterViewModel", "Code réponse: ${response.code()}")

                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d("RegisterViewModel", "Body reçu: $body")
                    val message = body?.get("message") as? String ?: "Inscription réussie"
                    Log.d("RegisterViewModel", "Succès: $message")
                    onResult(true, message)
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("RegisterViewModel", "Erreur HTTP ${response.code()}: $errorBody")
                    onResult(false, "Erreur ${response.code()}")
                }
            } catch (e: java.net.SocketTimeoutException) {
                Log.e("RegisterViewModel", "TIMEOUT: ${e.message}", e)
                onResult(false, "Délai d'attente dépassé. Vérifiez votre connexion.")
            } catch (e: java.net.ConnectException) {
                Log.e("RegisterViewModel", "CONNEXION: ${e.message}", e)
                onResult(false, "Impossible de se connecter au serveur")
            } catch (e: Exception) {
                Log.e("RegisterViewModel", "Exception: ${e.message}", e)
                onResult(false, "Erreur: ${e.message}")
            }
        }
    }
}