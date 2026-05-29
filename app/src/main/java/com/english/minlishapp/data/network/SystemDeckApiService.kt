package com.english.minlishapp.data.network

import com.english.minlishapp.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface SystemDeckApiService {
    @GET("api/system-decks")
    suspend fun getSystemDecks(
        @Header("Authorization") token: String
    ): Response<List<SystemDeck>>

    @GET("api/system-decks/{systemDeckId}/words")
    suspend fun getSystemDeckWords(
        @Header("Authorization") token: String,
        @Path("systemDeckId") systemDeckId: String
    ): Response<List<SystemWord>>

    @POST("api/system-decks/import-deck/{systemDeckId}")
    suspend fun cloneSystemDeck(
        @Header("Authorization") token: String,
        @Path("systemDeckId") systemDeckId: String
    ): Response<CloneDeckResponse>

    @POST("api/system-decks/import-words")
    suspend fun cloneSystemWords(
        @Header("Authorization") token: String,
        @Body body: CloneWordsRequest
    ): Response<CloneWordsResponse>
}
