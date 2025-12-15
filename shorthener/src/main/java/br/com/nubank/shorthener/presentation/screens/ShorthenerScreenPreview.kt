package br.com.nubank.shorthener.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import br.com.nubank.designsystem.theme.AppTheme
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ValidationState
import br.com.nubank.shorthener.presentation.ShortenerScreenAttributes

private const val MILLIS_PER_HOUR = 3600000L
private const val DEFAULT_HISTORY_COUNT = 4

private fun createMockHistory(count: Int): List<LinkHistoryData> {
    return (1..count).map { index ->
        LinkHistoryData(
            id = "link-$index",
            originalUrl = "https://muy-larga-url-de-ejemplo-para-nubank-clone.com/$index/ejemplo-del-historial",
            shortUrl = "nu.link/abcde$index",
            creationTimestamp = System.currentTimeMillis() - (index * MILLIS_PER_HOUR)
        )
    }
}

@Preview(showBackground = true, name = "1. Empty Screen")
@Composable
fun ShortenerScreenEmptyPreview() {
    AppTheme {
        ShortenerScreenContent(
            attributes = ShortenerScreenAttributes(
                linkInput = TextFieldValue(""),
                validationState = ValidationState.Idle,
                isSubmitting = false,
                historyList = emptyList(),
                isHistoryLoading = false
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true, name = "2. Loading Content")
@Composable
fun ShortenerScreenHistoryLoadingPreview() {
    AppTheme {
        ShortenerScreenContent(
            attributes = ShortenerScreenAttributes(
                linkInput = TextFieldValue(""),
                validationState = ValidationState.Idle,
                isSubmitting = false,
                historyList = emptyList(),
                isHistoryLoading = true
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true, name = "3. Display Content")
@Composable
fun ShortenerScreenDataValidPreview() {
    val history = createMockHistory(DEFAULT_HISTORY_COUNT)
    AppTheme {
        ShortenerScreenContent(
            attributes = ShortenerScreenAttributes(
                linkInput = TextFieldValue("https://www.nubank.com.br/lanzamiento-nueva-funcionalidad"),
                validationState = ValidationState.Success,
                isSubmitting = false,
                historyList = history,
                isHistoryLoading = false
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true, name = "4. Validation Error")
@Composable
fun ShortenerScreenValidationErrorPreview() {
    AppTheme {
        ShortenerScreenContent(
            attributes = ShortenerScreenAttributes(
                linkInput = TextFieldValue("invalid-url"),
                validationState = ValidationState.Error("Invalid URL format"),
                isSubmitting = false,
                historyList = emptyList(),
                isHistoryLoading = false
            ),
            onAction = {}
        )
    }
}
