package br.com.nubank.shorthener.domain

import br.com.nubank.common.extensions.toSimpleDate

data class LinkHistoryData(
    val id: String,
    val originalUrl: String,
    val shortUrl: String,
    val creationTimestamp: Long
) {
    val formattedDate: String
        get() = creationTimestamp.toSimpleDate()

    val displayShortUrl: String
        get() = "alias/$id"
}
