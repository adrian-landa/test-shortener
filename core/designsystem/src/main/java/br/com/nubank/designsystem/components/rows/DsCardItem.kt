package br.com.nubank.designsystem.components.rows

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.designsystem.theme.Dimensions.ElevationSmall
import br.com.nubank.designsystem.theme.Shapes

/**
 * A card item that can display a header and body content, with a loading state.
 *
 * @param isLoading If true, the card shows loading states in its content.
 * @param headerContent Composable lambda to display the header section, which receives the loading state.
 * @param bodyContent Composable lambda to display the body section, which also receives the loading state.
 * @param modifier Optional modifier for this card.
 * @param onClick Optional click listener, only enabled if not loading.
 */
@Composable
fun DsCardItem(
    isLoading: Boolean,
    headerContent: @Composable (isLoading: Boolean) -> Unit,
    bodyContent: @Composable (isLoading: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimensions.SpacingSmall),
        shape = Shapes.Card,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = ElevationSmall,
        onClick = { if (!isLoading && onClick != null) onClick() },
        enabled = !isLoading
    ) {
        Column(modifier = Modifier.padding(Dimensions.SpacingMedium)) {
            headerContent(isLoading)
            Spacer(modifier = Modifier.height(Dimensions.SpacingMedium))
            bodyContent(isLoading)
        }
    }
}
