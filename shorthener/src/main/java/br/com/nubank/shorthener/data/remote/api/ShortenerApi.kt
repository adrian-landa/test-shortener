package br.com.nubank.shorthener.data.remote.api

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlRequest
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit interface defining the URL Shortener API endpoints.
 */
interface ShortenerApi {

    /**
     * Endpoint: POST /api/alias
     * Creates a new short URL alias.
     * * @param request The ShortenUrlRequest object containing the original URL.
     * @return A Response wrapping ShortenUrlResponse (expected HTTP 201).
     */
    @POST("/api/alias")
    suspend fun createShortLink(@Body request: ShortenUrlRequest): ShortenUrlResponse


    /**
     * Endpoint: GET /api/alias/{id}
     * Retrieves the original URL associated with a given alias ID.
     * * @param id The alias string (e.g., 'xyz123').
     * @return A Response wrapping ReadUrlResponse (expected HTTP 200 or 404).
     */
    @GET("/api/alias/{id}")
    suspend fun getShortLinkDetails(@Path("id") id: String): ShortenDetailUrlResponse
}
