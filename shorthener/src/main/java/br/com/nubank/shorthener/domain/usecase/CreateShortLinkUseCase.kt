package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import kotlinx.coroutines.flow.Flow

interface CreateShortLinkUseCase {
    operator fun invoke(originalUrl: String): Flow<ShortenUrlResponse>
}