package br.com.nubank.shorthener.domain.repository

import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ShortenedLink
import br.com.nubank.shorthener.domain.model.ShortenedLinkDetail
import kotlinx.coroutines.flow.Flow

/**
 * Repository for URL shortening operations.
 *
 * Handles creating short links, fetching link details, and retrieving
 * the user's link history.
 */
interface UrlShortenerRepository {

    /**
     * Creates a shortened URL from the given original URL.
     *
     * @param originalUrl The long URL to shorten.
     * @return A flow emitting the created [ShortenedLink].
     */
    fun createShortUrl(originalUrl: String): Flow<ShortenedLink>

    /**
     * Fetches details for a previously shortened link.
     *
     * @param aliasId The alias identifier of the short link.
     * @return A flow emitting the [ShortenedLinkDetail].
     */
    fun getShortLinkDetails(aliasId: String): Flow<ShortenedLinkDetail>

    /**
     * Returns all shortened links stored locally.
     *
     * @return A flow emitting the list of [LinkHistoryData].
     */
    fun getAllShortedLinks(): Flow<List<LinkHistoryData>>
}
