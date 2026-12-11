package com.tmrap.dalidade

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    var m = modifier
        .clip(shape)
        .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
        .border(1.dp, CardBorder, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m, content = content)
}

/** Baş sahypadaky banner üçin gyzyl öwüşginli kartа */
@Composable
fun RedBannerCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(BannerLeft, BannerMid, BannerRight)))
            .border(1.dp, BannerBorder, shape),
        content = content
    )
}

/** Ýokarky header: ýumşak kölegeli, ýokary galdyrylan görnüşde */
@Composable
fun TopBarShell(content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    Row(
        Modifier
            .zIndex(1f)
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .background(Brush.verticalGradient(listOf(Color(0xFF17604A), Color(0xFF0E3E2C))), shape)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/** Ritme goşulýan ýaly gymyldaýan tolkun */
@Composable
fun Waveform(modifier: Modifier = Modifier, color: Color = Accent) {
    val t by rememberInfiniteTransition(label = "wave").animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "t"
    )
    Canvas(modifier) {
        val n = 9
        val bw = size.width / (n * 2f - 1f)
        val beat = 0.75f + 0.25f * abs(sin(PI.toFloat() * t * 2f))
        for (i in 0 until n) {
            val k = 1 + i % 3
            val wave = 0.5f + 0.5f * sin(2f * PI.toFloat() * t * k + i * 0.9f)
            val env = 1f - abs(i - (n - 1) / 2f) / n * 0.9f
            val v = (0.2f + 0.8f * wave * env) * beat
            val bh = size.height * v.coerceIn(0.12f, 1f)
            drawRoundRect(
                color = color,
                topLeft = Offset(i * 2 * bw, (size.height - bh) / 2f),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(bw / 2f)
            )
        }
    }
}

@Composable
private fun FloatingNote(
    symbol: String, dx: Float, dy: Float,
    duration: Int, delay: Int, size: TextUnit,
    color: Color,
    modifier: Modifier = Modifier
) {
    val t by rememberInfiniteTransition(label = "note").animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(duration, easing = LinearEasing), initialStartOffset = StartOffset(delay)),
        label = "n"
    )
    Text(
        symbol, color = color, fontSize = size,
        modifier = modifier.graphicsLayer {
            translationX = dx * density * t
            translationY = dy * density * t
            alpha = if (t < 0.2f) t / 0.2f else (1f - t) / 0.8f
            val s = 0.6f + 0.6f * t
            scaleX = s
            scaleY = s
            rotationZ = dx * 0.3f * t
        }
    )
}

/** Tolkunyň daşyna çykyp duran ýaşyl aýdym notalary */
@Composable
fun MusicBurst(modifier: Modifier = Modifier, waveColor: Color = Accent, noteColor: Color = Accent) {
    Box(modifier.size(width = 104.dp, height = 92.dp), contentAlignment = Alignment.Center) {
        Waveform(Modifier.width(60.dp).height(46.dp), waveColor)
        FloatingNote("♪", -40f, -34f, 2600, 0, 20.sp, noteColor)
        FloatingNote("♫", 36f, -38f, 3000, 700, 22.sp, noteColor)
        FloatingNote("♪", 4f, -44f, 2800, 1400, 16.sp, noteColor)
        FloatingNote("♫", 44f, 8f, 3200, 1000, 16.sp, noteColor)
        FloatingNote("♪", -44f, 10f, 2700, 1900, 18.sp, noteColor)
        FloatingNote("♫", -14f, 36f, 3100, 2300, 15.sp, noteColor)
    }
}

/** Gözlegi arassalaýan tegelek, ýumşak kölegeli X düwmesi */
@Composable
fun ClearButton(onClick: () -> Unit) {
    Box(
        Modifier
            .padding(end = 10.dp)
            .size(28.dp)
            .shadow(6.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
            .background(Color(0xFF1F6B4B), CircleShape)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Close, null, tint = TextMain, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun Avatar(size: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.ic_launcher), null, modifier.size(size))
}

@Composable
fun ActionChip(icon: ImageVector?, label: String, tint: Color = Accent, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .clip(shape)
            .background(ChipBg)
            .border(1.dp, CardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Text(label, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
