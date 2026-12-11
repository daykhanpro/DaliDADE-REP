package com.tmrap.dalidade

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

data class Song(
    val id: Int,
    val title: String,
    val album: String,
    val year: Int,
    val verses: List<String>
) {
    val verseCount: Int get() = verses.size
    val lineCount: Int get() = verses.sumOf { v -> v.lines().count { it.isNotBlank() } }
    val fullText: String get() = verses.joinToString("\n\n")
}

/*
 * AÝDYM GOŞMAK: aşakdaky sanawa täze Song(...) ýazyň.
 * id — her aýdym üçin üýtgeşik san. Her bent — """ """ içinde, setirler aýry-aýry ýazylýar.
 */
val songList = listOf(
    Song(
        1, "Ýene-de Men", "Aşgabat", 2014,
        listOf(
            """
            Bu ýerde 1-nji bendiň 1-nji setiri
            Bu ýerde 1-nji bendiň 2-nji setiri
            Bu ýerde 1-nji bendiň 3-nji setiri
            Bu ýerde 1-nji bendiň 4-nji setiri
            """.trimIndent(),
            """
            Bu ýerde 2-nji bendiň 1-nji setiri
            Bu ýerde 2-nji bendiň 2-nji setiri
            Bu ýerde 2-nji bendiň 3-nji setiri
            Bu ýerde 2-nji bendiň 4-nji setiri
            """.trimIndent()
        )
    ),
    Song(
        2, "Däli Däde", "Ýürek Sesim", 2012,
        listOf(
            """
            Bu ýerde 1-nji bendiň setirleri
            Ikinji setir
            Üçünji setir
            Dördünji setir
            """.trimIndent()
        )
    ),
    Song(
        3, "Gara Gözleriň", "Durmuşym", 2015,
        listOf(
            """
            Bu ýerde 1-nji bendiň setirleri
            Ikinji setir
            Üçünji setir
            Dördünji setir
            """.trimIndent()
        )
    ),
    Song(
        4, "Uzak Ýollar", "Rap Ýoly", 2016,
        listOf(
            """
            Bu ýerde 1-nji bendiň setirleri
            Ikinji setir
            Üçünji setir
            Dördünji setir
            """.trimIndent()
        )
    ),
    Song(
        5, "Hakyýat", "Şahyrana", 2017,
        listOf(
            """
            Bu ýerde 1-nji bendiň setirleri
            Ikinji setir
            Üçünji setir
            Dördünji setir
            """.trimIndent()
        )
    )
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("dali_dade", Context.MODE_PRIVATE)

    val songs: List<Song> = songList

    var favorites by mutableStateOf(
        prefs.getStringSet("fav", emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()
    )
        private set

    var fontScale by mutableFloatStateOf(prefs.getFloat("font", 1f))
        private set

    fun song(id: Int): Song? = songs.firstOrNull { it.id == id }

    fun toggleFav(id: Int) {
        favorites = if (id in favorites) favorites - id else favorites + id
        prefs.edit().putStringSet("fav", favorites.map { it.toString() }.toSet()).apply()
    }

    fun cycleFont() {
        val steps = listOf(0.9f, 1f, 1.15f, 1.3f, 1.5f)
        val i = steps.indexOf(fontScale).let { if (it < 0) 1 else it }
        fontScale = steps[(i + 1) % steps.size]
        prefs.edit().putFloat("font", fontScale).apply()
    }
}
