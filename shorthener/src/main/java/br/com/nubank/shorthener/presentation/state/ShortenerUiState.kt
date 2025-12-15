package br.com.nubank.shorthener.presentation.state

import br.com.nubank.shorthener.domain.LinkHistoryData

data class ShortenerUiState(
    val isHistoryLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val historyItems: List<LinkHistoryData> = emptyList(),
    val errorMessage: String? = null
) {
    val isEmpty: Boolean
        get() = !isHistoryLoading && historyItems.isEmpty()
}