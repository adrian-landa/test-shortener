package br.com.nubank.designsystem.components.buttons

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.designsystem.theme.Opacity
import br.com.nubank.designsystem.theme.Shapes

/**
 * A customizable button that can display text and handle loading states.
 *
 * @param onClick The action to perform when the button is clicked.
 * @param modifier Optional modifier for this button.
 * @param text The text to display inside the button, if any.
 * @param variant The button variant (e.g., primary, secondary) that determines its styling.
 * @param isEnabled Whether the button is enabled and can be clicked.
 * @param isLoading If true, the button shows a loading indicator instead of its content.
 */
@Suppress("LongParameterList")
@Composable
fun DsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    variant: DsButtonVariant = DsButtonVariant.PRIMARY,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
) {

    val colors = getButtonColors(variant, isEnabled)
    val actualEnabled = isEnabled && !isLoading

    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = Dimensions.ButtonHeight),
        enabled = actualEnabled,
        colors = colors.buttonColors,
        shape = Shapes.ButtonRound,
        contentPadding = PaddingValues(horizontal = Dimensions.ButtonPaddingHorizontal),
        elevation = colors.elevation
    ) {
        Crossfade(targetState = isLoading, label = "ButtonLoadingCrossfade") { isCurrentlyLoading ->
            if (isCurrentlyLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Dimensions.SpacingLarge),
                    color = colors.contentColor,
                    strokeWidth = 2.dp
                )
            } else {
                ButtonContent(
                    text = text,
                    textColor = colors.contentColor,
                )
            }
        }
    }
}


@Composable
private fun ButtonContent(
    text: String?,
    textColor: Color,
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!text.isNullOrEmpty()) {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = textColor
            )
        }
    }
}

internal data class ButtonColorSet(
    val buttonColors: ButtonColors,
    val contentColor: Color,
    val elevation: ButtonElevation? = null
)

@Composable
internal fun getButtonColors(variant: DsButtonVariant, isEnabled: Boolean): ButtonColorSet {
    val colorScheme = MaterialTheme.colorScheme

    return when (variant) {
        DsButtonVariant.PRIMARY -> ButtonColorSet(
            buttonColors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                disabledContainerColor = colorScheme.primary.copy(
                    alpha = Opacity.PRIMARY_DISABLED_CONTAINER
                ),
                disabledContentColor = colorScheme.onPrimary.copy(
                    alpha = Opacity.PRIMARY_DISABLED_CONTENT
                )
            ),
            contentColor = if (isEnabled) colorScheme.onPrimary else colorScheme.onPrimary.copy(
                alpha = Opacity.PRIMARY_DISABLED_CONTENT
            ),
            elevation = ButtonDefaults.buttonElevation()
        )

        DsButtonVariant.SECONDARY -> ButtonColorSet(
            buttonColors = ButtonDefaults.outlinedButtonColors(
                contentColor = colorScheme.primary,
                containerColor = Color.Transparent,
                disabledContentColor = colorScheme.onSurfaceVariant.copy(
                    alpha = Opacity.SECONDARY_DISABLED_CONTENT
                )
            ),
            contentColor = if (isEnabled) colorScheme.primary else colorScheme.onSurfaceVariant.copy(
                alpha = Opacity.SECONDARY_DISABLED_CONTENT
            ),
            elevation = null
        )

        DsButtonVariant.TEXT -> ButtonColorSet(
            buttonColors = ButtonDefaults.textButtonColors(
                contentColor = colorScheme.primary,
                disabledContentColor = colorScheme.onSurfaceVariant.copy(
                    alpha = Opacity.SECONDARY_DISABLED_CONTENT
                )
            ),
            contentColor = if (isEnabled) colorScheme.primary else colorScheme.onSurfaceVariant.copy(
                alpha = Opacity.SECONDARY_DISABLED_CONTENT
            ),
            elevation = null
        )
    }
}
