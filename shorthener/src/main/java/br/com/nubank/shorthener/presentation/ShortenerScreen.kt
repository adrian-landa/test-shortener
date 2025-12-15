package br.com.nubank.shorthener.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.nubank.shorthener.domain.model.ValidationState
import br.com.nubank.shorthener.presentation.screens.ShortenerScreenContent

@Composable
fun ShortenerScreen(
    viewModel: ShortenerViewModel = hiltViewModel(),
    onNavigateToDetail: (aliasId: String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val validationState by viewModel.inputValidationState.collectAsStateWithLifecycle()

    var linkInput by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }

    val attributes = ShortenerScreenAttributes(
        linkInput = linkInput,
        isFormValid = validationState is ValidationState.Success,
        isLoading = uiState.isSubmitting,
        historyList = uiState.historyItems,
        isHistoryLoading = uiState.isHistoryLoading,
        errorMessage = uiState.errorMessage
    )

    ShortenerScreenContent(
        attributes = attributes,
        onAction = { action ->
            when (action) {
                is ShortenerScreenActions.OnLinkInputChange -> {
                    linkInput = action.newValue
                    viewModel.onUrlChanged(action.newValue.text)
                }
                is ShortenerScreenActions.OnShortenLinkClick -> {
                    viewModel.onShortenClicked()
                    linkInput = TextFieldValue("", TextRange.Zero)
                }
                is ShortenerScreenActions.OnItemClick -> {
                    onNavigateToDetail(action.aliasId)
                }
                is ShortenerScreenActions.OnErrorDismissed -> {
                    viewModel.clearError()
                }
                is ShortenerScreenActions.OnCopyLinkClick -> {
                    // TODO: Implement copy to clipboard
                }
                is ShortenerScreenActions.OnDeleteLinkClick -> {
                    // TODO: Implement delete link
                }
            }
        }
    )
}