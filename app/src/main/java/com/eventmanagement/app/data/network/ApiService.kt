package com.eventmanagement.app.data.network

import com.eventmanagement.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("/api/auth/login")
    @Headers("Content-Type: application/json")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("/api/events")
    suspend fun getEvents(): Response<List<Event>>

    @POST("/api/tickets/generate")
    @Headers("Content-Type: application/json")
    suspend fun generateTicket(
        @Header("Authorization") token: String,
        @Body request: Map<String, Long>
    ): Response<Map<String, Any>>

    @POST("/api/tickets/validate")
    @Headers("Content-Type: application/json")
    suspend fun validateTicket(
        @Header("Authorization") token: String,
        @Body request: Map<String, String>
    ): Response<Map<String, Any>>

    @GET("/api/tickets/user/{userId}")
    suspend fun getUserTickets(
        @Header("Authorization") token: String,
        @Path("userId") userId: Long
    ): Response<List<Ticket>>

    @POST("/api/auth/register")
    @Headers("Content-Type: application/json")
    suspend fun register(@Body request: Map<String, String>): Response<Map<String, Any>>


}