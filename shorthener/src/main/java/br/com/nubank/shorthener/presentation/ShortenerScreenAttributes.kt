package br.com.nubank.shorthener.presentation

import androidx.compose.ui.text.input.TextFieldValue
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ValidationState

/**
 * UI state holder for the Shortener screen.
 *
 * @param linkInput Current value of the link input field.
 * @param validationState Current validation state of the input (Idle, Success, or Error).
 * @param isSubmitting Loading flag while submitting the link to be shortened.
 * @param historyList List of previously shortened links displayed in the history section.
 * @param isHistoryLoading Loading flag for the history list.
 */
data class ShortenerScreenAttributes(
    val linkInput: TextFieldValue = TextFieldValue(""),
    val validationState: ValidationState = ValidationState.Idle,
    val isSubmitting: Boolean = false,
    val historyList: List<LinkHistoryData> = emptyList(),
    val isHistoryLoading: Boolean = true
) {
    val isFormValid: Boolean
        get() = validationState is ValidationState.Success

    val validationError: String?
        get() = (validationState as? ValidationState.Error)?.message
}
