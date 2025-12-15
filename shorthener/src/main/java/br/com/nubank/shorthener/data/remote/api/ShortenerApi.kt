package br.com.nubank.shorthener.data.remote.api

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlRequest
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ShortenerApi {

    @POST("/api/alias")
    suspend fun createShortLink(@Body request: ShortenUrlRequest): ShortenUrlResponse

    @GET("/api/alias/{id}")
    suspend fun getShortLinkDetails(@Path("id") id: String): ShortenDetailUrlResponse
}
