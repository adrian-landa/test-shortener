package br.com.nubank.shorthener.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.nubank.shorthener.domain.model.ValidationState
import br.com.nubank.shorthener.domain.usecase.CreateShortLinkUseCase
import br.com.nubank.shorthener.domain.usecase.DeleteLinkUseCase
import br.com.nubank.shorthener.domain.usecase.GetAllLinksUseCase
import br.com.nubank.shorthener.domain.usecase.ValidateUrlUseCase
import br.com.nubank.shorthener.presentation.state.ShortenerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the URL shortener screen.
 *
 * Manages URL input validation, link creation, and history loading.
 * Exposes [uiState] for the screen to observe and [errorEvents] for one-time error messages.
 */
@HiltViewModel
class ShortenerViewModel @Inject constructor(
    private val validateUrlUseCase: ValidateUrlUseCase,
    private val createShortLinkUseCase: CreateShortLinkUseCase,
    private val getAllLinksUseCase: GetAllLinksUseCase,
    private val deleteLinkUseCase: DeleteLinkUseCase
) : ViewModel() {

    private val _inputValidationState = MutableStateFlow<ValidationState>(ValidationState.Idle)
    val inputValidationState: StateFlow<ValidationState> = _inputValidationState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    private val _isHistoryLoading = MutableStateFlow(true)

    private val _errorEvents = Channel<String>(Channel.BUFFERED)
    val errorEvents: Flow<String> = _errorEvents.receiveAsFlow()

    /** Combined UI state with history items and loading flags. */
    val uiState: StateFlow<ShortenerUiState> = combine(
        getAllLinksUseCase()
            .onStart { _isHistoryLoading.value = true }
            .onEach { _isHistoryLoading.value = false }
            .catch { e ->
                _isHistoryLoading.value = false
                _errorEvents.send(e.message ?: ERROR_LOADING_HISTORY)
            },
        _isSubmitting,
        _isHistoryLoading
    ) { items, submitting, loading ->
        ShortenerUiState(
            isHistoryLoading = loading,
            isSubmitting = submitting,
            historyItems = items
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = ShortenerUiState()
    )

    private val urlInputFlow = MutableSharedFlow<String>(replay = 1)
    private var currentUrl: String = ""

    init {
        setupUrlValidation()
    }

    @OptIn(FlowPreview::class)
    private fun setupUrlValidation() {
        urlInputFlow
            .debounce(DEBOUNCE_DELAY_MS)
            .distinctUntilChanged()
            .map { url -> validateUrlUseCase(url) }
            .onEach { state -> _inputValidationState.value = state }
            .launchIn(viewModelScope)
    }

    /**
     * Called when the user types in the URL input field.
     * Triggers debounced validation after 300ms of no typing.
     */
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

    /**
     * Called when the user taps the shorten button.
     * Only proceeds if the current URL is valid.
     */
    fun onShortenClicked() {
        if (_inputValidationState.value !is ValidationState.Success) {
            return
        }

        createShortLinkUseCase(currentUrl)
            .onStart { _isSubmitting.value = true }
            .onEach {
                _isSubmitting.value = false
                clearInput()
            }
            .catch { e ->
                _isSubmitting.value = false
                _errorEvents.send(e.message ?: ERROR_CREATING_LINK)
            }
            .launchIn(viewModelScope)
    }

    fun onDeleteClicked(id: String) {
        viewModelScope.launch {
            deleteLinkUseCase(id)
        }
    }

    private fun clearInput() {
        currentUrl = ""
        _inputValidationState.value = ValidationState.Idle
    }

    companion object {
        private const val DEBOUNCE_DELAY_MS = 300L
        private const val STOP_TIMEOUT_MS = 5000L
        const val ERROR_LOADING_HISTORY = "Error loading history"
        const val ERROR_CREATING_LINK = "Error creating short link"
    }
}
