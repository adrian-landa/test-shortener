package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.model.ValidationState

interface ValidateUrlUseCase {
    operator fun invoke(url: String): ValidationState
}
