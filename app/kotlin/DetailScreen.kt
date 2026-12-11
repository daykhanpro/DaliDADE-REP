package com.tmrap.dalidade

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DetailScreen(
    vm: MainViewModel,
    id: Int,
    onBack: () -> Unit,
    onNavigateSong: (Int) -> Unit
) {
    val song = vm.song(id)
    if (song == null) {
        onBack()
        return
    }
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isFav = id in vm.favorites
    val idx = vm.songs.indexOfFirst { it.id == id }
    val prev = vm.songs.getOrNull(idx - 1)
    val next = vm.songs.getOrNull(idx + 1)
    val scale = vm.fontScale

    fun share() {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${song.title} - Däli Däde\n\n${song.fullText}")
        }
        ctx.startActivity(Intent.createChooser(i, "Paýlaş"))
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextMain)
            }
            Text(
                song.title, color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f), maxLines = 1
            )
            IconButton(onClick = { vm.toggleFav(id) }) {
                Icon(Icons.Filled.Favorite, null, tint = if (isFav) Accent else TextDim)
            }
            IconButton(onClick = { vm.cycleFont() }) {
                Text("Tт", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            IconButton(onClick = { share() }) {
                Icon(Icons.Filled.Share, null, tint = TextMain)
            }
        }

        // Info card
        GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(52.dp)
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text("Däli Däde", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("${song.verseCount} bent, ${song.lineCount} setir", color = TextDim, fontSize = 13.sp)
                }
                Waveform(Modifier.width(30.dp).height(26.dp))
            }
        }

        // Action chips
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionChip(null, "Teksti göçür") {
                clipboard.setText(AnnotatedString(song.fullText))
                Toast.makeText(ctx, "Tekst göçürildi", Toast.LENGTH_SHORT).show()
            }
            ActionChip(
                Icons.Filled.Favorite,
                if (isFav) "Saýlananlardan aýyr" else "Saýlananlara goş",
                if (isFav) Accent else TextDim
            ) { vm.toggleFav(id) }
            ActionChip(Icons.Filled.Share, "Paýlaş") { share() }
        }

        HorizontalDivider(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = CardBorder)

        // Lyrics
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            song.verses.forEachIndexed { i, verse ->
                Text("Bent ${i + 1}", color = TextDim, fontSize = 12.sp)
                Text(
                    verse,
                    color = TextMain,
                    fontSize = (17 * scale).sp,
                    lineHeight = (27 * scale).sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 18.dp)
                )
            }
        }

        // Prev / Next
        HorizontalDivider(color = CardBorder)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val prevMod = if (prev != null) Modifier.clickable { onNavigateSong(prev.id) } else Modifier
            val nextMod = if (next != null) Modifier.clickable { onNavigateSong(next.id) } else Modifier
            Row(prevMod, verticalAlignment = Alignment.CenterVertically) {
                val c = if (prev != null) TextMain else TextDim.copy(alpha = 0.35f)
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = c, modifier = Modifier.size(20.dp))
                Text("  Öňki aýdym", color = c, fontSize = 14.sp)
            }
            Row(nextMod, verticalAlignment = Alignment.CenterVertically) {
                val c = if (next != null) TextMain else TextDim.copy(alpha = 0.35f)
                Text("Indiki aýdym  ", color = c, fontSize = 14.sp)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = c, modifier = Modifier.size(20.dp))
            }
        }
    }
}
