package com.tmrap.dalidade

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.IconButton

@Composable
fun HomeScreen(vm: MainViewModel, onOpen: (Int) -> Unit, onSettings: () -> Unit) {
    // remember (saveable däl): aýdyma girip yzyna çykanda gözleg meýdany ýene gizlin bolýar
    var query by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val list = remember(query, vm.songs) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) vm.songs
        else vm.songs.filter { s ->
            s.title.lowercase().contains(q) || s.verses.any { it.lowercase().contains(q) }
        }
    }

    Column(Modifier.fillMaxSize()) {
    TopBarShell {
        Avatar(40.dp, Modifier.padding(start = 8.dp))
        Box(Modifier.weight(1f))
        IconButton(onClick = {
            if (showSearch) {
                showSearch = false
                query = ""
                focusManager.clearFocus()
            } else {
                showSearch = true
            }
        }) {
            Icon(Icons.Filled.Search, null, tint = TextMain)
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Filled.Settings, null, tint = TextMain)
        }
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Däli Däde", color = TextMain, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text("Syke Däli • Rep sözleri", color = TextDim, fontSize = 15.sp)
            }
        }
        item {
            RedBannerCard(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Box(Modifier.fillMaxWidth().height(150.dp)) {
                    // Tolkun we notalar adamyň aňyrsynda
                    MusicBurst(Modifier.align(Alignment.CenterEnd).padding(end = 63.dp), BannerAccent)
                    // Kesilen surat: sagda, aşagyna ýapyşyk, çep gyrasy ýumşak ýitýär
                    Image(
                        painterResource(R.drawable.banner_man), null,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .height(142.dp)
                            .aspectRatio(0.965f)
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color.Black),
                                        startX = 0f, endX = size.width * 0.3f
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            },
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter
                    )
                    Column(
                        Modifier.align(Alignment.CenterStart).width(158.dp).padding(start = 18.dp)
                    ) {
                        Text(
                            "Däli Däde\nSözler Ummany",
                            color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp
                        )
                        Text(
                            "${vm.songs.size} aýdymyň doly tekstleri • 100% Offline elýeterli",
                            color = BannerTextDim, fontSize = 12.sp, lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
        // Gizlin wagty element ýok, şonuň üçin kartanyň aşagynda artyk boşluk galmaýar
        if (showSearch) item {
            AnimatedVisibility(
                visibleState = remember { MutableTransitionState(false).apply { targetState = true } },
                enter = expandVertically() + fadeIn()
            ) {
            LaunchedEffect(Unit) { focus.requestFocus() }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).focusRequester(focus),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                placeholder = { Text("Aýdym ýa-da sözden gözle...", color = TextDim) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Accent) },
                trailingIcon = if (query.isNotEmpty()) {
                    { ClearButton { query = "" } }
                } else null,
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
