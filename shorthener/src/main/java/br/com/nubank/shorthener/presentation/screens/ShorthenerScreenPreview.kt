package br.com.nubank.shorthener.presentation.screens

import br.com.nubank.designsystem.theme.AppTheme
import br.com.nubank.shorthener.domain.LinkHistoryData
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.input.TextFieldValue
import br.com.nubank.shorthener.presentation.ShortenerScreenAttributes
import java.time.Instant


private fun createMockHistory(count: Int): List<LinkHistoryData> {
    return (1..count).map { index ->
        LinkHistoryData(
            id = "link-$index",
            originalUrl = "https://muy-larga-url-de-ejemplo-para-nubank-clone.com/$index/ejemplo-del-historial",
            shortUrl = "nu.link/abcde$index",
            creationTimestamp = Instant.now().minusSeconds((index * 3600L)).toEpochMilli()
        )
    }
}

// --- VISTAS PREVIAS DE ESTADOS ---

@Preview(showBackground = true, name = "1. Empty Screen")
@Composable
fun ShortenerScreenEmptyPreview() {
    AppTheme {
        ShortenerScreenContent(
            attributes = ShortenerScreenAttributes(
                linkInput = TextFieldValue(""),
                isFormValid = false,
                isLoading = false,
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
                isFormValid = false,
                isLoading = false,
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
    val history = createMockHistory(4)
    AppTheme {
        ShortenerScreenContent(
            attributes = ShortenerScreenAttributes(
                linkInput = TextFieldValue("https://www.nubank.com.br/lanzamiento-nueva-funcionalidad"),
                isFormValid = true,
                isLoading = false,
                historyList = history,
                isHistoryLoading = false
            ),
            onAction = {}
        )
    }
}
