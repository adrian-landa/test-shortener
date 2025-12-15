package br.com.nubank.shorthener.domain.repository

import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ShortenedLink
import br.com.nubank.shorthener.domain.model.ShortenedLinkDetail
import kotlinx.coroutines.flow.Flow

interface UrlShortenerRepository {

    fun createShortUrl(originalUrl: String): Flow<ShortenedLink>

    fun getShortLinkDetails(aliasId: String): Flow<ShortenedLinkDetail>

    fun getAllShortedLinks(): Flow<List<LinkHistoryData>>

    suspend fun deleteLink(id: String)
}
