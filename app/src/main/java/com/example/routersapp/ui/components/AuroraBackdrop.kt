package com.example.routersapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.routersapp.ui.theme.*

@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "auroraTransition")
    val drift1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift1"
    )
    val drift2 by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(34000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift2"
    )

    Canvas(modifier = modifier) {
        drawRect(color = AuroraVoid)

        val w = size.width
        val h = size.height

        val rad1 = Math.toRadians(drift1.toDouble())
        val x1 = (w * 0.3f) + (Math.sin(rad1) * w * 0.25f).toFloat()
        val y1 = (h * 0.25f) + (Math.cos(rad1) * h * 0.15f).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuroraCyan.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(x1, y1),
                radius = w * 0.65f
            ),
            center = Offset(x1, y1),
            radius = w * 0.65f
        )

        val rad2 = Math.toRadians(drift2.toDouble())
        val x2 = (w * 0.7f) + (Math.cos(rad2) * w * 0.2f).toFloat()
        val y2 = (h * 0.7f) + (Math.sin(rad2) * h * 0.2f).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuroraMint.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(x2, y2),
                radius = w * 0.6f
            ),
            center = Offset(x2, y2),
            radius = w * 0.6f
        )

        val x3 = w * 0.5f
        val y3 = (h * 0.5f) + (Math.sin(rad1 * 0.8) * h * 0.2f).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuroraViolet.copy(alpha = 0.09f), Color.Transparent),
                center = Offset(x3, y3),
                radius = w * 0.55f
            ),
            center = Offset(x3, y3),
            radius = w * 0.55f
        )
    }
}
