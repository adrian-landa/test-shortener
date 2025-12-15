package br.com.nubank.shorthener.domain.usecase

import app.cash.turbine.test
import br.com.nubank.shorthener.domain.model.ShortenedLinkDetail
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetShortLinkDetailUseCaseImplTest {

    private lateinit var repository: UrlShortenerRepository
    private lateinit var useCase: GetShortLinkDetailUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetShortLinkDetailUseCaseImpl(repository)
    }

    @Test
    fun `invoke should emit ShortenedLinkDetail from repository`() = runTest {
        val aliasId = "abc123"
        val expectedDetail = ShortenedLinkDetail(originalUrl = "https://example.com/original")

        every { repository.getShortLinkDetails(aliasId) } returns flowOf(expectedDetail)

        useCase(aliasId).test {
            val result = awaitItem()
            assertEquals(expectedDetail.originalUrl, result.originalUrl)
            awaitComplete()
        }

        verify(exactly = 1) { repository.getShortLinkDetails(aliasId) }
    }

    @Test
    fun `invoke should propagate error from repository`() = runTest {
        val aliasId = "abc123"
        val expectedException = RuntimeException("Not found")

        every { repository.getShortLinkDetails(aliasId) } returns kotlinx.coroutines.flow.flow {
            throw expectedException
        }

        useCase(aliasId).test {
            val error = awaitError()
            assertEquals("Not found", error.message)
        }
    }
}
