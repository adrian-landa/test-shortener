package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CreateShortLinkUseCaseImpl @Inject constructor(
    private val repository: UrlShortenerRepository
) : CreateShortLinkUseCase {

    override operator fun invoke(originalUrl: String): Flow<ShortenUrlResponse> {
        return repository.createShortUrl(originalUrl)
    }
}