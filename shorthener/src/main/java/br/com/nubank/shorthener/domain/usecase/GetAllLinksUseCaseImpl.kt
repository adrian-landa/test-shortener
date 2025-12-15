package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllLinksUseCaseImpl @Inject constructor(
    private val repository: UrlShortenerRepository
) : GetAllLinksUseCase {

    override operator fun invoke(): Flow<List<LinkHistoryData>> {
        return repository.getAllShortedLinks()
    }
}
