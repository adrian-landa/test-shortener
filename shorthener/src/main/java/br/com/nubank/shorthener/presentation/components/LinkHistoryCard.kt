package br.com.nubank.shorthener.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import br.com.nubank.designsystem.components.buttons.DsIconButton
import br.com.nubank.designsystem.components.rows.DsCardItem
import br.com.nubank.designsystem.components.rows.links.HistoryCardBody
import br.com.nubank.designsystem.components.rows.links.HistoryCardHeader
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.shorthener.R
import br.com.nubank.shorthener.domain.LinkHistoryData

@Composable
fun LinkHistoryCard(
    data: LinkHistoryData?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    DsCardItem(
        isLoading = isLoading,
        modifier = modifier,
        onClick = onClick,

        headerContent = { isContentLoading ->
            HistoryCardHeader(
                isLoading = isContentLoading,
                title = data?.displayShortUrl.orEmpty(),
                subtitle = data?.originalUrl.orEmpty(),

                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                        tint = Color.Black
                    )
                },

                trailingButtons = {
                    if (!isContentLoading && onDelete != null) {
                        DsIconButton(
                            icon = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.content_description_icon_delete_link),
                            onClick = onDelete,
                            modifier = Modifier.size(Dimensions.SpacingLarge)
                        )
                    }
                }
            )
        },
        bodyContent = { isContentLoading ->
            HistoryCardBody(
                isLoading = isContentLoading,
                mainContent = data?.formattedDate.orEmpty(),
                trailingButtons = {}
            )
        }
    )
}
