package br.com.nubank.shorthener.data.remote.models

import com.google.gson.annotations.SerializedName


data class ShortenDetailUrlResponse(
    @SerializedName("url")
    val url: String
)
