package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.model.ShortenedLinkDetail
import kotlinx.coroutines.flow.Flow

interface GetShortLinkDetailUseCase {
    operator fun invoke(aliasId: String): Flow<ShortenedLinkDetail>
}
