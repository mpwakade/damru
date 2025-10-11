package com.mpwak.damru

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun DamruScreen(isShaking: State<Boolean>) {
    // infinite rotation animation only while shaking
    val infiniteTransition = rememberInfiniteTransition(label = "damruRotate")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isShaking.value) 720f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // When shaking stops, freeze at current rotation
    val rotationValue by rememberUpdatedState(rotation)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.damru),
            contentDescription = "Damru",
            modifier = Modifier
                .size(220.dp)
                .rotate(if (isShaking.value) rotation else rotationValue)
        )
    }
}