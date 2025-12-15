package br.com.nubank.designsystem.components.buttons

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import br.com.nubank.designsystem.theme.Dimensions
import br.com.nubank.designsystem.theme.Opacity

/**
 * Botón de acción basado en icono que utiliza los tokens del Design System de Nubank.
 * Ideal para acciones secundarias o terciarias en filas/tarjetas.
 * * @param icon El vector de imagen (ImageVector) para el ícono.
 * @param contentDescription Descripción de accesibilidad para el ícono.
 * @param onClick El callback que se ejecuta al hacer clic.
 * @param modifier Modificador opcional.
 * @param isEnabled Indica si el botón está activo.
 */
@Composable
fun DsIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(Dimensions.ButtonHeight),
        enabled = isEnabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                alpha = Opacity.SECONDARY_DISABLED_CONTENT
            )
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(Dimensions.ButtonIconHeight)
        )
    }
}
