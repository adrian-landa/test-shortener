package br.com.nubank.shorthener.data.remote.models

import com.google.gson.annotations.SerializedName


data class ShortenUrlResponse(
    @SerializedName("alias")
    val alias: String,

    @SerializedName("_links")
    val links: LinkDataResponse
)

data class LinkDataResponse(
    @SerializedName("self")
    val self: String,
    
    @SerializedName("short")
    val short: String
)
