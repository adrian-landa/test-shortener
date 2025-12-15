package br.com.nubank.shorthener.domain

import br.com.nubank.common.extensions.toSimpleDate

/**
 * Represents a single entry in the shortened-links history.
 *
 * This model is meant to be displayed in UI lists (recently shortened URLs).
 *
 * @property id Unique identifier for the entry (can be a UUID or backend id).
 * @property originalUrl The original long URL provided by the user.
 * @property shortUrl The generated shortened URL (alias result).
 * @property creationTimestamp The creation time of this entry in Unix epoch.
 * Recommended: epoch milliseconds (13 digits).
 */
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
