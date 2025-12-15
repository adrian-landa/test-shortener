package br.com.nubank.shorthener.presentation

import app.cash.turbine.test
import br.com.nubank.shorthener.data.remote.models.LinkDataResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ValidationState
import br.com.nubank.shorthener.domain.usecase.CreateShortLinkUseCase
import br.com.nubank.shorthener.domain.usecase.GetAllLinksUseCase
import br.com.nubank.shorthener.domain.usecase.ValidateUrlUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    private lateinit var viewModel: ShortenerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        validateUrlUseCase = mockk()
        createShortLinkUseCase = mockk()
        getAllLinksUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): ShortenerViewModel {
        return ShortenerViewModel(
            validateUrlUseCase = validateUrlUseCase,
            createShortLinkUseCase = createShortLinkUseCase,
            getAllLinksUseCase = getAllLinksUseCase
        )
    }

    // region Initial State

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

    // endregion

    // region URL Validation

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

    // endregion

    // region Load History

    @Test
    fun `loadHistory should update historyItems on success`() = runTest {
        // Arrange
        val historyItems = listOf(
            LinkHistoryData("1", "https://original.com", "https://short.ly/1", 1000L),
            LinkHistoryData("2", "https://another.com", "https://short.ly/2", 2000L)
        )
        every { getAllLinksUseCase() } returns flowOf(historyItems)

        // Act
        viewModel = createViewModel()
        advanceUntilIdle()

        // Assert
        assertFalse(viewModel.uiState.value.isHistoryLoading)
        assertEquals(historyItems, viewModel.uiState.value.historyItems)
    }

    @Test
    fun `loadHistory should set error on failure`() = runTest {
        // Arrange
        val errorMessage = "Network error"
        every { getAllLinksUseCase() } returns flow { throw IOException(errorMessage) }

        // Act
        viewModel = createViewModel()
        advanceUntilIdle()

        // Assert
        assertFalse(viewModel.uiState.value.isHistoryLoading)
        assertEquals(errorMessage, viewModel.uiState.value.errorMessage)
    }

    // endregion

    // region Submit (Shorten)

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
    fun `onShortenClicked should set isSubmitting true then false on success`() = runTest {
        // Arrange
        val url = "https://example.com"
        val response = ShortenUrlResponse(
            alias = "abc123",
            links = LinkDataResponse(self = "/api/alias/abc123", short = "https://short.ly/abc123")
        )

        every { getAllLinksUseCase() } returns flowOf(emptyList())
        every { validateUrlUseCase(url) } returns ValidationState.Success
        every { createShortLinkUseCase(url) } returns flowOf(response)

        viewModel = createViewModel()
        advanceUntilIdle()

        // Set validation to Success
        viewModel.onUrlChanged(url)
        advanceUntilIdle()

        // Act & Assert
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isSubmitting)

            viewModel.onShortenClicked()

            val submittingState = awaitItem()
            assertTrue(submittingState.isSubmitting)

            val completedState = awaitItem()
            assertFalse(completedState.isSubmitting)
            assertEquals(1, completedState.historyItems.size)
            assertEquals("abc123", completedState.historyItems[0].id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onShortenClicked should set error on failure`() = runTest {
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

        // Act
        viewModel.onShortenClicked()
        advanceUntilIdle()

        // Assert
        assertFalse(viewModel.uiState.value.isSubmitting)
        assertEquals(errorMessage, viewModel.uiState.value.errorMessage)
    }

    // endregion

    // region Clear Error

    @Test
    fun `clearError should reset errorMessage to null`() = runTest {
        // Arrange
        every { getAllLinksUseCase() } returns flow { throw IOException("Error") }

        viewModel = createViewModel()
        advanceUntilIdle()

        // Error is set
        assertEquals("Error", viewModel.uiState.value.errorMessage)

        // Act
        viewModel.clearError()

        // Assert
        assertEquals(null, viewModel.uiState.value.errorMessage)
    }

    // endregion
}