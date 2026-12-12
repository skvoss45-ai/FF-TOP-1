package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PlayerUidSection(
    uid: String,
    uidError: String?,
    isUidValid: Boolean,
    onUidChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        uidError != null -> CyberCrimson
        isUidValid -> CyberGreen
        else -> NeonCyan
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .cyberGlassCard(borderColor = borderColor, cornerRadius = 18.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Badge,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.uid_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            if (isUidValid) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberGreen.copy(alpha = 0.14f))
                        .border(1.dp, CyberGreen.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = stringResource(R.string.uid_valid_badge),
                        tint = CyberGreen,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.uid_valid_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberGreen
                    )
                }
            } else {
                Text(
                    text = "${uid.length}/10 DIGITS",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uidError != null) CyberCrimson else TextMuted
                )
            }
        }

        // Strict numeric-only Free Fire UID field (No Nickname input)
        OutlinedTextField(
            value = uid,
            onValueChange = onUidChanged,
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(R.string.uid_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
            isError = uidError != null,
            trailingIcon = {
                if (uid.isNotEmpty()) {
                    androidx.compose.material3.IconButton(
                        onClick = { onUidChanged("") },
                        modifier = Modifier.testTag("clear_uid_button")
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Clear,
                            contentDescription = "Clear UID",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (uidError != null) CyberCrimson else NeonCyan,
                unfocusedBorderColor = if (uidError != null) CyberCrimson else Color.White.copy(alpha = 0.18f),
                errorBorderColor = CyberCrimson,
                focusedContainerColor = Color(0xFF0B0E17),
                unfocusedContainerColor = Color(0xFF0B0E17),
                cursorColor = NeonCyan
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_uid_input")
        )

        Text(
            text = stringResource(R.string.uid_helper),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )

        AnimatedVisibility(visible = uidError != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberCrimson.copy(alpha = 0.16f))
                    .border(1.dp, CyberCrimson.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("uid_error_banner"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = CyberCrimson,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = uidError ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFB3C7)
                )
            }
        }
    }
}
