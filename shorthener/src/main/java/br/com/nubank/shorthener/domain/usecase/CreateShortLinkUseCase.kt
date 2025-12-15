package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.model.ShortenedLink
import kotlinx.coroutines.flow.Flow

interface CreateShortLinkUseCase {
    operator fun invoke(originalUrl: String): Flow<ShortenedLink>
}
