package com.mpwak.damru

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DamruScreen(
    isShaking: State<Boolean>,
    onTogglePlay: () -> Unit
) {
    val isPlaying = isShaking.value

    // Animation for rotation (shake effect)
    val infiniteTransition = rememberInfiniteTransition(label = "damruShake")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    // Smoothly transition rotation to 0 when not playing
    val currentRotation by animateFloatAsState(
        targetValue = if (isPlaying) rotation else 0f,
        label = "smoothRotation"
    )

    // Pulse effect for scale
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    val currentScale by animateFloatAsState(
        targetValue = if (isPlaying) scale else 1f,
        label = "smoothScale"
    )

    // Background Gradient
    val backgroundBrush = Brush.radialGradient(
        colors = listOf(
            Color(0xFFFF9933), // Saffron
            Color(0xFF8B0000)  // Deep Red
        ),
        center = androidx.compose.ui.geometry.Offset.Unspecified,
        radius = Float.POSITIVE_INFINITY
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        // Glow effect
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .scale(currentScale * 1.2f)
                    .background(Color.Yellow.copy(alpha = 0.3f), CircleShape)
                    .blur(30.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Damru",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                ),
                modifier = Modifier.padding(bottom = 48.dp)
            )

            Image(
                painter = painterResource(id = R.drawable.damru),
                contentDescription = "Damru",
                modifier = Modifier
                    .size(220.dp)
                    .graphicsLayer {
                        rotationZ = currentRotation
                        scaleX = currentScale
                        scaleY = currentScale
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null // Remove ripple for cleaner look
                    ) { onTogglePlay() }
            )
            
            Spacer(modifier = Modifier.height(64.dp))

            Text(
                text = if (isPlaying) "Playing..." else "Shake or Tap to Play",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = Color.White.copy(alpha = 0.8f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}