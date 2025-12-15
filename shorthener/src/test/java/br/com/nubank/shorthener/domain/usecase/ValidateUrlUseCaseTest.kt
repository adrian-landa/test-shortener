package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.model.ValidationState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ValidateUrlUseCaseTest {

    private lateinit var useCase: ValidateUrlUseCase

    @Before
    fun setUp() {
        useCase = ValidateUrlUseCaseImpl()
    }

    @Test
    fun `invoke should return Success for valid URL with https`() {
        // Arrange
        val url = "https://example.com"

        // Act
        val result = useCase(url)

        // Assert
        assertTrue(result is ValidationState.Success)
    }

    @Test
    fun `invoke should return Success for valid URL with http`() {
        // Arrange
        val url = "http://example.com/path?query=value"

        // Act
        val result = useCase(url)

        // Assert
        assertTrue(result is ValidationState.Success)
    }

    @Test
    fun `invoke should return Idle for empty URL`() {
        // Arrange
        val url = ""

        // Act
        val result = useCase(url)

        // Assert
        assertTrue(result is ValidationState.Idle)
    }

    @Test
    fun `invoke should return Idle for blank URL`() {
        // Arrange
        val url = "   "

        // Act
        val result = useCase(url)

        // Assert
        assertTrue(result is ValidationState.Idle)
    }

    @Test
    fun `invoke should return Error for URL without scheme`() {
        // Arrange
        val url = "example.com"

        // Act
        val result = useCase(url)

        // Assert
        assertTrue(result is ValidationState.Error)
        assertEquals(
            ValidateUrlUseCaseImpl.ERROR_INVALID_FORMAT,
            (result as ValidationState.Error).message
        )
    }

    @Test
    fun `invoke should return Error for invalid URL format`() {
        // Arrange
        val url = "not a valid url"

        // Act
        val result = useCase(url)

        // Assert
        assertTrue(result is ValidationState.Error)
        assertEquals(
            ValidateUrlUseCaseImpl.ERROR_INVALID_FORMAT,
            (result as ValidationState.Error).message
        )
    }

    @Test
    fun `invoke should return Error for URL with only scheme`() {
        // Arrange
        val url = "https://"

        // Act
        val result = useCase(url)

        // Assert
        assertTrue(result is ValidationState.Error)
        assertEquals(
            ValidateUrlUseCaseImpl.ERROR_INVALID_FORMAT,
            (result as ValidationState.Error).message
        )
    }
}
