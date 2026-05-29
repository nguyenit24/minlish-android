package com.english.minlishapp.data.network

import com.english.minlishapp.data.model.*
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface AuthApiService {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<Map<String, String>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/google-login")
    suspend fun googleLogin(@Body request: GoogleLoginRequest): Response<AuthResponse>

    @GET("api/auth/profile")
    suspend fun getProfile(@Header("Authorization") token: String): Response<UserData>

    @PUT("api/auth/profile")
    suspend fun updateProfile(@Header("Authorization") token: String, @Body profile: UserProfile): Response<Map<String, Any>>

    @POST("api/notifications/push/token")
    suspend fun registerPushToken(
        @Header("Authorization") token: String,
        @Body request: FcmTokenRequest
    ): Response<Map<String, Any>>

    @HTTP(method = "DELETE", path = "api/notifications/push/token", hasBody = true)
    suspend fun unregisterPushToken(
        @Header("Authorization") token: String,
        @Body request: FcmTokenRequest
    ): Response<Map<String, Any>>
}

object RetrofitClient {
    // private const val BASE_URL = "http://196.169.5.69:3000/" // Server
    private const val BASE_URL = "https://be-minlish-v2.vercel.app/" // Local Emulator

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val instance: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    val deckApiService: DeckApiService by lazy {
        retrofit.create(DeckApiService::class.java)
    }

    val wordApiService: WordApiService by lazy {
        retrofit.create(WordApiService::class.java)
    }

    val progressApiService: ProgressApiService by lazy {
        retrofit.create(ProgressApiService::class.java)
    }

    val systemDeckApiService: SystemDeckApiService by lazy {
        retrofit.create(SystemDeckApiService::class.java)
    }
}
