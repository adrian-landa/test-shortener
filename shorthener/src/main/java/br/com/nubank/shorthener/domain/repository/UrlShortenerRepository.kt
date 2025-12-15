package br.com.nubank.shorthener.domain.repository

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.domain.LinkHistoryData
import kotlinx.coroutines.flow.Flow

interface UrlShortenerRepository {

    fun createShortUrl(originalUrl: String): Flow<ShortenUrlResponse>

    fun getShortLinkDetails(aliasId: String): Flow<ShortenDetailUrlResponse>

    fun getAllShortedLinks(): Flow<List<LinkHistoryData>>
}