package com.english.minlishapp.data.network

import com.english.minlishapp.data.model.DeleteWordResponse
import com.english.minlishapp.data.model.Word
import com.english.minlishapp.data.model.WordImportResponse
import retrofit2.Response
import retrofit2.http.*

interface WordApiService {
    @GET("api/decks/words/{deckId}")
    suspend fun getWords(
        @Header("Authorization") token: String,
        @Path("deckId") deckId: String
    ): Response<List<Word>>

    @POST("api/words")
    suspend fun addWord(
        @Header("Authorization") token: String,
        @Body word: Word
    ): Response<Word>

    @PUT("api/words/{id}")
    suspend fun updateWord(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body word: Word
    ): Response<Word>

    @DELETE("api/words/{id}")
    suspend fun deleteWord(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<DeleteWordResponse>

    @PUT("api/words/{id}/review")
    suspend fun reviewWord(
        @Header("Authorization") token: String,
        @Path("id") wordId: String,
        @Body request: ReviewRequest
    ): Response<Word>

    @POST("api/decks/import/{deckId}")
    suspend fun importWords(
        @Header("Authorization") token: String,
        @Path("deckId") deckId: String,
        @Body words: List<Word>
    ): Response<WordImportResponse>
    @GET("api/words/today")
    suspend fun getTodayWords(
        @Header("Authorization") token: String
    ): Response<DailyPlanResponse>
}

data class ReviewRequest(
    val quality: Int
)

data class DailyPlanResponse(
    val newWords: List<Word>,
    val reviewWords: List<Word>,
    val completedToday: List<Word> = emptyList()
)
