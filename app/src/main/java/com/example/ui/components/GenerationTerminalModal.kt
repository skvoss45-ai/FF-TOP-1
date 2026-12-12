package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.LogSeverity
import com.example.data.TerminalLogLine
import com.example.data.VaultAsset
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GenerationPhase

@Composable
fun GenerationTerminalModal(
    phase: GenerationPhase,
    playerUid: String,
    terminalLogs: List<TerminalLogLine>,
    progressPercent: Int,
    isGlitchingAt99: Boolean,
    generatedItems: List<VaultAsset>,
    pointsSpent: Int,
    onDone: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (phase == GenerationPhase.SUCCESS) onDone() },
        properties = DialogProperties(
            dismissOnBackPress = phase == GenerationPhase.SUCCESS,
            dismissOnClickOutside = phase == GenerationPhase.SUCCESS,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            when (phase) {
                GenerationPhase.PROCESSING -> {
                    TerminalProcessingCard(
                        playerUid = playerUid,
                        terminalLogs = terminalLogs,
                        progressPercent = progressPercent,
                        isGlitchingAt99 = isGlitchingAt99
                    )
                }
                GenerationPhase.SUCCESS -> {
                    GenerationSuccessCard(
                        playerUid = playerUid,
                        generatedItems = generatedItems,
                        pointsSpent = pointsSpent,
                        onDone = onDone
                    )
                }
                GenerationPhase.IDLE -> Unit
            }
        }
    }
}

@Composable
private fun TerminalProcessingCard(
    playerUid: String,
    terminalLogs: List<TerminalLogLine>,
    progressPercent: Int,
    isGlitchingAt99: Boolean
) {
    val animatedPct by animateIntAsState(
        targetValue = progressPercent,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "terminal_progress"
    )
    val glitchTransition = rememberInfiniteTransition(label = "glitch_99")
    val glitchOffset by glitchTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 70),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glitch_jitter"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = if (isGlitchingAt99) glitchOffset.dp else 0.dp)
            .cyberGlassCard(
                borderColor = if (isGlitchingAt99) CyberCrimson else NeonCyan,
                cornerRadius = 22.dp,
                borderWidth = 1.6.dp
            )
            .padding(20.dp)
            .testTag("terminal_processing_modal"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Terminal,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "VAULT PROTOCOL // SG-04",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            Text(
                text = "UID $playerUid",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan
            )
        }

        // Terminal Console Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF05070D))
                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            terminalLogs.takeLast(7).forEach { log ->
                val tagColor = when (log.severity) {
                    LogSeverity.INFO -> NeonCyan
                    LogSeverity.PROCESS -> ElectricPurple
                    LogSeverity.WARNING -> LegendaryGold
                    LogSeverity.SUCCESS -> CyberGreen
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "[${log.tag}] ",
                        style = MaterialTheme.typography.labelSmall,
                        color = tagColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = log.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
            }
        }

        // Animated Progress Bar with 99% Glitch Highlight
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isGlitchingAt99) "PACKET CHECKSUM SYNC..." else "ENCRYPTING & DISPATCHING...",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isGlitchingAt99) CyberCrimson else TextSecondary
                )
                Text(
                    text = "$animatedPct%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isGlitchingAt99) CyberCrimson else NeonCyan
                )
            }

            LinearProgressIndicator(
                progress = { animatedPct / 100f },
                color = if (isGlitchingAt99) CyberCrimson else NeonCyan,
                trackColor = Color.White.copy(alpha = 0.10f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
            )
        }
    }
}

@Composable
private fun GenerationSuccessCard(
    playerUid: String,
    generatedItems: List<VaultAsset>,
    pointsSpent: Int,
    onDone: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "check_pulse")
    val checkScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "check_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cyberGlassCard(borderColor = CyberGreen, cornerRadius = 22.dp, borderWidth = 1.8.dp)
            .padding(22.dp)
            .testTag("generation_success_modal"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Glowing Checkmark
        Box(
            modifier = Modifier
                .size(72.dp)
                .scale(checkScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(CyberGreen.copy(alpha = 0.35f), Color.Transparent)
                    )
                )
                .border(2.dp, CyberGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = stringResource(R.string.success_title),
                tint = CyberGreen,
                modifier = Modifier.size(44.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.success_title),
                style = MaterialTheme.typography.headlineSmall,
                color = CyberGreen,
                textAlign = TextAlign.Center
            )
            Text(
                text = "TARGET UID: $playerUid",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan
            )
        }

        // Queued Items Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            generatedItems.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• ${item.name}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = item.rarity.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = item.rarity.primaryColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vault Points Deducted",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = LegendaryGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (pointsSpent == 0) "FREE (AD PASS)" else "-$pointsSpent VP",
                        style = MaterialTheme.typography.labelMedium,
                        color = LegendaryGold
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.success_message),
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onDone,
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberGreen,
                contentColor = CyberObsidian
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("success_done_button")
        ) {
            Text(
                text = stringResource(R.string.success_done_cta),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
