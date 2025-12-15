package br.com.nubank.shorthener.presentation

import app.cash.turbine.test
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ShortenedLink
import br.com.nubank.shorthener.domain.model.ValidationState
import br.com.nubank.shorthener.domain.usecase.CreateShortLinkUseCase
import br.com.nubank.shorthener.domain.usecase.DeleteLinkUseCase
import br.com.nubank.shorthener.domain.usecase.GetAllLinksUseCase
import br.com.nubank.shorthener.domain.usecase.ValidateUrlUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ShortenerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var validateUrlUseCase: ValidateUrlUseCase
    private lateinit var createShortLinkUseCase: CreateShortLinkUseCase
    private lateinit var getAllLinksUseCase: GetAllLinksUseCase
    private lateinit var deleteLinkUseCase: DeleteLinkUseCase

    private lateinit var viewModel: ShortenerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        validateUrlUseCase = mockk()
        createShortLinkUseCase = mockk()
        getAllLinksUseCase = mockk()
        deleteLinkUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): ShortenerViewModel {
        return ShortenerViewModel(
            validateUrlUseCase = validateUrlUseCase,
            createShortLinkUseCase = createShortLinkUseCase,
            getAllLinksUseCase = getAllLinksUseCase,
            deleteLinkUseCase = deleteLinkUseCase
        )
    }

    @Test
    fun `initial urlValidationState should be Idle`() = runTest {
        // Arrange
        every { getAllLinksUseCase() } returns flowOf(emptyList())

        // Act
        viewModel = createViewModel()
        advanceUntilIdle()

        // Assert
        assertTrue(viewModel.inputValidationState.value is ValidationState.Idle)
    }

    @Test
    fun `initial uiState should have isHistoryLoading true`() = runTest {
        // Arrange
        every { getAllLinksUseCase() } returns flowOf(emptyList())

        // Act
        viewModel = createViewModel()

        // Assert (before collection completes)
        assertTrue(viewModel.uiState.value.isHistoryLoading)
    }

    @Test
    fun `onUrlChanged with valid URL should emit Success`() = runTest {
        // Arrange
        val validUrl = "https://example.com"
        every { getAllLinksUseCase() } returns flowOf(emptyList())
        every { validateUrlUseCase(validUrl) } returns ValidationState.Success

        viewModel = createViewModel()
        advanceUntilIdle()

        // Act
        viewModel.inputValidationState.test {
            assertEquals(ValidationState.Idle, awaitItem())

            viewModel.onUrlChanged(validUrl)
            advanceUntilIdle()

            assertEquals(ValidationState.Success, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onUrlChanged with invalid URL should emit Error`() = runTest {
        // Arrange
        val invalidUrl = "not-a-url"
        val errorMessage = "Invalid URL format"
        every { getAllLinksUseCase() } returns flowOf(emptyList())
        every { validateUrlUseCase(invalidUrl) } returns ValidationState.Error(errorMessage)

        viewModel = createViewModel()
        advanceUntilIdle()

        // Act
        viewModel.inputValidationState.test {
            assertEquals(ValidationState.Idle, awaitItem())

            viewModel.onUrlChanged(invalidUrl)
            advanceUntilIdle()

            val errorState = awaitItem()
            assertTrue(errorState is ValidationState.Error)
            assertEquals(errorMessage, (errorState as ValidationState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onUrlChanged with blank URL should emit Idle immediately`() = runTest {
        // Arrange
        every { getAllLinksUseCase() } returns flowOf(emptyList())

        viewModel = createViewModel()
        advanceUntilIdle()

        // Act
        viewModel.onUrlChanged("")

        // Assert
        assertTrue(viewModel.inputValidationState.value is ValidationState.Idle)
    }

    @Test
    fun `uiState should update historyItems when DB emits`() = runTest {
        // Arrange
        val historyItems = listOf(
            LinkHistoryData("1", "https://original.com", "https://short.ly/1", 1000L),
            LinkHistoryData("2", "https://another.com", "https://short.ly/2", 2000L)
        )
        every { getAllLinksUseCase() } returns flowOf(historyItems)

        // Act
        viewModel = createViewModel()

        // Assert - need to subscribe to uiState to trigger the flow
        viewModel.uiState.test {
            val initialState = awaitItem() // initial value
            assertTrue(initialState.isHistoryLoading)

            val loadedState = awaitItem() // after DB emits
            assertFalse(loadedState.isHistoryLoading)
            assertEquals(historyItems, loadedState.historyItems)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState should emit error event when DB fails`() = runTest {
        // Arrange
        val errorMessage = "Database error"
        every { getAllLinksUseCase() } returns flow { throw IOException(errorMessage) }

        // Act
        viewModel = createViewModel()

        // Assert - subscribe to both flows
        viewModel.uiState.test {
            viewModel.errorEvents.test {
                advanceUntilIdle()
                assertEquals(errorMessage, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onShortenClicked should not call usecase when validation is not Success`() = runTest {
        // Arrange
        every { getAllLinksUseCase() } returns flowOf(emptyList())

        viewModel = createViewModel()
        advanceUntilIdle()

        // Validation is Idle (not Success)

        // Act
        viewModel.onShortenClicked()
        advanceUntilIdle()

        // Assert
        verify(exactly = 0) { createShortLinkUseCase(any()) }
    }

    @Test
    fun `onShortenClicked should call createShortLinkUseCase and DB updates list`() = runTest {
        // Arrange
        val url = "https://example.com"
        val shortenedLink = ShortenedLink(
            alias = "abc123",
            shortUrl = "https://short.ly/abc123",
            originalUrl = url
        )
        val newItem = LinkHistoryData("abc123", url, "https://short.ly/abc123", 1000L)

        val dbFlow = MutableSharedFlow<List<LinkHistoryData>>(replay = 1)
        dbFlow.emit(emptyList())

        every { getAllLinksUseCase() } returns dbFlow
        every { validateUrlUseCase(url) } returns ValidationState.Success
        every { createShortLinkUseCase(url) } returns flow {
            emit(shortenedLink)
            dbFlow.emit(listOf(newItem)) // DB emits new item after save
        }

        viewModel = createViewModel()

        // Subscribe and wait for initial load
        viewModel.uiState.test {
            awaitItem() // initial
            awaitItem() // loaded with empty list

            // Set validation to Success
            viewModel.onUrlChanged(url)
            advanceUntilIdle()

            // Act
            viewModel.onShortenClicked()
            advanceUntilIdle()

            // Assert: verify createShortLinkUseCase was called
            verify(exactly = 1) { createShortLinkUseCase(url) }

            // Consume remaining state updates and verify final state has the item
            cancelAndIgnoreRemainingEvents()
        }

        // Final assertion: DB should have emitted the new item
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.historyItems.size)
        assertEquals("abc123", viewModel.uiState.value.historyItems[0].id)
    }

    @Test
    fun `onShortenClicked should emit error event on failure`() = runTest {
        // Arrange
        val url = "https://example.com"
        val errorMessage = "Server error"

        every { getAllLinksUseCase() } returns flowOf(emptyList())
        every { validateUrlUseCase(url) } returns ValidationState.Success
        every { createShortLinkUseCase(url) } returns flow { throw IOException(errorMessage) }

        viewModel = createViewModel()
        advanceUntilIdle()

        // Set validation to Success
        viewModel.onUrlChanged(url)
        advanceUntilIdle()

        // Act & Assert
        viewModel.errorEvents.test {
            viewModel.onShortenClicked()
            advanceUntilIdle()

            assertEquals(errorMessage, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertFalse(viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun `onDeleteClicked should call deleteLinkUseCase with correct id`() = runTest {
        val linkId = "alias123"
        every { getAllLinksUseCase() } returns flowOf(emptyList())

        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDeleteClicked(linkId)
        advanceUntilIdle()

        coVerify(exactly = 1) { deleteLinkUseCase(linkId) }
    }
}
