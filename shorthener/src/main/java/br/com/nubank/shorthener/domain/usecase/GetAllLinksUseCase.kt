package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.LinkHistoryData
import kotlinx.coroutines.flow.Flow

interface GetAllLinksUseCase {
    operator fun invoke(): Flow<List<LinkHistoryData>>
}
