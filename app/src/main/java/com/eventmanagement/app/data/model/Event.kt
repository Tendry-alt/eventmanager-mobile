package com.eventmanagement.app.data.model

data class Event(
    val id: Long,
    val name: String,
    val description: String,
    val eventDate: String,
    val location: String,
    val capacity: Int,
    val createdBy: Long?,
    val ticketsCount: Int = 0  // ← AJOUTER CETTE LIGNE
)