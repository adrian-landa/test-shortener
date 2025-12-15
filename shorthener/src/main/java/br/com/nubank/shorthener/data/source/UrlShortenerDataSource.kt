package br.com.nubank.shorthener.data.source

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import kotlinx.coroutines.flow.Flow

interface UrlShortenerDataSource {

    fun createAlias(originalUrl: String): Flow<ShortenUrlResponse>

    fun getShortLinkDetails(aliasId: String): Flow<ShortenDetailUrlResponse>
}