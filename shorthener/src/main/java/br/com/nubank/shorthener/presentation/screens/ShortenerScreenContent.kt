package br.com.nubank.shorthener.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.nubank.designsystem.components.DsTextField
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.shorthener.R
import br.com.nubank.shorthener.presentation.ShortenerScreenActions
import br.com.nubank.shorthener.presentation.ShortenerScreenAttributes
import br.com.nubank.shorthener.presentation.components.LinkHistoryCard

@Composable
fun ShortenerScreenContent(
    attributes: ShortenerScreenAttributes,
    onAction: (ShortenerScreenActions) -> Unit
) {
    Scaffold(
        topBar = {},
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LinkInputRow(
                attributes = attributes,
                onAction = onAction
            )

            Spacer(Modifier.height(Dimensions.SpacingMedium))
            HistoryList(
                attributes = attributes,
                onAction = onAction,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LinkInputRow(
    attributes: ShortenerScreenAttributes,
    onAction: (ShortenerScreenActions) -> Unit
) {
    val isButtonEnabled = attributes.isFormValid && !attributes.isLoading

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimensions.SpacingMedium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DsTextField(
            value = attributes.linkInput,
            onValueChange = { onAction(ShortenerScreenActions.OnLinkInputChange(it)) },
            placeholder = stringResource(R.string.shortener_screen_text_field_place_holder),
            label = stringResource(R.string.shortener_screen_text_field_label),
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(Dimensions.SpacingSmall))
        FloatingActionButton(
            onClick = { if (isButtonEnabled) onAction(ShortenerScreenActions.OnShortenLinkClick) }
        ) {
            if (attributes.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Dimensions.IconSizeMedium),
                    strokeWidth = Dimensions.StrokeWidthSmall
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.content_description_button_send),
                )
            }
        }
    }
}

@Composable
private fun HistoryList(
    attributes: ShortenerScreenAttributes,
    onAction: (ShortenerScreenActions) -> Unit,
    modifier: Modifier = Modifier
) {
    if (attributes.isHistoryLoading || attributes.historyList.isEmpty()) {
        LazyColumn(modifier = modifier) {
            items(SKELETONS) {
                LinkHistoryCard(
                    data = null,
                    isLoading = true,
                )
            }
        }
    } else {
        LazyColumn(modifier = modifier) {
            items(attributes.historyList, key = { it.id }) { link ->
                LinkHistoryCard(
                    data = link,
                    isLoading = false,
                    onClick = { onAction(ShortenerScreenActions.OnItemClick(link.id)) }
                )
            }
        }
    }
}

private const val SKELETONS = 5