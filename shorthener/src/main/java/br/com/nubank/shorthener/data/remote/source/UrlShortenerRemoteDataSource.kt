package br.com.nubank.shorthener.data.remote.source

import br.com.nubank.shorthener.data.remote.api.ShortenerApi
import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlRequest
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UrlShortenerRemoteDataSource @Inject constructor(
    private val api: ShortenerApi
) : UrlShortenerDataSource {

    override fun createShortLink(originalUrl: String): Flow<ShortenUrlResponse> = flow {
        val request = ShortenUrlRequest(url = originalUrl)
        emit(api.createShortLink(request))
    }

    override fun getShortLinkDetails(aliasId: String): Flow<ShortenDetailUrlResponse> = flow {
        emit(api.getShortLinkDetails(aliasId))
    }
}
