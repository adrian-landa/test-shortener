package br.com.nubank.shorthener.data.repository

import br.com.nubank.shorthener.data.remote.models.LinkDataResponse
import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UrlShortenerRepositoryImplTest {

    private val dataSource: UrlShortenerDataSource = mockk()
    private lateinit var repository: UrlShortenerRepositoryImpl

    @Before
    fun setUp() {
        repository = UrlShortenerRepositoryImpl(dataSource)
    }

    @Test
    fun `createShortUrl should emit response from dataSource`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedResponse = ShortenUrlResponse(
            alias = "abc123",
            links = LinkDataResponse(
                self = "/api/alias/abc123",
                short = "https://short.url/abc123"
            )
        )

        every { dataSource.createAlias(originalUrl) } returns flowOf(expectedResponse)

        // Act
        val result = repository.createShortUrl(originalUrl).first()

        // Assert
        assertEquals(expectedResponse, result)

        verify(exactly = 1) { dataSource.createAlias(originalUrl) }
    }


    @Test
    fun `getShortLinkDetails should emit response from dataSource`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val expectedResponse = ShortenDetailUrlResponse(url = "https://example.com")

        every { dataSource.getShortLinkDetails(aliasId) } returns flowOf(expectedResponse)

        // Act
        val result = repository.getShortLinkDetails(aliasId).first()

        // Assert
        assertEquals(expectedResponse, result)

        verify(exactly = 1) { dataSource.getShortLinkDetails(aliasId) }
    }


    @Test
    fun `getAllShortedLinks should return empty list when no data`() = runTest {
        // Act
        val result = repository.getAllShortedLinks().first()

        // Assert
        assertTrue(result.isEmpty())
    }

}