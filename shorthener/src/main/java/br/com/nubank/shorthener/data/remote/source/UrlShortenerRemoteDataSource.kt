package br.com.nubank.shorthener.data.remote.source

import br.com.nubank.shorthener.data.remote.api.ShortenerApi
import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlRequest
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import retrofit2.HttpException
import java.io.IOException

class UrlShortenerRemoteDataSource(private val apiService: ShortenerApi) : UrlShortenerDataSource {

    override suspend fun createAlias(originalUrl: String): Result<ShortenUrlResponse> {
        val request = ShortenUrlRequest(url = originalUrl)
        return safeApiCall { apiService.createAlias(request) }
    }

    override suspend fun getShortLinkDetails(aliasId: String): Result<ShortenDetailUrlResponse> {
        return safeApiCall { apiService.readAlias(aliasId) }
    }

    private suspend fun <T> safeApiCall(call: suspend () -> T): Result<T> {
        return try {
            Result.success(call())
        } catch (e: HttpException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}