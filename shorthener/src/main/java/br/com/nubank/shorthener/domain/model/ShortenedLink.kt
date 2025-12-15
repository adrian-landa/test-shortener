package br.com.nubank.shorthener.domain.model

data class ShortenedLink(
    val alias: String,
    val shortUrl: String,
    val originalUrl: String
)
