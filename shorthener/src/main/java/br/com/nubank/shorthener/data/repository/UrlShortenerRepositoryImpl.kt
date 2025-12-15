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

    /**
     * Creates a short URL via the remote API and saves it locally.
     *
     * The link is persisted right after the API responds, so it shows up
     * in the history immediately.
     */
    override fun createShortUrl(originalUrl: String): Flow<ShortenedLink> {
        return remoteDataSource.createShortLink(originalUrl)
            .onEach { response ->
                val entity = response.toEntity(originalUrl)
                localDataSource.save(entity)
            }
            .map { response ->
                response.toDomain(originalUrl)
            }
    }

    /**
     * Fetches link details from the remote API.
     */
    override fun getShortLinkDetails(aliasId: String): Flow<ShortenedLinkDetail> {
        return remoteDataSource.getShortLinkDetails(aliasId)
            .map { response ->
                response.toDomain()
            }
    }

    /**
     * Returns all links from local storage, mapped to domain models.
     */
    override fun getAllShortedLinks(): Flow<List<LinkHistoryData>> {
        return localDataSource.findAll().map { entities ->
            entities.toDomainList()
        }
    }
}
