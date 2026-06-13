package com.eventmanagement.app.data.model

data class Ticket(
    val id: Long,
    val eventId: Long,
    val userId: Long,
    val used: Boolean,
    val qrCode: String? = null
)