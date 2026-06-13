package com.eventmanagement.app.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventmanagement.app.data.model.Event
import com.eventmanagement.app.data.network.RetrofitClient
import com.eventmanagement.app.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EventsViewModel(private val context: Context) : ViewModel() {

    private val apiService get() = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(context)

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole

    init {
        loadUserRole()
    }

    private fun loadUserRole() {
        viewModelScope.launch {
            tokenManager.getRole().collect { role ->
                _userRole.value = role
            }
        }
    }

    fun loadEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = apiService.getEvents()
                if (response.isSuccessful) {
                    _events.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                _events.value = emptyList()
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearAuthData()
        }
    }
}