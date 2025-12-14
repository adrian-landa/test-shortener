package br.com.nubank.shorthener.presentation

import androidx.compose.ui.text.input.TextFieldValue

sealed interface ShortenerScreenActions {
    data class OnLinkInputChange(val newValue: TextFieldValue) : ShortenerScreenActions
    object OnShortenLinkClick : ShortenerScreenActions
    data class OnDeleteLinkClick(val linkId: String) : ShortenerScreenActions
    data class OnCopyLinkClick(val shortUrl: String) : ShortenerScreenActions

    object OnErrorDismissed : ShortenerScreenActions
}
