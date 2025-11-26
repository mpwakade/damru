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
    rotation: State<Float>,
    beatTrigger: State<Long>,
    onTap: () -> Unit
) {
    // Pulse animation state
    val scale = remember { Animatable(1f) }
    
    // Trigger pulse when beat timestamp changes
    LaunchedEffect(beatTrigger.value) {
        if (beatTrigger.value > 0) {
            scale.snapTo(1f)
            scale.animateTo(1.15f, animationSpec = tween(50, easing = FastOutSlowInEasing))
            scale.animateTo(1f, animationSpec = tween(150, easing = LinearEasing))
        }
    }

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
        // Glow effect (only visible during beat)
        val glowAlpha by animateFloatAsState(
            targetValue = if (scale.value > 1.0f) 0.6f else 0f,
            animationSpec = tween(100),
            label = "glow"
        )
        
        Box(
            modifier = Modifier
                .size(250.dp)
                .scale(scale.value * 1.2f)
                .background(Color.Yellow.copy(alpha = glowAlpha), CircleShape)
                .blur(30.dp)
        )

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
                        rotationZ = rotation.value
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTap() }
            )
            
            Spacer(modifier = Modifier.height(64.dp))

            Text(
                text = "Tilt Left/Right to Play",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = Color.White.copy(alpha = 0.8f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}