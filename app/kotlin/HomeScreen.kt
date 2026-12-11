package com.tmrap.dalidade

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.IconButton

@Composable
fun HomeScreen(vm: MainViewModel, onOpen: (Int) -> Unit, onSettings: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val list = remember(query, vm.songs) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) vm.songs
        else vm.songs.filter { s ->
            s.title.lowercase().contains(q) || s.verses.any { it.lowercase().contains(q) }
        }
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Avatar(46.dp)
                Box(Modifier.weight(1f))
                IconButton(onClick = { runCatching { focus.requestFocus() } }) {
                    Icon(Icons.Filled.Search, null, tint = TextDim)
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, null, tint = TextDim)
                }
            }
        }
        item {
            Column(Modifier.padding(top = 8.dp)) {
                Text("Däli Däde", color = TextMain, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text("Syke Däli • Rep sözleri", color = TextDim, fontSize = 15.sp)
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Däli Däde\nSözler Ummany",
                            color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp
                        )
                        Text(
                            "${vm.songs.size} aýdymyň doly tekstleri • 100% Offline elýeterli",
                            color = TextDim, fontSize = 13.sp, lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                    Waveform(Modifier.padding(start = 12.dp).width(70.dp).height(56.dp))
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).focusRequester(focus),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                placeholder = { Text("Aýdym ýa-da sözden gözle...", color = TextDim) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Accent) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextMain,
                    unfocusedTextColor = TextMain,
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = CardBorder,
                    cursorColor = Accent,
                    focusedContainerColor = ChipBg,
                    unfocusedContainerColor = ChipBg
                )
            )
        }
        if (list.isEmpty()) {
            item {
                Text(
                    "Hiç zat tapylmady",
                    color = TextDim,
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    fontSize = 15.sp
                )
            }
        }
        items(list, key = { it.id }) { s -> SongRow(s.title, s.album, s.year, s.verseCount) { onOpen(s.id) } }
    }
}

@Composable
fun SongRow(title: String, album: String, year: Int, verses: Int, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                val yearTxt = if (year > 0) " ($year)" else ""
                Text(
                    "Albom: $album$yearTxt • $verses bent",
                    color = TextDim, fontSize = 13.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextDim)
        }
    }
}
