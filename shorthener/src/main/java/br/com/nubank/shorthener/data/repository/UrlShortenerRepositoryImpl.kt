package br.com.nubank.shorthener.data.repository

import br.com.nubank.shorthener.data.local.UrlShortenerLocalDataSource
import br.com.nubank.shorthener.data.mapper.toDomainList
import br.com.nubank.shorthener.data.mapper.toEntity
import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

class UrlShortenerRepositoryImpl @Inject constructor(
    private val remoteDataSource: UrlShortenerDataSource,
    private val localDataSource: UrlShortenerLocalDataSource
) : UrlShortenerRepository {

    override fun createShortUrl(originalUrl: String): Flow<ShortenUrlResponse> {
        return remoteDataSource.createAlias(originalUrl)
            .onEach { response ->
                val entity = response.toEntity(originalUrl)
                localDataSource.save(entity)
            }
    }

    override fun getShortLinkDetails(aliasId: String): Flow<ShortenDetailUrlResponse> {
        return remoteDataSource.getShortLinkDetails(aliasId)
    }

    override fun getAllShortedLinks(): Flow<List<LinkHistoryData>> {
        return localDataSource.findAll().map { entities ->
            entities.toDomainList()
        }
    }
}