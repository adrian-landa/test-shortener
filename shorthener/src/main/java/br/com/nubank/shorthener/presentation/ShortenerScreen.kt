package br.com.nubank.shorthener.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.nubank.designsystem.components.DsTopAppBar
import br.com.nubank.shorthener.R
import br.com.nubank.shorthener.presentation.screens.ShortenerScreenContent
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ShortenerScreen(
    viewModel: ShortenerViewModel = hiltViewModel(),
    onNavigateToDetail: (aliasId: String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val validationState by viewModel.inputValidationState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var linkInput by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }

    LaunchedEffect(Unit) {
        viewModel.errorEvents.collectLatest { errorMessage ->
            snackbarHostState.showSnackbar(errorMessage)
        }
    }

    val attributes = ShortenerScreenAttributes(
        linkInput = linkInput,
        validationState = validationState,
        isSubmitting = uiState.isSubmitting,
        historyList = uiState.historyItems,
        isHistoryLoading = uiState.isHistoryLoading
    )

    Scaffold(
        topBar = {
            DsTopAppBar(title = stringResource(R.string.shortener_screen_title))
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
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
                    is ShortenerScreenActions.OnCopyLinkClick -> {
                        // TODO: Implement copy to clipboard
                    }
                    is ShortenerScreenActions.OnDeleteLinkClick -> {
                        // TODO: Implement delete link
                    }
                }
            },
            modifier = Modifier.padding(paddingValues)
        )
    }
}