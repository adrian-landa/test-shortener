package br.com.nubank.designsystem.modifiers

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import br.com.nubank.designsystem.theme.Shapes
import com.valentinilk.shimmer.shimmer

/**
 * A simple modifier extension to show a skeleton effect when content is loading.
 *
 * If `isLoading` is true, it applies a shimmer and a background color to mimic
 * a loading placeholder. The shape and base color can be customized.
 */
@Composable
fun Modifier.skeleton(
    isLoading: Boolean,
    shape: Shape = Shapes.Card,
    baseColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
): Modifier = composed {
    if (isLoading.not()) return@composed this

    this
        .shimmer()
        .background(color = baseColor, shape = shape)
}
