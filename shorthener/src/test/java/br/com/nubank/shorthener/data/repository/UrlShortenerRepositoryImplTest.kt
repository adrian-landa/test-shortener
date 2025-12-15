package br.com.nubank.shorthener.data.repository

import app.cash.turbine.test
import br.com.nubank.database.entity.ShortenedUrlEntity
import br.com.nubank.shorthener.data.local.UrlShortenerLocalDataSource
import br.com.nubank.shorthener.data.remote.models.LinkDataResponse
import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UrlShortenerRepositoryImplTest {

    private lateinit var remoteDataSource: UrlShortenerDataSource
    private lateinit var localDataSource: UrlShortenerLocalDataSource
    private lateinit var repository: UrlShortenerRepositoryImpl

    @Before
    fun setUp() {
        remoteDataSource = mockk()
        localDataSource = mockk(relaxed = true)
        repository = UrlShortenerRepositoryImpl(remoteDataSource, localDataSource)
    }

    @Test
    fun `createShortUrl should emit domain model mapped from response`() = runTest {
        val originalUrl = "https://example.com"
        val response = ShortenUrlResponse(
            alias = "abc123",
            links = LinkDataResponse(
                self = "/api/alias/abc123",
                short = "https://short.url/abc123"
            )
        )

        every { remoteDataSource.createShortLink(originalUrl) } returns flowOf(response)

        val result = repository.createShortUrl(originalUrl).first()

        assertEquals("abc123", result.alias)
        assertEquals("https://short.url/abc123", result.shortUrl)
        assertEquals(originalUrl, result.originalUrl)
        verify(exactly = 1) { remoteDataSource.createShortLink(originalUrl) }
    }

    @Test
    fun `createShortUrl should save to local database on success`() = runTest {
        val originalUrl = "https://example.com/long-url"
        val response = ShortenUrlResponse(
            alias = "abc123",
            links = LinkDataResponse(
                self = "https://api.short.url/abc123",
                short = "https://short.url/abc123"
            )
        )
        every { remoteDataSource.createShortLink(originalUrl) } returns flowOf(response)

        val entitySlot = slot<ShortenedUrlEntity>()
        coEvery { localDataSource.save(capture(entitySlot)) } returns Unit

        repository.createShortUrl(originalUrl).test {
            awaitItem()
            awaitComplete()
        }

        coVerify { localDataSource.save(any()) }

        val savedEntity = entitySlot.captured
        assertEquals("abc123", savedEntity.id)
        assertEquals(originalUrl, savedEntity.originalUrl)
        assertEquals("https://short.url/abc123", savedEntity.shortUrl)
    }

    @Test
    fun `getShortLinkDetails should emit domain model mapped from response`() = runTest {
        val aliasId = "abc123"
        val response = ShortenDetailUrlResponse(url = "https://example.com")

        every { remoteDataSource.getShortLinkDetails(aliasId) } returns flowOf(response)

        val result = repository.getShortLinkDetails(aliasId).first()

        assertEquals("https://example.com", result.originalUrl)
        verify(exactly = 1) { remoteDataSource.getShortLinkDetails(aliasId) }
    }

    @Test
    fun `getAllShortedLinks should return data from local database`() = runTest {
        val entities = listOf(
            ShortenedUrlEntity(
                id = "alias1",
                originalUrl = "https://example.com/1",
                shortUrl = "https://short.url/alias1",
                createdAt = 1000L
            ),
            ShortenedUrlEntity(
                id = "alias2",
                originalUrl = "https://example.com/2",
                shortUrl = "https://short.url/alias2",
                createdAt = 2000L
            )
        )
        every { localDataSource.findAll() } returns flowOf(entities)

        repository.getAllShortedLinks().test {
            val result = awaitItem()
            assertEquals(2, result.size)
            assertEquals("alias1", result[0].id)
            assertEquals("https://example.com/1", result[0].originalUrl)
            assertEquals("https://short.url/alias1", result[0].shortUrl)
            assertEquals(1000L, result[0].creationTimestamp)
            awaitComplete()
        }
    }

    @Test
    fun `getAllShortedLinks should return empty list when local is empty`() = runTest {
        every { localDataSource.findAll() } returns flowOf(emptyList())

        val result = repository.getAllShortedLinks().first()

        assertTrue(result.isEmpty())
    }
}
