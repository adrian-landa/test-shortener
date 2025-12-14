package br.com.nubank.shortener

import androidx.compose.ui.text.input.TextFieldValue
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.presentation.ShortenerScreenAttributes
import java.time.Instant


private fun createMockHistory(count: Int): List<LinkHistoryData> {
    return (1..count).map { index ->
        LinkHistoryData(
            id = "link-$index",
            originalUrl = "https://www.nubank-ejemplo-largo.com/path/to/page/$index",
            shortUrl = "nu.link/abcde$index",
            creationTimestamp = Instant.now().minusSeconds(index.toLong()).toEpochMilli()
        )
    }
}

object MockShortenerScreenAttributes {

    const val ITEMS = 3
    private val mockHistory = createMockHistory(ITEMS)
    val WithData = ShortenerScreenAttributes(
        linkInput = TextFieldValue(""),
        isFormValid = false,
        isLoading = false,
        historyList = mockHistory,
        isHistoryLoading = false,
        errorMessage = null
    )
}
