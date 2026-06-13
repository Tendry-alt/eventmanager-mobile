package com.eventmanagement.app.data.network

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking

object RetrofitClient {

    private const val DEFAULT_IP = "192.168.1.100"
    private const val DEFAULT_PORT = "8080"

    private var BASE_URL = "http://$DEFAULT_IP:$DEFAULT_PORT/"
    private lateinit var context: Context

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var retrofit: Retrofit? = null

    fun init(appContext: Context) {
        context = appContext.applicationContext
        loadSavedConfig()
        Log.d("RetrofitClient", "Initialisé avec URL: $BASE_URL")
    }

    private fun loadSavedConfig() {
        val sharedPref = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val savedIp = sharedPref.getString("backend_ip", DEFAULT_IP) ?: DEFAULT_IP
        val savedPort = sharedPref.getString("backend_port", DEFAULT_PORT) ?: DEFAULT_PORT
        BASE_URL = "http://$savedIp:$savedPort/"
        createRetrofit()
        Log.d("RetrofitClient", "Configuration chargée: $BASE_URL")
    }

    private fun createRetrofit() {
        retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun getApiService(): ApiService {
        if (retrofit == null) {
            createRetrofit()
        }
        return retrofit!!.create(ApiService::class.java)
    }

    fun getBaseUrl(): String = BASE_URL

    fun getCurrentBaseUrl(): String = BASE_URL

    fun updateBaseUrl(ip: String, port: String): Boolean {
        return try {
            BASE_URL = "http://$ip:$port/"
            createRetrofit()

            val sharedPref = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            sharedPref.edit().apply {
                putString("backend_ip", ip)
                putString("backend_port", port)
                apply()
            }
            Log.d("RetrofitClient", "URL mise à jour: $BASE_URL")
            true
        } catch (e: Exception) {
            Log.e("RetrofitClient", "Erreur mise à jour: ${e.message}")
            false
        }
    }

    fun testConnection(): Boolean {
        return try {
            runBlocking {
                val apiService = getApiService()
                val response = apiService.getEvents()
                val success = response.isSuccessful
                Log.d("RetrofitClient", "Test connexion: ${if (success) "OK" else "ÉCHEC"} (${response.code()})")
                success
            }
        } catch (e: Exception) {
            Log.e("RetrofitClient", "Test connexion échoué: ${e.message}")
            false
        }
    }

    // Récupérer l'IP configurée par l'utilisateur
    fun getConfiguredIp(): String {
        val sharedPref = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        return sharedPref.getString("backend_ip", DEFAULT_IP) ?: DEFAULT_IP
    }
}