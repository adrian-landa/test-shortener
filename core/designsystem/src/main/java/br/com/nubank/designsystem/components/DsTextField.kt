package br.com.nubank.designsystem.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import br.com.nubank.designsystem.theme.Shapes

/**
 * Customizable text field with support for error messages and theming.
 * @param value The current text to display in the field.
 * @param onValueChange Callback triggered when the text changes.
 * @param label The label to display inside the text field when it is focused.
 * @param placeholder The placeholder text to show when the field is empty.
 * @param error Optional error message to display below the field if there's a validation error.
 * @param shape The shape of the text field's outline.
 * @param keyboardOptions Keyboard options for input type and behavior.
 * @param visualTransformation Visual transformation applied to the text (e.g., password dots).
 * @param singleLine Whether the text field is a single line or can have multiple lines.
 */
@Suppress("LongParameterList")
@Composable
fun DsTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = String(),
    error: String? = null,
    shape: Shape = Shapes.Pill,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true
) {
    val isError = error != null
    val colorScheme = MaterialTheme.colorScheme

    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label) },
        placeholder = { Text(text = placeholder) },
        isError = isError,
        supportingText = if (isError) {
            { Text(text = error) }
        } else null,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = shape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = colorScheme.primary,
            focusedLabelColor = colorScheme.primary,
            unfocusedIndicatorColor = colorScheme.surfaceVariant,
            errorIndicatorColor = colorScheme.error,
            errorLabelColor = colorScheme.error,
            focusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f),
            unfocusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f),
            errorContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    )
}
