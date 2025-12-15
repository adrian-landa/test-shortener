package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class DeleteLinkUseCaseImplTest {

    private lateinit var repository: UrlShortenerRepository
    private lateinit var useCase: DeleteLinkUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = DeleteLinkUseCaseImpl(repository)
    }

    @Test
    fun `invoke should call repository deleteLink with correct id`() = runTest {
        val linkId = "alias123"
        coEvery { repository.deleteLink(linkId) } just runs

        useCase(linkId)

        coVerify(exactly = 1) { repository.deleteLink(linkId) }
    }

    @Test
    fun `invoke should propagate exception from repository`() = runTest {
        val linkId = "alias123"
        val expectedException = RuntimeException("Database error")
        coEvery { repository.deleteLink(linkId) } throws expectedException

        try {
            useCase(linkId)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assert(e.message == "Database error")
        }
    }
}
