package com.english.minlishapp.data.network

import com.english.minlishapp.data.model.Deck
import com.english.minlishapp.data.model.DeleteDeckResponse
import retrofit2.Response
import retrofit2.http.*

interface DeckApiService {
    @GET("api/decks")
    suspend fun getDecks(
        @Header("Authorization") token: String
    ): Response<List<Deck>>

    @POST("api/decks")
    suspend fun createDeck(
        @Header("Authorization") token: String,
        @Body deck: Deck
    ): Response<Deck>

    @PUT("api/decks/{id}")
    suspend fun updateDeck(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body deck: Deck
    ): Response<Deck>

    @DELETE("api/decks/{id}")
    suspend fun deleteDeck(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<DeleteDeckResponse>
}
