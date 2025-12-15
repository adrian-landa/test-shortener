package br.com.nubank.shorthener.presentation

import androidx.compose.ui.text.input.TextFieldValue

sealed interface ShortenerScreenActions {
    data class OnLinkInputChange(val newValue: TextFieldValue) : ShortenerScreenActions
    data object OnShortenLinkClick : ShortenerScreenActions
    data class OnItemClick(val aliasId: String) : ShortenerScreenActions
    data class OnDeleteLinkClick(val linkId: String) : ShortenerScreenActions
    data class OnCopyLinkClick(val shortUrl: String) : ShortenerScreenActions
    data object OnErrorDismissed : ShortenerScreenActions
}
