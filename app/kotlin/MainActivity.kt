package com.tmrap.dalidade

import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(0xFF062214.toInt()))
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent { DaliDadeTheme { AppRoot() } }
    }
}

private data class Tab(val route: String, val label: String, val on: ImageVector, val off: ImageVector)

private val tabs = listOf(
    Tab("home", "Baş sahypa", Icons.Filled.Home, Icons.Filled.Home),
    Tab("favs", "Saýlananlar", Icons.Filled.Favorite, Icons.Filled.Favorite),
    Tab("about", "App barada", Icons.Filled.Info, Icons.Filled.Info)
)

@Composable
fun AppRoot() {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    if (showSplash) SplashScreen { showSplash = false } else MainContent()
}

@Composable
private fun MainContent() {
    val vm: MainViewModel = viewModel()
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    fun goTab(r: String) = nav.navigate(r) {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    Surface(color = Color.Transparent, contentColor = TextMain) {
        Box(Modifier.fillMaxSize().background(BgBottom)) {
            // Ähli sahypalar (baş sahypa, aýdym sözleri, sazlamalar...) üçin umumy ýaşyl nagyşly fon
            Image(
                painterResource(R.drawable.app_bg), null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            NavHost(nav, startDestination = "home") {
                composable("home") {
                    HomeScreen(vm, onOpen = { nav.navigate("song/$it") }, onSettings = { nav.navigate("settings") })
                }
                composable("settings") { SettingsScreen(vm) { nav.popBackStack() } }
                composable("favs") { FavoritesScreen(vm) { nav.navigate("song/$it") } }
                composable("about") { AboutScreen() }
                composable(
                    "song/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { be ->
                    val id = be.arguments?.getInt("id") ?: 0
                    DetailScreen(
                        vm, id,
                        onBack = { nav.popBackStack() },
                        onNavigateSong = { nid ->
                            nav.navigate("song/$nid") { popUpTo("song/{id}") { inclusive = true } }
                        }
                    )
                }
            }

            if (route in tabs.map { it.route }) {
                BottomBar(
                    current = route!!,
                    onSelect = { goTab(it) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun BottomBar(current: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Box(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(BarBg)
                .border(1.dp, CardBorder, shape)
                .navigationBarsPadding()
                .padding(top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { t ->
                val sel = t.route == current
                Column(
                    Modifier.weight(1f).clickable { onSelect(t.route) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (sel) Accent.copy(alpha = 0.28f) else Color.Transparent)
                            .padding(horizontal = 22.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            if (sel) t.on else t.off, null,
                            tint = if (sel) Accent else TextDim,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        t.label,
                        color = if (sel) TextMain else TextDim,
                        fontSize = 12.sp,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }
        }
    }
}
