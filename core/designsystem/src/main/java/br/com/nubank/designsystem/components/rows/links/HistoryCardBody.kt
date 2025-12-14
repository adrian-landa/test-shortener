package br.com.nubank.designsystem.components.rows.links

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import br.com.nubank.designsystem.modifiers.skeleton
import br.com.nubank.designsystem.theme.Shapes

@Composable
fun HistoryCardBody(
    isLoading: Boolean,
    mainContent: String,
    trailingButtons: @Composable () -> Unit
) {
     Row(
        modifier = Modifier.fillMaxWidth().skeleton(isLoading, shape = Shapes.Card),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = mainContent,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
        if (!isLoading) {
             trailingButtons()
        }
    }
}
