package br.com.nubank.shorthener.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ValidationState
import br.com.nubank.shorthener.domain.usecase.CreateShortLinkUseCase
import br.com.nubank.shorthener.domain.usecase.GetAllLinksUseCase
import br.com.nubank.shorthener.domain.usecase.ValidateUrlUseCase
import br.com.nubank.shorthener.presentation.state.ShortenerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShortenerViewModel @Inject constructor(
    private val validateUrlUseCase: ValidateUrlUseCase,
    private val createShortLinkUseCase: CreateShortLinkUseCase,
    private val getAllLinksUseCase: GetAllLinksUseCase
) : ViewModel() {

    private val _inputValidationState = MutableStateFlow<ValidationState>(ValidationState.Idle)
    val inputValidationState: StateFlow<ValidationState> = _inputValidationState.asStateFlow()

    private val _uiState = MutableStateFlow(ShortenerUiState())
    val uiState: StateFlow<ShortenerUiState> = _uiState.asStateFlow()

    private val urlInputFlow = MutableSharedFlow<String>(replay = 1)
    private var currentUrl: String = ""

    init {
        setupUrlValidation()
        loadHistory()
    }

    private fun setupUrlValidation() {
        urlInputFlow
            .debounce(DEBOUNCE_DELAY_MS)
            .distinctUntilChanged()
            .map { url -> validateUrlUseCase(url) }
            .onEach { state -> _inputValidationState.value = state }
            .launchIn(viewModelScope)
    }

    fun onUrlChanged(url: String) {
        currentUrl = url
        if (url.isBlank()) {
            _inputValidationState.value = ValidationState.Idle
        } else {
            viewModelScope.launch {
                urlInputFlow.emit(url)
            }
        }
    }

    fun loadHistory() {
        getAllLinksUseCase()
            .onStart {
                _uiState.update {
                    it.copy(
                        isHistoryLoading = true,
                        errorMessage = null
                    )
                }
            }
            .onEach { items ->
                _uiState.update {
                    it.copy(
                        isHistoryLoading = false,
                        historyItems = items
                    )
                }
            }
            .catch { e ->
                _uiState.update {
                    it.copy(
                        isHistoryLoading = false,
                        errorMessage = e.message ?: ERROR_LOADING_HISTORY
                    )
                }
            }.launchIn(viewModelScope)

    }

    fun onShortenClicked() {
        if (_inputValidationState.value !is ValidationState.Success) {
            return
        }

        createShortLinkUseCase(currentUrl)
            .onStart { _uiState.update { it.copy(isSubmitting = true, errorMessage = null) } }
            .onEach { response ->
                val newItem = LinkHistoryData(
                    id = response.alias,
                    originalUrl = currentUrl,
                    shortUrl = response.links.short,
                    creationTimestamp = System.currentTimeMillis()
                )

                _uiState.update { state ->
                    state.copy(
                        isSubmitting = false,
                        historyItems = listOf(newItem) + state.historyItems
                    )
                }

                clearInput()
            }
            .catch { e ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: ERROR_CREATING_LINK
                    )
                }
            }
            .launchIn(viewModelScope)
    }


    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun clearInput() {
        currentUrl = ""
        _inputValidationState.value = ValidationState.Idle
    }

    companion object {
        private const val DEBOUNCE_DELAY_MS = 300L
        const val ERROR_LOADING_HISTORY = "Error loading history"
        const val ERROR_CREATING_LINK = "Error creating short link"
    }
}