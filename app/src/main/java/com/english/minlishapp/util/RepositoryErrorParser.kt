package com.english.minlishapp.util

import org.json.JSONObject

fun extractBackendMessage(errorBody: String?, fallback: String): String {
    val raw = errorBody?.trim().orEmpty()
    if (raw.isBlank()) return fallback

    return try {
        val json = JSONObject(raw)
        json.optString("message").takeIf { it.isNotBlank() } ?: raw
    } catch (_: Exception) {
        raw
    }
}
