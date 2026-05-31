package com.english.minlishapp.data.model

import com.google.gson.annotations.SerializedName

data class Deck(
    @SerializedName(value = "_id", alternate = ["id"]) val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("tags") val tags: List<String> = emptyList(),
    @SerializedName("createdAt") val createdAt: Long = System.currentTimeMillis(),
    @SerializedName("wordCount") val wordCount: Int = 0
)

data class DeckListResponse(
    @SerializedName("data") val data: List<Deck> = emptyList(),
    @SerializedName("message") val message: String? = null
)

data class DeckResponse(
    @SerializedName("data") val data: Deck? = null,
    @SerializedName("message") val message: String? = null
)

data class DeleteDeckResponse(
    @SerializedName("message") val message: String? = null
)
