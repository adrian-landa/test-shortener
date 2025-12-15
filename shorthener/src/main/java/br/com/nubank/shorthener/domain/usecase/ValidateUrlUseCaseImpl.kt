package br.com.nubank.shorthener.domain.usecase

import br.com.nubank.shorthener.domain.model.ValidationState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.net.URI
import javax.inject.Inject

class ValidateUrlUseCaseImpl @Inject constructor() : ValidateUrlUseCase {

    override operator fun invoke(url: String): ValidationState {
        return when {
            url.isBlank() -> ValidationState.Idle
            !isValidUrl(url) -> ValidationState.Error(ERROR_INVALID_FORMAT)
            else -> ValidationState.Success
        }
    }

    private fun isValidUrl(url: String): Boolean {
        return runCatching {
            val uri = URI(url)
            uri.scheme != null && uri.host != null
        }.getOrDefault(false)
    }

    companion object {
        const val ERROR_EMPTY_URL = "URL cannot be empty"
        const val ERROR_INVALID_FORMAT = "Invalid URL format"
    }
}
