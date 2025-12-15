package br.com.nubank.shorthener.presentation

import androidx.compose.ui.text.input.TextFieldValue
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ValidationState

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
