package com.english.minlishapp.data.model

import com.google.gson.annotations.SerializedName

data class Deck(
    @SerializedName("_id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("tags") val tags: List<String> = emptyList(),
    @SerializedName("createdAt") val createdAt: Long = System.currentTimeMillis(),
    @SerializedName("wordCount") val wordCount: Int = 0
)
