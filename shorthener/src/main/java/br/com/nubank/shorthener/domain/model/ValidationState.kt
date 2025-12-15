package br.com.nubank.shorthener.domain.model

sealed class ValidationState {
    data object Idle : ValidationState()
    data object Success : ValidationState()
    data class Error(val message: String) : ValidationState()
}
