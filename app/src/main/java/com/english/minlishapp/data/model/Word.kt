package com.english.minlishapp.data.model

import com.google.gson.annotations.SerializedName

data class Word(
    @SerializedName("_id") val id: String,
    @SerializedName("deckId") val deckId: String,
    @SerializedName("word") val word: String,
    @SerializedName("pronunciation") val pronunciation: String = "",
    @SerializedName("meaning") val meaning: String,
    @SerializedName("descriptionEn") val descriptionEn: String = "",
    @SerializedName("example") val example: String = "",
    @SerializedName("collocation") val collocation: String = "",
    @SerializedName("relatedWords") val relatedWords: String = "",
    @SerializedName("note") val note: String = "",
    @SerializedName("createdAt") val createdAt: Long = System.currentTimeMillis(),
    @SerializedName("srs") val srs: SrsData? = null
)

data class SrsData(
    @SerializedName("repetition") val repetition: Int = 0,
    @SerializedName("interval") val interval: Int = 0,
    @SerializedName("easeFactor") val easeFactor: Float = 2.5f,
    @SerializedName("nextReview") val nextReview: Long = 0L
)
