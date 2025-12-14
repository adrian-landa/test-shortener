package br.com.nubank.shorthener.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import br.com.nubank.designsystem.components.rows.links.HistoryCardBody
import br.com.nubank.designsystem.components.rows.links.HistoryCardHeader
import androidx.compose.material3.Icon
import androidx.compose.ui.res.stringResource
import br.com.nubank.designsystem.components.buttons.DsIconButton
import br.com.nubank.designsystem.components.rows.DsCardItem
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.shorthener.R
import br.com.nubank.shorthener.domain.LinkHistoryData

/**
 * Displays a single item of the URL shortening history as a card row.
 *
 * This composable supports two rendering modes:
 * 1) Content mode: when [isLoading] is false, it renders the history entry details from [data].
 * 2) Skeleton mode: when [isLoading] is true, it renders loading placeholders (skeletons)
 *    through [DsCardItem], [HistoryCardHeader], and [HistoryCardBody].
 *
 * */
@Composable
fun LinkHistoryCard(
    data: LinkHistoryData?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {

    DsCardItem(
        isLoading = isLoading,
        modifier = modifier,
        onClick = onClick,

        headerContent = { isContentLoading ->
            HistoryCardHeader(
                isLoading = isContentLoading,
                title = data?.shortUrl.orEmpty(),
                subtitle = data?.originalUrl.orEmpty(),

                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                        tint = Color.Black
                    )
                },

                trailingButtons = {

                    DsIconButton(
                        modifier = modifier.size(Dimensions.SpacingLarge),
                        icon = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.content_description_icon_delete_link),
                        onClick = { }
                    )
                }
            )
        },
        bodyContent = { isContentLoading ->
            HistoryCardBody(
                isLoading = isContentLoading,
                mainContent = data?.formattedDate.orEmpty(),

                trailingButtons = {
                    DsIconButton(
                        modifier = modifier.size(Dimensions.SpacingLarge),
                        icon = Icons.Filled.ContentCopy,
                        contentDescription = stringResource(R.string.content_description_icon_copy_link),
                        onClick = { }
                    )
                }
            )
        }
    )
}
