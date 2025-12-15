package br.com.nubank.shorthener.data.source

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import kotlinx.coroutines.flow.Flow

interface UrlShortenerDataSource {

    fun createShortLink(originalUrl: String): Flow<ShortenUrlResponse>

    fun getShortLinkDetails(aliasId: String): Flow<ShortenDetailUrlResponse>
}
