package br.com.nubank.shorthener.data.remote.source

import br.com.nubank.shorthener.data.remote.api.ShortenerApi
import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlRequest
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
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


    @Test
    fun `createShortLink should emit response when api returns success`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedRequest = ShortenUrlRequest(url = originalUrl)
        val expectedResponse: ShortenUrlResponse = mockk()

        coEvery { apiService.createShortLink(expectedRequest) } returns expectedResponse

        // Act
        val result = subject.createShortLink(originalUrl).first()

        // Assert
        assertEquals(expectedResponse, result)

        coVerify(exactly = 1) { apiService.createShortLink(expectedRequest) }
        confirmVerified(apiService)
    }

    @Test
    fun `createShortLink should throw when api throws HttpException`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedRequest = ShortenUrlRequest(url = originalUrl)
        val httpException = httpException(code = 400, message = "Bad Request")

        coEvery { apiService.createShortLink(expectedRequest) } throws httpException

        // Act & Assert
        try {
            subject.createShortLink(originalUrl).first()
            fail("Expected HttpException to be thrown")
        } catch (e: HttpException) {
            assertEquals(httpException, e)
        }

        coVerify(exactly = 1) { apiService.createShortLink(expectedRequest) }
        confirmVerified(apiService)
    }

    @Test
    fun `createShortLink should throw when api throws IOException`() = runTest {
        // Arrange
        val originalUrl = "https://example.com"
        val expectedRequest = ShortenUrlRequest(url = originalUrl)
        val ioException = IOException("No internet")

        coEvery { apiService.createShortLink(expectedRequest) } throws ioException

        // Act & Assert
        try {
            subject.createShortLink(originalUrl).first()
            fail("Expected IOException to be thrown")
        } catch (e: IOException) {
            assertEquals(ioException, e)
        }

        coVerify(exactly = 1) { apiService.createShortLink(expectedRequest) }
        confirmVerified(apiService)
    }

    // endregion

    // region getShortLinkDetails

    @Test
    fun `getShortLinkDetails should emit response when api returns success`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val expectedResponse: ShortenDetailUrlResponse = mockk()

        coEvery { apiService.getShortLinkDetails(aliasId) } returns expectedResponse

        // Act
        val result = subject.getShortLinkDetails(aliasId).first()

        // Assert
        assertEquals(expectedResponse, result)

        coVerify(exactly = 1) { apiService.getShortLinkDetails(aliasId) }
        confirmVerified(apiService)
    }

    @Test
    fun `getShortLinkDetails should throw when api throws HttpException`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val httpException = httpException(code = 404, message = "Not Found")

        coEvery { apiService.getShortLinkDetails(aliasId) } throws httpException

        // Act & Assert
        try {
            subject.getShortLinkDetails(aliasId).first()
            fail("Expected HttpException to be thrown")
        } catch (e: HttpException) {
            assertEquals(httpException, e)
        }

        coVerify(exactly = 1) { apiService.getShortLinkDetails(aliasId) }
        confirmVerified(apiService)
    }

    @Test
    fun `getShortLinkDetails should throw when api throws IOException`() = runTest {
        // Arrange
        val aliasId = "abc123"
        val ioException = IOException("Timeout")

        coEvery { apiService.getShortLinkDetails(aliasId) } throws ioException

        // Act & Assert
        try {
            subject.getShortLinkDetails(aliasId).first()
            fail("Expected IOException to be thrown")
        } catch (e: IOException) {
            assertEquals(ioException, e)
        }

        coVerify(exactly = 1) { apiService.getShortLinkDetails(aliasId) }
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
