package br.com.nubank.shorthener.presentation

import androidx.compose.ui.text.input.TextFieldValue
import br.com.nubank.shorthener.domain.LinkHistoryData

/**
 * UI state holder for the Shortener screen.
 *
 * @param linkInput Current value of the link input field.
 * @param isFormValid Indicates whether the current input passes basic validation.
 * @param isLoading Global loading flag used while submitting the link to be shortened.
 * @param historyList List of previously shortened links displayed in the history section.
 * @param isHistoryLoading Loading flag for the history list (useful when fetching or refreshing history).
 * @param errorMessage Optional error message to show when the shorten request or history load fails.
 */
data class ShortenerScreenAttributes(
    val linkInput: TextFieldValue = TextFieldValue(""),
    val isFormValid: Boolean = false,
    val isLoading: Boolean = false,
    val historyList: List<LinkHistoryData> = emptyList(),
    val isHistoryLoading: Boolean = true,
    val errorMessage: String? = null
)
