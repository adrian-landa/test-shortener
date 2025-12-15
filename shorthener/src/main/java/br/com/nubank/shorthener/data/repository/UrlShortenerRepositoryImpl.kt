package br.com.nubank.shorthener.data.repository

import br.com.nubank.shorthener.data.local.UrlShortenerLocalDataSource
import br.com.nubank.shorthener.data.mapper.toDomain
import br.com.nubank.shorthener.data.mapper.toDomainList
import br.com.nubank.shorthener.data.mapper.toEntity
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ShortenedLink
import br.com.nubank.shorthener.domain.model.ShortenedLinkDetail
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * Implementation of [UrlShortenerRepository].
 *
 * Coordinates between remote and local data sources to create short links
 * and persist them for offline access.
 */
class UrlShortenerRepositoryImpl @Inject constructor(
    private val remoteDataSource: UrlShortenerDataSource,
    private val localDataSource: UrlShortenerLocalDataSource
) : UrlShortenerRepository {


    override fun createShortUrl(originalUrl: String): Flow<ShortenedLink> {
        return remoteDataSource.createShortLink(originalUrl)
            .onEach { response ->
                localDataSource.save(response.toEntity(originalUrl))
            }
            .map { response ->
                response.toDomain(originalUrl)
            }
    }

    override fun getShortLinkDetails(aliasId: String): Flow<ShortenedLinkDetail> {
        return remoteDataSource.getShortLinkDetails(aliasId)
            .map { it.toDomain() }
    }

    override fun getAllShortedLinks(): Flow<List<LinkHistoryData>> {
        return localDataSource.findAll().map { it.toDomainList() }
    }

    override suspend fun deleteLink(id: String) {
        localDataSource.deleteById(id)
    }
}
