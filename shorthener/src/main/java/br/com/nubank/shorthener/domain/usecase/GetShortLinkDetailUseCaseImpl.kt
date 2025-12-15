package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.model.ShortenedLinkDetail
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetShortLinkDetailUseCaseImpl @Inject constructor(
    private val repository: UrlShortenerRepository
) : GetShortLinkDetailUseCase {

    override operator fun invoke(aliasId: String): Flow<ShortenedLinkDetail> {
        return repository.getShortLinkDetails(aliasId)
    }
}
