package br.com.nubank.shorthener.presentation.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import br.com.nubank.shorthener.presentation.ShortenerTestTags
import br.com.nubank.designsystem.components.DsTextField
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.shorthener.R
import br.com.nubank.shorthener.presentation.ShortenerScreenActions
import br.com.nubank.shorthener.presentation.ShortenerScreenAttributes
import br.com.nubank.shorthener.presentation.components.LinkHistoryCard

@Composable
fun ShortenerScreenContent(
    attributes: ShortenerScreenAttributes,
    onAction: (ShortenerScreenActions) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        LinkInputRow(
            attributes = attributes,
            onAction = onAction
        )

        Spacer(Modifier.height(Dimensions.SpacingMedium))

        SectionDivider(
            text = stringResource(R.string.shortener_section_recent_links),
            modifier = Modifier.padding(horizontal = Dimensions.SpacingMedium)
        )

        HistoryList(
            attributes = attributes,
            onAction = onAction,
            modifier = Modifier.weight(1f).padding(Dimensions.SpacingMedium),
        )
    }
}

@Composable
private fun LinkInputRow(
    attributes: ShortenerScreenAttributes,
    onAction: (ShortenerScreenActions) -> Unit
) {
    val isButtonEnabled = attributes.isFormValid && !attributes.isSubmitting
    val keyboardController = LocalSoftwareKeyboardController.current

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
            error = attributes.validationError,
            modifier = Modifier
                .weight(1f)
                .testTag(ShortenerTestTags.URL_INPUT)
        )

        Spacer(Modifier.width(Dimensions.SpacingSmall))
        FloatingActionButton(
            onClick = {
                keyboardController?.hide()
                if (isButtonEnabled) onAction(ShortenerScreenActions.OnShortenLinkClick)
            },
            modifier = Modifier.testTag(ShortenerTestTags.SUBMIT_BUTTON)
        ) {
            if (attributes.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(Dimensions.IconSizeMedium)
                        .testTag(ShortenerTestTags.SUBMIT_BUTTON_LOADING),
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
    when {
        attributes.isHistoryLoading -> {
            LazyColumn(
                modifier = modifier.testTag(ShortenerTestTags.HISTORY_SKELETON_LIST)
            ) {
                items(SKELETONS) { index ->
                    LinkHistoryCard(
                        data = null,
                        isLoading = true,
                        modifier = Modifier.testTag(ShortenerTestTags.historySkeleton(index))
                    )
                }
            }
        }
        attributes.historyList.isEmpty() -> {
            EmptyHistoryState(
                modifier = modifier.testTag(ShortenerTestTags.EMPTY_STATE)
            )
        }
        else -> {
            LazyColumn(
                modifier = modifier.testTag(ShortenerTestTags.HISTORY_LIST)
            ) {
                items(attributes.historyList, key = { it.id }) { link ->
                    LinkHistoryCard(
                        data = link,
                        isLoading = false,
                        onClick = { onAction(ShortenerScreenActions.OnItemClick(link.id)) },
                        onDelete = { onAction(ShortenerScreenActions.OnDeleteLinkClick(link.id)) },
                        modifier = Modifier.testTag(ShortenerTestTags.historyItem(link.id))
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Dimensions.SpacingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.shortener_empty_history_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag(ShortenerTestTags.EMPTY_STATE_TITLE)
        )
        Spacer(modifier = Modifier.height(Dimensions.SpacingSmall))
        Text(
            text = stringResource(R.string.shortener_empty_history_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag(ShortenerTestTags.EMPTY_STATE_SUBTITLE)
        )
    }
}

@Composable
private fun SectionDivider(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Dimensions.SpacingMedium)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

private const val SKELETONS = 5
