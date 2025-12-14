package br.com.nubank.shortener

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import br.com.nubank.designsystem.components.DsTextField
import br.com.nubank.designsystem.components.buttons.DsButton
import br.com.nubank.designsystem.components.rows.DsCardItem
import br.com.nubank.designsystem.components.rows.links.HistoryCardBody
import br.com.nubank.designsystem.components.rows.links.HistoryCardHeader
import br.com.nubank.designsystem.theme.AppTheme
import br.com.nubank.shorthener.presentation.screens.ShortenerScreenContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                ShortenerScreenContent(MockShortenerScreenAttributes.WithData) {

                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AppTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            DsTextField(
                value = TextFieldValue("Hola"),
                onValueChange = {},
                label = "Esto"
            )
            DsCardItem(
                isLoading = true,
                headerContent = { loading ->
                    HistoryCardHeader(
                        isLoading = loading,
                        title = "My portafolio website",
                        subtitle = "http://ss",
                        leadingIcon = {},
                        trailingButtons = {}
                    )
                },
                bodyContent = { loading ->
                    HistoryCardBody(isLoading = loading, mainContent = "www.com") { }
                }
            )
        }

    }
}
