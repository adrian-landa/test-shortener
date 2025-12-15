package br.com.nubank.shorthener.data.source

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse

internal interface UrlShortenerDataSource {

    suspend fun createAlias(originalUrl: String): Result<ShortenUrlResponse>

    suspend fun getShortLinkDetails(aliasId: String): Result<ShortenDetailUrlResponse>

}