package br.com.nubank.designsystem.components.rows.links

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.nubank.designsystem.modifiers.skeleton
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.designsystem.theme.Shapes

private const val SKELETON_TITLE_WIDTH_FRACTION = 0.8f
private const val SKELETON_SUBTITLE_WIDTH_FRACTION = 0.9f

/**
 * A header row for a history card that displays a title, subtitle, and optional icons.
 * Shows a loading skeleton if `isLoading` is true.
 *
 * @param isLoading If true, the header shows a loading skeleton effect.
 * @param title The main title text.
 * @param subtitle The subtitle text.
 * @param leadingIcon Composable lambda for the icon at the start of the header.
 * @param trailingButtons Composable lambda for buttons or actions at the end of the header.
 */
@Composable
fun HistoryCardHeader(
    isLoading: Boolean,
    title: String,
    subtitle: String,
    leadingIcon: @Composable () -> Unit,
    trailingButtons: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .skeleton(isLoading, shape = Shapes.Card),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp)
        ) {
            if (!isLoading) leadingIcon()
        }
        Spacer(modifier = Modifier.width(Dimensions.SpacingMedium))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth(if (isLoading) SKELETON_TITLE_WIDTH_FRACTION else 1f)
            )
            Spacer(modifier = Modifier.height(Dimensions.SpacingExtraSmall))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth(if (isLoading) SKELETON_SUBTITLE_WIDTH_FRACTION else 1f)
            )
        }
        if (!isLoading) {
            trailingButtons()
        }
    }
}
