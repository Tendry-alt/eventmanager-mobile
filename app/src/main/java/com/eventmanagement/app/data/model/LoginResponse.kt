package com.eventmanagement.app.data.model

data class LoginResponse(
    val token: String,
    val email: String,
    val role: String,
    val userId: Long? = null  // ← Ajouter cette ligne
)