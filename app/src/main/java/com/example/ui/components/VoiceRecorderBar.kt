package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.voiceglow.VoiceBeam
import com.example.ui.components.voiceglow.VoiceBeamColorVariant
import com.example.ui.components.voiceglow.VoiceBeamTheme
import com.example.ui.components.voiceglow.VoiceBeamType
import com.example.ui.components.voiceglow.VoiceBeamOptions
import com.example.ui.theme.EditorialTypography
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun VoiceRecorderBar(
    voiceLevel: Float,
    voiceFrequencyBands: List<Float>,
    durationSeconds: Int,
    onSendVoiceMemo: () -> Unit,
    onCancelRecording: () -> Unit,
    modifier: Modifier = Modifier,
    colorVariant: VoiceBeamColorVariant = VoiceBeamColorVariant.Candy
) {
    val scaleAnim = remember { Animatable(0.75f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scaleAnim.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = 0.65f,
                    stiffness = 450f
                )
            )
        }
        launch {
            alphaAnim.animateTo(
                1f,
                animationSpec = tween(250)
            )
        }
    }

    VoiceBeam(
        level = voiceLevel,
        frequencyBands = voiceFrequencyBands,
        colorVariant = colorVariant,
        theme = if (isSystemInDarkTheme()) VoiceBeamTheme.Dark else VoiceBeamTheme.Light,
        type = VoiceBeamType.Default,
        options = VoiceBeamOptions(
            sensitivity = 5f,
            threshold = 0.01f,
            attack = 0.12f,
            release = 0.3f,
            idle = 0.06f,
            bandStrength = 2.2f,
            bandWidth = 1.7f
        ),
        cornerRadius = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .graphicsLayer { alpha = alphaAnim.value }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Recording red dot badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer {
                            scaleX = scaleAnim.value
                            scaleY = scaleAnim.value
                            alpha = alphaAnim.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFFFF3B30), CircleShape)
                    )
                }

                // Recording Duration Text
                Text(
                    text = formatDuration(durationSeconds),
                    style = EditorialTypography.MonospacedNumeral,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.weight(1f))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Cancel Button
                IconButton(
                    onClick = onCancelRecording,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Cancel recording",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Send Voice Memo Button
                FilledIconButton(
                    onClick = onSendVoiceMemo,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer {
                            scaleX = scaleAnim.value
                            scaleY = scaleAnim.value
                            alpha = alphaAnim.value
                        }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send voice memo",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val totalSeconds = seconds.coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
