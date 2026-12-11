package com.tmrap.dalidade

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgTop = Color(0xFF0E4A32)
val BgBottom = Color(0xFF03130C)
val Accent = Color(0xFF3DDC97)
val TextMain = Color(0xFFF2FBF6)
val TextDim = Color(0xFFA9C7B8)
val CardTop = Color(0x66246B4E)
val CardBottom = Color(0x66123D2B)
val CardBorder = Color(0x803F7A62)
val BarBg = Color(0xF20B2E21)
val ChipBg = Color(0x33000000)

private val Scheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF00391F),
    background = BgBottom,
    surface = Color(0xFF0B2E21),
    onSurface = TextMain,
    onBackground = TextMain
)

@Composable
fun DaliDadeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
