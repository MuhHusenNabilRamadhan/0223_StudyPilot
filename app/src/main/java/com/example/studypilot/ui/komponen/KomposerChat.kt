package com.example.studypilot.ui.komponen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.example.studypilot.R
import com.example.studypilot.ui.theme.BorderLightBlue
import com.example.studypilot.ui.theme.NavyPrimary
import com.example.studypilot.ui.theme.PureWhite
import com.example.studypilot.ui.theme.SurfaceLightBlue
import com.example.studypilot.ui.theme.TextMutedGray

@Composable
fun ChatMessageComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PureWhite,
        border = BorderStroke(
            dimensionResource(R.dimen.chat_composer_border_thin),
            BorderLightBlue
        ),
        tonalElevation = dimensionResource(R.dimen.chat_composer_elevation_2)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.chat_composer_padding_horizontal),
                    vertical = dimensionResource(R.dimen.chat_composer_padding_vertical)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(placeholder, color = TextMutedGray) },
                maxLines = 4,
                enabled = !isSending,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (value.isNotBlank() && !isSending) onSend()
                }),
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.chat_composer_input_radius)
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NavyPrimary,
                    unfocusedBorderColor = BorderLightBlue,
                    focusedContainerColor = SurfaceLightBlue,
                    unfocusedContainerColor = SurfaceLightBlue
                )
            )
            Spacer(
                modifier = Modifier.width(
                    dimensionResource(R.dimen.chat_composer_spacing_8)
                )
            )
            FilledIconButton(
                onClick = onSend,
                enabled = value.isNotBlank() && !isSending,
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = NavyPrimary,
                    contentColor = PureWhite
                ),
                modifier = Modifier.size(
                    dimensionResource(R.dimen.chat_composer_button_size)
                )
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(
                            dimensionResource(R.dimen.chat_composer_loading_size)
                        ),
                        color = PureWhite,
                        strokeWidth = dimensionResource(R.dimen.chat_composer_loading_stroke)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chat_composer_send)
                    )
                }
            }
        }
    }
}