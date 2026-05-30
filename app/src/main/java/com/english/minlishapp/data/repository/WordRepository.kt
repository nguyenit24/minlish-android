package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.DeleteWordResponse
import com.english.minlishapp.data.model.Word
import com.english.minlishapp.data.model.WordImportResponse
import com.english.minlishapp.data.network.WordApiService
import java.util.UUID
import retrofit2.Response

class WordRepository(
    private val apiService: WordApiService
) {
    suspend fun getWords(deckId: String, token: String? = null): Response<List<Word>> =
        apiService.getWords("Bearer $token", deckId)

    suspend fun addWord(
        deckId: String,
        word: String,
        pronunciation: String,
        meaning: String,
        descriptionEn: String,
        example: String,
        collocation: String,
        relatedWords: String,
        note: String,
        token: String? = null
    ): Response<Word> {
        val newWord = Word(
            id = UUID.randomUUID().toString(),
            deckId = deckId,
            word = word,
            pronunciation = pronunciation,
            meaning = meaning,
            descriptionEn = descriptionEn,
            example = example,
            collocation = collocation,
            relatedWords = relatedWords,
            note = note,
            createdAt = System.currentTimeMillis()
        )

        return apiService.addWord("Bearer $token", newWord)
    }

    suspend fun updateWord(
        id: String,
        deckId: String,
        word: String,
        pronunciation: String,
        meaning: String,
        descriptionEn: String,
        example: String,
        collocation: String,
        relatedWords: String,
        note: String,
        token: String? = null
    ): Response<Word> {
        val updatedWord = Word(
            id = id,
            deckId = deckId,
            word = word,
            pronunciation = pronunciation,
            meaning = meaning,
            descriptionEn = descriptionEn,
            example = example,
            collocation = collocation,
            relatedWords = relatedWords,
            note = note,
            createdAt = System.currentTimeMillis()
        )
        return apiService.updateWord("Bearer $token", id, updatedWord)
    }

    suspend fun deleteWord(wordId: String, deckId: String, token: String?): Response<DeleteWordResponse> {
        val authHeader = "Bearer $token"
        return apiService.deleteWord(authHeader, wordId)
    }

    suspend fun reviewWord(deckId: String, wordId: String, quality: Int, token: String?): Response<Word> {
        val authHeader = "Bearer $token"
        return apiService.reviewWord(authHeader, wordId, com.english.minlishapp.data.network.ReviewRequest(quality))
    }

    suspend fun importWords(deckId: String, newWords: List<Word>, token: String? = null): Response<WordImportResponse> {
        val wordsToInsert = newWords.map {
            it.copy(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                createdAt = System.currentTimeMillis()
            )
        }
        return apiService.importWords("Bearer $token", deckId, wordsToInsert)
    }

    suspend fun getTodayWords(token: String?): Response<com.english.minlishapp.data.network.DailyPlanResponse> {
        return apiService.getTodayWords("Bearer $token")
    }
}
