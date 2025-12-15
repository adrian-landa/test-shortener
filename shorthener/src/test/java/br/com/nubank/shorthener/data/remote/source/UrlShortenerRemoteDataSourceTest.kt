package br.com.nubank.shorthener.data.remote.source

import br.com.nubank.shorthener.data.remote.api.ShortenerApi
import br.com.nubank.shorthener.data.remote.models.ShortenUrlRequest
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import org.junit.Assert

import io.mockk.confirmVerified
import io.mockk.coEvery
import io.mockk.mockk
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class UrlShortenerRemoteDataSourceTest {

    private val apiService: ShortenerApi = mockk()
    private lateinit var subject: UrlShortenerRemoteDataSource

    @Before
    fun setUp() {
        subject = UrlShortenerRemoteDataSource(apiService)
    }

    // region createAlias

    @Test
    fun `createAlias should return success when api returns response`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedRequest = ShortenUrlRequest(url = originalUrl)
        val expectedResponse: ShortenUrlResponse = mockk()

        coEvery { apiService.createAlias(expectedRequest) } returns expectedResponse

        // Act
        val result = subject.createAlias(originalUrl)

        // Assert
        Assert.assertTrue(result.isSuccess)
        Assert.assertEquals(expectedRequest,result.getOrNull())

        coVerifyExactly(1) { apiService.createAlias(expectedRequest) }
        confirmVerified(apiService)
    }

    @Test
    fun `createAlias should return failure when api throws HttpException`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedRequest = ShortenUrlRequest(url = originalUrl)
        val httpException = httpException(code = 400, message = "Bad Request")

        coEvery { apiService.createAlias(expectedRequest) } throws httpException

        // Act
        val result = subject.createAlias(originalUrl)

        // Assert
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isSameInstanceAs(httpException)

        coVerifyExactly(1) { apiService.createAlias(expectedRequest) }
        confirmVerified(apiService)
    }

    @Test
    fun `createAlias should return failure when api throws IOException`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedRequest = ShortenUrlRequest(url = originalUrl)
        val ioException = IOException("No internet")

        coEvery { apiService.createAlias(expectedRequest) } throws ioException

        // Act
        val result = subject.createAlias(originalUrl)

        // Assert
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isSameInstanceAs(ioException)

        coVerifyExactly(1) { apiService.createAlias(expectedRequest) }
        confirmVerified(apiService)
    }

    @Test
    fun `createAlias should return failure when api throws unexpected exception`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedRequest = ShortenUrlRequest(url = originalUrl)
        val unexpected = IllegalStateException("Boom")

        coEvery { apiService.createAlias(expectedRequest) } throws unexpected

        // Act
        val result = subject.createAlias(originalUrl)

        // Assert
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isSameInstanceAs(unexpected)

        coVerifyExactly(1) { apiService.createAlias(expectedRequest) }
        confirmVerified(apiService)
    }

    // endregion

    // region readAlias

    @Test
    fun `readAlias should return success when api returns response`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val expectedResponse: ShortenDetailUrlResponse = mockk()

        coEvery { apiService.readAlias(aliasId) } returns expectedResponse

        // Act
        val result = subject.getShortLinkDetails(aliasId)

        // Assert
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isSameInstanceAs(expectedResponse)

        coVerifyExactly(1) { apiService.readAlias(aliasId) }
        confirmVerified(apiService)
    }

    @Test
    fun `readAlias should return failure when api throws HttpException`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val httpException = httpException(code = 404, message = "Not Found")

        coEvery { apiService.readAlias(aliasId) } throws httpException

        // Act
        val result = subject.getShortLinkDetails(aliasId)

        // Assert
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isSameInstanceAs(httpException)

        coVerifyExactly(1) { apiService.readAlias(aliasId) }
        confirmVerified(apiService)
    }

    @Test
    fun `readAlias should return failure when api throws IOException`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val ioException = IOException("Timeout")

        coEvery { apiService.readAlias(aliasId) } throws ioException

        // Act
        val result = subject.getShortLinkDetails(aliasId)

        // Assert
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isSameInstanceAs(ioException)

        coVerifyExactly(1) { apiService.readAlias(aliasId) }
        confirmVerified(apiService)
    }

    @Test
    fun `readAlias should return failure when api throws unexpected exception`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val unexpected = RuntimeException("Crash")

        coEvery { apiService.readAlias(aliasId) } throws unexpected

        // Act
        val result = subject.getShortLinkDetails(aliasId)

        // Assert
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isSameInstanceAs(unexpected)

        coVerifyExactly(1) { apiService.readAlias(aliasId) }
        confirmVerified(apiService)
    }

    // endregion

    private fun httpException(code: Int, message: String): HttpException {
        val mediaType = "application/json".toMediaType()
        val body = """{"error":"$message"}""".toResponseBody(mediaType)
        val response: Response<Any> = Response.error(code, body)
        return HttpException(response)
    }
}
)