package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetShortLinkDetailUseCaseImpl @Inject constructor(
    private val repository: UrlShortenerRepository
) : GetShortLinkDetailUseCase {

    override operator fun invoke(aliasId: String): Flow<ShortenDetailUrlResponse> {
        return repository.getShortLinkDetails(aliasId)
    }
}