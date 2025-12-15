package br.com.nubank.shorthener.domain.usecase

import app.cash.turbine.test
import br.com.nubank.shorthener.domain.model.ShortenedLink
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CreateShortLinkUseCaseImplTest {

    private lateinit var repository: UrlShortenerRepository
    private lateinit var useCase: CreateShortLinkUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = CreateShortLinkUseCaseImpl(repository)
    }

    @Test
    fun `invoke should emit ShortenedLink from repository`() = runTest {
        val originalUrl = "https://example.com"
        val expectedLink = ShortenedLink(
            alias = "abc123",
            shortUrl = "https://short.url/abc123",
            originalUrl = originalUrl
        )

        every { repository.createShortUrl(originalUrl) } returns flowOf(expectedLink)

        useCase(originalUrl).test {
            val result = awaitItem()
            assertEquals(expectedLink.alias, result.alias)
            assertEquals(expectedLink.shortUrl, result.shortUrl)
            assertEquals(expectedLink.originalUrl, result.originalUrl)
            awaitComplete()
        }

        verify(exactly = 1) { repository.createShortUrl(originalUrl) }
    }

    @Test
    fun `invoke should propagate error from repository`() = runTest {
        val originalUrl = "https://example.com"
        val expectedException = RuntimeException("Network error")

        every { repository.createShortUrl(originalUrl) } returns kotlinx.coroutines.flow.flow {
            throw expectedException
        }

        useCase(originalUrl).test {
            val error = awaitError()
            assertEquals("Network error", error.message)
        }
    }
}
