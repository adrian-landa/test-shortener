package br.com.nubank.shorthener.data.repository

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class UrlShortenerRepositoryImpl @Inject constructor(
    private val remoteDataSource: UrlShortenerDataSource
) : UrlShortenerRepository {

    override fun createShortUrl(originalUrl: String): Flow<ShortenUrlResponse> {
        return remoteDataSource.createAlias(originalUrl)
    }

    override fun getShortLinkDetails(aliasId: String): Flow<ShortenDetailUrlResponse> {
        return remoteDataSource.getShortLinkDetails(aliasId)
    }

    override fun getAllShortedLinks(): Flow<List<LinkHistoryData>> {
        // TODO: Connect to local database when implemented
        return flowOf(emptyList())
    }
}