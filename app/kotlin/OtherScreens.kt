package com.tmrap.dalidade

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FavoritesScreen(vm: MainViewModel, onOpen: (Int) -> Unit) {
    val favs = vm.songs.filter { it.id in vm.favorites }
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Saýlananlar", color = TextMain, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        if (favs.isEmpty()) {
            item {
                Text(
                    "Heniz saýlanan aýdym ýok. Aýdymyň içinde ýürek düwmesine basyň.",
                    color = TextDim, fontSize = 15.sp, modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
        items(favs, key = { it.id }) { s ->
            SongRow(s.title, s.album, s.year, s.verseCount) { onOpen(s.id) }
        }
    }
}

@Composable
fun AboutScreen() {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Avatar(72.dp)
        Text("Däli Däde — Sözler", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        GlassCard(Modifier.fillMaxWidth()) {
            Text(
                "Bu programma Däli Däde atly reperiň aýdym sözlerini jemleýär. " +
                    "Içinde mp3 faýl ýok — diňe aýdymlaryň atlary we setirleri bar. " +
                    "Hemme zat internetsiz (offline) işleýär.",
                color = TextMain, fontSize = 15.sp, lineHeight = 22.sp,
                modifier = Modifier.padding(18.dp)
            )
        }
        Text("Wersiýa 1.0", color = TextDim, fontSize = 13.sp)
    }
}
