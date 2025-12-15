package br.com.nubank.shorthener.domain.usecase

interface DeleteLinkUseCase {
    suspend operator fun invoke(id: String)
}
