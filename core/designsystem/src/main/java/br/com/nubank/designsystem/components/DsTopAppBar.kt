package br.com.nubank.designsystem.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import br.com.nubank.designsystem.theme.NuWhite

/**
 * Design System TopAppBar with primary color background and white text.
 *
 * @param title The title text to display in the app bar.
 * @param modifier Modifier to be applied to the TopAppBar.
 * @param navigationIcon Optional navigation icon (e.g., back button).
 * @param actions Optional actions to display at the end of the app bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DsTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                color = NuWhite
            )
        },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            navigationIconContentColor = NuWhite,
            actionIconContentColor = NuWhite
        )
    )
}
