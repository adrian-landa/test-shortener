package br.com.nubank.shorthener.data.remote.models

import com.google.gson.annotations.SerializedName

/**
 * Request body for creating a new short alias.
 * Contract: {"url":"<the url>"}
 */
data class ShortenUrlRequest(
    @SerializedName("url")
    val url: String
)
