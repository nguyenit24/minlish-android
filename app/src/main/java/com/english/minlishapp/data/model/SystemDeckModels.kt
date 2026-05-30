package com.english.minlishapp.data.model

import com.google.gson.annotations.SerializedName

data class SystemDeck(
    @SerializedName(value = "_id", alternate = ["id"]) val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("tags") val tags: List<String> = emptyList(),
    @SerializedName("wordCount") val wordCount: Int = 0
)

data class SystemWord(
    @SerializedName(value = "_id", alternate = ["id"]) val id: String,
    @SerializedName("word") val word: String,
    @SerializedName("pronunciation") val pronunciation: String = "",
    @SerializedName("meaning") val meaning: String,
    @SerializedName("descriptionEn") val descriptionEn: String = "",
    @SerializedName("example") val example: String = "",
    @SerializedName("collocation") val collocation: String = "",
    @SerializedName("relatedWords") val relatedWords: String = "",
    @SerializedName("note") val note: String = ""
)

data class CloneDeckResponse(
    @SerializedName("message") val message: String,
    @SerializedName("deck") val deck: Deck
)

data class CloneWordsRequest(
    @SerializedName("targetDeckId") val targetDeckId: String,
    @SerializedName("systemWordIds") val systemWordIds: List<String>
)

data class CloneWordsResponse(
    @SerializedName("message") val message: String,
    @SerializedName("count") val count: Int
)

data class SystemDeckListResponse(
    @SerializedName("data") val data: List<SystemDeck> = emptyList(),
    @SerializedName("message") val message: String? = null
)

data class SystemWordListResponse(
    @SerializedName("data") val data: List<SystemWord> = emptyList(),
    @SerializedName("message") val message: String? = null
)

