package com.eventmanagement.app.ui.screens

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventmanagement.app.data.model.LoginRequest
import com.eventmanagement.app.data.network.RetrofitClient
import com.eventmanagement.app.utils.TokenManager
import kotlinx.coroutines.launch

class LoginViewModel(private val context: Context) : ViewModel() {

    private val apiService get() = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(context)

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val currentUrl = RetrofitClient.getCurrentBaseUrl()
                Log.d("LoginViewModel", "=== TENTATIVE DE CONNEXION ===")
                Log.d("LoginViewModel", "URL: $currentUrl")
                Log.d("LoginViewModel", "Email: $email")

                val response = apiService.login(LoginRequest(email, password))

                Log.d("LoginViewModel", "Code réponse: ${response.code()}")

                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null) {
                        Log.d("LoginViewModel", "Connexion réussie pour: ${loginResponse.email}")
                        Log.d("LoginViewModel", "Rôle: ${loginResponse.role}")
                        Log.d("LoginViewModel", "UserId reçu: ${loginResponse.userId}")

                        val userId = loginResponse.userId ?: 1L

                        tokenManager.saveAuthData(
                            loginResponse.token,
                            loginResponse.email,
                            loginResponse.role,
                            userId
                        )
                        onResult(true, loginResponse.role)
                    } else {
                        Log.e("LoginViewModel", "Response body est null")
                        onResult(false, null)
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("LoginViewModel", "Erreur HTTP ${response.code()}: $errorBody")
                    onResult(false, null)
                }
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Exception: ${e.message}", e)
                onResult(false, null)
            }
        }
    }
}