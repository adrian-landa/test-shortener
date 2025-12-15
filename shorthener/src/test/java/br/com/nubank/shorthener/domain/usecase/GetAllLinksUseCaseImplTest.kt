package br.com.nubank.shorthener.domain.usecase

import app.cash.turbine.test
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetAllLinksUseCaseImplTest {

    private lateinit var repository: UrlShortenerRepository
    private lateinit var useCase: GetAllLinksUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetAllLinksUseCaseImpl(repository)
    }

    @Test
    fun `invoke should emit list of LinkHistoryData from repository`() = runTest {
        val expectedLinks = listOf(
            LinkHistoryData(
                id = "alias1",
                originalUrl = "https://example.com/1",
                shortUrl = "https://short.url/alias1",
                creationTimestamp = 1000L
            ),
            LinkHistoryData(
                id = "alias2",
                originalUrl = "https://example.com/2",
                shortUrl = "https://short.url/alias2",
                creationTimestamp = 2000L
            )
        )

        every { repository.getAllShortedLinks() } returns flowOf(expectedLinks)

        useCase().test {
            val result = awaitItem()
            assertEquals(2, result.size)
            assertEquals("alias1", result[0].id)
            assertEquals("https://example.com/1", result[0].originalUrl)
            assertEquals("https://short.url/alias1", result[0].shortUrl)
            assertEquals(1000L, result[0].creationTimestamp)
            assertEquals("alias2", result[1].id)
            awaitComplete()
        }

        verify(exactly = 1) { repository.getAllShortedLinks() }
    }

    @Test
    fun `invoke should emit empty list when repository returns empty`() = runTest {
        every { repository.getAllShortedLinks() } returns flowOf(emptyList())

        useCase().test {
            val result = awaitItem()
            assertTrue(result.isEmpty())
            awaitComplete()
        }
    }

    @Test
    fun `invoke should propagate error from repository`() = runTest {
        val expectedException = RuntimeException("Database error")

        every { repository.getAllShortedLinks() } returns kotlinx.coroutines.flow.flow {
            throw expectedException
        }

        useCase().test {
            val error = awaitError()
            assertEquals("Database error", error.message)
        }
    }
}
