package com.ollainteligente.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

class ConfettiParticle(
    var x: Float,
    var y: Float,
    val color: Color,
    val size: Float,
    val velocityX: Float,
    var velocityY: Float,
    var rotation: Float,
    val rotationSpeed: Float,
    val shape: Int
)

@Composable
fun ConfettiEffect(
    modifier: Modifier = Modifier,
    isActive: Boolean,
    onFinished: () -> Unit = {}
) {
    val density = LocalDensity.current
    var particles by remember { mutableStateOf<List<ConfettiParticle>>(emptyList()) }
    var frame by remember { mutableIntStateOf(0) }

    val confettiColors = listOf(
        Color(0xFFFF6B9D),
        Color(0xFF6C63FF),
        Color(0xFF4ECDC4),
        Color(0xFFFFD93D),
        Color(0xFF6BCF7F),
        Color(0xFFFF9B50),
        Color(0xFFFF5757),
        Color(0xFF00D9FF),
    )

    LaunchedEffect(isActive) {
        if (isActive && particles.isEmpty()) {
            with(density) {
                particles = List(150) {
                    val startX = Random.nextFloat() * 1080.dp.toPx()
                    ConfettiParticle(
                        x = startX,
                        y = -Random.nextFloat() * 300.dp.toPx(),
                        color = confettiColors.random(),
                        size = Random.nextFloat() * 12.dp.toPx() + 8.dp.toPx(),
                        velocityX = (Random.nextFloat() - 0.5f) * 5.dp.toPx(),
                        velocityY = Random.nextFloat() * 4.dp.toPx() + 3.dp.toPx(),
                        rotation = Random.nextFloat() * 360f,
                        rotationSpeed = (Random.nextFloat() - 0.5f) * 15f,
                        shape = Random.nextInt(2)
                    )
                }
            }

            kotlinx.coroutines.delay(4000)
            particles = emptyList()
            onFinished()
        }
    }

    LaunchedEffect(particles, frame) {
        if (particles.isNotEmpty()) {
            kotlinx.coroutines.delay(16)
            frame++
        }
    }

    if (particles.isNotEmpty()) {
        Canvas(modifier = modifier.fillMaxSize()) {
            particles.forEach { particle ->
                particle.y += particle.velocityY
                particle.x += particle.velocityX + sin(frame * 0.05f) * 2f
                particle.rotation += particle.rotationSpeed
                particle.velocityY += 0.2f

                if (particle.y < size.height + 100f) {
                    rotate(particle.rotation, Offset(particle.x, particle.y)) {
                        if (particle.shape == 0) {
                            drawRect(
                                color = particle.color,
                                topLeft = Offset(
                                    particle.x - particle.size / 2,
                                    particle.y - particle.size
                                ),
                                size = Size(particle.size, particle.size * 2f)
                            )
                        } else {
                            drawCircle(
                                color = particle.color,
                                radius = particle.size / 2,
                                center = Offset(particle.x, particle.y)
                            )
                        }
                    }
                }
            }
        }
    }
}