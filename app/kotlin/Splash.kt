package com.tmrap.dalidade

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold1 = Color(0xFF8A6A1F)
private val Gold2 = Color(0xFFE8C766)
private val Gold3 = Color(0xFFFFF0B0)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 5000, easing = LinearEasing))
        onFinished()
    }

    val shimmer by rememberInfiniteTransition(label = "s").animateFloat(
        initialValue = -0.3f, targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer"
    )

    Box(Modifier.fillMaxSize()) {
        Image(
            painterResource(R.drawable.splash_bg), null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                .padding(horizontal = 48.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "${(progress.value * 100).toInt()}%",
                style = TextStyle(
                    brush = Brush.verticalGradient(listOf(Gold3, Gold2)),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(Color(0xAAE8C766), blurRadius = 14f)
                )
            )
            val shape = RoundedCornerShape(50)
            Box(
                Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(shape)
                    .background(Color(0x66000000))
                    .border(1.dp, Gold1, shape)
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.value)
                        .clip(shape)
                        .background(Brush.horizontalGradient(listOf(Gold1, Gold2, Gold3)))
                        .drawWithContent {
                            drawContent()
                            val w = size.width
                            val x = w * shimmer
                            drawRect(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color(0x99FFFFFF), Color.Transparent),
                                    startX = x - 60f, endX = x + 60f
                                )
                            )
                        }
                )
            }
        }
    }
}
