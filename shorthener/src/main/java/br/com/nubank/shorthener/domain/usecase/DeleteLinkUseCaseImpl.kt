package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import javax.inject.Inject

class DeleteLinkUseCaseImpl @Inject constructor(
    private val repository: UrlShortenerRepository
) : DeleteLinkUseCase {

    override suspend operator fun invoke(id: String) {
        repository.deleteLink(id)
    }
}

